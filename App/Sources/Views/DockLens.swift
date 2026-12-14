import SwiftUI
import UIKit

/// Springs of the Lab dock (src/components/AppleDock.tsx: SNAP, LENS, SQUISH and the drag stretch).
enum DockSpring {
    static let snap = Animation.interpolatingSpring(mass: 1, stiffness: 420, damping: 32)
    static let lens = Animation.interpolatingSpring(mass: 1, stiffness: 600, damping: 38)
    static let squish = Animation.interpolatingSpring(mass: 1, stiffness: 600, damping: 28)
    static let stretch = Animation.interpolatingSpring(mass: 1, stiffness: 420, damping: 18)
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
