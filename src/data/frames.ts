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
/* eslint-enable @typescript-eslint/no-require-imports */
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
