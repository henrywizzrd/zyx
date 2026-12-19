import { useState } from "react";
import { rpc, timeAgo, type Post } from "../api";
import { cleanError, useLoad, type Ctx, type Listening, type Online } from "../data";
import { Icon } from "../icons";
import { log } from "../log";
import { notchBottomLeft } from "../shape";
import { Art, Face, Head, hashOf, Note, Pill, RedDot, Round, Switch, TINTS, Tray, useWidth, Wave } from "../ui";

async function playMatch(c: Ctx, title: string, artist?: string) {
  try {
    const { findSong } = await import("../youtube");
    const s = await findSong(title, artist);
    if (!s) throw new Error(`No match for "${title}" on YouTube Music`);
    c.music.start([{ key: `yt:${s.id}`, title: s.title, artist: s.sub.split(" · ")[0] ?? "", art: s.art, youtube: s.id, seconds: s.seconds }], 0);
  } catch (e) {
    log(`feed: play match failed: ${cleanError(e)}`);
    c.toast(cleanError(e));
  }
}

function ShareCard({ p, c }: { p: Post; c: Ctx }) {
  const [ref, w] = useWidth<HTMLDivElement>();
  const a = p.attach!;
  const seed = hashOf(a.title ?? p.id) % TINTS.length;
  const [from, to] = TINTS[seed];
  const h = 260, nw = 290, nh = 56;
  const thumb = a.thumb && /^(https?:|data:)/.test(a.thumb) ? a.thumb : undefined;
  const isLyrics = a.kind === "lyrics";
  return (
    <div ref={ref} style={{ position: "relative", height: h }}>
      {w > 0 && (
        <div style={{ position: "absolute", inset: 0, clipPath: `path('${notchBottomLeft(w, h, nw, nh, 22)}')`, background: `linear-gradient(135deg, ${from} -40%, ${to} 75%)` }}>
          <div className="dotgrid" style={{ position: "absolute", inset: 0, WebkitMaskImage: "linear-gradient(110deg,transparent 35%,#000 100%)", maskImage: "linear-gradient(110deg,transparent 35%,#000 100%)" }} />
          <div style={{ position: "absolute", left: 22, top: 22, borderRadius: 18, boxShadow: "0 14px 30px rgba(0,0,0,0.35)" }}><Art src={thumb} seed={seed} size={160} r={18} /></div>
          <div style={{ position: "absolute", left: 206, right: 24, top: 26 }}>
            <div className="el" style={{ fontSize: 12, color: "rgba(255,255,255,0.75)" }}>{isLyrics ? "Shared lyrics" : "Shared a song"}</div>
            <div className="el" style={{ fontSize: 34, fontWeight: 700, color: "#fff", letterSpacing: -1, marginTop: 4 }}>{a.title}</div>
            <div className="el" style={{ fontSize: 15, color: "rgba(255,255,255,0.78)", marginTop: 2 }}>{a.subtitle}</div>
            <div style={{ marginTop: 14 }}><Wave played={0.38} w={Math.max(60, w - 206 - 30)} h={34} seed={1 + (seed % 3)} /></div>
            <div style={{ display: "flex", gap: 10, marginTop: 14 }}>
              <button className="press" onClick={() => void playMatch(c, a.title ?? "", a.subtitle)} style={{ height: 38, padding: "0 16px", borderRadius: 19, background: "#fff", color: "#0b0b0b", display: "flex", alignItems: "center", gap: 8, fontSize: 14, fontWeight: 700 }}><Icon name="play" size={14} />Play</button>
            </div>
          </div>
          <div style={{ position: "absolute", right: 22, bottom: 16, fontSize: 16, fontWeight: 700, color: "rgba(255,255,255,0.85)" }}>ZYX<RedDot size={5} /></div>
        </div>
      )}
      <div style={{ position: "absolute", left: 0, bottom: 0, height: nh - 8, display: "flex", alignItems: "center", gap: 8 }}>
        <Count icon="heart" n={p.likes ?? 0} on={p.liked} />
        <Count icon="comment" n={p.comments ?? 0} />
        <Count icon="repeat" n={p.reposts ?? 0} />
      </div>
    </div>
  );
}

