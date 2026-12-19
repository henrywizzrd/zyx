import { useCallback, useEffect, useRef, useState } from "react";
import { getCurrentWindow } from "@tauri-apps/api/window";
import { invoke } from "@tauri-apps/api/core";
import { inTauri, region, rpc, useAccount, type NewTab, type Profile } from "./api";
import { readPhoneLibrary, useLoad, type Ctx, type Page, type PhoneLibrary } from "./data";
import { Icon } from "./icons";
import { clock, useMusic } from "./music";
import { Feed } from "./pages/feed";
import { Home } from "./pages/home";
import { Library } from "./pages/library";
import { New } from "./pages/new";
import { Player } from "./pages/player";
import { Search } from "./pages/search";
import { Settings } from "./pages/settings";
import { SignIn } from "./pages/signin";
import { Art, Face, RedDot, Round, Track, Tray } from "./ui";

const win = () => (inTauri ? getCurrentWindow() : null);
const SKIP = "zyx.signin.skipped";

const NAV: [Page, string, string][] = [["home", "home", "Home"], ["library", "lib", "Library"], ["feed", "feed", "Feed"], ["new", "new", "New"], ["search", "search", "Search"]];

function RailButton({ icon, label, on, onClick, disabled }: { icon: string; label: string; on?: boolean; onClick?: () => void; disabled?: boolean }) {
  return (
    <button type="button" aria-label={label} title={label} onClick={onClick} disabled={disabled} className={`press ${on ? "down" : ""}`}
      style={{ width: 48, height: 48, borderRadius: 16, display: "flex", alignItems: "center", justifyContent: "center", color: on ? "var(--ink)" : "var(--dim)" }}>
      <Icon name={icon} size={21} />
    </button>
  );
}

