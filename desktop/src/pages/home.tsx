import { useMemo, useState } from "react";
import { countryName, timeAgo } from "../api";
import { chartItem, isYouTubeId, phoneItem, type Ctx, type PhoneTrack } from "../data";
import { Icon } from "../icons";
import { localItem, recentItems, type Item, type Track } from "../music";
import { Art, Face, Head, Note, Pill, RedDot, Switch, Tray, useSize } from "../ui";

export type Group = { name: string; tracks: Track[] };

export function groupBy(tracks: Track[], key: (t: Track) => string): Group[] {
  const map = new Map<string, Track[]>();
  for (const t of tracks) {
    const k = key(t) || "Unknown";
    const list = map.get(k);
    if (list) list.push(t);
    else map.set(k, [t]);
  }
  return [...map.entries()].map(([name, list]) => ({ name, tracks: list })).sort((a, b) => b.tracks.length - a.tracks.length);
}

export function changeText(change?: number, isNew?: boolean): string {
  if (isNew) return "New on the chart";
  if (!change) return "Same as yesterday";
  return change > 0 ? `Up ${change} since yesterday` : `Down ${-change} since yesterday`;
}

export function Home({ c }: { c: Ctx }) {
  const songs = c.chart.data?.songs ?? [];
  const items = songs.map(chartItem);
  const [hero, setHero] = useState(0);
  const top = songs[hero];
  const tracks = c.music.library.tracks;
  const albums = useMemo(() => groupBy(tracks, (t) => t.album), [tracks]);
  const artists = useMemo(() => groupBy(tracks, (t) => t.artist), [tracks]);
  const ph = c.phone.data;
  const recent = useMemo(() => {
    const mine = recentItems().slice(0, 6);
    if (mine.length || !ph) return mine;
    return ph.history.filter((t) => isYouTubeId(t.id)).slice(0, 6).map((t) => ({ ...phoneItem(t), at: 0 }));
  }, [c.music.current?.key, ph]);
  const phoneTiles: { name: string; list: PhoneTrack[]; art?: string | null; heart?: boolean }[] = ph
    ? [...(ph.liked.length ? [{ name: "Liked Songs", list: ph.liked, heart: true }] : []), ...ph.playlists.map((p) => ({ name: p.title, list: p.tracks, art: p.cover ?? p.tracks[0]?.thumb }))]
    : [];
  const playPhone = (list: PhoneTrack[]) => {
    const items = list.filter((t) => isYouTubeId(t.id)).map(phoneItem);
    if (items.length) c.music.start(items, 0);
    else c.toast("These songs are files on your phone, so they can't play here");
  };
  const playGroup = (g: Group) => c.music.start(g.tracks.map(localItem), 0);
  const [heroRef, hs] = useSize<HTMLElement>();
  const coverSize = Math.round(Math.max(120, Math.min(260, hs.h - 130, hs.w * 0.3)));

  return (
    <div style={{ height: "100%", display: "grid", gridTemplateColumns: "minmax(0,1fr) 344px", gridTemplateRows: "minmax(0,56fr) minmax(0,44fr)", gap: "var(--gap)" }}>
      <section ref={heroRef} className="panel up" aria-label="Trending">
        <div className="dotgrid" style={{ position: "absolute", inset: 0, WebkitMaskImage: "linear-gradient(100deg,transparent 30%,#000 95%)", maskImage: "linear-gradient(100deg,transparent 30%,#000 95%)" }} />
        <div style={{ position: "absolute", left: 28, top: 24, display: "flex", alignItems: "center", gap: 10 }}>
          <RedDot size={8} />
          <span style={{ fontSize: 16, fontWeight: 700 }}>Trending in {countryName(c.where)}</span>
        </div>
        <div style={{ position: "absolute", right: 24, top: 18 }}>
          <Switch items={[["songs", "Songs"]]} value="songs" onChange={() => {}} />
        </div>
        <div style={{ position: "absolute", left: 28, right: coverSize + 76, bottom: 96 }}>
          {top ? (
            <>
              <div className="dim" style={{ fontSize: 15 }}>#{top.rank} this week · {changeText(top.change, top.is_new)}</div>
              <div className="el" style={{ fontSize: "clamp(34px, 5vw, 84px)", fontWeight: 700, letterSpacing: -2, lineHeight: 1.08, marginTop: 6 }} title={top.title}>{top.title}</div>
              <div className="dim el" style={{ fontSize: 20, marginTop: 6 }}>{top.artist}</div>
            </>
          ) : (
            <>
              <div style={{ fontSize: 34, fontWeight: 700 }}>{c.chart.loading ? "Loading the chart" : "Couldn't load the chart"}</div>
              {!c.chart.loading && <Pill onClick={c.retryChart} style={{ marginTop: 14 }}>Try again</Pill>}
            </>
          )}
        </div>
        <div style={{ position: "absolute", left: 28, bottom: 28, display: "flex", gap: 10 }}>
          <Pill kind="white" icon="play" h={48} disabled={!top} onClick={() => c.music.start(items, hero)}>Play</Pill>
          <Pill h={48} onClick={() => c.go("new")}>Open New</Pill>
        </div>
        <div style={{ position: "absolute", right: 36, top: Math.max(70, (hs.h - coverSize - 16) / 2 + 10) }}>
          <Tray pad={8} r={30}><Art src={top?.artwork} seed={hero} size={coverSize} r={22} /></Tray>
        </div>
        <div style={{ position: "absolute", right: 36, bottom: 26, display: "flex", gap: 6, alignItems: "center" }}>
          {songs.slice(0, 5).map((s, k) => (
            <button key={s.id} aria-label={`Show #${k + 1}`} onClick={() => setHero(k)}
              style={{ width: k === hero ? 26 : 8, height: 8, borderRadius: 4, background: k === hero ? "var(--ink)" : "rgba(255,255,255,0.22)", transition: "width 160ms ease" }} />
          ))}
        </div>
      </section>

      <section className="panel up" style={{ display: "flex", flexDirection: "column" }} aria-label="Top songs">
        <Head title="Top songs" right={<Pill h={34} onClick={() => c.go("new")}>See all</Pill>} />
        <div style={{ padding: "0 14px 14px", display: "flex", flexDirection: "column", gap: 8, overflow: "hidden" }}>
          {songs.slice(1, 6).map((s, k) => (
            <button key={s.id} className="down press" onClick={() => c.music.start(items, k + 1)}
              style={{ height: 62, borderRadius: 20, display: "flex", alignItems: "center", gap: 12, padding: "0 16px 0 8px", textAlign: "left", flex: "none" }}>
              <Art src={s.artwork} seed={k + 1} size={46} r={13} />
              <div style={{ flex: 1, minWidth: 0 }}>
                <div className="el" style={{ fontSize: 15, fontWeight: 700 }}>{s.title}</div>
                <div className="el dim" style={{ fontSize: 13 }}>{s.artist}</div>
              </div>
              <span className="faint num" style={{ fontSize: 15, fontWeight: 700 }}>{s.rank}</span>
            </button>
          ))}
        </div>
      </section>

      <div style={{ display: "grid", gridTemplateColumns: "minmax(0,58fr) minmax(0,42fr)", gap: "var(--gap)", minHeight: 0 }}>
        <section className="panel up" style={{ display: "flex", flexDirection: "column" }} aria-label="Your music">
          <Head title="Your music" right={<Pill h={34} onClick={() => c.go("library")}>Open library</Pill>} />
          {albums.length ? (
            <div style={{ flex: 1, minHeight: 0, padding: "0 20px 20px", display: "grid", gridTemplateColumns: "1fr 1fr", gridAutoRows: "minmax(0,1fr)", gap: 10 }}>
              {albums.slice(0, 6).map((g, k) => (
                <button key={g.name} className="down press" onClick={() => playGroup(g)}
                  style={{ borderRadius: 18, display: "flex", alignItems: "center", gap: 12, padding: 6, textAlign: "left", minHeight: 0, overflow: "hidden" }}>
                  <Art path={g.tracks[0].path} seed={k + 2} size={52} r={12} />
                  <div style={{ minWidth: 0 }}>
                    <div className="el" style={{ fontSize: 15, fontWeight: 700 }}>{g.name}</div>
                    <div className="dim" style={{ fontSize: 12 }}>{g.tracks.length} songs</div>
                  </div>
                </button>
              ))}
            </div>
          ) : phoneTiles.length ? (
            <div style={{ flex: 1, minHeight: 0, padding: "0 20px 20px", display: "grid", gridTemplateColumns: "1fr 1fr", gridAutoRows: "minmax(0,1fr)", gap: 10 }}>
              {phoneTiles.slice(0, 6).map((g, k) => (
                <button key={g.name + k} className="down press" onClick={() => playPhone(g.list)}
                  style={{ borderRadius: 18, display: "flex", alignItems: "center", gap: 12, padding: 6, textAlign: "left", minHeight: 0, overflow: "hidden" }}>
                  {g.heart ? <div style={{ width: 52, height: 52, borderRadius: 12, background: "#5B3FD0", color: "#fff", display: "flex", alignItems: "center", justifyContent: "center", flex: "none" }}><Icon name="heart" size={22} /></div> : <Art src={g.art} seed={k + 2} size={52} r={12} />}
                  <div style={{ minWidth: 0 }}>
                    <div className="el" style={{ fontSize: 15, fontWeight: 700 }}>{g.name}</div>
                    <div className="dim" style={{ fontSize: 12 }}>{g.list.length} songs</div>
                  </div>
                </button>
              ))}
            </div>
          ) : (
            <div style={{ padding: "0 24px" }}>
              <Note>Pick the folder you keep your songs in. ZYX reads them on this PC; nothing is uploaded.</Note>
              <Pill kind="white" icon="folder" disabled={c.music.scanning} onClick={() => void c.music.pickFolder()}>{c.music.scanning ? "Reading your music" : "Choose music folder"}</Pill>
            </div>
          )}
        </section>
        <section className="panel up" style={{ display: "flex", flexDirection: "column" }} aria-label="Your artists">
          <Head title="Your artists" />
          {artists.length ? (
            <div style={{ flex: 1, minHeight: 0, padding: "0 16px 16px", display: "grid", gridTemplateColumns: "repeat(3,1fr)", gridAutoRows: "minmax(0,1fr)" }}>
              {artists.slice(0, 6).map((g) => (
                <button key={g.name} className="press" onClick={() => playGroup(g)} style={{ display: "flex", flexDirection: "column", alignItems: "center", justifyContent: "center", gap: 6, minWidth: 0 }}>
                  <div className="down" style={{ width: 76, height: 76, borderRadius: 38, display: "flex", alignItems: "center", justifyContent: "center" }}><Face name={g.name} size={64} /></div>
                  <div className="el" style={{ fontSize: 14, fontWeight: 700, maxWidth: "100%" }}>{g.name}</div>
                  <div className="dim" style={{ fontSize: 12 }}>{g.tracks.length} songs</div>
                </button>
              ))}
            </div>
          ) : <div style={{ padding: "0 24px" }}><Note>Artists from your music show up here.</Note></div>}
        </section>
      </div>

      <section className="panel up" style={{ display: "flex", flexDirection: "column" }} aria-label="Recently played">
        <Head title="Recently played" />
        <div style={{ padding: "0 14px 14px", display: "flex", flexDirection: "column", gap: 8, overflow: "hidden" }}>
          {recent.length ? recent.map((r: Item & { at: number }, k) => (
            <button key={r.key} className="down press" onClick={() => c.music.start([r], 0)}
              style={{ height: 56, borderRadius: 16, display: "flex", alignItems: "center", gap: 12, padding: "0 14px 0 6px", textAlign: "left", flex: "none" }}>
              <Art src={r.art} path={r.path} seed={k + 4} size={44} r={11} />
              <div style={{ flex: 1, minWidth: 0 }}>
                <div className="el" style={{ fontSize: 15, fontWeight: 700 }}>{r.title}</div>
                <div className="el dim" style={{ fontSize: 12 }}>{r.artist || "Unknown artist"}</div>
              </div>
              <span className="faint" style={{ fontSize: 12 }}>{r.at ? timeAgo(new Date(r.at).toISOString()) : "phone"}</span>
            </button>
          )) : <Note>Songs you play show up here.</Note>}
          {!recent.length && <div className="dim" style={{ display: "flex", gap: 8, alignItems: "center", fontSize: 13, padding: "0 8px" }}><Icon name="play" size={12} />Press play on any song to start.</div>}
        </div>
      </section>
    </div>
  );
}
