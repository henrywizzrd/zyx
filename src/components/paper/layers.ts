// Made by the export of the approved paper mock (27/12): every sheet of paper as one picture, where it lies in a 368-wide
// phone, how deep it is (z), how far it sways and bobs. Do not edit by hand.
/* eslint-disable */
export type PaperLayer = { f?: string; cover?: 1; sky?: 1; fall?: 1; page?: 1; rock?: 1; fish?: string; k?: number; z: number; sway: number; bob: number; p: number; x?: number; y?: number; w?: number; h?: number; ih?: number };
export type PaperLand = { f: string; z: number; sway: number; bob: number; p: number; x: number; y: number; dy: number; w: number; h: number; c: string };
export type PaperPage = { layers: PaperLayer[]; lands: PaperLand[] };
export const PAPER_IMG: Record<string, number> = {
  'bird': require('../../../assets/paper/bird.webp'),
  'boat': require('../../../assets/paper/boat.webp'),
  'card': require('../../../assets/paper/card.webp'),
  'edge-0': require('../../../assets/paper/edge-0.webp'),
  'edge-1': require('../../../assets/paper/edge-1.webp'),
  'edge-2': require('../../../assets/paper/edge-2.webp'),
  'edge-3': require('../../../assets/paper/edge-3.webp'),
  'fir-1': require('../../../assets/paper/fir-1.webp'),
  'fir-2': require('../../../assets/paper/fir-2.webp'),
  'fish-a': require('../../../assets/paper/fish-a.webp'),
  'fish-b': require('../../../assets/paper/fish-b.webp'),
  'fish-g': require('../../../assets/paper/fish-g.webp'),
  'forest-fall-1': require('../../../assets/paper/forest-fall-1.webp'),
  'forest-feed-0': require('../../../assets/paper/forest-feed-0.webp'),
  'forest-feed-1': require('../../../assets/paper/forest-feed-1.webp'),
  'forest-feed-2': require('../../../assets/paper/forest-feed-2.webp'),
  'forest-home-0': require('../../../assets/paper/forest-home-0.webp'),
  'forest-home-1': require('../../../assets/paper/forest-home-1.webp'),
  'forest-home-2': require('../../../assets/paper/forest-home-2.webp'),
  'forest-home-3': require('../../../assets/paper/forest-home-3.webp'),
  'forest-home-4': require('../../../assets/paper/forest-home-4.webp'),
  'forest-home-5': require('../../../assets/paper/forest-home-5.webp'),
  'forest-home-6': require('../../../assets/paper/forest-home-6.webp'),
  'forest-home-7': require('../../../assets/paper/forest-home-7.webp'),
  'forest-home-land-0': require('../../../assets/paper/forest-home-land-0.webp'),
  'forest-home-land-1': require('../../../assets/paper/forest-home-land-1.webp'),
  'forest-home-land-2': require('../../../assets/paper/forest-home-land-2.webp'),
  'forest-home-land-3': require('../../../assets/paper/forest-home-land-3.webp'),
  'forest-home-land-4': require('../../../assets/paper/forest-home-land-4.webp'),
  'forest-home-land-5': require('../../../assets/paper/forest-home-land-5.webp'),
  'forest-home-sky': require('../../../assets/paper/forest-home-sky.webp'),
  'forest-lib-0': require('../../../assets/paper/forest-lib-0.webp'),
  'forest-lib-1': require('../../../assets/paper/forest-lib-1.webp'),
  'forest-lib-2': require('../../../assets/paper/forest-lib-2.webp'),
  'forest-lib-3': require('../../../assets/paper/forest-lib-3.webp'),
  'forest-lib-4': require('../../../assets/paper/forest-lib-4.webp'),
  'forest-lib-5': require('../../../assets/paper/forest-lib-5.webp'),
  'forest-play-0': require('../../../assets/paper/forest-play-0.webp'),
  'forest-play-1': require('../../../assets/paper/forest-play-1.webp'),
  'forest-play-land-0': require('../../../assets/paper/forest-play-land-0.webp'),
  'forest-play-land-1': require('../../../assets/paper/forest-play-land-1.webp'),
  'forest-play-land-2': require('../../../assets/paper/forest-play-land-2.webp'),
  'forest-play-land-3': require('../../../assets/paper/forest-play-land-3.webp'),
  'forest-play-land-4': require('../../../assets/paper/forest-play-land-4.webp'),
  'forest-play-sky': require('../../../assets/paper/forest-play-sky.webp'),
  'grain': require('../../../assets/paper/grain.png'),
  'sea-edge-2': require('../../../assets/paper/sea-edge-2.webp'),
  'sea-edge-4': require('../../../assets/paper/sea-edge-4.webp'),
  'forest-edge-2': require('../../../assets/paper/forest-edge-2.webp'),
  'forest-edge-4': require('../../../assets/paper/forest-edge-4.webp'),
  'sea-feed-0': require('../../../assets/paper/sea-feed-0.webp'),
  'sea-feed-1': require('../../../assets/paper/sea-feed-1.webp'),
  'sea-feed-2': require('../../../assets/paper/sea-feed-2.webp'),
  'sea-feed-3': require('../../../assets/paper/sea-feed-3.webp'),
  'sea-home-0': require('../../../assets/paper/sea-home-0.webp'),
  'sea-home-1': require('../../../assets/paper/sea-home-1.webp'),
  'sea-home-2': require('../../../assets/paper/sea-home-2.webp'),
  'sea-home-3': require('../../../assets/paper/sea-home-3.webp'),
  'sea-home-4': require('../../../assets/paper/sea-home-4.webp'),
  'sea-home-5': require('../../../assets/paper/sea-home-5.webp'),
  'sea-home-6': require('../../../assets/paper/sea-home-6.webp'),
  'sea-home-land-0': require('../../../assets/paper/sea-home-land-0.webp'),
  'sea-home-land-1': require('../../../assets/paper/sea-home-land-1.webp'),
  'sea-home-land-2': require('../../../assets/paper/sea-home-land-2.webp'),
  'sea-home-land-3': require('../../../assets/paper/sea-home-land-3.webp'),
  'sea-home-land-4': require('../../../assets/paper/sea-home-land-4.webp'),
  'sea-home-land-5': require('../../../assets/paper/sea-home-land-5.webp'),
  'sea-home-sky': require('../../../assets/paper/sea-home-sky.webp'),
  'sea-lib-0': require('../../../assets/paper/sea-lib-0.webp'),
  'sea-lib-1': require('../../../assets/paper/sea-lib-1.webp'),
  'sea-lib-2': require('../../../assets/paper/sea-lib-2.webp'),
  'sea-lib-3': require('../../../assets/paper/sea-lib-3.webp'),
  'sea-lib-4': require('../../../assets/paper/sea-lib-4.webp'),
  'sea-lib-sky': require('../../../assets/paper/sea-lib-sky.webp'),
  'sea-play-0': require('../../../assets/paper/sea-play-0.webp'),
  'sea-play-1': require('../../../assets/paper/sea-play-1.webp'),
  'sea-play-2': require('../../../assets/paper/sea-play-2.webp'),
  'sea-play-3': require('../../../assets/paper/sea-play-3.webp'),
  'sea-play-4': require('../../../assets/paper/sea-play-4.webp'),
  'sea-play-5': require('../../../assets/paper/sea-play-5.webp'),
  'sea-play-6': require('../../../assets/paper/sea-play-6.webp'),
  'sea-play-land-0': require('../../../assets/paper/sea-play-land-0.webp'),
  'sea-play-land-1': require('../../../assets/paper/sea-play-land-1.webp'),
  'sea-play-land-2': require('../../../assets/paper/sea-play-land-2.webp'),
  'sea-play-land-3': require('../../../assets/paper/sea-play-land-3.webp'),
  'sea-play-land-4': require('../../../assets/paper/sea-play-land-4.webp'),
  'sea-play-sky': require('../../../assets/paper/sea-play-sky.webp'),
  'sign': require('../../../assets/paper/sign.webp'),
  'streak-fir': require('../../../assets/paper/streak-fir.webp'),
  'streak-forest-back': require('../../../assets/paper/streak-forest-back.webp'),
  'streak-forest-front': require('../../../assets/paper/streak-forest-front.webp'),
  'streak-sea-back': require('../../../assets/paper/streak-sea-back.webp'),
  'streak-sea-front': require('../../../assets/paper/streak-sea-front.webp'),
  'weed-1': require('../../../assets/paper/weed-1.webp'),
  'weed-2': require('../../../assets/paper/weed-2.webp'),
  'wing-far': require('../../../assets/paper/wing-far.webp'),
  'wing-near': require('../../../assets/paper/wing-near.webp'),
};
export const PAPER_PAGES: Record<'sea' | 'forest', Record<'home' | 'play', PaperPage>> = {"sea": {"home": {"layers": [{"z": 0, "sway": 0, "bob": 0, "p": 1.93, "f": "sea-home-sky", "sky": 1, "x": 0, "y": 0, "w": 368, "h": 586}, {"z": 0.12, "sway": 1, "bob": 0, "p": 4.93, "f": "sea-home-0", "x": 238.8, "y": 86.0, "w": 98.4, "h": 98.0}, {"z": 0.24, "sway": 7, "bob": 0, "p": 3.91, "f": "sea-home-1", "x": 18.4, "y": 110.0, "w": 248.4, "h": 54.0}, {"z": 0.3, "sway": 1, "bob": 0, "p": 5.27, "f": "sea-home-2", "x": 54.0, "y": 96.0, "w": 220.0, "h": 136.0}, {"z": 0.42, "sway": 6, "bob": 2, "p": 0.07, "f": "sea-home-3", "x": -44.0, "y": 144.4, "w": 456.0, "h": 181.6}, {"z": 0.55, "sway": 13, "bob": 4, "p": 1.87, "f": "sea-home-4", "x": 190.0, "y": 130.4, "w": 78.0, "h": 80.0, "rock": 1}, {"z": 0.68, "sway": 10, "bob": 4, "p": 3.14, "f": "sea-home-5", "x": -44.0, "y": 132.8, "w": 456.0, "h": 193.2}, {"z": 1, "sway": 11, "bob": 3, "p": 5.29, "f": "sea-home-6", "x": -44.0, "y": 110.4, "w": 456.0, "h": 225.6, "page": 1}], "lands": [{"z": 1, "sway": 3, "bob": 1.4, "p": 5.73, "f": "sea-home-land-0", "x": -44.0, "dy": -26.4, "w": 456.0, "h": 72.4, "y": 262, "c": "#325d80"}, {"z": 1, "sway": 4, "bob": 1.4, "p": 0.78, "f": "sea-home-land-1", "x": -44.0, "dy": -29.2, "w": 456.0, "h": 74.8, "y": 400, "c": "#2d5475"}, {"z": 1, "sway": 5, "bob": 1.4, "p": 0.36, "f": "sea-home-land-2", "x": -44.0, "dy": -53.6, "w": 456.0, "h": 99.6, "y": 562, "c": "#254867"}, {"z": 1, "sway": 6, "bob": 1.4, "p": 4.21, "f": "sea-home-land-3", "x": -44.0, "dy": -25.6, "w": 456.0, "h": 71.6, "y": 712, "c": "#1f3b56"}, {"z": 1, "sway": 7, "bob": 1.4, "p": 2.56, "f": "sea-home-land-4", "x": -44.0, "dy": -41.2, "w": 456.0, "h": 87.2, "y": 880, "c": "#183047"}, {"z": 1, "sway": 8, "bob": 1.4, "p": 0.91, "f": "sea-home-land-5", "x": -44.0, "dy": -28.0, "w": 456.0, "h": 74.0, "y": 1060, "c": "#16283b"}]}, "play": {"layers": [{"z": 0, "sway": 0, "bob": 0, "p": 2.9, "f": "sea-play-sky", "sky": 1, "x": 0, "y": 0, "w": 368, "h": 760}, {"z": 0.12, "sway": 1, "bob": 0, "p": 0.66, "f": "sea-play-0", "x": 207.2, "y": 50.4, "w": 141.6, "h": 141.2}, {"z": 0.24, "sway": 7, "bob": 0, "p": 5.04, "f": "sea-play-1", "x": 2.4, "y": 170.0, "w": 369.2, "h": 86.0}, {"z": 0.3, "sway": 1, "bob": 0, "p": 0.09, "f": "sea-play-2", "x": -44.0, "y": 240.0, "w": 273.6, "h": 162.0}, {"z": 0.42, "sway": 6, "bob": 2, "p": 5.12, "f": "sea-play-3", "x": -44.0, "y": 306.4, "w": 456.0, "h": 193.6}, {"cover": 1, "z": 0.5, "sway": 3, "bob": 3, "p": 1}, {"z": 0.55, "sway": 13, "bob": 4, "p": 0.03, "f": "sea-play-4", "x": 126.8, "y": 281.6, "w": 101.2, "h": 104.0, "rock": 1}, {"z": 0.68, "sway": 10, "bob": 4, "p": 2.58, "f": "sea-play-5", "x": -44.0, "y": 288.8, "w": 456.0, "h": 211.2}, {"z": 1, "sway": 11, "bob": 3, "p": 5.35, "f": "sea-play-6", "x": -44.0, "y": 308.0, "w": 456.0, "h": 198.0, "page": 1}], "lands": [{"z": 1, "sway": 3, "bob": 1.4, "p": 4.6, "f": "sea-play-land-0", "x": -44.0, "dy": -23.6, "w": 456.0, "h": 69.6, "y": 418, "c": "#325d80"}, {"z": 1, "sway": 4, "bob": 1.4, "p": 2.73, "f": "sea-play-land-1", "x": -44.0, "dy": -25.2, "w": 456.0, "h": 70.8, "y": 434, "c": "#2d5475"}, {"z": 1, "sway": 5, "bob": 1.4, "p": 1.99, "f": "sea-play-land-2", "x": -44.0, "dy": -25.6, "w": 456.0, "h": 71.6, "y": 449, "c": "#254867"}, {"z": 1, "sway": 6, "bob": 1.4, "p": 2.12, "f": "sea-play-land-3", "x": -44.0, "dy": -22.8, "w": 456.0, "h": 68.4, "y": 708, "c": "#1f3b56"}, {"z": 1, "sway": 7, "bob": 1.4, "p": 5.29, "f": "sea-play-land-4", "x": -44.0, "dy": -23.6, "w": 456.0, "h": 69.6, "y": 756, "c": "#183047"}]}}, "forest": {"home": {"layers": [{"z": 0, "sway": 0, "bob": 0, "p": 1.93, "f": "forest-home-sky", "sky": 1, "x": 0, "y": 0, "w": 368, "h": 586}, {"z": 0.12, "sway": 1, "bob": 0, "p": 4.93, "f": "forest-home-0", "x": 238.8, "y": 86.0, "w": 98.4, "h": 98.0}, {"z": 0.2, "sway": 7, "bob": 0, "p": 3.91, "f": "forest-home-1", "x": 16.8, "y": 110.4, "w": 88.4, "h": 53.2}, {"z": 0.26, "sway": 2, "bob": 0.6, "p": 5.27, "f": "forest-home-2", "x": -44.0, "y": 93.2, "w": 456.0, "h": 230.0}, {"z": 0.42, "sway": 2.4, "bob": 0.7, "p": 1, "f": "forest-home-3", "x": -44.0, "y": 120.0, "w": 456.0, "h": 203.2}, {"z": 0.42, "sway": 2.4, "bob": 0.7, "p": 1, "f": "forest-fall-1", "fall": 1, "x": 178, "y": 159, "w": 60, "h": 79, "ih": 240}, {"z": 0.42, "sway": 2.4, "bob": 0.7, "p": 1, "f": "forest-home-4", "x": 7.6, "y": 116.0, "w": 394.8, "h": 185.2}, {"z": 0.42, "sway": 2.4, "bob": 0.7, "p": 1, "f": "forest-home-5", "x": 137.2, "y": 224.0, "w": 137.6, "h": 38.8}, {"z": 0.5, "sway": 3, "bob": 0.9, "p": 0.78, "f": "forest-home-6", "x": -44.0, "y": 113.2, "w": 456.0, "h": 212.8}, {"z": 1, "sway": 3, "bob": 1.2, "p": 4.7, "f": "forest-home-7", "x": -44.0, "y": 91.2, "w": 456.0, "h": 244.8, "page": 1}], "lands": [{"z": 1, "sway": 3, "bob": 1.4, "p": 1.08, "f": "forest-home-land-0", "x": -44.0, "dy": -26.4, "w": 456.0, "h": 72.4, "y": 262, "c": "#347666"}, {"z": 1, "sway": 4, "bob": 1.4, "p": 2.61, "f": "forest-home-land-1", "x": -44.0, "dy": -29.2, "w": 456.0, "h": 74.8, "y": 400, "c": "#2d695a"}, {"z": 1, "sway": 5, "bob": 1.4, "p": 0.36, "f": "forest-home-land-2", "x": -44.0, "dy": -58.8, "w": 456.0, "h": 104.8, "y": 562, "c": "#26594d"}, {"z": 1, "sway": 6, "bob": 1.4, "p": 4.21, "f": "forest-home-land-3", "x": -44.0, "dy": -25.6, "w": 456.0, "h": 71.6, "y": 712, "c": "#214e45"}, {"z": 1, "sway": 7, "bob": 1.4, "p": 2.41, "f": "forest-home-land-4", "x": -44.0, "dy": -54.4, "w": 456.0, "h": 100.0, "y": 880, "c": "#183b35"}, {"z": 1, "sway": 8, "bob": 1.4, "p": 3.52, "f": "forest-home-land-5", "x": -44.0, "dy": -28.0, "w": 456.0, "h": 74.0, "y": 1060, "c": "#16312c"}]}, "play": {"layers": [{"z": 0, "sway": 0, "bob": 0, "p": 2.9, "f": "forest-play-sky", "sky": 1, "x": 0, "y": 0, "w": 368, "h": 760}, {"z": 0.12, "sway": 1, "bob": 0, "p": 0.66, "f": "forest-play-0", "x": 207.2, "y": 50.4, "w": 141.6, "h": 141.2}, {"z": 0.2, "sway": 7, "bob": 0, "p": 5.04, "f": "forest-play-1", "x": -9.2, "y": 154.4, "w": 403.2, "h": 84.4}, {"z": 0.26, "sway": 2, "bob": 0.6, "p": 0.09, "f": "forest-home-2", "x": -44.0, "y": 263.2, "w": 456.0, "h": 230.0}, {"z": 0.42, "sway": 2.4, "bob": 0.7, "p": 1, "f": "forest-home-3", "x": -44.0, "y": 290.0, "w": 456.0, "h": 203.2}, {"z": 0.42, "sway": 2.4, "bob": 0.7, "p": 1, "f": "forest-fall-1", "fall": 1, "x": 178, "y": 329, "w": 60, "h": 79, "ih": 240}, {"z": 0.42, "sway": 2.4, "bob": 0.7, "p": 1, "f": "forest-home-4", "x": 7.6, "y": 286.0, "w": 394.8, "h": 185.2}, {"z": 0.42, "sway": 2.4, "bob": 0.7, "p": 1, "f": "forest-home-5", "x": 137.2, "y": 394.0, "w": 137.6, "h": 38.8}, {"cover": 1, "z": 0.5, "sway": 3, "bob": 3, "p": 1}, {"z": 0.5, "sway": 3, "bob": 0.9, "p": 2.73, "f": "forest-home-6", "x": -44.0, "y": 283.2, "w": 456.0, "h": 212.8}, {"z": 1, "sway": 3, "bob": 1.2, "p": 1.99, "f": "forest-home-7", "x": -44.0, "y": 261.2, "w": 456.0, "h": 244.8, "page": 1}], "lands": [{"z": 1, "sway": 3, "bob": 1.4, "p": 2.12, "f": "forest-play-land-0", "x": -44.0, "dy": -23.6, "w": 456.0, "h": 69.6, "y": 418, "c": "#347666"}, {"z": 1, "sway": 4, "bob": 1.4, "p": 5.29, "f": "forest-play-land-1", "x": -44.0, "dy": -25.2, "w": 456.0, "h": 70.8, "y": 434, "c": "#2d695a"}, {"z": 1, "sway": 5, "bob": 1.4, "p": 3.9, "f": "forest-play-land-2", "x": -44.0, "dy": -25.6, "w": 456.0, "h": 71.6, "y": 449, "c": "#26594d"}, {"z": 1, "sway": 6, "bob": 1.4, "p": 1.63, "f": "forest-play-land-3", "x": -44.0, "dy": -22.8, "w": 456.0, "h": 68.4, "y": 708, "c": "#214e45"}, {"z": 1, "sway": 7, "bob": 1.4, "p": 4.62, "f": "forest-play-land-4", "x": -44.0, "dy": -23.6, "w": 456.0, "h": 69.6, "y": 756, "c": "#183b35"}]}}};

