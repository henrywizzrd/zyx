import { useEffect, useMemo, useRef, useState, type ReactNode } from "react";
import { getCurrentWindow } from "@tauri-apps/api/window";
import { Panel, type GlassMode } from "./glass";
import { Icon } from "./icons";
import { lShape, notchBottomLeft, notchBottomRight, rect } from "./shape";

const inTauri = "__TAURI_INTERNALS__" in window;
const win = () => (inTauri ? getCurrentWindow() : null);

const TINTS: [string, string][] = [
  ["#9FC8C2", "#21474F"], ["#E0A57A", "#5A2C22"], ["#A79BE0", "#2C2357"], ["#A6D9A0", "#1F4A30"],
  ["#E09AB8", "#55203E"], ["#D9CF8A", "#4B4520"], ["#8FB4E6", "#1E3256"],
];
const SONGS: [string, string, string][] = [
  ["Sóng Đêm", "Lam Phong", "3:41"], ["Mưa Tháng Sáu", "Hạ Vy", "3:20"], ["Đường Về", "Minh Khang", "4:02"],
  ["Phố Không Đèn", "Lam Phong", "3:12"], ["Gió Mùa Cũ", "An Nhiên", "4:05"], ["Tàu Đêm", "Bảo Lâm", "2:58"],
  ["Nắng Hai Giờ", "Hạ Vy", "3:30"], ["Biển Xa", "Minh Khang", "3:48"],
];
const LYRICS = [
  "Đèn phố tắt dần sau lưng mình", "Gió kể chuyện cũ bên hiên nhà", "Mình đi qua những con sóng đêm",
  "Không ai hỏi vì sao ta còn thức", "Tay cầm ánh trăng như giữ lời hứa", "Sáng mai biển lại xanh như chưa từng",
];
type Bg = "black" | "glow" | "moving";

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

const Cover = ({ i, size, r = 12 }: { i: number; size: number; r?: number }) => (
  <div style={{ width: size, height: size, borderRadius: r, flex: "none", background: `linear-gradient(150deg, ${TINTS[i % 7][0]}, ${TINTS[i % 7][1]})` }} />
);

