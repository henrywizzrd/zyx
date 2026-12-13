import SwiftUI
import ZYXCore

/// Artist page (the main app's ArtistScreen): the photo across the top, the page as a rounded sheet over it with the
/// name, "Artist · you played N times", Play / Follow / Shuffle, "Your most played" from this phone's history,
/// Popular songs numbered, then YouTube Music's shelves each in its own shape: albums and singles as recessed
/// trays, videos as wide cards, related artists as tall picture cards. Scrolling up shows the name between the
/// round Back and ••• buttons.
struct ArtistView: View {
    let id: String
    let name: String
    @Environment(PlayerEngine.self) private var engine
    @Environment(LibraryStore.self) private var store
    @Environment(\.dot) private var dot
    @Environment(\.dismiss) private var dismiss
    @AppStorage("followedArtists") private var followed = ""
    @State private var page: ArtistPage?
    @State private var error: String?
    @State private var offset: CGFloat = 0

    private static let photoH: CGFloat = 360

    var body: some View {
        let title = page?.name ?? name
        let mine = listening(title)
        ScrollView {
            ZStack(alignment: .top) {
                RemoteImage(url: page?.thumbnail.map { ThumbURL.sized($0, 900) }, radius: 0)
                    .frame(height: Self.photoH)
                    .frame(maxWidth: .infinity)
                    .clipped()
                VStack(alignment: .leading, spacing: 22) {
                    VStack(alignment: .leading, spacing: 4) {
                        Text(title).font(.dot(44, bold: true)).foregroundStyle(dot.text).lineLimit(2).minimumScaleFactor(0.6)
                        Text(mine.plays > 0 ? "Artist · you played \(mine.plays) time\(mine.plays == 1 ? "" : "s")" : "Artist")
                            .font(.dot(17)).foregroundStyle(dot.text2)
                    }
                    buttons
                    if let top = mine.top { mostPlayed(top, plays: mine.topPlays, last: mine.last) }
                    if let error {
                        Text(error).font(.dot(16)).foregroundStyle(dot.red)
                    } else if let page {
                        if !page.songs.isEmpty { popular(page.songs) }
                        ForEach(page.shelves) { shelf in shelfView(shelf) }
                    } else {
                        ProgressView().frame(maxWidth: .infinity).padding(.top, 20)
                    }
                }
                .padding(.horizontal, 18)
                .padding(.top, 30)
                .padding(.bottom, dockClearance)
                .frame(maxWidth: .infinity, alignment: .leading)
                .background(dot.bg, in: UnevenRoundedRectangle(topLeadingRadius: 34, topTrailingRadius: 34, style: .continuous))
                .padding(.top, Self.photoH - 34)
            }
            .background(GeometryReader { g in
                Color.clear.preference(key: ArtistScrollKey.self, value: -g.frame(in: .named("artist")).minY)
            })
        }
        .coordinateSpace(name: "artist")
        .onPreferenceChange(ArtistScrollKey.self) { offset = $0 }
        .scrollIndicators(.hidden)
        .ignoresSafeArea(edges: .top)
        .background(dot.bg)
        .overlay(alignment: .top) { header(title) }
        .toolbar(.hidden, for: .navigationBar)
        .task {
            guard page == nil else { return }
            do { page = try await MusicAPI.artist(id) } catch { self.error = "Couldn't load this artist: \(error.localizedDescription)" }
        }
    }

    // MARK: Parts

