# YouTube playback

Works since 2026-12-18. It follows what the phone app (ZYX Lab) already does.

## Path of a song

1. `youtube.ts` creates a `youtubei.js` session inside the WebView. Its `fetch` is replaced by one that goes through Rust (`yt_fetch`, then `yt_body`), because the WebView may not call YouTube directly.
2. `Platform.shim.eval` is set so the library can run YouTube's own player code. Without it stream links cannot be worked out.
3. The stream chosen is the 360p video-with-audio mp4 (itag 18). Clients are tried in the order IOS, ANDROID, TV, YTMUSIC, WEB; the one that worked is remembered.
4. `yt_play` in Rust downloads the file in 1.5 MB ranges and starts playing while the rest arrives, through a reader that blocks until the bytes it needs are there.
5. Before decoding, the video track is hidden (its `trak` box is renamed `free`), so only the sound is decoded.
6. The last three complete songs stay in memory; `yt_play_kept` replays them without a download.

## Why video-with-audio

Audio-only links stopped at exactly 1,048,576 bytes and refused the rest. That limit is not worked around. The 360p file downloads in full, at the cost of size: about 14 to 26 MB a song.

## Why the video track is hidden

The decoder does not filter packets by track, so on a file with picture and sound it stopped after the first audio packets. With the picture track hidden it decodes the whole file and seeks correctly.

## Known limits

- Seeking past the downloaded point waits for the download.
- The duration comes from YouTube's metadata; the decoder's own value is unreliable for these files.
- Nothing is written to disk. See [[Rules]].

## Not yet confirmed on a real PC

The build with streaming, the hidden track and replay from memory. A good log shows "fully downloaded", "picture tracks hidden: 1" and "played from memory".
