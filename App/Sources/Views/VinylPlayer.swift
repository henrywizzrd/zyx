import AVKit
import MediaPlayer
import SwiftUI
import UIKit
import ZYXCore

/// The player, the main app's "Vinyl" look (src/screens/VinylPlayer.tsx on lab), ported with the same geometry:
/// - background: coloured smoke made of four colours taken from the cover (Shaders/Smoke.metal), drawn at a fifth of
///   the screen and scaled up, 30 frames a second; a new song fades the colours over about a second
/// - a huge record has its centre in the top-left corner, so only a quarter shows; its label is the cover and turns
///   slowly while playing (3 turns a minute)
/// - the time bar curves along the record's edge, nearly from one side of the screen to the other, the times follow
///   the curve; touch or drag along it to seek. Its colour is the cover's bright colour, like the play button
/// - left column: lyrics, queue, shuffle, repeat; right: a vertical volume bar
/// - bottom middle: artist, title, a pill (like | audio output), then ◀◀ ▶ ▶▶
/// LYRICS (the lyrics button, or swipe UP on an empty part): the record keeps turning but slides up to the top of the
/// screen (its centre moves to the middle, above the screen), so only a curved rim shows around the Dynamic Island;
/// the time bar follows it and becomes an even arc at the top middle; the lyrics slide up in between. The bottom part
/// stays. Swipe DOWN to bring the record back. Everything follows one value, lp (0 = record, 1 = lyrics).
/// Swipe down (record view) or tap the grabber to close.
struct VinylPlayerView: View {
    @Environment(PlayerEngine.self) private var engine
    @Environment(LibraryStore.self) private var store
    @Environment(AppModel.self) private var model
    @Environment(UIState.self) private var ui
    @Environment(\.scenePhase) private var phase
    @State private var showQueue = false
    @State private var lyricsOpen = false
    @State private var lyricsBuilt = false
    /// The Audio mode popup (headphones button): 0 = away, 1 = open.
    @State private var audioOpen = StepSpring()
    @State private var audioBuilt = false
    @State private var audioShown = false
    @State private var lp: Double = 0
    /// Roll-in on open (discOpen in VinylPlayer.tsx): 0 = record off the left edge, 1 = in its corner.
    @State private var discIn: Double = 0
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @Environment(\.playerHold) private var hold
    @Environment(\.playerInsets) private var hostInsets
    @Environment(\.playerActive) private var active
    @State private var spin = Spin()
    @State private var smokeFrom = CoverPalette.fallbackTarget
    @State private var smokeTo = CoverPalette.fallbackTarget
    @State private var smokeChanged = Date.distantPast
    @State private var accent = VinylPlayerView.defaultAccent

    static let defaultAccent = Color(hex: 0xE8C9A0)
    static let ink = Color(hex: 0xF3EEE8)
    static let ink2 = Color.white.opacity(0.68)
    static let move = Animation.timingCurve(0.25, 0.8, 0.25, 1, duration: 0.52)

