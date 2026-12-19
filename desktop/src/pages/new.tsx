import { countryName, type ChartSong } from "../api";
import { chartItem, type Ctx } from "../data";
import { Art, Head, Note, Pill, RedDot, Round, Switch, Tray } from "../ui";
import { changeText } from "./home";

function Change({ s }: { s: ChartSong }) {
  if (s.is_new) return <span style={{ display: "flex", alignItems: "center", gap: 5, fontSize: 11, fontWeight: 700 }}><RedDot size={6} />NEW</span>;
  if (!s.change) return <span className="faint">–</span>;
  return s.change > 0 ? <span className="num" style={{ fontSize: 12, fontWeight: 700 }}>▲ {s.change}</span> : <span className="dim num" style={{ fontSize: 12 }}>▼ {-s.change}</span>;
}

export function New({ c }: { c: Ctx }) {
  const songs = c.chart.data?.songs ?? [];
  const items = songs.map(chartItem);
  const one = songs[0];
  const playingKey = c.music.current?.key;
  const rising = [...songs].filter((s) => (s.change ?? 0) > 0).sort((a, b) => (b.change ?? 0) - (a.change ?? 0)).slice(0, 3);
  const fresh = songs.filter((s) => s.is_new).slice(0, 3);
  const at = (s: ChartSong) => songs.indexOf(s);

  return (
    <div style={{ height: "100%", display: "flex", flexDirection: "column", gap: "var(--gap)" }}>
      <div className="panel up" style={{ height: 64, borderRadius: 32, display: "flex", alignItems: "center", gap: 12, padding: "0 20px", flex: "none" }}>
        <span style={{ fontSize: 20, fontWeight: 700 }}>Top in {countryName(c.where)}</span>
        <Switch items={[["songs", "Songs"]]} value="songs" onChange={() => {}} />
        <div style={{ flex: 1 }} />
        <span className="dim" style={{ fontSize: 13 }}>{c.chart.loading ? "Updating" : "YouTube Music chart"}</span>
      </div>
      <div style={{ flex: 1, minHeight: 0, display: "grid", gridTemplateColumns: "minmax(0,1fr) 440px", gap: "var(--gap)" }}>
        <section className="panel up" style={{ display: "flex", flexDirection: "column" }} aria-label="Top songs">
          <Head title={`Top ${songs.length || 50} songs`} sub={`${countryName(c.where)} · this week`}
            right={<><Pill kind="white" icon="play" disabled={!items.length} onClick={() => c.music.start(items, 0)}>Play all</Pill><Round icon="shuffle" label="Shuffle" disabled={!items.length} onClick={() => { c.music.setShuffle(true); c.music.start(items, Math.floor(Math.random() * items.length)); }} /></>} />
          <div className="down scroll" style={{ flex: 1, minHeight: 0, margin: "0 14px 14px", borderRadius: 22, padding: "6px 8px" }}>
            <div className="faint" style={{ height: 30, display: "flex", alignItems: "center", gap: 14, padding: "0 14px", fontSize: 12 }}>
              <span style={{ width: 26 }}>#</span><span style={{ width: 54 }} /><span style={{ width: 44 }} /><span style={{ flex: 1 }}>Title</span>
            </div>
            {songs.map((s, j) => {
              const on = playingKey === `yt:${s.id}`;
              return (
                <button key={s.id} className={`hov ${on ? "up2" : ""}`} onClick={() => c.music.start(items, j)}
                  style={{ width: "100%", height: 52, borderRadius: 16, display: "flex", alignItems: "center", gap: 14, padding: "0 14px", textAlign: "left" }}>
                  <span className="num" style={{ width: 26, fontSize: 15, fontWeight: 700, color: j < 3 ? "var(--ink)" : "var(--dim)" }}>{s.rank}</span>
                  <span style={{ width: 54 }}><Change s={s} /></span>
                  <Art src={s.artwork} seed={j} size={44} r={10} />
                  <div style={{ flex: 1, minWidth: 0 }}>
                    <div style={{ display: "flex", alignItems: "center", gap: 8 }}><span className="el" style={{ fontSize: 15, fontWeight: 700 }}>{s.title}</span>{on && <RedDot size={6} />}</div>
                    <div className="el dim" style={{ fontSize: 12 }}>{s.artist}</div>
                  </div>
                </button>
              );
            })}
            {!songs.length && <Note>{c.chart.loading ? "Loading the chart" : "Couldn't load the chart."}</Note>}
            {!songs.length && !c.chart.loading && <Pill onClick={c.retryChart}>Try again</Pill>}
          </div>
        </section>
        <div style={{ display: "flex", flexDirection: "column", gap: "var(--gap)", minHeight: 0 }}>
          <section className="panel up" style={{ height: 260, flex: "none", padding: 20, display: "flex", gap: 20 }} aria-label="Number one">
            <Tray pad={8} r={24}><Art src={one?.artwork} size={184} r={18} /></Tray>
            <div style={{ minWidth: 0, display: "flex", flexDirection: "column" }}>
              <span style={{ display: "flex", alignItems: "center", gap: 8, fontSize: 13 }}><RedDot />#1 this week</span>
              <span className="el" style={{ fontSize: 30, fontWeight: 700, letterSpacing: -1, marginTop: 10 }}>{one?.title ?? ""}</span>
              <span className="el dim" style={{ fontSize: 16 }}>{one?.artist}</span>
              <span className="dim" style={{ fontSize: 13, marginTop: 14 }}>{one ? changeText(one.change, one.is_new) : ""}</span>
              <div style={{ marginTop: "auto" }}><Pill kind="white" icon="play" h={44} disabled={!one} onClick={() => c.music.start(items, 0)}>Play</Pill></div>
            </div>
          </section>
          <Mini title="Rising fast" list={rising} extra={(s) => `▲ ${s.change}`} onPlay={(s) => c.music.start(items, at(s))} empty="Nothing climbing today." />
          <Mini title="New on the chart" list={fresh} extra={(s) => `#${s.rank}`} onPlay={(s) => c.music.start(items, at(s))} empty="No new songs today." />
        </div>
      </div>
    </div>
  );
}

function Mini({ title, list, extra, onPlay, empty }: { title: string; list: ChartSong[]; extra: (s: ChartSong) => string; onPlay: (s: ChartSong) => void; empty: string }) {
  return (
    <section className="panel up" style={{ flex: 1, minHeight: 0, display: "flex", flexDirection: "column" }} aria-label={title}>
      <Head title={title} />
      <div style={{ padding: "0 14px 14px", display: "flex", flexDirection: "column", gap: 6, overflow: "hidden" }}>
        {list.map((s, k) => (
          <button key={s.id} className="down press" onClick={() => onPlay(s)} style={{ height: 52, borderRadius: 14, display: "flex", alignItems: "center", gap: 12, padding: "0 12px 0 6px", textAlign: "left", flex: "none" }}>
            <Art src={s.artwork} seed={k + 4} size={40} r={10} />
            <div style={{ flex: 1, minWidth: 0 }}>
              <div className="el" style={{ fontSize: 14, fontWeight: 700 }}>{s.title}</div>
              <div className="el dim" style={{ fontSize: 12 }}>{s.artist}</div>
            </div>
            <span className="num" style={{ fontSize: 13, fontWeight: 700 }}>{extra(s)}</span>
          </button>
        ))}
        {!list.length && <Note>{empty}</Note>}
      </div>
    </section>
  );
}
