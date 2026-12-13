import SwiftUI
import ZYXCore

/// Where a row or tile leads.
enum MusicRoute: Hashable {
    case artist(id: String, name: String)
    case album(id: String, title: String)
    case playlist(id: String, title: String)
    case section(title: String, target: BrowseTarget)
    case genres
    case museum
    case collection
    case notifications
}

extension View {
    /// Registers the artist and album pages on a navigation stack.
    func musicDestinations() -> some View {
        navigationDestination(for: MusicRoute.self) { route in
            switch route {
            case .artist(let id, let name): ArtistView(id: id, name: name)
            case .album(let id, let title): AlbumView(id: id, title: title)
            case .playlist(let id, let title): YTPlaylistView(id: id, title: title)
            case .section(let title, let target): SectionView(title: title, target: target)
            case .genres: GenresView()
            case .museum: MuseumView()
            case .collection: CollectionView()
            case .notifications: NotificationsView()
            }
        }
        .navigationDestination(for: ProfileRoute.self) { ProfileView(route: $0) }
    }
}

/// A song from YouTube Music in a list: plays on tap, has the song menu.
struct MusicRow: View {
    let item: MusicItem
    var showsArt = true
    let onTap: () -> Void
    @Environment(PlayerEngine.self) private var engine
    @Environment(\.dot) private var dot

    var body: some View {
        HStack(spacing: 12) {
            Button(action: onTap) {
                HStack(spacing: 12) {
                    if showsArt {
                        RemoteImage(url: item.thumbnail ?? StreamResolver.artworkCandidates(id: item.id).last, radius: 8)
                            .frame(width: 52, height: 52)
                    }
                    VStack(alignment: .leading, spacing: 3) {
                        Text(item.title)
                            .font(.dot(17, bold: true))
                            .foregroundStyle(dot.text)
                            .lineLimit(1)
                        Text(subtitle)
                            .font(.dot(14))
                            .foregroundStyle(dot.text2)
                            .lineLimit(1)
                    }
                    Spacer(minLength: 0)
                    if engine.current == item.id {
                        Circle().fill(dot.red).frame(width: 7, height: 7).accessibilityLabel("Playing")
                    }
                }
                .contentShape(Rectangle())
            }
            .buttonStyle(.plain)
            SongMenu(id: item.id, label: {
                Image(systemName: "ellipsis")
                    .font(.system(size: 16, weight: .semibold))
                    .foregroundStyle(dot.text2)
                    .frame(width: 36, height: 44)
                    .contentShape(Rectangle())
            }, item: item)
        }
        .frame(height: 64)
    }

    private var subtitle: String {
        var parts: [String] = []
        if item.kind == .video { parts.append("Video") }
        if let artist = item.artist { parts.append(artist) }
        if let d = item.duration { parts.append(Core.clock(d)) }
        return parts.isEmpty ? item.subtitle : parts.joined(separator: " · ")
    }
}

/// An album or artist tile in a sideways row. Artists are round.
struct MusicTile: View {
    let item: MusicItem
    var size: CGFloat = 140
    /// For song tiles: plays the row from this song.
    var onPlay: (() -> Void)? = nil
    @Environment(\.dot) private var dot

    var body: some View {
        if item.isPlayable {
            SongMenu(id: item.id, label: { content }, primaryAction: { onPlay?() }, item: item)
        } else {
            NavigationLink(value: route) { content }
                .buttonStyle(DotPressStyle())
        }
    }

    private var route: MusicRoute {
        switch item.kind {
        case .artist: return .artist(id: item.id, name: item.title)
        case .playlist: return .playlist(id: item.id, title: item.title)
        default: return .album(id: item.id, title: item.title)
        }
    }

    private var content: some View {
            VStack(alignment: item.kind == .artist ? .center : .leading, spacing: 6) {
                RemoteImage(url: item.thumbnail ?? (item.isPlayable ? StreamResolver.artworkCandidates(id: item.id).last : nil),
                            radius: item.kind == .artist ? size / 2 : 12)
                    .frame(width: size, height: size)
                Text(item.title)
                    .font(.dot(15, bold: true))
                    .foregroundStyle(dot.text)
                    .lineLimit(1)
                if !item.subtitle.isEmpty {
                    Text(item.subtitle)
                        .font(.dot(13))
                        .foregroundStyle(dot.text2)
                        .lineLimit(1)
                }
            }
            .frame(width: size)
    }
}

