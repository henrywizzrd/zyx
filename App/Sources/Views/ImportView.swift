import SwiftUI
import ZYXCore

/// Opens the import page from any navigation stack that has musicDestinations().
enum ImportRoute: Hashable { case playlist }

/// Import a playlist (lab: src/screens/ImportScreen.tsx): paste a public Spotify or YouTube Music playlist / album link
/// and ZYX builds a new playlist in the same order. Spotify songs are matched to the closest song in ZYX's catalogue;
/// the ones it can't find are listed so they can be looked for by hand. Opened from Library (New playlist) and Settings.
struct ImportView: View {
    @Environment(LibraryStore.self) private var store
    @Environment(\.dot) private var dot
    @State private var link = ""
    @State private var step: Step = .idle
    @State private var job: Task<Void, Never>?

    typealias PI = PlaylistImport

    enum Step {
        case idle
        case reading
        case matching(name: String, done: Int, found: Int, total: Int)
        case done(Result)
        case failed(String)
    }

    struct Result {
        let name: String
        let playlist: UUID
        let added: Int
        let total: Int
        let repeats: [(from: PI.Track, sameAs: String)]
        let missing: [PI.Track]
        let cut: PI.Cut?
        let shared: Int?   // Spotify shared fewer songs than the playlist has
    }

