import SwiftUI
import UIKit

/// The player opening out of the mini player and going back into it (src/components/PlayerTransition.tsx on lab).
/// One number, `p`, runs from 0 (mini player) to 1 (full screen). The player's frame grows out of the whole pill, the
/// cover flies from the pill's small cover, the dock slides down and fades; closing runs the same thing backwards,
/// and a swipe down moves `p` with the finger.
@MainActor
@Observable
final class PlayerStage {
    /// How far open the player is when the flying cover hands over to the player's own cover. The flying cover lies
    /// exactly on it from 0.8.
    static let coverSwap: CGFloat = 0.84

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

    // `p` is moved by this class itself, one step per screen refresh, on its own refresh link that asks for 120 Hz.
    // Left to SwiftUI's animation clock, the opening looked like 60 Hz on a 16 Pro Max unless the screen was being
    // recorded (14/12, Tyson), though the app was being called back 120 times a second: with its own steps the app
    // decides how often the player moves.
    // Springs (mass 1): lab's opening { stiffness 210, damping 24 }; closing without bounce, about the lab's 360 ms.
    private struct Force {
        var stiffness: CGFloat
        var damping: CGFloat
        static let opening = Force(stiffness: 210, damping: 24)
        static let closing = Force(stiffness: 300, damping: 34.6)
        static let settling = Force(stiffness: 250, damping: 25.3)
    }

    private final class Ticker: NSObject {
        var onFrame: ((CFTimeInterval) -> Void)?
        @objc func tick(_ link: CADisplayLink) { onFrame?(link.timestamp) }
    }

    @ObservationIgnored private var link: CADisplayLink?
    @ObservationIgnored private let ticker = Ticker()
    @ObservationIgnored private var spring = Force.opening
    @ObservationIgnored private var target: CGFloat = 0
    /// Where the spring is (it may pass 1 a little; `p` never does) and how fast it moves, per second.
    @ObservationIgnored private var raw: CGFloat = 0
    @ObservationIgnored private var speed: CGFloat = 0
    @ObservationIgnored private var lastTick: CFTimeInterval = 0
    @ObservationIgnored private var steps = 0
    @ObservationIgnored private var began: CFTimeInterval = 0

    private func glide(to target: CGFloat, _ spring: Force, speed: CGFloat? = nil) {
        self.target = target
        self.spring = spring
        if let speed { self.speed = speed }
        raw = max(0, min(1, raw))
        lastTick = 0
        steps = 0
        began = CACurrentMediaTime()
        if link == nil {
            ticker.onFrame = { [weak self] time in MainActor.assumeIsolated { self?.tick(time) } }
            let made = CADisplayLink(target: ticker, selector: #selector(Ticker.tick(_:)))
            made.preferredFrameRateRange = CAFrameRateRange(minimum: 80, maximum: 120, preferred: 120)
            made.add(to: .main, forMode: .common)
            link = made
        }
        link?.isPaused = false
    }

    private func tick(_ time: CFTimeInterval) {
        defer { lastTick = time }
        guard lastTick > 0 else { return }
        // small fixed steps inside one refresh keep the spring steady even after a long frame
        var left = min(time - lastTick, 1.0 / 30)
        while left > 0 {
            let h = min(left, 0.004)
            speed += (-spring.stiffness * (raw - target) - spring.damping * speed) * h
            raw += speed * h
            left -= h
        }
        steps += 1
        let arrived = abs(raw - target) < 0.001 && abs(speed) < 0.02
        if arrived {
            raw = target
            speed = 0
            link?.isPaused = true
        }
        let value = max(0, min(1, raw))
        if value != p { p = value }
        if arrived { landed() }
    }

    private func landed() {
        let ms = Int(((CACurrentMediaTime() - began) * 1000).rounded())
        Log.add(.hitch, "player \(target == 1 ? "opened" : "back in the mini player"): \(steps) steps of its own in \(ms) ms (\(ms > 0 ? steps * 1000 / ms : 0) a second)")
        if target == 1, isOpen { live = true }
        if target == 0, !isOpen { finish() }
    }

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
        glide(to: 1, .opening)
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
        // a swipe carries its speed: a hard flick closes fast, a slow one slowly
        glide(to: 0, .closing, speed: velocity > 0 ? -min(30, velocity / max(screenHeight * 0.9, 1)) : nil)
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
        link?.isPaused = true
        raw = value
        speed = 0
        p = value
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
        glide(to: 1, .settling)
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
/// The player fades in over the first 15% while the pill's own text and buttons fade out under it, so one turns into
/// the other (builds 56–64 laid the pill's blank surface over the player first: the screen flashed white on the way
/// in and the pill's text popped back on the way out). A thin edge keeps the frame readable on a page of its colour.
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
    let edge: Color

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
        let corner = min(radius, window.height / 2)
        // A plain rounded rectangle of the window's size cuts off the player (no custom clip path: that makes the
        // phone draw the full screen into a side buffer every frame).
        content
            .frame(width: W, height: H)
            .scaleEffect(k, anchor: .topLeading)
            .frame(width: window.width, height: window.height, alignment: .topLeading)
            .clipShape(RoundedRectangle(cornerRadius: corner, style: .continuous))
            .overlay {
                RoundedRectangle(cornerRadius: corner, style: .continuous)
                    .strokeBorder(edge.opacity(Double(1 - p)), lineWidth: 1)
                    .allowsHitTesting(false)
            }
            .offset(x: window.minX, y: window.minY)
            .frame(width: W, height: H, alignment: .topLeading)
            .opacity(Double(Ramp.at(p, [0, 0.15], [0, 1])))
    }
}

