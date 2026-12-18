import SwiftUI
import ZYXCore

/// Lyrics in Edit song (18/12, Tyson; mock boards B2–B4). Two kinds, switched at the top:
/// Text — words only, shown as a page that does not move with the music.
/// Timed — a timeline like a video editor: the song's waveform with a fixed red now-line in the middle, each line a
/// block under it. Drag the timeline to move through the song, pinch to zoom. + adds a line where the red line is
/// (its words come from the Text side in order, when there are any). Tap a block to change its words, start and end.
/// A stretch of at least 3 s with no words shows as Music, and as ♪ dots in the player.
struct LyricsEditorView: View {
    let id: String
    @Binding var lyrics: SongEdits.EditLyrics?
    @Environment(PlayerEngine.self) private var engine
    @Environment(\.dot) private var dot
    @Environment(\.dismiss) private var dismiss
    @State private var timed = false
    @State private var text = ""
    @State private var lines: [SongEdits.Line] = []
    @State private var selected: UUID?
    @State private var peaks: [Float] = []
    /// Points per second on the timeline (pinch to change).
    @State private var scale: CGFloat = 18
    @State private var pinchFrom: CGFloat?
    /// While the timeline is dragged: the time under the red line.
    @State private var scrub: Double?
    @State private var dragFrom: Double?
    /// While a block's edge is dragged: the edge's time when the drag began.
    @State private var edgeFrom: Double?
    @FocusState private var typing: Bool
    @State private var loaded = false

    private var song: OfflineStore.Song? { OfflineStore.shared.song(id) }
    private var duration: Double { max(engine.current == id ? engine.duration : 0, song?.duration ?? 0, 1) }
    private var now: Double { scrub ?? (engine.current == id ? engine.liveTime() : 0) }
    private var moving: Bool { scrub == nil && engine.current == id && engine.isPlaying }
    private var textLines: [String] {
        text.split(whereSeparator: \.isNewline).map { $0.trimmingCharacters(in: .whitespaces) }.filter { !$0.isEmpty }
    }

    var body: some View {
        VStack(spacing: 14) {
            topBar
            modes
            if timed { timedBody } else { textBody }
        }
        .padding(.horizontal, 18)
        .background(dot.bg.ignoresSafeArea())
        // the keyboard covers the transport instead of pushing the page up under the status bar
        .ignoresSafeArea(.keyboard, edges: .bottom)
        .toolbar(.hidden, for: .navigationBar)
        .onAppear(perform: fill)
        .task { peaks = await Waveform.load(id) }
    }

    // MARK: Top

    private var topBar: some View {
        HStack {
            DotRoundButton(symbol: "chevron.left", label: "Back") { dismiss() }
            Spacer()
            Text("Lyrics").font(.dot(20, bold: true)).foregroundStyle(dot.text)
            Spacer()
            Button("Done") { keep(); dismiss() }
                .font(.dot(16, bold: true)).foregroundStyle(dot.bg)
                .padding(.horizontal, 18).frame(height: 44).background(Capsule().fill(dot.text))
                .buttonStyle(DotPressStyle())
        }
        .padding(.top, 8)
    }

    private var modes: some View {
        HStack(spacing: 4) {
            mode("Text", "words only", on: !timed) { timed = false }
            mode("Timed", "follows the song", on: timed) { timed = true; startSong() }
        }
        .padding(4)
        .background(DotRecessed(radius: 27))
    }

