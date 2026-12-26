// The Code theme's own small pictures: the four taskbar icons in colour, and the folder of a playlist.
import React from 'react';
import Svg, { Circle, Path, Rect } from 'react-native-svg';
import { CODE } from '../../theme/skin';
import { useActiveRoom } from '../../data/rooms';

type Id = 'home' | 'search' | 'library' | 'live' | 'settings';

export const CodeGlyph = React.memo(function CodeGlyph({ id, size }: { id: Id; size: number }) {
  if (id === 'live') return <LiveMark size={size} />;
  return (
    <Svg width={size} height={size} viewBox="0 0 26 26">
      {id === 'home' ? (
        <>
          <Rect x={2} y={4} width={22} height={15} rx={4} fill={CODE.green} />
          <Path d="M2 15q6-6 11-2t11-2v4q0 4-4 4H6q-4 0-4-4z" fill={CODE.mint} />
          <Circle cx={18} cy={8.6} r={2} fill="#E6FFF8" />
          <Path d="M9 23h8M13 19v4" stroke={CODE.dim} strokeWidth={2} strokeLinecap="round" />
        </>
      ) : id === 'library' ? (
        <>
          <Path d="M2 7q0-3 3-3h5l3 3h8q3 0 3 3v9q0 3-3 3H5q-3 0-3-3z" fill="#0089B5" />
          <Path d="M2 12h22v7q0 3-3 3H5q-3 0-3-3z" fill={CODE.sky} />
          <Path d="M15 18.5v-4l3.5-1v4" stroke="#053B52" strokeWidth={1.5} fill="none" />
          <Circle cx={14} cy={18.5} r={1.4} fill="#053B52" />
          <Circle cx={17.5} cy={17.5} r={1.4} fill="#053B52" />
        </>
      ) : id === 'settings' ? (
        <>
          <Rect x={2} y={2} width={22} height={22} rx={7} fill="#5D7299" />
          <Path d="M7.5 10H18.5M7.5 16H18.5" stroke="#E8F0FF" strokeWidth={2} strokeLinecap="round" />
          <Circle cx={16} cy={10} r={2.6} fill="#E8F0FF" />
          <Circle cx={10} cy={16} r={2.6} fill="#E8F0FF" />
        </>
      ) : (
        <>
          <Circle cx={13} cy={13} r={11} fill="#1E5FA8" />
          <Path d="M13 2a11 11 0 0 1 0 22q-5-5-5-11t5-11z" fill={CODE.sky} />
          <Path d="M2.8 10h20.4M2.8 16h20.4" stroke="#D6F6FF" strokeWidth={1.3} />
        </>
      )}
    </Svg>
  );
});

// In a live room the red tile gets a light edge, so the way back to the room stands out
function LiveMark({ size }: { size: number }) {
  const active = !!useActiveRoom();
  return (
    <Svg width={size} height={size} viewBox="0 0 26 26">
      <Rect x={2} y={2} width={22} height={22} rx={7} fill={CODE.red} stroke={active ? '#FFFFFF' : undefined} strokeWidth={active ? 1.8 : 0} />
      <Circle cx={13} cy={13} r={2.6} fill="#FFFFFF" />
      <Path d="M8.5 17.5a6.3 6.3 0 0 1 0-9M17.5 8.5a6.3 6.3 0 0 1 0 9" stroke="#FFFFFF" strokeWidth={2} fill="none" strokeLinecap="round" />
    </Svg>
  );
}

// The folder a cover stands in (Library, small covers). The box is w wide and w + 8 high; the cover goes on top of it
export const FolderBack = React.memo(function FolderBack({ w }: { w: number }) {
  return (
    <Svg width={w} height={w + 8} viewBox="0 0 100 108" preserveAspectRatio="none" style={{ position: 'absolute', left: 0, top: 0 }}>
      <Path d="M0 16Q0 5 11 5h22q4 0 6 3l5 6h45q11 0 11 11v72q0 11-11 11H11Q0 108 0 97z" fill={CODE.green} />
      <Path d="M0 26q0-6 6-6h88q6 0 6 6v4H0z" fill={CODE.mint} />
    </Svg>
  );
});