struct TileRow: View {
    let title: String
    let items: [MusicItem]
    var more: BrowseTarget? = nil
    @Environment(PlayerEngine.self) private var engine
    @Environment(\.dot) private var dot

    var body: some View {
        VStack(alignment: .leading, spacing: 10) {
            if let more {
                // Tapping a section's title opens the full list (as in the main app's Home).
                NavigationLink(value: MusicRoute.section(title: title, target: more)) {
                    DotSectionTitle(text: title)
                }
                .buttonStyle(.plain)
            } else if !title.isEmpty {
                DotSectionTitle(text: title)
            }
            ScrollView(.horizontal) {
                LazyHStack(alignment: .top, spacing: 14) {
                    ForEach(Array(items.enumerated()), id: \.element.id) { index, item in
                        MusicTile(item: item) {
                            let songs = items.filter(\.isPlayable)
                            engine.play(items: songs, start: songs.firstIndex { $0.id == item.id } ?? 0)
                        }
                    }
                }
                .padding(.horizontal, 20)
            }
            .scrollIndicators(.hidden)
            .padding(.horizontal, -20)
        }
    }
}

// MARK: Search

struct SearchView: View {
    @Environment(PlayerEngine.self) private var engine
    @Environment(\.dot) private var dot
    @State private var query = ""
    @State private var results: SearchResults?
    @State private var loading = false
    @State private var error: String?
    @State private var recent: [String] = UserDefaults.standard.stringArray(forKey: "recentSearches") ?? []
    @FocusState private var focused: Bool

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 22) {
                DotHeader(title: "Search")
                field
                content
            }
            .padding(.horizontal, 20)
            .padding(.bottom, dockClearance)
        }
        .scrollIndicators(.hidden)
        .scrollDismissesKeyboard(.immediately)
        .background(dot.bg)
        .toolbar(.hidden, for: .navigationBar)
        .musicDestinations()
        .task(id: query) {
            // Searches 0.4 s after typing stops.
            let text = query.trimmingCharacters(in: .whitespaces)
            guard !text.isEmpty, YouTubeLink.videoID(from: text) == nil else { results = nil; return }
            try? await Task.sleep(for: .milliseconds(400))
            guard !Task.isCancelled else { return }
            await run(text)
        }
    }

    private var field: some View {
        HStack(spacing: 10) {
            Image(systemName: "magnifyingglass").foregroundStyle(dot.text2)
            TextField("Songs, artists, albums or a link", text: $query)
                .font(.dot(18))
                .foregroundStyle(dot.text)
                .textInputAutocapitalization(.never)
                .autocorrectionDisabled()
                .submitLabel(.search)
                .focused($focused)
                .onSubmit { remember(query) }
            if !query.isEmpty {
                Button { query = "" } label: { Image(systemName: "xmark.circle.fill").foregroundStyle(dot.text2) }
                    .accessibilityLabel("Clear")
            }
            PasteButton(payloadType: String.self) { strings in
                if let first = strings.first { query = first }
            }
            .labelStyle(.iconOnly)
            .buttonBorderShape(.circle)
            .tint(dot.text)
        }
        .padding(.horizontal, 14)
        .frame(height: 50)
        .background(DotRecessed(radius: 16))
    }

    @ViewBuilder private var content: some View {
        let text = query.trimmingCharacters(in: .whitespaces)
        if let id = YouTubeLink.videoID(from: text) {
            VStack(alignment: .leading, spacing: 12) {
                Text("YouTube link").font(.dot(15)).foregroundStyle(dot.text2)
                HStack(spacing: 12) {
                    DotPillButton(title: "Play now", symbol: "play.fill") { engine.add(link: id, playNow: true); query = "" }
                    DotPillButton(title: "Play next", symbol: "text.insert") { engine.add(link: id, playNow: false); query = "" }
                }
            }
        } else if text.isEmpty {
            if !recent.isEmpty {
                VStack(alignment: .leading, spacing: 10) {
                    HStack {
                        DotSectionTitle(text: "Recent")
                        Button("Clear") { recent = []; UserDefaults.standard.removeObject(forKey: "recentSearches") }
                            .font(.dot(15)).foregroundStyle(dot.text2)
                    }
                    VStack(alignment: .leading, spacing: 0) {
                        ForEach(recent, id: \.self) { term in
                            Button { query = term } label: {
                                HStack {
                                    Image(systemName: "clock").foregroundStyle(dot.text2)
                                    Text(term).font(.dot(17)).foregroundStyle(dot.text)
                                    Spacer()
                                }
                                .frame(height: 44)
                                .contentShape(Rectangle())
                            }
                            .buttonStyle(.plain)
                        }
                    }
                    .padding(.horizontal, 14)
                    .background(DotRecessed(radius: 16))
                }
            }
        } else if loading && results == nil {
            ProgressView().frame(maxWidth: .infinity).padding(.top, 30)
        } else if let error, results == nil {
            Text(error).font(.dot(16)).foregroundStyle(dot.red)
        } else if let results {
            if results.isEmpty {
                Text("Nothing found for \u{201C}\(text)\u{201D}").font(.dot(16)).foregroundStyle(dot.text2)
            }
            if let top = results.top, top.kind == .artist || top.kind == .album {
                MusicTile(item: top, size: 160)
            }
            if !results.songs.isEmpty {
                VStack(alignment: .leading, spacing: 4) {
                    DotSectionTitle(text: "Songs")
                    LazyVStack(spacing: 0) {
                        ForEach(Array(results.songs.prefix(25).enumerated()), id: \.element.id) { index, song in
                            MusicRow(item: song) {
                                remember(text)
                                engine.play(items: Array(results.songs.prefix(25)), start: index)
                            }
                        }
                    }
                }
            }
            if !results.artists.isEmpty { TileRow(title: "Artists", items: results.artists) }
            if !results.albums.isEmpty { TileRow(title: "Albums", items: results.albums) }
        }
    }

    private func run(_ text: String) async {
        loading = true
        error = nil
        defer { loading = false }
        do {
            let found = try await MusicAPI.search(text)
            guard text == query.trimmingCharacters(in: .whitespaces) else { return }
            results = found
        } catch {
            if !(error is CancellationError) { self.error = "Search failed: \(error.localizedDescription)" }
        }
    }

    private func remember(_ term: String) {
        let clean = term.trimmingCharacters(in: .whitespaces)
        guard !clean.isEmpty, YouTubeLink.videoID(from: clean) == nil else { return }
        recent = [clean] + recent.filter { $0.caseInsensitiveCompare(clean) != .orderedSame }
        recent = Array(recent.prefix(10))
        UserDefaults.standard.set(recent, forKey: "recentSearches")
    }
}

