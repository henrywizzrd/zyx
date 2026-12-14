import SwiftUI
import UIKit

/// The player opening out of the mini player and going back into it (src/components/PlayerTransition.tsx on lab).
/// One number, `p`, runs from 0 (mini player) to 1 (full screen). The player's frame grows out of the whole pill, the
/// cover flies from the pill's small cover, the dock slides down and fades; closing runs the same thing backwards,
/// and a swipe down moves `p` with the finger.
@MainActor
@Observable
final class PlayerStage {
    /// 0 = mini player, 1 = the player full screen.
    private(set) var p: CGFloat = 0
    private(set) var isOpen = false
    /// The player is on screen (open, or still going back to the mini player).
    private(set) var mounted = false
    /// The player's views exist. They are built once (a moment after the first song loads, or at the first open) and
    /// kept: building them at the tap cost the first frames of every opening (build 53: 172 ms the first time).
    private(set) var built = false
    /// Fully open and at rest: the smoke and the record may run. They stand still while the player moves.
    private(set) var live = false
    /// The player covers enough of the screen for the status bar to follow it.
    private(set) var lit = false
    @ObservationIgnored private var screenBefore = ""
    /// Where the player opens from, in screen points: the mini player pill and the cover inside it.
    private(set) var pill: CGRect = .zero
    private(set) var art: CGRect = .zero
    /// Where the open player shows its cover, in screen points (set by a player whose cover the flying cover lands
    /// on; the vinyl player has none: its record rolls in).
    var cover: CGRect = .zero
    /// The notch cut out of that cover's bottom right corner (width, height), if it has one.
    var coverNotch: CGSize = .zero
    @ObservationIgnored var screenHeight: CGFloat = 852

    // lab: spring { damping 24, stiffness 210 } to open (never past the end: the views clamp p),
    // 360 ms bezier(0.3, 0, 0.15, 1) to close
    private static let opening = Animation.interpolatingSpring(mass: 1, stiffness: 210, damping: 24)
    private static let closing = Animation.timingCurve(0.3, 0, 0.15, 1, duration: 0.36)

    /// Opens from the mini player pill at `pill` (screen points). Tapped while it is still closing: opens again from
    /// where it is.
    func open(from pill: CGRect) {
        guard !isOpen else { return }
        if !mounted {
            self.pill = pill
            // the pill's cover: 8 pt in, a third wider than tall (see MiniPlayer)
            art = CGRect(x: pill.minX + 8, y: pill.minY + 8, width: (pill.height - 16) * 4 / 3, height: pill.height - 16)
            mounted = true
        }
        built = true
        isOpen = true
        screenBefore = HitchWatch.shared.screen
        HitchWatch.shared.screen = "player"
        HitchWatch.shared.measure("player opens", for: 0.7)
        Log.add(.ui, "player opened (\(UserDefaults.standard.string(forKey: "player.look") ?? "vinyl")) from pill \(Int(pill.width))×\(Int(pill.height))")
        withAnimation(Self.opening) { p = 1 } completion: {
            Task { @MainActor [weak self] in
                guard let self, self.isOpen else { return }
                self.live = true
            }
        }
        Task { @MainActor [weak self] in
            try? await Task.sleep(for: .milliseconds(160))
            guard let self, self.isOpen else { return }
            self.lit = true
        }
    }

    /// Back to the mini player. `velocity` is the finger's speed down (points per second) when a swipe let go.
    func close(velocity: CGFloat = 0) {
        guard isOpen else { return }
        isOpen = false
        lit = false
        live = false
        HitchWatch.shared.screen = screenBefore
        HitchWatch.shared.measure(velocity > 0 ? "player closes (swipe)" : "player closes", for: 0.5)
        Log.add(.ui, velocity > 0 ? "player closed (swipe)" : "player closed")
        let animation: Animation
        if velocity > 0 {
            // carries the swipe's speed: a hard flick closes fast, a slow one slowly (lab: spring 380 ms, no bounce)
            let speed = Double(velocity / max(screenHeight * 0.9, 1) / max(p, 0.05))
            animation = .interpolatingSpring(duration: 0.38, bounce: 0, initialVelocity: min(30, speed))
        } else {
            animation = Self.closing
        }
        withAnimation(animation) { p = 0 } completion: {
            Task { @MainActor [weak self] in self?.finish() }
        }
    }

