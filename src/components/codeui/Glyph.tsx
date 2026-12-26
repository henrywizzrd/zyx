// The Code theme's folder of a playlist. The dock uses the app's own icons (Tyson 26/12: DockIcons.tsx).
import React from 'react';
import Svg, { Path } from 'react-native-svg';
import { CODE } from '../../theme/skin';

// The folder a cover stands in (Library, small covers). The box is w wide and w + 8 high; the cover goes on top of it
export const FolderBack = React.memo(function FolderBack({ w }: { w: number }) {
  return (
    <Svg width={w} height={w + 8} viewBox="0 0 100 108" preserveAspectRatio="none" style={{ position: 'absolute', left: 0, top: 0 }}>
      <Path d="M0 16Q0 5 11 5h22q4 0 6 3l5 6h45q11 0 11 11v72q0 11-11 11H11Q0 108 0 97z" fill={CODE.green} />
      <Path d="M0 26q0-6 6-6h88q6 0 6 6v4H0z" fill={CODE.mint} />
    </Svg>
  );
});
