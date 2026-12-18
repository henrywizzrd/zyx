import SwiftUI
import ZYXCore

/// The lyric screen of the one-hand player: a panel pressed into the page that slides up over the player. The line
/// being sung sits in a deeper slot that glides to the next line (Lab's Pop marker, in Dot). Tap a line to jump there.
/// Lyrics without times show as plain text, with no slot.
struct LyricsPanel: View {
    let insets: EdgeInsets
    let close: () -> Void
    /// The header is being pulled down: how far, in points.
    let dragged: (CGFloat) -> Void
    /// The header was let go: how far it was pulled and how fast.
    let released: (CGFloat, CGFloat) -> Void

    @Environment(PlayerEngine.self) private var engine
    @Environment(LibraryStore.self) private var store
    @Environment(\.dot) private var dot
    @State private var lyrics: Lyrics?
    @State private var loaded = false
    @State private var frames: [Int: CGRect] = [:]
    @State private var slotY = StepSpring()
    @State private var slotH = StepSpring()
    @State private var placed = false
    @State private var scrub: Double?

    var body: some View {
        let id = engine.current ?? ""
        let song = store.song(id)
        let current = lyrics?.currentIndex(at: engine.position)
        ZStack {
            dot.bg
            VStack(spacing: 0) {
                header(id: id, title: song.title, artist: song.artist)
                lines(current: current)
                bar
            }
            .background(LyricWell(radius: 44, deep: false))
            .padding(.horizontal, 12)
            .padding(.top, insets.top + 6)
            .padding(.bottom, max(insets.bottom, 12) + 4)
        }
        .task(id: id) {
            lyrics = nil
            loaded = false
            placed = false
            frames = [:]
            let song = store.song(id)
            // Wait for the real length of what is playing (up to 4 s): LRCLIB picks its version by length.
            var waited = 0
            while engine.duration <= 0, waited < 40, !Task.isCancelled {
                try? await Task.sleep(for: .milliseconds(100))
                waited += 1
            }
            lyrics = await LyricsService.find(id: id, title: song.title, artist: song.artist, duration: engine.duration)
            loaded = true
        }
    }

