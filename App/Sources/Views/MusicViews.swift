import SwiftUI
import QuartzCore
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
    /// Logs, once, how long after the push this page first appeared (17/12: See all pages felt slow to open).
    func logsShown(_ name: String) -> some View {
        onAppear {
            let wait = CACurrentMediaTime() - PressClock.pushed
            guard PressClock.pushed > 0, wait < 3 else { return }
            PressClock.pushed = 0
            Log.add(.ui, "page \(name) shown \(Int((wait * 1000).rounded())) ms after the push")
        }
    }

    /// Registers the artist and album pages on a navigation stack.
    func musicDestinations() -> some View {
        navigationDestination(for: MusicRoute.self) { route in
            switch route {
            case .artist(let id, let name): ArtistView(id: id, name: name).logsShown("artist")
            case .album(let id, let title): AlbumView(id: id, title: title).logsShown("album")
            case .playlist(let id, let title): YTPlaylistView(id: id, title: title).logsShown("playlist")
            case .section(let title, let target): SectionView(title: title, target: target)
            case .genres: GenresView()
            case .museum: MuseumView()
            case .collection: CollectionView().keepsDotStyle()
            case .notifications: NotificationsView()
            }
        }
        .navigationDestination(for: ProfileRoute.self) { ProfileView(route: $0) }
        .navigationDestination(for: ChartRoute.self) { ChartListView(route: $0).logsShown("chart") }
        .navigationDestination(for: NewListRoute.self) { NewListView(route: $0).logsShown("new \($0.kind.rawValue)") }
        .navigationDestination(for: NewArtistRoute.self) { NewArtistView(route: $0).logsShown("artist (new)") }
        .navigationDestination(for: CardsRoute.self) { CardGridView(route: $0).logsShown("cards") }
        .navigationDestination(for: TopArtistsRoute.self) { _ in TopArtistsView().logsShown("top artists") }
        .navigationDestination(for: SongListKind.self) { SongListView(kind: $0).logsShown("songs") }
        .navigationDestination(for: UUID.self) { PlaylistView(id: $0).logsShown("my playlist") }
        .navigationDestination(for: ImportRoute.self) { _ in ImportView() }
        .navigationDestination(for: LogRoute.self) { _ in LogView() }
        .navigationDestination(for: OfflineRoute.self) { route in
            switch route {
            case .list(let id): OfflineListView(id: id).logsShown(id == OfflineStore.likedID ? "offline liked songs" : "offline playlist")
            case .all: OfflineAllView().logsShown("your music (offline)")
            case .mostPlayed: OfflineMostPlayedView().logsShown("most played (offline)")
            }
        }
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
            .dockCollapsesOnScroll()
            .padding(.horizontal, -20)
        }
    }
}

// MARK: Search

// SearchView: OfflineSearch.swift (18/12, Tyson: search finds your offline music first, then today's charts)

// MARK: Artist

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
        .dockCollapsesOnScroll()
        .themePage()
        .toolbar(.hidden, for: .navigationBar)
        .task {
            guard page == nil else { return }
            do { page = try await MusicAPI.album(id) } catch { self.error = "Couldn't load this album: \(error.localizedDescription)" }
        }
    }
}