// MARK: Artist

/// Artist page: the content lies as a rounded sheet over the artist's photo.
struct ArtistView: View {
    let id: String
    let name: String
    @Environment(PlayerEngine.self) private var engine
    @Environment(\.dot) private var dot
    @Environment(\.dismiss) private var dismiss
    @State private var page: ArtistPage?
    @State private var error: String?

    var body: some View {
        ScrollView {
            ZStack(alignment: .top) {
                RemoteImage(url: page?.thumbnail, radius: 0)
                    .frame(height: 340)
                    .frame(maxWidth: .infinity)
                    .clipped()
                VStack(alignment: .leading, spacing: 20) {
                    Text(page?.name ?? name)
                        .font(.dot(36, bold: true))
                        .foregroundStyle(dot.text)
                        .lineLimit(2)
                    if let error {
                        Text(error).font(.dot(16)).foregroundStyle(dot.red)
                    } else if let page {
                        if !page.songs.isEmpty {
                            HStack(spacing: 12) {
                                DotPillButton(title: "Play", symbol: "play.fill") { engine.play(items: page.songs) }
                                DotPillButton(title: "Shuffle", symbol: "shuffle") { engine.play(items: page.songs.shuffled()) }
                            }
                            LazyVStack(spacing: 0) {
                                ForEach(Array(page.songs.enumerated()), id: \.element.id) { index, song in
                                    MusicRow(item: song) { engine.play(items: page.songs, start: index) }
                                }
                            }
                        }
                        ForEach(page.shelves) { shelf in
                            TileRow(title: shelf.title, items: shelf.items.filter { $0.kind != .song })
                        }
                    } else {
                        ProgressView().frame(maxWidth: .infinity).padding(.top, 20)
                    }
                }
                .padding(.horizontal, 20)
                .padding(.top, 24)
                .padding(.bottom, dockClearance)
                .frame(maxWidth: .infinity, alignment: .leading)
                .background(dot.bg, in: UnevenRoundedRectangle(topLeadingRadius: 28, topTrailingRadius: 28, style: .continuous))
                .padding(.top, 290)
            }
        }
        .scrollIndicators(.hidden)
        .ignoresSafeArea(edges: .top)
        .background(dot.bg)
        .overlay(alignment: .topLeading) {
            DotRoundButton(symbol: "chevron.left", label: "Back") { dismiss() }
                .padding(.leading, 16)
                .padding(.top, 4)
        }
        .toolbar(.hidden, for: .navigationBar)
        .task {
            guard page == nil else { return }
            do { page = try await MusicAPI.artist(id) } catch { self.error = "Couldn't load this artist: \(error.localizedDescription)" }
        }
    }
}

