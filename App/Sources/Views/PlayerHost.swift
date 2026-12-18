import AVFoundation
import SwiftUI
import UIKit
import ZYXCore

/// The player styles the user can pick by holding the player (the Lab's theme.player.look, "classic" and "halo"
/// still to come).
enum PlayerLook: String, CaseIterable {
    case vinyl, oneHand

    var title: String {
        switch self {
        case .vinyl: "VINYL"
        case .oneHand: "ONE HAND"
        }
    }
}

private struct PlayerHoldKey: EnvironmentKey {
    static let defaultValue: () -> Void = {}
}

private struct PlayerInsetsKey: EnvironmentKey {
    static let defaultValue: EdgeInsets? = nil
}

private struct PlayerActiveKey: EnvironmentKey {
    static let defaultValue = true
}

extension EnvironmentValues {
    /// False while the player is closed or still moving: the smoke and the record stand still (the player stays
    /// built when it is closed, so it opens at once).
    var playerActive: Bool {
        get { self[PlayerActiveKey.self] }
        set { self[PlayerActiveKey.self] = newValue }
    }

    /// Called when the user holds an empty part of the player: opens the style picker.
    var playerHold: () -> Void {
        get { self[PlayerHoldKey.self] }
        set { self[PlayerHoldKey.self] = newValue }
    }

    /// The real safe-area insets, given by the host (which lays the players out under the safe area).
    var playerInsets: EdgeInsets? {
        get { self[PlayerInsetsKey.self] }
        set { self[PlayerInsetsKey.self] = newValue }
    }
}

/// Light or dark as set on the phone, whatever the player asks of the screen (the vinyl player is always dark).
enum SystemScheme {
    static var current: ColorScheme {
        let scene = UIApplication.shared.connectedScenes.first as? UIWindowScene
        return scene?.screen.traitCollection.userInterfaceStyle == .dark ? .dark : .light
    }
}

/// The full-screen player. Shows the chosen style; holding the player zooms out to every style side by side, like
/// holding the iPhone lock screen to change the wallpaper. Swipe to look, tap a card to use that style.
struct PlayerView: View {
    /// The whole screen and its safe-area insets, given by the layer the player lives in (PlayerLayer).
    var screen: CGSize?
    var insets: EdgeInsets?
    @Environment(UIState.self) private var ui
    @Environment(\.colorScheme) private var scheme
    @AppStorage("player.look") private var lookRaw = PlayerLook.vinyl.rawValue
    @AppStorage(AppTheme.styleKey) private var style: AppTheme.Style = .dot
    @AppStorage(AppTheme.dotSchemeKey) private var dotScheme: AppTheme.DotScheme = .system
    @AppStorage(AppTheme.glassBackgroundKey) private var glassBackground: AppTheme.GlassBackground = .dark
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var browsing = false
    @State private var zoom: CGFloat = 0      // 0 = the player full screen, 1 = the picker
    @State private var page: CGFloat = 0      // card in the middle
    @State private var drag: CGFloat = 0

    private let looks = PlayerLook.allCases
    private static let shrink: CGFloat = 0.36  // cards at 64% of the screen
    private static let corner: CGFloat = 55    // the screen's own corner, before scaling

    private var selected: Int { looks.firstIndex(of: PlayerLook(rawValue: lookRaw) ?? .vinyl) ?? 0 }
    private var spring: Animation { reduceMotion ? .easeOut(duration: 0.2) : .spring(response: 0.42, dampingFraction: 0.86) }

