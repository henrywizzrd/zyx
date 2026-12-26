// iPhone home-screen widgets (27/12; mock "zyx-widget"): Now playing (medium) and Streak (small).
// A function marked 'widget' is turned into text and runs inside the widget: nothing from this file or the app can be
// used in it except its own arguments and the @expo/ui parts. Changing a layout reaches phones with an app update; a new
// widget, or its name and sizes (app.json), needs a new build.
import { Button, HStack, Image, Rectangle, Spacer, Text, VStack } from '@expo/ui/swift-ui';
import { aspectRatio, background, buttonStyle, clipShape, containerBackground, font, foregroundStyle, frame, grayscale, kerning, lineLimit, minimumScaleFactor, opacity, padding, resizable, shapes, strokeBorder, widgetAccentedRenderingMode, widgetURL } from '@expo/ui/swift-ui/modifiers';
import { createWidget, type WidgetEnvironment } from 'expo-widgets';
import type { LookId, NowProps, StreakProps } from './types';

type Conf = { style: LookId };

function NowPlaying(p: NowProps, env: WidgetEnvironment<Conf>) {
  'widget';
  if (!p || !p.looks)
    return (
      <VStack modifiers={[containerBackground('#FFFFFF', 'widget')]}>
        <Text modifiers={[font({ size: 17, weight: 'semibold' }), foregroundStyle('#141518')]}>ZYX</Text>
      </VStack>
    );
  const pair = p.looks[(env.configuration && env.configuration.style) || 'match'] || p.looks.match;
  const c = env.colorScheme === 'dark' ? pair.d : pair.l;
  const tinted = env.widgetRenderingMode === 'accented'; // the phone repaints everything in one colour: no filled blocks
  const side = (icon: 'backward.fill' | 'forward.fill', target: string) => (
    <Button target={target} onPress={() => ({})} modifiers={[buttonStyle('plain')]}>
      <Image systemName={icon} size={19} color={c.text} modifiers={[frame({ width: 34, height: 44 })]} />
    </Button>
  );
  return (
    <HStack
      spacing={14}
      modifiers={[
        padding({ all: 16 }),
        frame({ maxWidth: Infinity, maxHeight: Infinity, alignment: 'leading' }),
        ...(c.edge && !tinted ? [strokeBorder({ content: c.edge, shape: 'containerRelativeShape', style: { lineWidth: c.line } })] : []),
        containerBackground(c.bg, 'widget'),
        widgetURL(p.url),
      ]}
    >
      {p.cover ? (
        <Image uiImage={p.cover} modifiers={[resizable(), widgetAccentedRenderingMode('fullColor'), aspectRatio({ ratio: 1, contentMode: 'fit' }), clipShape('roundedRectangle', c.art), ...(c.gray ? [grayscale(1)] : []), ...(c.edge && c.line > 2 ? [strokeBorder({ content: c.edge, shape: 'roundedRectangle', cornerRadius: c.art, style: { lineWidth: 2 } })] : [])]} />
      ) : (
        <Rectangle modifiers={[foregroundStyle(c.off), aspectRatio({ ratio: 1, contentMode: 'fit' }), clipShape('roundedRectangle', c.art)]} />
      )}
      <VStack alignment="leading" spacing={0} modifiers={[frame({ maxWidth: Infinity, maxHeight: Infinity, alignment: 'leading' })]}>
        <Text modifiers={[font({ size: 13, design: c.face }), foregroundStyle(c.sub), lineLimit(1)]}>{p.label}</Text>
        <Text modifiers={[font({ size: 19, weight: 'semibold', design: c.face }), foregroundStyle(c.text), lineLimit(p.has ? 1 : 2), padding({ top: 3 })]}>{p.title}</Text>
        {p.artist ? <Text modifiers={[font({ size: 14, design: c.face }), foregroundStyle(c.sub), lineLimit(1), padding({ top: 1 })]}>{p.artist}</Text> : null}
        <Spacer minLength={4} />
        {p.has ? (
          <HStack spacing={8}>
            {side('backward.fill', 'prev')}
            <Button target="toggle" onPress={() => ({ playing: !p.playing })} modifiers={[buttonStyle('plain')]}>
              <Image
                systemName={p.playing ? 'pause.fill' : 'play.fill'}
                size={tinted ? 27 : 20}
                color={tinted ? c.text : c.ink}
                modifiers={[frame({ width: 44, height: 44 }), ...(tinted ? [] : [background(c.btn, shapes.roundedRectangle({ cornerRadius: c.round }))])]}
              />
            </Button>
            {side('forward.fill', 'next')}
          </HStack>
        ) : null}
      </VStack>
    </HStack>
  );
}

