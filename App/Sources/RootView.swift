import SwiftUI
import ZYXCore

// M1 test screen: proves playback, background audio and the lock screen work. Not the real Home or Player.
struct RootView: View {
    @State private var engine = PlayerEngine()
    @State private var link = ""
    @State private var linkInvalid = false
    @State private var scrubbing: Double?
    @Environment(\.colorScheme) private var scheme

    private var ink: Color { scheme == .dark ? Color(white: 0.95) : Color(white: 0.08) }
    private var paper: Color { scheme == .dark ? Color(white: 0.04) : Color(red: 0.95, green: 0.95, blue: 0.94) }
    private var buildLabel: String {
        let info = Bundle.main.infoDictionary ?? [:]
        return "v\(info["CFBundleShortVersionString"] as? String ?? "?") (\(info["CFBundleVersion"] as? String ?? "?"))"
    }

    var body: some View {
        ZStack {
            paper.ignoresSafeArea()
            ScrollView {
                VStack(alignment: .leading, spacing: 20) {
                    header
                    nowPlaying
                    controls
                    fallbackRow
                    linkRow
                    queueList
                }
                .padding(.horizontal, 20)
                .padding(.vertical, 16)
            }
        }
        .foregroundStyle(ink)
        .onAppear { engine.loadTitles() }
    }

    private var header: some View {
        HStack(alignment: .firstTextBaseline) {
            HStack(alignment: .top, spacing: 4) {
                Text(Core.name).font(.custom(DotFont.bold, size: 34))
                Circle().fill(DotColor.red(scheme)).frame(width: 7, height: 7).padding(.top, 4)
            }
            Spacer()
            Text("M1 test · \(buildLabel)")
                .font(.system(.caption, design: .monospaced))
                .foregroundStyle(ink.opacity(0.45))
        }
    }

    private var currentInfo: TrackInfo? { engine.queue.current.flatMap { engine.info[$0] } }

    private var nowPlaying: some View {
        HStack(spacing: 14) {
            AsyncImage(url: currentInfo?.artwork) { image in
                image.resizable().scaledToFill()
            } placeholder: {
                ink.opacity(0.08)
            }
            .frame(width: 96, height: 96)
            .clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))

