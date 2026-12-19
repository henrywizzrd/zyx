import { useState, type ReactNode } from "react";
import type { Ctx } from "../data";
import { Icon } from "../icons";
import { logText, useLog } from "../log";
import { Face, Pill, RedDot, Track } from "../ui";

type Section = "account" | "appearance" | "playback" | "folders" | "log" | "about";
const NAV: [Section, string, string][] = [
  ["account", "user", "Account"], ["appearance", "sliders", "Appearance"], ["playback", "volume", "Playback"],
  ["folders", "folder", "Music folders"], ["log", "doc", "Log"], ["about", "info", "About"],
];

const Row = ({ title, sub, children }: { title: string; sub?: string; children?: ReactNode }) => (
  <div className="down" style={{ minHeight: 66, borderRadius: 18, display: "flex", alignItems: "center", gap: 14, padding: "10px 18px" }}>
    <div style={{ flex: 1, minWidth: 0 }}>
      <div style={{ fontSize: 15, fontWeight: 700 }}>{title}</div>
      {sub && <div className="dim" style={{ fontSize: 12, marginTop: 2, wordBreak: "break-all" }}>{sub}</div>}
    </div>
    {children}
  </div>
);

function Theme({ name, sub, on, children }: { name: string; sub: string; on?: boolean; children: ReactNode }) {
  return (
    <div className={on ? "down" : "up2"} style={{ width: 224, borderRadius: 22, padding: 12, opacity: on ? 1 : 0.7 }}>
      <div style={{ width: 200, height: 120, borderRadius: 14, position: "relative", overflow: "hidden" }}>{children}</div>
      <div style={{ display: "flex", alignItems: "center", gap: 8, marginTop: 10, fontSize: 15, fontWeight: 700 }}>{name}{on && <RedDot size={6} />}</div>
      <div className="dim" style={{ fontSize: 12 }}>{sub}</div>
    </div>
  );
}
const box = (s: React.CSSProperties) => <div style={{ position: "absolute", ...s }} />;

