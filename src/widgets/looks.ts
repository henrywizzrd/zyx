// The looks a home-screen widget can take: the app's own at this moment ("Match app"), or one of its styles. The colours are
// sent along with every update, so a changed style reaches the widget without a new build.
import { requireOptionalNativeModule } from 'expo-modules-core';
import { kvGet, kvSet, useDbVersion } from '../data/db';
import { popMode } from '../theme/pop';
import type { Palette } from '../theme/presets';
import { CODE, skinMode, skinPalette, TOON_ACCENTS } from '../theme/skin';
import type { Look, LookId, Looks } from './types';

// false in builds made before 27/12: they have no widgets in them, and loading the library there would throw
export const hasWidgets = !!requireOptionalNativeModule('ExpoWidgets');
export const LOOK_IDS: LookId[] = ['match', 'standard', 'pop', 'minimal', 'dot', 'material', 'cartoon', 'code'];

const KEY = 'widget.looks';
type Picked = { now: LookId; streak: LookId };
export const getWidgetLooks = (): Picked => ({ now: 'match', streak: 'match', ...(kvGet<Partial<Picked>>(KEY) ?? {}) });
export const setWidgetLook = (which: keyof Picked, id: LookId) => kvSet(KEY, { ...getWidgetLooks(), [which]: id });
export function useWidgetLooks(): Picked {
  useDbVersion();
  return getWidgetLooks();
}

const hex = (c: string | undefined, or: string) => (c && /^#[0-9a-f]{6}$/i.test(c) ? c : or);
const shape = { edge: '', line: 0, art: 18, round: 22, dot: 7, gray: false, face: 'default' as const };
const from = (c: Palette, more?: Partial<Look>): Look => {
  const bg = hex(c.card, hex(c.surface, c.bg));
  return { ...shape, bg, text: hex(c.text, '#FFFFFF'), sub: hex(c.textSecondary, '#8A8B92'), btn: hex(c.accent, '#17181B'), ink: hex(c.onAccent, '#FFFFFF'), on: hex(c.accent, '#17181B'), off: hex(c.switchOff, '#D5D6DC'), ...more };
};
const both = (l: Look, d = l) => ({ l, d });

const POP: Look = { ...shape, bg: '#FFFFFF', text: '#111111', sub: '#3A3A3E', btn: '#FF9BD0', ink: '#111111', on: '#FFD23F', off: '#E4E2DA', edge: '#111111', line: 3 };
const code = (): Look => from(skinPalette('code', true, '#000000').colors, { bg: CODE.win, edge: '#23907F', line: 1.5, art: 9, round: 12, dot: 4, off: CODE.blockEdge });
const skin = (id: 'haze' | 'minimal' | 'dot' | 'material' | 'cartoon', seed: [string, string], more?: Partial<Look>) => both(from(skinPalette(id, false, seed[0]).colors, more), from(skinPalette(id, true, seed[1]).colors, more));
const MINIMAL: Partial<Look> = { art: 6, gray: true };
const DOT: Partial<Look> = { face: 'monospaced', art: 12 };
const TOON: Partial<Look> = { face: 'rounded', art: 20 };

export function buildLooks(now: Palette, accent: string): Looks {
  const id = skinMode.id;
  const mine: Look = popMode.on
    ? from(now, { bg: hex(now.surface, '#FFFFFF'), edge: popMode.ink, line: Math.max(1.5, Math.min(3, popMode.line)) })
    : id === 'code'
      ? code()
      : from(now, id === 'minimal' ? { ...MINIMAL, bg: now.bg } : id === 'dot' ? DOT : id === 'cartoon' ? TOON : undefined);
  const seed = hex(accent, '#8F7BF2');
  const mini = skin('minimal', [seed, seed], MINIMAL);
  return {
    match: both(mine),
    standard: skin('haze', ['#17181B', '#F4F4F6']),
    pop: both(POP),
    minimal: { l: { ...mini.l, bg: '#FFFFFF' }, d: { ...mini.d, bg: '#000000' } },
    dot: skin('dot', [seed, seed], DOT),
    material: skin('material', [seed, seed]),
    cartoon: skin('cartoon', [TOON_ACCENTS.purple, TOON_ACCENTS.purple], TOON),
    code: both(code()),
  };
}
