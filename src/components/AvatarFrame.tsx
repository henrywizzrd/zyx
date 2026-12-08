// The frame picture over an avatar. Put it inside the avatar's own box (it centres itself and spills outside).
import React from 'react';
import { Image } from 'expo-image';
import { FRAME_SCALE, frameImage, type FrameId } from '../data/frames';

export function AvatarFrame({ id, size }: { id: FrameId; size: number }) {
  const w = size * FRAME_SCALE;
  return (
    <Image
      source={frameImage(id, size)}
      pointerEvents="none"
      accessibilityElementsHidden
      importantForAccessibility="no"
      contentFit="fill"
      style={{ position: 'absolute', left: (size - w) / 2, top: (size - w) / 2, width: w, height: w }}
    />
  );
}
