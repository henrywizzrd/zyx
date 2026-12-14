import SwiftUI
import UIKit

/// Springs of the Lab dock (src/components/AppleDock.tsx: SNAP, LENS, SQUISH and the drag stretch).
enum DockSpring {
    static let snap = Animation.interpolatingSpring(mass: 1, stiffness: 420, damping: 32)
    static let lens = Animation.interpolatingSpring(mass: 1, stiffness: 600, damping: 38)
    static let squish = Animation.interpolatingSpring(mass: 1, stiffness: 600, damping: 28)
    static let stretch = Animation.interpolatingSpring(mass: 1, stiffness: 420, damping: 18)
    /// The Apple Music dock shrinking / opening (lab dockCollapse.ts DOCK_SPRING).
    static let collapse = Animation.interpolatingSpring(mass: 1, stiffness: 300, damping: 28)
}

/// Where the cells of a dock's tab row are, in the row's own coordinates.
struct DockRowLayout {
    let origin: CGFloat             // where the row starts in the view the gesture is on
    let width: CGFloat              // the whole row
    let lensCell: CGFloat           // width of the cell the lens covers
    let count: Int
    let index: (CGFloat) -> Int     // which cell is under x
    let left: (Int) -> CGFloat      // where the lens sits over a cell

    func clampLens(_ x: CGFloat) -> CGFloat { min(max(0, x - lensCell / 2), width - lensCell) }
}

/// The touches on a dock's tab row, ported from AppleDock.tsx:
///  - tap: choose the tab under the finger (the pill stretches a little on its way)
///  - drag sideways past 6 pt, or hold still ~170 ms: the pill swells into a lens that rises above the bar, magnifies
///    the icon under it and follows the finger; a fast drag stretches it wide and flat
///  - let go: it snaps to the nearest tab
@MainActor
@Observable
final class DockLens {
    var on: CGFloat = 0            // 0 → 1: lens shown
    var x: CGFloat = 0             // lens left, row coordinates
    var sx: CGFloat = 1
    var sy: CGFloat = 1
    var press: CGFloat = 1         // the bar's scale while a finger is on it (Dot: stays 1, the bar is pressed in, not raised)
    var pillStretch: CGFloat = 1

    @ObservationIgnored private var down = false
    @ObservationIgnored private var active = false
    @ObservationIgnored private var startX: CGFloat = 0
    @ObservationIgnored private var lensIndex = -1
    @ObservationIgnored private var hold: Task<Void, Never>?
    @ObservationIgnored private var layout: DockRowLayout?
    @ObservationIgnored private var pillLeft: CGFloat = 0

    /// The gesture for the row. `pillLeft`: where the chosen tab's pill is, so the lens grows out of it.
    /// `pick(i, fromLens)`: choose tab i (fromLens: the lens was let go there).
    func gesture(layout: DockRowLayout, pillLeft: CGFloat, reduce: Bool, pick: @escaping (Int, Bool) -> Void) -> some Gesture {
        DragGesture(minimumDistance: 0, coordinateSpace: .local)
            .onChanged { [self] v in
                self.layout = layout
                self.pillLeft = pillLeft
                let fx = v.location.x - layout.origin
                if !down { begin(v.startLocation.x - layout.origin, reduce: reduce) }
                let dx = v.translation.width, dy = v.translation.height
                if !active {
                    if abs(dx) >= 6, abs(dx) >= abs(dy) { startLens(fx) }
                    return
                }
                withAnimation(DockSpring.lens) { x = layout.clampLens(fx) }
                if !reduce {
                    let st = min(0.35, abs(v.velocity.width) / 1000 * 0.22)
                    withAnimation(DockSpring.stretch) {
                        sx = 1 + st
                        sy = 1 - st * 0.55
                    }
                }
                // passing another tab: one light tick when the cell changes, not every frame
                let i = layout.index(fx)
                if i != lensIndex {
                    if lensIndex != -1 { UISelectionFeedbackGenerator().selectionChanged() }
                    lensIndex = i
                }
            }
            .onEnded { [self] v in
                let tap = !active && hypot(v.translation.width, v.translation.height) < 10
                release(v.location.x - layout.origin, tapOK: tap, reduce: reduce, pick: pick)
            }
    }

    private func begin(_ x: CGFloat, reduce: Bool) {
        down = true
        startX = x
        lensIndex = -1
        withAnimation(DockSpring.squish) { press = 1 }   // Lab glass grows 1.03; Dot presses in instead (14/12, Tyson)
        hold?.cancel()
        hold = Task { [weak self] in
            try? await Task.sleep(for: .milliseconds(170))
            guard let self, !Task.isCancelled, self.down, !self.active else { return }
            self.startLens(self.startX)
        }
    }