    var body: some View {
        let id = engine.current ?? ""
        let song = store.song(id)
        GeometryReader { outer in
          let insets = hostInsets ?? outer.safeAreaInsets
          GeometryReader { geo in
            let w = geo.size.width
            let h = geo.size.height
            let g = Geo(width: w, height: h, top: insets.top, bottomInset: insets.bottom)
            let bottom = insets.bottom + 12
            ZStack(alignment: .topLeading) {
                SmokeBackdrop(from: smokeFrom, to: smokeTo, changedAt: smokeChanged, running: phase == .active && active)

                VinylStage(lp: lp, roll: discIn, g: g, id: id, spin: spin, accent: accent)

                if lyricsBuilt {
                    VinylLyrics(id: id)
                        .frame(width: w - 40, height: max(0, g.iconsTop - 2 - g.lyricsTop))
                        .offset(x: 20, y: g.lyricsTop)
                        .modifier(LyricsReveal(lp: lp))
                        .allowsHitTesting(lyricsOpen)
                }

                // left column: lyrics · queue · shuffle · repeat
                VStack(spacing: 8) {
                    icon("music.note.list", "Lyrics", on: lyricsOpen) { setLyrics(!lyricsOpen) }
                    icon("text.badge.plus", "Queue", on: false) { showQueue = true }
                    icon("shuffle", "Shuffle", on: engine.shuffled) { engine.toggleShuffle() }
                    icon(engine.repeatMode == .one ? "repeat.1" : "repeat", "Repeat", on: engine.repeatMode != .off) { engine.cycleRepeat() }
                }
                .padding(.leading, 12)
                .offset(y: g.iconsTop)

                // volume, bottom right
                VStack(spacing: 6) {
                    Text("+").font(.system(size: 15, weight: .bold)).foregroundStyle(Self.ink2)
                    VolumeBar().frame(width: 40)
                    Text("−").font(.system(size: 15, weight: .bold)).foregroundStyle(Self.ink2)
                }
                .frame(width: 40, height: 230)
                .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .bottomTrailing)
                .padding(.trailing, 18)
                .padding(.bottom, bottom)

                // artist, title, pill, transport
                VStack(spacing: 12) {
                    VStack(spacing: 2) {
                        Text(song.artist ?? "").font(.dot(17)).foregroundStyle(Self.ink2).lineLimit(1)
                        Text(song.title ?? "Loading…").font(.dot(30, bold: true)).foregroundStyle(Self.ink).lineLimit(1)
                        if let error = engine.error {
                            Text("Couldn't play: \(error)").font(.dot(14)).foregroundStyle(.red.opacity(0.9)).lineLimit(1)
                        }
                    }
                    .padding(.horizontal, 64)
                    .padding(.bottom, 4)
                    HStack(spacing: 0) {
                        if OfflineStore.isLocal(id) {
                            Button { Likes.toggle(id, in: store) } label: {
                                Image(systemName: Likes.isLiked(id, in: store) ? "heart.fill" : "heart").font(.system(size: 21, weight: .medium))
                                    .foregroundStyle(Likes.isLiked(id, in: store) ? accent : Self.ink)
                                    .frame(width: 52, height: 46)
                            }
                            .accessibilityLabel(Likes.isLiked(id, in: store) ? "Remove from Liked" : "Like")
                        }
                        Rectangle().fill(.white.opacity(0.28)).frame(width: 1, height: 20)
                        Button { openAudio() } label: {
                            Image(systemName: "headphones").font(.system(size: 20, weight: .medium))
                                .foregroundStyle(audioModeOn ? accent : Self.ink)
                                .frame(width: 52, height: 46)
                        }
                        .accessibilityLabel("Audio mode")
                        Rectangle().fill(.white.opacity(0.28)).frame(width: 1, height: 20)
                        RoutePicker().frame(width: 52, height: 46).accessibilityLabel("Audio output")
                    }
                    .padding(.horizontal, 8)
                    .background(Capsule().fill(.ultraThinMaterial).environment(\.colorScheme, .dark))
                    .overlay(Capsule().strokeBorder(.white.opacity(0.12), lineWidth: 0.5))
                    HStack(spacing: 6) {
                        control("backward.fill", "Previous") { engine.previous() }
                        Button { engine.togglePlay() } label: {
                            Group {
                                if engine.isLoading {
                                    ProgressView().tint(Color(hex: 0x1B1510))
                                } else {
                                    Image(systemName: engine.isPlaying ? "pause.fill" : "play.fill").font(.system(size: 28))
                                }
                            }
                            .foregroundStyle(Color(hex: 0x1B1510))
                            .frame(width: 62, height: 56)
                            .background(RoundedRectangle(cornerRadius: 16, style: .continuous).fill(accent))
                        }
                        .buttonStyle(DotPressStyle())
                        .accessibilityLabel(engine.isPlaying ? "Pause" : "Play")
                        control("forward.fill", "Next") { engine.next() }
                    }
                    .padding(6)
                    .background(RoundedRectangle(cornerRadius: 22, style: .continuous).fill(.ultraThinMaterial).environment(\.colorScheme, .dark))
                    .overlay(RoundedRectangle(cornerRadius: 22, style: .continuous).strokeBorder(.white.opacity(0.12), lineWidth: 0.5))
                }
                .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .bottom)
                .padding(.bottom, bottom)

                // grabber
                Button { ui.player.close() } label: {
                    Capsule().fill(.white.opacity(0.45)).frame(width: 40, height: 5)
                        .padding(.vertical, 8).padding(.horizontal, 24)
                }
                .frame(maxWidth: .infinity)
                .padding(.top, insets.top + 4)
                .accessibilityLabel("Close player")

                if audioBuilt {
                    AudioModePopup(insets: insets, open: audioOpen, close: closeAudio)
                        .frame(width: w, height: h)
                }
            }
            .frame(width: w, height: h)
            // Anywhere that is not a control (buttons, the time bar and the volume bar have their own gestures, which
            // win): hold to pick a player style, or swipe (down: back to the mini player / out of the lyrics, up: lyrics).
            // One gesture on one view: a separate drag on a parent view was blocked by the hold waiting on the child.
            // the whole screen takes the touch: the smoke and the record do not, so before this only the places with
            // a control under the finger could start the pull (14/12, Tyson)
            .contentShape(Rectangle())
            .gesture(LongPressGesture(minimumDuration: 0.45).onEnded { _ in if !audioShown { hold() } }.exclusively(before: pull))
          }
          .ignoresSafeArea()
        }
        .sheet(isPresented: $showQueue) { QueueSheet().zyx(model).presentationDetents([.medium, .large]) }
        .onChange(of: engine.isPlaying, initial: true) { _, playing in spin.set(playing: playing) }
        .task(id: id) { await recolour(id) }
        // the player stays built while it is closed: the record rolls in again each time it opens
        .onChange(of: ui.player.isOpen, initial: true) { _, open in
            if open { rollIn() }
        }
    }

    /// 8D, a speed or the sleep timer is on.
    private var audioModeOn: Bool {
        engine.spinOn || engine.speed != .normal || engine.sleepTimer != .off
    }

    private func openAudio() {
        audioBuilt = true
        audioShown = true
        audioOpen.glide(to: 1, stiffness: 250, damping: 25.3)
    }

    private func closeAudio() {
        audioShown = false
        audioOpen.glide(to: 0, stiffness: 300, damping: 34.6)
        Task {
            try? await Task.sleep(for: .milliseconds(600))
            if !audioShown { audioBuilt = false }
        }
    }

    /// Starts as the player starts opening, on its own spring (~0.7 s), 60 ms in.
    private func rollIn() {
        guard !reduceMotion else { discIn = 1; return }
        var t = Transaction()
        t.disablesAnimations = true
        withTransaction(t) { discIn = 0 }
        Task { @MainActor in
            try? await Task.sleep(for: .milliseconds(60))
            withAnimation(.interpolatingSpring(mass: 1, stiffness: 110, damping: 18)) { discIn = 1 }
        }
    }

    /// Swipe down: out of the lyrics, or back to the mini player (follows the finger). Swipe up: the lyrics.
    /// A flick is enough (velocity), like the Lab (translationY < -40 or velocityY < -500).
    private var pull: some Gesture {
        DragGesture(minimumDistance: 20, coordinateSpace: .global)
            .onChanged { g in
                guard !lyricsOpen, !audioShown else { return }
                let dy = g.translation.height
                // the player shrinks towards the mini player with the finger
                if dy > 0, abs(dy) > abs(g.translation.width) { ui.player.drag(dy) } else if dy <= 0 { ui.player.drag(0) }
            }
            .onEnded { g in
                guard !audioShown else { return }
                let dy = g.translation.height
                let fling = g.predictedEndTranslation.height
                if abs(dy) < abs(g.translation.width) {
                    ui.player.settle()
                } else if lyricsOpen {
                    if dy > 40 || fling > 300 { setLyrics(false) }
                    ui.player.settle()
                } else if dy < -40 || fling < -300 {
                    setLyrics(true)
                    ui.player.settle()
                } else {
                    ui.player.release(dy: dy, velocity: g.velocity.height)
                }
            }
    }

    private func setLyrics(_ open: Bool) {
        if open { lyricsBuilt = true }
        lyricsOpen = open
        withAnimation(Self.move) { lp = open ? 1 : 0 }
    }

    /// New song: take its cover's colours and fade the smoke and the accent to them (from wherever the fade is now).
    private func recolour(_ id: String) async {
        guard !id.isEmpty else { return }
        let art = store.song(id).thumb.flatMap(URL.init(string:))
        guard let image = await ImageCache.shared.image(for: id, art: art) else { return }
        let palette = await Task.detached(priority: .utility) { CoverPalette.make(image) }.value
        guard engine.current == id else { return }
        let now = Date()
        let k = Float(CoverPalette.ease(min(1, max(0, now.timeIntervalSince(smokeChanged)))))
        smokeFrom = zip(smokeFrom, smokeTo).map { $0 + ($1 - $0) * k }
        smokeTo = palette.target
        smokeChanged = now
        withAnimation(.easeInOut(duration: 1)) { accent = palette.accent }
    }

    // MARK: Geometry (useGeo in VinylPlayer.tsx, portrait)

    struct Geo {
        let W: CGFloat
        let R: CGFloat, r: CGFloat, rt: CGFloat
        let cx1: CGFloat, cy1: CGFloat            // the record's centre in the lyrics view (it is (0, 0) otherwise)
        let a0: CGFloat, a1: CGFloat, b0: CGFloat, b1: CGFloat     // time bar: start, end · record view / lyrics view
        let ta0: CGFloat, ta1: CGFloat, tb0: CGFloat, tb1: CGFloat // where the two times sit
        let iconsTop: CGFloat
        let lyricsTop: CGFloat

        static let edge: CGFloat = 14

        init(width W: CGFloat, height H: CGFloat, top: CGFloat, bottomInset: CGFloat) {
            self.W = W
            R = (min(W * 1.46, H - 270 - bottomInset * 0.5)).rounded()
            r = R + 18
            rt = r + 14
            let m = Self.edge
            let short: CGFloat = 0.125
            func cut(_ s: CGFloat, _ e: CGFloat) -> (CGFloat, CGFloat) { (s + (e - s) * short, e - (e - s) * short) }
            let rimY = top + 96
            let rr = r, rrt = rt
            func half(_ x: CGFloat) -> CGFloat { asin(min(1, (W / 2 - m) / x)) }
            let A0 = acos(min(1, m / rr)), A1 = acos(min(1, (W - m) / rr))
            let a = cut(A0, A1)
            let b = cut(.pi / 2 + half(rr), .pi / 2 - half(rr))
            let ta = cut(acos(min(1, m / rrt)), acos(min(1, (W - m) / rrt)))
            let tb = cut(.pi / 2 + half(rrt), .pi / 2 - half(rrt))
            a0 = a.0; a1 = a.1; b0 = b.0; b1 = b.1
            ta0 = ta.0; ta1 = ta.1; tb0 = tb.0; tb1 = tb.1
            cx1 = W / 2
            cy1 = rimY - R
            iconsTop = rr * sin(A0) + 38
            lyricsTop = cy1 + rr + 26
        }
    }

    // MARK: Parts

    private func icon(_ symbol: String, _ label: String, on: Bool, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Image(systemName: symbol).font(.system(size: 21, weight: .medium))
                .foregroundStyle(on ? accent : Self.ink2)
                .frame(width: 44, height: 40)
        }
        .accessibilityLabel(label)
        .accessibilityAddTraits(on ? .isSelected : [])
    }

    private func control(_ symbol: String, _ label: String, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Image(systemName: symbol).font(.system(size: 24)).foregroundStyle(Self.ink)
                .frame(width: 62, height: 56)
        }
        .buttonStyle(DotPressStyle())
        .accessibilityLabel(label)
    }
}

