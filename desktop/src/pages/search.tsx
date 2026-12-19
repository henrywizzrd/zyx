import { useEffect, useMemo, useRef, useState } from "react";
import { countryName } from "../api";
import { cleanError, type Ctx } from "../data";
import { Icon } from "../icons";
import type { Item } from "../music";
import type { Found } from "../youtube";
import { Art, Face, Head, Note, Pill, RedDot, Round, Switch, Tray } from "../ui";
import { groupBy } from "./home";

const RECENT = "zyx.searches";
const readRecent = (): string[] => {
  try {
    return JSON.parse(localStorage.getItem(RECENT) || "[]") as string[];
  } catch {
    return [];
  }
};
const saveRecent = (list: string[]) => {
  try {
    localStorage.setItem(RECENT, JSON.stringify(list.slice(0, 12)));
  } catch {
    /* not kept */
  }
};

type Music = { songs: Found[]; artists: Found[]; albums: Found[]; playlists: Found[] };
const asItem = (f: Found): Item => ({ key: `yt:${f.id}`, title: f.title, artist: f.sub.split(" · ")[0] ?? "", art: f.art, youtube: f.id, seconds: f.seconds });

export function Search({ c }: { c: Ctx }) {
  const [q, setQ] = useState("");
  const [src, setSrc] = useState<"music" | "youtube">("music");
  const [recent, setRecent] = useState(readRecent);
  const [music, setMusic] = useState<Music | null>(null);
  const [videos, setVideos] = useState<Found[] | null>(null);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const ask = useRef(0);
  const query = q.trim();
  const trending = (c.chart.data?.songs ?? []).slice(0, 10).map((s) => s.title);
  const artists = useMemo(() => groupBy(c.music.library.tracks, (t) => t.artist).slice(0, 7), [c.music.library.tracks]);

  useEffect(() => {
    if (!query) {
      setMusic(null);
      setVideos(null);
      setError("");
      return;
    }
    const mine = ++ask.current;
    const id = window.setTimeout(async () => {
      setBusy(true);
      setError("");
      try {
        const yt = await import("../youtube");
        if (src === "music") {
          const r = await yt.searchMusic(query);
          if (mine === ask.current) setMusic(r);
        } else {
          const r = await yt.searchVideos(query);
          if (mine === ask.current) setVideos(r);
        }
      } catch (e) {
        if (mine === ask.current) setError(cleanError(e));
      } finally {
        if (mine === ask.current) setBusy(false);
      }
    }, 450);
    return () => window.clearTimeout(id);
  }, [query, src]);

  const keep = (text: string) => {
    const t = text.trim();
    if (!t) return;
    const list = [t, ...recent.filter((r) => r !== t)];
    setRecent(list);
    saveRecent(list);
  };
  const playSongs = (list: Found[], i: number) => {
    keep(query);
    c.music.start(list.map(asItem), i);
  };
  const playAlbum = async (f: Found) => {
    keep(query);
    try {
      const { albumSongs } = await import("../youtube");
      const songs = await albumSongs(f.id);
      if (!songs.length) throw new Error("This album has no songs to play");
      c.music.start(songs.map(asItem), 0);
    } catch (e) {
      c.toast(cleanError(e));
    }
  };

  const top = music?.songs[0];

  return (
    <div style={{ height: "100%", display: "flex", flexDirection: "column", gap: "var(--gap)" }}>
      <div className="panel up" style={{ height: 84, borderRadius: 42, display: "flex", alignItems: "center", gap: 14, padding: "0 14px", flex: "none" }}>
        <label className="down" style={{ flex: 1, height: 56, borderRadius: 28, display: "flex", alignItems: "center", gap: 14, padding: "0 14px 0 20px", color: "var(--dim)" }}>
          <Icon name="search" size={22} />
          <input id="zyx-search" className="field" style={{ fontSize: 20 }} autoFocus placeholder={src === "music" ? "Search YouTube Music" : "Search YouTube"}
            value={q} onChange={(e) => setQ(e.target.value)} onKeyDown={(e) => { if (e.key === "Enter") keep(q); }} />
          {q ? <Round icon="close" size={30} label="Clear" onClick={() => setQ("")} /> : <span className="up2" style={{ height: 28, padding: "0 10px", borderRadius: 8, display: "flex", alignItems: "center", fontSize: 12 }}>Ctrl K</span>}
        </label>
        <Switch items={[["music", "YouTube Music"], ["youtube", "YouTube"]]} value={src} onChange={setSrc} h={44} />
      </div>

      {!query ? (
        <div style={{ flex: 1, minHeight: 0, display: "grid", gridTemplateColumns: "520px minmax(0,1fr)", gap: "var(--gap)" }}>
          <section className="panel up" style={{ display: "flex", flexDirection: "column" }} aria-label="Recent searches">
            <Head title="Recent searches" right={<Pill h={32} disabled={!recent.length} onClick={() => { setRecent([]); saveRecent([]); }}>Delete all</Pill>} />
            <div className="down scroll" style={{ flex: 1, minHeight: 0, margin: "0 14px 14px", borderRadius: 22, padding: 8 }}>
              {recent.map((r) => (
                <div key={r} className="hov" style={{ height: 52, borderRadius: 14, display: "flex", alignItems: "center", gap: 14, padding: "0 10px 0 14px" }}>
                  <button style={{ flex: 1, display: "flex", alignItems: "center", gap: 14, textAlign: "left", height: "100%" }} onClick={() => setQ(r)}>
                    <span className="dim"><Icon name="repeat" size={17} /></span><span className="el" style={{ fontSize: 15 }}>{r}</span>
                  </button>
                  <Round icon="close" size={30} kind="plain" label={`Remove ${r}`} onClick={() => { const l = recent.filter((x) => x !== r); setRecent(l); saveRecent(l); }} />
                </div>
              ))}
              {!recent.length && <Note>Nothing here</Note>}
            </div>
          </section>
          <section className="panel up scroll" aria-label="Suggestions">
            <Head title={`Trending in ${countryName(c.where)}`} dot />
            <div style={{ padding: "0 22px", display: "grid", gridTemplateColumns: "1fr 1fr", gap: "10px 12px" }}>
              {trending.map((t, k) => (
                <button key={t} className="up2 press" onClick={() => setQ(t)} style={{ height: 50, borderRadius: 16, display: "flex", alignItems: "center", gap: 14, padding: "0 16px", textAlign: "left", minWidth: 0 }}>
                  <span className="num" style={{ width: 18, fontSize: 15, fontWeight: 700, color: k < 3 ? "var(--ink)" : "var(--faint)" }}>{k + 1}</span>
                  <span className="el" style={{ fontSize: 15, fontWeight: 700 }}>{t}</span>
                </button>
              ))}
            </div>
            {artists.length > 0 && (
              <>
                <Head title="Your artists" />
                <div style={{ padding: "0 22px 22px", display: "flex", gap: 12, flexWrap: "wrap" }}>
                  {artists.map((g) => (
                    <button key={g.name} className="press" onClick={() => setQ(g.name)} style={{ width: 96, display: "flex", flexDirection: "column", alignItems: "center", gap: 8 }}>
                      <div className="down" style={{ width: 84, height: 84, borderRadius: 42, display: "flex", alignItems: "center", justifyContent: "center" }}><Face name={g.name} size={72} /></div>
                      <span className="el" style={{ fontSize: 13, fontWeight: 700, maxWidth: 96 }}>{g.name}</span>
                    </button>
                  ))}
                </div>
              </>
            )}
          </section>
        </div>
      ) : src === "youtube" ? (
        <section className="panel up scroll" style={{ flex: 1, minHeight: 0 }} aria-label="Videos">
          <Head title="Videos" sub="Plays the sound only; the picture is not shown" />
          <div style={{ padding: "0 22px 22px", display: "grid", gridTemplateColumns: "repeat(auto-fill, minmax(280px, 1fr))", gap: 18 }}>
            {(videos ?? []).map((v, i) => (
              <button key={v.id} className="press" onClick={() => playSongs(videos ?? [], i)} style={{ textAlign: "left", minWidth: 0 }}>
                <div className="down" style={{ position: "relative", borderRadius: 18, padding: 6 }}>
                  <div style={{ aspectRatio: "16 / 9", borderRadius: 13, overflow: "hidden", background: "#222" }}>{v.art && <img src={v.art} alt="" style={{ width: "100%", height: "100%", objectFit: "cover" }} />}</div>
                  {v.time && <span style={{ position: "absolute", right: 14, bottom: 14, padding: "3px 8px", borderRadius: 8, background: "rgba(0,0,0,0.75)", fontSize: 12, color: "#fff" }}>{v.time}</span>}
                </div>
                <div style={{ padding: "10px 4px 0" }}>
                  <div style={{ fontSize: 15, fontWeight: 700, display: "-webkit-box", WebkitLineClamp: 2, WebkitBoxOrient: "vertical", overflow: "hidden" }}>{v.title}</div>
                  <div className="el dim" style={{ fontSize: 12, marginTop: 2 }}>{v.sub}</div>
                </div>
              </button>
            ))}
          </div>
          {busy && !videos && <div style={{ padding: "0 22px" }}><Note>Searching</Note></div>}
          {error && <div style={{ padding: "0 22px" }}><Note>{error}</Note></div>}
        </section>
      ) : (
        <div style={{ flex: 1, minHeight: 0, display: "grid", gridTemplateColumns: "600px minmax(0,1fr)", gridTemplateRows: "minmax(0,404px) minmax(0,1fr)", gap: "var(--gap)" }}>
          <section className="panel up" aria-label="Top result" style={{ padding: 20 }}>
            <div className="h1" style={{ fontSize: 18, marginBottom: 14 }}>Top result</div>
            {top ? (
              <div style={{ display: "flex", gap: 26 }}>
                <Tray pad={8} r={28}><Art src={top.art} size={264} r={22} /></Tray>
                <div style={{ minWidth: 0, display: "flex", flexDirection: "column", paddingTop: 18 }}>
                  <span className="dim" style={{ fontSize: 12 }}>Song</span>
                  <span style={{ fontSize: 32, fontWeight: 700, letterSpacing: -1, marginTop: 4, display: "-webkit-box", WebkitLineClamp: 3, WebkitBoxOrient: "vertical", overflow: "hidden" }}>{top.title}</span>
                  <span className="dim el" style={{ fontSize: 14, marginTop: 4 }}>{[top.sub, top.time].filter(Boolean).join(" · ")}</span>
                  <div style={{ display: "flex", gap: 10, marginTop: "auto", marginBottom: 18 }}>
                    <Pill kind="white" icon="play" h={44} onClick={() => playSongs(music?.songs ?? [], 0)}>Play</Pill>
                    <Round icon="plus" size={44} label="Play next" onClick={() => { c.music.addNext(asItem(top)); c.toast(`${top.title} plays next`); }} />
                  </div>
                </div>
              </div>
            ) : <Note>{busy ? "Searching" : error || "No songs found."}</Note>}
          </section>
          <section className="panel up" style={{ display: "flex", flexDirection: "column" }} aria-label="Songs">
            <Head title="Songs" />
            <div className="scroll" style={{ padding: "0 14px 14px", display: "flex", flexDirection: "column", gap: 6 }}>
              {(music?.songs ?? []).map((s, i) => {
                const on = c.music.current?.key === `yt:${s.id}`;
                return (
                  <button key={s.id} className={`press ${on ? "up2" : "down"}`} onClick={() => playSongs(music?.songs ?? [], i)} style={{ minHeight: 54, borderRadius: 14, display: "flex", alignItems: "center", gap: 12, padding: "0 14px 0 6px", textAlign: "left", flex: "none" }}>
                    <Art src={s.art} seed={i} size={42} r={10} />
                    <div style={{ flex: 1, minWidth: 0 }}>
                      <div style={{ display: "flex", alignItems: "center", gap: 8 }}><span className="el" style={{ fontSize: 15, fontWeight: 700 }}>{s.title}</span>{on && <RedDot size={6} />}</div>
                      <div className="el dim" style={{ fontSize: 12 }}>{s.sub}</div>
                    </div>
                    <span className="dim num" style={{ fontSize: 13 }}>{s.time}</span>
                  </button>
                );
              })}
            </div>
          </section>
          <section className="panel up" style={{ display: "flex", flexDirection: "column" }} aria-label="Artists">
            <Head title="Artists" sub="Playing an artist plays their top songs" />
            <div style={{ padding: "0 22px", display: "flex", gap: 16, flexWrap: "wrap" }}>
              {(music?.artists ?? []).slice(0, 3).map((a) => (
                <button key={a.id} className="press" onClick={() => setQ(a.title)} style={{ width: 120, display: "flex", flexDirection: "column", alignItems: "center", gap: 8 }}>
                  <div className="down" style={{ width: 104, height: 104, borderRadius: 52, display: "flex", alignItems: "center", justifyContent: "center", overflow: "hidden" }}>
                    {a.art ? <img src={a.art} alt="" style={{ width: 92, height: 92, borderRadius: 46, objectFit: "cover" }} /> : <Face name={a.title} size={92} />}
                  </div>
                  <span className="el" style={{ fontSize: 14, fontWeight: 700, maxWidth: 120 }}>{a.title}</span>
                  <span className="dim el" style={{ fontSize: 12, maxWidth: 120 }}>{a.sub}</span>
                </button>
              ))}
            </div>
          </section>
          <section className="panel up" style={{ display: "flex", flexDirection: "column" }} aria-label="Albums">
            <Head title="Albums and playlists" />
            <div style={{ padding: "0 22px 22px", display: "grid", gridTemplateColumns: "repeat(4, minmax(0,1fr))", gap: 14 }}>
              {[...(music?.albums ?? []), ...(music?.playlists ?? [])].slice(0, 4).map((a, k) => (
                <button key={a.id} className="down press" onClick={() => (a.kind === "album" ? void playAlbum(a) : c.toast("Playlists from YouTube Music open in a later build"))} style={{ borderRadius: 18, padding: 6, textAlign: "left", minWidth: 0 }}>
                  <div style={{ aspectRatio: "1 / 1", width: "100%" }}><Art src={a.art} seed={k} fill size={120} r={13} /></div>
                  <div style={{ padding: "8px 4px 2px" }}>
                    <div className="el" style={{ fontSize: 14, fontWeight: 700 }}>{a.title}</div>
                    <div className="el dim" style={{ fontSize: 12 }}>{a.sub || (a.kind === "album" ? "Album" : "Playlist")}</div>
                  </div>
                </button>
              ))}
            </div>
          </section>
        </div>
      )}
    </div>
  );
}
