import { useId, useMemo, type CSSProperties, type ReactNode } from "react";

export type GlassMode = "liquid" | "frosted" | "off";
export type Fill = "glass" | "deep" | { from: string; to: string; image?: string };

const mapCache = new Map<string, string>();

function displacementMap(path: string, w: number, h: number, band: number): string {
  const key = `${path}|${w}|${h}|${band}`;
  const hit = mapCache.get(key);
  if (hit) return hit;
  const s = 0.5;
  const cw = Math.max(2, Math.ceil(w * s));
  const ch = Math.max(2, Math.ceil(h * s));
  const mask = document.createElement("canvas");
  mask.width = cw;
  mask.height = ch;
  const m = mask.getContext("2d")!;
  m.scale(s, s);
  m.fillStyle = "#fff";
  m.fill(new Path2D(path));
  const soft = document.createElement("canvas");
  soft.width = cw;
  soft.height = ch;
  const g = soft.getContext("2d", { willReadFrequently: true })!;
  g.fillStyle = "#000";
  g.fillRect(0, 0, cw, ch);
  g.filter = `blur(${band * s}px)`;
  g.drawImage(mask, 0, 0);
  const blurred = g.getImageData(0, 0, cw, ch).data;
  const inside = m.getImageData(0, 0, cw, ch).data;
  const out = new ImageData(cw, ch);
  const v = (x: number, y: number) => blurred[(Math.min(ch - 1, Math.max(0, y)) * cw + Math.min(cw - 1, Math.max(0, x))) * 4] / 255;
  for (let y = 0; y < ch; y++) {
    for (let x = 0; x < cw; x++) {
      const i = (y * cw + x) * 4;
      let r = 128, gg = 128;
      if (inside[i + 3] > 0) {
        const c = v(x, y);
        const strength = Math.min(1, Math.max(0, (1 - c) * 2));
        if (strength > 0.001) {
          const dx = v(x + 1, y) - v(x - 1, y);
          const dy = v(x, y + 1) - v(x, y - 1);
          const len = Math.hypot(dx, dy) || 1;
          const k = strength * strength;
          r = 128 + (dx / len) * k * 127;
          gg = 128 + (dy / len) * k * 127;
        }
      }
      out.data[i] = r;
      out.data[i + 1] = gg;
      out.data[i + 2] = 128;
      out.data[i + 3] = 255;
    }
  }
  const o = document.createElement("canvas");
  o.width = cw;
  o.height = ch;
  o.getContext("2d")!.putImageData(out, 0, 0);
  const url = o.toDataURL("image/png");
  mapCache.set(key, url);
  return url;
}

const glassTint = "linear-gradient(160deg, rgba(255,255,255,0.13), rgba(255,255,255,0.05))";
const deepTint = "linear-gradient(160deg, rgba(22,23,27,0.78), rgba(22,23,27,0.64))";

export function Panel(props: {
  x: number;
  y: number;
  w: number;
  h: number;
  path: string;
  fill: Fill;
  mode: GlassMode;
  z?: number;
  children?: ReactNode;
  drag?: boolean;
}) {
  const { x, y, w, h, path, fill, mode, z = 1, children, drag } = props;
  const id = useId().replace(/:/g, "");
  const isCover = typeof fill !== "string";
  const refract = mode === "liquid" && !isCover;
  const map = useMemo(() => (refract ? displacementMap(path, w, h, 18) : ""), [refract, path, w, h]);

  let fillStyle: CSSProperties;
  if (isCover) {
    fillStyle = fill.image
      ? { background: `linear-gradient(180deg, rgba(0,0,0,0.05) 35%, rgba(0,0,0,0.62)), center / cover no-repeat url("${fill.image}"), linear-gradient(150deg, ${fill.from}, ${fill.to})` }
      : { background: `linear-gradient(150deg, ${fill.from}, ${fill.to})` };
  } else if (mode === "off") {
    fillStyle = { background: fill === "deep" ? "#16171b" : "#26272b" };
  } else {
    const blur = fill === "deep" ? 30 : mode === "liquid" ? 14 : 30;
    const chain = `${refract ? `url(#${id}) ` : ""}blur(${blur}px) saturate(170%)`;
    fillStyle = { background: fill === "deep" ? deepTint : glassTint, backdropFilter: chain, WebkitBackdropFilter: chain };
  }

  return (
    <div className="abs" style={{ left: x, top: y, width: w, height: h, zIndex: z }} data-tauri-drag-region={drag ? true : undefined}>
      {refract && (
        <svg width="0" height="0" style={{ position: "absolute" }} aria-hidden="true">
          <filter id={id} x="0" y="0" width={w} height={h} filterUnits="userSpaceOnUse" colorInterpolationFilters="sRGB">
            <feImage href={map} x="0" y="0" width={w} height={h} preserveAspectRatio="none" result="map" />
            <feDisplacementMap in="SourceGraphic" in2="map" scale="46" xChannelSelector="R" yChannelSelector="G" />
          </filter>
        </svg>
      )}
      <div className="abs" style={{ inset: 0, clipPath: `path('${path}')`, ...fillStyle }} data-tauri-drag-region={drag ? true : undefined} />
      <svg className="abs" width={w} height={h} style={{ inset: 0, pointerEvents: "none" }} aria-hidden="true">
        <path d={path} fill="none" stroke={isCover ? "rgba(255,255,255,0.10)" : "rgba(255,255,255,0.14)"} strokeWidth="1" />
      </svg>
      <div className="abs" style={{ inset: 0, clipPath: `path('${path}')` }} data-tauri-drag-region={drag ? true : undefined}>
        {children}
      </div>
    </div>
  );
}