    var body: some View {
        // Light or dark as chosen in Theme; the phone's own setting only when Theme says System
        let sys = AppTheme.scheme(style: style, dot: dotScheme, glass: glassBackground) ?? SystemScheme.current
        GeometryReader { geo in
            let ins = insets ?? geo.safeAreaInsets
            let W = screen?.width ?? geo.size.width + ins.leading + ins.trailing
            let H = screen?.height ?? geo.size.height + ins.top + ins.bottom
            let k = 1 - Self.shrink * zoom
            let step = W * k + 22 * zoom
            let lift = -H * 0.035 * zoom
            // closed: the chosen style sits in the middle (page is only used while the picker is open)
            let pos = browsing ? page - drag / max(step, 1) : CGFloat(selected)
            ZStack {
                Color.black.opacity(min(1, zoom * 3))

                ForEach(looks.indices, id: \.self) { i in
                    if i == selected || zoom > 0.001 {
                        card(looks[i], sys: sys)
                            .frame(width: W, height: H)
                            .clipShape(RoundedRectangle(cornerRadius: Self.corner * zoom, style: .continuous))
                            .scaleEffect(k)
                            .offset(x: (CGFloat(i) - pos) * step, y: lift)
                            .allowsHitTesting(!browsing && i == selected)
                    }
                }

                // style name above, page dots under the cards
                let index = min(looks.count - 1, max(0, Int(pos.rounded())))
                Text(looks[index].title)
                    .font(.system(size: 13, weight: .semibold))
                    .kerning(0.6)
                    .foregroundStyle(.white.opacity(0.75))
                    .position(x: W / 2, y: H / 2 + lift - H * k / 2 - 24)
                    .opacity(zoom)
                HStack(spacing: 8) {
                    ForEach(looks.indices, id: \.self) { i in
                        Circle().fill(.white.opacity(i == index ? 0.95 : 0.35)).frame(width: 7, height: 7)
                    }
                }
                .position(x: W / 2, y: H / 2 + lift + H * k / 2 + 26)
                .opacity(zoom)
                .accessibilityHidden(true)

                if browsing {
                    Color.clear
                        .contentShape(Rectangle())
                        .gesture(pager(step: step))
                        .simultaneousGesture(SpatialTapGesture().onEnded { tap in
                            let cardW = W * k
                            if tap.location.x < W / 2 - cardW / 2 { go(to: Int(page.rounded()) - 1) }
                            else if tap.location.x > W / 2 + cardW / 2 { go(to: Int(page.rounded()) + 1) }
                            else { choose(Int(page.rounded())) }
                        })
                        .accessibilityElement()
                        .accessibilityLabel("Player style: \(looks[index].title.capitalized)")
                        .accessibilityHint("Swipe to see other styles, double-tap to use this one")
                        .accessibilityAddTraits(.isButton)
                        .accessibilityAction { choose(Int(page.rounded())) }
                }
            }
            .frame(width: W, height: H)
            .ignoresSafeArea()
            .environment(\.playerInsets, ins)
        }
        .environment(\.playerHold, open)
        .environment(\.playerActive, ui.player.live)
        // A dark player on a phone in light mode: the status bar's dark text would sit on the dark smoke. Asking the
        // window to go dark for it redraws the whole app in the middle of the opening (build 53), so the status bar
        // is hidden instead while such a player covers the screen.
        .statusBarHidden(ui.player.lit && scheme == .light && (PlayerLook(rawValue: lookRaw) == .vinyl || zoom > 0))
    }

    @ViewBuilder
    private func card(_ look: PlayerLook, sys: ColorScheme) -> some View {
        switch look {
        case .vinyl:
            VinylPlayerView().environment(\.colorScheme, .dark).environment(\.dot, .of(.dark))
        case .oneHand:
            OneHandPlayer().environment(\.colorScheme, sys).environment(\.dot, .of(sys))
        }
    }

    private func pager(step: CGFloat) -> some Gesture {
        DragGesture(minimumDistance: 8)
            .onChanged { v in drag = v.translation.width }
            .onEnded { v in
                let target = Int((page - v.predictedEndTranslation.width / max(step, 1)).rounded())
                let clamped = min(looks.count - 1, max(0, target))
                if clamped != Int(page.rounded()) { UISelectionFeedbackGenerator().selectionChanged() }
                withAnimation(.spring(response: 0.35, dampingFraction: 0.86)) {
                    page = CGFloat(clamped)
                    drag = 0
                }
            }
    }

    private func open() {
        guard !browsing else { return }
        page = CGFloat(selected)
        drag = 0
        browsing = true
        UIImpactFeedbackGenerator(style: .medium).impactOccurred()
        withAnimation(spring) { zoom = 1 }
    }

