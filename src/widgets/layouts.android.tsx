// Android home-screen widgets (27/12): the same two as on the iPhone. See layouts.ios.tsx for how a 'widget' function runs.
// Only a few parts exist here (Box, Row, Column, Text, Image, Button, Spacer) and there are no outlines: Pop's and Code's
// line is a box of the line's colour with the widget lying on it. The style is picked in ZYX's Settings.
import { Box, Column, Image, Row, Spacer, Text } from '@expo/ui/jetpack-compose';
import { background, cornerRadius, fillMaxSize, fillMaxWidth, height, paddingAll, size, width } from '@expo/ui/jetpack-compose/modifiers';
import { createWidget, type WidgetEnvironment } from 'expo-widgets';
import type { NowProps, StreakProps } from './types';

function NowPlaying(p: NowProps, env: WidgetEnvironment) {
  'widget';
  if (!p || !p.looks)
    return (
      <Box contentAlignment="center" modifiers={[fillMaxSize(), background('#FFFFFF')]}>
        <Text color="#141518" style={{ fontSize: 17, fontWeight: 'bold' }}>ZYX</Text>
      </Box>
    );
  const pair = p.looks[p.pick] || p.looks.match;
  const c = env.colorScheme === 'dark' ? pair.d : pair.l;
  // patches/expo-widgets: opens the app at this address
  const go = (url: string) => ({ $type: 'openURL', url }) as never;
  const line = c.edge ? Math.max(1, Math.round(c.line)) : 0;
  const side = (icon: string, target: string) => (
    <Box contentAlignment="center" modifiers={[size(40, 44), { $type: 'clickable', target, source: 'ZyxNowPlaying' } as never]}>
      <Image source={{ uri: icon }} tint={c.text} modifiers={[size(21, 21)]} />
    </Box>
  );
  // While it plays the app is alive and takes the tap itself; paused, the app may be gone, so the tap opens it and plays
  const main = (
    <Box contentAlignment="center" modifiers={[size(44, 44), background(c.btn), cornerRadius(c.round), p.playing ? ({ $type: 'clickable', target: 'toggle', source: 'ZyxNowPlaying' } as never) : go(p.url + 'play')]}>
      <Image source={{ uri: p.playing ? p.icons.pause : p.icons.play }} tint={c.ink} modifiers={[size(21, 21)]} />
    </Box>
  );
  return (
    <Box modifiers={[fillMaxSize(), background(c.edge || c.bg), cornerRadius(24), paddingAll(line), go(p.url)]}>
      <Row verticalAlignment="center" modifiers={[fillMaxSize(), background(c.bg), cornerRadius(24 - line), paddingAll(14)]}>
        {p.cover ? <Image source={{ uri: p.cover }} contentScale="crop" modifiers={[size(92, 92), cornerRadius(c.art)]} /> : <Box modifiers={[size(92, 92), background(c.off), cornerRadius(c.art)]} />}
        <Spacer modifiers={[width(14)]} />
        <Column modifiers={[fillMaxWidth()]}>
          <Text color={c.sub} maxLines={1} style={{ fontSize: 12 }}>{p.label}</Text>
          <Text color={c.text} maxLines={p.has ? 1 : 2} style={{ fontSize: 18, fontWeight: 'bold' }}>{p.title}</Text>
          {p.artist ? <Text color={c.sub} maxLines={1} style={{ fontSize: 13 }}>{p.artist}</Text> : null}
          {p.has ? <Spacer modifiers={[height(4)]} /> : null}
          {p.has ? (
            <Row verticalAlignment="center">
              {side(p.icons.prev, 'prev')}
              {main}
              {side(p.icons.next, 'next')}
            </Row>
          ) : null}
        </Column>
      </Row>
    </Box>
  );
}

function Streak(p: StreakProps, env: WidgetEnvironment) {
  'widget';
  if (!p || !p.looks)
    return (
      <Box contentAlignment="center" modifiers={[fillMaxSize(), background('#FFFFFF')]}>
        <Text color="#141518" style={{ fontSize: 17, fontWeight: 'bold' }}>ZYX</Text>
      </Box>
    );
  const pair = p.looks[p.pick] || p.looks.match;
  const c = env.colorScheme === 'dark' ? pair.d : pair.l;
  const go = (url: string) => ({ $type: 'openURL', url }) as never;
  const line = c.edge ? Math.max(1, Math.round(c.line)) : 0;
  return (
    <Box modifiers={[fillMaxSize(), background(c.edge || c.bg), cornerRadius(24), paddingAll(line), go(p.url)]}>
      <Column verticalArrangement="center" modifiers={[fillMaxSize(), background(c.bg), cornerRadius(24 - line), paddingAll(13)]}>
        <Text color={c.text} maxLines={1} style={{ fontSize: 42, fontWeight: 'bold' }}>{String(p.days)}</Text>
        <Text color={c.sub} maxLines={1} style={{ fontSize: 13 }}>{p.label}</Text>
        <Spacer modifiers={[height(8)]} />
        <Row>
          {p.week.map((on, i) => (
            <Column key={i} horizontalAlignment="center" modifiers={[width(17)]}>
              <Box modifiers={[size(12, 12), background(on ? c.on : c.off), cornerRadius(c.dot)]} />
              <Text color={c.sub} style={{ fontSize: 10 }}>{p.letters[i]}</Text>
            </Column>
          ))}
        </Row>
      </Column>
    </Box>
  );
}

export const nowPlaying = createWidget<NowProps>('ZyxNowPlaying', NowPlaying);
export const streak = createWidget<StreakProps>('ZyxStreak', Streak);
