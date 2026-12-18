import { useEffect, useMemo, useState, type FormEvent, type ReactNode } from "react";
import { getCurrentWindow } from "@tauri-apps/api/window";
import { Panel, type GlassMode } from "./glass";
import { Icon } from "./icons";
import { lShape, notchBottomLeft, notchBottomRight, rect } from "./shape";
import { clock, localItem, useCover, useMusic, type Item, type Track } from "./music";
import { log, logText, useLog } from "./log";
import { countryName, inTauri, region, rpc, timeAgo, useAccount, type ChartSong, type NewTab, type Post, type Profile } from "./api";

const win = () => (inTauri ? getCurrentWindow() : null);

const TINTS: [string, string][] = [
  ["#9FC8C2", "#21474F"], ["#E0A57A", "#5A2C22"], ["#A79BE0", "#2C2357"], ["#A6D9A0", "#1F4A30"],
  ["#E09AB8", "#55203E"], ["#D9CF8A", "#4B4520"], ["#8FB4E6", "#1E3256"],
];
type Bg = "black" | "glow" | "moving";
type Tab = "new" | "feed";

function useWindowSize() {
  const [size, setSize] = useState({ w: window.innerWidth, h: window.innerHeight });
  useEffect(() => {
    let t = 0;
    const on = () => {
      window.clearTimeout(t);
      t = window.setTimeout(() => setSize({ w: window.innerWidth, h: window.innerHeight }), 120);
    };
    window.addEventListener("resize", on);
    return () => window.removeEventListener("resize", on);
  }, []);
  return size;
}

function useFps() {
  const [stat, setStat] = useState({ fps: 0, worst: 0 });
  useEffect(() => {
    let frames = 0, last = performance.now(), prev = last, worst = 0, raf = 0;
    const tick = (now: number) => {
      frames++;
      worst = Math.max(worst, now - prev);
      prev = now;
      if (now - last >= 1000) {
        setStat({ fps: Math.round((frames * 1000) / (now - last)), worst: Math.round(worst) });
        frames = 0;
        worst = 0;
        last = now;
      }
      raf = requestAnimationFrame(tick);
    };
    raf = requestAnimationFrame(tick);
    return () => cancelAnimationFrame(raf);
  }, []);
  return stat;
}

function useLoad<T>(key: string, load: () => Promise<T>, keep?: string) {
  const [state, setState] = useState<{ data?: T; error?: string; loading: boolean }>(() => {
    try {
      const saved = keep ? localStorage.getItem(keep) : null;
      if (saved) return { data: JSON.parse(saved) as T, loading: true };
    } catch {
      /* nothing kept */
    }
    return { loading: true };
  });
  useEffect(() => {
    let live = true;
    setState((s) => ({ ...s, error: undefined, loading: true }));
    load()
      .then((data) => {
        if (!live) return;
        setState({ data, loading: false });
        try {
          if (keep) localStorage.setItem(keep, JSON.stringify(data));
        } catch {
          /* not kept */
        }
      })
      .catch((e) => {
        log(`load ${key} failed: ${String(e)}`);
        if (live) setState((s) => ({ data: s.data, error: String(e), loading: false }));
      });
    return () => {
      live = false;
    };
  }, [key]);
  return state;
}

const Art = ({ src, i, size, r = 12 }: { src?: string; i: number; size: number; r?: number }) => (
  <div style={{ width: size, height: size, borderRadius: r, flex: "none", overflow: "hidden", background: `linear-gradient(150deg, ${TINTS[i % 7][0]}, ${TINTS[i % 7][1]})` }}>
    {src && <img src={src} alt="" draggable={false} style={{ width: "100%", height: "100%", objectFit: "cover", display: "block" }} />}
  </div>
);

const RoundBtn = ({ icon, size = 40, light, label, onClick }: { icon: string; size?: number; light?: boolean; label: string; onClick?: () => void }) => (
  <button type="button" aria-label={label} className={`round ${light ? "light" : "chip"}`} style={{ width: size, height: size }} onClick={onClick}>
    <Icon name={icon} size={Math.round(size * 0.45)} />
  </button>
);

function Seg<T extends string>({ items, value, onChange }: { items: [T, string][]; value: T; onChange: (v: T) => void }) {
  return (
    <div className="row chip" style={{ gap: 2, padding: 3, borderRadius: 20 }}>
      {items.map(([k, label]) => (
        <button key={k} onClick={() => onChange(k)} className={k === value ? "light" : ""}
          style={{ height: 32, padding: "0 14px", borderRadius: 16, fontSize: 14, fontWeight: 700, color: k === value ? "#111" : "var(--dim)" }}>
          {label}
        </button>
      ))}
    </div>
  );
}

