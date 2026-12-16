import SwiftUI

/// Audio mode, opened by the headphones pill of the player (Lab's AudioModeSheet, in Dot): a stack floating at the
/// bottom of the screen over a dimmed player.
///  - grab handle and the Audio mode pill, which names what is changed from the original sound
///  - 8D tile with a switch, Sleep timer tile with a chip that opens a small list of times
///  - Speed tile with a slider of four stops
/// Opening, the pieces rise one after another. Dragging the handle or the pill down, each piece follows the finger a
/// little more than the one above it; let go past 180 pt (or flick) and it closes.
struct AudioModePopup: View {
    let insets: EdgeInsets
    /// 0 = away, 1 = open. Stepped by the player on the app's own 120 Hz steps.
    let open: StepSpring
    let close: () -> Void

    @Environment(PlayerEngine.self) private var engine
    @Environment(\.dot) private var dot
    @State private var pull = StepSpring()
    @State private var sleepOpen = false
    @State private var askCustom = false
    @State private var customText = ""

    private static let presets = [15, 30, 45, 60]

    var body: some View {
        ZStack(alignment: .bottom) {
            Color.black
                .modifier(AudioScrim(open: open, pull: pull))
                .contentShape(Rectangle())
                .onTapGesture { if sleepOpen { sleepOpen = false } else { close() } }
                .accessibilityLabel("Close")
            VStack(spacing: 10) {
                VStack(spacing: 10) {
                    Capsule().fill(Color.white.opacity(0.8)).frame(width: 40, height: 5)
                        .frame(height: 16)
                        .frame(maxWidth: .infinity)
                        .modifier(AudioPiece(open: open, pull: pull, index: 0))
                    pill.modifier(AudioPiece(open: open, pull: pull, index: 1))
                }
                .contentShape(Rectangle())
                .gesture(drag)
                HStack(alignment: .top, spacing: 10) {
                    spinTile.modifier(AudioPiece(open: open, pull: pull, index: 2))
                    sleepTile.modifier(AudioPiece(open: open, pull: pull, index: 3))
                }
                .zIndex(sleepOpen ? 5 : 1)
                speedTile.modifier(AudioPiece(open: open, pull: pull, index: 4))
            }
            .padding(.horizontal, 14)
            .padding(.bottom, insets.bottom + 16)
        }
        .alert("Sleep timer (minutes)", isPresented: $askCustom) {
            TextField("1–600", text: $customText).keyboardType(.numberPad)
            Button("Set") {
                if let n = Int(customText.trimmingCharacters(in: .whitespaces)), (1...600).contains(n) {
                    engine.startSleep(minutes: n)
                }
            }
            Button("Cancel", role: .cancel) {}
        }
    }

    private var drag: some Gesture {
        DragGesture(minimumDistance: 8, coordinateSpace: .global)
            .onChanged { g in
                let dy = g.translation.height
                pull.jump(to: dy > 0 ? dy : dy * 0.2)   // pulled up: resists
            }
            .onEnded { g in
                if g.translation.height > 180 || g.velocity.height > 900 {
                    close()
                } else {
                    pull.glide(to: 0, stiffness: 250, damping: 25)
                }
            }
    }

    // MARK: Pieces

    private var pill: some View {
        HStack(spacing: 12) {
            Image(systemName: "headphones").font(.system(size: 20, weight: .medium))
                .foregroundStyle(dot.text)
                .frame(width: 50, height: 50)
                .background(DotRecessed(radius: 25))
            VStack(alignment: .leading, spacing: 1) {
                Text("Audio mode").font(.dot(20, bold: true)).foregroundStyle(dot.text)
                Text(summary).font(.dot(15)).foregroundStyle(dot.text2).lineLimit(1)
            }
            Spacer(minLength: 0)
            RoutePicker(tint: UIColor(dot.text)).frame(width: 44, height: 44)
                .accessibilityLabel("Audio output")
        }
        .padding(.leading, 8)
        .padding(.trailing, 10)
        .frame(height: 66)
        .floating(33)
    }

    /// Only what is changed from the original sound.
    private var summary: String {
        var parts: [String] = []
        if engine.spinOn { parts.append("8D on") }
        if engine.speed != .normal { parts.append(engine.speed.label) }
        return parts.isEmpty ? "Original sound" : parts.joined(separator: " · ")
    }

    private var spinTile: some View {
        let on = engine.spinOn
        return Button {
            UISelectionFeedbackGenerator().selectionChanged()
            engine.setSpin(!on)
        } label: {
            tile(on: on, symbol: "dot.radiowaves.left.and.right", title: "8D audio",
                 sub: on ? "On · sound moves around you" : "Off") {
                ZStack(alignment: .leading) {
                    DotRecessed(radius: 14)
                    Circle().fill(dot.up)
                        .shadow(color: .black.opacity(dot.dark ? 0.6 : 0.2), radius: 2, x: 0, y: 1)
                        .overlay { Circle().fill(dot.red).frame(width: 7, height: 7).opacity(on ? 1 : 0) }
                        .frame(width: 22, height: 22)
                        .offset(x: on ? 29 : 3)
                        .animation(.spring(duration: 0.25, bounce: 0.2), value: on)
                }
                .frame(width: 54, height: 28)
            }
        }
        .buttonStyle(DotPressStyle())
        .accessibilityLabel("8D audio")
        .accessibilityAddTraits(on ? .isSelected : [])
    }

