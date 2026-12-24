// The update popups (25/12, Tyson; approved mock "zyx-update-popup"), in the shared popup frame. One window, the steps
// change inside it:
//   offer      a new version: what is new, Later / Update
//   download   Android: the bar, then the system's own installer
//   installer  iPhone, asked once: which app put ZYX here
//   esign      iPhone with ESign: three short steps, then ESign opens
import React, { useEffect, useState } from 'react';
import { AppState, Image, Linking, Platform, View } from 'react-native';
import { useT } from '../i18n';
import { useTheme } from '../theme/ThemeProvider';
import {
  APP_VERSION, CAN_INSTALL, INSTALLERS, SOURCE_URL, cancelDownload, checkIsDue, checkUpdate, cleanUp, downloadApk, freshNow, getInstaller, installApk, later, latestNow, openInstaller, setInstaller, shouldOffer, useUpdate,
  type Installer, type Release,
} from '../data/appUpdate';
import { copyText } from './PopKit';
import { showToast } from './toastBridge';
import { Text } from './T';
import { PopButtons, PopRow, PopTitle, PopupSheet, usePopLook, type PopLook } from './kit/Popup';

const START_MS = 9000; // Home stands still and the first song has had its turn on the network

type Step = 'offer' | 'download' | 'installer' | 'esign';
type Ask = { step: Step; release: Release | null; thenGo: boolean }; // thenGo: opened on the way to an update, not from the Settings row
let show: ((a: Ask) => void) | null = null;

export const offerUpdate = (release: Release) => show?.({ step: 'offer', release, thenGo: true });
export const askInstaller = () => show?.({ step: 'installer', release: null, thenGo: false });
// The Update button of the Updates page: no need to be told again what is new
export function startUpdate(release: Release) {
  const step = firstStep();
  if (step === 'page') Linking.openURL(release.page).catch(() => {});
  else if (step === 'open') go(getInstaller() ?? 'other', release);
  else show?.({ step, release, thenGo: true });
}
function firstStep(): Step | 'page' | 'open' {
  if (Platform.OS === 'android') return CAN_INSTALL ? 'download' : 'page';
  const i = getInstaller();
  return !i ? 'installer' : i === 'esign' ? 'esign' : 'open';
}
async function go(i: Installer, r: Release) {
  if (!(await openInstaller(i, r))) showToast('upd.openFailed');
}

export function installerName(i: Installer, t: ReturnType<typeof useT>): string {
  return i === 'esign' ? 'ESign' : i === 'sidestore' ? 'SideStore' : i === 'altstore' ? 'AltStore' : t('upd.otherWay');
}

export function UpdateHost() {
  const [ask, setAsk] = useState<Ask | null>(null);
  useEffect(() => {
    show = setAsk;
    cleanUp();
    const id = setTimeout(async () => {
      if (checkIsDue()) await checkUpdate('start');
      const r = freshNow();
      if (r && shouldOffer() && AppState.currentState === 'active') setAsk((a) => a ?? { step: 'offer', release: r, thenGo: true });
    }, START_MS);
    return () => {
      show = null;
      clearTimeout(id);
    };
  }, []);
  return ask ? <Sheet ask={ask} onClose={() => setAsk(null)} /> : null;
}

const Icon = () => <Image source={require('../../assets/icon.png')} style={{ width: 88, height: 88, borderRadius: 20, alignSelf: 'center', marginTop: 36, marginBottom: 18 }} />;