private func mix(_ a: CGFloat, _ b: CGFloat, _ k: CGFloat) -> CGFloat { a + (b - a) * k }

/// The record, the time bar and its times. Animatable: its body is drawn again for every frame of the lp animation,
/// so the record and the arc travel along their real paths (not a straight line between start and end).
struct VinylStage: View, Animatable {
    var lp: Double
    /// Roll-in: 1 = in place. The whole stage starts 60% of the width off the left edge and the label turns
    /// back an extra 240° while it rolls, so it reads as a rolling record rather than a slide.
    var roll: Double
    let g: VinylPlayerView.Geo
    let id: String
    let spin: Spin
    let accent: Color
    @Environment(PlayerEngine.self) private var engine
    @Environment(\.playerActive) private var active
    @State private var scrub: Double?

    var animatableData: AnimatablePair<Double, Double> {
        get { AnimatablePair(lp, roll) }
        set { lp = newValue.first; roll = newValue.second }
    }

    private static let label: CGFloat = 0.84

    var body: some View {
        let k = CGFloat(lp)
        let c = CGPoint(x: mix(0, g.cx1, k), y: mix(0, g.cy1, k))
        let s0 = mix(g.a0, g.b0, k), s1 = mix(g.a1, g.b1, k)
        let duration = max(engine.duration, 1)
        let progress = CGFloat(min(1, max(0, (scrub ?? engine.position) / duration)))
        let knobAngle = mix(s0, s1, progress)
        ZStack(alignment: .topLeading) {
            record(center: c)
            arc(c, g.r, s0, s1).stroke(.white.opacity(0.28), style: StrokeStyle(lineWidth: 2.5, lineCap: .round))
            arc(c, g.r, s0, knobAngle).stroke(accent, style: StrokeStyle(lineWidth: 3, lineCap: .round))
            Circle().fill(.white)
                .frame(width: scrub == nil ? 13 : 18, height: scrub == nil ? 13 : 18)
                .position(x: c.x + g.r * cos(knobAngle), y: c.y + g.r * sin(knobAngle))
            timeLabel(Core.clock(scrub ?? engine.position), c, mix(g.ta0, g.tb0, k), leading: true)
            timeLabel(Core.clock(engine.duration), c, mix(g.ta1, g.tb1, k), leading: false)
        }
        .offset(x: -CGFloat(1 - roll) * g.W * 0.6)
        .contentShape(arc(c, g.r, s0, s1).strokedPath(StrokeStyle(lineWidth: 56, lineCap: .round)))
        .gesture(
            DragGesture(minimumDistance: 0)
                .onChanged { v in scrub = seconds(at: v.location, c, s0, s1, duration) }
                .onEnded { v in
                    engine.seek(to: seconds(at: v.location, c, s0, s1, duration))
                    scrub = nil
                }
        )
    }

