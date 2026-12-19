import { useEffect, useRef, useState, type CSSProperties, type ReactNode } from "react";
import { Icon } from "./icons";
import { useCover } from "./music";

export const TINTS: [string, string][] = [
  ["#9FC8C2", "#21474F"], ["#E0A57A", "#5A2C22"], ["#A79BE0", "#2C2357"], ["#A6D9A0", "#1F4A30"],
  ["#E09AB8", "#55203E"], ["#D9CF8A", "#4B4520"], ["#8FB4E6", "#1E3256"],
];
const GREYS = ["#B9B9B2", "#8E8E88", "#6F6F6A", "#A3A39C", "#7C7C76", "#C9C9C2"];

export function hashOf(text: string): number {
  let h = 0;
  for (let i = 0; i < text.length; i++) h = (h * 31 + text.charCodeAt(i)) | 0;
  return Math.abs(h);
}

export const RedDot = ({ size = 7 }: { size?: number }) => (
  <span style={{ display: "inline-block", width: size, height: size, borderRadius: size, background: "var(--red)", flex: "none" }} />
);

type Kind = "up2" | "white" | "down" | "plain" | "up";

export function Round({ icon, size = 40, kind = "up2", label, onClick, disabled, children, style }: {
  icon?: string; size?: number; kind?: Kind; label: string; onClick?: () => void; disabled?: boolean; children?: ReactNode; style?: CSSProperties;
}) {
  return (
    <button type="button" aria-label={label} title={label} disabled={disabled} onClick={onClick} className={`press ${kind === "plain" ? "" : kind}`}
      style={{ width: size, height: size, borderRadius: size / 2, flex: "none", display: "flex", alignItems: "center", justifyContent: "center", color: kind === "white" ? "#0b0b0b" : "var(--ink)", ...style }}>
      {icon ? <Icon name={icon} size={Math.round(size * 0.44)} /> : children}
    </button>
  );
}

export function Pill({ children, kind = "up2", icon, h = 40, onClick, disabled, style }: {
  children: ReactNode; kind?: Kind; icon?: string; h?: number; onClick?: () => void; disabled?: boolean; style?: CSSProperties;
}) {
  return (
    <button type="button" onClick={onClick} disabled={disabled} className={`press ${kind === "plain" ? "" : kind}`}
      style={{ height: h, padding: `0 ${Math.round(h * 0.45)}px`, borderRadius: h / 2, display: "inline-flex", alignItems: "center", gap: 8, fontSize: h >= 44 ? 15 : 14, fontWeight: 700, whiteSpace: "nowrap", color: kind === "white" ? "#0b0b0b" : "var(--ink)", flex: "none", ...style }}>
      {icon && <Icon name={icon} size={16} />}
      {children}
    </button>
  );
}

export function Switch<T extends string>({ items, value, onChange, h = 40, full }: { items: [T, string][]; value: T; onChange: (v: T) => void; h?: number; full?: boolean }) {
  return (
    <div className="down" style={{ display: full ? "flex" : "inline-flex", gap: 2, padding: 4, borderRadius: h / 2, flex: "none" }}>
      {items.map(([k, label]) => (
        <button key={k} type="button" onClick={() => onChange(k)} className={k === value ? "up2" : ""}
          style={{ flex: full ? 1 : undefined, height: h - 8, padding: "0 16px", borderRadius: (h - 8) / 2, fontSize: 14, fontWeight: 700, color: k === value ? "var(--ink)" : "var(--dim)", whiteSpace: "nowrap" }}>
          {label}
        </button>
      ))}
    </div>
  );
}

export function Track({ value, onSet, h = 8, label }: { value: number; onSet?: (v: number) => void; h?: number; label: string }) {
  const [drag, setDrag] = useState<number | null>(null);
  const shown = drag ?? value;
  const at = (e: React.PointerEvent<HTMLDivElement>) => {
    const r = e.currentTarget.getBoundingClientRect();
    return Math.min(1, Math.max(0, (e.clientX - r.left) / r.width));
  };
  return (
    <div role="slider" aria-label={label} aria-valuemin={0} aria-valuemax={100} aria-valuenow={Math.round(shown * 100)}
      style={{ flex: 1, minWidth: 40, height: 20, display: "flex", alignItems: "center", cursor: onSet ? "pointer" : "default" }}
      onPointerDown={(e) => { if (!onSet) return; e.currentTarget.setPointerCapture(e.pointerId); setDrag(at(e)); }}
      onPointerMove={(e) => { if (drag !== null) setDrag(at(e)); }}
      onPointerUp={(e) => { if (drag === null) return; const v = at(e); setDrag(null); onSet?.(v); }}>
      <div className="down" style={{ flex: 1, height: h, borderRadius: h }}>
        <div style={{ width: `${Math.max(0, Math.min(1, shown)) * 100}%`, height: h, borderRadius: h, background: "var(--ink)" }} />
      </div>
    </div>
  );
}