function Streak(p: StreakProps, env: WidgetEnvironment<Conf>) {
  'widget';
  if (!p || !p.looks)
    return (
      <VStack modifiers={[containerBackground('#FFFFFF', 'widget')]}>
        <Text modifiers={[font({ size: 17, weight: 'semibold' }), foregroundStyle('#141518')]}>ZYX</Text>
      </VStack>
    );
  const pair = p.looks[(env.configuration && env.configuration.style) || 'match'] || p.looks.match;
  const c = env.colorScheme === 'dark' ? pair.d : pair.l;
  const tinted = env.widgetRenderingMode === 'accented';
  return (
    <VStack
      alignment="leading"
      spacing={0}
      modifiers={[
        padding({ all: 16 }),
        frame({ maxWidth: Infinity, maxHeight: Infinity, alignment: 'topLeading' }),
        ...(c.edge && !tinted ? [strokeBorder({ content: c.edge, shape: 'containerRelativeShape', style: { lineWidth: c.line } })] : []),
        containerBackground(c.bg, 'widget'),
        widgetURL(p.url),
      ]}
    >
      <Text modifiers={[font({ size: 50, weight: 'semibold', design: c.face }), kerning(-1.5), foregroundStyle(c.text), lineLimit(1), minimumScaleFactor(0.6)]}>{String(p.days)}</Text>
      <Text modifiers={[font({ size: 14, design: c.face }), foregroundStyle(c.sub), lineLimit(1), minimumScaleFactor(0.8)]}>{p.label}</Text>
      <Spacer minLength={4} />
      <HStack spacing={0}>
        {p.week.map((on, i) => (
          <VStack key={i} spacing={4} modifiers={[frame({ maxWidth: Infinity })]}>
            <Rectangle modifiers={[foregroundStyle(on ? c.on : c.off), frame({ width: 13, height: 13 }), clipShape('roundedRectangle', c.dot), ...(c.edge && c.line > 2 ? [strokeBorder({ content: c.edge, shape: 'roundedRectangle', cornerRadius: c.dot, style: { lineWidth: 1.5 } })] : []), opacity(tinted && !on ? 0.3 : 1)]} />
            <Text modifiers={[font({ size: 11, design: c.face }), foregroundStyle(c.sub)]}>{p.letters[i]}</Text>
          </VStack>
        ))}
      </HStack>
    </VStack>
  );
}

// 27/12: the plainest widget there is, no style to pick and nothing from the app. On an iPhone whose Add Widget list has none
// of ours: if this one shows up alone, the style picker is at fault; if it does not either, iOS refuses the whole part.
// Goes away once that is known (also in app.json).
function Test() {
  'widget';
  return (
    <VStack modifiers={[containerBackground('#FFFFFF', 'widget')]}>
      <Text modifiers={[font({ size: 17, weight: 'semibold' }), foregroundStyle('#141518')]}>ZYX test</Text>
    </VStack>
  );
}

export const nowPlaying = createWidget<NowProps, Conf>('ZyxNowPlaying', NowPlaying);
export const streak = createWidget<StreakProps, Conf>('ZyxStreak', Streak);
export const test = createWidget('ZyxTest', Test);