    private func startLens(_ fingerX: CGFloat) {
        guard let layout, !active else { return }
        active = true
        var t = Transaction()
        t.disablesAnimations = true
        withTransaction(t) { x = min(max(0, pillLeft), layout.width - layout.lensCell) }
        withAnimation(DockSpring.lens) {
            on = 1
            x = layout.clampLens(fingerX)
        }
    }

    private func release(_ fingerX: CGFloat, tapOK: Bool, reduce: Bool, pick: (Int, Bool) -> Void) {
        hold?.cancel()
        guard down else { return }
        down = false
        withAnimation(DockSpring.squish) { press = 1 }
        guard let layout else { return }
        let i = layout.index(fingerX)
        if active {
            active = false
            pick(i, true)
            withAnimation(DockSpring.lens) {
                x = layout.left(i)
                on = 0
                sx = 1
                sy = 1
            }
            UIImpactFeedbackGenerator(style: .light).impactOccurred()
        } else if tapOK {
            if !reduce {
                withAnimation(.linear(duration: 0.09)) { pillStretch = 1.22 }
                Task { [weak self] in
                    try? await Task.sleep(for: .milliseconds(90))
                    withAnimation(DockSpring.snap) { self?.pillStretch = 1 }
                }
            }
            pick(i, false)
        }
    }

    /// Cells under the lens fade (the lens already shows them larger), so the two icons never show on top of each other.
    func baseOpacity(cellLeft: CGFloat, cell: CGFloat) -> Double {
        let d = abs(cellLeft - x) / (cell * 0.8)
        return Double(1 - on * max(0, 1 - d))
    }
}

/// The lens in the Dot look (14/12, Tyson: "everything presses in while held"): a pressed-in well the height of the
/// tab pill, a little wider than a cell, sliding with the finger inside the bar and holding a copy of the row magnified
/// around its centre. Placed in the row's coordinates (top-left aligned).
struct DockLensView<Row: View>: View {
    let lens: DockLens
    let cell: CGFloat
    let rowWidth: CGFloat
    let rowHeight: CGFloat
    let wellHeight: CGFloat
    let reduce: Bool
    @ViewBuilder let row: () -> Row

    var body: some View {
        let lw = cell + 6, lh = wellHeight
        let top = (rowHeight - lh) / 2
        let k = 1 + (reduce ? 0 : 0.18) * lens.on
        let s = 0.9 + 0.1 * lens.on
        row()
            .frame(width: rowWidth, height: rowHeight)
            .scaleEffect(k, anchor: UnitPoint(x: (lens.x + cell / 2) / max(rowWidth, 1), y: 0.5))
            .offset(x: -(lens.x - 3), y: -top)
            .frame(width: lw, height: lh, alignment: .topLeading)
            .background(DotRecessed(radius: lh / 2))
            .clipShape(Capsule())
            .scaleEffect(x: s * lens.sx, y: s * lens.sy)
            .offset(x: lens.x - 3, y: top)
            .opacity(Double(lens.on))
            .allowsHitTesting(false)
            .accessibilityHidden(true)
    }
}

/// Which way a page is being scrolled, from where it last turned around (a per-frame threshold never fires at 120 Hz:
/// one frame moves only a few points).
@MainActor
final class ScrollTurn {
    private var last: CGFloat = 0
    private var turn: CGFloat = 0
    private var direction = 0
    private(set) var down = false

    /// Feeds the new offset; returns whether the page counts as "scrolled down" now (dock shrunk, Home switch small):
    /// never within 30 pt of the top, on after 14 pt down, off after 14 pt up.
    func feed(_ y: CGFloat) -> Bool {
        let d = y - last
        let previous = last
        last = y
        if d > 0.5, direction <= 0 { direction = 1; turn = previous }
        if d < -0.5, direction >= 0 { direction = -1; turn = previous }
        if y < 30 {
            down = false
        } else if direction > 0, y - turn > 14 {
            down = true
        } else if direction < 0, turn - y > 14 {
            down = false
        }
        return down
    }
}

/// Apple Music dock, as on lab (useDockCollapse on Home, Search, Library, Live and list pages): scrolling a page down
/// shrinks the dock, scrolling up or reaching the top opens it again. Needs iOS 18 for the scroll offset.
private struct DockCollapseOnScroll: ViewModifier {
    @Environment(UIState.self) private var ui
    @AppStorage("dockStyle") private var dockStyle = "zyx"
    @State private var turn = ScrollTurn()

    func body(content: Content) -> some View {
        if #available(iOS 18.0, *) {
            content.onScrollGeometryChange(for: CGFloat.self) { $0.contentOffset.y + $0.contentInsets.top } action: { _, y in
                let down = turn.feed(y)
                guard dockStyle == "apple", down != ui.dockCollapsed else { return }
                ui.dockCollapsed = down
            }
        } else {
            content
        }
    }
}

