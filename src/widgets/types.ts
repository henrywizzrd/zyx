// What the app hands to the home-screen widgets. The layouts (layouts.ios.tsx, layouts.android.tsx) run outside the app
// and know nothing but these props.
export type LookId = 'match' | 'standard' | 'pop' | 'minimal' | 'dot' | 'material' | 'cartoon' | 'code';
export type Look = {
  bg: string;
  text: string;
  sub: string;
  btn: string; // the play button and the days that count
  ink: string; // the glyph on it
  on: string; // a day that counts
  off: string; // a day that does not
  edge: string; // outline of the widget, '' = none
  line: number;
  art: number; // corner of the cover
  round: number; // corner of the play button, 22 = a circle
  dot: number; // corner of a day
  gray: boolean; // Minimal: pictures without colour (iPhone only, Android widgets cannot do it)
  face: 'default' | 'rounded' | 'monospaced';
};
// l / d: for a light and for a dark phone
export type Looks = Record<LookId, { l: Look; d: Look }>;
export type Base = { looks: Looks; pick: LookId; url: string };
export type NowProps = Base & {
  has: boolean; // something is in the player
  playing: boolean;
  title: string;
  artist: string;
  cover: string; // file in the shared folder, '' = none
  label: string; // Now playing / Paused
  icons: { play: string; pause: string; next: string; prev: string }; // Android: files; iPhone draws SF Symbols
};
export type StreakProps = Base & { days: number; label: string; week: boolean[]; letters: string[] };
export type Env = { colorScheme?: 'light' | 'dark'; widgetRenderingMode?: 'fullColor' | 'accented' | 'vibrant'; configuration?: { style?: LookId } };
export type Handle<P> = { updateSnapshot: (p: P) => void; updateTimeline: (e: { date: Date; props: P }[]) => void };
