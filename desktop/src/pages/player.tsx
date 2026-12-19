import type { Ctx } from "../data";
import { clock } from "../music";
import { Smoke } from "../smoke";
import { Art, Note, Pill, RedDot, Round, Tray } from "../ui";

export function Player({ c, tab, onClose }: { c: Ctx; tab: "lyrics" | "queue"; onClose: () => void }) {
  const m = c.music;
  const shown = m.loading ?? m.current;
  const q = m.queue;
  const after = q.map((it, i) => ({ it, i })).filter(({ i }) => i > m.index);
  return (
    <section className="panel" aria-label="Player" style={{ height: "100%", background: "#0e1114", boxShadow: "inset 0 0 0 1px rgba(255,255,255,0.05), 0 12px 24px rgba(0,0,0,0.6)" }}>
      <Smoke />
      <div style={{ position: "absolute", left: 22, top: 20 }}>
        <Round icon="down" label="Close player" onClick={onClose} style={{ background: "#19191a" }} />
      </div>
      <div style={{ position: "absolute", inset: 0, display: "grid", gridTemplateColumns: "minmax(0,46fr) minmax(0,54fr)", alignItems: "center", padding: "40px 40px 40px 80px", gap: 60 }}>
        <div style={{ display: "flex", flexDirection: "column", alignItems: "center", minWidth: 0 }}>
          <div style={{ borderRadius: 36, boxShadow: "0 30px 60px rgba(0,0,0,0.45)" }}>
            <Art src={shown?.art} path={shown?.path} size={Math.min(440, Math.round(window.innerHeight * 0.48))} r={36} />
          </div>
          <div className="el" style={{ fontSize: 32, fontWeight: 700, marginTop: 26, maxWidth: "100%", textAlign: "center" }}>{shown?.title ?? "Nothing playing"}</div>
          <div className="el" style={{ fontSize: 18, color: "rgba(242,242,239,0.7)", marginTop: 4, maxWidth: "100%" }}>{shown ? (m.loading ? "Getting the song" : shown.artist || "Unknown artist") : "Pick a song to start"}</div>
          {m.error && <div style={{ fontSize: 13, color: "#F09A8C", marginTop: 10, textAlign: "center" }}>{m.error}</div>}
        </div>
        <div className="panel" style={{ height: "100%", maxHeight: 700, background: "rgba(14,14,14,0.82)", boxShadow: "inset 0 1px 0 rgba(255,255,255,0.1), 0 20px 40px rgba(0,0,0,0.5)", borderRadius: 28, display: "flex", flexDirection: "column" }}>
          <div style={{ display: "flex", alignItems: "flex-end", gap: 12, padding: "22px 24px 14px" }}>
            <div style={{ flex: 1, minWidth: 0 }}>
              <div style={{ fontSize: 28, fontWeight: 700 }}>Up next</div>
              <div className="dim" style={{ fontSize: 14, marginTop: 2 }}>{after.length} songs{tab === "lyrics" ? " · no lyrics for this song yet" : ""}</div>
            </div>
            <Pill h={34} disabled={!after.length} onClick={m.clearQueue}>Clear</Pill>
          </div>
          <div className="down scroll" style={{ flex: 1, minHeight: 0, margin: "0 14px 14px", borderRadius: 22, padding: 8, display: "flex", flexDirection: "column", gap: 6 }}>
            {after.length ? after.map(({ it, i }, k) => (
              <button key={`${it.key}-${i}`} className={`hov ${k === 0 ? "up2" : ""}`} onClick={() => m.playIndex(i)}
                style={{ minHeight: 62, borderRadius: 18, display: "flex", alignItems: "center", gap: 14, padding: "0 14px 0 8px", textAlign: "left", flex: "none" }}>
                <Tray pad={4} r={14}><Art src={it.art} path={it.path} seed={i} size={42} r={11} /></Tray>
                <div style={{ flex: 1, minWidth: 0 }}>
                  <div className="el" style={{ fontSize: 16, fontWeight: 700 }}>{it.title}</div>
                  <div className="el dim" style={{ fontSize: 13 }}>{it.artist || "Unknown artist"}</div>
                </div>
                {k === 0 && <span style={{ fontSize: 12, fontWeight: 700, display: "flex", alignItems: "center", gap: 6 }}><RedDot size={6} />Next</span>}
                <span className="dim num" style={{ fontSize: 13, width: 40, textAlign: "right" }}>{it.seconds ? clock(it.seconds) : ""}</span>
              </button>
            )) : <Note>Nothing after this song. Play a list, an album or the chart to fill the queue.</Note>}
          </div>
        </div>
      </div>
    </section>
  );
}