    /// Black disc with fine grooves; the cover as its label, turning (only the label turns: grooves look the same).
    private func record(center c: CGPoint) -> some View {
        let R = g.R, LR = g.R * Self.label
        return ZStack {
            Circle().fill(Color(hex: 0x0B0B0B))
            Canvas { ctx, size in
                let m = CGPoint(x: size.width / 2, y: size.height / 2)
                var rr = LR + 4
                while rr < R - 2 {
                    ctx.stroke(Path(ellipseIn: CGRect(x: m.x - rr, y: m.y - rr, width: rr * 2, height: rr * 2)),
                               with: .color(.white.opacity(0.035)), lineWidth: 1)
                    rr += 3.5
                }
            }
            TimelineView(.animation(paused: !engine.isPlaying || !active)) { t in
                CoverImage(id: id, radius: LR)
                    .frame(width: LR * 2, height: LR * 2)
                    .clipShape(Circle())
                    .rotationEffect(.degrees(spin.angle(at: t.date) - 240 * (1 - roll)))
            }
            Circle().strokeBorder(.black.opacity(0.6), lineWidth: 6).frame(width: LR * 2 + 6, height: LR * 2 + 6)
        }
        .frame(width: R * 2, height: R * 2)
        .shadow(color: .black.opacity(0.5), radius: 20)
        .position(c)
        .allowsHitTesting(false)
    }

