// Avatar frames (08/12): decorative frames around the avatar, like Discord's avatar decorations — ONE transparent
// picture laid over the avatar, nothing drawn in code, so a frame costs one small image wherever an avatar shows.
// The pictures are 3D renders on a square canvas 1.6x the avatar's width (the avatar is the middle 62.5 %).
// Paid feature in the making: for now only the admin account can pick one, and the choice is kept on this phone
// (other people do not see it yet — that needs a column on the server).
import { useSyncExternalStore } from 'react';
import { kvGet, kvSet } from './db';

export type FrameId = 'rose_ribbon' | 'midnight_butterfly' | 'golden_laurel' | 'sakura_breeze';
export const FRAME_IDS: FrameId[] = ['rose_ribbon', 'midnight_butterfly', 'golden_laurel', 'sakura_breeze'];
export const FRAME_SCALE = 1.6; // frame picture width / avatar width

/* eslint-disable @typescript-eslint/no-require-imports */
const IMG: Record<FrameId, { s: number; l: number }> = {
  rose_ribbon: { s: require('../../assets/frames/rose_ribbon_192.webp'), l: require('../../assets/frames/rose_ribbon_432.webp') },
  midnight_butterfly: { s: require('../../assets/frames/midnight_butterfly_192.webp'), l: require('../../assets/frames/midnight_butterfly_432.webp') },
  golden_laurel: { s: require('../../assets/frames/golden_laurel_192.webp'), l: require('../../assets/frames/golden_laurel_432.webp') },
  sakura_breeze: { s: require('../../assets/frames/sakura_breeze_192.webp'), l: require('../../assets/frames/sakura_breeze_432.webp') },
};
export const FX_SPRITES = {
  star: require('../../assets/frames/fx_star.png'),
  glow: require('../../assets/frames/fx_glow.png'),
  petal: require('../../assets/frames/fx_petal.png'),
  butterfly: require('../../assets/frames/fx_butterfly.webp'),
};
/* eslint-enable @typescript-eslint/no-require-imports */

// The animated layer of each frame (components/AvatarFrame.tsx runs it). Places are given the way the 3D scenes are
// built: a = angle in degrees (0 = right, 90 = top), R = distance from the centre in avatar radii, s = size in radii.
export type FrameFx = {
  tint?: string; // sparkle colour
  glow?: string; // gem glow colour
  twinkles?: { a: number; R: number; s: number }[];
  pulses?: { a: number; R: number; s: number }[];
  petals?: { x: number; phase: number; s: number }[];
  butterflies?: { a: number; R: number; s: number; rot: number }[]; // s = sprite width
};
export const FRAME_FX: Record<FrameId, FrameFx> = {
  rose_ribbon: {
    tint: '#FFD9EA',
    glow: '#FF6FA3',
    pulses: [{ a: 270, R: 1.1, s: 0.62 }, { a: 90, R: 1.12, s: 0.46 }, { a: 135, R: 1.1, s: 0.36 }, { a: 45, R: 1.1, s: 0.36 }],
    twinkles: [{ a: 70, R: 1.32, s: 0.09 }, { a: 110, R: 1.34, s: 0.06 }, { a: 205, R: 1.33, s: 0.08 }, { a: 332, R: 1.34, s: 0.09 }, { a: 0, R: 1.3, s: 0.05 }, { a: 180, R: 1.3, s: 0.05 }],
  },
  midnight_butterfly: {
    tint: '#EAE6FF',
    twinkles: [{ a: 80, R: 1.27, s: 0.1 }, { a: 160, R: 1.2, s: 0.13 }, { a: 190, R: 1.3, s: 0.07 }, { a: 275, R: 1.26, s: 0.08 }, { a: 350, R: 1.28, s: 0.11 }, { a: 20, R: 1.33, s: 0.06 }],
    butterflies: [{ a: 48, R: 1.14, s: 1.25, rot: 28 }, { a: 118, R: 1.22, s: 0.68, rot: -24 }],
  },
  golden_laurel: {
    tint: '#FFF0B8',
    glow: '#FF4257',
    pulses: [{ a: 90, R: 1.19, s: 0.3 }],
    // one after another round the wreath: reads as a glint travelling over the leaves
    twinkles: [{ a: 300, R: 1.14, s: 0.08 }, { a: 340, R: 1.15, s: 0.08 }, { a: 20, R: 1.15, s: 0.08 }, { a: 60, R: 1.14, s: 0.08 }, { a: 120, R: 1.14, s: 0.08 }, { a: 160, R: 1.15, s: 0.08 }, { a: 200, R: 1.15, s: 0.08 }, { a: 240, R: 1.14, s: 0.08 }],
  },
  sakura_breeze: {
    tint: '#FFE3EC',
    petals: [{ x: -1.2, phase: 0, s: 0.055 }, { x: -0.45, phase: 0.37, s: 0.045 }, { x: 0.35, phase: 0.71, s: 0.05 }, { x: 1.15, phase: 0.2, s: 0.045 }, { x: 0.8, phase: 0.55, s: 0.04 }, { x: -0.9, phase: 0.85, s: 0.04 }],
    twinkles: [{ a: 100, R: 1.3, s: 0.05 }, { a: 320, R: 1.3, s: 0.05 }],
  },
};
// avatarSize in points: the small picture (192 px) is enough up to a 40 pt avatar at 3x
export const frameImage = (id: FrameId, avatarSize: number) => (avatarSize * FRAME_SCALE * 3 > 192 * 1.4 ? IMG[id].l : IMG[id].s);

const KEY = 'avatar.frame';
let current: FrameId | null = (() => {
  const v = kvGet<string>(KEY);
  return FRAME_IDS.includes(v as FrameId) ? (v as FrameId) : null;
})();
const subs = new Set<() => void>();
export function wearFrame(id: FrameId | null) {
  current = id;
  kvSet(KEY, id);
  subs.forEach((f) => f());
}
export function useFrame(): FrameId | null {
  return useSyncExternalStore(
    (f) => (subs.add(f), () => subs.delete(f)),
    () => current
  );
}

// Who owns what: nobody owns a frame by default — they are bought (the shop is not built yet). The admin account owns
// them all for testing. A frame that is not owned is never shown, even if an old choice is still stored.
const K_OWNED = 'frames.owned';
export function ownedFrames(isAdmin: boolean): FrameId[] {
  if (isAdmin) return FRAME_IDS;
  return (kvGet<string[]>(K_OWNED) ?? []).filter((x): x is FrameId => FRAME_IDS.includes(x as FrameId));
}