    private var sleepTile: some View {
        let timer = engine.sleepTimer
        let on = timer != .off
        return Button { sleepOpen.toggle() } label: {
            TimelineView(.periodic(from: .now, by: 30)) { context in
                tile(on: on, symbol: on ? "moon.fill" : "moon", title: "Sleep timer", sub: sleepSub(timer, now: context.date)) {
                    HStack(spacing: 5) {
                        if on { Circle().fill(dot.red).frame(width: 6, height: 6) }
                        Text(sleepShort(timer)).font(.dot(15, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                        Image(systemName: sleepOpen ? "chevron.up" : "chevron.down").font(.system(size: 9, weight: .bold))
                            .foregroundStyle(dot.text)
                    }
                    .padding(.horizontal, 10)
                    .frame(height: 28)
                    .background(DotRecessed(radius: 14))
                }
            }
        }
        .buttonStyle(DotPressStyle())
        .accessibilityLabel("Sleep timer")
        .overlay(alignment: .top) {
            if sleepOpen {
                // the list sits just above the tile
                sleepMenu.alignmentGuide(.top) { $0[.bottom] + 8 }
            }
        }
    }

    private var speedTile: some View {
        let stops = PlaybackSpeed.allCases
        let index = stops.firstIndex(of: engine.speed) ?? 1
        return VStack(alignment: .leading, spacing: 12) {
            HStack(spacing: 12) {
                well("speedometer")
                VStack(alignment: .leading, spacing: 0) {
                    Text("Speed").font(.dot(21, bold: true)).foregroundStyle(dot.text)
                    Text(engine.speed.label).font(.dot(16)).foregroundStyle(dot.text2)
                }
            }
            DetentSlider(count: stops.count, index: index) { i in
                guard stops[i] != engine.speed else { return }
                UISelectionFeedbackGenerator().selectionChanged()
                engine.setSpeed(stops[i])
            }
            .frame(height: 30)
            GeometryReader { g in
                ForEach(Array(stops.enumerated()), id: \.offset) { i, stop in
                    let last = stops.count - 1
                    let x = 15 + CGFloat(i) * (g.size.width - 30) / CGFloat(max(1, last))
                    Text(stop.label).font(.dot(15, bold: true)).foregroundStyle(dot.text)
                        .opacity(i == index ? 1 : 0.6)
                        .lineLimit(1)
                        .frame(width: 80, alignment: i == 0 ? .leading : i == last ? .trailing : .center)
                        .position(x: i == 0 ? 40 : i == last ? g.size.width - 40 : x, y: 9)
                }
            }
            .frame(height: 18)
        }
        .padding(14)
        .floating(28)
    }

    private func well(_ symbol: String) -> some View {
        Image(systemName: symbol).font(.system(size: 18, weight: .medium))
            .foregroundStyle(dot.text)
            .frame(width: 40, height: 40)
            .background(DotRecessed(radius: 20))
    }

    /// A raised tile: icon well and a control on top, title and one line under it. On: one step darker (light) or
    /// lighter (dark), as in the Lab's Dot look.
    private func tile<Top: View>(on: Bool, symbol: String, title: String, sub: String, @ViewBuilder top: () -> Top) -> some View {
        VStack(alignment: .leading, spacing: 0) {
            HStack(alignment: .top) {
                well(symbol)
                Spacer(minLength: 0)
                top()
            }
            Spacer(minLength: 0)
            Text(title).font(.dot(21, bold: true)).foregroundStyle(dot.text)
            Text(sub).font(.dot(16)).foregroundStyle(dot.text2).lineLimit(1).minimumScaleFactor(0.7)
        }
        .padding(14)
        .frame(maxWidth: .infinity, alignment: .leading)
        .frame(height: 132)
        .background {
            ZStack {
                DotRaised(radius: 28, floating: true)
                if on {
                    RoundedRectangle(cornerRadius: 28, style: .continuous)
                        .fill(dot.glass ? Color.white.opacity(dot.dark ? 0.18 : 0.5)
                                        : (dot.dark ? Color(white: 0.17) : Color(white: 0.89)))
                }
            }
        }
        .environment(\.insideFloatingGlass, true)
        .contentShape(RoundedRectangle(cornerRadius: 28, style: .continuous))
    }

    // MARK: Sleep timer

    private enum SleepPick {
        case off, minutes(Int), end, custom
    }

    private struct SleepOption {
        let label: String
        let pick: SleepPick
        let on: Bool
    }

    private var sleepOptions: [SleepOption] {
        let timer = engine.sleepTimer
        var chosen: Int?
        if case .at(_, let minutes) = timer { chosen = minutes }
        var out = [SleepOption(label: "Off", pick: .off, on: timer == .off)]
        for n in Self.presets {
            out.append(SleepOption(label: n == 60 ? "1 hour" : "\(n) min", pick: .minutes(n), on: chosen == n))
        }
        out.append(SleepOption(label: "This song", pick: .end, on: timer == .endOfTrack))
        out.append(SleepOption(label: "Custom…", pick: .custom, on: chosen.map { !Self.presets.contains($0) } ?? false))
        return out
    }

    private var sleepMenu: some View {
        VStack(spacing: 2) {
            ForEach(Array(sleepOptions.enumerated()), id: \.offset) { _, option in
                Button { pick(option.pick) } label: {
                    HStack {
                        Text(option.label).font(.dot(18, bold: true)).foregroundStyle(dot.text)
                        Spacer(minLength: 8)
                        Image(systemName: "checkmark").font(.system(size: 13, weight: .bold)).foregroundStyle(dot.text)
                            .opacity(option.on ? 1 : 0)
                    }
                    .padding(.horizontal, 12)
                    .frame(height: 40)
                    .background(DotRecessed(radius: 13).opacity(option.on ? 1 : 0))
                    .contentShape(Rectangle())
                }
                .buttonStyle(.plain)
                .accessibilityAddTraits(option.on ? .isSelected : [])
            }
        }
        .padding(6)
        .frame(width: 170)
        .floating(19)
    }

    private func pick(_ choice: SleepPick) {
        UISelectionFeedbackGenerator().selectionChanged()
        sleepOpen = false
        switch choice {
        case .off: engine.cancelSleep()
        case .minutes(let n): engine.startSleep(minutes: n)
        case .end: engine.sleepAtEndOfTrack()
        case .custom:
            customText = ""
            askCustom = true
        }
    }

    private func sleepShort(_ timer: SleepTimer) -> String {
        switch timer {
        case .off: return "Off"
        case .endOfTrack: return "This song"
        case .at(_, let minutes): return minutes == 60 ? "1 hour" : "\(minutes) min"
        }
    }

    private func sleepSub(_ timer: SleepTimer, now: Date) -> String {
        switch timer {
        case .off: return "Off"
        case .endOfTrack: return "Stops when this song ends"
        case .at(let end, _): return "\(max(1, Int((end.timeIntervalSince(now) / 60).rounded(.up))))′ left"
        }
    }
}

/// A slider with a few fixed stops: a pressed-in groove, filled up to a raised knob. Tap or drag picks the nearest stop.
private struct DetentSlider: View {
    let count: Int
    let index: Int
    let onSelect: (Int) -> Void
    @Environment(\.dot) private var dot

    var body: some View {
        GeometryReader { g in
            let r: CGFloat = 15
            let span = max(1, g.size.width - r * 2)
            let steps = CGFloat(max(1, count - 1))
            let x = r + span * CGFloat(index) / steps
            let mid = g.size.height / 2
            ZStack(alignment: .leading) {
                DotRecessed(radius: 9).frame(height: 18)
                Capsule().fill(dot.text).frame(width: max(10, x - 4), height: 10).padding(.leading, 4)
                    .animation(.spring(duration: 0.28, bounce: 0.2), value: index)
                ForEach(0..<count, id: \.self) { i in
                    Circle().fill(i <= index ? dot.bg : dot.text2).frame(width: 4, height: 4)
                        .position(x: r + span * CGFloat(i) / steps, y: mid)
                }
                Circle().fill(dot.up)
                    .shadow(color: .black.opacity(dot.dark ? 0.7 : 0.22), radius: 3, x: 0, y: 2)
                    .frame(width: r * 2, height: r * 2)
                    .position(x: x, y: mid)
                    .animation(.spring(duration: 0.28, bounce: 0.2), value: index)
            }
            .frame(width: g.size.width, height: g.size.height)
            .contentShape(Rectangle())
            .gesture(DragGesture(minimumDistance: 0).onChanged { v in
                let i = Int(((v.location.x - r) / span * steps).rounded())
                onSelect(min(count - 1, max(0, i)))
            })
        }
        .accessibilityElement()
        .accessibilityLabel("Speed")
        .accessibilityAdjustableAction { direction in
            onSelect(min(count - 1, max(0, index + (direction == .increment ? 1 : -1))))
        }
    }
}

/// One piece of the Audio mode stack: rises in a little after the piece above it, and follows a pull down a little
/// more than the piece above it. Reads the springs itself, so the piece inside is not worked out again on every step.
private struct AudioPiece: ViewModifier {
    let open: StepSpring
    let pull: StepSpring
    let index: Int

    func body(content: Content) -> some View {
        let t = min(1, max(0, open.value))
        let e = min(1, max(0, (t - CGFloat(index) * 0.06) / 0.76))
        content
            .offset(y: (1 - e) * 460 + pull.value * (1 + 0.12 * CGFloat(index)))
            .opacity(Double(min(1, e * 3)))
    }
}

/// The dimming behind the stack: comes with it and thins out as the stack is pulled down.
private struct AudioScrim: ViewModifier {
    let open: StepSpring
    let pull: StepSpring

    func body(content: Content) -> some View {
        content.opacity(0.35 * Double(min(1, max(0, open.value))) * Double(max(0, 1 - pull.value / 500)))
    }
}
