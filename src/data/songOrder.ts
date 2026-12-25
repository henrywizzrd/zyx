// The order a list of songs is shown and played in (26/12, asked for by testers: newest songs on top). Chosen on the
// playlist page, remembered per list. No React and no database here (scripts/test/song-order.test.js).
// ---- pure
export type SongOrder = 'own' | 'new' | 'old' | 'az';
type Song = { title: string; addedAt?: number };

// own: as the list is kept. Lists that keep the newest song first themselves (Liked Songs, Downloaded) have no 'own':
// there 'new' is the list as it is
export function sortSongs<T extends Song>(rows: T[], order: SongOrder, newestFirst = false): T[] {
  if (order === 'az') return [...rows].sort((a, b) => a.title.localeCompare(b.title, undefined, { sensitivity: 'base', numeric: true }));
  if (newestFirst) return order === 'old' ? [...rows].reverse() : rows;
  if (order === 'own') return rows;
  // songs added in one go share a time: they keep their order, seen from the same end
  const list = rows.map((r, i) => ({ r, i, at: r.addedAt ?? 0 })).sort((a, b) => a.at - b.at || a.i - b.i);
  if (order === 'new') list.reverse();
  return list.map((x) => x.r);
}
// ---- end