/// The cover flying from the pill's small cover (4:3, round on the left) to the place the open player shows its
/// cover, where it fades into the real one (build 56 sent it to a square at the top: with the one-hand player two
/// covers showed at once). The player is still small and moving while the cover flies, so the landing place is
/// worked out inside the player's frame as it is at each moment. With no landing place (the vinyl player) the cover
/// fades at once: the record rolls in by itself.
private struct PlayerArtMorph: ViewModifier {
    // Not Animatable: the player's own steps hand over a new `p` every refresh. Build 75's recording showed the
    // flying cover one to two refreshes behind the player's frame and half faded, so two covers showed at the end.
    let p: CGFloat
    let from: CGRect
    let window: CGRect       // the pill the player's frame grows out of
    let size: CGSize
    let cover: CGRect?
    let coverRadius: CGFloat
    var notch: CGSize = .zero

    func body(content: Content) -> some View {
        let p = min(1, max(0, self.p))
        let frame = PlayerWindow(p: p, from: window, size: size)
        let side = min(size.width, size.height)
        let end = cover ?? CGRect(x: 0, y: 0, width: side, height: side)
        let to = CGRect(x: frame.rect.minX + end.minX * frame.scale, y: frame.rect.minY + end.minY * frame.scale,
                        width: end.width * frame.scale, height: end.height * frame.scale)
        let endRadius = cover == nil ? 48 : coverRadius * frame.scale
        // The flying cover is on its landing place from 80% of the way (not at 100%): the spring spends many
        // frames on its last tenth, and build 69 swapped the covers there while the flying one was still a tenth
        // smaller and off to the side, so two covers showed, washed out.
        let q = cover == nil ? p : Ramp.at(p, [0, 0.8], [0, 1])
        let left = Ramp.mix(from.height / 2, endRadius, q)
        let right = Ramp.mix(9, endRadius, q)
        let w = max(1, Ramp.mix(from.width, to.width, q)), h = max(1, Ramp.mix(from.height, to.height, q))
        // The landing cover has a notch for the buttons: it is cut into the flying cover as it grows (from 30% of the
        // way), so the buttons under it are never covered and then uncovered at the end.
        let grown = end.width > 1 ? w / end.width : 0
        let cut = Ramp.at(q, [0.3, 0.9], [0, 1]) * grown
        let outline: AnyShape = cover != nil && notch.width > 1 && cut > 0.2 && w > 120 && h > 120
            ? AnyShape(NotchCover(notchWidth: notch.width * cut, notchHeight: notch.height * cut,
                                  r: right, ro: 24 * cut, ri: 22 * cut))
            : AnyShape(UnevenRoundedRectangle(topLeadingRadius: left, bottomLeadingRadius: left,
                                              bottomTrailingRadius: right, topTrailingRadius: right, style: .continuous))
        // With a landing place the flying cover is the only cover on screen until it has landed (the player's own
        // cover is hidden until then). Once it lies exactly on the player's cover, that one is shown at full
        // strength under it and the flying one fades off the top: nothing shows through in between.
        content
            .frame(width: w, height: h)
            .clipShape(outline)
            .offset(x: Ramp.mix(from.minX, to.minX, q), y: Ramp.mix(from.minY, to.minY, q))
            // No fading on the landing place: the flying cover is gone in the same step the player's own cover is
            // shown (LandingCover, same `p`, same threshold), so there is never a half-shown cover.
            .opacity(Double(cover == nil ? Ramp.at(p, [0, 0.2], [1, 0]) : (p >= PlayerStage.coverSwap ? 0 : 1)))
            .transaction { $0.animation = nil }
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
                // there at once (no fading in: two half-shown covers let the page through, which read as a flash)
                CoverShown(on: p >= PlayerStage.coverSwap)
            })
        }
    }
}

/// Shown or not, with no animation in between.
private struct CoverShown: ViewModifier {
    let on: Bool

    func body(content: Content) -> some View {
        content.opacity(on ? 1 : 0).transaction { $0.animation = nil }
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
        let edge = dot.text.opacity(0.12)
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
            .keepsDotStyle()   // the player keeps its own look in the Glass theme
            .frame(width: size.width, height: size.height)
            .modifier(PlayerProgressReader { p in PlayerMorph(p: p, from: from, size: size, edge: edge) })

            ZStack {
                if stage.mounted, !reduce {
                    CoverImage(id: engine.current ?? "", radius: 0, large: true).transition(.identity)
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