            VStack(alignment: .leading, spacing: 6) {
                Text(currentInfo?.title ?? engine.queue.current ?? "Nothing playing")
                    .font(.headline)
                    .lineLimit(2)
                Text(statusLine)
                    .font(.system(.footnote, design: .monospaced))
                    .foregroundStyle(engine.error == nil ? ink.opacity(0.55) : DotColor.red(scheme))
                    .lineLimit(3)
            }
            Spacer(minLength: 0)
        }
    }

    private var statusLine: String {
        if let error = engine.error { return "Couldn't play: \(error)" }
        if engine.isLoading && engine.viaServer == nil {
            return engine.serverFallback ? "Getting link (phone, then server)…" : "Getting link (phone only)…"
        }
        let from: String
        switch engine.viaServer {
        case true?: from = "Link from: server"
        case false?: from = "Link from: phone"
        case nil: return engine.queue.current == nil ? "Tap a song below" : ""
        }
        return [from, engine.isLoading ? "Starting sound…" : timingLine].compactMap { $0 }.joined(separator: "\n")
    }

    /// e.g. "link 4.2s · sound 0.9s", or "link ready · sound 0.6s" when it was fetched ahead.
    private var timingLine: String? {
        let t = engine.timing
        var parts: [String] = []
        if t.prefetched {
            parts.append("link ready")
        } else if let link = t.linkSeconds {
            parts.append("link " + String(format: "%.1fs", link))
        }
        if let sound = t.soundSeconds { parts.append("sound " + String(format: "%.1fs", sound)) }
        return parts.isEmpty ? nil : parts.joined(separator: " · ")
    }

    private var controls: some View {
        VStack(spacing: 6) {
            Slider(
                value: Binding(get: { scrubbing ?? engine.position }, set: { scrubbing = $0 }),
                in: 0...max(engine.duration, 1),
                onEditingChanged: { editing in
                    if !editing, let target = scrubbing {
                        engine.seek(to: target)
                        scrubbing = nil
                    }
                }
            )
            .tint(ink)
            .disabled(engine.duration == 0)

            HStack {
                Text(Core.clock(scrubbing ?? engine.position))
                Spacer()
                Text(Core.clock(engine.duration))
            }
            .font(.system(.caption, design: .monospaced))
            .foregroundStyle(ink.opacity(0.55))

            HStack(spacing: 44) {
                controlButton("backward.fill", label: "Previous") { engine.previous() }
                controlButton(engine.isPlaying ? "pause.fill" : "play.fill", label: engine.isPlaying ? "Pause" : "Play", size: 30) {
                    engine.togglePlay()
                }
                controlButton("forward.fill", label: "Next") { engine.next() }
                    .disabled(!engine.queue.hasNext)
                    .opacity(engine.queue.hasNext ? 1 : 0.3)
            }
            .padding(.top, 6)
        }
    }

    private func controlButton(_ symbol: String, label: String, size: CGFloat = 22, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Image(systemName: symbol)
                .font(.system(size: size))
                .frame(width: 56, height: 56)
                .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .accessibilityLabel(label)
    }

    private var fallbackRow: some View {
        Toggle(isOn: Binding(get: { engine.serverFallback }, set: { engine.setServerFallback($0) })) {
            VStack(alignment: .leading, spacing: 2) {
                Text("Server fallback")
                Text("If the phone can't get a link, ask YouTubeKit's server")
                    .font(.footnote)
                    .foregroundStyle(ink.opacity(0.55))
            }
        }
        .tint(DotColor.red(scheme))
    }

    private var linkRow: some View {
        VStack(alignment: .leading, spacing: 6) {
            HStack(spacing: 10) {
                TextField("Paste a YouTube link", text: $link)
                    .textInputAutocapitalization(.never)
                    .autocorrectionDisabled()
                    .submitLabel(.go)
                    .onSubmit(addLink)
                    .padding(.horizontal, 12)
                    .frame(height: 44)
                    .background(ink.opacity(0.06), in: RoundedRectangle(cornerRadius: 10, style: .continuous))
                Button("Add", action: addLink)
                    .frame(height: 44)
                    .disabled(link.trimmingCharacters(in: .whitespaces).isEmpty)
            }
            if linkInvalid {
                Text("That doesn't look like a YouTube video link")
                    .font(.footnote)
                    .foregroundStyle(DotColor.red(scheme))
            }
        }
    }

    private func addLink() {
        if engine.add(link) {
            link = ""
            linkInvalid = false
        } else {
            linkInvalid = true
        }
    }

    private var queueList: some View {
        VStack(alignment: .leading, spacing: 0) {
            ForEach(Array(engine.queue.ids.enumerated()), id: \.offset) { position, id in
                Button {
                    engine.play(at: position)
                } label: {
                    HStack(spacing: 10) {
                        Circle()
                            .fill(position == engine.queue.index ? DotColor.red(scheme) : .clear)
                            .frame(width: 6, height: 6)
                        Text(engine.info[id]?.title ?? id)
                            .lineLimit(1)
                        Spacer(minLength: 0)
                    }
                    .frame(height: 44)
                    .contentShape(Rectangle())
                }
                .buttonStyle(.plain)
                Divider().opacity(0.4)
            }
        }
    }
}

enum DotFont {
    // PostScript name inside ZyxDot-Bold.ttf
    static let bold = "ZyxDot-Bold"
}

enum DotColor {
    // Same red as DOT_RED in the React Native app (src/components/kit/DotMark.tsx)
    static func red(_ scheme: ColorScheme) -> Color {
        scheme == .dark
            ? Color(red: 0xFF / 255, green: 0x45 / 255, blue: 0x3A / 255)
            : Color(red: 0xD4 / 255, green: 0x2E / 255, blue: 0x24 / 255)
    }
}