    private func go(to i: Int) {
        guard looks.indices.contains(i) else { return }
        UISelectionFeedbackGenerator().selectionChanged()
        withAnimation(.spring(response: 0.35, dampingFraction: 0.86)) { page = CGFloat(i) }
    }

    private func choose(_ i: Int) {
        let i = min(looks.count - 1, max(0, i))
        lookRaw = looks[i].rawValue
        page = CGFloat(i)
        withAnimation(spring) { zoom = 0 } completion: { browsing = false }
    }
}

// MARK: - One-hand player

/// For the thumb of a right hand: the cover over the top three quarters, every control in the bottom right corner,
/// rising into a notch cut in the cover. Follows the Dot theme (light or dark).
struct OneHandPlayer: View {
    @Environment(PlayerEngine.self) private var engine
    @Environment(LibraryStore.self) private var store
    @Environment(AppModel.self) private var model
    @Environment(UIState.self) private var ui
    @Environment(\.dot) private var dot
    @Environment(\.playerHold) private var hold
    @Environment(\.playerInsets) private var hostInsets
    @State private var showQueue = false
    /// Share from the player: a song or lyrics card (offline songs).
    @State private var sharing: String?
    /// The lyric panel: 0 = below the screen, 1 = over the player. Built on first use, taken away once it is down.
    @State private var lyricsOpen = StepSpring()
    @State private var lyricsBuilt = false
    @State private var lyricsShown = false
    /// Whether the pull in progress started on the open lyric panel (set at the pull's first movement).
    @State private var pullFromLyrics: Bool?
    /// The Audio mode popup (headphones pill): 0 = away, 1 = open.
    @State private var audioOpen = StepSpring()
    @State private var audioBuilt = false
    @State private var audioShown = false
    @State private var scrub: Double?

