import { useMemo, useState } from "react";
import type { Ctx } from "../data";
import { Icon } from "../icons";
import { clock, localItem, playCounts, recentItems } from "../music";
import { Art, Face, Note, Pill, RedDot, Round, Track as Bar, Tray } from "../ui";
import { groupBy } from "./home";

export function Library({ c }: { c: Ctx }) {
  const tracks = c.music.library.tracks;
  const [q, setQ] = useState("");
  const [sort, setSort] = useState<"own" | "az">("own");
  const albums = useMemo(() => groupBy(tracks, (t) => t.album), [tracks]);
  const counts = useMemo(() => playCounts(), [c.music.current?.key]);
  const hours = useMemo(() => recentItems().length, [c.music.current?.key]);
  const shown = useMemo(() => {
    const needle = q.trim().toLowerCase();
    let list = needle ? tracks.filter((t) => `${t.title} ${t.artist} ${t.album}`.toLowerCase().includes(needle)) : tracks;
    if (sort === "az") list = [...list].sort((a, b) => a.title.localeCompare(b.title));
    return list;
  }, [tracks, q, sort]);
  const items = shown.map(localItem);
  const most = useMemo(() => [...tracks].filter((t) => counts[t.path]).sort((a, b) => (counts[b.path] ?? 0) - (counts[a.path] ?? 0)).slice(0, 4), [tracks, counts]);
  const latest = tracks.slice(-4).reverse();
  const cur = c.music.current;
  const name = c.profile?.display_name || c.account?.username || "Guest";
  const st = c.music.status;

  return (
    <div style={{ height: "100%", display: "grid", gridTemplateColumns: "372px minmax(0,1fr)", gap: "var(--gap)" }}>
      <section className="panel up" style={{ display: "flex", flexDirection: "column", alignItems: "center" }} aria-label="Profile">
        <div style={{ position: "absolute", left: 10, right: 10, top: 10, height: 330, borderRadius: 20, background: "#151515", backgroundImage: "repeating-radial-gradient(circle at 68% 46%, rgba(255,255,255,0.055) 0 1px, transparent 1px 9px)", boxShadow: "inset 0 0 0 1px rgba(255,255,255,0.06)" }} />
        <div style={{ position: "relative", marginTop: 40, border: "3px solid var(--ink)", borderRadius: 60 }}>
          <Face name={name} url={c.profile?.avatar_url} color={c.profile?.avatar_color} size={106} grey={!c.profile?.avatar_url} />
        </div>
        <div style={{ position: "relative", display: "flex", alignItems: "baseline", gap: 8, marginTop: 12 }}>
          <span style={{ fontSize: 32, fontWeight: 700 }}>{name}</span>
          {c.profile?.tag && <span className="faint" style={{ fontSize: 14 }}>#{c.profile.tag}</span>}
        </div>
        {cur && <div style={{ position: "relative", display: "flex", alignItems: "center", gap: 8, fontSize: 14, marginTop: 4 }}><RedDot />Last played · {cur.title}</div>}
        {!c.account && <div style={{ position: "relative", marginTop: 14 }}><Pill kind="white" onClick={c.askSignIn}>Sign in</Pill></div>}
        <div style={{ position: "relative", width: "100%", padding: "0 16px", marginTop: "auto", display: "flex", flexDirection: "column", gap: 12, paddingBottom: 16 }}>
          <div className="dim" style={{ fontSize: 16, fontWeight: 700, color: "var(--ink)", padding: "0 6px" }}>On this PC</div>
          <div style={{ display: "flex", gap: 10 }}>
            {[[String(tracks.length), "songs"], [String(albums.length), "albums"], [String(hours), "played"]].map(([n, l]) => (
              <div key={l} className="down" style={{ flex: 1, height: 74, borderRadius: 18, display: "flex", flexDirection: "column", alignItems: "center", justifyContent: "center" }}>
                <span className="num" style={{ fontSize: 22, fontWeight: 700 }}>{n}</span>
                <span className="dim" style={{ fontSize: 12 }}>{l}</span>
              </div>
            ))}
          </div>
          <Pill h={46} onClick={() => c.go("settings")} style={{ justifyContent: "center" }}>{c.account ? "Account and settings" : "Settings"}</Pill>
        </div>
      </section>

      <div style={{ display: "flex", flexDirection: "column", gap: "var(--gap)", minHeight: 0 }}>
        <div className="panel up" style={{ height: 60, borderRadius: 30, display: "flex", alignItems: "center", gap: 10, padding: "0 10px 0 12px", flex: "none" }}>
          <label className="down" style={{ flex: 1, height: 40, borderRadius: 20, display: "flex", alignItems: "center", gap: 10, padding: "0 16px", color: "var(--dim)" }}>
            <Icon name="search" size={18} />
            <input className="field" placeholder="Search your music" value={q} onChange={(e) => setQ(e.target.value)} />
          </label>
          <Round icon="folder" kind="white" label="Choose music folder" onClick={() => void c.music.pickFolder()} />
          <Round label="Sort" onClick={() => setSort(sort === "own" ? "az" : "own")}><span style={{ fontSize: 12, fontWeight: 700 }}>{sort === "az" ? "A–Z" : "123"}</span></Round>
        </div>

        {cur && (
          <div className="panel up" style={{ height: 104, display: "flex", alignItems: "center", gap: 18, padding: "0 20px 0 12px", flex: "none" }}>
            <Tray pad={6} r={20}><Art src={cur.art} path={cur.path} size={68} r={14} /></Tray>
            <div style={{ flex: 1, minWidth: 0 }}>
              <div className="dim" style={{ fontSize: 13 }}>Continue</div>
              <div className="el" style={{ fontSize: 22, fontWeight: 700, marginTop: 2 }}>{cur.title}</div>
              <div style={{ display: "flex", alignItems: "center", gap: 14, marginTop: 6 }}>
                <Bar label="Progress" value={st.duration ? st.position / st.duration : 0} h={6} />
                <span className="dim num" style={{ fontSize: 12 }}>{clock(st.position)} / {clock(st.duration || cur.seconds || 0)}</span>
              </div>
            </div>
            <Round icon={st.paused ? "play" : "pause"} kind="white" size={56} label={st.paused ? "Play" : "Pause"} onClick={() => void c.music.toggle()} />
          </div>
        )}

        <section className="panel up" style={{ flex: 1, minHeight: 0, display: "flex", flexDirection: "column" }} aria-label="Songs">
          <div style={{ display: "flex", alignItems: "center", gap: 12, padding: "20px 20px 12px 24px" }}>
            <div style={{ flex: 1, minWidth: 0 }}>
              <div className="h1">Your music</div>
              <div className="dim el" style={{ fontSize: 13, marginTop: 2 }}>{c.music.library.folder ? `${tracks.length} songs · ${c.music.library.folder}` : "No folder chosen yet"}</div>
            </div>
            <Pill kind="white" icon="play" disabled={!items.length} onClick={() => c.music.start(items, 0)}>Play all</Pill>
            <Round icon="shuffle" label="Shuffle" disabled={!items.length} onClick={() => { c.music.setShuffle(true); c.music.start(items, Math.floor(Math.random() * items.length)); }} />
          </div>
          {tracks.length ? (
            <div style={{ flex: 1, minHeight: 0, display: "grid", gridTemplateColumns: "minmax(0,1fr) 300px", gap: 14, padding: "0 14px 14px" }}>
              <div className="down scroll" style={{ borderRadius: 22, padding: "6px 8px" }}>
                {shown.map((t, i) => {
                  const on = t.path === cur?.key;
                  return (
                    <button key={t.path} className={`hov ${on ? "up2" : ""}`} onDoubleClick={() => c.music.start(items, i)} onClick={() => c.music.start(items, i)}
                      style={{ width: "100%", height: 52, borderRadius: 16, display: "flex", alignItems: "center", gap: 14, padding: "0 14px", textAlign: "left" }}>
                      <span className={on ? "" : "dim"} style={{ width: 28, fontSize: 13, fontWeight: 700 }}>{i + 1}</span>
                      <Art path={t.path} seed={i} size={40} r={10} />
                      <div style={{ flex: 1, minWidth: 0 }}>
                        <div style={{ display: "flex", alignItems: "center", gap: 8 }}><span className="el" style={{ fontSize: 15, fontWeight: 700 }}>{t.title}</span>{on && <RedDot size={6} />}</div>
                        <div className="el dim" style={{ fontSize: 12 }}>{t.artist || "Unknown artist"}</div>
                      </div>
                      <span className="el dim" style={{ width: 180, fontSize: 13 }}>{t.album}</span>
                      <span className="dim num" style={{ width: 44, textAlign: "right", fontSize: 13 }}>{clock(t.seconds)}</span>
                    </button>
                  );
                })}
                {!shown.length && <Note>No song matches “{q}”.</Note>}
              </div>
              <div style={{ display: "flex", flexDirection: "column", gap: 14, minHeight: 0, overflow: "hidden" }}>
                <Side title="Most played" list={most.map((t) => ({ t, extra: `${counts[t.path]}×` }))} empty="Play a few songs first." onPlay={(p) => c.music.start([localItem(p)], 0)} />
                <Side title="Recently added" list={latest.map((t) => ({ t, extra: clock(t.seconds) }))} empty="" onPlay={(p) => c.music.start([localItem(p)], 0)} />
              </div>
            </div>
          ) : (
            <div style={{ padding: "0 24px" }}>
              <Note>Pick the folder you keep your songs in. MP3, M4A, FLAC, WAV, OGG, AIFF and ALAC, up to 6 folders deep.</Note>
              <Pill kind="white" icon="folder" disabled={c.music.scanning} onClick={() => void c.music.pickFolder()}>{c.music.scanning ? "Reading your music" : "Choose music folder"}</Pill>
            </div>
          )}
        </section>
      </div>
    </div>
  );
}

function Side({ title, list, empty, onPlay }: { title: string; list: { t: import("../music").Track; extra: string }[]; empty: string; onPlay: (t: import("../music").Track) => void }) {
  return (
    <div>
      <div style={{ fontSize: 16, fontWeight: 700, padding: "6px 6px 10px" }}>{title}</div>
      <div style={{ display: "flex", flexDirection: "column", gap: 6 }}>
        {list.map(({ t, extra }, k) => (
          <button key={t.path} className="down press" onClick={() => onPlay(t)} style={{ height: 52, borderRadius: 14, display: "flex", alignItems: "center", gap: 10, padding: "0 12px 0 6px", textAlign: "left" }}>
            <Art path={t.path} seed={k + 3} size={40} r={10} />
            <div style={{ flex: 1, minWidth: 0 }}>
              <div className="el" style={{ fontSize: 14, fontWeight: 700 }}>{t.title}</div>
              <div className="el dim" style={{ fontSize: 11 }}>{t.artist || "Unknown artist"}</div>
            </div>
            <span className="faint num" style={{ fontSize: 12 }}>{extra}</span>
          </button>
        ))}
        {!list.length && empty && <Note>{empty}</Note>}
      </div>
    </div>
  );
}