export default function App() {
  const { account, ready, signIn, signOut } = useAccount();
  const music = useMusic();
  const where = region();
  const [page, setPage] = useState<Page>("home");
  const [player, setPlayer] = useState<null | "lyrics" | "queue">(null);
  const [signing, setSigning] = useState(false);
  const [skipped, setSkipped] = useState(() => {
    try {
      return localStorage.getItem(SKIP) === "1";
    } catch {
      return false;
    }
  });
  const [toastText, setToastText] = useState("");
  const toastTimer = useRef(0);
  const [chartTry, setChartTry] = useState(0);
  const chart = useLoad<NewTab>(`chart-${where}-${chartTry}`, () => rpc<NewTab>("new_tab", { p_source: "youtube", p_region: where }), `zyx.chart.${where}`);
  const me = useLoad<Profile[]>(`me-${account?.user_id ?? ""}`, () => (account ? rpc<Profile[]>("profile_card", { p_user: account.user_id }) : Promise.resolve([])));
  const profile = me.data?.[0];
  const [phoneTry, setPhoneTry] = useState(0);
  const phone = useLoad<PhoneLibrary>(`phone-${account?.user_id ?? ""}-${phoneTry}`, async () => {
    if (!account || !inTauri) return readPhoneLibrary(null);
    return readPhoneLibrary(await invoke("phone_library"));
  }, account ? `zyx.phone.${account.user_id}` : undefined);

  const toast = useCallback((msg: string) => {
    setToastText(msg);
    window.clearTimeout(toastTimer.current);
    toastTimer.current = window.setTimeout(() => setToastText(""), 4200);
  }, []);
  const go = useCallback((p: Page) => {
    setPlayer(null);
    setPage(p);
  }, []);

  useEffect(() => {
    if (music.error) toast(music.error);
  }, [music.error, toast]);

  const toggleRef = useRef(music.toggle);
  toggleRef.current = music.toggle;
  useEffect(() => {
    const onKey = (e: KeyboardEvent) => {
      const typing = (e.target as HTMLElement)?.tagName === "INPUT";
      if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === "k") {
        e.preventDefault();
        go("search");
        window.setTimeout(() => (document.getElementById("zyx-search") as HTMLInputElement | null)?.focus(), 30);
      } else if (e.key === " " && !typing && (e.target as HTMLElement)?.tagName !== "BUTTON") {
        e.preventDefault();
        void toggleRef.current();
      } else if (e.key === "Escape") {
        setPlayer(null);
      }
    };
    window.addEventListener("keydown", onKey);
    return () => window.removeEventListener("keydown", onKey);
  }, [go]);

  const c: Ctx = {
    music, account, profile, where, chart, go, toast, signOut, phone,
    retryPhone: () => setPhoneTry((n) => n + 1),
    retryChart: () => setChartTry((n) => n + 1),
    openPlayer: (tab) => setPlayer(tab),
    askSignIn: () => setSigning(true),
  };

  if (ready && (signing || (!account && !skipped))) {
    return (
      <div style={{ position: "absolute", inset: 0 }}>
        <SignIn
          onSubmit={async (id, pw) => {
            await signIn(id, pw);
            setSigning(false);
          }}
          onSkip={() => {
            try {
              localStorage.setItem(SKIP, "1");
            } catch {
              /* not kept */
            }
            setSkipped(true);
            setSigning(false);
          }}
        />
        <Captions />
      </div>
    );
  }

  const st = music.status;
  const shown = music.loading ?? music.current;
  const playingNow = !!st.path && !st.paused && !st.ended;
  const dur = st.duration || shown?.seconds || 0;
  const name = profile?.display_name || account?.username || "Guest";
  const modes: [string, string, "lyrics" | "queue" | null][] = [["headphones", "Listening modes come in a later build", null], ["lyrics", "Lyrics", "lyrics"], ["queue", "Queue", "queue"]];

  return (
    <div style={{ position: "absolute", inset: 0 }} data-tauri-drag-region>
      <nav className="panel up" aria-label="Main" style={{ position: "absolute", left: 16, top: 16, bottom: 16, width: 64, borderRadius: 24, display: "flex", flexDirection: "column", alignItems: "center", padding: "10px 0" }}>
        <div data-tauri-drag-region style={{ width: 48, height: 48, display: "flex", alignItems: "center", justifyContent: "center", fontSize: 20, fontWeight: 700 }}>
          Z<span style={{ marginTop: -10 }}><RedDot size={5} /></span>
        </div>
        <div style={{ display: "flex", flexDirection: "column", gap: 8, marginTop: 18 }}>
          {NAV.map(([p, icon, label]) => <RailButton key={p} icon={icon} label={label} on={!player && page === p} onClick={() => go(p)} />)}
          <RailButton icon="live" label="Live comes in a later build" disabled />
        </div>
        <div style={{ marginTop: "auto", display: "flex", flexDirection: "column", alignItems: "center", gap: 10 }}>
          <RailButton icon="gear" label="Settings" on={!player && page === "settings"} onClick={() => go("settings")} />
          <button type="button" aria-label="Account" title="Account" onClick={() => go("settings")} className=""
            style={{ width: 52, height: 52, borderRadius: 26, display: "flex", alignItems: "center", justifyContent: "center" }}>
            <Face name={name} url={profile?.avatar_url} size={44} grey={!profile?.avatar_url} />
          </button>
        </div>
      </nav>

      <main style={{ position: "absolute", left: 92, right: 16, top: 44, bottom: 104 }}>
        {player ? <Player c={c} tab={player} onClose={() => setPlayer(null)} />
          : page === "home" ? <Home c={c} />
          : page === "library" ? <Library c={c} />
          : page === "feed" ? <Feed c={c} />
          : page === "new" ? <New c={c} />
          : page === "search" ? <Search c={c} />
          : <Settings c={c} />}
      </main>

      <footer style={{ position: "absolute", left: 92, right: 16, bottom: 16, height: 76, display: "flex", gap: "var(--gap)" }} aria-label="Now playing">
        <button type="button" className="panel up" onClick={() => setPlayer(player ? null : "queue")} aria-label="Open the player"
          style={{ flex: "0 1 300px", minWidth: 200, borderRadius: 24, display: "flex", alignItems: "center", gap: 12, padding: "0 12px 0 10px", textAlign: "left" }}>
          <Tray pad={4} r={16}><Art src={shown?.art} path={shown?.path} size={48} r={12} /></Tray>
          <div style={{ minWidth: 0 }}>
            <div className="el" style={{ fontSize: 16, fontWeight: 700 }}>{shown?.title ?? "Nothing playing"}</div>
            <div style={{ display: "flex", alignItems: "center", gap: 6, marginTop: 2 }}>
              {shown && <RedDot size={6} />}
              <span className="el dim" style={{ fontSize: 13 }}>{shown ? (music.loading ? "Getting the song" : shown.artist || "Unknown artist") : "Pick a song to start"}</span>
            </div>
          </div>
        </button>
        <div className="panel up" style={{ flex: "none", width: 296, borderRadius: 24, display: "flex", alignItems: "center", justifyContent: "center", gap: 10 }}>
          <Round icon="shuffle" label={music.shuffle ? "Shuffle on" : "Shuffle off"} kind={music.shuffle ? "down" : "up2"} onClick={() => music.setShuffle(!music.shuffle)} />
          <Round icon="prev" label="Previous" onClick={music.prev} />
          <Round icon={playingNow ? "pause" : "play"} size={48} kind="white" label={playingNow ? "Pause" : "Play"} onClick={() => void music.toggle()} />
          <Round icon="next" label="Next" onClick={music.next} />
          <Round label={`Repeat ${music.repeat}`} kind={music.repeat === "off" ? "up2" : "down"} onClick={() => music.setRepeat(music.repeat === "off" ? "all" : music.repeat === "all" ? "one" : "off")}>
            <span style={{ position: "relative", display: "flex" }}><Icon name="repeat" size={18} />{music.repeat === "one" && <span style={{ position: "absolute", right: -6, top: -6, fontSize: 9, fontWeight: 700 }}>1</span>}</span>
          </Round>
        </div>
        <div className="panel up num" style={{ flex: "1 1 200px", minWidth: 160, borderRadius: 24, display: "flex", alignItems: "center", gap: 12, padding: "0 20px", fontSize: 12, color: "var(--dim)" }}>
          {clock(st.position)}
          <Track label="Seek" value={dur ? st.position / dur : 0} onSet={dur ? (v) => music.seek(v * dur) : undefined} />
          {clock(dur)}
        </div>
        <div className="panel up" style={{ flex: "0 1 190px", minWidth: 130, borderRadius: 24, display: "flex", alignItems: "center", gap: 10, padding: "0 20px", color: "var(--dim)" }}>
          <Icon name="volume" size={18} />
          <Track label="Volume" value={st.volume} onSet={music.volume} />
        </div>
        <div className="panel up" style={{ flex: "none", width: 172, borderRadius: 24, display: "flex", alignItems: "center", justifyContent: "center", gap: 8 }}>
          {modes.map(([icon, label, tab]) => {
            const on = tab !== null && player === tab;
            return (
              <button key={icon} type="button" aria-label={label} title={label} disabled={tab === null} className={`press ${on ? "down" : "up2"}`} onClick={() => tab && setPlayer(on ? null : tab)}
                style={{ position: "relative", width: 44, height: 44, borderRadius: 14, display: "flex", alignItems: "center", justifyContent: "center", color: "var(--ink)" }}>
                <Icon name={icon} size={18} />
                {on && <span style={{ position: "absolute", right: 6, top: 6 }}><RedDot size={5} /></span>}
              </button>
            );
          })}
        </div>
      </footer>

      <Captions />
      {toastText && (
        <div role="status" className="up2" style={{ position: "absolute", left: "50%", bottom: 108, transform: "translateX(-50%)", zIndex: 50, maxWidth: 560, padding: "12px 18px", borderRadius: 18, fontSize: 14, lineHeight: 1.4 }}>{toastText}</div>
      )}
    </div>
  );
}

function Captions() {
  const items: [string, string, () => void][] = [
    ["min", "Minimize", () => void win()?.minimize()],
    ["max", "Maximize", () => void win()?.toggleMaximize()],
    ["close", "Close", () => void win()?.close()],
  ];
  return (
    <div style={{ position: "absolute", right: 16, top: 8, display: "flex", gap: 2, zIndex: 60 }}>
      {items.map(([icon, label, fn]) => (
        <button key={icon} type="button" aria-label={label} title={label} onClick={fn} className="hov" style={{ width: 36, height: 28, borderRadius: 8, display: "flex", alignItems: "center", justifyContent: "center", color: "var(--dim)" }}>
          <Icon name={icon} size={14} stroke={1.8} />
        </button>
      ))}
    </div>
  );
}