function Sheet({ ask, onClose }: { ask: Ask; onClose: () => void }) {
  const t = useT();
  const look = usePopLook();
  const { theme } = useTheme();
  const { job, sourceAdded } = useUpdate();
  const [step, setStep] = useState<Step>(ask.step);
  const [pick, setPick] = useState<Installer | null>(getInstaller());
  const r = ask.release ?? latestNow();
  const v = r?.version ?? '';

  // Android: the download starts with the step (or is still going from before) and ends in the system installer
  useEffect(() => {
    if (step === 'download' && r) downloadApk(r);
  }, [step]); // eslint-disable-line react-hooks/exhaustive-deps
  const ready = step === 'download' && job.phase === 'ready' && job.version === v;
  useEffect(() => {
    if (ready) installApk(v);
  }, [ready, v]);

  const mb = (n: number) => Math.round(n / 1e6);
  const head =
    step === 'offer' ? (
      <><Icon /><PopTitle look={look} title={t('upd.ready', { v })} sub={t('upd.have', { v: APP_VERSION })} /></>
    ) : step === 'download' ? (
      <><Icon /><PopTitle look={look} title={t(job.phase === 'failed' ? 'upd.failed' : job.phase === 'ready' ? 'upd.downloaded' : 'upd.downloading', { v })} sub={job.phase === 'downloading' ? t('upd.progress', { a: mb(job.got), b: mb(job.total) }) : undefined} /></>
    ) : step === 'installer' ? (
      <PopTitle look={look} title={t('upd.howInstalled')} sub={ask.thenGo ? t('upd.askOnce') : undefined} style={{ paddingTop: 36 }} />
    ) : (
      <><Icon /><PopTitle look={look} title={t('upd.withEsign')} /></>
    );

  return (
    <PopupSheet name="Update" onClose={onClose} head={head}>
      {(close) =>
        step === 'offer' ? (
          <>
            <View style={{ paddingHorizontal: 32, paddingTop: 16, paddingBottom: 24, gap: 14 }}>
              {(r?.notes[theme.language] ?? []).map((n) => <Text key={n} style={{ color: look.ink, fontSize: 16, lineHeight: 22, textAlign: 'center' }}>{n}</Text>)}
            </View>
            <PopButtons
              look={look}
              quiet={{ label: t('upd.later'), onPress: () => { if (r) later(r.version); close(); } }}
              main={{
                label: t('upd.now'),
                onPress: () => {
                  const next = firstStep();
                  if (next !== 'page' && next !== 'open') setStep(next);
                  else close(() => r && (next === 'page' ? Linking.openURL(r.page).catch(() => {}) : go(getInstaller() ?? 'other', r)));
                },
              }}
            />
          </>
        ) : step === 'download' ? (
          <>
            {job.phase === 'downloading' ? <Bar look={look} at={job.total ? job.got / job.total : 0} /> : null}
            <Text style={{ color: look.soft, fontSize: 15, lineHeight: 21, textAlign: 'center', paddingHorizontal: 36, marginTop: 18, marginBottom: 24 }}>{t(job.phase === 'failed' ? 'upd.failedHint' : 'upd.androidHint')}</Text>
            <PopButtons
              look={look}
              quiet={
                job.phase === 'failed'
                  ? { label: t('upd.openPage'), onPress: () => close(() => r && Linking.openURL(r.page).catch(() => {})) }
                  : { label: t(job.phase === 'ready' ? 'upd.later' : 'common.cancel'), onPress: () => { if (job.phase === 'downloading') cancelDownload(); close(); } }
              }
              main={
                job.phase === 'ready'
                  ? { label: t('upd.install'), onPress: () => r && installApk(r.version) }
                  : job.phase === 'failed'
                    ? { label: t('upd.retry'), onPress: () => r && downloadApk(r) }
                    : null
              }
            />
          </>
        ) : step === 'installer' ? (
          <>
            <View accessibilityRole="radiogroup" style={{ paddingHorizontal: 6, paddingTop: 14, paddingBottom: 20 }}>
              {INSTALLERS.map((i) => <PopRow key={i} look={look} label={installerName(i, t)} on={pick === i} onPress={() => setPick(i)} />)}
            </View>
            <PopButtons
              look={look}
              main={{
                label: t(ask.thenGo ? 'upd.continue' : 'common.done'),
                disabled: !pick,
                onPress: () => {
                  if (!pick) return;
                  setInstaller(pick);
                  if (!ask.thenGo || !r) close();
                  else if (pick === 'esign') setStep('esign');
                  else close(() => go(pick, r));
                },
              }}
            />
          </>
        ) : (
          <>
            <View style={{ paddingHorizontal: 32, paddingTop: 6, paddingBottom: 24 }}>
              {[...(sourceAdded ? [t('upd.esign.find', { v })] : [t('upd.esign.add')]), t('upd.esign.sign', { v }), t('upd.esign.over')].map((s, i) => (
                <View key={i} style={{ flexDirection: 'row', gap: 14, marginTop: 14 }}>
                  <Text style={{ color: look.soft, fontSize: 16, lineHeight: 22, fontWeight: '600', width: 12 }}>{i + 1}</Text>
                  <Text style={{ color: look.ink, fontSize: 16, lineHeight: 22, flex: 1 }}>{s}</Text>
                </View>
              ))}
            </View>
            <PopButtons
              look={look}
              quiet={{ label: t('upd.copyLink'), onPress: () => { copyText(SOURCE_URL); showToast('upd.copied'); } }}
              main={{ label: t('upd.openEsign'), onPress: () => close(() => r && go('esign', r)) }}
            />
          </>
        )
      }
    </PopupSheet>
  );
}

function Bar({ look, at }: { look: PopLook; at: number }) {
  return (
    <View accessibilityRole="progressbar" accessibilityValue={{ min: 0, max: 100, now: Math.round(at * 100) }} style={{ height: 6, borderRadius: 3, overflow: 'hidden', backgroundColor: look.fill, marginHorizontal: 32, marginTop: 22 }}>
      <View style={{ width: `${Math.round(at * 100)}%`, height: 6, borderRadius: 3, backgroundColor: look.ink }} />
    </View>
  );
}