    var body: some View {
        let id = engine.current ?? ""
        let song = store.song(id)
        GeometryReader { outer in
            let ins = hostInsets ?? outer.safeAreaInsets
            GeometryReader { geo in
                let W = geo.size.width, H = geo.size.height
                let m: CGFloat = 14
                // bottom right block, from the bottom up: shuffle / repeat row, then the 3 buttons and the volume
                let rowBottom = H - ins.bottom - 8
                let rowTop = rowBottom - 46
                let colTop = rowTop - 14 - 212
                let volX = W - 18 - 40
                let colX = volX - 12 - 62
                let notchTop = colTop - 12
                let coverTop = ins.top + 14
                let coverBottom = rowBottom - 180
                let coverW = W - m * 2
                let coverH = coverBottom - coverTop
                let notchW = W - m - (colX - 12)
                let notchH = coverBottom - notchTop
                let infoW = colX - 12 - m - 10

                ZStack(alignment: .topLeading) {
                    dot.bg

                    Capsule().fill(dot.text2.opacity(0.6)).frame(width: 40, height: 5)
                        .position(x: W / 2, y: ins.top + 2)

                    CoverImage(id: id, radius: 0, large: true, fades: true)
                        .frame(width: coverW, height: coverH)
                        .clipShape(NotchCover(notchWidth: notchW, notchHeight: notchH))
                        .offset(x: m, y: coverTop)
                        .accessibilityLabel("Cover")
                        // the cover flying out of the mini player lands here
                        .landsFlyingCover()
                        .onChange(of: CGRect(x: m, y: coverTop, width: coverW, height: coverH), initial: true) { _, rect in
                            ui.player.cover = rect
                        }
                        .onChange(of: CGSize(width: notchW, height: notchH), initial: true) { _, size in
                            ui.player.coverNotch = size
                        }

                    // the three buttons, top to bottom
                    VStack(spacing: 10) {
                        square("backward.fill", "Previous", size: 58) { engine.previous() }
                        Button { engine.togglePlay() } label: {
                            Group {
                                if engine.isLoading {
                                    ProgressView().tint(dot.bg)
                                } else {
                                    Image(systemName: engine.isPlaying ? "pause.fill" : "play.fill").font(.system(size: 28))
                                }
                            }
                            .foregroundStyle(dot.bg)
                            .frame(width: 62, height: 76)
                            .background(RoundedRectangle(cornerRadius: 22, style: .continuous).fill(dot.text))
                            .shadow(color: .black.opacity(dot.dark ? 0.5 : 0.18), radius: 9, y: 8)
                        }
                        .buttonStyle(DotPressStyle())
                        .accessibilityLabel(engine.isPlaying ? "Pause" : "Play")
                        square("forward.fill", "Next", size: 58) { engine.next() }
                    }
                    .frame(width: 62)
                    .offset(x: colX, y: colTop)

                    DotVolumeBar()
                        .frame(width: 40, height: 212)
                        .offset(x: volX, y: colTop)

                    // shuffle under Next, repeat under the volume
                    square("shuffle", "Shuffle", size: 46, on: engine.shuffled) { engine.toggleShuffle() }
                        .frame(width: 62)
                        .offset(x: colX, y: rowTop)
                    square(engine.repeatMode == .one ? "repeat.1" : "repeat", "Repeat", size: 46, on: engine.repeatMode != .off) {
                        engine.cycleRepeat()
                    }
                    .frame(width: 40)
                    .offset(x: volX, y: rowTop)

                    // title, artist, time bar, small actions: bottom left
                    VStack(alignment: .leading, spacing: 0) {
                        // a new song's title and artist fade in over the old ones
                        ZStack(alignment: .leading) {
                            Text(song.title ?? "Loading…").font(.dot(31, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                                .id(id)
                                .transition(.opacity)
                        }
                        .animation(.easeInOut(duration: 0.45), value: id)
                        HStack(spacing: 8) {
                            if let error = engine.error {
                                Text("Couldn't play: \(error)").font(.dot(17)).foregroundStyle(dot.red).lineLimit(1)
                            } else {
                                ZStack(alignment: .leading) {
                                    Text(song.artist ?? "").font(.dot(21)).foregroundStyle(dot.text2).lineLimit(1)
                                        .id(id)
                                        .transition(.opacity)
                                }
                                .animation(.easeInOut(duration: 0.45), value: id)
                            }
                            Spacer(minLength: 0)
                            audioPill
                        }
                        timeBar.padding(.top, 10)
                        Spacer(minLength: 0)
                        actions
                    }
                    .frame(width: infoW, height: rowBottom - coverBottom - 16, alignment: .topLeading)
                    .offset(x: m + 6, y: coverBottom + 16)

                    if lyricsBuilt {
                        LyricsPanel(insets: ins, close: closeLyrics,
                                    dragged: { dy in lyricsOpen.jump(to: 1 - min(1, dy / max(H, 1))) },
                                    released: { dy, speed in if dy > 120 || speed > 800 { closeLyrics() } else { openLyrics() } })
                            .frame(width: W, height: H)
                            .modifier(LyricsLift(open: lyricsOpen, height: H))
                    }

                    if audioBuilt {
                        AudioModePopup(insets: ins, open: audioOpen, close: closeAudio)
                            .frame(width: W, height: H)
                    }
                }
                .frame(width: W, height: H)
                .gesture(LongPressGesture(minimumDuration: 0.45).onEnded { _ in if !lyricsShown, !audioShown { hold() } }
                    .exclusively(before: pull(height: H)))
            }
            .ignoresSafeArea()
        }
        .sheet(isPresented: $showQueue) { QueueSheet().zyx(model).presentationDetents([.medium, .large]) }
        .sheet(item: Binding(get: { sharing.map { ShareTarget(id: $0) } }, set: { sharing = $0?.id })) { target in
            ShareCardSheet(songID: target.id).zyx(model).presentationDetents([.large]).presentationCornerRadius(40)
        }
    }

    /// The lyric panel slides up over the player on the app's own 120 Hz steps.
    private func openLyrics() {
        lyricsBuilt = true
        lyricsShown = true
        lyricsOpen.glide(to: 1, stiffness: 300, damping: 34.6)
    }

    private func closeLyrics() {
        lyricsShown = false
        lyricsOpen.glide(to: 0, stiffness: 300, damping: 34.6)
        Task {
            try? await Task.sleep(for: .milliseconds(600))
            if !lyricsShown { lyricsBuilt = false }
        }
    }

    /// The headphones pill beside the artist: pressed in, red while 8D, a speed or the sleep timer is on. Opens Audio
    /// mode.
    private var audioPill: some View {
        let on = engine.spinOn || engine.speed != .normal || engine.sleepTimer != .off
        return Button { openAudio() } label: {
            Image(systemName: "headphones").font(.system(size: 14, weight: .semibold))
                .foregroundStyle(on ? dot.red : dot.text)
                .frame(width: 46, height: 28)
                .background(DotRecessed(radius: 14))
                .padding(.vertical, 8)
                .contentShape(Rectangle())
        }
        .buttonStyle(DotPressStyle())
        .padding(.vertical, -8)
        .accessibilityLabel("Audio mode")
        .accessibilityAddTraits(on ? .isSelected : [])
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

    /// Swipe down anywhere that is not a control: the player shrinks towards the mini player with the finger, and
    /// goes back into it when let go far or fast enough. Swipe up: the lyric panel comes up with the finger. With the
    /// lyric panel open, a swipe down closes the panel, not the player.
    private func pull(height: CGFloat) -> some Gesture {
        DragGesture(minimumDistance: 20, coordinateSpace: .global)
            .onChanged { g in
                guard !audioShown else { return }
                let dy = g.translation.height
                let vertical = abs(dy) > abs(g.translation.width)
                let onLyrics = pullFromLyrics ?? lyricsShown
                if pullFromLyrics == nil { pullFromLyrics = onLyrics }
                if onLyrics {
                    lyricsOpen.jump(to: 1 - min(1, max(0, dy) / max(height, 1)))
                } else if dy > 0, vertical {
                    if lyricsBuilt { lyricsOpen.jump(to: 0) }
                    ui.player.drag(dy)
                } else if dy <= 0 {
                    ui.player.drag(0)
                    if vertical {
                        lyricsBuilt = true
                        lyricsOpen.jump(to: min(1, -dy / max(height, 1)))
                    }
                }
            }
            .onEnded { g in
                guard !audioShown else { return }
                let dy = g.translation.height
                let vertical = abs(dy) > abs(g.translation.width)
                let onLyrics = pullFromLyrics ?? lyricsShown
                pullFromLyrics = nil
                if onLyrics {
                    if dy > 120 || g.velocity.height > 800 { closeLyrics() } else { openLyrics() }
                } else if dy < 0, vertical {
                    ui.player.settle()
                    if -dy > 110 || g.velocity.height < -800 { openLyrics() } else { closeLyrics() }
                } else if !vertical {
                    ui.player.settle()
                    if lyricsBuilt { closeLyrics() }
                } else {
                    ui.player.release(dy: dy, velocity: g.velocity.height)
                }
            }
    }

    private var timeBar: some View {
        let duration = max(engine.duration, 1)
        let now = scrub ?? engine.position
        return VStack(spacing: 5) {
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
            .frame(height: 24)
            HStack {
                Text(Core.clock(now))
                Spacer()
                Text(Core.clock(engine.duration))
            }
            .font(.dot(15))
            .foregroundStyle(dot.text2)
        }
        .padding(.top, -7)
        .accessibilityElement()
        .accessibilityLabel("Position")
        .accessibilityValue("\(Core.clock(now)) of \(Core.clock(engine.duration))")
        .accessibilityAdjustableAction { dir in
            engine.seek(to: min(duration, max(0, engine.position + (dir == .increment ? 10 : -10))))
        }
    }

    private var actions: some View {
        let id = engine.current ?? ""
        let liked = Likes.isLiked(id, in: store)
        return HStack(spacing: 0) {
            // offline songs only: liking YouTube songs is gone from the native app (18/12)
            if OfflineStore.isLocal(id) {
                small(liked ? "heart.fill" : "heart", liked ? "Remove from Liked" : "Like", color: liked ? dot.red : dot.text) {
                    Likes.toggle(id, in: store)
                }
            }
            small("quote.bubble", "Lyrics") { openLyrics() }
            if OfflineStore.isLocal(id) {
                small("square.and.arrow.up", "Share") { sharing = id }
            }
            small("list.bullet", "Queue") { showQueue = true }
            RoutePicker(tint: UIColor(dot.text)).frame(maxWidth: .infinity).frame(height: 44)
                .accessibilityLabel("Audio output")
        }
        .padding(.horizontal, 4)
        .frame(height: 46)
        .background(DotRecessed(radius: 23))
    }

    private func small(_ symbol: String, _ label: String, color: Color? = nil, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Image(systemName: symbol).font(.system(size: 18, weight: .medium))
                .foregroundStyle(color ?? dot.text)
                .frame(maxWidth: .infinity).frame(height: 44)
                .contentShape(Rectangle())
        }
        .accessibilityLabel(label)
    }

    /// A raised rounded square: red symbol when it is on.
    private func square(_ symbol: String, _ label: String, size: CGFloat, on: Bool = false, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Image(systemName: symbol).font(.system(size: size > 50 ? 22 : 18, weight: .semibold))
                .foregroundStyle(on ? dot.red : dot.text)
                .frame(width: size, height: size)
                .background(DotRaised(radius: max(14, size * 0.3)))
                .contentShape(Rectangle())
        }
        .buttonStyle(DotPressStyle())
        .accessibilityLabel(label)
        .accessibilityAddTraits(on ? .isSelected : [])
    }
}

/// The cover's outline: a rounded rectangle with a rounded notch cut out of its bottom right corner.
struct NotchCover: Shape {
    var notchWidth: CGFloat
    var notchHeight: CGFloat
    var r: CGFloat = 30      // outer corners
    var ro: CGFloat = 24     // the two corners the notch makes on the outside
    var ri: CGFloat = 22     // the notch's inner corner