// MARK: Album

struct AlbumView: View {
    let id: String
    let title: String
    @Environment(PlayerEngine.self) private var engine
    @Environment(\.dot) private var dot
    @State private var page: AlbumPage?
    @State private var error: String?

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 18) {
                DotHeader(title: "", showsBack: true)
                RemoteImage(url: page?.thumbnail, radius: 18)
                    .frame(width: 230, height: 230)
                    .padding(6)
                    .background(DotRaised(radius: 24))
                    .frame(maxWidth: .infinity)
                Text(page?.title ?? title)
                    .font(.dot(30, bold: true))
                    .foregroundStyle(dot.text)
                    .lineLimit(3)
                if let page {
                    if let artist = page.artist {
                        if let artistID = page.artistID {
                            NavigationLink(value: MusicRoute.artist(id: artistID, name: artist)) {
                                Text(artist).font(.dot(18, bold: true)).foregroundStyle(dot.text2)
                            }
                            .buttonStyle(.plain)
                        } else {
                            Text(artist).font(.dot(18, bold: true)).foregroundStyle(dot.text2)
                        }
                    }
                    Text([page.year, "\(page.tracks.count) songs"].compactMap { $0 }.joined(separator: " · "))
                        .font(.dot(15)).foregroundStyle(dot.text2)
                    if !page.tracks.isEmpty {
                        HStack(spacing: 12) {
                            DotPillButton(title: "Play", symbol: "play.fill") { engine.play(items: page.tracks) }
                            DotPillButton(title: "Shuffle", symbol: "shuffle") { engine.play(items: page.tracks.shuffled()) }
                        }
                    }
                    LazyVStack(spacing: 0) {
                        ForEach(Array(page.tracks.enumerated()), id: \.element.id) { index, track in
                            MusicRow(item: track, showsArt: false) { engine.play(items: page.tracks, start: index) }
                        }
                    }
                } else if let error {
                    Text(error).font(.dot(16)).foregroundStyle(dot.red)
                } else {
                    ProgressView().frame(maxWidth: .infinity).padding(.top, 20)
                }
            }
            .padding(.horizontal, 20)
            .padding(.bottom, dockClearance)
        }
        .scrollIndicators(.hidden)
        .background(dot.bg)
        .toolbar(.hidden, for: .navigationBar)
        .task {
            guard page == nil else { return }
            do { page = try await MusicAPI.album(id) } catch { self.error = "Couldn't load this album: \(error.localizedDescription)" }
        }
    }
}