    private func header(_ title: String) -> some View {
        let shown = offset > Self.photoH - 120
        return HStack {
            DotRoundButton(symbol: "chevron.left", label: "Back") { dismiss() }
            Spacer()
            Text(title).font(.dot(22, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                .opacity(shown ? 1 : 0)
            Spacer()
            Menu {
                Button { shuffle() } label: { Label("Shuffle", systemImage: "shuffle") }
                Button { toggleFollow() } label: { Label(isFollowed ? "Unfollow" : "Follow", systemImage: isFollowed ? "person.badge.minus" : "person.badge.plus") }
                if let url = URL(string: "https://music.youtube.com/channel/\(id)") {
                    ShareLink(item: url) { Label("Share", systemImage: "square.and.arrow.up") }
                }
            } label: {
                Image(systemName: "ellipsis").font(.system(size: 17, weight: .bold)).foregroundStyle(dot.text)
                    .frame(width: 44, height: 44).background(DotRaised(radius: 22))
            }
            .accessibilityLabel("More")
        }
        .padding(.horizontal, 16)
        .padding(.top, 4)
        .padding(.bottom, 8)
        .background(dot.bg.opacity(shown ? 1 : 0).ignoresSafeArea(edges: .top))
        .animation(.easeOut(duration: 0.2), value: shown)
    }

    private var buttons: some View {
        HStack(spacing: 10) {
            Button { if let songs = page?.songs, !songs.isEmpty { engine.play(items: songs) } } label: {
                Label("Play", systemImage: "play.fill")
                    .font(.dot(20, bold: true)).foregroundStyle(dot.bg)
                    .frame(maxWidth: .infinity, minHeight: 50)
                    .background(Capsule().fill(dot.text))
            }
            .buttonStyle(DotPressStyle())
            Button { toggleFollow() } label: {
                Text(isFollowed ? "Following" : "Follow")
                    .font(.dot(20, bold: true)).foregroundStyle(dot.text)
                    .frame(maxWidth: .infinity, minHeight: 50)
                    .background(DotRecessed(radius: 25))
            }
            .buttonStyle(DotPressStyle())
            DotRoundButton(symbol: "shuffle", label: "Shuffle", size: 50) { shuffle() }
        }
    }

    private func mostPlayed(_ songID: String, plays: Int, last: Date?) -> some View {
        Button { engine.play([songID]) } label: {
            HStack(spacing: 12) {
                CoverImage(id: songID, radius: 14).frame(width: 64, height: 64)
                VStack(alignment: .leading, spacing: 1) {
                    Text("Your most played").font(.dot(15)).foregroundStyle(dot.text2)
                    Text(store.song(songID).title ?? "").font(.dot(19, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                    Text("\(plays) plays" + (last.map { " · last on " + $0.formatted(.dateTime.weekday(.wide)) } ?? ""))
                        .font(.dot(14)).foregroundStyle(dot.text2)
                }
                Spacer(minLength: 0)
                Image(systemName: "play.fill").font(.system(size: 16)).foregroundStyle(dot.bg)
                    .frame(width: 46, height: 46).background(Circle().fill(dot.text))
            }
            .padding(12)
            .background(DotRaised(radius: 24))
        }
        .buttonStyle(DotPressStyle())
    }

    private func popular(_ songs: [MusicItem]) -> some View {
        VStack(alignment: .leading, spacing: 6) {
            DotSectionTitle(text: "Popular songs")
            LazyVStack(spacing: 0) {
                ForEach(Array(songs.prefix(10).enumerated()), id: \.offset) { index, song in
                    HStack(spacing: 8) {
                        Text("\(index + 1)").font(.dot(17)).foregroundStyle(dot.text2).frame(width: 24)
                        MusicRow(item: song) { engine.play(items: songs, start: index) }
                    }
                }
            }
        }
    }

    @ViewBuilder private func shelfView(_ shelf: Shelf) -> some View {
        let items = shelf.items.filter { $0.kind != .song }
        if !items.isEmpty {
            VStack(alignment: .leading, spacing: 10) {
                if let more = shelf.more {
                    NavigationLink(value: MusicRoute.section(title: shelf.title, target: more)) { DotSectionTitle(text: shelf.title) }
                        .buttonStyle(.plain)
                } else {
                    DotSectionTitle(text: shelf.title)
                }
                ScrollView(.horizontal) {
                    LazyHStack(alignment: .top, spacing: 12) {
                        ForEach(items) { item in card(item) }
                    }
                    .padding(.horizontal, 18)
                    .padding(.vertical, 4)
                }
                .scrollIndicators(.hidden)
                .padding(.horizontal, -18)
            }
        }
    }

    @ViewBuilder private func card(_ item: MusicItem) -> some View {
        switch item.kind {
        case .video:
            SongMenu(id: item.id, label: {
                VStack(alignment: .leading, spacing: 4) {
                    RemoteImage(url: item.thumbnail, radius: 20).frame(width: 270, height: 152)
                    Text(item.title).font(.dot(17, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                    Text(item.subtitle).font(.dot(14)).foregroundStyle(dot.text2).lineLimit(1)
                }
                .frame(width: 270)
            }, primaryAction: { engine.play(items: [item]) }, item: item)
        case .artist:
            NavigationLink(value: MusicRoute.artist(id: item.id, name: item.title)) {
                ZStack(alignment: .bottom) {
                    RemoteImage(url: item.thumbnail, radius: 24)
                    LinearGradient(colors: [.clear, .black.opacity(0.6)], startPoint: .center, endPoint: .bottom)
                        .clipShape(RoundedRectangle(cornerRadius: 24, style: .continuous))
                    VStack(spacing: 0) {
                        Text(item.title).font(.dot(20, bold: true)).foregroundStyle(.white).lineLimit(1)
                        Text("Artist").font(.dot(15)).foregroundStyle(.white.opacity(0.8))
                    }
                    .padding(12)
                }
                .frame(width: 160, height: 214)
            }
            .buttonStyle(DotPressStyle())
        default:
            NavigationLink(value: item.kind == .playlist ? MusicRoute.playlist(id: item.id, title: item.title) : MusicRoute.album(id: item.id, title: item.title)) {
                VStack(alignment: .leading, spacing: 5) {
                    RemoteImage(url: item.thumbnail, radius: 16).frame(width: 140, height: 140)
                    Text(item.title).font(.dot(16, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                    if !item.subtitle.isEmpty {
                        Text(item.subtitle).font(.dot(13)).foregroundStyle(dot.text2).lineLimit(1)
                    }
                }
                .frame(width: 140)
                .padding(8)
                .padding(.bottom, 3)
                .background(DotRecessed(radius: 24))
            }
            .buttonStyle(DotPressStyle())
        }
    }

    // MARK: Data

    /// How much this phone played the artist (first name of each song's artist line), and its most played song.
    private func listening(_ artist: String) -> (plays: Int, top: String?, topPlays: Int, last: Date?) {
        let key = artist.lowercased()
        var count = 0
        var bySong: [String: Int] = [:]
        var last: [String: Date] = [:]
        for play in store.library.plays {
            guard let line = store.song(play.id).artist,
                  line.components(separatedBy: ",")[0].trimmingCharacters(in: .whitespaces).lowercased() == key else { continue }
            count += 1
            bySong[play.id, default: 0] += 1
            if (last[play.id] ?? .distantPast) < play.at { last[play.id] = play.at }
        }
        let top = bySong.max { $0.value < $1.value }
        return (count, top?.key, top?.value ?? 0, top.flatMap { last[$0.key] })
    }

    private var isFollowed: Bool { followed.split(separator: ",").contains(Substring(id)) }

    /// Kept on this phone for now (the iOS app has no saved-artists list on the server yet).
    private func toggleFollow() {
        var ids = followed.split(separator: ",").map(String.init)
        if let i = ids.firstIndex(of: id) { ids.remove(at: i) } else { ids.append(id) }
        followed = ids.joined(separator: ",")
    }

    private func shuffle() {
        if let songs = page?.songs, !songs.isEmpty { engine.play(items: songs.shuffled()) }
    }
}

private struct ArtistScrollKey: PreferenceKey {
    static var defaultValue: CGFloat = 0
    static func reduce(value: inout CGFloat, nextValue: () -> CGFloat) { value = nextValue() }
}