const Count = ({ icon, n, on }: { icon: string; n: number; on?: boolean }) => (
  <div className="down num" style={{ height: 40, padding: "0 14px", borderRadius: 20, display: "flex", alignItems: "center", gap: 8, fontSize: 14, fontWeight: 700, color: on ? "#F08AA0" : "var(--ink)" }}>
    <Icon name={icon} size={16} />{n}
  </div>
);

function PostCard({ p, c }: { p: Post; c: Ctx }) {
  return (
    <article style={{ borderRadius: 26, background: "#141415", boxShadow: "inset 0 1px 0 rgba(255,255,255,0.06)", padding: 20, flex: "none" }}>
      <div style={{ display: "flex", alignItems: "center", gap: 12 }}>
        <Face name={p.display_name} url={p.avatar_url} size={42} grey={!p.avatar_url} />
        <div style={{ flex: 1, minWidth: 0 }}>
          <div className="el" style={{ fontSize: 16, fontWeight: 700 }}>{p.display_name || "ZYX user"}</div>
          <div className="dim" style={{ fontSize: 12 }}>{timeAgo(p.created_at)}</div>
        </div>
      </div>
      {p.body && <div style={{ fontSize: 15, lineHeight: 1.45, margin: "12px 2px 14px", whiteSpace: "pre-wrap", wordBreak: "break-word", userSelect: "text" }}>{p.body}</div>}
      {p.attach?.title ? <ShareCard p={p} c={c} /> : (
        <div style={{ display: "flex", gap: 8, marginTop: 8 }}>
          <Count icon="heart" n={p.likes ?? 0} on={p.liked} /><Count icon="comment" n={p.comments ?? 0} /><Count icon="repeat" n={p.reposts ?? 0} />
        </div>
      )}
    </article>
  );
}

