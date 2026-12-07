// Shared look for the small pills that sit on top of a cover image (owner / artist pill, "▶ Play", time).
// No blur view: a pill over every card would be one native blur per card, which is what made the old Home heavy on
// Android. A see-through white fill with a thin light edge reads as glass over a photo at a fraction of the cost.
// Pop: a white pill with the ink outline, like every other Pop control.
import { StyleSheet } from 'react-native';
import { popMode } from '../../theme/pop';

export function onImagePill() {
  if (popMode.on) return { backgroundColor: '#FFFFFF', borderWidth: 2, borderColor: popMode.ink };
  return { backgroundColor: 'rgba(255,255,255,0.2)', borderWidth: StyleSheet.hairlineWidth, borderColor: 'rgba(255,255,255,0.45)' };
}

export function onImageText() {
  return popMode.on ? popMode.ink : '#FFFFFF';
}

// Cards built on a cover image: Pop gets the outline + hard shadow, glass themes a soft drop shadow
export function coverEdge(radius: number) {
  if (popMode.on) {
    const o = popMode.offset;
    return { borderWidth: Math.min(popMode.line, 2.5), borderColor: popMode.ink, borderRadius: radius, ...(o ? { boxShadow: `${o}px ${o}px 0px ${popMode.shadow}` } : null) };
  }
  return { borderWidth: 0, borderRadius: radius, boxShadow: '0px 6px 16px rgba(0,0,0,0.28)' };
}