    private func arc(_ c: CGPoint, _ radius: CGFloat, _ from: CGFloat, _ to: CGFloat) -> Path {
        var p = Path()
        p.addArc(center: c, radius: radius, startAngle: .radians(from), endAngle: .radians(to), clockwise: to < from)
        return p
    }

    private func seconds(at point: CGPoint, _ c: CGPoint, _ s0: CGFloat, _ s1: CGFloat, _ duration: Double) -> Double {
        let theta = atan2(point.y - c.y, point.x - c.x)
        let k = (theta - s0) / (s1 - s0)
        return Double(min(1, max(0, k))) * duration
    }

    /// A time on the curve (labelAt in VinylPlayer.tsx): its foot on the curve at radius rt, turned along the bar's
    /// direction so its top points at the record's centre. The start time runs forward from its point, the end time
    /// ends at its point.
    private func timeLabel(_ text: String, _ c: CGPoint, _ angle: CGFloat, leading: Bool) -> some View {
        let p = CGPoint(x: c.x + g.rt * cos(angle), y: c.y + g.rt * sin(angle))
        let phi = angle - .pi / 2
        let local = CGPoint(x: leading ? 60 : -60, y: -9)
        let centre = CGPoint(x: p.x + local.x * cos(phi) - local.y * sin(phi), y: p.y + local.x * sin(phi) + local.y * cos(phi))
        return Text(text)
            .font(.custom("Helvetica Neue", size: 12).weight(.semibold))
            .foregroundStyle(VinylPlayerView.ink2)
            .frame(width: 120, height: 18, alignment: leading ? .bottomLeading : .bottomTrailing)
            .rotationEffect(.radians(Double(phi)))
            .position(centre)
            .allowsHitTesting(false)
    }
}

/// Lyrics fade in from lp 0.3 and rise 90 pt into place (lyricsStyle in VinylPlayer.tsx).
struct LyricsReveal: ViewModifier, Animatable {
    var lp: Double
    var animatableData: Double {
        get { lp }
        set { lp = newValue }
    }

    func body(content: Content) -> some View {
        content
            .opacity(min(1, max(0, (lp - 0.3) / 0.7)))
            .offset(y: 90 * (1 - lp))
    }
}

/// The coloured smoke behind the player (VinylBackdrop in VinylPlayer.tsx): drawn at a fifth of the screen and scaled
/// up five times (smoke is soft, so it looks the same and costs about 25 times less), 30 frames a second, stopped
/// while the app is in the background. Colours fade from the old song's to the new one's over a second.
struct SmokeBackdrop: View {
    let from: [Float]
    let to: [Float]
    let changedAt: Date
    let running: Bool
    @State private var start = Date()

    var body: some View {
        GeometryReader { geo in
            let cw = ceil(geo.size.width / 5), ch = ceil(geo.size.height / 5)
            TimelineView(.animation(minimumInterval: 1.0 / 30, paused: !running)) { t in
                let time = Float(t.date.timeIntervalSince(start))
                let k = Float(CoverPalette.ease(min(1, max(0, t.date.timeIntervalSince(changedAt)))))
                let c = (0..<12).map { from[$0] + (to[$0] - from[$0]) * k }
                Rectangle()
                    .frame(width: cw, height: ch)
                    .colorEffect(ShaderLibrary.vinylSmoke(.float2(cw, ch), .float(time),
                                                         .float3(c[0], c[1], c[2]), .float3(c[3], c[4], c[5]),
                                                         .float3(c[6], c[7], c[8]), .float3(c[9], c[10], c[11])))
                    .scaleEffect(5 * 1.02)
                    .frame(width: geo.size.width, height: geo.size.height)
            }
        }
        .background(Color(hex: 0x1A1820))
        .overlay(Color.black.opacity(0.18))   // a little darker so white text always reads
        .clipped()
        .allowsHitTesting(false)
    }
}

/// Colours from the cover (src/theme/coverGradient.ts): the cover shrunk to 16×16, pixels grouped into twelve hue
/// bands, the four strongest become the smoke's colours (lightness kept moderate so white text reads), plus a bright
/// accent for the time bar and play button. Nearly black-and-white covers get cool greys.
enum CoverPalette {
    struct Result {
        let target: [Float]   // the shader's c0…c3: a dark version of the main colour, then three strong ones
        let accent: Color
    }