export function Art({ src, path, seed = 0, size, w, h, r = 12, fill }: { src?: string | null; path?: string | null; seed?: number; size?: number; w?: number; h?: number; r?: number; fill?: boolean }) {
  const local = useCover(src ? null : path ?? null);
  const url = src || local;
  const [a, b] = TINTS[seed % TINTS.length];
  const W = w ?? size ?? 48, H = h ?? size ?? 48;
  return (
    <div style={{ width: fill ? "100%" : W, height: fill ? "100%" : H, borderRadius: r, flex: "none", overflow: "hidden", background: `linear-gradient(150deg, ${a}, ${b})`, display: "flex", alignItems: "center", justifyContent: "center", color: "rgba(255,255,255,0.55)" }}>
      {url ? <img src={url} alt="" draggable={false} style={{ width: "100%", height: "100%", objectFit: "cover", display: "block" }} /> : Math.min(W, H) >= 64 && <Icon name="note" size={Math.round(Math.min(W, H) * 0.22)} />}
    </div>
  );
}

export function Tray({ children, pad = 6, r = 18, style }: { children: ReactNode; pad?: number; r?: number; style?: CSSProperties }) {
  return <div className="down" style={{ padding: pad, borderRadius: r, flex: "none", ...style }}>{children}</div>;
}

export function Face({ name, url, color, size = 40, online, ring = "#19191a", grey = true }: { name?: string; url?: string | null; color?: string | null; size?: number; online?: boolean; ring?: string; grey?: boolean }) {
  const label = (name || "?").trim().slice(0, 1).toUpperCase();
  const bg = grey ? GREYS[hashOf(name || "?") % GREYS.length] : color || "#8E8E88";
  const d = Math.max(10, Math.round(size / 3));
  return (
    <div style={{ position: "relative", width: size, height: size, flex: "none" }}>
      <div style={{ width: size, height: size, borderRadius: size, overflow: "hidden", background: bg, color: "#0b0b0b", display: "flex", alignItems: "center", justifyContent: "center", fontSize: Math.round(size * 0.42), fontWeight: 700 }}>
        {url ? <img src={url} alt="" draggable={false} style={{ width: "100%", height: "100%", objectFit: "cover" }} /> : label}
      </div>
      {online && <span style={{ position: "absolute", right: -1, bottom: -1, width: d, height: d, borderRadius: d, background: "var(--green)", border: `3px solid ${ring}` }} />}
    </div>
  );
}

export function Toggle({ on, onChange, label }: { on: boolean; onChange: (v: boolean) => void; label: string }) {
  return (
    <button type="button" role="switch" aria-checked={on} aria-label={label} onClick={() => onChange(!on)} className="down"
      style={{ position: "relative", width: 46, height: 28, borderRadius: 14, flex: "none" }}>
      <span style={{ position: "absolute", top: 4, left: on ? 22 : 4, width: 20, height: 20, borderRadius: 10, background: on ? "var(--ink)" : "#5a5a58", transition: "left 140ms ease" }} />
    </button>
  );
}

export function Head({ title, sub, right, dot }: { title: string; sub?: ReactNode; right?: ReactNode; dot?: boolean }) {
  return (
    <div style={{ display: "flex", alignItems: "center", gap: 10, padding: "20px 20px 14px 24px", flex: "none" }}>
      {dot && <RedDot />}
      <div style={{ minWidth: 0, flex: 1 }}>
        <div className="h1 el">{title}</div>
        {sub && <div className="dim el" style={{ fontSize: 13, marginTop: 2 }}>{sub}</div>}
      </div>
      {right}
    </div>
  );
}

export function Note({ children }: { children: ReactNode }) {
  return <div className="dim" style={{ fontSize: 14, padding: "18px 8px", lineHeight: 1.5 }}>{children}</div>;
}

export function Wave({ played, w, h = 40, seed = 1, light = true }: { played: number; w: number; h?: number; seed?: number; light?: boolean }) {
  const dot = 6, gap = 3, step = dot + gap, n = Math.max(1, Math.floor(w / step));
  const on = light ? "#fff" : "var(--ink)";
  const off = light ? "rgba(255,255,255,0.32)" : "rgba(242,242,239,0.25)";
  return (
    <div aria-hidden="true" style={{ height: h, display: "flex", alignItems: "center", gap }}>
      {Array.from({ length: n }, (_, k) => {
        const v = 0.25 + 0.75 * Math.abs(Math.sin(k * 0.37 * seed + 1.3) * Math.cos(k * 0.11 + seed));
        const rows = Math.max(1, Math.floor((h / step) * v));
        const col = k / n < played ? on : off;
        return <div key={k} style={{ width: dot, height: rows * step, background: `radial-gradient(circle, ${col} ${dot / 2 - 0.6}px, transparent ${dot / 2}px) 0 0 / ${dot}px ${step}px repeat-y` }} />;
      })}
    </div>
  );
}

export function useWidth<T extends HTMLElement>(): [React.RefObject<T | null>, number] {
  const ref = useRef<T>(null);
  const [w, setW] = useState(0);
  useEffect(() => {
    const el = ref.current;
    if (!el) return;
    const ob = new ResizeObserver(([e]) => setW(Math.round(e.contentRect.width)));
    ob.observe(el);
    return () => ob.disconnect();
  }, []);
  return [ref, w];
}

export function useSize<T extends HTMLElement>(): [React.RefObject<T | null>, { w: number; h: number }] {
  const ref = useRef<T>(null);
  const [s, setS] = useState({ w: 0, h: 0 });
  useEffect(() => {
    const el = ref.current;
    if (!el) return;
    const ob = new ResizeObserver(([e]) => setS({ w: Math.round(e.contentRect.width), h: Math.round(e.contentRect.height) }));
    ob.observe(el);
    return () => ob.disconnect();
  }, []);
  return [ref, s];
}