// The other pages (27/12): Feed, Library, a playlist, Search and Settings, Live. Most are Home's or the player's sheets standing
// higher or lower; the lists below hold only what is new in each. tops: where the sheets of the page begin
export const PAPER_FEED: Record<'sea' | 'forest', PaperLayer[]> = {"sea": [{"z": 0.5, "sway": 2, "bob": 0.6, "p": 5.73, "f": "sea-feed-0", "x": 267.6, "y": 112.8, "w": 80.0, "h": 112.4}, {"z": 0.56, "sway": 9, "bob": 3.5, "p": 1, "f": "sea-feed-1", "x": 136.8, "y": 172.4, "w": 62.0, "h": 36.4, "rock": 1}, {"z": 0.56, "sway": 9, "bob": 3.5, "p": 2.4, "f": "sea-feed-2", "x": 208.4, "y": 171.6, "w": 47.2, "h": 28.8, "rock": 1}, {"z": 0.56, "sway": 9, "bob": 3.5, "p": 4, "f": "sea-feed-3", "x": 100.0, "y": 185.2, "w": 43.6, "h": 26.8, "rock": 1}], "forest": [{"z": 0.6, "sway": 12, "bob": 5, "p": 1, "f": "forest-feed-0", "x": 185.2, "y": 102.4, "w": 66.4, "h": 54.4, "rock": 1}, {"z": 0.6, "sway": 12, "bob": 5, "p": 2.2, "f": "forest-feed-1", "x": 253.6, "y": 96.0, "w": 51.6, "h": 42.4, "rock": 1}, {"z": 0.6, "sway": 12, "bob": 5, "p": 3.6, "f": "forest-feed-2", "x": 136.0, "y": 126.8, "w": 46.0, "h": 37.6, "rock": 1}]};
export const PAPER_LIB: Record<'sea' | 'forest', PaperLayer[]> = {"sea": [{"z": 0, "sway": 0, "bob": 0, "p": 1, "f": "sea-lib-sky", "sky": 1, "x": 0, "y": 0, "w": 368, "h": 560}, {"z": 0.1, "sway": 5, "bob": 0, "p": 5.35, "f": "sea-lib-0", "x": 12.4, "y": -90.0, "w": 320.8, "h": 353.6}, {"z": 0.22, "sway": 2, "bob": 1, "p": 4.6, "f": "sea-lib-1", "x": -44.0, "y": -90.0, "w": 456.0, "h": 374.8}, {"z": 0.36, "sway": 3, "bob": 1, "p": 2.73, "f": "sea-lib-2", "x": -44.0, "y": -90.0, "w": 456.0, "h": 374.8}, {"fish": "a", "k": 1.032, "x": 126, "y": 118.9, "z": 0.45, "sway": 0, "bob": 0, "p": 1}, {"fish": "g", "k": 0.526, "x": 238, "y": 81.1, "z": 0.45, "sway": 0, "bob": 0, "p": 2}, {"fish": "g", "k": 0.442, "x": 272, "y": 104.1, "z": 0.45, "sway": 0, "bob": 0, "p": 2.1}, {"fish": "g", "k": 0.4, "x": 234, "y": 113.6, "z": 0.45, "sway": 0, "bob": 0, "p": 2.2}, {"fish": "b", "k": 0.484, "x": 76, "y": 100.6, "z": 0.45, "sway": 0, "bob": 0, "p": 3}, {"z": 0.55, "sway": 4, "bob": 1, "p": 4.62, "f": "sea-lib-3", "x": -44.0, "y": -90.0, "w": 456.0, "h": 374.8}, {"z": 0.7, "sway": 5, "bob": 1, "p": 5.5, "f": "sea-lib-4", "x": -44.0, "y": 145.2, "w": 456.0, "h": 139.6}], "forest": [{"z": 0, "sway": 0, "bob": 0, "p": 1, "f": "forest-home-sky", "sky": 1, "x": 0, "y": 0, "w": 368, "h": 586}, {"z": 0.1, "sway": 1, "bob": 0, "p": 2.58, "f": "forest-lib-0", "x": 160.0, "y": 49.2, "w": 92.0, "h": 92.0}, {"z": 0.18, "sway": 6, "bob": 0, "p": 5.35, "f": "forest-lib-1", "x": 88.8, "y": 84.0, "w": 216.8, "h": 58.0}, {"z": 0.24, "sway": 2, "bob": 0.4, "p": 4.6, "f": "forest-lib-2", "x": -44.0, "y": 121.6, "w": 456.0, "h": 163.2}, {"z": 0.34, "sway": 2.6, "bob": 0.5, "p": 2.73, "f": "forest-lib-3", "x": -44.0, "y": 137.2, "w": 456.0, "h": 147.6}, {"z": 0.5, "sway": 3.4, "bob": 0.8, "p": 1.99, "f": "forest-lib-4", "x": -44.0, "y": 124.4, "w": 456.0, "h": 160.4}, {"z": 0.8, "sway": 4, "bob": 1.5, "p": 2.12, "f": "forest-lib-5", "x": -15.2, "y": 18.8, "w": 400.4, "h": 137.6}]};

