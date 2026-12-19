const P: Record<string, string> = {
  home: "M4 11l8-7 8 7v8a1 1 0 0 1-1 1h-4v-6h-6v6H5a1 1 0 0 1-1-1z",
  lib: "M5 7h14v13H5zM8 4h8",
  search: "M11 4a7 7 0 1 1 0 14a7 7 0 0 1 0-14zM20 20l-4-4",
  live: "M12 10a2 2 0 1 1 0 4a2 2 0 0 1 0-4zM8.5 8.5a5 5 0 0 0 0 7M15.5 8.5a5 5 0 0 1 0 7M6 6a8.5 8.5 0 0 0 0 12M18 6a8.5 8.5 0 0 1 0 12",
  bell: "M6 16V11a6 6 0 0 1 12 0v5l2 2H4zM10 20a2 2 0 0 0 4 0",
  gear: "M12 9a3 3 0 1 1 0 6a3 3 0 0 1 0-6zM12 3v3M12 18v3M3 12h3M18 12h3M5.6 5.6l2.1 2.1M16.3 16.3l2.1 2.1M5.6 18.4l2.1-2.1M16.3 7.7l2.1-2.1",
  play: "M8 5l11 7-11 7z",
  pause: "M7 5h3v14H7zM14 5h3v14h-3z",
  prev: "M18 6l-8 6 8 6zM6 6v12",
  next: "M6 6l8 6-8 6zM18 6v12",
  shuffle: "M4 7h3l10 10h3M4 17h3l3-3M14 10l3-3h3M18 5l2 2-2 2M18 15l2 2-2 2",
  repeat: "M5 10V9a3 3 0 0 1 3-3h11l-3-3M19 14v1a3 3 0 0 1-3 3H5l3 3",
  volume: "M4 10h4l5-4v12l-5-4H4zM16 9a4 4 0 0 1 0 6",
  lyrics: "M4 6h16M4 11h10M4 16h13",
  queue: "M4 6h12M4 11h12M4 16h7M17 14v6l4-3z",
  note: "M9 18V5l11-2v13M6 15a3 3 0 1 1 0 6a3 3 0 0 1 0-6zM17 13a3 3 0 1 1 0 6a3 3 0 0 1 0-6z",
  min: "M6 12h12",
  max: "M6 6h12v12H6z",
  close: "M6 6l12 12M18 6L6 18",
  heart: "M12 20s-7-4.4-7-10a4 4 0 0 1 7-2.6A4 4 0 0 1 19 10c0 5.6-7 10-7 10z",
  comment: "M5 5h14v10H9l-4 4z",
  feed: "M5 5h14v10H9l-4 4z",
  new: "M4 17l6-6 4 4 6-7",
  headphones: "M5 15v-3a7 7 0 0 1 14 0v3M4 14h4v6H5.5A1.5 1.5 0 0 1 4 18.5zM16 14h4v4.5a1.5 1.5 0 0 1-1.5 1.5H16z",
  plus: "M12 5v14M5 12h14",
  more: "M6 12h.01M12 12h.01M18 12h.01",
  back: "M15 5l-7 7 7 7",
  down: "M6 9l6 6 6-6",
  check: "M5 12l5 5 9-10",
  folder: "M4 7h6l2 2h8v9H4z",
  grid: "M5 5h6v6H5zM13 5h6v6h-6zM5 13h6v6H5zM13 13h6v6h-6z",
  share: "M12 4v11M8 8l4-4 4 4M5 13v6h14v-6",
  refresh: "M19 8a7 7 0 1 0 1 6M19 3v5h-5",
  out: "M10 5H5v14h5M14 8l4 4-4 4M18 12H9",
  sliders: "M5 7h14M5 17h14M9 5v4M15 15v4",
  doc: "M7 4h7l4 4v12H7zM10 12h5M10 16h5",
  info: "M12 4a8 8 0 1 1 0 16a8 8 0 0 1 0-16zM12 11v5M12 8v.5",
  next2: "M5 12h10M11 8l4 4-4 4M19 6v12",
  user: "M12 4a4 4 0 1 1 0 8a4 4 0 0 1 0-8zM4 20a8 8 0 0 1 16 0",
  album: "M12 4a8 8 0 1 1 0 16a8 8 0 0 1 0-16zM12 10a2 2 0 1 1 0 4a2 2 0 0 1 0-4z",
  external: "M14 4h6v6M20 4l-9 9M18 14v6H4V6h6",
  lock: "M5 11h14v9H5zM8 11V8a4 4 0 0 1 8 0v3",
  person: "M12 5a4 4 0 1 1 0 8a4 4 0 0 1 0-8zM4 20c1.5-4 4.5-6 8-6s6.5 2 8 6",
};

export function Icon({ name, size = 20, stroke = 2 }: { name: keyof typeof P | string; size?: number; stroke?: number }) {
  const filled = name === "play" || name === "pause";
  return (
    <svg aria-hidden="true" width={size} height={size} viewBox="0 0 24 24" fill={filled ? "currentColor" : "none"} stroke={filled ? "none" : "currentColor"} strokeWidth={stroke} strokeLinecap="round" strokeLinejoin="round">
      <path d={P[name]} />
    </svg>
  );
}