    private func header(id: String, title: String?, artist: String?) -> some View {
        VStack(spacing: 10) {
            Capsule().fill(dot.text2.opacity(0.55)).frame(width: 40, height: 5)
            HStack(spacing: 12) {
                CoverImage(id: id, radius: 0)
                    .frame(width: 46, height: 46)
                    .clipShape(RoundedRectangle(cornerRadius: 13, style: .continuous))
                VStack(alignment: .leading, spacing: 0) {
                    Text(title ?? "Lyrics").font(.dot(22, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                    Text(artist ?? "").font(.dot(17)).foregroundStyle(dot.text2).lineLimit(1)
                }
                Spacer(minLength: 0)
                Button(action: close) {
                    Image(systemName: "chevron.down").font(.system(size: 17, weight: .semibold))
                        .foregroundStyle(dot.text)
                        .frame(width: 44, height: 44)
                        .background(DotRaised(radius: 14))
                        .contentShape(Rectangle())
                }
                .buttonStyle(DotPressStyle())
                .accessibilityLabel("Close lyrics")
            }
        }
        .padding(.horizontal, 18)
        .padding(.top, 10)
        .padding(.bottom, 8)
        .contentShape(Rectangle())
        .gesture(DragGesture(minimumDistance: 10, coordinateSpace: .global)
            .onChanged { g in dragged(max(0, g.translation.height)) }
            .onEnded { g in released(g.translation.height, g.velocity.height) })
    }

    private func lines(current: Int?) -> some View {
        ScrollViewReader { proxy in
            ScrollView {
                VStack(alignment: .leading, spacing: 0) {
                    if let lyrics {
                        ForEach(Array(lyrics.lines.enumerated()), id: \.offset) { index, line in
                            row(index, line, current: current, synced: lyrics.isSynced)
                        }
                        Text("Lyrics: \(lyrics.source)").font(.dot(14)).foregroundStyle(dot.text2)
                            .padding(.horizontal, 12)
                            .padding(.top, 16)
                    } else if loaded {
                        Text("No lyrics found for this song.").font(.dot(18)).foregroundStyle(dot.text2)
                            .padding(.horizontal, 12)
                    } else {
                        ProgressView().frame(maxWidth: .infinity).padding(.top, 40)
                    }
                }
                .padding(.horizontal, 14)
                .padding(.vertical, 40)
                .background(alignment: .topLeading) {
                    LyricSlot(y: slotY, h: slotH, shown: placed).padding(.horizontal, 14)
                }
                .coordinateSpace(name: "lyricLines")
            }
            .scrollIndicators(.hidden)
            .mask(LinearGradient(stops: [.init(color: .clear, location: 0), .init(color: .black, location: 0.07),
                                         .init(color: .black, location: 0.9), .init(color: .clear, location: 1)],
                                 startPoint: .top, endPoint: .bottom))
            .onChange(of: current) { _, index in
                moveSlot(to: index)
                guard let index else { return }
                withAnimation(.easeOut(duration: 0.35)) { proxy.scrollTo(index, anchor: .center) }
            }
            // the line's place is known only once it has been laid out (lyrics just loaded, text size changed)
            .onChange(of: current.flatMap { frames[$0] }) { _, _ in
                let first = !placed
                moveSlot(to: current)
                if first, let current { proxy.scrollTo(current, anchor: .center) }
            }
        }
    }

    private func row(_ index: Int, _ line: LyricLine, current: Int?, synced: Bool) -> some View {
        let on = synced && index == current
        let past = synced && index < (current ?? -1)
        return HStack(alignment: .top, spacing: 10) {
            Circle().fill(dot.red).frame(width: 8, height: 8).padding(.top, 11).opacity(on ? 1 : 0)
            if line.text == SongEdits.musicMark {
                // a part with no words (lyrics added in Edit song): three dots that fill up until the next line
                MusicDots(start: line.time ?? 0, end: nextTime(after: index), on: on)
                    .frame(maxWidth: .infinity, alignment: .leading)
            } else {
                // The line being sung is drawn bigger without being laid out again (a bigger font would re-wrap it and push
                // the lines under it around). The room it grows into is kept free on the right of every line.
                Text(line.text.isEmpty ? " " : line.text)
                    .font(.dot(26, bold: true))
                    .foregroundStyle(!synced || on ? dot.text : dot.text2.opacity(past ? 0.45 : 0.9))
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .scaleEffect(on ? 1.12 : 1, anchor: .leading)
                    .animation(.easeOut(duration: 0.22), value: on)
                    .padding(.trailing, 32)
            }
        }
        .padding(.horizontal, 12)
        .padding(.vertical, 11)
        .contentShape(Rectangle())
        .onTapGesture { if let t = line.time { engine.seek(to: t) } }
        .onGeometryChange(for: CGRect.self) { $0.frame(in: .named("lyricLines")) } action: { frames[index] = $0 }
        .id(index)
    }

    private func nextTime(after index: Int) -> Double {
        guard let lines = lyrics?.lines, index + 1 < lines.count, let t = lines[index + 1].time else { return engine.duration }
        return t
    }

    /// The slot goes to the line being sung on the app's own 120 Hz steps, with the dock's spring.
    private func moveSlot(to index: Int?) {
        guard let index, let rect = frames[index] else {
            placed = false
            return
        }
        if placed {
            slotY.glide(to: rect.minY, stiffness: 300, damping: 28)
            slotH.glide(to: rect.height, stiffness: 300, damping: 28)
        } else {
            slotY.jump(to: rect.minY)
            slotH.jump(to: rect.height)
            placed = true
        }
    }

    private var bar: some View {
        let duration = max(engine.duration, 1)
        let now = scrub ?? engine.position
        return HStack(spacing: 14) {
            Button { engine.togglePlay() } label: {
                Group {
                    if engine.isLoading {
                        ProgressView().tint(dot.bg)
                    } else {
                        Image(systemName: engine.isPlaying ? "pause.fill" : "play.fill").font(.system(size: 19))
                    }
                }
                .foregroundStyle(dot.bg)
                .frame(width: 46, height: 46)
                .background(RoundedRectangle(cornerRadius: 15, style: .continuous).fill(dot.text))
            }
            .buttonStyle(DotPressStyle())
            .accessibilityLabel(engine.isPlaying ? "Pause" : "Play")
            VStack(spacing: 2) {
                GeometryReader { g in
                    let k = CGFloat(min(1, max(0, now / duration)))
                    ZStack(alignment: .leading) {
                        DotRecessed(radius: 5)
                        Capsule().fill(dot.red).frame(width: max(6, (g.size.width - 4) * k)).padding(2)
                    }
                    .frame(height: 10)
                    .frame(maxHeight: .infinity)
                    .contentShape(Rectangle())
                    .gesture(DragGesture(minimumDistance: 0)
                        .onChanged { v in scrub = Double(min(1, max(0, v.location.x / max(g.size.width, 1)))) * duration }
                        .onEnded { v in
                            engine.seek(to: Double(min(1, max(0, v.location.x / max(g.size.width, 1)))) * duration)
                            scrub = nil
                        })
                }
                .frame(height: 22)
                HStack {
                    Text(Core.clock(now))
                    Spacer()
                    Text(Core.clock(engine.duration))
                }
                .font(.dot(15))
                .foregroundStyle(dot.text2)
            }
            .accessibilityElement()
            .accessibilityLabel("Position")
            .accessibilityValue("\(Core.clock(now)) of \(Core.clock(engine.duration))")
        }
        .padding(.leading, 10)
        .padding(.trailing, 16)
        .frame(height: 66)
        .background(DotRaised(radius: 24))
        .padding(.horizontal, 16)
        .padding(.top, 6)
        .padding(.bottom, 16)
    }
}

/// A surface pressed into the page. The lyric panel is lighter than the dark page so the dip shows (as on the launch
/// screen); the slot of the line being sung is one step deeper than the panel.
struct LyricWell: View {
    var radius: CGFloat
    var deep: Bool
    @Environment(\.dot) private var dot

    var body: some View {
        let fill: Color = deep ? (dot.dark ? Color(white: 0.024) : Color(white: 0.81))
                               : (dot.dark ? Color(white: 0.086) : dot.dn)
        RoundedRectangle(cornerRadius: radius, style: .continuous)
            .fill(fill
                .shadow(.inner(color: .black.opacity(dot.dark ? 1 : (deep ? 0.2 : 0.16)), radius: deep ? 3 : 4, x: 0, y: deep ? 2 : 3))
                .shadow(.inner(color: .white.opacity(dot.dark ? 0.09 : 0.9), radius: 0, x: 0, y: -1)))
    }
}

/// The slot behind the line being sung. Only this view is worked out again while the slot glides.
private struct LyricSlot: View {
    let y: StepSpring
    let h: StepSpring
    let shown: Bool

    var body: some View {
        LyricWell(radius: 20, deep: true)
            .frame(height: max(0, h.value))
            .offset(y: y.value)
            .opacity(shown ? 1 : 0)
            .allowsHitTesting(false)
    }
}

/// Slides the lyric panel up over the player: 0 = below the screen, 1 = in place. Reads the spring itself, so the
/// panel inside is not worked out again on every step.
struct LyricsLift: ViewModifier {
    let open: StepSpring
    let height: CGFloat

    func body(content: Content) -> some View {
        content.offset(y: (1 - min(1, max(0, open.value))) * height)
    }
}

/// A part of the song with no words: three dots that light up one by one until the next line starts.
private struct MusicDots: View {
    let start: Double
    let end: Double
    let on: Bool
    @Environment(PlayerEngine.self) private var engine
    @Environment(\.dot) private var dot

    var body: some View {
        let k = on ? min(1, max(0, (engine.position - start) / max(end - start, 0.1))) : 0
        HStack(spacing: 10) {
            ForEach(0..<3, id: \.self) { i in
                Circle()
                    .fill(on ? dot.text : dot.text2)
                    .frame(width: 14, height: 14)
                    .opacity(on ? max(0.25, min(1, k * 3 - Double(i))) : 0.35)
            }
        }
        .frame(height: 34)
        .accessibilityLabel("Music, no words")
    }
}
