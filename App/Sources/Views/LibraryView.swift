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
    @State private var me: [String: Any]?

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                ZStack {
                    HStack { ZyxWordmark(); Spacer() }
                    Text("Library").font(.dot(30, bold: true)).foregroundStyle(dot.text)
                }
                .padding(.top, 4)
                .padding(.bottom, 6)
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

    /// The profile card (src/components/kit/ProfileHeroCard.tsx on lab): your cover photo fills the card and darkens
    /// towards the bottom; the round avatar in the middle (red dot while you are playing), Name #tag, what you are
    /// listening to, hours this month. A notch is cut from the bottom-right corner; followers and following sit in
    /// it, pressed into the page.
    private var hero: some View {
        let lib = store.library
        let banner = engine.current ?? lib.history.first?.id
        let hours = lib.secondsThisMonth() / 3600
        let name = (me?["display_name"] as? String) ?? account.session?.username ?? "Guest"
        let tag = me?["tag"] as? String
        let cover = (me?["cover_url"] as? String).flatMap(URL.init(string:))
        let avatar = (me?["avatar_url"] as? String).flatMap(URL.init(string:))
        return ZStack(alignment: .bottomTrailing) {
            ZStack {
                if let cover {
                    RemoteImage(url: cover, radius: 0)
                } else if let banner {
                    CoverImage(id: banner, radius: 0)
                } else {
                    Color(hex: 0x1F1F24)
                }
                LinearGradient(colors: [.black.opacity(0.05), .black.opacity(0.6)], startPoint: .top, endPoint: .bottom)
                VStack(spacing: 6) {
                    Spacer(minLength: 0)
                    ZStack(alignment: .bottomTrailing) {
                        Circle().fill(dot.text2)
                            .overlay {
                                if let avatar {
                                    RemoteImage(url: avatar, radius: 48)
                                } else {
                                    Text(String(name.prefix(1)).uppercased()).font(.dot(40, bold: true)).foregroundStyle(.white)
                                }
                            }
                            .clipShape(Circle())
                            .frame(width: 96, height: 96)
                            .padding(3)
                            .background(Circle().fill(.white.opacity(0.9)))
                        if engine.isPlaying {
                            Circle().fill(dot.red).frame(width: 18, height: 18)
                                .overlay(Circle().stroke(.white, lineWidth: 2.5)).offset(x: -4, y: -4)
                        }
                    }
                    (Text(name).font(.dot(34, bold: true)).foregroundColor(.white)
                     + Text(tag.map { " #" + $0 } ?? "").font(.dot(20)).foregroundColor(.white.opacity(0.6)))
                        .lineLimit(1)
                    if let banner {
                        Label((engine.isPlaying ? "Listening now · " : "Last played · ") + (store.song(banner).title ?? ""), systemImage: "chart.bar.fill")
                            .font(.dot(16)).foregroundStyle(.white.opacity(0.9)).lineLimit(1)
                    }
                    Text(String(format: "%.1f hours this month", hours)).font(.dot(16)).foregroundStyle(.white.opacity(0.85))
                }
                .padding(.horizontal, 16)
                .padding(.bottom, ProfileNotch.cut + 10)
            }
            .frame(height: 360)
            .clipShape(ProfileNotch())

            HStack(spacing: 6) {
                stat(count("followers"), "followers")
                stat(count("following"), "following")
            }
            .frame(width: ProfileNotch.cutW - 8, height: ProfileNotch.cut - 8)
        }
    }

    private func count(_ key: String) -> String {
        guard let n = (card?[key] as? NSNumber)?.intValue else { return "–" }
        return "\(n)"
    }

    private func stat(_ value: String, _ label: String) -> some View {
        VStack(spacing: 0) {
            Text(value).font(.dot(20, bold: true)).foregroundStyle(dot.text)
            Text(label).font(.dot(14)).foregroundStyle(dot.text2)
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background(DotRecessed(radius: 22))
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
                LazyVGrid(columns: [GridItem(.flexible(), spacing: 12), GridItem(.flexible(), spacing: 12)], spacing: 12) {
                    ForEach(cardsFor(lists), id: \.self) { key in gridCard(key, lists: lists) }
                }
            }
        }
    }

    /// "liked", each playlist's UUID, then "new".
    private func cardsFor(_ lists: [Playlist]) -> [String] {
        ["liked"] + lists.map(\.id.uuidString) + ["new"]
    }

    @ViewBuilder private func gridCard(_ key: String, lists: [Playlist]) -> some View {
        if key == "liked" {
            NavigationLink(value: SongListKind.liked) {
                gridTile(title: "Liked Songs") {
                    RoundedRectangle(cornerRadius: 12, style: .continuous).fill(Color(hex: 0x5B3CC4))
                        .overlay(Image(systemName: "heart.fill").font(.system(size: 22)).foregroundStyle(Color(hex: 0xE4DEF7)))
                }
            }
            .buttonStyle(DotPressStyle())
        } else if key == "new" {
            Button { naming = true } label: {
                gridTile(title: "New playlist") {
                    RoundedRectangle(cornerRadius: 12, style: .continuous)
                        .strokeBorder(dot.text2, style: StrokeStyle(lineWidth: 1.5, dash: [5, 4]))
                        .overlay(Image(systemName: "plus").font(.system(size: 22)).foregroundStyle(dot.text))
                }
            }
            .buttonStyle(DotPressStyle())
        } else if let list = lists.first(where: { $0.id.uuidString == key }) {
            NavigationLink(value: list.id) {
                gridTile(title: list.name) {
                    if let first = list.songIDs.first { CoverImage(id: first, radius: 12) } else { DotRaised(radius: 12) }
                }
            }
            .buttonStyle(DotPressStyle())
            .contextMenu { menu(list) }
        }
    }

    /// A playlist in the grid: cover on the left, name beside it (two lines at most), pressed into the page.
    private func gridTile<Art: View>(title: String, @ViewBuilder art: () -> Art) -> some View {
        HStack(spacing: 10) {
            art().frame(width: 50, height: 50)
            Text(title).font(.dot(17, bold: true)).foregroundStyle(dot.text).lineLimit(2).multilineTextAlignment(.leading)
            Spacer(minLength: 0)
        }
        .padding(6)
        .frame(minHeight: 62)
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
        if let data = try? await account.api("rest/v1/profiles?select=display_name,tag,avatar_url,cover_url&id=eq.\(me)", method: "GET"),
           let profile = (JSONWalk.parse(data) as? [[String: Any]])?.first {
            self.me = profile
        }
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

/// The profile card's outline with the notch cut from its bottom-right corner (notchPath in src/components/kit/notch.ts).
struct ProfileNotch: Shape {
    static let cutW: CGFloat = 196
    static let cut: CGFloat = 60
    static let nr: CGFloat = 22
    static let ro: CGFloat = 32

    func path(in rect: CGRect) -> Path {
        let w = rect.width, h = rect.height
        let (cutW, cut, nr, ro) = (Self.cutW, Self.cut, Self.nr, Self.ro)
        var p = Path()
        p.move(to: CGPoint(x: 0, y: ro))
        p.addArc(center: CGPoint(x: ro, y: ro), radius: ro, startAngle: .degrees(180), endAngle: .degrees(270), clockwise: false)
        p.addLine(to: CGPoint(x: w - ro, y: 0))
        p.addArc(center: CGPoint(x: w - ro, y: ro), radius: ro, startAngle: .degrees(270), endAngle: .degrees(0), clockwise: false)
        p.addLine(to: CGPoint(x: w, y: h - cut - nr))
        p.addArc(center: CGPoint(x: w - nr, y: h - cut - nr), radius: nr, startAngle: .degrees(0), endAngle: .degrees(90), clockwise: false)
        p.addLine(to: CGPoint(x: w - cutW + nr, y: h - cut))
        p.addArc(center: CGPoint(x: w - cutW + nr, y: h - cut + nr), radius: nr, startAngle: .degrees(270), endAngle: .degrees(180), clockwise: true)
        p.addLine(to: CGPoint(x: w - cutW, y: h - nr))
        p.addArc(center: CGPoint(x: w - cutW - nr, y: h - nr), radius: nr, startAngle: .degrees(0), endAngle: .degrees(90), clockwise: false)
        p.addLine(to: CGPoint(x: ro, y: h))
        p.addArc(center: CGPoint(x: ro, y: h - ro), radius: ro, startAngle: .degrees(90), endAngle: .degrees(180), clockwise: false)
        p.closeSubpath()
        return p
    }
}
