// Alex, the ZYX mascot (08/12): a glowing smoke orb with two pill eyes. The look is pre-rendered in 3D (Blender) as
// stacked layers in assets/alex: animated smoke loop -> accessory shadow -> eyes -> accessory. This file keeps the
// user's choices (colour, solid/smoke, accessory, seasonal auto-dress, name) and maps them to those layers.
import { useSyncExternalStore } from 'react';
import { kvGet, kvSet } from './db';

export type AlexPalette = 'violet' | 'noel' | 'ocean' | 'sunset';
export type AlexAccessory = 'none' | 'hat' | 'phones';
export type AlexMood = 'open' | 'blink' | 'happy' | 'sleepy' | 'sad' | 'asleep'; // sad: listening little; asleep: after midnight
export const ALEX_PALETTES: AlexPalette[] = ['violet', 'noel', 'ocean', 'sunset'];
export const ALEX_ACCESSORIES: AlexAccessory[] = ['none', 'hat', 'phones'];

// glow colour of each palette (the halo behind the orb, the floor light in the customizer)
export const ALEX_GLOW: Record<AlexPalette, string> = {
  violet: 'rgb(140,100,255)',
  noel: 'rgb(240,50,70)',
  ocean: 'rgb(50,150,255)',
  sunset: 'rgb(255,130,70)',
};

export interface AlexLook {
  palette: AlexPalette;
  solid: boolean;
  accessory: AlexAccessory;
  seasonal: boolean; // dress up by season (December: Santa hat + red smoke)
  name: string;
}
const KEY = 'alex.look';
const DEFAULT: AlexLook = { palette: 'violet', solid: false, accessory: 'none', seasonal: true, name: 'Alex' };

let look: AlexLook = { ...DEFAULT, ...(kvGet<Partial<AlexLook>>(KEY) ?? {}) };
const subs = new Set<() => void>();
export function setAlexLook(patch: Partial<AlexLook>) {
  look = { ...look, ...patch };
  kvSet(KEY, look);
  subs.forEach((f) => f());
}
export function useAlexLook(): AlexLook {
  return useSyncExternalStore(
    (f) => (subs.add(f), () => subs.delete(f)),
    () => look
  );
}
export const getAlexLook = () => look;

// What is actually shown: the seasonal dress overrides the user's pick while the season lasts
export function effectiveLook(l: AlexLook, now = new Date()): AlexLook {
  if (l.seasonal && now.getMonth() === 11) return { ...l, palette: 'noel', solid: false, accessory: 'hat' };
  return l;
}

// ---------- layers ----------
// Two sizes: 126 (header, ~42 pt) and 510 (popup / customizer). Frame = orb diameter / 0.5556; the smoke loop is
// stored cropped to the middle 60.87 % of that frame
/* eslint-disable @typescript-eslint/no-require-imports */
const ORB = {
  violet: { s: require('../../assets/alex/orb_violet_126.webp'), l: require('../../assets/alex/orb_violet_510.webp') },
  noel: { s: require('../../assets/alex/orb_noel_126.webp'), l: require('../../assets/alex/orb_noel_510.webp') },
  ocean: { s: require('../../assets/alex/orb_ocean_126.webp'), l: require('../../assets/alex/orb_ocean_510.webp') },
  sunset: { s: require('../../assets/alex/orb_sunset_126.webp'), l: require('../../assets/alex/orb_sunset_510.webp') },
};
const SOLID = require('../../assets/alex/orb_violet_solid_510.webp');
const EYES = {
  open: { s: require('../../assets/alex/eyes_open_126.png'), l: require('../../assets/alex/eyes_open_510.png') },
  blink: { s: require('../../assets/alex/eyes_blink_126.png'), l: require('../../assets/alex/eyes_blink_510.png') },
  happy: { s: require('../../assets/alex/eyes_happy_126.png'), l: require('../../assets/alex/eyes_happy_510.png') },
  sleepy: { s: require('../../assets/alex/eyes_sleepy_126.png'), l: require('../../assets/alex/eyes_sleepy_510.png') },
  sad: { s: require('../../assets/alex/eyes_sad_126.png'), l: require('../../assets/alex/eyes_sad_510.png') },
  asleep: { s: require('../../assets/alex/eyes_asleep_126.png'), l: require('../../assets/alex/eyes_asleep_510.png') },
  // reactions (09/12, data/alexEyes.ts): drawn in the same white with the same glow as the eyes
  heart: { s: require('../../assets/alex/eyes_heart_126.png'), l: require('../../assets/alex/eyes_heart_510.png') },
  repost: { s: require('../../assets/alex/eyes_repost_126.png'), l: require('../../assets/alex/eyes_repost_510.png') },
  note: { s: require('../../assets/alex/eyes_note_126.png'), l: require('../../assets/alex/eyes_note_510.png') },
};
const ACC = {
  hat: {
    s: require('../../assets/alex/hat_noel_126.webp'),
    l: require('../../assets/alex/hat_noel_510.webp'),
    shS: require('../../assets/alex/hat_shadow_126.webp'),
    shL: require('../../assets/alex/hat_shadow_510.webp'),
  },
  phones: {
    s: require('../../assets/alex/phones_ocean_126.webp'),
    l: require('../../assets/alex/phones_ocean_510.webp'),
    shS: require('../../assets/alex/phones_shadow_126.webp'),
    shL: require('../../assets/alex/phones_shadow_510.webp'),
  },
};
/* eslint-enable @typescript-eslint/no-require-imports */

export function alexLayers(l: AlexLook, size: number) {
  const big = size > 60;
  const k = big ? 'l' : 's';
  return {
    orb: l.solid ? SOLID : ORB[l.palette][k],
    eyes: (m: AlexMood | 'heart' | 'repost' | 'note') => EYES[m][k],
    acc: l.accessory === 'none' ? null : ACC[l.accessory][k],
    shadow: l.accessory === 'none' ? null : ACC[l.accessory][big ? 'shL' : 'shS'],
  };
}