const RoundBtn = ({ icon, size = 40, light, label, onClick }: { icon: string; size?: number; light?: boolean; label: string; onClick?: () => void }) => (
  <button aria-label={label} className={`round ${light ? "light" : "chip"}`} style={{ width: size, height: size }} onClick={onClick}>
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

export default function App() {
  const { w: W, h: H } = useWindowSize();
  const { fps, worst } = useFps();
  const [mode, setMode] = useState<GlassMode>("liquid");
  const [bg, setBg] = useState<Bg>("black");
  const [tab, setTab] = useState<"new" | "feed">("new");
  const [playing, setPlaying] = useState(true);
  const [pos, setPos] = useState(84);
  const timer = useRef(0);

  useEffect(() => {
    if (!playing) return;
    timer.current = window.setInterval(() => setPos((p) => (p + 1) % 221), 1000);
    return () => window.clearInterval(timer.current);
  }, [playing]);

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
  const lyricLine = Math.floor(pos / 12) % LYRICS.length;
  const clock = (s: number) => `${Math.floor(s / 60)}:${String(s % 60).padStart(2, "0")}`;

  const cards: ReactNode[] = [0, 1, 2].map((k) => {
    const x = g.x0 + k * (g.cardW + g.G);
    const w = k === 2 ? g.xr - x : g.cardW;
    const h = g.row1H;
    const [t, a] = SONGS[k];
    return (
      <div key={k}>
        <Panel x={x} y={g.y0} w={w} h={h} path={notchBottomRight(w, h, notch.cw, notch.ch, 22)} fill={{ from: TINTS[k][0], to: TINTS[k][1] }} mode={mode}>
          <div className="abs" style={{ left: 22, top: 14, fontSize: 64, fontWeight: 700, lineHeight: 1 }}>{k + 1}</div>
          <div className="abs" style={{ right: 26, top: 22, color: "rgba(255,255,255,0.3)" }}><Icon name="note" size={56} stroke={1.5} /></div>
          <div className="abs" style={{ left: 22, bottom: 18 }}>
            <div style={{ fontSize: 15, color: "rgba(255,255,255,0.8)" }}>{a}</div>
            <div style={{ fontSize: 13, color: "rgba(255,255,255,0.6)", marginTop: 2 }}>{["+2 since yesterday", "New this week", "−1 since yesterday"][k]}</div>
          </div>
        </Panel>
        <Panel x={x + w - notch.cw + g.G} y={g.y0 + h - notch.ch + g.G} w={notch.cw - g.G} h={notch.ch - g.G} path={rect(notch.cw - g.G, notch.ch - g.G, 20)} fill="glass" mode={mode} z={2}>
          <div className="row" style={{ height: "100%", justifyContent: "space-between", padding: "0 6px 0 16px", fontSize: 15, fontWeight: 700 }}>
            <span>{t}</span>
            <RoundBtn icon="play" size={28} light label={`Play ${t}`} />
          </div>
        </Panel>
      </div>
    );
  });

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
        <div className="abs round" style={{ left: 16, bottom: 16, width: 48, height: 48, background: "#4B6BD6", fontSize: 20, fontWeight: 700 }}>T</div>
      </Panel>

      <Panel x={g.xr - g.rightTopW} y={g.M} w={g.rightTopW} h={g.topH} path={rect(g.rightTopW, g.topH, 22)} fill="deep" mode={mode} drag>
        <div className="abs row" style={{ inset: 0, padding: "0 6px 0 10px", gap: 8 }} data-tauri-drag-region>
          <div className="row chip" style={{ width: 300, height: 40, borderRadius: 20, gap: 10, padding: "0 14px", color: "var(--dim)", fontSize: 15 }}>
            <Icon name="search" size={18} />Search songs, artists
          </div>
          <RoundBtn icon="bell" label="Notifications" />
          <RoundBtn icon="gear" label="Settings" />
          <div className="row" style={{ marginLeft: "auto" }}>
            {[["min", "Minimize", () => win()?.minimize()], ["max", "Maximize", () => win()?.toggleMaximize()], ["close", "Close", () => win()?.close()]].map(([n, label, fn]) => (
              <button key={n as string} aria-label={label as string} onClick={fn as () => void} className="round" style={{ width: 34, height: 30, borderRadius: 8, color: "var(--dim)" }}>
                <Icon name={n as string} size={15} stroke={1.8} />
              </button>
            ))}
          </div>
        </div>
      </Panel>

      {cards}

      <Panel x={g.x0} y={g.y2} w={g.pW} h={g.h2} path={notchBottomLeft(g.pW, g.h2, notch.pw, notch.ph, 22)} fill="glass" mode={mode}>
        <div className="abs" style={{ left: 24, top: 24 }}><Cover i={0} size={Math.min(340, g.h2 - notch.ph - 50)} r={18} /></div>
        <div className="abs" style={{ left: Math.min(340, g.h2 - notch.ph - 50) + 52, top: 28, right: 70 }}>
          <div className="row" style={{ gap: 6 }}>
            <div className="row light" style={{ height: 32, padding: "0 14px", borderRadius: 16, gap: 6, fontSize: 14, fontWeight: 700 }}><Icon name="lyrics" size={15} />Lyrics</div>
            <div className="row chip" style={{ height: 32, padding: "0 14px", borderRadius: 16, gap: 6, fontSize: 14, fontWeight: 700 }}><Icon name="queue" size={15} />Queue</div>
          </div>
          <div className="col" style={{ gap: 14, marginTop: 30 }}>
            {LYRICS.slice(0, 5).map((l, i) => (
              <div key={i} style={{ fontSize: i === lyricLine ? 28 : 22, fontWeight: 700, lineHeight: 1.25, color: i === lyricLine ? "var(--text)" : "var(--faint)", transition: "color 300ms ease" }}>{l}</div>
            ))}
          </div>
        </div>
        <div className="abs chip" style={{ right: 20, bottom: notch.ph - 60, width: 28, height: 200, borderRadius: 14 }}>
          <div className="abs light" style={{ left: 4, right: 4, bottom: 4, height: 120, borderRadius: 10 }} />
        </div>
        <div className="abs" style={{ right: 23, bottom: notch.ph - 100, color: "var(--dim)" }}><Icon name="volume" size={22} /></div>
      </Panel>

      <Panel x={g.x0} y={g.yb - notch.ph + g.G} w={notch.pw - g.G} h={notch.ph - g.G} path={rect(notch.pw - g.G, notch.ph - g.G, 22)} fill="glass" mode={mode} z={2}>
        <div className="col" style={{ padding: "16px 20px", gap: 12 }}>
          <div className="row" style={{ justifyContent: "space-between", alignItems: "flex-end" }}>
            <div>
              <div style={{ fontSize: 20, fontWeight: 700 }}>{SONGS[0][0]}</div>
              <div style={{ fontSize: 14, color: "var(--dim)" }}>{SONGS[0][1]}</div>
            </div>
            <div className="row" style={{ gap: 16, color: "var(--dim)" }}>
              <button aria-label="Shuffle"><Icon name="shuffle" size={19} /></button>
              <button aria-label="Previous"><Icon name="prev" size={19} /></button>
              <RoundBtn icon={playing ? "pause" : "play"} size={44} light label={playing ? "Pause" : "Play"} onClick={() => setPlaying((p) => !p)} />
              <button aria-label="Next"><Icon name="next" size={19} /></button>
              <button aria-label="Repeat"><Icon name="repeat" size={19} /></button>
            </div>
          </div>
          <div className="row" style={{ gap: 10, fontSize: 12, color: "var(--dim)", fontVariantNumeric: "tabular-nums" }}>
            {clock(pos)}
            <div style={{ flex: 1, height: 6, borderRadius: 6, background: "rgba(255,255,255,0.16)" }}>
              <div className="light" style={{ width: `${(pos / 221) * 100}%`, height: 6, borderRadius: 6 }} />
            </div>
            3:41
          </div>
        </div>
      </Panel>

      <Panel x={g.xr - g.qW} y={g.y2} w={g.qW} h={g.h2} path={rect(g.qW, g.h2, 22)} fill="deep" mode={mode}>
        <div className="abs" style={{ left: 24, top: 22 }}>
          <div style={{ fontSize: 22, fontWeight: 700 }}>Up next</div>
          <div style={{ fontSize: 14, color: "var(--dim)", marginTop: 2 }}>From Chill tối</div>
        </div>
        <div className="abs" style={{ right: 24, top: 22 }}><RoundBtn icon="shuffle" label="Shuffle up next" /></div>
        <div className="abs col" style={{ left: 24, right: 24, top: 96, gap: 14 }}>
          {[3, 4, 5, 6].map((i) => (
            <div key={i} className="row" style={{ gap: 12 }}>
              <Cover i={i} size={44} r={10} />
              <div style={{ flex: 1, minWidth: 0 }}>
                <div style={{ fontSize: 15, fontWeight: 700 }}>{SONGS[i][0]}</div>
                <div style={{ fontSize: 13, color: "var(--dim)" }}>{SONGS[i][1]}</div>
              </div>
              <div style={{ fontSize: 13, color: "var(--faint)", fontVariantNumeric: "tabular-nums" }}>{SONGS[i][2]}</div>
            </div>
          ))}
        </div>
        {[0, 1, 2].map((k) => (
          <div key={k} className="abs" style={{ left: g.qW - 250 + k * 44, top: g.h2 - 210 + k * 14, transform: `rotate(${-18 + k * 9}deg)`, transformOrigin: "bottom right", borderRadius: 22, boxShadow: "0 10px 30px rgba(0,0,0,0.35)" }}>
            <div style={{ width: 200, height: 250, borderRadius: 22, background: `linear-gradient(150deg, ${TINTS[(7 - k) % 7][0]}, ${TINTS[(7 - k) % 7][1]})` }} />
          </div>
        ))}
      </Panel>

    </div>
  );
}