    /// Builds the player's views ahead of the first open.
    func prewarm() {
        guard !built else { return }
        built = true
        Log.add(.ui, "player built ahead")
    }

    private func finish() {
        guard !isOpen, mounted else { return }
        mounted = false
    }

    /// The finger has moved `dy` points down from where the swipe started: the player follows it.
    func drag(_ dy: CGFloat) {
        guard isOpen else { return }
        let value = 1 - min(1, max(0, dy) / max(screenHeight * 0.9, 1))
        guard value != p else { return }
        HitchWatch.shared.fast(for: 0.6)
        var t = Transaction()
        t.disablesAnimations = true
        withTransaction(t) { p = value }
    }

    /// The swipe let go: far enough or fast enough closes (lab: 120 pt or 900 pt/s), anything else opens again.
    func release(dy: CGFloat, velocity: CGFloat) {
        guard isOpen else { return }
        if dy > 120 || velocity > 900 {
            UIImpactFeedbackGenerator(style: .light).impactOccurred()
            close(velocity: max(velocity, 1))
        } else {
            settle()
        }
    }

    /// Back to fully open (a swipe that was not a close).
    func settle() {
        guard isOpen, p != 1 else { return }
        HitchWatch.shared.fast(for: 0.6)
        withAnimation(.interpolatingSpring(duration: 0.4, bounce: 0.2)) { p = 1 }
    }
}

// MARK: Shapes of the transition

private enum Ramp {
    static func mix(_ a: CGFloat, _ b: CGFloat, _ t: CGFloat) -> CGFloat { a + (b - a) * t }

    /// Piecewise-linear, clamped at both ends (Reanimated's interpolate with 'clamp').
    static func at(_ x: CGFloat, _ xs: [CGFloat], _ ys: [CGFloat]) -> CGFloat {
        guard let first = xs.first, let last = xs.last, xs.count == ys.count else { return 0 }
        if x <= first { return ys[0] }
        if x >= last { return ys[ys.count - 1] }
        for i in 1..<xs.count where x <= xs[i] {
            let span = xs[i] - xs[i - 1]
            return span <= 0 ? ys[i] : mix(ys[i - 1], ys[i], (x - xs[i - 1]) / span)
        }
        return ys[ys.count - 1]
    }
}

/// The player's frame: from the pill to the whole screen. The player itself is never laid out again: it is drawn
/// smaller by one even scale (the larger of the two ratios, so it fills the frame) and the frame cuts off the rest.
/// The pill's own surface covers the player at first, so the pill is what grows; it fades away to show the player.
private struct PlayerWindow {
    let rect: CGRect
    /// The player is drawn this much smaller inside the frame.
    let scale: CGFloat

    init(p: CGFloat, from: CGRect, size: CGSize) {
        let W = max(size.width, 1), H = max(size.height, 1)
        let sw = Ramp.mix(from.width / W, 1, p)
        let sh = Ramp.mix(from.height / H, 1, p)
        scale = max(sw, sh)
        rect = CGRect(x: Ramp.mix(from.minX, 0, p), y: Ramp.mix(from.minY, 0, p), width: W * sw, height: H * sh)
    }
}

private struct PlayerMorph: ViewModifier, Animatable {
    var p: CGFloat
    let from: CGRect
    let size: CGSize
    let surface: Color

    var animatableData: CGFloat {
        get { p }
        set { p = newValue }
    }

    func body(content: Content) -> some View {
        let p = min(1, max(0, self.p))
        let W = max(size.width, 1), H = max(size.height, 1)
        let whole = from.width >= W - 1 && from.height >= H - 1   // Reduce Motion: no growing, only the fade
        let frame = PlayerWindow(p: p, from: from, size: size)
        let k = frame.scale
        let window = frame.rect
        let radius = whole ? 0 : Ramp.at(p, [0, 0.97, 1], [from.height / 2, 48, 0])
        // No custom clip path and no fading of the whole player: both make the phone draw the full screen into a side
        // buffer every frame. The frame is a plain rounded rectangle of the window's size that cuts off the player,
        // and the pill's surface lies over the player and fades away.
        content
            .frame(width: W, height: H)
            .overlay { surface.opacity(Double(Ramp.at(p, [0.1, 0.45], [1, 0]))).allowsHitTesting(false) }
            .scaleEffect(k, anchor: .topLeading)
            .frame(width: window.width, height: window.height, alignment: .topLeading)
            .clipShape(RoundedRectangle(cornerRadius: min(radius, window.height / 2), style: .continuous))
            .offset(x: window.minX, y: window.minY)
            .frame(width: W, height: H, alignment: .topLeading)
            .opacity(p < 0.003 ? 0 : 1)
    }
}