function Background({ bg }: { bg: Bg }) {
  if (bg === "black") return null;
  const anim = bg === "moving";
  const blob = (left: string, top: string, size: number, color: string, a: string) => (
    <div className="bg-blob" style={{ left, top, width: size, height: size, background: color, animation: anim ? `${a} 9s ease-in-out infinite alternate` : undefined }} />
  );
  return (
    <div className="abs" style={{ inset: 0, overflow: "hidden" }}>
      {blob("8%", "45%", 760, "rgba(70,140,150,0.55)", "drift-a")}
      {blob("62%", "-10%", 620, "rgba(205,120,80,0.42)", "drift-b")}
      {blob("40%", "70%", 560, "rgba(110,90,200,0.35)", "drift-c")}
    </div>
  );
}

function Face({ name, url, color, size }: { name?: string; url?: string; color?: string; size: number }) {
  return (
    <div className="round" style={{ width: size, height: size, overflow: "hidden", background: color || "#4B6BD6", fontSize: Math.round(size * 0.42), fontWeight: 700, color: "#fff" }}>
      {url ? <img src={url} alt="" draggable={false} style={{ width: "100%", height: "100%", objectFit: "cover" }} /> : (name || "?").slice(0, 1).toUpperCase()}
    </div>
  );
}

function changeText(s: ChartSong): string {
  if (s.is_new) return "New on the chart";
  if (!s.change) return "Same as yesterday";
  return s.change > 0 ? `Up ${s.change} since yesterday` : `Down ${-s.change} since yesterday`;
}

function SignInPanel({ onSubmit, onClose }: { onSubmit: (id: string, pw: string) => Promise<void>; onClose: () => void }) {
  const [id, setId] = useState("");
  const [pw, setPw] = useState("");
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const submit = async (e: FormEvent) => {
    e.preventDefault();
    setBusy(true);
    setError("");
    try {
      await onSubmit(id, pw);
      onClose();
    } catch (err) {
      setError(String(err).replace(/^Error: /, ""));
    } finally {
      setBusy(false);
    }
  };
  const field = { width: "100%", height: 44, borderRadius: 14, border: "1px solid rgba(255,255,255,0.14)", background: "rgba(255,255,255,0.06)", color: "var(--text)", padding: "0 14px", font: "inherit", fontSize: 15, outline: "none", userSelect: "text" } as const;
  return (
    <form onSubmit={submit} className="col" style={{ padding: 22, gap: 12 }}>
      <div className="row" style={{ justifyContent: "space-between" }}>
        <div>
          <div style={{ fontSize: 20, fontWeight: 700 }}>Sign in to ZYX</div>
          <div style={{ fontSize: 13, color: "var(--dim)", marginTop: 2 }}>Same account as the phone app</div>
        </div>
        <RoundBtn icon="close" size={32} label="Close" onClick={onClose} />
      </div>
      <label className="col" style={{ gap: 6, fontSize: 13, color: "var(--dim)" }}>
        Username or email
        <input autoFocus value={id} onChange={(e) => setId(e.target.value)} style={field} autoComplete="username" />
      </label>
      <label className="col" style={{ gap: 6, fontSize: 13, color: "var(--dim)" }}>
        Password
        <input type="password" value={pw} onChange={(e) => setPw(e.target.value)} style={field} autoComplete="current-password" />
      </label>
      {error && <div style={{ fontSize: 13, color: "#F09A8C" }}>{error}</div>}
      <button type="submit" disabled={busy} className="light" style={{ height: 44, borderRadius: 22, fontSize: 15, fontWeight: 700, opacity: busy ? 0.6 : 1 }}>
        {busy ? "Signing in" : "Sign in"}
      </button>
    </form>
  );
}

function TrackRow({ t, on, onPlay }: { t: Track; on: boolean; onPlay: () => void }) {
  return (
    <button onClick={onPlay} className="row" style={{ width: "100%", gap: 12, padding: "8px 12px", borderRadius: 14, textAlign: "left", background: on ? "rgba(255,255,255,0.10)" : "transparent" }}>
      <div style={{ flex: 1, minWidth: 0 }}>
        <div className="row" style={{ gap: 6 }}>
          {on && <span style={{ width: 6, height: 6, borderRadius: 3, background: "#C8382E", flex: "none" }} />}
          <span style={{ fontSize: 15, fontWeight: 700, whiteSpace: "nowrap", overflow: "hidden", textOverflow: "ellipsis" }}>{t.title}</span>
        </div>
        <div style={{ fontSize: 13, color: "var(--dim)", whiteSpace: "nowrap", overflow: "hidden", textOverflow: "ellipsis" }}>{t.artist || "Unknown artist"}</div>
      </div>
      <div style={{ fontSize: 13, color: "var(--faint)", fontVariantNumeric: "tabular-nums" }}>{clock(t.seconds)}</div>
    </button>
  );
}