    private func mode(_ title: String, _ sub: String, on: Bool, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            VStack(spacing: 0) {
                Text(title).font(.dot(16, bold: true))
                Text(sub).font(.dot(11)).opacity(0.65)
            }
            .foregroundStyle(on ? dot.bg : dot.text)
            .frame(maxWidth: .infinity)
            .frame(height: 48)
            .background { if on { Capsule().fill(dot.text) } }
            .contentShape(Capsule())
        }
        .buttonStyle(.plain)
        .accessibilityAddTraits(on ? .isSelected : [])
    }

    // MARK: Text

    private var textBody: some View {
        VStack(alignment: .leading, spacing: 10) {
            TextEditor(text: $text)
                .font(.dot(18))
                .foregroundStyle(dot.text)
                .scrollContentBackground(.hidden)
                .padding(12)
                .background(DotRecessed(radius: 20))
                .overlay(alignment: .topLeading) {
                    if text.isEmpty {
                        Text("Type or paste the words, one line per sung line").font(.dot(17)).foregroundStyle(dot.text2)
                            .padding(18).allowsHitTesting(false)
                    }
                }
            HStack {
                Button {
                    if let pasted = UIPasteboard.general.string { text = text.isEmpty ? pasted : text + "\n" + pasted }
                } label: {
                    Label("Paste", systemImage: "doc.on.clipboard").font(.dot(15, bold: true)).foregroundStyle(dot.text)
                        .padding(.horizontal, 16).frame(height: 44).background(DotRaised(radius: 22))
                }
                .buttonStyle(DotPressStyle())
                Spacer()
                Text(textLines.count == 1 ? "1 line" : "\(textLines.count) lines").font(.dot(14)).foregroundStyle(dot.text2)
            }
            Text("Text lyrics show as a page in the player and don't move with the music. Switch to Timed to place each line in the song.")
                .font(.dot(13)).foregroundStyle(dot.text2)
                .padding(.bottom, 12)
        }
    }

    // MARK: Timed

    private var timedBody: some View {
        VStack(spacing: 12) {
            timeline
            Group {
                if let selected, lines.contains(where: { $0.id == selected }) {
                    inspector(selected)
                } else {
                    nowCard
                }
            }
            Spacer(minLength: 0)
            if selected == nil { addButton }
            transport.padding(.bottom, 12)
        }
    }

    /// The ruler, the waveform and the blocks, moving under a red line fixed in the middle.
    private var timeline: some View {
        // redrawn on every screen frame while the song plays, so it glides instead of stepping every half second
        TimelineView(.animation(minimumInterval: nil, paused: !moving)) { _ in
            timelineFrame
        }
        .frame(height: 140)
    }

    private var timelineFrame: some View {
        GeometryReader { g in
            let w = g.size.width
            let mid = w / 2
            let t0 = now - Double(mid / scale)
            let x: (Double) -> CGFloat = { CGFloat($0 - t0) * scale }
            ZStack(alignment: .topLeading) {
                ruler(t0: t0, width: w, x: x)
                waveform(t0: t0, width: w)
                    .frame(width: w, height: 64)
                    .background(DotRecessed(radius: 14))
                    .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
                    .offset(y: 22)
                blocks(t0: t0, width: w, x: x)
                    .offset(y: 94)
                Rectangle().fill(dot.red).frame(width: 2, height: 136).offset(x: mid - 1, y: 18)
                Text(Self.stamp(now)).font(.dot(11, bold: true)).foregroundStyle(.white)
                    .padding(.horizontal, 6).padding(.vertical, 1)
                    .background(RoundedRectangle(cornerRadius: 6).fill(dot.red))
                    .fixedSize()
                    .position(x: mid, y: 9)
            }
            .frame(width: w, height: 140, alignment: .topLeading)
            .coordinateSpace(.named("lyricTimeline"))
            .contentShape(Rectangle())
            .gesture(scrubbing)
            .simultaneousGesture(zooming)
        }
        .frame(height: 140)
        .accessibilityElement(children: .contain)
        .accessibilityLabel("Timeline at \(Self.stamp(now))")
    }

    private func ruler(t0: Double, width: CGFloat, x: @escaping (Double) -> CGFloat) -> some View {
        let step: Double = scale >= 30 ? 2 : (scale >= 10 ? 5 : 15)
        let first = (t0 / step).rounded(.up) * step
        let marks = stride(from: max(0, first), through: t0 + Double(width / scale), by: step).map { $0 }
        return ZStack(alignment: .topLeading) {
            ForEach(marks, id: \.self) { t in
                VStack(alignment: .leading, spacing: 2) {
                    Text(Core.clock(t)).font(.dot(11)).foregroundStyle(dot.text2).fixedSize()
                    Rectangle().fill(dot.text2.opacity(0.6)).frame(width: 1, height: 5)
                }
                .offset(x: x(t))
            }
        }
        .frame(width: width, height: 20, alignment: .topLeading)
        .clipped()
    }

    private func waveform(t0: Double, width: CGFloat) -> some View {
        let peaks = self.peaks
        let total = duration
        let nowX = width / 2
        let played = dot.text2
        let rest = dot.text2.opacity(0.35)
        let scale = self.scale
        return Canvas { context, size in
            guard !peaks.isEmpty else { return }
            let bar: CGFloat = 3, gap: CGFloat = 2
            var x: CGFloat = 0
            while x < size.width {
                let t = t0 + Double(x / scale)
                if t >= 0 && t <= total {
                    let k = min(peaks.count - 1, max(0, Int(t / total * Double(peaks.count))))
                    let h = max(3, CGFloat(peaks[k]) * (size.height - 10))
                    let rect = CGRect(x: x, y: (size.height - h) / 2, width: bar, height: h)
                    context.fill(Path(roundedRect: rect, cornerRadius: 1.5), with: .color(x < nowX ? played : rest))
                }
                x += bar + gap
            }
        }
    }

    /// One block per line, and a Music block where at least 3 s have no words.
    private func blocks(t0: Double, width: CGFloat, x: @escaping (Double) -> CGFloat) -> some View {
        let t1 = t0 + Double(width / scale)
        let sorted = lines.sorted { $0.start < $1.start }
        var gaps: [(Double, Double)] = []
        var last = 0.0
        for line in sorted {
            if line.start - last >= SongEdits.musicGap { gaps.append((last, line.start)) }
            last = max(last, line.end)
        }
        if !sorted.isEmpty, duration - last >= SongEdits.musicGap { gaps.append((last, duration)) }
        return ZStack(alignment: .topLeading) {
            ForEach(Array(gaps.enumerated()), id: \.offset) { _, gap in
                if gap.1 > t0, gap.0 < t1 {
                    musicBlock(width: max(0, x(gap.1) - x(gap.0) - 4)).offset(x: x(gap.0) + 2)
                }
            }
            ForEach(sorted) { line in
                if line.end > t0, line.start < t1 {
                    block(line, width: max(16, x(line.end) - x(line.start) - 3)).offset(x: x(line.start))
                }
            }
        }
        .frame(width: width, height: 40, alignment: .topLeading)
        .clipped()
    }

    private func musicBlock(width: CGFloat) -> some View {
        RoundedRectangle(cornerRadius: 10, style: .continuous)
            .strokeBorder(dot.text2.opacity(0.7), style: StrokeStyle(lineWidth: 1.5, dash: [5, 4]))
            .frame(width: width, height: 38)
            .overlay {
                if width > 60 {
                    Label("Music", systemImage: "music.note").font(.dot(12, bold: true)).foregroundStyle(dot.text2).lineLimit(1)
                }
            }
            .allowsHitTesting(false)
    }

    private func block(_ line: SongEdits.Line, width: CGFloat) -> some View {
        let on = line.id == selected
        return Text(line.text.isEmpty ? "Type the words…" : line.text)
            .font(.dot(13, bold: true))
            .foregroundStyle(on ? dot.bg : dot.text)
            .opacity(line.text.isEmpty ? 0.6 : 1)
            .lineLimit(1)
            .padding(.horizontal, 10)
            .frame(width: width, height: 38, alignment: .leading)
            .background {
                if on { RoundedRectangle(cornerRadius: 10, style: .continuous).fill(dot.text) } else { DotRaised(radius: 10) }
            }
            .overlay(alignment: .leading) { if on { edge(line, start: true) } }
            .overlay(alignment: .trailing) { if on { edge(line, start: false) } }
            .contentShape(Rectangle())
            .onTapGesture {
                selected = on ? nil : line.id
                typing = false
            }
            .accessibilityLabel(line.text.isEmpty ? "Empty line" : line.text)
            .accessibilityValue("\(Self.stamp(line.start)) to \(Self.stamp(line.end))")
    }

    /// The red handle on a chosen block's edge: drag it to move where the line starts or ends.
    private func edge(_ line: SongEdits.Line, start: Bool) -> some View {
        Capsule().fill(dot.red)
            .frame(width: 8, height: 30)
            .frame(width: 28, height: 38)
            .contentShape(Rectangle())
            .offset(x: start ? -10 : 10)
            // measured on the timeline: the handle moves with the edge, so its own space made the edge shake
            .highPriorityGesture(DragGesture(minimumDistance: 2, coordinateSpace: .named("lyricTimeline"))
                .onChanged { g in
                    guard let k = lines.firstIndex(where: { $0.id == line.id }) else { return }
                    if edgeFrom == nil { edgeFrom = start ? lines[k].start : lines[k].end }
                    let t = (edgeFrom ?? 0) + Double(g.translation.width / scale)
                    setEdge(k, start: start, to: t)
                }
                .onEnded { _ in edgeFrom = nil })
    }

    private var scrubbing: some Gesture {
        DragGesture(minimumDistance: 4)
            .onChanged { g in
                if dragFrom == nil { dragFrom = now }
                scrub = min(duration, max(0, (dragFrom ?? 0) - Double(g.translation.width / scale)))
            }
            .onEnded { _ in
                if let scrub { seek(scrub) }
                scrub = nil
                dragFrom = nil
            }
    }

    private var zooming: some Gesture {
        MagnifyGesture()
            .onChanged { g in
                if pinchFrom == nil { pinchFrom = scale }
                scale = min(90, max(5, (pinchFrom ?? 18) * g.magnification))
            }
            .onEnded { _ in pinchFrom = nil }
    }

    // MARK: Under the timeline

    /// Nothing chosen: what is under the red line.
    private var nowCard: some View {
        let line = lines.first { $0.start <= now && now < $0.end }
        return HStack(spacing: 12) {
            Image(systemName: line == nil ? "music.note" : "text.quote").font(.system(size: 16, weight: .semibold))
                .foregroundStyle(dot.text2)
                .frame(width: 44, height: 44).background(DotRecessed(radius: 22))
            VStack(alignment: .leading, spacing: 2) {
                if let line {
                    Text(line.text.isEmpty ? "Empty line" : line.text).font(.dot(17, bold: true)).foregroundStyle(dot.text).lineLimit(2)
                    Text("\(Self.stamp(line.start)) – \(Self.stamp(line.end)) · tap its block to edit").font(.dot(13)).foregroundStyle(dot.text2)
                } else if lines.isEmpty {
                    Text("No lines yet").font(.dot(17, bold: true)).foregroundStyle(dot.text)
                    Text(textLines.isEmpty ? "Play the song and press + where each line starts"
                                           : "Press + where each line starts: your text fills in, line by line")
                        .font(.dot(13)).foregroundStyle(dot.text2)
                } else {
                    Text("No words here").font(.dot(17, bold: true)).foregroundStyle(dot.text)
                    Text("Parts of 3 s or more with no words show ♪ in the player").font(.dot(13)).foregroundStyle(dot.text2)
                }
            }
            Spacer(minLength: 0)
        }
        .padding(14)
        .background(DotRaised(radius: 22))
    }

    private var addButton: some View {
        Button(action: addLine) {
            HStack(spacing: 8) {
                Image(systemName: "plus").font(.system(size: 18, weight: .bold))
                Text("Add a line at \(Self.stamp(now))").font(.dot(17, bold: true))
            }
            .foregroundStyle(dot.bg)
            .padding(.horizontal, 22)
            .frame(height: 56)
            .background(Capsule().fill(dot.text))
            .shadow(color: .black.opacity(0.18), radius: 10, y: 6)
        }
        .buttonStyle(DotPressStyle())
    }

    /// The chosen line. Looked up by its id on every use, so deleting it never reads past the end of the list.
    private func inspector(_ lineID: UUID) -> some View {
        let k = lines.firstIndex { $0.id == lineID } ?? 0
        let line = lines[k]
        let words = Binding<String>(
            get: { lines.first { $0.id == lineID }?.text ?? "" },
            set: { value in
                // Return ends the line (a line has no line breaks): the words are kept, the block closes
                let done = value.contains("\n")
                if let i = lines.firstIndex(where: { $0.id == lineID }) {
                    lines[i].text = value.replacingOccurrences(of: "\n", with: " ").trimmingCharacters(in: .newlines)
                }
                if done {
                    typing = false
                    selected = nil
                }
            })
        return VStack(alignment: .leading, spacing: 12) {
            HStack {
                Text("Line \(lineNumber(k))").font(.dot(13)).foregroundStyle(dot.text2)
                Spacer()
                Button("Delete") { deleteLine(lineID) }.font(.dot(14, bold: true)).foregroundStyle(dot.red)
                Button("Close") { selected = nil; typing = false }.font(.dot(14, bold: true)).foregroundStyle(dot.text)
                    .padding(.leading, 12)
            }
            TextField("Type the words", text: words, axis: .vertical)
                .font(.dot(19, bold: true))
                .foregroundStyle(dot.text)
                .lineLimit(1...6)
                .focused($typing)
                .submitLabel(.done)
                .padding(.horizontal, 12)
                .padding(.vertical, 12)
                .frame(minHeight: 48)
                .background(DotRecessed(radius: 16))
            HStack(spacing: 10) {
                stepper("Starts", value: line.start) { delta in move(lineID, start: true, by: delta) }
                stepper("Ends", value: line.end) { delta in move(lineID, start: false, by: delta) }
            }
            HStack(spacing: 8) {
                Button { if let i = lines.firstIndex(where: { $0.id == lineID }) { setEdge(i, start: true, to: now) } } label: {
                    Label("Start at \(Self.stamp(now))", systemImage: "flag").font(.dot(14, bold: true)).foregroundStyle(dot.bg)
                        .frame(maxWidth: .infinity).frame(height: 44).background(Capsule().fill(dot.text))
                }
                Button { seek(line.start); if !engine.isPlaying { engine.togglePlay() } } label: {
                    Label("Play line", systemImage: "play.fill").font(.dot(14, bold: true)).foregroundStyle(dot.text)
                        .frame(maxWidth: .infinity).frame(height: 44).background(DotRecessed(radius: 22))
                }
            }
            .buttonStyle(DotPressStyle())
        }
        .padding(14)
        .background(DotRaised(radius: 22))
    }

    private func stepper(_ label: String, value: Double, nudge: @escaping (Double) -> Void) -> some View {
        VStack(alignment: .leading, spacing: 6) {
            Text(label).font(.dot(12)).foregroundStyle(dot.text2)
            HStack(spacing: 4) {
                small("minus", label: "\(label) 0.1 s earlier") { nudge(-0.1) }
                Text(Self.stamp(value)).font(.dot(15, bold: true)).foregroundStyle(dot.text).monospacedDigit()
                    .frame(maxWidth: .infinity).frame(height: 40).background(DotRecessed(radius: 20))
                small("plus", label: "\(label) 0.1 s later") { nudge(0.1) }
            }
        }
    }

    private func small(_ symbol: String, label: String, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Image(systemName: symbol).font(.system(size: 13, weight: .bold)).foregroundStyle(dot.text)
                .frame(width: 34, height: 40).background(DotRecessed(radius: 20))
        }
        .buttonStyle(DotPressStyle())
        .accessibilityLabel(label)
    }

    private var transport: some View {
        HStack(spacing: 18) {
            round("gobackward.5", label: "Back 5 seconds") { seek(max(0, now - 5)) }
            Button {
                if engine.current != id { startSong() } else { engine.togglePlay() }
            } label: {
                Image(systemName: engine.current == id && engine.isPlaying ? "pause.fill" : "play.fill")
                    .font(.system(size: 24)).foregroundStyle(dot.bg)
                    .frame(width: 64, height: 64).background(Circle().fill(dot.text))
            }
            .buttonStyle(DotPressStyle())
            .accessibilityLabel(engine.isPlaying ? "Pause" : "Play")
            round("goforward.5", label: "Forward 5 seconds") { seek(min(duration, now + 5)) }
        }
        .frame(maxWidth: .infinity)
    }

    private func round(_ symbol: String, label: String, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Image(systemName: symbol).font(.system(size: 20, weight: .semibold)).foregroundStyle(dot.text)
                .frame(width: 52, height: 52).background(DotRaised(radius: 26))
        }
        .buttonStyle(DotPressStyle())
        .accessibilityLabel(label)
    }

    // MARK: Changes

    private func fill() {
        guard !loaded else { return }
        loaded = true
        if let lyrics {
            timed = lyrics.timed
            text = lyrics.text
            lines = lyrics.lines
        }
        if timed { startSong() }
    }

    /// Hands the lyrics back to Edit song (saved there with Save).
    private func keep() {
        let kept = SongEdits.EditLyrics(timed: timed, text: text, lines: lines)
        lyrics = lines.isEmpty && text.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty ? nil : SongEdits.tidy(kept)
        Log.add(.ui, "edit song: lyrics \(timed ? "timed, \(lines.count) lines" : "text, \(textLines.count) lines")")
    }

    /// The editor plays the song being edited.
    private func startSong() {
        guard engine.current != id else { return }
        engine.play([id])
    }

    private func seek(_ t: Double) {
        if engine.current != id { startSong() }
        engine.seek(to: t)
    }

    /// A new line at the red line, up to the next line (4 s at most). Its words: the next unused Text line.
    private func addLine() {
        let start = min(now, duration - 0.3)
        let next = lines.map(\.start).filter { $0 > start + 0.05 }.min() ?? duration
        let end = max(start + 0.3, min(next, start + 4))
        let words = lines.count < textLines.count ? textLines[lines.count] : ""
        let line = SongEdits.Line(start: start, end: end, text: words)
        lines.append(line)
        lines.sort { $0.start < $1.start }
        selected = line.id
        typing = words.isEmpty
        UIImpactFeedbackGenerator(style: .light).impactOccurred()
        Log.add(.ui, "edit song: line added at \(Self.stamp(start))\(words.isEmpty ? "" : " from the text")")
    }

    private func deleteLine(_ lineID: UUID) {
        selected = nil
        typing = false
        lines.removeAll { $0.id == lineID }
    }

    private func move(_ lineID: UUID, start: Bool, by delta: Double) {
        guard let i = lines.firstIndex(where: { $0.id == lineID }) else { return }
        setEdge(i, start: start, to: (start ? lines[i].start : lines[i].end) + delta)
    }

    /// Moves a line's start or end, kept inside the song, off its neighbours and at least 0.3 s long.
    private func setEdge(_ k: Int, start: Bool, to t: Double) {
        guard lines.indices.contains(k) else { return }
        let me = lines[k]
        let before = lines.filter { $0.id != me.id && $0.start < me.start }.map(\.end).max() ?? 0
        let after = lines.filter { $0.id != me.id && $0.start > me.start }.map(\.start).min() ?? duration
        if start {
            lines[k].start = min(max(t, before), me.end - 0.3)
        } else {
            lines[k].end = max(min(t, after), me.start + 0.3)
        }
    }

    private func lineNumber(_ k: Int) -> Int {
        let me = lines[k]
        return lines.filter { $0.start < me.start }.count + 1
    }

    /// 83.46 → "1:23.4"
    static func stamp(_ t: Double) -> String {
        let s = max(0, t)
        let m = Int(s) / 60
        let rest = s - Double(m * 60)
        return String(format: "%d:%04.1f", m, rest)
    }
}