export type PaperView = 'home' | 'play' | 'feed' | 'lib' | 'list' | 'search' | 'live';
type View = { layers: PaperLayer[]; tops: number[]; tall: number };
const TOPS: Record<Exclude<PaperView, 'home' | 'play'>, number[]> = {
  feed: [262, 430, 600, 770, 940, 1110],
  lib: [236, 352, 498, 668, 850, 1040],
  list: [352, 500, 660, 820, 980, 1140],
  search: [246, 390, 550, 710, 870, 1030],
  live: [424, 444, 640],
};
const move = (ls: PaperLayer[], by: number) => ls.map((l) => (l.sky || l.cover ? l : { ...l, y: (l.y ?? 0) + by }));
function viewsOf(scene: 'sea' | 'forest'): Record<PaperView, View> {
  const { home, play } = PAPER_PAGES[scene];
  // where a thing goes in among Home's sheets: the sea's ship makes room for it, in the forest it hangs before the near hills
  const at = scene === 'sea' ? home.layers.findIndex((l) => l.rock) : home.layers.findIndex((l) => l.z === 0.5);
  const put = (ls: PaperLayer[], what: PaperLayer[], instead: number) => [...ls.slice(0, at), ...what, ...ls.slice(at + instead)];
  const cover: PaperLayer = { cover: 1, z: 0.5, sway: 3, bob: 3, p: 1 };
  const own = (p: PaperPage) => p.lands.map((l) => l.y);
  return {
    home: { layers: home.layers, tops: own(home), tall: 296 },
    play: { layers: play.layers, tops: own(play), tall: 470 },
    feed: { layers: put(home.layers, PAPER_FEED[scene], scene === 'sea' ? 1 : 0), tops: TOPS.feed, tall: 296 },
    lib: { layers: PAPER_LIB[scene], tops: TOPS.lib, tall: 270 },
    list: { layers: put(move(home.layers, 90), [cover], 0), tops: TOPS.list, tall: 392 },
    search: { layers: move(home.layers, -16), tops: TOPS.search, tall: 284 },
    live: { layers: play.layers, tops: TOPS.live, tall: 470 },
  };
}
export const PAPER_VIEWS: Record<'sea' | 'forest', Record<PaperView, View>> = { sea: viewsOf('sea'), forest: viewsOf('forest') };