function VolumeBar({ value, onChange, bottom }: { value: number; onChange: (v: number) => void; bottom: number }) {
  const [v, setV] = useState(value);
  useEffect(() => setV(value), [value]);
  const set = (e: React.PointerEvent<HTMLDivElement>) => {
    const r = e.currentTarget.getBoundingClientRect();
    const next = Math.min(1, Math.max(0, (r.bottom - e.clientY - 4) / (r.height - 8)));
    setV(next);
    onChange(next);
  };
  return (
    <div role="slider" aria-label="Volume" aria-valuemin={0} aria-valuemax={100} aria-valuenow={Math.round(v * 100)}
      className="abs chip" style={{ right: 20, bottom, width: 28, height: 200, borderRadius: 14, cursor: "pointer" }}
      onPointerDown={(e) => { e.currentTarget.setPointerCapture(e.pointerId); set(e); }}
      onPointerMove={(e) => { if (e.buttons) set(e); }}>
      <div className="abs light" style={{ left: 4, right: 4, bottom: 4, height: Math.max(8, v * 192), borderRadius: 10 }} />
    </div>
  );
}

function LogPanel({ onClose }: { onClose: () => void }) {
  const lines = useLog();
  const [copied, setCopied] = useState(false);
  const copy = async () => {
    try {
      await navigator.clipboard.writeText(logText());
      setCopied(true);
    } catch {
      setCopied(false);
    }
  };
  return (
    <>
      <div className="row" style={{ justifyContent: "space-between" }}>
        <div style={{ fontSize: 20, fontWeight: 700 }}>Log</div>
        <div className="row" style={{ gap: 8 }}>
          <button className="light" style={{ height: 36, padding: "0 16px", borderRadius: 18, fontSize: 14, fontWeight: 700 }} onClick={() => void copy()}>{copied ? "Copied" : "Copy all"}</button>
          <RoundBtn icon="close" size={36} label="Close" onClick={onClose} />
        </div>
      </div>
      <pre style={{ flex: 1, margin: 0, overflow: "auto", fontFamily: "Consolas, monospace", fontSize: 12, lineHeight: 1.5, color: "var(--dim)", whiteSpace: "pre-wrap", wordBreak: "break-all", userSelect: "text", cursor: "text" }}>
        {lines.length ? lines.join("\n") : "Nothing yet. Press play on a song, then open this again."}
      </pre>
    </>
  );
}

function PostRow({ p }: { p: Post }) {
  const a = p.attach;
  return (
    <div className="row" style={{ gap: 14, alignItems: "flex-start", padding: "16px 0", borderBottom: "1px solid rgba(255,255,255,0.07)" }}>
      <Face name={p.display_name} url={p.avatar_url} color={p.avatar_color} size={42} />
      <div style={{ flex: 1, minWidth: 0 }}>
        <div className="row" style={{ gap: 8, fontSize: 15 }}>
          <span style={{ fontWeight: 700 }}>{p.display_name || "ZYX user"}</span>
          <span style={{ color: "var(--faint)", fontSize: 13 }}>{timeAgo(p.created_at)}</span>
        </div>
        {p.body && <div style={{ fontSize: 15, lineHeight: 1.45, marginTop: 4, whiteSpace: "pre-wrap", wordBreak: "break-word", userSelect: "text" }}>{p.body}</div>}
        {a?.title && (
          <div className="row chip" style={{ gap: 10, marginTop: 10, padding: 8, borderRadius: 14, maxWidth: 460 }}>
            {a.thumb?.startsWith("http") ? <Art src={a.thumb} i={0} size={40} r={9} /> : <div className="round chip" style={{ width: 40, height: 40, borderRadius: 9 }}><Icon name="note" size={18} /></div>}
            <div style={{ minWidth: 0 }}>
              <div style={{ fontSize: 14, fontWeight: 700, whiteSpace: "nowrap", overflow: "hidden", textOverflow: "ellipsis" }}>{a.title}</div>
              {a.subtitle && <div style={{ fontSize: 12, color: "var(--dim)" }}>{a.subtitle}</div>}
            </div>
          </div>
        )}
        <div className="row" style={{ gap: 18, marginTop: 10, fontSize: 13, color: "var(--dim)", fontVariantNumeric: "tabular-nums" }}>
          <span className="row" style={{ gap: 5, color: p.liked ? "#F08AA0" : undefined }}><Icon name="heart" size={16} />{p.likes ?? 0}</span>
          <span className="row" style={{ gap: 5 }}><Icon name="comment" size={16} />{p.comments ?? 0}</span>
          <span className="row" style={{ gap: 5 }}><Icon name="repeat" size={16} />{p.reposts ?? 0}</span>
        </div>
      </div>
    </div>
  );
}