export function Feed({ c }: { c: Ctx }) {
  const [tab, setTab] = useState<"following" | "everyone">("everyone");
  const [open, setOpen] = useState<Listening | null>(null);
  const uid = c.account?.user_id ?? "guest";
  const posts = useLoad<Post[]>(`posts-${uid}`, () => rpc<Post[]>("post_rows", { p_limit: 40 }));
  const people = useLoad<Online[]>(`online-${uid}`, () => (c.account ? rpc<Online[]>("following_online") : Promise.resolve([])));
  const now = useLoad<Listening[]>(`now-${uid}`, () => (c.account ? rpc<Listening[]>("listening_now") : Promise.resolve([])));
  const list = (posts.data ?? []).filter((p) => tab === "everyone" || p.following);
  const online = (people.data ?? []).filter((p) => p.online).length;

  return (
    <div style={{ height: "100%", display: "grid", gridTemplateColumns: "280px minmax(0,1fr) 372px", gap: "var(--gap)" }}>
      <section className="panel up" style={{ display: "flex", flexDirection: "column" }} aria-label="Following">
        <Head title="Following" sub={c.account ? <span style={{ color: online ? "var(--green)" : undefined }}>{online} online</span> : "Sign in to see people you follow"} />
        <div className="scroll" style={{ padding: "0 10px 10px", display: "flex", flexDirection: "column", gap: 4 }}>
          {(people.data ?? []).map((p) => (
            <div key={p.user_id} style={{ height: 56, borderRadius: 16, display: "flex", alignItems: "center", gap: 12, padding: "0 10px", flex: "none" }}>
              <Face name={p.display_name} url={p.avatar_url} size={38} online={p.online} grey={!p.avatar_url} />
              <div style={{ minWidth: 0 }}>
                <div className="el" style={{ fontSize: 15, fontWeight: 700 }}>{p.display_name || "ZYX user"}</div>
                <div className="el" style={{ fontSize: 12, color: p.online ? "var(--green)" : "var(--dim)" }}>{p.online ? "Online" : "Offline"}</div>
              </div>
            </div>
          ))}
          {!c.account && <div style={{ padding: "0 8px" }}><Pill kind="white" onClick={c.askSignIn}>Sign in</Pill></div>}
        </div>
      </section>

      <section className="panel up" style={{ display: "flex", flexDirection: "column" }} aria-label="Posts">
        <div style={{ padding: "16px 20px", display: "flex", alignItems: "center", gap: 12 }}>
          <Switch items={[["following", "Following"], ["everyone", "Everyone"]]} value={tab} onChange={setTab} h={44} />
        </div>
        <div className="scroll" style={{ flex: 1, minHeight: 0, padding: "0 20px 20px", display: "flex", flexDirection: "column", gap: 12 }}>
          {posts.loading && !posts.data && <Note>Loading posts</Note>}
          {posts.error && !posts.data && <Note>Couldn't load the feed. {posts.error}</Note>}
          {!posts.loading && !list.length && <Note>{tab === "following" ? "No posts from people you follow yet." : "No posts yet."}</Note>}
          {list.map((p) => <PostCard key={p.id} p={p} c={c} />)}
        </div>
      </section>

      <section className="panel up" style={{ display: "flex", flexDirection: "column" }} aria-label="Listening now">
        <Head title="Listening now" sub="What people share from their own music" />
        <div className="scroll" style={{ padding: "0 14px 14px", display: "flex", flexDirection: "column", gap: 8 }}>
          {(now.data ?? []).map((l) => (
            <button key={l.user_id} className="down press" onClick={() => setOpen(l)} style={{ minHeight: 66, borderRadius: 18, display: "flex", alignItems: "center", gap: 12, padding: "0 12px 0 8px", textAlign: "left", flex: "none" }}>
              <Art src={l.song_cover} seed={hashOf(l.song_title ?? "")} size={50} r={12} />
              <div style={{ flex: 1, minWidth: 0 }}>
                <div className="el" style={{ fontSize: 15, fontWeight: 700 }}>{l.song_title}</div>
                <div className="el dim" style={{ fontSize: 12 }}>{l.song_artist || "Unknown artist"}</div>
              </div>
              <Face name={l.display_name} url={l.avatar_url} size={30} online ring="#070707" grey={!l.avatar_url} />
            </button>
          ))}
          {c.account && !now.loading && !(now.data ?? []).length && <Note>No one is sharing what they listen to right now.</Note>}
          {!c.account && <Note>Sign in to see what people are listening to.</Note>}
        </div>
      </section>

      {open && (
        <div style={{ position: "fixed", inset: 0, zIndex: 40, background: "rgba(0,0,0,0.62)", display: "flex", alignItems: "center", justifyContent: "center" }} onClick={() => setOpen(null)}>
          <div className="panel" onClick={(e) => e.stopPropagation()} style={{ width: 380, padding: 28, borderRadius: 30, background: "#1b1b1c", boxShadow: "inset 0 1px 0 rgba(255,255,255,0.12), 0 30px 80px rgba(0,0,0,0.8)", display: "flex", flexDirection: "column", alignItems: "center" }}>
            <div style={{ position: "absolute", right: 16, top: 16 }}><Round icon="close" size={36} label="Close" onClick={() => setOpen(null)} /></div>
            <Tray pad={8} r={28}><Art src={open.song_cover} seed={hashOf(open.song_title ?? "")} size={220} r={22} /></Tray>
            <div className="el" style={{ fontSize: 26, fontWeight: 700, marginTop: 20, maxWidth: "100%" }}>{open.song_title}</div>
            <div className="dim el" style={{ fontSize: 15, marginTop: 2 }}>{open.song_artist || "Unknown artist"}</div>
            <div className="down" style={{ width: "100%", height: 44, borderRadius: 16, display: "flex", alignItems: "center", gap: 10, padding: "0 12px", marginTop: 18 }}>
              <Face name={open.display_name} url={open.avatar_url} size={28} online ring="#070707" grey={!open.avatar_url} />
              <span className="el" style={{ fontSize: 13 }}>{open.display_name || "ZYX user"} is listening · {timeAgo(open.song_at)}</span>
            </div>
            <Pill kind="white" icon="play" h={46} style={{ width: "100%", justifyContent: "center", marginTop: 14 }} onClick={() => { void playMatch(c, open.song_title ?? "", open.song_artist); setOpen(null); }}>Play in ZYX</Pill>
            <div className="dim" style={{ fontSize: 12, marginTop: 10, textAlign: "center" }}>Plays the same song from YouTube Music.</div>
          </div>
        </div>
      )}
    </div>
  );
}
