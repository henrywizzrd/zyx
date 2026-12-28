// ••• › Edit lyrics (28/12, Tyson: "like CapCut's editing screen, so it is easy"; approved mock "ZYX: chỉnh lời bài hát").
//   top      how the line looks when it is sung
//   middle   play, undo, redo
//   below    the time line (components/lyrics/Timeline.tsx) and one row of tools: for the song, or for the picked line
//   Tap along: the song plays and the user holds a pad for as long as a line is sung, or taps every word
// Nothing is kept before Save. What is saved belongs to this account only (data/lyricEdits.ts).
import React, { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { FlatList, KeyboardAvoidingView, Platform, Pressable, StyleSheet, View } from 'react-native';
import * as Clipboard from 'expo-clipboard';
import { Ionicons } from '@expo/vector-icons';
import { useSafeAreaInsets } from 'react-native-safe-area-context';
import { useActionSheet } from '../components/ActionSheet';
import { SmartImage } from '../components/Cover';
import { hapticTick } from '../components/haptics';
import { useSongClock } from '../components/lyrics/clock';
import type { ToolProps } from '../components/lyrics/host';
import { alpha, clock, Pick, PlayButton, ToolHead, useSungNow, Words, type Icon } from '../components/lyrics/parts';
import { Timeline, type Drag } from '../components/lyrics/Timeline';
import { Tap } from '../components/Tap';
import { Text, TextInput } from '../components/T';
import { getLyricEdit, saveLyricEdit } from '../data/lyricEdits';
import { useT } from '../i18n';
import { useFoundLyrics } from '../music/lyrics';
import { applyEdit, lay, moved, parseLrc, r2, retext, splitLine, spread, toEdit, withWords, wordsIn, type EditLine } from '../music/lyricTime';

const HAND = 0.08; // a finger comes down this long after the ear hears it
const STEPS = 60; // undo
type Taken = { t: number; end?: number; w?: number[] };
type Rec = { by: 'line' | 'word'; texts: string[]; got: Taken[]; done: number; down: boolean };
const wordList = (texts: string[]) => texts.flatMap((s, i) => wordsIn(s).map((_, j) => [i, j] as const));

// the lines tapped so far; the one being held grows with the song
function taken(r: Rec, now: number): EditLine[] {
  return r.got.map((g, i) => {
    const text = r.texts[i];
    const next = r.got[i + 1]?.t ?? Infinity;
    if (g.w) {
      const last = g.w[g.w.length - 1];
      return { t: g.t, w: g.w, end: r2(Math.min(next, last + 0.7, Math.max(last + 0.3, now))), text: wordsIn(text).slice(0, g.w.length).join(' ') };
    }
    const end = r2(Math.min(next, g.end ?? Math.max(g.t + 0.2, now)));
    return { t: g.t, end, w: spread(text, g.t, end), text };
  });
}

export function LyricEditScreen({ track, look, ready, onClose, backRef }: ToolProps) {
  const t = useT();
  const insets = useSafeAreaInsets();
  const { toast, openConfirm } = useActionSheet();
  const c = useSongClock(track);
  const found = useFoundLyrics(track, true, c.duration);
  const [was] = useState(() => getLyricEdit(track.id));
  const [lines, setLines] = useState<EditLine[] | null>(null);
  const [sel, setSel] = useState(-1);
  const hist = useRef<{ list: EditLine[][]; at: number }>({ list: [], at: 0 });
  const [, bump] = useState(0);
  const [typing, setTyping] = useState<{ v: string; fresh: boolean } | null>(null);
  const [all, setAll] = useState(false);
  const [rec, setRec] = useState<Rec | null>(null);
  const L = useMemo(() => lines ?? [], [lines]);

  // the lyric as it runs now, the shift from Lyrics timing worked in
  useEffect(() => {
    if (lines || !ready || (found.status !== 'done' && !was?.lines)) return;
    const from = applyEdit(found.lyrics, was);
    const first = toEdit(from, c.duration);
    hist.current = { list: [first], at: 0 };
    setLines(first);
    if (first.length && from && !from.synced) toast(t('lyricTool.spreadOut'));
  }, [lines, ready, found, was, c.duration]); // eslint-disable-line react-hooks/exhaustive-deps

  const put = useCallback((next: EditLine[]) => {
    const h = hist.current;
    if (h.list[h.at] === next) return;
    h.list = [...h.list.slice(0, h.at + 1), next].slice(-STEPS);
    h.at = h.list.length - 1;
    setLines(next);
  }, []);
  const undo = (d: -1 | 1) => {
    const h = hist.current;
    const v = h.list[h.at + d];
    if (!v) return;
    h.at += d;
    setLines(v);
    setSel((s) => Math.min(s, v.length - 1));
    bump((n) => n + 1);
  };
  const first = useRef<EditLine[] | null>(null);
  if (lines && !first.current) first.current = lines;
  const changed = !!lines && lines !== first.current;

  const leave = () => {
    if (!changed) return onClose();
    c.play(false);
    openConfirm({ title: t('lyricTool.leave'), sub: t('lyricTool.leaveSub'), keep: t('lyricTool.leaveKeep'), ok: t('lyricTool.leaveOk'), danger: true, onOk: onClose });
  };
  const stopRec = () => {
    c.play(false);
    setRec(null);
  };
  backRef.current = () => {
    if (typing) endTyping();
    else if (all) setAll(false);
    else if (rec) stopRec();
    else if (sel >= 0) setSel(-1);
    else leave();
    return true;
  };
  const save = () => {
    // an empty list is "no lyrics here", chosen on purpose; untouched lines are not turned into a copy of their own
    if (changed) saveLyricEdit(track.id, { mode: was?.mode, lines: L });
    onClose();
  };

  // ---- the picked line and the free room around the playhead
  const lineAt = (s: number) => {
    let i = -1;
    while (i + 1 < L.length && L[i + 1].t <= s) i++;
    return i;
  };
  const pick = useCallback(
    (i: number) => {
      setSel(i);
      if (i < 0) return;
      hapticTick();
      const now = c.now();
      if (!c.playing && (now < L[i].t || now > L[i].end)) c.seek(L[i].t + 0.01);
    },
    [L, c]
  );
  const onDrag = useCallback(
    (kind: Drag, a: number, b: number, word: number) => {
      const l = L[sel];
      if (!l) return;
      const next = kind === 'word' ? { ...l, w: l.w.map((x, i) => (i === word ? r2(a) : x)) } : moved(l, a, b);
      if (kind === 'word' && word === 0) next.t = next.w[0]; // the first word starts the line
      put(L.map((x, i) => (i === sel ? next : x)));
    },
    [L, sel, put]
  );
  const addLine = () => {
    const now = c.now();
    const i = lineAt(now);
    const from = Math.max(now, L[i]?.end ?? 0);
    const to = Math.min(L[i + 1]?.t ?? c.duration, from + 2);
    if (to - from < 0.6) return toast(t('lyricTool.noRoom'));
    const text = t('lyricTool.newLine');
    put([...L.slice(0, i + 1), { t: r2(from), end: r2(to), w: spread(text, from, to), text }, ...L.slice(i + 1)]);
    setSel(i + 1);
    c.play(false);
    c.seek(from + 0.01);
    setTyping({ v: '', fresh: true });
  };
  const endTyping = () => {
    if (typing && L[sel] && typing.v.trim()) {
      const next = retext(L[sel], typing.v);
      if (next !== L[sel]) put(L.map((x, i) => (i === sel ? next : x)));
    }
    setTyping(null);
  };
  const editText = () => {
    c.play(false);
    if (L[sel]) setTyping({ v: L[sel].text, fresh: false });
  };
  const split = () => {
    const two = splitLine(L[sel], c.now());
    if (two.length < 2) return toast(t('lyricTool.oneWord'));
    put([...L.slice(0, sel), ...two, ...L.slice(sel + 1)]);
  };
  const join = () => {
    const a = L[sel], b = L[sel + 1];
    if (!b) return toast(t('lyricTool.lastLine'));
    put([...L.slice(0, sel), { t: a.t, end: b.end, w: [...a.w, ...b.w], text: `${a.text} ${b.text}` }, ...L.slice(sel + 2)]);
  };
  const copy = () => {
    const l = L[sel];
    const d = l.end - l.t;
    const from = l.end + 0.05;
    if ((L[sel + 1]?.t ?? c.duration) - from < d) return toast(t('lyricTool.noRoomAfter'));
    put([...L.slice(0, sel + 1), moved(l, from, from + d), ...L.slice(sel + 1)]);
    setSel(sel + 1);
  };
  const remove = () => {
    put(L.filter((_, i) => i !== sel));
    setSel(-1);
  };
  const hear = () => {
    c.seek(Math.max(0, L[sel].t - 0.4));
    c.play(true);
  };
  const paste = async () => {
    const raw = (await Clipboard.getStringAsync().catch(() => '')) ?? '';
    const lrc = parseLrc(raw).filter((x) => x.text);
    const next = lrc.length > 1 ? toEdit({ synced: true, lines: withWords(lrc) }, c.duration) : lay(raw.split('\n').map((s) => s.trim()).filter(Boolean).slice(0, 400), c.duration);
    if (!next.length) return toast(t('lyricTool.pasteNone'));
    put(next);
    setSel(-1);
    setAll(false);
    toast(t(lrc.length > 1 ? 'lyricTool.pastedTimed' : 'lyricTool.pasted', { n: next.length }));
  };
  const original = () =>
    openConfirm({ title: t('lyricTool.origAsk'), sub: t('lyricTool.origSub'), ok: t('lyricTool.origOk'), danger: true, onOk: () => {
      saveLyricEdit(track.id, was?.mode ? { mode: was.mode } : null);
      onClose();
    } });

  // ---- tap along
  const startRec = (by: Rec['by'], texts = L.map((l) => l.text)) => {
    if (!texts.length) return toast(t('lyricTool.empty'));
    setSel(-1);
    c.play(false);
    c.seek(0);
    setRec({ by, texts, got: [], done: 0, down: false });
  };
  const total = rec ? (rec.by === 'word' ? wordList(rec.texts).length : rec.texts.length) : 0;
  const recNow = useRef(rec);
  recNow.current = rec;
  const finish = useCallback(() => {
    const r = recNow.current;
    if (!r) return;
    recNow.current = null;
    c.play(false);
    setRec(null);
    if (!r.done && !r.down) return;
    const got = taken(r, c.now());
    // what was not reached goes over the rest of the song, in order
    const from = got[got.length - 1].end + 0.2;
    const left = r.texts.slice(got.length);
    const room = Math.max(left.length * 0.7, c.duration - from - 1);
    const half = wordsIn(r.texts[got.length - 1]);
    const g = got[got.length - 1];
    if (g.w.length < half.length) got[got.length - 1] = retext(g, half.join(' ')); // stopped in the middle of a line
    put([...got, ...left.map((text, i) => {
      const a = from + (i / left.length) * room;
      const b = a + (room / left.length) * 0.85;
      return { t: r2(a), end: r2(b), w: spread(text, a, b), text };
    })]);
    c.seek(Math.max(0, got[0].t - 0.6));
    toast(t('lyricTool.recDone'));
  }, [c, put, toast, t]);
  const down = () => {
    const r = recNow.current;
    if (!r) return;
    if (!c.playing) return c.play(true);
    if (r.done >= total) return;
    const last = r.got[r.got.length - 1];
    const at = r2(Math.max((last?.w?.[last.w.length - 1] ?? last?.end ?? 0) + 0.02, c.now() - HAND));
    hapticTick();
    if (r.by === 'line') return setRec({ ...r, down: true, got: [...r.got, { t: at }] });
    const [i] = wordList(r.texts)[r.done];
    const got = r.got.slice();
    got[i] = got[i] ? { ...got[i], w: [...(got[i].w ?? []), at] } : { t: at, w: [at] };
    setRec({ ...r, got, done: r.done + 1 });
  };
  const up = () => {
    const r = recNow.current;
    if (!r?.down) return;
    const got = r.got.slice();
    const g = got[got.length - 1];
    got[got.length - 1] = { ...g, end: r2(Math.max(g.t + 0.3, c.now() - 0.04)) };
    setRec({ ...r, got, done: r.done + 1, down: false });
  };
  const stepBack = () => {
    if (!rec?.done) return;
    const got = rec.got.slice();
    const g = got[got.length - 1];
    if (g.w && g.w.length > 1) got[got.length - 1] = { ...g, w: g.w.slice(0, -1) };
    else got.pop();
    const b = got[got.length - 1];
    setRec({ ...rec, got, done: rec.done - 1, down: false });
    c.seek(Math.max(0, (b ? b.w?.[b.w.length - 1] ?? b.end ?? b.t : 0) - 0.8));
  };
  const over = !!rec && rec.done >= total;
  useEffect(() => {
    if (!over) return;
    const id = setTimeout(finish, 700);
    return () => clearTimeout(id);
  }, [over, finish]);
  // the held line grows on the time line; and at the end of the song the tapping ends too
  const [, grow] = useState(0);
  useEffect(() => {
    if (!rec || !c.playing) return;
    const id = setInterval(() => {
      if (recNow.current?.down || recNow.current?.by === 'word') grow((n) => n + 1);
      if (c.duration > 3 && c.now() > c.duration - 0.8) finish();
    }, 90);
    return () => clearInterval(id);
  }, [!!rec, c.playing, c.duration, finish]); // eslint-disable-line react-hooks/exhaustive-deps

  const drawn = rec ? taken(rec, c.now()) : L;
  const at = useSungNow(rec ? drawn : L, c.now, () => 0.05, 'word', rec ? rec.done : c.playing);
  const cur = drawn[at.i];
  const inside = !!cur && c.now() < cur.end + 0.3;
  const [secs, setSecs] = useState(0);
  useEffect(() => {
    const id = setInterval(() => setSecs(Math.floor(c.pos.get() * 10) / 10), 120);
    return () => clearInterval(id);
  }, [c.pos]);

  const recWord = rec && !over ? (rec.by === 'word' ? wordsIn(rec.texts[wordList(rec.texts)[rec.done][0]])[wordList(rec.texts)[rec.done][1]] : rec.texts[Math.min(rec.done, rec.texts.length - 1)]) : '';
  const tools: { icon: Icon; label: string; run: () => void; danger?: boolean }[] =
    sel >= 0
      ? [
          { icon: 'text', label: t('lyricTool.words'), run: editText },
          { icon: 'cut-outline', label: t('lyricTool.split'), run: split },
          { icon: 'git-merge-outline', label: t('lyricTool.join'), run: join },
          { icon: 'copy-outline', label: t('lyricTool.copy'), run: copy },
          { icon: 'play-outline', label: t('lyricTool.hear'), run: hear },
          { icon: 'trash-outline', label: t('lyricTool.del'), run: remove, danger: true },
        ]
      : [
          { icon: 'add', label: t('lyricTool.addLine'), run: addLine },
          { icon: 'list', label: t('lyricTool.allLines'), run: () => (c.play(false), setAll(true)) },
          { icon: 'hand-left-outline', label: t('lyricTool.tapAlong'), run: () => startRec('line') },
          { icon: 'clipboard-outline', label: t('lyricTool.paste'), run: paste },
          ...(was?.lines ? [{ icon: 'refresh' as Icon, label: t('lyricTool.original'), run: original }] : []),
        ];
  const h = hist.current;
  const field = { height: 50, borderRadius: Math.min(look.btnR, 14), borderCurve: 'continuous' as const, backgroundColor: look.fill, paddingHorizontal: 16, fontSize: 17, color: look.ink };

  return (
    <KeyboardAvoidingView behavior={Platform.OS === 'ios' ? 'padding' : undefined} style={{ flex: 1 }}>
      <ToolHead look={look} title={t('lyricTool.edit')} save={t('lyricTool.save')} backLabel={t('common.close')} onBack={rec ? stopRec : leave} onSave={save} disabled={!lines || !!rec} />

      <Pressable
        accessibilityRole="button"
        accessibilityLabel={cur?.text ?? '♪'}
        disabled={!!rec || !inside}
        onPress={() => {
          setSel(at.i);
          c.play(false);
          setTyping({ v: cur.text, fresh: false });
        }}
        style={[{ flex: 1, minHeight: 90, marginHorizontal: 16, borderRadius: 20, borderCurve: 'continuous', overflow: 'hidden', alignItems: 'center', justifyContent: 'center', backgroundColor: '#17181B' }, look.edge]}
      >
        {track.thumb ? <SmartImage url={track.thumb} size={600} style={StyleSheet.absoluteFill} /> : null}
        <View style={[StyleSheet.absoluteFill, { backgroundColor: 'rgba(0,0,0,0.58)' }]} />
        <View style={{ marginHorizontal: 20, paddingHorizontal: 14, paddingVertical: 8, borderRadius: 10, borderWidth: 1.5, borderColor: sel >= 0 && sel === at.i && inside ? 'rgba(255,255,255,0.8)' : 'transparent' }}>
          <Words text={lines && !L.length && !rec ? t('lyricTool.empty') : inside ? cur.text : '♪'} n={inside ? at.n : lines && !L.length ? 99 : 0} ink="#FFFFFF" rest="rgba(255,255,255,0.45)" style={{ fontSize: L.length || rec ? 26 : 17, lineHeight: L.length || rec ? 34 : 25, fontWeight: '700', textAlign: 'center' }} />
        </View>
      </Pressable>

      <View style={{ flexDirection: 'row', alignItems: 'center', paddingHorizontal: 18, paddingVertical: 4 }}>
        <Text style={{ flex: 1, color: look.ink, fontSize: 13, fontWeight: '600', fontVariant: ['tabular-nums'] }}>
          {clock(secs)}.{Math.floor((secs * 10 + 0.01) % 10)}
          <Text style={{ color: look.soft, fontSize: 13, fontWeight: '400' }}>{`  /  ${clock(c.duration)}`}</Text>
        </Text>
        <PlayButton look={look} on={c.playing} label={t(c.playing ? 'lyricTool.pause' : 'lyricTool.play')} onPress={c.toggle} />
        <View style={{ flex: 1, flexDirection: 'row', justifyContent: 'flex-end' }}>
          {([-1, 1] as const).map((d) => {
            const can = !rec && !!h.list[h.at + d];
            return (
              <Tap key={d} kind="button" radius={22} haptic="light" disabled={!can} onPress={() => undo(d)} accessibilityLabel={t(d < 0 ? 'lyricTool.undo' : 'lyricTool.redo')} style={{ width: 44, height: 48, alignItems: 'center', justifyContent: 'center', opacity: can ? 1 : 0.3 }}>
                <Ionicons name={d < 0 ? 'arrow-undo-outline' : 'arrow-redo-outline'} size={23} color={look.ink} />
              </Tap>
            );
          })}
        </View>
      </View>

      <Timeline look={look} c={c} lines={drawn} sel={rec ? -1 : sel} locked={!!rec || !lines} title={track.title} thumb={track.thumb} onPick={pick} onDrag={onDrag} />

      {rec ? (
        <View style={{ paddingHorizontal: 16, paddingTop: 12, paddingBottom: Math.max(12, insets.bottom) }}>
          <View style={{ flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between' }}>
            <Pick look={look} value={rec.by} onChange={(by) => startRec(by, rec.texts)} items={[{ id: 'line', label: t('lyricTool.recLine') }, { id: 'word', label: t('lyricTool.recWord') }]} />
            <Text style={{ color: look.soft, fontSize: 13, fontVariant: ['tabular-nums'] }}>{`${Math.min(rec.done + 1, total)} / ${total}`}</Text>
            <Small look={look} label={t('lyricTool.recBack')} onPress={stepBack} dim={!rec.done} />
            <Small look={look} label={rec.done ? t('common.done') : t('lyricTool.recStop')} onPress={rec.done ? finish : stopRec} />
          </View>
          <Pressable onPressIn={down} onPressOut={up} pressRetentionOffset={300} accessibilityRole="button" accessibilityLabel={recWord} style={[{ height: 132, marginTop: 10, borderRadius: 24, borderCurve: 'continuous', alignItems: 'center', justifyContent: 'center', paddingHorizontal: 18, backgroundColor: look.accent, opacity: rec.down ? 0.72 : 1 }, look.edge]}>
            <Text numberOfLines={2} adjustsFontSizeToFit minimumFontScale={0.7} style={{ color: look.onAccent, fontSize: 21, lineHeight: 27, fontWeight: '700', textAlign: 'center' }}>{c.playing ? recWord : t(rec.done ? 'lyricTool.recGo' : 'lyricTool.recStart')}</Text>
            <Text numberOfLines={1} style={{ color: look.onAccent, opacity: 0.75, fontSize: 14, marginTop: 3 }}>{!c.playing ? (rec.done ? recWord : t('lyricTool.recStartSub')) : t(rec.by === 'word' ? 'lyricTool.recWordSub' : rec.down ? 'lyricTool.recLet' : 'lyricTool.recHold')}</Text>
          </Pressable>
        </View>
      ) : typing ? (
        <View style={{ flexDirection: 'row', gap: 10, padding: 12, paddingHorizontal: 16 }}>
          <TextInput autoFocus value={typing.v} onChangeText={(v) => setTyping({ ...typing, v })} onSubmitEditing={endTyping} returnKeyType="done" maxLength={300} placeholder={t('lyricTool.typeHere')} placeholderTextColor={look.soft} accessibilityLabel={t('lyricTool.typeHere')} style={[field, { flex: 1 }, look.edge]} />
          <Tap kind="button" radius={14} haptic="light" onPress={endTyping} accessibilityLabel={t('common.done')} style={[{ width: 50, height: 50, borderRadius: Math.min(look.btnR, 14), borderCurve: 'continuous', alignItems: 'center', justifyContent: 'center', backgroundColor: look.accent }, look.edge]}>
            <Ionicons name="checkmark" size={24} color={look.onAccent} />
          </Tap>
        </View>
      ) : (
        <View style={{ height: 78 + Math.max(6, insets.bottom), flexDirection: 'row', paddingBottom: Math.max(6, insets.bottom), paddingHorizontal: 6 }}>
          {sel >= 0 ? (
            <Tap kind="button" radius={12} haptic="light" onPress={() => setSel(-1)} accessibilityLabel={t('lyricTool.unselect')} style={{ width: 38, height: 54, marginTop: 12, borderRadius: 12, borderCurve: 'continuous', backgroundColor: look.fill, alignItems: 'center', justifyContent: 'center' }}>
              <Ionicons name="chevron-back" size={20} color={look.ink} />
            </Tap>
          ) : null}
          {tools.map((x) => (
            <Tap key={x.label} kind="button" radius={14} haptic="light" disabled={!lines} onPress={x.run} accessibilityLabel={x.label} style={{ flex: 1, height: 78, alignItems: 'center', justifyContent: 'center', gap: 5, opacity: lines ? 1 : 0.4 }}>
              <Ionicons name={x.icon} size={23} color={x.danger ? look.danger : look.ink} />
              <Text numberOfLines={1} adjustsFontSizeToFit minimumFontScale={0.75} style={{ color: x.danger ? look.danger : look.ink, fontSize: 12, fontWeight: '500', textAlign: 'center' }}>{x.label}</Text>
            </Tap>
          ))}
        </View>
      )}

      {all ? <AllLines look={look} lines={L} onDone={(next) => (next !== L && (put(next), setSel(-1)), setAll(false))} onPaste={paste} onGo={(s) => c.seek(s)} /> : null}
    </KeyboardAvoidingView>
  );
}

function Small({ look, label, onPress, dim }: { look: ToolProps['look']; label: string; onPress: () => void; dim?: boolean }) {
  return (
    <Tap kind="button" radius={12} haptic="light" disabled={dim} onPress={onPress} accessibilityLabel={label} style={{ minHeight: 44, paddingHorizontal: 6, justifyContent: 'center', opacity: dim ? 0.35 : 1 }}>
      <Text style={{ color: look.ink, fontSize: 14, fontWeight: '600' }}>{label}</Text>
    </Tap>
  );
}

// Every line as text, to correct a whole lyric quickly
function AllLines({ look, lines, onDone, onPaste, onGo }: { look: ToolProps['look']; lines: EditLine[]; onDone: (l: EditLine[]) => void; onPaste: () => void; onGo: (s: number) => void }) {
  const t = useT();
  const insets = useSafeAreaInsets();
  const [rows, setRows] = useState(() => lines.map((l, i) => ({ l, text: l.text, key: i })));
  const done = () => {
    const next = rows.filter((r) => r.text.trim()).map((r) => retext(r.l, r.text));
    onDone(next.length === lines.length && next.every((x, i) => x === lines[i]) ? lines : next);
  };
  return (
    <View style={[StyleSheet.absoluteFill, { backgroundColor: look.sheet }]}>
      <ToolHead look={look} title={t('lyricTool.allLines')} save={t('common.done')} backLabel={t('common.close')} onBack={done} onSave={done} />
      <FlatList
        data={rows}
        keyExtractor={(r) => String(r.key)}
        keyboardShouldPersistTaps="handled"
        automaticallyAdjustKeyboardInsets
        contentContainerStyle={{ paddingHorizontal: 16, paddingBottom: 24 }}
        renderItem={({ item, index }) => (
          <View style={{ flexDirection: 'row', alignItems: 'center', minHeight: 54, borderBottomWidth: StyleSheet.hairlineWidth, borderColor: alpha(look.ink, 0.18) }}>
            <Pressable onPress={() => onGo(item.l.t)} hitSlop={8} accessibilityLabel={clock(item.l.t)} style={{ width: 52, height: 44, justifyContent: 'center' }}>
              <Text style={{ color: look.soft, fontSize: 13, fontVariant: ['tabular-nums'] }}>{clock(item.l.t)}</Text>
            </Pressable>
            <TextInput value={item.text} onChangeText={(v) => setRows((a) => a.map((r) => (r.key === item.key ? { ...r, text: v } : r)))} maxLength={300} accessibilityLabel={`${index + 1}`} style={{ flex: 1, minHeight: 50, fontSize: 17, color: look.ink, padding: 0 }} />
            <Tap kind="button" radius={20} haptic="light" onPress={() => setRows((a) => a.filter((r) => r.key !== item.key))} accessibilityLabel={`${t('lyricTool.del')} ${index + 1}`} style={{ width: 44, height: 44, alignItems: 'center', justifyContent: 'center' }}>
              <Ionicons name="close" size={20} color={look.soft} />
            </Tap>
          </View>
        )}
      />
      <Tap kind="button" radius={14} haptic="light" onPress={onPaste} accessibilityLabel={t('lyricTool.paste')} style={[{ height: 50, marginHorizontal: 16, marginTop: 8, marginBottom: Math.max(12, insets.bottom), borderRadius: Math.min(look.btnR, 14), borderCurve: 'continuous', alignItems: 'center', justifyContent: 'center', backgroundColor: look.fill }, look.edge]}>
        <Text style={{ color: look.ink, fontSize: 16, fontWeight: '600' }}>{t('lyricTool.paste')}</Text>
      </Tap>
    </View>
  );
}
