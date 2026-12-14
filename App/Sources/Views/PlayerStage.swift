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
    /// The player covers enough of the screen for the status bar to take its colours.
    private(set) var lit = false
    /// Where the player opens from, in screen points: the mini player pill and the cover inside it.
    private(set) var pill: CGRect = .zero
    private(set) var art: CGRect = .zero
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
        isOpen = true
        Log.add(.ui, "player opened (\(UserDefaults.standard.string(forKey: "player.look") ?? "vinyl")) from pill \(Int(pill.width))×\(Int(pill.height))")
        withAnimation(Self.opening) { p = 1 }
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

    private func finish() {
        guard !isOpen, mounted else { return }
        mounted = false
    }

    /// The finger has moved `dy` points down from where the swipe started: the player follows it.
    func drag(_ dy: CGFloat) {
        guard isOpen else { return }
        let value = 1 - min(1, max(0, dy) / max(screenHeight * 0.9, 1))
        guard value != p else { return }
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

/// A rounded rectangle anywhere on the screen (the player's frame while it grows), whatever the view's own bounds.
private struct WindowShape: Shape {
    var rect: CGRect
    var radius: CGFloat

    func path(in _: CGRect) -> Path {
        let r = max(0, min(radius, min(rect.width, rect.height) / 2))
        return Path(roundedRect: rect, cornerRadius: r, style: .continuous)
    }
}

/// The player's frame: from the pill to the whole screen. The player itself is never laid out again: it is drawn
/// smaller by one even scale (the larger of the two ratios, so it fills the frame) and the frame cuts off the rest.
/// Under it the frame is the pill's own surface, so the pill is what grows; the player fades in over it.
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
        let sw = Ramp.mix(from.width / W, 1, p)
        let sh = Ramp.mix(from.height / H, 1, p)
        let k = max(sw, sh)
        let window = CGRect(x: Ramp.mix(from.minX, 0, p), y: Ramp.mix(from.minY, 0, p), width: W * sw, height: H * sh)
        let radius = whole ? 0 : Ramp.at(p, [0, 0.97, 1], [from.height / 2, 48, 0])
        let shape = WindowShape(rect: window, radius: radius)
        content
            .opacity(Double(Ramp.at(p, [0.22, 0.55], [0, 1])))
            .transformEffect(CGAffineTransform(a: k, b: 0, c: 0, d: k, tx: window.minX, ty: window.minY))
            .background { shape.fill(surface).opacity(Double(Ramp.at(p, [0, 0.04, 0.3, 0.92], [0, 1, 1, 0]))) }
            .clipShape(shape)
    }
}

/// The cover flying from the pill's small cover (4:3, round on the left) to a square across the top of the screen,
/// fading out as the player shows. With the vinyl player it fades at once: the record rolls in by itself.
private struct PlayerArtMorph: ViewModifier, Animatable {
    var p: CGFloat
    let from: CGRect
    let side: CGFloat
    let quick: Bool

    var animatableData: CGFloat {
        get { p }
        set { p = newValue }
    }

    func body(content: Content) -> some View {
        let p = min(1, max(0, self.p))
        let left = Ramp.at(p, [0, 0.97, 1], [from.height / 2, 48, 0])
        let right = Ramp.at(p, [0, 0.97, 1], [9, 48, 0])
        content
            .frame(width: max(1, Ramp.mix(from.width, side, p)), height: max(1, Ramp.mix(from.height, side, p)))
            .clipShape(UnevenRoundedRectangle(topLeadingRadius: left, bottomLeadingRadius: left,
                                              bottomTrailingRadius: right, topTrailingRadius: right, style: .continuous))
            .offset(x: Ramp.mix(from.minX, 0, p), y: Ramp.mix(from.minY, 0, p))
            .opacity(Double(quick ? Ramp.at(p, [0, 0.2], [1, 0]) : Ramp.at(p, [0.25, 0.6], [1, 0])))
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

extension View {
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

    var body: some View {
        let stage = ui.player
        let whole = CGRect(origin: .zero, size: size)
        let from = reduce || stage.pill.width < 1 || stage.pill.height < 1 ? whole : stage.pill
        let surface = dot.float
        let quick = look == PlayerLook.vinyl.rawValue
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
                if stage.mounted {
                    PlayerView(screen: size, insets: insets).transition(.identity)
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
                PlayerArtMorph(p: p, from: art, side: min(size.width, size.height), quick: quick)
            })
            .allowsHitTesting(false)
            .accessibilityHidden(true)
        }
        .frame(width: size.width, height: size.height, alignment: .topLeading)
        .allowsHitTesting(stage.isOpen)
        .onAppear { stage.screenHeight = size.height }
        .onChange(of: size.height) { _, h in stage.screenHeight = h }
    }
}