extension View {
    func dockCollapsesOnScroll() -> some View { modifier(DockCollapseOnScroll()) }
}

/// One piece of the Apple Music dock while it shrinks: `c` runs 0 → 1 with the spring and each piece says how it looks
/// at any `c` (the lab's piecewise fades, which a plain SwiftUI animation between two states would flatten).
struct DockMorph: ViewModifier, Animatable {
    struct Look {
        var opacity: Double = 1
        var x: CGFloat = 0
        var y: CGFloat = 0
        var scaleX: CGFloat = 1
        var scaleY: CGFloat = 1
        var anchor: UnitPoint = .center
    }

    var c: CGFloat
    let look: (CGFloat) -> Look

    var animatableData: CGFloat {
        get { c }
        set { c = newValue }
    }

    func body(content: Content) -> some View {
        let _ = HitchWatch.shared.viewStep()
        let l = look(min(1, max(0, c)))
        content
            .scaleEffect(x: l.scaleX, y: l.scaleY, anchor: l.anchor)
            .offset(x: l.x, y: l.y)
            .opacity(l.opacity)
    }
}

/// A number moved by a spring, one step per screen refresh on its own 120 Hz refresh link. SwiftUI's own animation
/// clock worked out the dock's shrinking in 30 of every 58 refreshes on a 16 Pro Max (build 69's log): half the
/// screen's speed. A movement that should run at the screen's full speed is stepped here instead.
@MainActor
@Observable
final class StepSpring {
    private(set) var value: CGFloat

    private final class Ticker: NSObject {
        var onFrame: ((CFTimeInterval) -> Void)?
        @objc func tick(_ link: CADisplayLink) { onFrame?(link.timestamp) }
    }

    @ObservationIgnored private var link: CADisplayLink?
    @ObservationIgnored private let ticker = Ticker()
    @ObservationIgnored private var target: CGFloat = 0
    @ObservationIgnored private var raw: CGFloat
    @ObservationIgnored private var speed: CGFloat = 0
    @ObservationIgnored private var stiffness: CGFloat = 300
    @ObservationIgnored private var damping: CGFloat = 28
    @ObservationIgnored private var lastTick: CFTimeInterval = 0

    init(_ value: CGFloat = 0) {
        self.value = value
        raw = value
    }

    func glide(to target: CGFloat, stiffness: CGFloat, damping: CGFloat) {
        self.target = target
        self.stiffness = stiffness
        self.damping = damping
        lastTick = 0
        if link == nil {
            ticker.onFrame = { [weak self] time in MainActor.assumeIsolated { self?.tick(time) } }
            let made = CADisplayLink(target: ticker, selector: #selector(Ticker.tick(_:)))
            made.preferredFrameRateRange = CAFrameRateRange(minimum: 80, maximum: 120, preferred: 120)
            made.add(to: .main, forMode: .common)
            link = made
        }
        link?.isPaused = false
    }

    /// Where it is going (or resting). Reading it does not make a view follow every step.
    var goal: CGFloat { target }

    /// Goes straight to a value with no movement (a finger is holding it, or it is being placed for the first time).
    func jump(to value: CGFloat) {
        link?.isPaused = true
        target = value
        raw = value
        speed = 0
        if self.value != value { self.value = value }
    }

    private func tick(_ time: CFTimeInterval) {
        defer { lastTick = time }
        guard lastTick > 0 else { return }
        var left = min(time - lastTick, 1.0 / 30)
        while left > 0 {
            let h = min(left, 0.004)
            speed += (-stiffness * (raw - target) - damping * speed) * h
            raw += speed * h
            left -= h
        }
        if abs(raw - target) < 0.001, abs(speed) < 0.02 {
            raw = target
            speed = 0
            link?.isPaused = true
        }
        if raw != value { value = raw }
    }
}

/// Moves a view sideways by a stepped spring's value. Only this modifier is worked out again on every step, not the
/// view that holds it.
struct StepOffset: ViewModifier {
    let x: StepSpring
    var base: CGFloat = 0
    var y: CGFloat = 0

    func body(content: Content) -> some View {
        content.offset(x: base + x.value, y: y)
    }
}

/// One piece of the Apple Music dock as it shrinks or opens: reads how far the dock has shrunk (UIState.dockShrink)
/// and shapes itself by it, without the dock around it being worked out again.
struct DockShrink: ViewModifier {
    @Environment(UIState.self) private var ui
    let look: (CGFloat) -> DockMorph.Look

    func body(content: Content) -> some View {
        content.modifier(DockMorph(c: ui.dockShrink.value, look: look))
    }
}
