import SwiftUI
import ZYXCore

enum SongListKind: Hashable {
    case liked, downloads, history

    var title: String {
        switch self {
        case .liked: return "Liked"
        case .downloads: return "Downloads"
        case .history: return "History"
        }
    }

    var symbol: String {
        switch self {
        case .liked: return "heart.fill"
        case .downloads: return "arrow.down.circle.fill"
        case .history: return "clock.fill"
        }
    }
}

/// Library, the main app's layout in Dot: a profile card (what's playing, your name, hours this month, followers,
/// following, pressed into the card), the Profile / Playlists switch, then either your playlists (search row,
/// two rows of small recessed cards) or your posts in the Feed's Loop layout.
struct LibraryView: View {
    @Environment(PlayerEngine.self) private var engine
    @Environment(LibraryStore.self) private var store
    @Environment(AccountStore.self) private var account
    @Environment(UIState.self) private var ui
    @Environment(\.dot) private var dot
    @State private var profile = false
    @State private var profileTab = 0
    @State private var query = ""
    @State private var listView = false
    @State private var naming = false
    @State private var newName = ""
    @State private var renaming: Playlist?
    @State private var card: [String: Any]?

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                HStack { ZyxWordmark(); Spacer(); AvatarButton() }
                    .padding(.top, 4)
                Text("Library").font(.dot(34, bold: true)).foregroundStyle(dot.text)
                hero
                switcher
                if profile { profilePage } else { playlistsPage }
            }
            .padding(.horizontal, 18)
            .padding(.bottom, dockClearance)
        }
        .scrollIndicators(.hidden)
        .background(dot.bg)
        .toolbar(.hidden, for: .navigationBar)
        .musicDestinations()
        .task(id: account.session?.userID) { await loadCard() }
        .alert("New playlist", isPresented: $naming) {
            TextField("Name", text: $newName)
            Button("Cancel", role: .cancel) { newName = "" }
            Button("Create") { store.update { $0.createPlaylist(named: newName) }; newName = "" }
        }
        .alert("Rename playlist", isPresented: Binding(get: { renaming != nil }, set: { if !$0 { renaming = nil } })) {
            TextField("Name", text: $newName)
            Button("Cancel", role: .cancel) { renaming = nil }
            Button("Save") {
                if let list = renaming { store.update { $0.renamePlaylist(list.id, to: newName) } }
                renaming = nil
            }
        }
    }

    // MARK: Profile card

    private var hero: some View {
        let lib = store.library
        let banner = engine.current ?? lib.history.first?.id
        let hours = Int((lib.secondsThisMonth() / 3600).rounded())
        return VStack(alignment: .leading, spacing: 10) {
            ZStack(alignment: .bottomLeading) {
                Group {
                    if let banner { CoverImage(id: banner, radius: 22) } else { RoundedRectangle(cornerRadius: 22).fill(Color(hex: 0x1F1F24)) }
                }
                .frame(height: 118)
                .overlay(RoundedRectangle(cornerRadius: 22, style: .continuous).fill(.black.opacity(0.25)))
                if let banner {
                    HStack(spacing: 6) {
                        if engine.current != nil { Circle().fill(dot.red).frame(width: 7, height: 7) }
                        Text((engine.current != nil ? "Listening now · " : "Last played · ") + (store.song(banner).title ?? ""))
                            .font(.dot(15)).foregroundStyle(dot.text).lineLimit(1)
                    }
                    .padding(.horizontal, 12)
                    .frame(height: 32)
                    .background(DotRaised(radius: 16, floating: true))
                    .padding(12)
                }
            }
            HStack(spacing: 12) {
                Circle().fill(dot.text2.opacity(0.5))
                    .overlay(Text(String((account.session?.username ?? "Z").prefix(1)).uppercased()).font(.dot(24, bold: true)).foregroundStyle(.white))
                    .padding(4).frame(width: 58, height: 58).background(DotRaised(radius: 29))
                VStack(alignment: .leading, spacing: 0) {
                    Text(account.session?.username ?? "Guest").font(.dot(24, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                    Text(account.isSignedIn ? "ZYX account" : "Sign in from Settings").font(.dot(15)).foregroundStyle(dot.text2)
                }
                Spacer(minLength: 0)
                Button { ui.route = .settings } label: {
                    Text(account.isSignedIn ? "Edit" : "Sign in").font(.dot(17, bold: true)).foregroundStyle(dot.text)
                        .padding(.horizontal, 14).frame(height: 40).background(DotRaised(radius: 20))
                }
                .buttonStyle(DotPressStyle())
            }
            .padding(.horizontal, 6)
            HStack(spacing: 8) {
                stat("\(hours)h", "this month")
                stat(count("followers"), "followers")
                stat(count("following"), "following")
            }
        }
        .padding(8)
        .background(DotRaised(radius: 28))
    }

    private func count(_ key: String) -> String {
        guard let n = (card?[key] as? NSNumber)?.intValue else { return "–" }
        return "\(n)"
    }

    private func stat(_ value: String, _ label: String) -> some View {
        VStack(alignment: .leading, spacing: 2) {
            Text(value).font(.dot(21, bold: true)).foregroundStyle(dot.text)
            Text(label).font(.dot(14)).foregroundStyle(dot.text2)
        }
        .padding(.horizontal, 12)
        .padding(.vertical, 10)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(DotRecessed(radius: 18))
    }

    private var switcher: some View {
        HStack(spacing: 4) {
            side("Profile", on: profile) { profile = true }
            side("Playlists", on: !profile) { profile = false }
        }
        .padding(4)
        .background(DotRecessed(radius: 25))
    }

    private func side(_ title: String, on: Bool, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Text(title).font(.dot(19, bold: on)).foregroundStyle(on ? dot.text : dot.text2)
                .frame(maxWidth: .infinity, minHeight: 42)
                .background { if on { DotRaised(radius: 21) } }
        }
        .buttonStyle(DotPressStyle())
    }

    // MARK: Playlists

    @ViewBuilder private var playlistsPage: some View {
        HStack(spacing: 8) {
            HStack(spacing: 8) {
                Image(systemName: "magnifyingglass").foregroundStyle(dot.text2)
                TextField("Search in Library", text: $query).font(.dot(17)).foregroundStyle(dot.text)
            }
            .padding(.horizontal, 14)
            .frame(height: 46)
            .background(DotRecessed(radius: 23))
            NavigationLink(value: SongListKind.downloads) {
                Image(systemName: "arrow.down.circle").font(.system(size: 18, weight: .semibold)).foregroundStyle(dot.text)
                    .frame(width: 46, height: 46).background(DotRaised(radius: 23))
            }
            .buttonStyle(DotPressStyle())
            .accessibilityLabel("Downloads")
            DotRoundButton(symbol: "list.bullet", label: "List view", size: 46) { listView = true }
            DotRoundButton(symbol: "square.grid.2x2", label: "Grid view", size: 46) { listView = false }
        }

        let lists = store.library.playlists.filter { query.isEmpty || $0.name.localizedCaseInsensitiveContains(query) }
        VStack(alignment: .leading, spacing: 10) {
            HStack(alignment: .firstTextBaseline) {
                DotSectionTitle(text: "Your playlists")
                Text("\(store.library.playlists.count)").font(.dot(16)).foregroundStyle(dot.text2)
            }
            if listView {
                LazyVStack(spacing: 0) {
                    NavigationLink(value: SongListKind.liked) { listRow(title: "Liked Songs", sub: "\(store.library.liked.count) songs", cover: nil, liked: true) }
                        .buttonStyle(.plain)
                    ForEach(lists) { list in
                        NavigationLink(value: list.id) { listRow(title: list.name, sub: "\(list.songIDs.count) songs", cover: list.songIDs.first, liked: false) }
                            .buttonStyle(.plain)
                            .contextMenu { menu(list) }
                    }
                }
            } else {
                let rows = twoRows(cardsFor(lists))
                ForEach(0..<2, id: \.self) { row in
                    ScrollView(.horizontal) {
                        LazyHStack(spacing: 10) {
                            ForEach(rows[row], id: \.self) { key in
                                smallCard(key, lists: lists)
                            }
                        }
                        .padding(.horizontal, 18)
                    }
                    .scrollIndicators(.hidden)
                    .padding(.horizontal, -18)
                }
            }
        }
    }

    private func twoRows(_ cards: [String]) -> [[String]] {
        let half = (cards.count + 1) / 2
        return [Array(cards.prefix(half)), Array(cards.dropFirst(half))]
    }

    /// "liked", each playlist's UUID, then "new", split over two rows.
    private func cardsFor(_ lists: [Playlist]) -> [String] {
        ["liked"] + lists.map(\.id.uuidString) + ["new"]
    }

    @ViewBuilder private func smallCard(_ key: String, lists: [Playlist]) -> some View {
        if key == "liked" {
            NavigationLink(value: SongListKind.liked) {
                small(title: "Liked Songs", sub: "\(store.library.liked.count) songs") {
                    RoundedRectangle(cornerRadius: 12, style: .continuous).fill(Color(hex: 0x2B2346))
                        .overlay(Image(systemName: "heart.fill").font(.system(size: 26)).foregroundStyle(Color(hex: 0xE4DEF7)))
                }
            }
            .buttonStyle(DotPressStyle())
        } else if key == "new" {
            Button { naming = true } label: {
                small(title: "New playlist", sub: "Create") {
                    DotRaised(radius: 12).overlay(Image(systemName: "plus").font(.system(size: 24, weight: .semibold)).foregroundStyle(dot.text))
                }
            }
            .buttonStyle(DotPressStyle())
        } else if let list = lists.first(where: { $0.id.uuidString == key }) {
            NavigationLink(value: list.id) {
                small(title: list.name, sub: "\(list.songIDs.count) songs") {
                    if let first = list.songIDs.first { CoverImage(id: first, radius: 12) } else { DotRaised(radius: 12) }
                }
            }
            .buttonStyle(DotPressStyle())
            .contextMenu { menu(list) }
        }
    }

    private func small<Art: View>(title: String, sub: String, @ViewBuilder art: () -> Art) -> some View {
        VStack(alignment: .leading, spacing: 5) {
            art().frame(width: 92, height: 92)
            Text(title).font(.dot(16, bold: true)).foregroundStyle(dot.text).lineLimit(1)
            Text(sub).font(.dot(13)).foregroundStyle(dot.text2).lineLimit(1)
        }
        .frame(width: 92)
        .padding(6)
        .padding(.bottom, 3)
        .background(DotRecessed(radius: 18))
        .contentShape(Rectangle())
    }

    @ViewBuilder private func menu(_ list: Playlist) -> some View {
        Button { renaming = list; newName = list.name } label: { Label("Rename", systemImage: "pencil") }
        Button(role: .destructive) { store.update { $0.deletePlaylist(list.id) } } label: { Label("Delete", systemImage: "trash") }
    }

    private func listRow(title: String, sub: String, cover: String?, liked: Bool) -> some View {
        HStack(spacing: 12) {
            Group {
                if liked {
                    RoundedRectangle(cornerRadius: 10).fill(Color(hex: 0x2B2346))
                        .overlay(Image(systemName: "heart.fill").foregroundStyle(Color(hex: 0xE4DEF7)))
                } else if let cover {
                    CoverImage(id: cover, radius: 10)
                } else {
                    DotRecessed(radius: 10).overlay(Image(systemName: "music.note.list").foregroundStyle(dot.text2))
                }
            }
            .frame(width: 56, height: 56)
            VStack(alignment: .leading, spacing: 2) {
                Text(title).font(.dot(17, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                Text(sub).font(.dot(14)).foregroundStyle(dot.text2)
            }
            Spacer(minLength: 0)
        }
        .frame(height: 68)
        .contentShape(Rectangle())
    }

    // MARK: Profile

    @ViewBuilder private var profilePage: some View {
        HStack(spacing: 4) {
            ForEach(0..<3, id: \.self) { i in
                Button { profileTab = i } label: {
                    Image(systemName: ["text.bubble", "arrow.2.squarepath", "paperplane"][i])
                        .font(.system(size: 17, weight: .semibold))
                        .foregroundStyle(profileTab == i ? dot.text : dot.text2)
                        .frame(width: 60, height: 38)
                        .background { if profileTab == i { DotRaised(radius: 19) } }
                }
                .buttonStyle(DotPressStyle())
                .accessibilityLabel(["Posts", "Reposts", "Sent"][i])
            }
        }
        .padding(4)
        .background(DotRecessed(radius: 23))

        if let me = account.session?.userID {
            switch profileTab {
            case 0: FeedView(userID: me, showsComposer: true)
            case 1: FeedView(userID: me, reposts: true, showsComposer: false)
            default:
                Text("Songs you send to friends show up here. Sending isn't in the iOS app yet.")
                    .font(.dot(16)).foregroundStyle(dot.text2)
            }
        } else {
            Text("Sign in to post and see your profile.").font(.dot(16)).foregroundStyle(dot.text2)
        }
    }

    private func loadCard() async {
        guard let me = account.session?.userID,
              let data = try? await account.api("rest/v1/rpc/profile_card", body: ["p_user": me]),
              let row = (JSONWalk.parse(data) as? [[String: Any]])?.first else { card = nil; return }
        card = row
    }
}

/// Liked, Downloads or History as a list, with Play and Shuffle.
struct SongListView: View {
    let kind: SongListKind
    @Environment(PlayerEngine.self) private var engine
    @Environment(LibraryStore.self) private var store
    @Environment(\.dot) private var dot

    var body: some View {
        let ids: [String] = {
            switch kind {
            case .liked: return store.library.liked.map(\.id)
            case .downloads: return store.library.downloads.map(\.id)
            case .history: return store.library.history.map(\.id)
            }
        }()
        SongListPage(title: kind.title, ids: ids, playlist: nil, emptyText: emptyText)
    }

    private var emptyText: String {
        switch kind {
        case .liked: return "Songs you like show up here."
        case .downloads: return "Download songs from their menu to play them offline."
        case .history: return "Songs you play show up here."
        }
    }
}

struct PlaylistView: View {
    let id: UUID
    @Environment(LibraryStore.self) private var store

    var body: some View {
        if let list = store.library.playlist(id) {
            SongListPage(title: list.name, ids: list.songIDs, playlist: id,
                         emptyText: "Add songs from their menu: Add to playlist.")
        } else {
            SongListPage(title: "Playlist", ids: [], playlist: nil, emptyText: "This playlist was deleted.")
        }
    }
}

/// The shared page for any list of songs.
struct SongListPage: View {
    let title: String
    let ids: [String]
    let playlist: UUID?
    let emptyText: String
    @Environment(PlayerEngine.self) private var engine
    @Environment(\.dot) private var dot

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 18) {
                DotHeader(title: title, showsBack: true)
                Text(ids.count == 1 ? "1 song" : "\(ids.count) songs")
                    .font(.dot(15)).foregroundStyle(dot.text2)
                if ids.isEmpty {
                    Text(emptyText).font(.dot(16)).foregroundStyle(dot.text2).padding(.vertical, 12)
                } else {
                    HStack(spacing: 12) {
                        DotPillButton(title: "Play", symbol: "play.fill") { engine.play(ids) }
                        DotPillButton(title: "Shuffle", symbol: "shuffle") { engine.play(ids.shuffled()) }
                    }
                    LazyVStack(spacing: 0) {
                        ForEach(Array(ids.enumerated()), id: \.offset) { index, id in
                            SongRow(id: id, playlist: playlist) { engine.play(ids, start: index) }
                        }
                    }
                }
            }
            .padding(.horizontal, 20)
            .padding(.bottom, dockClearance)
        }
        .scrollIndicators(.hidden)
        .background(dot.bg)
        .toolbar(.hidden, for: .navigationBar)
        .onAppear { engine.ensureTitles(ids) }
    }
}