    static let fallback: [[Double]] = [[0.16, 0.2, 0.4], [0.45, 0.3, 0.6], [0.2, 0.42, 0.62], [0.1, 0.12, 0.24]]
    static var fallbackTarget: [Float] { target(fallback) }

    static func ease(_ t: Double) -> Double { t < 0.5 ? 4 * t * t * t : 1 - pow(-2 * t + 2, 3) / 2 }

    static func target(_ c: [[Double]]) -> [Float] {
        let g = { (i: Int) in c[i % c.count] }
        return (g(0).map { $0 * 0.42 } + g(1) + g(0) + g(2)).map(Float.init)
    }

    static func make(_ image: UIImage) -> Result {
        let n = 16
        var px = [UInt8](repeating: 0, count: n * n * 4)
        if let cg = image.cgImage,
           let ctx = CGContext(data: &px, width: n, height: n, bitsPerComponent: 8, bytesPerRow: n * 4,
                               space: CGColorSpaceCreateDeviceRGB(), bitmapInfo: CGImageAlphaInfo.premultipliedLast.rawValue) {
            ctx.interpolationQuality = .medium
            ctx.draw(cg, in: CGRect(x: 0, y: 0, width: n, height: n))
        } else {
            return Result(target: fallbackTarget, accent: VinylPlayerView.defaultAccent)
        }
        let cols = palette(px)
        let rgb = cols.map { $0.map { Double($0) / 255 } }
        let a = accentOf(cols)
        return Result(target: target(rgb), accent: Color(red: Double(a[0]) / 255, green: Double(a[1]) / 255, blue: Double(a[2]) / 255))
    }

    private static func toHsl(_ r0: Double, _ g0: Double, _ b0: Double) -> (h: Double, s: Double, l: Double) {
        let r = r0 / 255, g = g0 / 255, b = b0 / 255
        let mx = max(r, g, b), mn = min(r, g, b)
        let l = (mx + mn) / 2
        if mx == mn { return (0, 0, l) }
        let d = mx - mn
        let s = l > 0.5 ? d / (2 - mx - mn) : d / (mx + mn)
        let h = mx == r ? ((g - b) / d + (g < b ? 6 : 0)) * 60 : mx == g ? ((b - r) / d + 2) * 60 : ((r - g) / d + 4) * 60
        return (h, s, l)
    }

    private static func fromHsl(_ h: Double, _ s: Double, _ l: Double) -> [Int] {
        let a = s * min(l, 1 - l)
        func f(_ n: Double) -> Int {
            let k = (n + h / 30).truncatingRemainder(dividingBy: 12)
            return Int(((l - a * max(-1, min(k - 3, 9 - k, 1))) * 255).rounded())
        }
        return [f(0), f(8), f(4)]
    }

    private static func palette(_ px: [UInt8]) -> [[Int]] {
        var bins = Array(repeating: (w: 0.0, h: 0.0, s: 0.0, l: 0.0), count: 12)
        var greyW = 0.0, greyL = 0.0
        var i = 0
        while i < px.count {
            let c = toHsl(Double(px[i]), Double(px[i + 1]), Double(px[i + 2]))
            i += 4
            if c.s < 0.14 || c.l < 0.08 || c.l > 0.95 {
                greyW += 1
                greyL += c.l
                continue
            }
            let bi = Int(c.h / 30) % 12
            let w = 0.4 + c.s
            bins[bi].w += w
            bins[bi].h += c.h * w
            bins[bi].s += c.s * w
            bins[bi].l += c.l * w
        }
        let top = bins.filter { $0.w > 1.5 }.sorted { $0.w > $1.w }.prefix(4)
        var out: [[Int]] = top.map { b in
            let h = b.h / b.w
            let s = min(0.75, max(0.35, (b.s / b.w) * 1.15))
            let l = min(0.5, max(0.26, b.l / b.w))
            return fromHsl(h, s, l)
        }
        let base = top.first.map { $0.h / $0.w } ?? 230
        let gl = greyW > 0 ? greyL / greyW : 0.4
        let greys = [fromHsl(base, 0.08, min(0.46, max(0.3, gl))), fromHsl(base, 0.1, 0.2),
                     fromHsl((base + 30).truncatingRemainder(dividingBy: 360), 0.12, 0.36), fromHsl(base, 0.06, 0.28)]
        for g in greys where out.count < 4 { out.append(g) }
        return out
    }

    private static func accentOf(_ colors: [[Int]]) -> [Int] {
        var best = toHsl(Double(colors[0][0]), Double(colors[0][1]), Double(colors[0][2]))
        for c in colors {
            let x = toHsl(Double(c[0]), Double(c[1]), Double(c[2]))
            if x.s > best.s { best = x }
        }
        return best.s < 0.2 ? fromHsl(best.h, 0.12, 0.88) : fromHsl(best.h, min(0.85, max(0.5, best.s)), 0.74)
    }
}