export default function App() {
  const { w: W, h: H } = useWindowSize();
  const { fps, worst } = useFps();
  const [mode, setMode] = useState<GlassMode>("liquid");
  const [bg, setBg] = useState<Bg>("black");
  const [tab, setTab] = useState<Tab>("new");
  const [signing, setSigning] = useState(false);
  const [menu, setMenu] = useState(false);
  const [logOpen, setLogOpen] = useState(false);
  const { account, ready, signIn, signOut } = useAccount();
  const where = region();
  const music = useMusic();
  const playingCover = useCover(music.current?.path);
  const shown = music.loading ?? music.current;
  const shownArt = shown?.youtube ? shown.art : playingCover ?? undefined;

  const [chartTry, setChartTry] = useState(0);
  const chart = useLoad<NewTab>(`new-${where}-${chartTry}`, () => rpc<NewTab>("new_tab", { p_source: "youtube", p_region: where }), `zyx.chart.${where}`);
  const feed = useLoad<Post[]>(`feed-${account?.user_id ?? "guest"}-${tab}`, () => (tab === "feed" ? rpc<Post[]>("post_rows", { p_limit: 30 }) : Promise.resolve([])));
  const me = useLoad<Profile[]>(`me-${account?.user_id ?? ""}`, () => (account ? rpc<Profile[]>("profile_card", { p_user: account.user_id }) : Promise.resolve([])));
  const profile = me.data?.[0];
  const songs = chart.data?.songs ?? [];
  const chartItems: Item[] = songs.map((s) => ({ key: `yt:${s.id}`, title: s.title, artist: s.artist ?? "", art: s.artwork, youtube: s.id }));
  const localItems = music.library.tracks.map(localItem);
  const playChart = (i: number) => music.start(chartItems, i);

  const g = useMemo(() => {
    const M = 16, G = 12, topH = 60, railW = 80, rightTopW = 532;
    const x0 = M + railW + G, y0 = M + topH + G, xr = W - M, yb = H - M;
    const cw = xr - x0, ch = yb - y0;
    const barW = xr - M - rightTopW - G;
    const row1H = Math.round(ch * 0.33);
    const cardW = Math.floor((cw - 2 * G) / 3);
    const y2 = y0 + row1H + G, h2 = yb - y2;
    const qW = Math.round(cw * 0.36), pW = cw - qW - G;
    return { M, G, topH, railW, rightTopW, x0, y0, xr, yb, cw, barW, row1H, cardW, y2, h2, qW, pW };
  }, [W, H]);

  const notch = { cw: 176, ch: 52, pw: 440, ph: 132 };
  const now = songs[0];
  const upNext = songs.slice(3, 8);
  const coverSize = Math.min(340, g.h2 - notch.ph - 50);

  const cards: ReactNode[] = [0, 1, 2].map((k) => {
    const x = g.x0 + k * (g.cardW + g.G);
    const w = k === 2 ? g.xr - x : g.cardW;
    const h = g.row1H;
    const s = songs[k];
    return (
      <div key={k}>
        <Panel x={x} y={g.y0} w={w} h={h} path={notchBottomRight(w, h, notch.cw, notch.ch, 22)} fill={{ from: TINTS[k][0], to: TINTS[k][1], image: s?.artwork }} mode={mode}>
          <div className="abs" style={{ left: 22, top: 14, fontSize: 64, fontWeight: 700, lineHeight: 1, textShadow: "0 2px 12px rgba(0,0,0,0.35)" }}>{k + 1}</div>
          <div className="abs" style={{ left: 22, bottom: 18, right: notch.cw + 12, textShadow: "0 1px 8px rgba(0,0,0,0.4)" }}>
            <div style={{ fontSize: 15, color: "rgba(255,255,255,0.9)", whiteSpace: "nowrap", overflow: "hidden", textOverflow: "ellipsis" }}>{s?.artist ?? (chart.loading ? "Loading" : "")}</div>
            <div style={{ fontSize: 13, color: "rgba(255,255,255,0.7)", marginTop: 2 }}>{s ? changeText(s) : chart.error ? "Couldn't load the chart" : ""}</div>
          </div>
        </Panel>
        <Panel x={x + w - notch.cw + g.G} y={g.y0 + h - notch.ch + g.G} w={notch.cw - g.G} h={notch.ch - g.G} path={rect(notch.cw - g.G, notch.ch - g.G, 20)} fill="glass" mode={mode} z={2}>
          <div className="row" style={{ height: "100%", gap: 8, padding: "0 6px 0 16px", fontSize: 15, fontWeight: 700 }}>
            <span style={{ flex: 1, minWidth: 0, whiteSpace: "nowrap", overflow: "hidden", textOverflow: "ellipsis" }} title={s?.title}>{s?.title ?? ""}</span>
            <RoundBtn icon="play" size={28} light label={`Play ${s?.title ?? ""}`} onClick={() => s && playChart(k)} />
          </div>
        </Panel>
      </div>
    );
  });

  const upNextList = (
    <div className="abs col" style={{ left: 24, right: 24, top: 96, gap: 14 }}>
      {upNext.map((s, j) => (
        <button key={s.id} className="row" style={{ gap: 12, textAlign: "left", width: "100%" }} onClick={() => playChart(j + 3)}>
          <Art src={s.artwork} i={j + 3} size={44} r={10} />
          <div style={{ flex: 1, minWidth: 0 }}>
            <div style={{ fontSize: 15, fontWeight: 700, whiteSpace: "nowrap", overflow: "hidden", textOverflow: "ellipsis" }}>{s.title}</div>
            <div style={{ fontSize: 13, color: "var(--dim)", whiteSpace: "nowrap", overflow: "hidden", textOverflow: "ellipsis" }}>{s.artist}</div>
          </div>
          <div style={{ fontSize: 13, color: "var(--faint)", fontVariantNumeric: "tabular-nums" }}>#{s.rank}</div>
        </button>
      ))}
    </div>
  );

  const queueTop = tab === "feed" ? g.y0 : g.y2;
  const queueH = g.yb - queueTop;
  const captions: [string, string, () => void][] = [
    ["min", "Minimize", () => void win()?.minimize()],
    ["max", "Maximize", () => void win()?.toggleMaximize()],
    ["close", "Close", () => void win()?.close()],
  ];

  return (
    <div className="abs" style={{ inset: 0, background: "#000" }}>
      <Background bg={bg} />

      <Panel x={g.M} y={g.M} w={g.barW} h={g.yb - g.M} path={lShape(g.yb - g.M, g.barW, g.railW, g.topH, 22)} fill="deep" mode={mode} drag>
        <div className="abs row" style={{ left: 22, top: 0, height: g.topH, gap: 22 }} data-tauri-drag-region>
          <div style={{ fontSize: 26, fontWeight: 700, letterSpacing: -1 }}>ZYX<span style={{ display: "inline-block", width: 6, height: 6, borderRadius: 3, background: "#C8382E", verticalAlign: "top", marginLeft: 2 }} /></div>
          <Seg items={[["new", "New"], ["feed", "Feed"]]} value={tab} onChange={setTab} />
        </div>
        <div className="abs row" style={{ right: 12, top: 13, gap: 8, fontSize: 12 }}>
          <div className="row chip" style={{ height: 30, padding: "0 12px", borderRadius: 15, gap: 8, fontVariantNumeric: "tabular-nums", background: "rgba(0,0,0,0.6)" }}>
            <span style={{ color: fps >= 55 ? "#7BD88F" : fps >= 40 ? "#E6C463" : "#E07A6A", fontWeight: 700 }}>{fps} fps</span>
            <span style={{ color: "var(--dim)" }}>slowest {worst} ms</span>
          </div>
          <button className="chip" style={{ height: 30, padding: "0 12px", borderRadius: 15, fontSize: 13, fontWeight: 700 }} onClick={() => setLogOpen(true)}>Log</button>
          <Seg items={[["liquid", "Liquid"], ["frosted", "Frosted"], ["off", "Solid"]]} value={mode} onChange={setMode} />
          <Seg items={[["black", "Black"], ["glow", "Glow"], ["moving", "Moving"]]} value={bg} onChange={setBg} />
        </div>
        <div className="abs col" style={{ left: 16, top: 96, gap: 22 }}>
          {[["home", "Home"], ["lib", "Library"], ["search", "Search"], ["live", "Live"]].map(([k, label], i) => (
            <button key={k} aria-label={label} className="round" style={{ width: 48, height: 48, borderRadius: 16, background: i === 0 ? "rgba(255,255,255,0.16)" : "transparent", color: i === 0 ? "var(--text)" : "var(--dim)" }}>
              <Icon name={k} size={22} />
            </button>
          ))}
        </div>
        <button aria-label={account ? "Account" : "Sign in"} className="abs" style={{ left: 16, bottom: 16 }}
          onClick={() => (account ? setMenu((m) => !m) : setSigning(true))}>
          {account ? <Face name={profile?.display_name || account.username || "Z"} url={profile?.avatar_url} color={profile?.avatar_color} size={48} />
            : <div className="round chip" style={{ width: 48, height: 48, color: ready ? "var(--text)" : "var(--faint)" }}><Icon name="person" size={22} /></div>}
        </button>
      </Panel>

      <Panel x={g.xr - g.rightTopW} y={g.M} w={g.rightTopW} h={g.topH} path={rect(g.rightTopW, g.topH, 22)} fill="deep" mode={mode} drag>
        <div className="abs row" style={{ inset: 0, padding: "0 6px 0 10px", gap: 8 }} data-tauri-drag-region>
          <div className="row chip" style={{ width: 300, height: 40, borderRadius: 20, gap: 10, padding: "0 14px", color: "var(--dim)", fontSize: 15 }}>
            <Icon name="search" size={18} />Search songs, artists
          </div>
          <RoundBtn icon="bell" label="Notifications" />
          <RoundBtn icon="gear" label="Settings" />
          <div className="row" style={{ marginLeft: "auto" }}>
            {captions.map(([n, label, fn]) => (
              <button key={n} aria-label={label} onClick={fn} className="round" style={{ width: 34, height: 30, borderRadius: 8, color: "var(--dim)" }}>
                <Icon name={n} size={15} stroke={1.8} />
              </button>
            ))}
          </div>
        </div>
      </Panel>

      {tab === "new" ? (
        <>
          {cards}
          <Panel x={g.x0} y={g.y2} w={g.pW} h={g.h2} path={notchBottomLeft(g.pW, g.h2, notch.pw, notch.ph, 22)} fill="glass" mode={mode}>
            <div className="abs" style={{ left: 24, top: 24 }}><Art src={shown ? shownArt : now?.artwork} i={0} size={coverSize} r={18} /></div>
            <div className="abs" style={{ left: coverSize + 52, top: 28, right: 70 }}>
              {shown ? (
                <>
                  <div style={{ fontSize: 14, color: "var(--dim)" }}>{music.loading ? "Getting the song from YouTube" : shown.youtube ? "Playing from YouTube" : "Playing from your music"}</div>
                  <div style={{ fontSize: 34, fontWeight: 700, lineHeight: 1.15, marginTop: 8, display: "-webkit-box", WebkitLineClamp: 3, WebkitBoxOrient: "vertical", overflow: "hidden" }}>{shown.title}</div>
                  <div style={{ fontSize: 18, color: "var(--dim)", marginTop: 8 }}>{shown.artist || "Unknown artist"}</div>
                  {shown.album && <div style={{ fontSize: 14, color: "var(--faint)", marginTop: 4 }}>{shown.album}</div>}
                </>
              ) : music.library.tracks.length ? (
                <>
                  <div style={{ fontSize: 14, color: "var(--dim)" }}>Your music</div>
                  <div style={{ fontSize: 30, fontWeight: 700, lineHeight: 1.2, marginTop: 8 }}>Pick a song on the right, or press play</div>
                </>
              ) : (
                <>
                  <div style={{ fontSize: 14, color: "var(--dim)" }}>#1 in {countryName(where)} on YouTube Music</div>
                  <div style={{ fontSize: 30, fontWeight: 700, lineHeight: 1.15, marginTop: 8, display: "-webkit-box", WebkitLineClamp: 2, WebkitBoxOrient: "vertical", overflow: "hidden" }}>{now?.title ?? (chart.loading ? "Loading the chart" : "Couldn't load the chart")}</div>
                  {!now && !chart.loading && (
                    <button className="chip" style={{ marginTop: 12, height: 36, padding: "0 16px", borderRadius: 18, fontSize: 14, fontWeight: 700 }} onClick={() => setChartTry((n) => n + 1)}>Try again</button>
                  )}
                  <div style={{ fontSize: 15, color: "var(--dim)", marginTop: 22, maxWidth: 380, lineHeight: 1.5 }}>Press play on a chart song, or play the music on this PC: choose the folder you keep it in.</div>
                  <button className="row light" onClick={() => void music.pickFolder()} disabled={!inTauri || music.scanning}
                    style={{ marginTop: 16, height: 44, padding: "0 20px", borderRadius: 22, gap: 8, fontSize: 15, fontWeight: 700, opacity: inTauri ? 1 : 0.5 }}>
                    <Icon name="lib" size={18} />{music.scanning ? "Reading your music" : "Choose music folder"}
                  </button>
                </>
              )}
              {music.error && <div style={{ fontSize: 13, color: "#F09A8C", marginTop: 12 }}>{music.error}</div>}
            </div>
            <VolumeBar value={music.status.volume} onChange={music.volume} bottom={notch.ph - 60} />
            <div className="abs" style={{ right: 23, bottom: notch.ph - 100, color: "var(--dim)" }}><Icon name="volume" size={22} /></div>
          </Panel>
          <Panel x={g.x0} y={g.yb - notch.ph + g.G} w={notch.pw - g.G} h={notch.ph - g.G} path={rect(notch.pw - g.G, notch.ph - g.G, 22)} fill="glass" mode={mode} z={2}>
            <div className="col" style={{ padding: "16px 20px", gap: 12 }}>
              <div className="row" style={{ justifyContent: "space-between", gap: 12 }}>
                <div style={{ minWidth: 0 }}>
                  <div style={{ fontSize: 20, fontWeight: 700, whiteSpace: "nowrap", overflow: "hidden", textOverflow: "ellipsis" }}>{shown?.title ?? "Nothing playing"}</div>
                  <div style={{ fontSize: 14, color: "var(--dim)", whiteSpace: "nowrap", overflow: "hidden", textOverflow: "ellipsis" }}>{shown ? (music.loading ? "Loading" : shown.artist || "Unknown artist") : ""}</div>
                </div>
                <div className="row" style={{ gap: 16, color: "var(--dim)", flex: "none" }}>
                  <button aria-label="Previous" onClick={music.prev}><Icon name="prev" size={19} /></button>
                  <RoundBtn icon={music.status.path && !music.status.paused && !music.status.ended ? "pause" : "play"} size={44} light
                    label={music.status.paused ? "Play" : "Pause"} onClick={() => void music.toggle(localItems.length ? localItems : chartItems)} />
                  <button aria-label="Next" onClick={music.next}><Icon name="next" size={19} /></button>
                </div>
              </div>
              <div className="row" style={{ gap: 10, fontSize: 12, color: "var(--dim)", fontVariantNumeric: "tabular-nums" }}>
                {clock(music.status.position)}
                <div role="slider" aria-label="Seek" aria-valuemin={0} aria-valuemax={Math.round(music.status.duration)} aria-valuenow={Math.round(music.status.position)}
                  style={{ flex: 1, height: 14, display: "flex", alignItems: "center", cursor: music.status.duration ? "pointer" : "default" }}
                  onClick={(e) => {
                    const d = music.status.duration;
                    if (!d) return;
                    const r = e.currentTarget.getBoundingClientRect();
                    music.seek(((e.clientX - r.left) / r.width) * d);
                  }}>
                  <div style={{ flex: 1, height: 6, borderRadius: 6, background: "rgba(255,255,255,0.16)" }}>
                    <div className="light" style={{ width: `${music.status.duration ? Math.min(100, (music.status.position / music.status.duration) * 100) : 0}%`, height: 6, borderRadius: 6 }} />
                  </div>
                </div>
                {clock(music.status.duration || shown?.seconds || 0)}
              </div>
            </div>
          </Panel>
        </>
      ) : (
        <Panel x={g.x0} y={g.y0} w={g.pW} h={g.yb - g.y0} path={rect(g.pW, g.yb - g.y0, 22)} fill="glass" mode={mode}>
          <div className="abs" style={{ left: 28, top: 22, fontSize: 22, fontWeight: 700 }}>Feed</div>
          <div className="abs" style={{ left: 28, right: 28, top: 64, bottom: 0, overflowY: "auto", paddingBottom: 24 }}>
            {feed.loading && <div style={{ color: "var(--dim)", padding: "16px 0" }}>Loading posts</div>}
            {feed.error && <div style={{ color: "#F09A8C", padding: "16px 0" }}>Couldn't load the feed. {feed.error}</div>}
            {!feed.loading && !feed.error && (feed.data ?? []).length === 0 && <div style={{ color: "var(--dim)", padding: "16px 0" }}>No posts yet</div>}
            {(feed.data ?? []).map((p) => <PostRow key={p.id} p={p} />)}
          </div>
        </Panel>
      )}

      <Panel x={g.xr - g.qW} y={queueTop} w={g.qW} h={queueH} path={rect(g.qW, queueH, 22)} fill="deep" mode={mode}>
        <div className="abs" style={{ left: 24, top: 22 }}>
          <div style={{ fontSize: 22, fontWeight: 700 }}>{music.library.tracks.length ? "Your music" : "Up next"}</div>
          {music.library.tracks.length ? (
            <button style={{ fontSize: 14, color: "var(--dim)", marginTop: 2 }} onClick={() => void music.pickFolder()}>
              {music.library.tracks.length} songs · Change folder
            </button>
          ) : (
            <div style={{ fontSize: 14, color: "var(--dim)", marginTop: 2 }}>From the chart in {countryName(where)}</div>
          )}
        </div>
        <div className="abs" style={{ right: 24, top: 22 }}><RoundBtn icon="shuffle" label="Shuffle up next" /></div>
        {music.library.tracks.length ? (
          <div className="abs" style={{ left: 12, right: 12, top: 88, bottom: 0, overflowY: "auto", paddingBottom: 16 }}>
            {music.library.tracks.map((t, i) => (
              <TrackRow key={t.path} t={t} on={t.path === music.current?.key} onPlay={() => music.start(localItems, i)} />
            ))}
          </div>
        ) : upNextList}
        {!music.library.tracks.length && [0, 1, 2].map((k) => {
          const s = songs[10 - k];
          return (
            <div key={k} className="abs" style={{ left: g.qW - 250 + k * 44, top: queueH - 210 + k * 14, transform: `rotate(${-18 + k * 9}deg)`, transformOrigin: "bottom right", borderRadius: 22, boxShadow: "0 10px 30px rgba(0,0,0,0.35)", overflow: "hidden" }}>
              <div style={{ width: 200, height: 250, background: s?.artwork ? `center / cover no-repeat url("${s.artwork}")` : `linear-gradient(150deg, ${TINTS[(7 - k) % 7][0]}, ${TINTS[(7 - k) % 7][1]})` }} />
            </div>
          );
        })}
      </Panel>

      {logOpen && (
        <>
          <div className="abs" style={{ inset: 0, zIndex: 30, background: "rgba(0,0,0,0.5)" }} onClick={() => setLogOpen(false)} />
          <div className="abs col" style={{ zIndex: 31, left: 80, right: 80, top: 60, bottom: 60, borderRadius: 22, background: "#121316", border: "1px solid rgba(255,255,255,0.14)", padding: 18, gap: 12 }}>
            <LogPanel onClose={() => setLogOpen(false)} />
          </div>
        </>
      )}
      {signing && (
        <>
          <div className="abs" style={{ inset: 0, zIndex: 20, background: "rgba(0,0,0,0.45)" }} onClick={() => setSigning(false)} />
          <Panel x={g.M + g.railW + g.G} y={g.yb - 360} w={380} h={360} path={rect(380, 360, 26)} fill="deep" mode={mode} z={21}>
            <SignInPanel onSubmit={signIn} onClose={() => setSigning(false)} />
          </Panel>
        </>
      )}
      {menu && account && (
        <>
          <div className="abs" style={{ inset: 0, zIndex: 20 }} onClick={() => setMenu(false)} />
          <Panel x={g.M + g.railW + g.G} y={g.yb - 132} w={260} h={132} path={rect(260, 132, 22)} fill="deep" mode={mode} z={21}>
            <div className="col" style={{ padding: 18, gap: 12 }}>
              <div>
                <div style={{ fontSize: 16, fontWeight: 700 }}>{profile?.display_name || account.username}</div>
                {account.username && <div style={{ fontSize: 13, color: "var(--dim)" }}>@{account.username}</div>}
              </div>
              <button className="chip" style={{ height: 40, borderRadius: 20, fontSize: 14, fontWeight: 700 }} onClick={() => { setMenu(false); void signOut(); }}>Sign out</button>
            </div>
          </Panel>
        </>
      )}
    </div>
  );
}