export function Settings({ c }: { c: Ctx }) {
  const [sec, setSec] = useState<Section>("appearance");
  const lines = useLog();
  const [copied, setCopied] = useState(false);
  const name = c.profile?.display_name || c.account?.username || "Guest";
  const lib = c.music.library;

  return (
    <div style={{ height: "100%", display: "grid", gridTemplateColumns: "280px minmax(0,1fr)", gap: "var(--gap)" }}>
      <section className="panel up" style={{ padding: 14, display: "flex", flexDirection: "column", gap: 4 }} aria-label="Sections">
        <div className="up2" style={{ height: 76, borderRadius: 20, display: "flex", alignItems: "center", gap: 12, padding: "0 12px", marginBottom: 18 }}>
          <Face name={name} url={c.profile?.avatar_url} size={48} grey={!c.profile?.avatar_url} />
          <div style={{ minWidth: 0 }}>
            <div className="el" style={{ fontSize: 17, fontWeight: 700 }}>{name}</div>
            <div className="dim" style={{ fontSize: 12 }}>{c.account ? "Signed in" : "Not signed in"}</div>
          </div>
        </div>
        {NAV.map(([k, icon, label]) => (
          <button key={k} className={sec === k ? "down" : "hov"} onClick={() => setSec(k)}
            style={{ height: 46, borderRadius: 15, display: "flex", alignItems: "center", gap: 12, padding: "0 14px", fontSize: 15, fontWeight: 700, color: sec === k ? "var(--ink)" : "var(--dim)", textAlign: "left" }}>
            <Icon name={icon} size={18} />{label}
          </button>
        ))}
      </section>

      <section className="panel up scroll" style={{ padding: "24px 28px" }} aria-label={sec}>
        {sec === "account" && (
          <>
            <div style={{ fontSize: 26, fontWeight: 700 }}>Account</div>
            <div className="dim" style={{ fontSize: 13, margin: "4px 0 18px" }}>Your ZYX account, shared with the phone apps.</div>
            <div style={{ display: "flex", flexDirection: "column", gap: 8 }}>
              {c.account ? (
                <>
                  <Row title="Signed in as" sub={c.account.username ? `@${c.account.username}` : name} />
                  <Row title="Sign out of this PC" sub="ZYX forgets the sign-in on this computer"><Pill icon="out" onClick={() => void c.signOut()}>Sign out</Pill></Row>
                </>
              ) : (
                <Row title="Not signed in" sub="Sign in to see Feed, Listening now and your profile"><Pill kind="white" onClick={c.askSignIn}>Sign in</Pill></Row>
              )}
            </div>
          </>
        )}
        {sec === "appearance" && (
          <>
            <div style={{ fontSize: 26, fontWeight: 700 }}>Appearance</div>
            <div className="dim" style={{ fontSize: 13, margin: "4px 0 18px" }}>Dot is the default look. The other looks come in later builds.</div>
            <div style={{ display: "flex", gap: 14, flexWrap: "wrap" }}>
              <Theme name="Dot" sub="Default" on>
                <div className="dotgrid" style={{ position: "absolute", inset: 0, background: "#0b0b0b" }} />
                {box({ left: 12, top: 12, width: 40, height: 96, borderRadius: 10, background: "#19191a" })}
                {box({ left: 60, top: 12, width: 128, height: 56, borderRadius: 10, background: "#19191a" })}
                {box({ left: 60, top: 76, width: 128, height: 32, borderRadius: 10, background: "#070707" })}
                {box({ left: 70, top: 26, width: 7, height: 7, borderRadius: 4, background: "var(--red)" })}
              </Theme>
              <Theme name="Material" sub="Your accent colour · later">
                {box({ inset: 0, background: "#1e1b24" })}
                {box({ left: 12, top: 12, width: 40, height: 96, borderRadius: 20, background: "#3a3150" })}
                {box({ left: 60, top: 12, width: 128, height: 56, borderRadius: 24, background: "#4f3d7a" })}
                {box({ left: 60, top: 76, width: 60, height: 32, borderRadius: 16, background: "#d0bcff" })}
              </Theme>
              <Theme name="Pop" sub="Raised, hard shadows · later">
                {box({ inset: 0, background: "#f4efe6" })}
                {box({ left: 12, top: 12, width: 40, height: 96, borderRadius: 10, background: "#fff", border: "2px solid #111", boxShadow: "3px 3px 0 #111" })}
                {box({ left: 62, top: 12, width: 120, height: 52, borderRadius: 10, background: "#ffd24a", border: "2px solid #111", boxShadow: "3px 3px 0 #111" })}
              </Theme>
              <Theme name="Glass" sub="Later">
                {box({ inset: 0, background: "linear-gradient(135deg,#21474f,#0e1114 70%)" })}
                {box({ left: 12, top: 12, width: 40, height: 96, borderRadius: 20, background: "rgba(255,255,255,0.14)" })}
                {box({ left: 60, top: 12, width: 128, height: 56, borderRadius: 24, background: "rgba(255,255,255,0.14)" })}
              </Theme>
            </div>
          </>
        )}
        {sec === "playback" && (
          <>
            <div style={{ fontSize: 26, fontWeight: 700 }}>Playback</div>
            <div className="dim" style={{ fontSize: 13, margin: "4px 0 18px" }}>YouTube songs play from memory while they download; nothing is saved as a file.</div>
            <div style={{ display: "flex", flexDirection: "column", gap: 8 }}>
              <Row title="Volume" sub={`${Math.round(c.music.status.volume * 100)}%`}><div style={{ width: 220, display: "flex" }}><Track label="Volume" value={c.music.status.volume} onSet={c.music.volume} /></div></Row>
              <Row title="Shuffle" sub="Pick the next song at random"><Pill onClick={() => c.music.setShuffle(!c.music.shuffle)}>{c.music.shuffle ? "On" : "Off"}</Pill></Row>
              <Row title="Repeat" sub="Off, the whole list, or the same song"><Pill onClick={() => c.music.setRepeat(c.music.repeat === "off" ? "all" : c.music.repeat === "all" ? "one" : "off")}>{c.music.repeat === "off" ? "Off" : c.music.repeat === "all" ? "All" : "One song"}</Pill></Row>
            </div>
          </>
        )}
        {sec === "folders" && (
          <>
            <div style={{ display: "flex", alignItems: "center" }}>
              <div style={{ flex: 1 }}>
                <div style={{ fontSize: 26, fontWeight: 700 }}>Music folders</div>
                <div className="dim" style={{ fontSize: 13, margin: "4px 0 18px" }}>ZYX reads songs from this folder on this PC. Nothing is uploaded.</div>
              </div>
              <Pill kind="white" icon="folder" disabled={c.music.scanning} onClick={() => void c.music.pickFolder()}>{lib.folder ? "Change folder" : "Choose folder"}</Pill>
            </div>
            <div style={{ display: "flex", flexDirection: "column", gap: 8 }}>
              {lib.folder ? (
                <Row title={lib.folder} sub={`${lib.tracks.length} songs`}><Pill icon="refresh" disabled={c.music.scanning} onClick={() => void c.music.rescan()}>{c.music.scanning ? "Reading" : "Read again"}</Pill></Row>
              ) : <Row title="No folder yet" sub="Choose the folder you keep your songs in" />}
            </div>
          </>
        )}
        {sec === "log" && (
          <>
            <div style={{ display: "flex", alignItems: "center", gap: 10 }}>
              <div style={{ flex: 1 }}>
                <div style={{ fontSize: 26, fontWeight: 700 }}>Log</div>
                <div className="dim" style={{ fontSize: 13, margin: "4px 0 18px" }}>Copy this and send it when something goes wrong.</div>
              </div>
              <Pill kind="white" onClick={async () => { try { await navigator.clipboard.writeText(logText()); setCopied(true); } catch { setCopied(false); } }}>{copied ? "Copied" : "Copy all"}</Pill>
            </div>
            <pre className="down" style={{ margin: 0, borderRadius: 18, padding: 16, minHeight: 300, fontFamily: "Consolas, monospace", fontSize: 12, lineHeight: 1.5, color: "var(--dim)", whiteSpace: "pre-wrap", wordBreak: "break-all", userSelect: "text", cursor: "text" }}>
              {lines.length ? lines.join("\n") : "Nothing yet. Press play on a song, then open this again."}
            </pre>
          </>
        )}
        {sec === "about" && (
          <>
            <div style={{ fontSize: 26, fontWeight: 700 }}>About</div>
            <div className="dim" style={{ fontSize: 13, margin: "4px 0 18px" }}>ZYX for Windows, test build.</div>
            <Row title="Version" sub="0.1.0 · Dot" />
          </>
        )}
      </section>
    </div>
  );
}
