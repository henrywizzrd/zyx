// The rules of the swipe Feed's sound (src/music/feedAudio.ts), run with pretend players: who plays, who waits.
const fs = require('fs');
const path = require('path');
const assert = require('assert');
const ts = require('typescript');
const file = path.join(__dirname, '../../src/music/feedAudio.ts');
const m = { exports: {} };
new Function('module', 'exports', 'require', ts.transpileModule(fs.readFileSync(file, 'utf8'), { compilerOptions: { module: 'commonjs', target: 'es2022' } }).outputText)(m, m.exports, require);
const wait = (ms) => new Promise((r) => setTimeout(r, ms));
const song = (id) => ({ id, title: id, artist: '', color: '', duration: 0 });

function world({ autoplay = true, playing = true } = {}) {
  const w = { autoplay, live: [], main: { playing, loading: false }, feed: null };
  w.start = () => { w.main.playing = true; w.feed.mainStarted(); }; // the dock's player says that it began
  w.feed = m.exports.makeFeedAudio({
    url: async (id) => { await wait(5); if (id === 'bad') throw new Error('no link'); return id; },
    make: (uri) => {
      const p = { uri, playing: false, volume: 1, at: 0, gone: false, f: null, addListener: (_, f) => ((p.f = f), { remove() { p.f = null; } }), play() { p.playing = true; }, pause() { p.playing = false; }, remove() { p.gone = true; p.playing = false; w.live = w.live.filter((x) => x !== p); }, seekTo: async (s) => { p.at = s; } };
      w.live.push(p);
      setTimeout(() => p.f?.({ isLoaded: true, duration: 180, currentTime: 0, playing: false }), 5);
      return p;
    },
    volume: () => 0.8,
    autoplay: () => w.autoplay,
    log: () => {},
    main: { playing: () => w.main.playing, loading: () => w.main.loading, pause: () => { w.main.playing = false; }, resume: () => w.start() },
  });
  w.on = () => w.live.filter((p) => p.playing).map((p) => p.uri).join();
  w.enter = async (a = 'a', b = 'b') => { w.feed.gate('front', true); w.feed.gate('shown', true); w.feed.gate('deck', true); w.feed.cards(song(a), b && song(b)); await wait(40); };
  return w;
}
(async () => {
  let w = world();
  await w.enter();
  assert.equal(w.on(), 'a', 'the first card plays');
  assert.equal(w.live[0].at, 60, 'from a third into the song');
  assert.equal(w.main.playing, false, 'the dock waits');
  assert.equal(w.live.length, 2, 'the next card is ready behind it');
  w.feed.cards(song('b'), song('c'));
  await wait(1);
  assert.equal(w.on(), 'b', 'a swipe plays the next card at once');
  await wait(40);
  assert.equal(w.live.length, 2, 'old players are let go');
  w.feed.toggle();
  assert.equal(w.on(), '', 'pause on the card');
  assert.equal(w.main.playing, false, 'the dock does not start because of it');
  w.feed.toggle();
  assert.equal(w.on(), 'b');
  w.feed.seek(0.5);
  assert.equal(w.live.find((p) => p.uri === 'b').at, 90, 'the line moves the song');
  assert.equal(w.feed.get().at, 90);
  w.feed.gate('shown', false);
  assert.equal(w.on(), '', 'leaving stops the card');
  assert.equal(w.main.playing, true, 'and the dock goes on');
  assert.equal(w.live.length, 0);
  w.feed.gate('shown', true);
  await wait(40);
  assert.equal(w.on(), 'b', 'back again: the same card');
  assert.equal(w.main.playing, false);
  w.start(); // play pressed on the dock
  await wait(10);
  assert.equal(w.on(), '', 'the dock takes the sound back');
  w.feed.cards(song('c'), song('d'));
  await wait(40);
  assert.equal(w.on(), '', 'and keeps it over the next cards');
  assert.equal(w.main.playing, true);
  w.feed.toggle();
  await wait(40);
  assert.equal(w.on(), 'c', 'until a card is started by hand');
  assert.equal(w.main.playing, false);

  w = world({ autoplay: false });
  await w.enter();
  assert.equal(w.on(), '', 'autoplay off: silent');
  assert.equal(w.main.playing, true, 'the dock plays on');
  w.feed.toggle();
  await wait(40);
  assert.equal(w.on(), 'a');
  assert.equal(w.main.playing, false);
  w.feed.cards(song('b'), song('c'));
  await wait(40);
  assert.equal(w.on(), '');
  assert.equal(w.main.playing, true, 'the next card gives the sound back');
  w.autoplay = true;
  w.feed.autoplayChanged();
  await wait(40);
  assert.equal(w.on(), 'b', 'switched on: plays');

  w = world({ playing: false });
  await w.enter();
  w.feed.gate('front', false);
  assert.equal(w.main.playing, false, 'nothing played before, nothing starts after');

  w = world({ playing: false });
  w.main.loading = true;
  await w.enter();
  w.start(); // the song picked just before opening the Feed begins now
  assert.equal(w.main.playing, false, 'a song that was still loading waits too');
  assert.equal(w.on(), 'a');
  w.feed.gate('deck', false);
  assert.equal(w.main.playing, true);

  w = world();
  await w.enter('bad', 'b');
  assert.equal(w.feed.get().failed, true);
  w.feed.cards(song('b'), null);
  await wait(40);
  assert.equal(w.on(), 'b', 'a song that fails does not stop the pile');

  w = world();
  await w.enter();
  for (const id of ['b', 'c', 'd', 'e']) w.feed.cards(song(id), song(`${id}+`)); // swiped faster than links come
  await wait(60);
  assert.equal(w.on(), 'e', 'only the last one plays');
  assert.equal(w.live.length, 2);
  w.feed.gate('deck', false);
  console.log('feed-audio: ok');
  process.exit(0);
})().catch((e) => { console.error(e.message); process.exit(1); });