/// The cover flying from the pill's small cover (4:3, round on the left) to the place the open player shows its
/// cover, where it fades into the real one (build 56 sent it to a square at the top: with the one-hand player two
/// covers showed at once). The player is still small and moving while the cover flies, so the landing place is
/// worked out inside the player's frame as it is at each moment. With no landing place (the vinyl player) the cover
/// fades at once: the record rolls in by itself.
private struct PlayerArtMorph: ViewModifier, Animatable {
    var p: CGFloat
    let from: CGRect
    let window: CGRect       // the pill the player's frame grows out of
    let size: CGSize
    let cover: CGRect?
    let coverRadius: CGFloat
    var notch: CGSize = .zero

    var animatableData: CGFloat {
        get { p }
        set { p = newValue }
    }

    func body(content: Content) -> some View {
        let p = min(1, max(0, self.p))
        let frame = PlayerWindow(p: p, from: window, size: size)
        let side = min(size.width, size.height)
        let end = cover ?? CGRect(x: 0, y: 0, width: side, height: side)
        let to = CGRect(x: frame.rect.minX + end.minX * frame.scale, y: frame.rect.minY + end.minY * frame.scale,
                        width: end.width * frame.scale, height: end.height * frame.scale)
        let endRadius = cover == nil ? 48 : coverRadius * frame.scale
        let left = Ramp.mix(from.height / 2, endRadius, p)
        let right = Ramp.mix(9, endRadius, p)
        let w = max(1, Ramp.mix(from.width, to.width, p)), h = max(1, Ramp.mix(from.height, to.height, p))
        // The landing cover has a notch for the buttons: it is cut into the flying cover as it grows (from 30% of the
        // way), so the buttons under it are never covered and then uncovered at the end.
        let grown = end.width > 1 ? w / end.width : 0
        let cut = Ramp.at(p, [0.3, 0.75], [0, 1]) * grown
        let outline: AnyShape = cover != nil && notch.width > 1 && cut > 0.2 && w > 120 && h > 120
            ? AnyShape(NotchCover(notchWidth: notch.width * cut, notchHeight: notch.height * cut,
                                  r: right, ro: 24 * cut, ri: 22 * cut))
            : AnyShape(UnevenRoundedRectangle(topLeadingRadius: left, bottomLeadingRadius: left,
                                              bottomTrailingRadius: right, topTrailingRadius: right, style: .continuous))
        // With a landing place the flying cover is the only cover on screen until it lands (the player's own cover is
        // hidden until then: build 61 showed both, one small and one large); they swap in the last stretch.
        content
            .frame(width: w, height: h)
            .clipShape(outline)
            .offset(x: Ramp.mix(from.minX, to.minX, p), y: Ramp.mix(from.minY, to.minY, p))
            .opacity(Double(cover == nil ? Ramp.at(p, [0, 0.2], [1, 0]) : Ramp.at(p, [0.9, 1], [1, 0])))
    }
}

/// Reads the player's openness for one piece and hands it to an animatable modifier, so only this piece is worked
/// out again while the player moves (not the dock or the player around it).
private struct PlayerProgressReader<M: ViewModifier>: ViewModifier {
    @Environment(UIState.self) private var ui
    let make: (CGFloat) -> M

    func body(content: Content) -> some View {
        content.modifier(make(ui.player.p))
    }
}

private struct HiddenUnderPlayer: ViewModifier {
    @Environment(UIState.self) private var ui

    func body(content: Content) -> some View {
        content.accessibilityHidden(ui.player.isOpen)
    }
}

/// A player's own cover while the flying cover is on its way: hidden, then swapped in as the flying one lands.
private struct LandingCover: ViewModifier {
    @Environment(\.accessibilityReduceMotion) private var reduce