    private var busy: Bool {
        switch step {
        case .reading, .matching: true
        default: false
        }
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 18) {
                DotHeader(title: "Import a playlist", showsBack: true)
                Text("Paste a link to a public playlist or album from Spotify or YouTube Music. ZYX builds a new playlist in the same order (Spotify songs are matched to the closest song in ZYX's catalogue).")
                    .font(.dot(16)).foregroundStyle(dot.text).fixedSize(horizontal: false, vertical: true)

                VStack(alignment: .leading, spacing: 12) {
                    Text("Spotify or YouTube Music link").font(.dot(15, bold: true)).foregroundStyle(dot.text2)
                    TextField("https://…", text: $link)
                        .font(.dot(17)).foregroundStyle(dot.text)
                        .textInputAutocapitalization(.never)
                        .autocorrectionDisabled()
                        .keyboardType(.URL)
                        .submitLabel(.go)
                        .onSubmit(start)
                        .disabled(busy)
                        .padding(.horizontal, 14)
                        .frame(height: 48)
                        .background(DotRecessed(radius: 16))
                    Button(action: start) {
                        HStack(spacing: 8) {
                            if busy { ProgressView().tint(dot.bg) } else { Image(systemName: "square.and.arrow.down").font(.system(size: 16, weight: .semibold)) }
                            Text("Import playlist").font(.dot(18, bold: true))
                        }
                        .foregroundStyle(dot.bg)
                        .frame(maxWidth: .infinity, minHeight: 48)
                        .background(RoundedRectangle(cornerRadius: 16, style: .continuous).fill(dot.text))
                        .opacity(busy || link.trimmingCharacters(in: .whitespaces).isEmpty ? 0.5 : 1)
                    }
                    .buttonStyle(DotPressStyle())
                    .disabled(busy || link.trimmingCharacters(in: .whitespaces).isEmpty)
                }
                .padding(16)
                .background(DotRaised(radius: 20))

                stepView
            }
            .padding(.horizontal, 20)
            .padding(.bottom, dockClearance)
        }
        .scrollIndicators(.hidden)
        .scrollDismissesKeyboard(.interactively)
        .background(dot.bg)
        .toolbar(.hidden, for: .navigationBar)
        .onDisappear { job?.cancel() }
    }

    @ViewBuilder private var stepView: some View {
        switch step {
        case .idle:
            EmptyView()
        case .reading:
            Text("Reading the playlist…").font(.dot(16)).foregroundStyle(dot.text2)
        case .failed(let message):
            Text(message).font(.dot(16)).foregroundStyle(dot.red).fixedSize(horizontal: false, vertical: true)
        case let .matching(name, done, found, total):
            VStack(alignment: .leading, spacing: 8) {
                Text(name).font(.dot(19, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                Text("Looked up \(done)/\(total) songs · \(found) matched").font(.dot(15)).foregroundStyle(dot.text2)
                GeometryReader { g in
                    ZStack(alignment: .leading) {
                        DotRecessed(radius: 5)
                        Capsule().fill(dot.red).frame(width: max(6, (g.size.width - 4) * CGFloat(done) / CGFloat(max(1, total)))).padding(2)
                    }
                }
                .frame(height: 10)
            }
        case .done(let r):
            VStack(alignment: .leading, spacing: 14) {
                group("Done") {
                    NavigationLink(value: r.playlist) {
                        row(r.name, hint: "Imported \(r.added)/\(r.total) songs · tap to open", chevron: true)
                    }
                    .buttonStyle(DotPressStyle())
                    row("\(r.added - r.repeats.count) new songs")
                    row("\(r.repeats.count) repeats (kept in the playlist)")
                    row("\(r.missing.count) not found")
                    if let cut = r.cut {
                        if let wait = cut.waitSeconds, wait > 0 {
                            row("Spotify only let ZYX read the first \(cut.at) songs right now. Try again in about \(max(1, Int((Double(wait) / 3600).rounded()))) hours.")
                        } else {
                            row("Spotify only let ZYX read the first \(cut.at) songs right now. Try again later.")
                        }
                    } else if let shared = r.shared {
                        row("Spotify only shared \(shared)/\(r.total) songs of this playlist")
                    }
                }
                if !r.repeats.isEmpty {
                    group("Repeats (\(r.repeats.count))") {
                        ForEach(Array(r.repeats.enumerated()), id: \.offset) { _, item in
                            row(item.from.title, hint: "Same song as \"\(item.sameAs)\"")
                        }
                    }
                }
                if !r.missing.isEmpty {
                    group("Not found (\(r.missing.count))") {
                        ForEach(Array(r.missing.enumerated()), id: \.offset) { _, track in
                            row(track.title, hint: track.artists.joined(separator: ", "))
                        }
                    }
                }
            }
        }
    }

    private func group<Content: View>(_ title: String, @ViewBuilder _ content: () -> Content) -> some View {
        VStack(alignment: .leading, spacing: 8) {
            Text(title).font(.dot(15, bold: true)).foregroundStyle(dot.text2)
            VStack(alignment: .leading, spacing: 10) { content() }
                .padding(14)
                .frame(maxWidth: .infinity, alignment: .leading)
                .background(DotRecessed(radius: 18))
        }
    }

    private func row(_ title: String, hint: String? = nil, chevron: Bool = false) -> some View {
        HStack(spacing: 8) {
            VStack(alignment: .leading, spacing: 2) {
                Text(title).font(.dot(16, bold: hint != nil)).foregroundStyle(dot.text).fixedSize(horizontal: false, vertical: true)
                if let hint, !hint.isEmpty { Text(hint).font(.dot(14)).foregroundStyle(dot.text2) }
            }
            Spacer(minLength: 0)
            if chevron { Image(systemName: "chevron.right").font(.system(size: 14, weight: .semibold)).foregroundStyle(dot.text2) }
        }
        .contentShape(Rectangle())
    }

    // MARK: Work

    private func start() {
        let text = link.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !busy, !text.isEmpty else { return }
        UIApplication.shared.sendAction(#selector(UIResponder.resignFirstResponder), to: nil, from: nil, for: nil)
        step = .reading
        Log.add(.data, "import: start \(PI.youTubeList(text) != nil ? "YouTube" : "Spotify") link \(text.prefix(80))")
        job = Task { @MainActor in
            if let ref = PI.youTubeList(text) {
                await importYouTube(ref)
            } else {
                await importSpotify(text)
            }
        }
    }

    /// YouTube Music: the songs are already in ZYX's catalogue, so no matching: copy them in order (up to 1000).
    private func importYouTube(_ ref: PI.Ref) async {
        guard let list = try? await PlaylistImporter.youTube(ref) else {
            Log.add(.error, "import: the link could not be read")
            step = .failed(Self.badLink)
            return
        }
        guard !Task.isCancelled else { return }
        guard !list.songs.isEmpty else { step = .failed("This playlist has no songs."); return }
        let id = save(name: list.title, songs: list.songs.map { Optional($0) })
        Log.add(.data, "import: YouTube \(ref.kind.rawValue) \"\(list.title)\" added \(list.songs.count) songs")
        step = .done(Result(name: list.title, playlist: id, added: list.songs.count, total: list.songs.count,
                            repeats: [], missing: [], cut: nil, shared: nil))
    }

    private func importSpotify(_ text: String) async {
        guard let list = await PlaylistImporter.spotifyList(text) else {
            Log.add(.error, "import: the link could not be read")
            step = .failed(Self.badLink)
            return
        }
        guard !Task.isCancelled else { return }
        guard !list.tracks.isEmpty else { step = .failed("This playlist has no songs."); return }
        step = .matching(name: list.name, done: 0, found: 0, total: list.tracks.count)
        let matches = await PlaylistImporter.matchAll(list.tracks) { done, found in
            if case .matching = step { step = .matching(name: list.name, done: done, found: found, total: list.tracks.count) }
        }
        guard !Task.isCancelled else { return }
        let outcome = PI.outcome(tracks: list.tracks, matches: matches)
        Log.add(.data, "import: Spotify \"\(list.name)\" read \(list.tracks.count)/\(list.total), added \(outcome.songIDs.count), repeats \(outcome.repeats.count), not found \(outcome.missing.count), cut \(list.cut.map { "at \($0.at) wait \($0.waitSeconds ?? 0)s" } ?? "no")")
        let id = save(name: list.name, songs: matches)
        step = .done(Result(name: list.name, playlist: id, added: outcome.songIDs.count, total: list.tracks.count,
                            repeats: outcome.repeats, missing: outcome.missing, cut: list.cut,
                            shared: list.total > list.tracks.count ? list.tracks.count : nil))
    }

    /// The new playlist, in the list's order (repeats kept), with each song's title, artist and cover remembered.
    private func save(name: String, songs: [MusicItem?]) -> UUID {
        let found = songs.compactMap { $0 }
        var id = UUID()
        store.update { lib in
            for song in found {
                lib.remember(song.id, title: song.title, artist: song.artist ?? song.subtitle, duration: song.duration, thumb: song.thumbnail)
            }
            id = lib.createPlaylist(named: name, songIDs: found.map(\.id))
        }
        return id
    }

    private static let badLink = "Couldn't read this link. Use a public playlist or album link (Share → Copy link in Spotify or YouTube Music)."
}
