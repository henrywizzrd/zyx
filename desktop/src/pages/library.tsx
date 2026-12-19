import { useMemo, useState } from "react";
import { isYouTubeId, phoneItem, timeAgoShort, type Ctx, type PhoneTrack } from "../data";
import { Icon } from "../icons";
import { clock, localItem, playCounts, recentItems, type Item } from "../music";
import { Art, Face, Note, Pill, RedDot, Round, Track as Bar, Tray } from "../ui";
import { groupBy } from "./home";

type Source = { kind: "pc" } | { kind: "liked" } | { kind: "list"; id: string };

function PhoneSongs({ c, title, sub, list }: { c: Ctx; title: string; sub: string; list: PhoneTrack[] }) {
  const playable = list.filter((t) => isYouTubeId(t.id));
  const items: Item[] = playable.map(phoneItem);
  const cur = c.music.current?.key;
  return (
    <section className="panel up" style={{ flex: 1, minHeight: 0, display: "flex", flexDirection: "column" }} aria-label={title}>
      <div style={{ display: "flex", alignItems: "center", gap: 12, padding: "20px 20px 12px 24px" }}>
        <div style={{ flex: 1, minWidth: 0 }}>
          <div className="h1 el">{title}</div>
          <div className="dim el" style={{ fontSize: 13, marginTop: 2 }}>{sub}</div>
        </div>
        <Pill kind="white" icon="play" disabled={!items.length} onClick={() => c.music.start(items, 0)}>Play all</Pill>
        <Round icon="shuffle" label="Shuffle" disabled={!items.length} onClick={() => { c.music.setShuffle(true); c.music.start(items, Math.floor(Math.random() * items.length)); }} />
      </div>
      <div className="down scroll" style={{ flex: 1, minHeight: 0, margin: "0 14px 14px", borderRadius: 22, padding: "6px 8px" }}>
        {list.map((t, i) => {
          const yt = isYouTubeId(t.id);
          const on = cur === `yt:${t.id}`;
          return (
            <button key={`${t.id}-${i}`} disabled={!yt} className={`hov ${on ? "up2" : ""}`} onClick={() => c.music.start(items, items.findIndex((x) => x.youtube === t.id))}
              style={{ width: "100%", height: 52, borderRadius: 16, display: "flex", alignItems: "center", gap: 14, padding: "0 14px", textAlign: "left", opacity: yt ? 1 : 0.5 }}>
              <span className={on ? "" : "dim"} style={{ width: 28, fontSize: 13, fontWeight: 700 }}>{i + 1}</span>
              <Art src={t.thumb} seed={i} size={40} r={10} />
              <div style={{ flex: 1, minWidth: 0 }}>
                <div style={{ display: "flex", alignItems: "center", gap: 8 }}><span className="el" style={{ fontSize: 15, fontWeight: 700 }}>{t.title}</span>{on && <RedDot size={6} />}</div>
                <div className="el dim" style={{ fontSize: 12 }}>{t.artist || "Unknown artist"}</div>
              </div>
              <span className="el dim" style={{ width: 180, fontSize: 13 }}>{yt ? t.album ?? "" : "On your phone only"}</span>
              <span className="dim num" style={{ width: 44, textAlign: "right", fontSize: 13 }}>{t.seconds ? clock(t.seconds) : ""}</span>
            </button>
          );
        })}
        {!list.length && <Note>Nothing in this list yet.</Note>}
      </div>
    </section>
  );
}

export function Library({ c }: { c: Ctx }) {
  const [src, setSrc] = useState<Source>({ kind: "pc" });
  const ph = c.phone.data;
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
          <div className="dim" style={{ fontSize: 16, fontWeight: 700, color: "var(--ink)", padding: "0 6px" }}>{ph && ph.total ? "Your library" : "On this PC"}</div>
          <div style={{ display: "flex", gap: 10 }}>
            {(ph && ph.total ? [[String(ph.liked.length), "liked"], [String(ph.playlists.length), "playlists"], [String(tracks.length), "on this PC"]] : [[String(tracks.length), "songs"], [String(albums.length), "albums"], [String(hours), "played"]]).map(([n, l]) => (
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

        <div className="panel up" style={{ flex: "none", padding: "14px 14px 14px 20px", display: "flex", alignItems: "center", gap: 10, overflowX: "auto" }}>
          <span style={{ fontSize: 16, fontWeight: 700, marginRight: 6, flex: "none" }}>Lists</span>
          <SrcTile on={src.kind === "pc"} title="This PC" sub={`${tracks.length} songs`} icon="folder" onClick={() => setSrc({ kind: "pc" })} />
          {ph && ph.liked.length > 0 && <SrcTile on={src.kind === "liked"} title="Liked Songs" sub={`${ph.liked.length} songs`} heart onClick={() => setSrc({ kind: "liked" })} />}
          {ph?.playlists.map((p) => (
            <SrcTile key={p.id} on={src.kind === "list" && src.id === p.id} title={p.title} sub={`${p.tracks.length} songs`} art={p.cover ?? p.tracks[0]?.thumb} onClick={() => setSrc({ kind: "list", id: p.id })} />
          ))}
          {c.account && c.phone.loading && !ph && <span className="dim" style={{ fontSize: 13 }}>Getting your library from the phone</span>}
          {c.account && c.phone.error && <Pill h={34} onClick={c.retryPhone}>Couldn't get the phone library · Try again</Pill>}
          {!c.account && <Pill h={34} onClick={c.askSignIn}>Sign in to bring your phone library</Pill>}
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

        {src.kind === "liked" && ph ? <PhoneSongs c={c} title="Liked Songs" sub={`From your phone · backed up ${timeAgoShort(ph.updated)}`} list={ph.liked} />
          : src.kind === "list" && ph?.playlists.find((p) => p.id === src.id) ? (() => { const p = ph!.playlists.find((x) => x.id === src.id)!; return <PhoneSongs c={c} title={p.title} sub={p.description || `From your phone · backed up ${timeAgoShort(ph!.updated)}`} list={p.tracks} />; })()
          : <section className="panel up" style={{ flex: 1, minHeight: 0, display: "flex", flexDirection: "column" }} aria-label="Songs">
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
        </section>}
      </div>
    </div>
  );
}

function SrcTile({ on, title, sub, icon, heart, art, onClick }: { on: boolean; title: string; sub: string; icon?: string; heart?: boolean; art?: string | null; onClick: () => void }) {
  return (
    <button type="button" onClick={onClick} className={`press ${on ? "up2" : "down"}`} style={{ flex: "none", width: 210, height: 60, borderRadius: 18, display: "flex", alignItems: "center", gap: 10, padding: "0 12px 0 6px", textAlign: "left" }}>
      {heart ? <div style={{ width: 48, height: 48, borderRadius: 12, background: "#5B3FD0", color: "#fff", display: "flex", alignItems: "center", justifyContent: "center", flex: "none" }}><Icon name="heart" size={20} /></div>
        : icon ? <div className="up2" style={{ width: 48, height: 48, borderRadius: 12, display: "flex", alignItems: "center", justifyContent: "center", flex: "none" }}><Icon name={icon} size={20} /></div>
        : <Art src={art} seed={title.length} size={48} r={12} />}
      <div style={{ minWidth: 0 }}>
        <div className="el" style={{ fontSize: 14, fontWeight: 700 }}>{title}</div>
        <div className="dim el" style={{ fontSize: 12 }}>{sub}</div>
      </div>
    </button>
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