    func body(content: Content) -> some View {
        if reduce {
            content   // no flying cover with Reduce Motion
        } else {
            content.modifier(PlayerProgressReader { p in
                DockMorph(c: p) { p in .init(opacity: Double(min(1, max(0, (p - 0.9) / 0.1)))) }
            })
        }
    }
}

extension View {
    /// For the cover the flying cover lands on (see PlayerStage.cover).
    func landsFlyingCover() -> some View { modifier(LandingCover()) }

    /// The app is not read out while the player covers it.
    func hiddenUnderPlayer() -> some View { modifier(HiddenUnderPlayer()) }

    /// Dock bars: slide down off the screen and fade as the player opens (lab barsOut).
    func sinksWithPlayer(distance: CGFloat = 130) -> some View {
        modifier(PlayerProgressReader { p in
            DockMorph(c: p) { p in .init(opacity: Double(max(0, 1 - p / 0.7)), y: distance * p) }
        })
    }

    /// The mini player pill: fades out as the player starts to open (it is what the player grows out of) and comes
    /// back at the very end of closing. `until` is 0.22 in the Apple Music dock and 0.12 in the ZYX dock on lab.
    func fadesIntoPlayer(until: CGFloat) -> some View {
        modifier(PlayerProgressReader { p in
            DockMorph(c: p) { p in .init(opacity: Double(max(0, 1 - p / until))) }
        })
    }
}

/// The player over the app. Always there (so the growing animates from the first frame); the player's own views are
/// only inside it while it is open or closing.
struct PlayerLayer: View {
    /// The whole screen and its safe-area insets.
    let size: CGSize
    let insets: EdgeInsets
    @Environment(UIState.self) private var ui
    @Environment(PlayerEngine.self) private var engine
    @Environment(\.dot) private var dot
    @Environment(\.accessibilityReduceMotion) private var reduce
    @AppStorage("player.look") private var look = PlayerLook.vinyl.rawValue
    @State private var top: CGFloat = 0

    var body: some View {
        let stage = ui.player
        let whole = CGRect(origin: .zero, size: size)
        let from = reduce || stage.pill.width < 1 || stage.pill.height < 1 ? whole : stage.pill
        let surface = dot.float
        // the one-hand player's cover is where the flying cover lands
        let cover: CGRect? = look == PlayerLook.oneHand.rawValue && stage.cover.width > 1 ? stage.cover : nil
        let art = stage.art
        ZStack(alignment: .topLeading) {
            // the app behind goes under a veil of the page colour (lab BackdropBlur, without the glass)
            Rectangle()
                .fill(dot.bg)
                .modifier(PlayerProgressReader { p in
                    DockMorph(c: p) { p in .init(opacity: Double(0.7 * min(1, p / 0.55))) }
                })
                .allowsHitTesting(false)

            ZStack {
                if stage.built {
                    PlayerView(screen: size, insets: EdgeInsets(top: max(insets.top, top), leading: insets.leading,
                                                               bottom: insets.bottom, trailing: insets.trailing))
                        .transition(.identity)
                }
            }
            .frame(width: size.width, height: size.height)
            .modifier(PlayerProgressReader { p in PlayerMorph(p: p, from: from, size: size, surface: surface) })

            ZStack {
                if stage.mounted, !reduce {
                    CoverImage(id: engine.current ?? "", radius: 0).transition(.identity)
                }
            }
            .modifier(PlayerProgressReader { p in
                PlayerArtMorph(p: p, from: art, window: from, size: size, cover: cover, coverRadius: 30, notch: stage.coverNotch)
            })
            .allowsHitTesting(false)
            .accessibilityHidden(true)
        }
        .frame(width: size.width, height: size.height, alignment: .topLeading)
        .allowsHitTesting(stage.isOpen)
        .onAppear { stage.screenHeight = size.height }
        .onChange(of: size.height) { _, h in stage.screenHeight = h }
        // phones with a home button lose the top inset when the status bar hides: the player keeps the one it had
        .onChange(of: insets.top, initial: true) { _, v in if !stage.lit { top = v } }
        .task(id: engine.current == nil) {
            guard engine.current != nil else { return }
            // soon after the first song starts (build 61: the player was opened 1 s after the song, before the 2 s
            // were up, and building it at the tap cost 115 ms of the opening)
            try? await Task.sleep(for: .milliseconds(400))
            if !Task.isCancelled { stage.prewarm() }
        }
    }
}
