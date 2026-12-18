export type Pt = [number, number];

export function roundedPath(pts: Pt[], r: number): string {
  const n = pts.length;
  const segs: { a: Pt; b: Pt; r: number; sweep: number }[] = [];
  for (let i = 0; i < n; i++) {
    const A = pts[(i - 1 + n) % n], P = pts[i], C = pts[(i + 1) % n];
    const la = Math.hypot(A[0] - P[0], A[1] - P[1]);
    const lc = Math.hypot(C[0] - P[0], C[1] - P[1]);
    const ri = Math.min(r, la / 2, lc / 2);
    const a: Pt = [P[0] + ((A[0] - P[0]) / la) * ri, P[1] + ((A[1] - P[1]) / la) * ri];
    const b: Pt = [P[0] + ((C[0] - P[0]) / lc) * ri, P[1] + ((C[1] - P[1]) / lc) * ri];
    const cross = (P[0] - A[0]) * (C[1] - P[1]) - (P[1] - A[1]) * (C[0] - P[0]);
    segs.push({ a, b, r: ri, sweep: cross > 0 ? 1 : 0 });
  }
  const f = (v: number) => v.toFixed(1);
  const s = segs[n - 1].b;
  let d = `M${f(s[0])},${f(s[1])}`;
  for (const g of segs) d += ` L${f(g.a[0])},${f(g.a[1])} A${f(g.r)},${f(g.r)} 0 0 ${g.sweep} ${f(g.b[0])},${f(g.b[1])}`;
  return d + " Z";
}

export const rect = (w: number, h: number, r: number) => roundedPath([[0, 0], [w, 0], [w, h], [0, h]], r);

export const notchBottomRight = (w: number, h: number, nw: number, nh: number, r: number) =>
  roundedPath([[0, 0], [w, 0], [w, h - nh], [w - nw, h - nh], [w - nw, h], [0, h]], r);

export const notchBottomLeft = (w: number, h: number, nw: number, nh: number, r: number) =>
  roundedPath([[0, 0], [w, 0], [w, h], [nw, h], [nw, h - nh], [0, h - nh]], r);

export const lShape = (h: number, barW: number, railW: number, barH: number, r: number) =>
  roundedPath([[0, 0], [barW, 0], [barW, barH], [railW, barH], [railW, h], [0, h]], r);