    func path(in rect: CGRect) -> Path {
        let W = rect.width, H = rect.height
        let nw = min(notchWidth, W - r * 2), nh = min(notchHeight, H - r * 2)
        var p = Path()
        p.move(to: CGPoint(x: r, y: 0))
        p.addLine(to: CGPoint(x: W - r, y: 0))
        p.addArc(tangent1End: CGPoint(x: W, y: 0), tangent2End: CGPoint(x: W, y: r), radius: r)
        p.addArc(tangent1End: CGPoint(x: W, y: H - nh), tangent2End: CGPoint(x: W - ro, y: H - nh), radius: ro)
        p.addArc(tangent1End: CGPoint(x: W - nw, y: H - nh), tangent2End: CGPoint(x: W - nw, y: H - nh + ri), radius: ri)
        p.addArc(tangent1End: CGPoint(x: W - nw, y: H), tangent2End: CGPoint(x: W - nw - ro, y: H), radius: ro)
        p.addArc(tangent1End: CGPoint(x: 0, y: H), tangent2End: CGPoint(x: 0, y: H - r), radius: r)
        p.addArc(tangent1End: CGPoint(x: 0, y: 0), tangent2End: CGPoint(x: r, y: 0), radius: r)
        p.closeSubpath()
        return p.offsetBy(dx: rect.minX, dy: rect.minY)
    }
}

/// The phone's volume as a recessed Dot bar, filled from the bottom (sets the volume through MPVolumeView, like
/// VolumeBar in the vinyl player).
struct DotVolumeBar: View {
    @Environment(\.dot) private var dot
    @State private var level: Float = AVAudioSession.sharedInstance().outputVolume
    @State private var holder = VolumeHolder()

    var body: some View {
        GeometryReader { geo in
            let h = geo.size.height
            let fill = max(30, (h - 10) * CGFloat(level))
            ZStack(alignment: .bottom) {
                DotRecessed(radius: geo.size.width / 2)
                RoundedRectangle(cornerRadius: geo.size.width / 2 - 5, style: .continuous)
                    .fill(dot.text.opacity(0.9))
                    .frame(height: fill)
                    .padding(5)
                Image(systemName: "speaker.wave.1.fill")
                    .font(.system(size: 13, weight: .semibold))
                    .foregroundStyle(dot.bg)
                    .padding(.bottom, 14)
            }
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
            level = min(1, max(0, level + (dir == .increment ? 0.0625 : -0.0625)))
            holder.set(level)
        }
    }
}

/// The song a share card is made for.
struct ShareTarget: Identifiable {
    let id: String
}
