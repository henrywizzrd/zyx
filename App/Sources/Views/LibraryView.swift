import SwiftUI
import UniformTypeIdentifiers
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
/// following, pressed into the card), the Profile / Playlists switch, then either your playlists (search row and
/// the lab's four layouts) or your posts in the Feed's Loop layout.
struct LibraryView: View {
    @Environment(PlayerEngine.self) private var engine
    @Environment(LibraryStore.self) private var store
    @Environment(AccountStore.self) private var account
    @Environment(UIState.self) private var ui
    @Environment(\.dot) private var dot
    @State private var profile = false
    @State private var profileTab = 0
    @State private var query = ""
    @AppStorage("library.layout") private var layoutRaw = Layout.covers2.rawValue   // lab default: big covers
    @AppStorage("library.az") private var alphabetical = false
    /// Offline music on: the playlists give way to music imported from Files (17/12, Tyson), in the same layouts.
    @AppStorage("library.offline") private var offline = false
    @State private var offlineDragging = false
    /// The part of the screen Library's page shows, for the offline cards' drag.
    @State private var visible: CGRect = .zero
    @State private var dragging: UUID?
    /// The raised knob of the Profile / Playlists switch and of the profile's three tabs: one shape each, which
    /// glides to the side you tap (as the Song / Feed switch on Home does).
    @State private var coverWidth: CGFloat = 160
    @State private var naming = false
    @State private var newName = ""
    @State private var card: [String: Any]?
    @State private var me: [String: Any]?

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                ZStack {
                    HStack { ZyxWordmark(); Spacer() }
                    Text("Library").font(.dot(30, bold: true)).foregroundStyle(dot.text)
                }
                .tabHeaderRow()
                .padding(.bottom, 6)
                hero
                switcher
                if profile { profilePage } else { playlistsPage }
            }
            .padding(.horizontal, 18)
            .padding(.bottom, dockClearance)
        }
        .scrollIndicators(.hidden)
        .scrollDisabled(offlineDragging)
        .onGeometryChange(for: CGRect.self) { $0.frame(in: .global) } action: { visible = $0 }
        .dockCollapsesOnScroll()
        .themePage()
        .toolbar(.hidden, for: .navigationBar)
        .musicDestinations()
        .task(id: account.session?.userID) { await loadCard() }
        .alert("New playlist", isPresented: $naming) {
            TextField("Name", text: $newName)
            Button("Cancel", role: .cancel) { newName = "" }
            Button("Create") { store.update { $0.createPlaylist(named: newName) }; newName = "" }
        }
    }

    // MARK: Profile card

    /// The profile card (src/components/kit/ProfileHeroCard.tsx on lab): your cover photo fills the card and darkens
    /// towards the bottom; the round avatar in the middle (red dot while you are playing), Name #tag, what you are
    /// listening to, hours this month. A notch is cut from the bottom-right corner; followers and following sit in
    /// it, pressed into the page.
    private var hero: some View {
        let banner = engine.current ?? store.history.first?.id
        let hours = store.secondsThisMonth() / 3600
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
            side("Profile", on: profile) { withAnimation(.spring(duration: 0.34, bounce: 0.18)) { profile = true } }
            side("Playlists", on: !profile) { withAnimation(.spring(duration: 0.34, bounce: 0.18)) { profile = false } }
        }
        .background(SegmentKnob(index: profile ? 0 : 1, count: 2, radius: 21))
        .padding(4)
        .background(DotRecessed(radius: 25))
    }

    private func side(_ title: String, on: Bool, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Text(title).font(.dot(19, bold: on)).foregroundStyle(on ? dot.text : dot.text2)
                .frame(maxWidth: .infinity, minHeight: 42)
                .contentShape(Capsule())
        }
        .buttonStyle(DotPressStyle())
        .accessibilityAddTraits(on ? .isSelected : [])
    }

    // MARK: Playlists

    /// Library layouts, as on lab (LibraryScreen.tsx LAYOUT_ORDER): the layout button moves to the next one.
    enum Layout: String, CaseIterable {
        case list, columns, covers2, covers3

        var next: Layout { Self.allCases[(Self.allCases.firstIndex(of: self)! + 1) % Self.allCases.count] }
        var symbol: String {
            switch self {
            case .list: "list.bullet"
            case .columns: "square.grid.2x2"
            case .covers2: "rectangle.stack"
            case .covers3: "square.grid.3x3"
            }
        }
        var label: String {
            switch self {
            case .list: "List"
            case .columns: "Columns"
            case .covers2: "Big covers"
            case .covers3: "Small covers"
            }
        }
    }

    /// The search row, then the playlists in the chosen layout (lab: list, columns, big covers, small covers).
    /// Buttons: Offline music (on: the playlists give way to music imported from Files; 17/12, it took the place of
    /// Downloaded only), the view (your own order / A–Z), the layout.
    @ViewBuilder private var playlistsPage: some View {
        let layout = Layout(rawValue: layoutRaw) ?? .covers2
        HStack(spacing: 8) {
            HStack(spacing: 8) {
                Image(systemName: "magnifyingglass").foregroundStyle(dot.text2)
                TextField(offline ? "Search offline music" : "Search in Library", text: $query).font(.dot(17)).foregroundStyle(dot.text)
            }
            .padding(.horizontal, 14)
            .frame(height: 46)
            .background(DotRecessed(radius: 23))
            Button {
                UISelectionFeedbackGenerator().selectionChanged()
                Log.add(.ui, "library: offline music \(offline ? "off" : "on")")
                withAnimation(.easeOut(duration: 0.18)) { offline.toggle() }
            } label: {
                Image(systemName: offline ? "folder.fill" : "folder")
                    .font(.system(size: 18, weight: .semibold)).foregroundStyle(offline ? dot.bg : dot.text)
                    .frame(width: 46, height: 46)
                    .background { if offline { Circle().fill(dot.text) } else { DotRaised(radius: 23) } }
            }
            .buttonStyle(DotPressStyle())
            .accessibilityLabel("Offline music")
            .accessibilityAddTraits(offline ? .isSelected : [])
            Button { withAnimation(.easeOut(duration: 0.2)) { alphabetical.toggle() } } label: {
                Group {
                    if alphabetical {
                        Text("A–Z").font(.system(size: 13, weight: .heavy))
                    } else {
                        Image(systemName: "line.3.horizontal").font(.system(size: 19, weight: .semibold))
                    }
                }
                .foregroundStyle(dot.text)
                .frame(width: 46, height: 46)
                .background(DotRaised(radius: 23))
            }
            .buttonStyle(DotPressStyle())
            .accessibilityLabel(alphabetical ? "Order: A to Z" : "Order: custom")
            Button {
                UISelectionFeedbackGenerator().selectionChanged()
                withAnimation(.easeOut(duration: 0.18)) { layoutRaw = layout.next.rawValue }
            } label: {
                Image(systemName: layout.symbol).font(.system(size: 19, weight: .semibold)).foregroundStyle(dot.text)
                    .frame(width: 46, height: 46).background(DotRaised(radius: 23))
            }
            .buttonStyle(DotPressStyle())
            .accessibilityLabel("Layout: \(layout.label)")
        }

        if offline {
            OfflineSection(layout: layout, alphabetical: alphabetical, query: query, visible: visible,
                           dragging: $offlineDragging)
                .transition(.opacity)
        } else {
            youTubePlaylists(layout)
        }
    }

    /// Your playlists (from YouTube Music and your own) in the chosen layout.
    @ViewBuilder private func youTubePlaylists(_ layout: Layout) -> some View {
        let entries = libraryEntries()
        // A new layout, order or filter builds the list again, and its first rows come in one after another
        // (14/12, Tyson: the change used to just snap).
        let stamp = "\(layout.rawValue)|\(alphabetical)"
        switch layout {
        case .list:
            LazyVStack(spacing: 8) {
                ForEach(Array(entries.enumerated()), id: \.element) { k, key in
                    cell(key, layout: .list, width: 0).modifier(EnterIn(index: k, stamp: stamp))
                }
            }
            .id(stamp)
            .transition(.opacity)
        case .columns:
            LazyVGrid(columns: [GridItem(.flexible(), spacing: 8), GridItem(.flexible(), spacing: 8)], spacing: 8) {
                ForEach(Array(entries.enumerated()), id: \.element) { k, key in
                    cell(key, layout: .columns, width: 0).modifier(EnterIn(index: k, stamp: stamp))
                }
            }
            .id(stamp)
            .transition(.opacity)
        case .covers2, .covers3:
            // each cover takes its column's width by itself (build 56 passed a width measured through a preference,
            // and on the phone only the names showed, no covers)
            let cols = layout == .covers2 ? 2 : 3
            let gap: CGFloat = layout == .covers2 ? 10 : 8
            LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: gap, alignment: .top), count: cols), spacing: gap) {
                ForEach(Array(entries.enumerated()), id: \.element) { k, key in
                    cell(key, layout: layout, width: 0)
                        .modifier(EnterIn(index: k, stamp: stamp))
                }
            }
            .id(stamp)
            .transition(.opacity)
        }
    }

    /// "liked", each playlist's UUID, then "new" (left out while searching, as on lab).
    private func libraryEntries() -> [String] {
        let lib = store.library
        var lists = lib.playlists.filter { query.isEmpty || $0.name.localizedCaseInsensitiveContains(query) }
        if alphabetical { lists.sort { $0.name.localizedStandardCompare($1.name) == .orderedAscending } }
        var keys: [String] = []
        let likedMatches = query.isEmpty || "Liked Songs".localizedCaseInsensitiveContains(query)
        if likedMatches { keys.append("liked") }
        keys += lists.map(\.id.uuidString)
        if query.isEmpty { keys.append("new") }
        return keys
    }

    /// Long press lifts a playlist to drag it to another place, as on lab: only in your own order, not while searching
    /// or filtering (rename and delete are in the playlist page's ••• menu).
    private var reorderable: Bool { !alphabetical && query.isEmpty }

    @ViewBuilder private func cell(_ key: String, layout: Layout, width: CGFloat) -> some View {
        if key == "liked" {
            NavigationLink(value: SongListKind.liked) {
                tile(layout: layout, width: width, title: "Liked Songs", sub: songs(store.likedCount)) {
                    RoundedRectangle(cornerRadius: 12, style: .continuous).fill(Color(hex: 0x5B3CC4))
                        .overlay(Image(systemName: "heart.fill").font(.system(size: layout == .list || layout == .columns ? 20 : 34))
                            .foregroundStyle(Color(hex: 0xE4DEF7)))
                }
            }
            .buttonStyle(DotPressStyle())
        } else if key == "new" {
            // as on lab (openAddMenu): Create, or Import from a Spotify / YouTube Music link
            Menu {
                Button { naming = true } label: { Label("Create a playlist", systemImage: "plus.circle") }
                Button {
                    ui.paths[.library, default: NavigationPath()].append(ImportRoute.playlist)
                } label: { Label("Import a playlist", systemImage: "square.and.arrow.down") }
            } label: {
                tile(layout: layout, width: width, title: "New playlist", sub: "Create or import") {
                    RoundedRectangle(cornerRadius: 12, style: .continuous)
                        .strokeBorder(dot.text2.opacity(0.6), style: StrokeStyle(lineWidth: 1.5, dash: [5, 4]))
                        .overlay(Image(systemName: "plus").font(.system(size: layout == .list || layout == .columns ? 22 : 30)).foregroundStyle(dot.text))
                }
            }
            .buttonStyle(DotPressStyle())
            .accessibilityLabel("Add a playlist")
        } else if let id = UUID(uuidString: key), let list = store.library.playlist(id) {
            let link = NavigationLink(value: list.id) {
                tile(layout: layout, width: width, title: list.name, sub: songs(list.songIDs.count)) {
                    if let first = list.songIDs.first { CoverImage(id: first, radius: 12) } else { DotRaised(radius: 12) }
                }
            }
            .buttonStyle(DotPressStyle())
            if reorderable {
                link
                    .opacity(dragging == list.id ? 0.4 : 1)
                    .onDrag {
                        dragging = list.id
                        return NSItemProvider(object: list.id.uuidString as NSString)
                    }
                    .onDrop(of: [.text], delegate: PlaylistDrop(target: list.id, dragging: $dragging) { moving, index in
                        withAnimation(.spring(duration: 0.3, bounce: 0.1)) { store.update { $0.movePlaylist(moving, to: index) } }
                    } indexOf: { id in store.library.playlists.firstIndex { $0.id == id } })
            } else {
                link
            }
        }
    }

    private func songs(_ n: Int) -> String { n == 1 ? "1 song" : "\(n) songs" }

    /// One playlist in a layout (the look is shared with Offline music, see LibraryTile).
    private func tile<Art: View>(layout: Layout, width: CGFloat, title: String, sub: String,
                                 @ViewBuilder art: () -> Art) -> some View {
        LibraryTile(layout: layout, title: title, sub: sub, art: art())
    }

    // MARK: Profile

    @ViewBuilder private var profilePage: some View {
        HStack(spacing: 4) {
            ForEach(0..<3, id: \.self) { i in
                Button { withAnimation(.spring(duration: 0.34, bounce: 0.18)) { profileTab = i } } label: {
                    Image(systemName: ["text.bubble", "arrow.2.squarepath", "paperplane"][i])
                        .font(.system(size: 17, weight: .semibold))
                        .foregroundStyle(profileTab == i ? dot.text : dot.text2)
                        .frame(width: 60, height: 38)
                        .contentShape(Capsule())
                }
                .buttonStyle(DotPressStyle())
                .accessibilityLabel(["Posts", "Reposts", "Sent"][i])
            }
        }
        .background(SegmentKnob(index: profileTab, count: 3, radius: 19))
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
            case .liked: return store.liked.map(\.id)
            case .downloads: return store.downloads.map(\.id)
            case .history: return store.history.map(\.id)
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
    @Environment(\.dismiss) private var dismiss
    @State private var renaming = false
    @State private var deleting = false
    @State private var newName = ""

    var body: some View {
        if let list = store.library.playlist(id) {
            // Rename and Delete live here (long press in Library now lifts the playlist to reorder it, as on lab)
            SongListPage(title: list.name, ids: list.songIDs, playlist: id,
                         emptyText: "Add songs from their menu: Add to playlist.",
                         trailing: AnyView(
                            Menu {
                                Button { newName = list.name; renaming = true } label: { Label("Rename", systemImage: "pencil") }
                                Button(role: .destructive) { deleting = true } label: { Label("Delete playlist", systemImage: "trash") }
                            } label: {
                                Image(systemName: "ellipsis").font(.system(size: 18, weight: .bold))
                                    .frame(width: 46, height: 46).background(DotRaised(radius: 23))
                            }
                            .accessibilityLabel("More")
                         ))
            .alert("Rename playlist", isPresented: $renaming) {
                TextField("Name", text: $newName)
                Button("Cancel", role: .cancel) {}
                Button("Save") { store.update { $0.renamePlaylist(id, to: newName) } }
            }
            .confirmationDialog("Delete \(list.name)?", isPresented: $deleting, titleVisibility: .visible) {
                Button("Delete playlist", role: .destructive) {
                    dismiss()
                    store.update { $0.deletePlaylist(id) }
                }
            } message: {
                Text("The songs stay in your library.")
            }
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
    var trailing: AnyView? = nil
    @Environment(PlayerEngine.self) private var engine
    @Environment(\.dot) private var dot

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 18) {
                DotHeader(title: title, showsBack: true) { trailing }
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
        .dockCollapsesOnScroll()
        .themePage()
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

private struct CoverWidthKey: PreferenceKey {
    static var defaultValue: CGFloat = 0
    static func reduce(value: inout CGFloat, nextValue: () -> CGFloat) { value = max(value, nextValue()) }
}

/// The first 8 cells of a cover grid come in one after another, 40 ms apart (lab: FadeInDown.delay(k * 40), 260 ms).
/// The raised knob behind one of `count` equal segments of a switch. It glides to the chosen one on the app's own
/// 120 Hz steps (SwiftUI's own clock moved it at half the screen's speed on the 16 Pro Max).
struct SegmentKnob: View {
    let index: Int
    let count: Int
    var spacing: CGFloat = 4
    let radius: CGFloat
    @State private var at = StepSpring()
    @State private var placed = false

    var body: some View {
        GeometryReader { g in
            let w = max(0, (g.size.width - spacing * CGFloat(count - 1)) / CGFloat(max(1, count)))
            DotRaised(radius: radius)
                .frame(width: w, height: g.size.height)
                .modifier(SegmentShift(at: at, step: w + spacing))
        }
        .onChange(of: index, initial: true) { _, i in
            if placed {
                at.glide(to: CGFloat(i), stiffness: 341, damping: 30.3)
            } else {
                at.jump(to: CGFloat(i))
                placed = true
            }
        }
    }
}

private struct SegmentShift: ViewModifier {
    let at: StepSpring
    let step: CGFloat

    func body(content: Content) -> some View {
        content.offset(x: at.value * step)
    }
}

private struct EnterIn: ViewModifier {
    let index: Int
    /// The arrangement this item belongs to (layout, order, filter).
    let stamp: String
    @State private var shown = false
    @Environment(\.accessibilityReduceMotion) private var reduce

    /// When the arrangement on screen was put up. Every item that appears with it comes in, one after another
    /// (before, only the first 8 did, so the lower ones just stood there). An item that appears later, scrolled into
    /// view, is simply there.
    @MainActor private static var arranged: (stamp: String, at: Date) = ("", .distantPast)

    func body(content: Content) -> some View {
        content
            .opacity(shown || reduce ? 1 : 0)
            .offset(y: shown || reduce ? 0 : 12)
            .onAppear {
                guard !shown else { return }
                if Self.arranged.stamp != stamp { Self.arranged = (stamp, Date()) }
                guard !reduce, Date().timeIntervalSince(Self.arranged.at) < 0.5 else {
                    shown = true
                    return
                }
                withAnimation(.easeOut(duration: 0.26).delay(Double(min(index, 18)) * 0.03)) { shown = true }
            }
    }
}

/// Dragging a playlist over another one moves it into that place (the list reorders as the finger goes).
private struct PlaylistDrop: DropDelegate {
    let target: UUID
    @Binding var dragging: UUID?
    let move: (UUID, Int) -> Void
    let indexOf: (UUID) -> Int?

    func dropEntered(info: DropInfo) {
        guard let dragging, dragging != target, let index = indexOf(target) else { return }
        UISelectionFeedbackGenerator().selectionChanged()
        move(dragging, index)
    }

    func dropUpdated(info: DropInfo) -> DropProposal? { DropProposal(operation: .move) }

    func performDrop(info: DropInfo) -> Bool {
        dragging = nil
        return true
    }
}

/// One item in a Library layout, pressed into the page in every layout (14/12, Tyson: all four like Columns).
/// Covers: a big cover, name and line under it. Columns: a small cover and the name. List: cover, name and line in
/// a row. Used by Library's playlists and by Offline music.
struct LibraryTile<Art: View>: View {
    let layout: LibraryView.Layout
    let title: String
    let sub: String
    let art: Art
    @Environment(\.dot) private var dot

    var body: some View {
        switch layout {
        case .covers2, .covers3:
            let big = layout == .covers2
            let pad: CGFloat = big ? 8 : 6
            VStack(alignment: .leading, spacing: 2) {
                Color.clear
                    .aspectRatio(1, contentMode: .fit)
                    .overlay { art }
                    .clipShape(RoundedRectangle(cornerRadius: big ? 14 : 11, style: .continuous))
                Text(title).font(.dot(big ? 19 : 15, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                    .padding(.top, big ? 8 : 6).padding(.horizontal, 4)
                Text(sub).font(.dot(big ? 15 : 13)).foregroundStyle(dot.text2).lineLimit(1).padding(.horizontal, 4)
            }
            .padding(pad)
            .padding(.bottom, 4)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(DotRecessed(radius: big ? 20 : 16))
            .contentShape(Rectangle())
        case .columns:
            HStack(spacing: 10) {
                art.frame(width: 48, height: 48).clipShape(RoundedRectangle(cornerRadius: 9, style: .continuous))
                Text(title).font(.dot(16, bold: true)).foregroundStyle(dot.text).lineLimit(2).multilineTextAlignment(.leading)
                Spacer(minLength: 0)
            }
            .padding(.leading, 6)
            .frame(height: 60)
            .background(DotRecessed(radius: 14))
            .contentShape(Rectangle())
        case .list:
            HStack(spacing: 12) {
                art.frame(width: 56, height: 56).clipShape(RoundedRectangle(cornerRadius: 10, style: .continuous))
                VStack(alignment: .leading, spacing: 2) {
                    Text(title).font(.dot(17, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                    Text(sub).font(.dot(14)).foregroundStyle(dot.text2).lineLimit(1)
                }
                Spacer(minLength: 0)
            }
            .padding(6)
            .background(DotRecessed(radius: 16))
            .contentShape(Rectangle())
        }
    }
}