// Home's sheets carry weeds and little trees between its sections; on the other pages those would grow through the words
const BARE: Record<'sea' | 'forest', Record<number, PaperLand>> = {"sea": {"2": {"z": 1, "sway": 5, "bob": 1.4, "p": 0.36, "f": "sea-edge-2", "x": -44.0, "dy": -29.6, "w": 456.0, "h": 75.6, "y": 562, "c": "#254867"}, "4": {"z": 1, "sway": 7, "bob": 1.4, "p": 2.56, "f": "sea-edge-4", "x": -44.0, "dy": -26.4, "w": 456.0, "h": 72.0, "y": 880, "c": "#183047"}}, "forest": {"2": {"z": 1, "sway": 5, "bob": 1.4, "p": 0.36, "f": "forest-edge-2", "x": -44.0, "dy": -29.6, "w": 456.0, "h": 75.6, "y": 562, "c": "#26594d"}, "4": {"z": 1, "sway": 7, "bob": 1.4, "p": 2.41, "f": "forest-edge-4", "x": -44.0, "dy": -26.4, "w": 456.0, "h": 72.0, "y": 880, "c": "#183b35"}}};
export const PAPER_LANDS = { sea: PAPER_PAGES.sea.home.lands.map((l, i) => BARE.sea[i] ?? l), forest: PAPER_PAGES.forest.home.lands.map((l, i) => BARE.forest[i] ?? l) };
