import SwiftUI
import ZYXCore

/// Full player: raised cover, title and like, a recessed seek track, raised round controls, download and queue.
/// Swipe down or the chevron closes it.
struct PlayerView: View {
    @Environment(PlayerEngine.self) private var engine
    @Environment(LibraryStore.self) private var store
    @Environment(DownloadManager.self) private var downloads
    @Environment(AppModel.self) private var model
    @Environment(\.dot) private var dot
    @Environment(\.dismiss) private var dismiss
    @State private var scrub: Double?
    @State private var showQueue = false
    @State private var showLyrics = false
    @State private var dragDown: CGFloat = 0

    var body: some View {
        let id = engine.current ?? ""
        let song = store.song(id)
        GeometryReader { geo in
            let coverSide = min(geo.size.width - 60, geo.size.height * 0.36)
            VStack(spacing: 16) {
                HStack {
                    DotRoundButton(symbol: "chevron.down", label: "Close") { dismiss() }
                    Spacer()
                    Text(sourceLabel).font(.dot(14)).foregroundStyle(dot.text2)
                    Spacer()
                    SongMenu(id: id) {
                        Image(systemName: "ellipsis")
                            .font(.system(size: 17, weight: .semibold))
                            .foregroundStyle(dot.text)
                            .frame(width: 44, height: 44)
                            .background(DotRaised(radius: 22))
                    }
                }

                Spacer(minLength: 0)

                CoverImage(id: id, radius: 22)
                    .frame(width: coverSide, height: coverSide)
                    .padding(6)
                    .background(DotRaised(radius: 28))

                Spacer(minLength: 0)

                HStack(alignment: .top, spacing: 12) {
                    VStack(alignment: .leading, spacing: 4) {
                        Text(song.title ?? "Loading…")
                            .font(.dot(26, bold: true))
                            .foregroundStyle(dot.text)
                            .lineLimit(2)
                        if let artist = song.artist {
                            Text(artist).font(.dot(17)).foregroundStyle(dot.text2).lineLimit(1)
                        }
                        if let error = engine.error {
                            Text("Couldn't play: \(error)").font(.dot(14)).foregroundStyle(dot.red).lineLimit(2)
                        } else if let timing = timingLine {
                            Text(timing).font(.dot(14)).foregroundStyle(dot.text2)
                        }
                    }
                    Spacer(minLength: 0)
                    DotRoundButton(symbol: song.isLiked ? "heart.fill" : "heart",
                                   label: song.isLiked ? "Remove from Liked" : "Like") {
                        _ = store.update { $0.toggleLike(id) }
                    }
                }

                seekBar

                HStack(spacing: 0) {
                    DotRoundButton(symbol: "backward.fill", label: "Previous", size: 56, iconSize: 20) { engine.previous() }
                    Spacer()
                    DotRoundButton(symbol: engine.isPlaying ? "pause.fill" : "play.fill",
                                   label: engine.isPlaying ? "Pause" : "Play", size: 76, iconSize: 30) { engine.togglePlay() }
                    Spacer()
                    DotRoundButton(symbol: "forward.fill", label: "Next", size: 56, iconSize: 20) { engine.next() }
                        .disabled(!engine.queue.hasNext)
                        .opacity(engine.queue.hasNext ? 1 : 0.4)
                }
                .padding(.horizontal, 12)

                HStack(spacing: 10) {
                    downloadButton(id: id, song: song)
                    Spacer(minLength: 0)
                    DotPillButton(title: "Lyrics", symbol: "quote.bubble") { showLyrics = true }
                    DotPillButton(title: "Queue", symbol: "list.bullet") { showQueue = true }
                }
            }
            .padding(.horizontal, 24)
            .padding(.top, 8)
            .padding(.bottom, 16)
        }
        .background(dot.bg.ignoresSafeArea())
        .offset(y: dragDown)
        .gesture(
            DragGesture(minimumDistance: 20)
                .onChanged { value in dragDown = max(0, value.translation.height) }
                .onEnded { value in
                    if value.translation.height > 140 || value.predictedEndTranslation.height > 400 {
                        dismiss()
                    } else {
                        withAnimation(.spring(duration: 0.3, bounce: 0)) { dragDown = 0 }
                    }
                }
        )
        .sheet(isPresented: $showLyrics) {
            LyricsSheet()
                .zyx(model)
                .presentationDetents([.large])
        }
        .sheet(isPresented: $showQueue) {
            QueueSheet()
                .zyx(model)
                .presentationDetents([.medium, .large])
        }
    }