/// The lyrics in the vinyl player (src/components/LyricsView.tsx): the line being sung sits in the middle, white with
/// a soft glow; the lines next to it are dim with a light glow, further ones dimmer. Lines show 0.2 s early (eyes
/// read slower than ears hear). Instrumental stretches (an intro of 4 s or more, a gap of 10 s or more) show three
/// notes. Scrolling yourself shows every line readable; 1.5 s after letting go it scrolls back to the line being
/// sung. Tap a line to jump there. The top and bottom fade out.
struct VinylLyrics: View {
    let id: String
    @Environment(PlayerEngine.self) private var engine
    @Environment(LibraryStore.self) private var store
    @State private var lyrics: Lyrics?
    @State private var loaded = false
    @State private var browsing = false
    @State private var back: Task<Void, Never>?

    private struct Row: Identifiable {
        let id: Int
        let time: Double?
        let text: String
        let gap: Bool
    }

    private static let lead = 0.2

    var body: some View {
        let rows = makeRows()
        let synced = lyrics?.isSynced ?? false
        let current = synced ? rows.lastIndex { ($0.time ?? .infinity) <= engine.position + Self.lead } : nil
        GeometryReader { geo in
            ScrollViewReader { proxy in
                ScrollView {
                    LazyVStack(alignment: .leading, spacing: 14) {
                        if loaded, rows.isEmpty {
                            Text("No lyrics for this song").font(.dot(16)).foregroundStyle(.white.opacity(0.6))
                        }
                        ForEach(rows) { row in
                            line(row, distance: current.map { abs(row.id - $0) }, synced: synced)
                                .id(row.id)
                                .onTapGesture {
                                    guard let t = row.time else { return }
                                    engine.seek(to: max(0, t))
                                    withAnimation(.easeOut(duration: 0.35)) { proxy.scrollTo(row.id, anchor: .center) }
                                }
                        }
                        if let source = lyrics?.source, !rows.isEmpty {
                            Text("Lyrics: \(source)").font(.system(size: 12)).foregroundStyle(.white.opacity(0.45)).padding(.top, 24)
                        }
                    }
                    .padding(.vertical, geo.size.height / 2)
                    .frame(maxWidth: .infinity, alignment: .leading)
                }
                .scrollIndicators(.hidden)
                .simultaneousGesture(
                    DragGesture(minimumDistance: 6)
                        .onChanged { _ in
                            back?.cancel()
                            if !browsing { withAnimation(.easeOut(duration: 0.3)) { browsing = true } }
                        }
                        .onEnded { _ in
                            back?.cancel()
                            back = Task { @MainActor in
                                try? await Task.sleep(for: .milliseconds(1500))
                                guard !Task.isCancelled else { return }
                                withAnimation(.easeOut(duration: 0.3)) { browsing = false }
                                if let current { withAnimation(.easeOut(duration: 0.45)) { proxy.scrollTo(current, anchor: .center) } }
                            }
                        }
                )
                .onChange(of: current) { _, now in
                    guard let now, !browsing else { return }
                    withAnimation(.easeOut(duration: 0.45)) { proxy.scrollTo(now, anchor: .center) }
                }
                .onAppear { if let current { proxy.scrollTo(current, anchor: .center) } }
            }
        }
        .mask(
            LinearGradient(stops: [.init(color: .clear, location: 0), .init(color: .black.opacity(0.35), location: 0.12),
                                   .init(color: .black.opacity(0.85), location: 0.22), .init(color: .black, location: 0.3),
                                   .init(color: .black, location: 0.6), .init(color: .black.opacity(0.85), location: 0.74),
                                   .init(color: .black.opacity(0.35), location: 0.88), .init(color: .clear, location: 1)],
                           startPoint: .top, endPoint: .bottom)
        )
        .task(id: id) { await load() }
    }

    @ViewBuilder private func line(_ row: Row, distance: Int?, synced: Bool) -> some View {
        let active = distance == 0
        if row.gap {
            HStack(spacing: 10) {
                ForEach(0..<3, id: \.self) { i in
                    Text("♪").font(.system(size: 28, weight: .heavy)).foregroundStyle(.white)
                        .opacity(active ? 0.9 : 0.25)
                        .offset(y: active ? -CGFloat(i % 2) * 4 : 0)
                }
            }
            .animation(.easeInOut(duration: 0.6).repeatForever(autoreverses: true), value: active)
        } else {
            let (opacity, glow, radius): (Double, Double, CGFloat) = {
                if !synced { return (1, 0, 0) }
                if active { return (1, 0.55, 12) }
                if browsing { return (0.5, 0, 0) }
                if let distance, distance <= 1 { return (0.32, 0.45, 4) }
                return (0.2, 0.4, 9)
            }()
            Text(row.text)
                .font(.dot(30, bold: true))
                .lineSpacing(4)
                .foregroundStyle(.white.opacity(opacity))
                .shadow(color: .white.opacity(glow), radius: radius)
                .frame(maxWidth: .infinity, alignment: .leading)
                .contentShape(Rectangle())
                .animation(.easeOut(duration: 0.3), value: opacity)
        }
    }

    private func makeRows() -> [Row] {
        guard let lyrics else { return [] }
        let lines = lyrics.lines.filter { !$0.text.isEmpty }
        guard lyrics.isSynced else { return lines.enumerated().map { Row(id: $0.offset, time: nil, text: $0.element.text, gap: false) } }
        var out: [Row] = []
        if let first = lines.first?.time, first >= 4 { out.append(Row(id: 0, time: 0, text: "", gap: true)) }
        for (i, l) in lines.enumerated() {
            out.append(Row(id: out.count, time: l.time, text: l.text, gap: false))
            if i + 1 < lines.count, let t = l.time, let next = lines[i + 1].time, next - t >= 10 {
                // a line lasts about 4 s; after that the gap shows the notes
                out.append(Row(id: out.count, time: t + min(5, (next - t) / 2), text: "", gap: true))
            }
        }
        return out
    }

    private func load() async {
        lyrics = nil
        loaded = false
        let song = store.song(id)
        var waited = 0
        while engine.duration <= 0, waited < 40, !Task.isCancelled {
            try? await Task.sleep(for: .milliseconds(100))
            waited += 1
        }
        lyrics = await LyricsService.find(id: id, title: song.title, artist: song.artist, duration: engine.duration)
        loaded = true
    }
}

/// The label's turn: 3 turns a minute while playing; stops where it is on pause.
struct Spin {
    private var base: Double = 0
    private var since: Date?

    func angle(at date: Date) -> Double {
        guard let since else { return base }
        return base + date.timeIntervalSince(since) * 18   // 3 rpm = 18° a second
    }

    mutating func set(playing: Bool) {
        if playing, since == nil {
            since = Date()
        } else if !playing, since != nil {
            base = angle(at: Date())
            since = nil
        }
    }
}

/// The system's output picker (AirPods, speaker, AirPlay) behind the headphones icon.
struct RoutePicker: UIViewRepresentable {
    var tint = UIColor(white: 0.95, alpha: 1)

    func makeUIView(context: Context) -> AVRoutePickerView {
        let view = AVRoutePickerView()
        view.tintColor = tint
        view.activeTintColor = UIColor(red: 0.91, green: 0.79, blue: 0.63, alpha: 1)
        view.prioritizesVideoDevices = false
        return view
    }

    func updateUIView(_ view: AVRoutePickerView, context: Context) { view.tintColor = tint }
}

/// A vertical volume bar for the phone's volume. iOS only lets apps set the volume through MPVolumeView's slider,
/// so a hidden one is kept and driven from here; the bar follows the hardware buttons too.
struct VolumeBar: View {
    @State private var level: Float = AVAudioSession.sharedInstance().outputVolume
    @State private var holder = VolumeHolder()

    var body: some View {
        GeometryReader { geo in
            let h = geo.size.height
            ZStack(alignment: .bottom) {
                Capsule().fill(.white.opacity(0.22)).frame(width: 6)
                Capsule().fill(.white.opacity(0.92)).frame(width: 6, height: max(6, h * CGFloat(level)))
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .contentShape(Rectangle())
            .gesture(DragGesture(minimumDistance: 0).onChanged { v in
                let value = Float(min(1, max(0, 1 - v.location.y / max(h, 1))))
                level = value
                holder.set(value)
            })
            .background(HiddenVolumeView(holder: holder).frame(width: 1, height: 1).opacity(0.01))
        }
        .onReceive(NotificationCenter.default.publisher(for: Notification.Name("SystemVolumeDidChange")).receive(on: RunLoop.main)) { _ in
            level = AVAudioSession.sharedInstance().outputVolume
        }
        .onAppear { level = AVAudioSession.sharedInstance().outputVolume }
        .accessibilityElement()
        .accessibilityLabel("Volume")
        .accessibilityValue("\(Int(level * 100)) percent")
        .accessibilityAdjustableAction { dir in
            let step: Float = dir == .increment ? 0.0625 : -0.0625
            level = min(1, max(0, level + step))
            holder.set(level)
        }
    }
}

final class VolumeHolder {
    weak var slider: UISlider?
    func set(_ value: Float) { slider?.setValue(value, animated: false); slider?.sendActions(for: .valueChanged) }
}

struct HiddenVolumeView: UIViewRepresentable {
    let holder: VolumeHolder

    func makeUIView(context: Context) -> MPVolumeView {
        let view = MPVolumeView(frame: CGRect(x: -100, y: -100, width: 1, height: 1))
        view.showsVolumeSlider = true
        holder.slider = view.subviews.compactMap { $0 as? UISlider }.first
        return view
    }

    func updateUIView(_ view: MPVolumeView, context: Context) {
        if holder.slider == nil { holder.slider = view.subviews.compactMap { $0 as? UISlider }.first }
    }
}