    private var sourceLabel: String {
        switch engine.source {
        case .downloaded?: return "Playing from downloads"
        case .server?: return "Link from server"
        case .phone?: return "Link from phone"
        case nil: return engine.isLoading ? "Loading…" : ""
        }
    }

    private var timingLine: String? {
        let t = engine.timing
        if engine.isLoading { return "Starting…" }
        var parts: [String] = []
        if t.prefetched { parts.append(engine.source == .downloaded ? "offline" : "link ready") }
        else if let link = t.linkSeconds { parts.append("link " + String(format: "%.1fs", link)) }
        if let sound = t.soundSeconds { parts.append("sound " + String(format: "%.1fs", sound)) }
        return parts.isEmpty ? nil : parts.joined(separator: " · ")
    }

    /// Recessed track, ink fill, raised knob. Drag anywhere on it.
    private var seekBar: some View {
        let total = max(engine.duration, 1)
        let shown = scrub ?? engine.position
        return VStack(spacing: 8) {
            GeometryReader { geo in
                let fraction = min(max(shown / total, 0), 1)
                ZStack(alignment: .leading) {
                    DotRecessed(radius: 6).frame(height: 12)
                    Capsule().fill(dot.text).frame(width: max(12, geo.size.width * fraction), height: 6).padding(.horizontal, 3)
                    Circle()
                        .fill(dot.up)
                        .frame(width: 24, height: 24)
                        .background(DotRaised(radius: 12))
                        .offset(x: (geo.size.width - 24) * fraction)
                }
                .frame(height: 28)
                .contentShape(Rectangle())
                .gesture(
                    DragGesture(minimumDistance: 0)
                        .onChanged { value in
                            guard engine.duration > 0 else { return }
                            scrub = min(max(value.location.x / geo.size.width, 0), 1) * total
                        }
                        .onEnded { _ in
                            if let target = scrub { engine.seek(to: target) }
                            scrub = nil
                        }
                )
            }
            .frame(height: 28)
            HStack {
                Text(Core.clock(shown))
                Spacer()
                Text(Core.clock(engine.duration))
            }
            .font(.dot(14))
            .foregroundStyle(dot.text2)
        }
        .accessibilityElement()
        .accessibilityLabel("Position")
        .accessibilityValue("\(Core.clock(shown)) of \(Core.clock(engine.duration))")
    }

    @ViewBuilder
    private func downloadButton(id: String, song: Song) -> some View {
        if let progress = downloads.progress[id] {
            DotPillButton(title: "\(Int(progress * 100))%", symbol: "xmark") { downloads.cancel(id) }
        } else if song.isDownloaded {
            DotPillButton(title: "Downloaded", symbol: "checkmark") { downloads.remove(id) }
        } else {
            DotPillButton(title: "Download", symbol: "arrow.down") { downloads.download(id) }
        }
    }
}

/// What plays next. Tap a song to jump to it.
struct QueueSheet: View {
    @Environment(PlayerEngine.self) private var engine
    @Environment(\.dot) private var dot

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
                Text("Queue").font(.dot(26, bold: true)).foregroundStyle(dot.text).padding(.top, 20)
                LazyVStack(spacing: 0) {
                    ForEach(Array(engine.queue.ids.enumerated()), id: \.offset) { index, id in
                        SongRow(id: id) { engine.play(at: index) }
                            .opacity(index < (engine.queue.index ?? 0) ? 0.45 : 1)
                    }
                }
            }
            .padding(.horizontal, 20)
            .padding(.bottom, 30)
        }
        .background(dot.bg.ignoresSafeArea())
    }
}
