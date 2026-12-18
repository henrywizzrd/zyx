import QuartzCore
import SwiftUI
import ZYXCore

/// Home, the main app's layout (src/screens/HomeScreen.tsx on lab) in Dot: your playlists as recessed chips,
/// Recently played, For right now (playlists for this hour of your day), Trending (your country's weekly chart),
/// Top artists, Recommended mixes and Playlist picks, as bento grids. The New / Song / Feed switch sits in the top row
/// and shrinks to a centred pill with only the open side while scrolling down.
struct HomeView: View {
    @Environment(PlayerEngine.self) private var engine
    @Environment(LibraryStore.self) private var store
    @Environment(AccountStore.self) private var account
    @Environment(UIState.self) private var ui
    @Environment(\.dot) private var dot
    @AppStorage("about.country") private var country = ""
    @AppStorage("about.job") private var job = ""
    @AppStorage("home.hidden") private var hidden = ""
    @AppStorage("dockStyle") private var dockStyle = "zyx"
    /// New is the first page the app opens on (18/12, Tyson).
    @State private var page: HomePage = .new
    @State private var trending: HomeData.Trending? = HomeData.cachedTrending
    @State private var moments: [HomeData.Card]?
    @State private var picks: [HomeData.Card] = HomeData.cachedPicks
    @State private var homeSongs: [MusicItem] = []
    @State private var small = false
    @State private var mixes: [Mix] = []
    @State private var mixIndex: Int? = 0
    @State private var artistLimit = 15
    @State private var picksShown = 7
    @State private var pickQuery = 0
    @State private var loadingPicks = false
    @State private var momentQuery = 0
    @State private var loadingMoments = false
    @State private var lastY: CGFloat = 0
    @State private var turnY: CGFloat = 0
    @State private var scrollDir = 0

    private let grid = [GridItem(.flexible(), spacing: 12), GridItem(.flexible(), spacing: 12)]

    var body: some View {
        ZStack(alignment: .top) {
          ScrollViewReader { proxy in
            ScrollView {
                VStack(alignment: .leading, spacing: 26) {
                    Color.clear.frame(height: 58).id("home.top")
                    UpdateBanner()
                    // Song and Feed swap at once: only the switch animates. The swap used to ride the switch's spring,
                    // so both pages faded across each other and the tap felt late (17/12).
                    Group {
                        switch page {
                        case .new: NewView()
                        case .song: songSections
                        case .feed: FeedView()
                        }
                    }
                    .transaction { $0.animation = nil }
                    .onChange(of: page) { from, to in logSwitch(from: from, to: to) }
                }
                .padding(.horizontal, 18)
                .padding(.bottom, dockClearance)
                .background(GeometryReader { g in
                    Color.clear.preference(key: HomeScrollKey.self, value: g.frame(in: .named("home")).minY)
                })
            }
            .coordinateSpace(name: "home")
            .scrollIndicators(.hidden)
            .modifier(HomeScrollReader { scrolled(to: $0) })
            .refreshable { await reload(force: true) }
            // Home tapped in the dock: back to New, at the top
            .onChange(of: ui.homeTaps) { _, _ in
                withAnimation(.spring(duration: 0.34, bounce: 0.1)) {
                    page = .new
                    small = false
                }
                ui.dockCollapsed = false   // lab: Home pressed again scrolls to the top and shows the dock
                withAnimation(.easeOut(duration: 0.35)) { proxy.scrollTo("home.top", anchor: .top) }
            }
          }

            header
        }
        .themePage()
        .toolbar(.hidden, for: .navigationBar)
        .musicDestinations()
        .task { await reload(force: false) }
    }

    // MARK: Header and the New / Song / Feed switch

    private var header: some View {
        ZStack {
            HStack {
                ZyxWordmark()
                Spacer()
                AvatarButton()
            }
            // three sides make the switch wider: nudged right so it clears the wordmark
            HomeSwitch(page: $page, small: small) { withAnimation(HomeSwitch.motion) { small = false } }
                .padding(.leading, small ? 0 : 16)
        }
        .tabHeaderRow()
        .padding(.horizontal, 18)
        .padding(.bottom, 10)
        .background(
            // the page background, fading out at the bottom (in Glass the photo, so the header sits on it)
            ThemeBackground()
                .mask(LinearGradient(stops: [.init(color: .black, location: 0.7), .init(color: .clear, location: 1)],
                                     startPoint: .top, endPoint: .bottom))
                .ignoresSafeArea(edges: .top)
        )
    }

    /// Scrolling down shrinks the switch to the open side; scrolling up (or back near the top) opens it again.
    /// The distance is counted from where the scroll last turned around, not frame by frame: at 120 Hz one frame
    /// moves only a few points, so a per-frame threshold never fired (build 22).
    private func scrolled(to y: CGFloat) {
        let previous = lastY
        let d = y - previous
        lastY = y
        // remember where the scroll last turned around
        if d > 0.5, scrollDir <= 0 { scrollDir = 1; turnY = previous }
        if d < -0.5, scrollDir >= 0 { scrollDir = -1; turnY = previous }
        var shrink = small
        if y < 30 {
            shrink = false
        } else if scrollDir > 0, y - turnY > 14 {
            shrink = true
        } else if scrollDir < 0, turnY - y > 14 {
            shrink = false
        }
        if shrink != small {
            withAnimation(HomeSwitch.motion) { small = shrink }
        }
        if dockStyle == "apple" {
            let collapse = y >= 30 && shrink
            if collapse != ui.dockCollapsed { ui.dockCollapsed = collapse }
        }
    }

    /// Logs the switch between New, Song and Feed, how long after the tap, and how smoothly the next frames came
    /// (17/12: the switch felt late).
    private func logSwitch(from: HomePage, to: HomePage) {
        let since = CACurrentMediaTime() - PressClock.released
        let tap = since < 3 ? " · \(Int((since * 1000).rounded())) ms after the tap" : ""
        Log.add(.ui, "home: \(from.label) → \(to.label)\(tap)")
        HitchWatch.shared.measure("home switch", for: 0.4)
    }

    private func shows(_ key: String) -> Bool { !hidden.split(separator: ",").contains(Substring(key)) }

    // MARK: Sections

    @ViewBuilder private var songSections: some View {
        let lib = store.library
        // nothing imported and nothing played yet: how to bring music in first (mock board H-A v2)
        if OfflineStore.shared.songs.isEmpty, store.history.isEmpty {
            HomeWelcome {
                withAnimation(.spring(duration: 0.34, bounce: 0.1)) { page = .new }
            }
        }
        if shows("playlists") { playlistChips(lib) }
        let history = Array(store.history.prefix(20)).map(\.id)
        if shows("recent"), !history.isEmpty {
            section("Recently played") {
                ScrollView(.horizontal) {
                    LazyHStack(spacing: 12) {
                        ForEach(Array(history.enumerated()), id: \.offset) { index, id in
                            SongMenu(id: id) { tray(id) } primaryAction: { engine.play(history, start: index) }
                        }
                    }
                    .padding(.horizontal, 18)
                    .padding(.vertical, 4)
                }
                .scrollIndicators(.hidden)
                .padding(.horizontal, -18)
            }
            .onAppear { engine.ensureTitles(history) }
        }
        // For right now: the first three (one wide, two small) and See all, as in Trending (14/12, Tyson: no more
        // swiping sideways through pages). A second batch is fetched once so See all has more to show.
        if shows("moments"), let moments, !moments.isEmpty {
            let slot = Moments.now(job: job)
            section("For right now", sub: slot.title) {
                VStack(spacing: 12) {
                    momentCard(moments[0], big: true).frame(height: 170)
                    HStack(spacing: 12) {
                        if moments.count > 1 { momentCard(moments[1], big: false) }
                        if moments.count > 2 { momentCard(moments[2], big: false) } else { Color.clear }
                    }
                    .frame(height: 150)
                    if moments.count > 3 {
                        seeAll(moments.count, CardsRoute(cards: moments, title: "For right now"))
                    }
                }
                .onAppear { if momentQuery < 2 { moreMoments(slot) } }
            }
        }
        if shows("trending"), let trending, trending.songs.count >= 3 { trendingSection(trending) }
        let tops = store.topArtists(days: 365, limit: 50)
        if shows("artists"), !tops.isEmpty { artistsSection(tops) }
        if shows("recommended"), !mixes.isEmpty { recommended }
        // Playlist picks: seven at first, more arrive as you swipe left.
        if shows("picks"), !picks.isEmpty {
            section("Playlist picks") {
                ScrollView(.horizontal) {
                    LazyHStack(alignment: .top, spacing: 12) {
                        let shown = Array(picks.prefix(picksShown))
                        ForEach(Array(shown.enumerated()), id: \.offset) { index, card in
                            pickCard(card)
                                .onAppear { if index >= shown.count - 1 { morePicks() } }
                        }
                    }
                    .padding(.horizontal, 18)
                    .padding(.vertical, 4)
                }
                .scrollIndicators(.hidden)
                .padding(.horizontal, -18)
            }
        }
    }

    private func pickCard(_ card: HomeData.Card) -> some View {
        NavigationLink(value: card.album ? MusicRoute.album(id: card.id, title: card.title) : MusicRoute.playlist(id: card.id, title: card.title)) {
            VStack(alignment: .leading, spacing: 6) {
                RemoteImage(url: card.thumb.flatMap(URL.init(string:)), radius: 14).frame(width: 150, height: 150)
                Text(card.title).font(.dot(17, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                Text(card.subtitle).font(.dot(14)).foregroundStyle(dot.text2).lineLimit(1)
            }
            .frame(width: 150)
            .padding(8)
            .padding(.bottom, 3)
            .background(DotRecessed(radius: 22))
        }
        .buttonStyle(DotPressStyle())
    }

    private func momentCard(_ card: HomeData.Card, big: Bool) -> some View {
        NavigationLink(value: MusicRoute.playlist(id: card.id, title: card.title)) {
            PictureCard(url: card.thumb.flatMap(URL.init(string:)), title: card.title, sub: card.subtitle, big: big)
        }
        .buttonStyle(DotPressStyle())
    }

    private func playlistChips(_ lib: Library) -> some View {
        let lists = Array(lib.playlists.prefix(4))
        let more = lib.playlists.count - lists.count
        return LazyVGrid(columns: grid, spacing: 12) {
            NavigationLink(value: SongListKind.liked) {
                chip(title: "Liked Songs", sub: "\(store.likedCount) songs") {
                    RoundedRectangle(cornerRadius: 12, style: .continuous).fill(Color(hex: 0x2B2346))
                        .overlay(Image(systemName: "heart.fill").font(.system(size: 22)).foregroundStyle(Color(hex: 0xE4DEF7)))
                }
            }
            .buttonStyle(DotPressStyle())
            ForEach(lists) { list in
                NavigationLink(value: list.id) {
                    chip(title: list.name, sub: "\(list.songIDs.count) songs") {
                        if let first = list.songIDs.first { CoverImage(id: first, radius: 12) } else { DotRaised(radius: 12) }
                    }
                }
                .buttonStyle(DotPressStyle())
            }
            Button { ui.tab = .library } label: {
                chip(title: "All playlists", sub: more > 0 ? "+\(more) more" : "Library") {
                    DotRaised(radius: 12).overlay(Image(systemName: "ellipsis").font(.system(size: 18, weight: .bold)).foregroundStyle(dot.text))
                }
            }
            .buttonStyle(DotPressStyle())
        }
    }

    private func chip<Art: View>(title: String, sub: String, @ViewBuilder art: () -> Art) -> some View {
        HStack(spacing: 10) {
            art().frame(width: 52, height: 52)
            VStack(alignment: .leading, spacing: 0) {
                Text(title).font(.dot(17, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                Text(sub).font(.dot(14)).foregroundStyle(dot.text2).lineLimit(1)
            }
            Spacer(minLength: 0)
        }
        .padding(6)
        .background(DotRecessed(radius: 18))
        .contentShape(Rectangle())
    }

    private func tray(_ id: String) -> some View {
        VStack(alignment: .leading, spacing: 6) {
            CoverImage(id: id, radius: 14).frame(width: 136, height: 136)
            Text(store.song(id).title ?? "Loading…").font(.dot(16, bold: true)).foregroundStyle(dot.text).lineLimit(1)
            Text(store.song(id).artist ?? "").font(.dot(14)).foregroundStyle(dot.text2).lineLimit(1)
        }
        .frame(width: 136)
        .padding(8)
        .padding(.bottom, 3)
        .background(DotRecessed(radius: 22))
        .overlay(alignment: .topTrailing) {
            if engine.current == id { Circle().fill(dot.red).frame(width: 8, height: 8).padding(16) }
        }
    }

    private func trendingSection(_ t: HomeData.Trending) -> some View {
        let items = t.songs.map(\.item)
        return section("Trending", sub: "Top songs this week · \(HomeData.regionName(t.region))") {
            HStack(spacing: 12) {
                chartCard(items, 0, big: true)
                VStack(spacing: 12) {
                    chartCard(items, 1, big: false)
                    chartCard(items, 2, big: false)
                }
            }
            .frame(height: 312)
            seeAll(t.songs.count, ChartRoute(songs: t.songs, title: "Trending · \(HomeData.regionName(t.region))"))
        }
    }

    private func chartCard(_ items: [MusicItem], _ i: Int, big: Bool) -> some View {
        let item = items[i]
        return SongMenu(id: item.id, label: {
            PictureCard(url: item.thumbnail ?? StreamResolver.artworkCandidates(id: item.id).first, title: item.title,
                        sub: item.artist ?? "", rank: "#\(i + 1)", big: big, playing: engine.current == item.id)
        }, primaryAction: { engine.play(items: items, start: i) }, item: item)
    }

    /// Top artists: the top artist large with the 2nd and 3rd under it, and See all for the rest (14/12, Tyson: no
    /// more swiping sideways through pages).
    private func artistsSection(_ tops: [(artist: String, plays: Int, seed: String)]) -> some View {
        section("Top artists") {
            VStack(spacing: 12) {
                ArtistCard(name: tops[0].artist, plays: tops[0].plays, seed: tops[0].seed, big: true)
                HStack(spacing: 12) {
                    if tops.count > 1 { ArtistCard(name: tops[1].artist, plays: tops[1].plays, seed: tops[1].seed, big: false) }
                    if tops.count > 2 { ArtistCard(name: tops[2].artist, plays: tops[2].plays, seed: tops[2].seed, big: false) } else { Color.clear.frame(height: 72) }
                }
                if tops.count > 3 { seeAll(tops.count, TopArtistsRoute()) }
            }
        }
    }

    /// Recommended for you: one mix per card, swiped sideways; the dots sit under the picture, and the row that holds
    /// the cards and the dots is pressed into the page. Reaching the end adds more mixes.
    private var recommended: some View {
        section("Recommended for you") {
            VStack(spacing: 10) {
                ScrollView(.horizontal) {
                    LazyHStack(spacing: 0) {
                        ForEach(Array(mixes.enumerated()), id: \.offset) { index, mix in
                            MixCard(title: mix.title, line: mix.line, seed: mix.seed)
                                .containerRelativeFrame(.horizontal)
                                .id(index)
                                .onAppear { if index >= mixes.count - 2 { moreMixes() } }
                        }
                    }
                    .scrollTargetLayout()
                }
                .scrollTargetBehavior(.paging)
                .scrollPosition(id: $mixIndex)
                .scrollIndicators(.hidden)
                .frame(height: 240)
                .clipShape(RoundedRectangle(cornerRadius: 24, style: .continuous))
                pageDots(count: mixes.count, current: mixIndex ?? 0)
            }
            .padding(8)
            .background(DotRecessed(radius: 32))
        }
    }

    private func pageDots(count: Int, current: Int) -> some View {
        let n = min(count, 7)
        let start = max(0, min(current - 3, count - n))
        return HStack(spacing: 6) {
            ForEach(0..<n, id: \.self) { k in
                let on = start + k == current
                Capsule().fill(on ? dot.text : dot.text2.opacity(0.35)).frame(width: on ? 22 : 7, height: 7)
            }
        }
        .frame(height: 16)
        .animation(.easeOut(duration: 0.2), value: current)
    }

    static func chunks<T>(_ items: [T], _ size: Int) -> [[T]] {
        stride(from: 0, to: items.count, by: size).map { Array(items[$0..<min($0 + size, items.count)]) }
    }

    /// The pressed-in "See all N" bar under a section's first cards.
    private func seeAll<Route: Hashable>(_ count: Int, _ route: Route) -> some View {
        NavigationLink(value: route) {
            Text("See all \(count)").font(.dot(17, bold: true)).foregroundStyle(dot.text)
                .frame(maxWidth: .infinity, minHeight: 44).background(DotRecessed(radius: 22))
        }
        .buttonStyle(DotPressStyle())
    }

    private func section<Content: View>(_ title: String, sub: String? = nil, @ViewBuilder content: () -> Content) -> some View {
        VStack(alignment: .leading, spacing: 10) {
            VStack(alignment: .leading, spacing: 0) {
                DotSectionTitle(text: title)
                if let sub { Text(sub).font(.dot(16)).foregroundStyle(dot.text2) }
            }
            content()
        }
    }

    // MARK: Loading

    private func reload(force: Bool) async {
        async let t = HomeData.trending(country: country, account: account)
        async let p = HomeData.picks()
        // Home comes back on screen after every pushed page and this runs again. It used to put back the first
        // few For right now cards, dropping the ones fetched since, so See all vanished (17/12). Now the cards
        // are kept once found (an empty answer is tried again); pull to refresh starts them over.
        let slot = Moments.now(job: job)
        if force || (moments ?? []).isEmpty {
            let fresh = await HomeData.moments(slot)
            moments = fresh
            if force {
                momentQuery = 0
                if !fresh.isEmpty { moreMoments(slot) }
            }
        }
        if let fresh = await t { trending = fresh }
        let freshPicks = await p
        if !freshPicks.isEmpty, picks.count <= freshPicks.count { picks = freshPicks }
        if store.topArtists().isEmpty, homeSongs.isEmpty || force {
            let shelves = (try? await MusicAPI.home()) ?? []
            homeSongs = Array(shelves.flatMap(\.items).filter(\.isPlayable).prefix(12))
            engine.remember(homeSongs)
        }
        if mixes.isEmpty || force {
            mixes = []
            moreMixes()
        }
    }

    /// More mixes: your artists (most played first, then further back), then radios of songs you played,
    /// then YouTube Music's own picks for a new listener. Six at a time.
    private func moreMixes() {
        let have = Set(mixes.map(\.seed))
        var next: [Mix] = []
        for a in store.topArtists(days: 365, limit: 80) where !have.contains(a.seed) && next.count < 6 {
            next.append(Mix(title: "\(a.artist) Mix", line: "Because you listen to \(a.artist)", seed: a.seed))
        }
        if next.count < 6 {
            for play in store.history where next.count < 6 && !have.contains(play.id) && !next.contains(where: { $0.seed == play.id }) {
                let title = store.song(play.id).title ?? "This song"
                next.append(Mix(title: "\(title) Radio", line: "Because you played \(title)", seed: play.id))
            }
        }
        if next.count < 6 {
            for item in homeSongs where !have.contains(item.id) && !next.contains(where: { $0.seed == item.id }) && next.count < 6 {
                next.append(Mix(title: "\(item.title) Radio", line: "Picked for you", seed: item.id))
            }
        }
        if !next.isEmpty { mixes += next }
    }

    private func morePicks() {
        picksShown += 7
        guard picks.count < picksShown, !loadingPicks else { return }
        loadingPicks = true
        let artists = store.topArtists(days: 365, limit: 10).map { "\($0.artist) playlist" }
        let queries = artists + ["playlist nhạc hot", "top hits playlist", "chill playlist", "rap việt playlist",
                                 "lofi playlist", "edm playlist", "kpop playlist", "acoustic playlist", "us uk playlist"]
        Task {
            var tries = 0
            while picks.count < picksShown, tries < 3, pickQuery < queries.count {
                let found = await HomeData.playlists(queries[pickQuery])
                pickQuery += 1
                tries += 1
                picks += found.filter { card in !picks.contains { $0.id == card.id } }
            }
            loadingPicks = false
        }
    }

    private func moreMoments(_ slot: Moments.Slot) {
        guard !loadingMoments else { return }
        let queries = [slot.query + " hay nhất", slot.query + " mới nhất", "tuyển tập " + slot.query, slot.query + " 2026", slot.query + " tiktok"]
        guard momentQuery < queries.count else { return }
        loadingMoments = true
        Task {
            let found = await HomeData.playlists(queries[momentQuery])
            momentQuery += 1
            let fresh = found.filter { card in !(moments ?? []).contains { $0.id == card.id } }
            moments = (moments ?? []) + fresh
            loadingMoments = false
        }
    }
}

struct Mix: Hashable {
    let title: String
    let line: String
    let seed: String
}

/// How far Home is scrolled. iOS 18+: the scroll view's own offset (build 31: the GeometryReader in the content's
/// background stopped reporting while scrolling, so the Song / Feed switch never shrank). iOS 17: that reader.
private struct HomeScrollReader: ViewModifier {
    let changed: (CGFloat) -> Void

    func body(content: Content) -> some View {
        if #available(iOS 18.0, *) {
            content.onScrollGeometryChange(for: CGFloat.self) { $0.contentOffset.y + $0.contentInsets.top } action: { _, y in
                changed(y)
            }
        } else {
            content.onPreferenceChange(HomeScrollKey.self) { changed(-$0) }
        }
    }
}

private struct HomeScrollKey: PreferenceKey {
    static var defaultValue: CGFloat = 0
    static func reduce(value: inout CGFloat, nextValue: () -> CGFloat) { value = nextValue() }
}

/// The three pages of Home, left to right.
enum HomePage: String, CaseIterable {
    case new, song, feed

    var label: String {
        switch self {
        case .new: "New"
        case .song: "Song"
        case .feed: "Feed"
        }
    }

    var symbol: String {
        switch self {
        case .new: "chart.line.uptrend.xyaxis"
        case .song: "music.note"
        case .feed: "text.bubble.fill"
        }
    }
}

/// New / Song / Feed (src/components/HomeSwitcher.tsx on lab): a raised track holding one pressed-in knob, as the
/// dock marks its open tab. The open side shows icon + name on the knob, the others only their icon.
struct HomeSwitch: View {
    @Binding var page: HomePage
    let small: Bool
    let onOpen: () -> Void
    /// Where the knob sits: the open side's frame, measured. It only changes when the open side's frame does, and
    /// every change moves with the switch's motion, so the knob slides straight from one side to the other.
    @State private var knob = CGRect.zero
    @Environment(\.dot) private var dot
    private static let space = "homeSwitch"
    /// One motion for the knob, the sides and the track together, as Lab's switch (240 ms, strong ease-out).
    static let motion = Animation.timingCurve(0.23, 1, 0.32, 1, duration: 0.24)

    var body: some View {
        HStack(spacing: small ? 0 : 2) {
            ForEach(HomePage.allCases, id: \.self) { side($0) }
        }
        .coordinateSpace(.named(Self.space))
        .background(alignment: .topLeading) { knobView }
        .padding(5)
        .background(DotRaised(radius: 26))
        .animation(Self.motion, value: page)
        .animation(Self.motion, value: small)
    }

    // One knob for the whole switch, outside the sides, pressed in like the dock's open tab. It used to follow a
    // matchedGeometryEffect and slid past Feed's edge before settling (18/12).
    @ViewBuilder private var knobView: some View {
        if knob != .zero {
            DotRecessed(radius: 21)
                .environment(\.insideFloatingGlass, true)
                .frame(width: knob.width, height: knob.height)
                .offset(x: knob.minX, y: knob.minY)
        }
    }

    private func side(_ p: HomePage) -> some View {
        let on = page == p
        // shrunk: the closed sides fold to nothing inside the track instead of being taken out of it
        let folded = small && !on
        return Button {
            if small {
                onOpen()
            } else if !on {
                withAnimation(Self.motion) { page = p }
            }
        } label: {
            HStack(spacing: 6) {
                Image(systemName: p.symbol).font(.system(size: 17, weight: .semibold))
                if on {
                    Text(p.label).font(.dot(18, bold: true)).fixedSize()
                        .transition(.opacity)
                }
            }
            .foregroundStyle(on ? dot.text : dot.text2)
            .padding(.horizontal, on ? 14 : 0)
            .frame(width: on ? nil : 42, height: 42)
            .onGeometryChange(for: CGRect.self) { $0.frame(in: .named(Self.space)) } action: { r in
                if on { place(r) }
            }
            .contentShape(Capsule())
        }
        .buttonStyle(DotPressStyle())
        .frame(width: folded ? 0 : nil)
        .opacity(folded ? 0 : 1)
        .clipped()
        .allowsHitTesting(!folded)
        .accessibilityHidden(folded)
        .accessibilityLabel(p.label)
        .accessibilityAddTraits(on ? .isSelected : [])
    }

    /// The first measure places the knob without motion; later ones move it with the switch's motion.
    private func place(_ r: CGRect) {
        guard r != knob else { return }
        if knob == .zero { knob = r } else { withAnimation(Self.motion) { knob = r } }
    }
}

/// A picture card with its words on the picture; the picture is pressed into the page.
struct PictureCard: View {
    let url: URL?
    let title: String
    let sub: String
    var rank: String? = nil
    var big = false
    var playing = false
    @Environment(\.dot) private var dot

    var body: some View {
        ZStack(alignment: .bottomLeading) {
            RemoteImage(url: url, radius: 22)
            LinearGradient(colors: [.clear, .black.opacity(0.6)], startPoint: .center, endPoint: .bottom)
                .clipShape(RoundedRectangle(cornerRadius: 22, style: .continuous))
            VStack(alignment: .leading, spacing: 0) {
                if let rank { Text(rank).font(.dot(15)).foregroundStyle(.white.opacity(0.85)) }
                Text(title).font(.dot(big ? 24 : 18, bold: true)).foregroundStyle(.white).lineLimit(2)
                Text(sub).font(.dot(14)).foregroundStyle(.white.opacity(0.85)).lineLimit(1)
            }
            .padding(12)
            RoundedRectangle(cornerRadius: 22, style: .continuous)
                .strokeBorder(.black.opacity(0.25), lineWidth: 1)
        }
        .overlay(alignment: .topTrailing) {
            if playing { Circle().fill(dot.red).frame(width: 9, height: 9).padding(12) }
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
    }
}

/// A Top artists card: the artist's photo (looked up once by name), plays in the last 30 days, a mix button.
struct ArtistCard: View {
    let name: String
    let plays: Int
    let seed: String
    let big: Bool
    @Environment(PlayerEngine.self) private var engine
    @Environment(\.dot) private var dot
    @State private var artist: MusicItem?

    var body: some View {
        Group {
            if big {
                ZStack(alignment: .bottomLeading) {
                    photo(radius: 24)
                    LinearGradient(colors: [.clear, .black.opacity(0.6)], startPoint: .center, endPoint: .bottom)
                        .clipShape(RoundedRectangle(cornerRadius: 24, style: .continuous))
                    HStack(alignment: .bottom, spacing: 10) {
                        VStack(alignment: .leading, spacing: 0) {
                            Text(name).font(.dot(28, bold: true)).foregroundStyle(.white).lineLimit(1)
                            Text("\(plays) plays in 30 days").font(.dot(15)).foregroundStyle(.white.opacity(0.85))
                        }
                        Spacer()
                        if let artist {
                            NavigationLink(value: MusicRoute.artist(id: artist.id, name: name)) {
                                Text("Open").font(.dot(17, bold: true)).foregroundStyle(dot.text)
                                    .padding(.horizontal, 16).frame(height: 44).background(DotRaised(radius: 22))
                            }
                            .buttonStyle(DotPressStyle())
                        }
                        DotRoundButton(symbol: "play.fill", label: "Play \(name) mix") { engine.startMix(seed: seed) }
                    }
                    .padding(14)
                }
                .frame(height: 220)
            } else {
                Button { engine.startMix(seed: seed) } label: {
                    HStack(spacing: 10) {
                        photo(radius: 26).frame(width: 52, height: 52)
                        VStack(alignment: .leading, spacing: 0) {
                            Text(name).font(.dot(17, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                            Text("\(plays) plays").font(.dot(14)).foregroundStyle(dot.text2)
                        }
                        Spacer(minLength: 0)
                    }
                    .padding(10)
                    .background(DotRaised(radius: 22))
                }
                .buttonStyle(DotPressStyle())
            }
        }
        .task(id: name) { artist = await ArtistLookup.shared.find(name) }
    }

    @ViewBuilder private func photo(radius: CGFloat) -> some View {
        if let url = artist?.thumbnail {
            RemoteImage(url: url, radius: radius)
        } else {
            CoverImage(id: seed, radius: radius)
        }
    }
}

/// Artist pages found by name, kept for the session (Top artists only has names from the play log).
@MainActor
final class ArtistLookup {
    static let shared = ArtistLookup()
    private var found: [String: MusicItem] = [:]

    func find(_ name: String) async -> MusicItem? {
        if let hit = found[name] { return hit }
        guard let results = try? await MusicAPI.search(name) else { return nil }
        let a = results.artists.first ?? (results.top?.kind == .artist ? results.top : nil)
        if let a { found[name] = a }
        return a
    }
}

/// A mix card: its title and why it is here over the seed song's cover; Play starts the song, then its radio.
struct MixCard: View {
    let title: String
    let line: String
    let seed: String
    @Environment(PlayerEngine.self) private var engine

    var body: some View {
        ZStack {
            CoverImage(id: seed, radius: 24)
            Rectangle().fill(.black.opacity(0.35)).clipShape(RoundedRectangle(cornerRadius: 24, style: .continuous))
            VStack(spacing: 2) {
                Text(title).font(.dot(30, bold: true)).foregroundStyle(.white).lineLimit(1).minimumScaleFactor(0.6)
                Text(line).font(.dot(16)).foregroundStyle(.white.opacity(0.85)).lineLimit(1)
                Spacer()
                DotPillButton(title: "Play", symbol: "play.fill") { engine.startMix(seed: seed) }
            }
            .padding(.vertical, 22)
            .padding(.horizontal, 16)
        }
    }
}

/// Pages that slide sideways and settle one at a time; the last page coming into view asks for more.
struct PagedRow<Item, Page: View>: View {
    let pages: [Item]
    var onEnd: () -> Void = {}
    @ViewBuilder let page: (Item) -> Page

    var body: some View {
        ScrollView(.horizontal) {
            LazyHStack(alignment: .top, spacing: 12) {
                ForEach(Array(pages.enumerated()), id: \.offset) { index, item in
                    page(item)
                        .containerRelativeFrame(.horizontal)
                        .onAppear { if index >= pages.count - 1 { onEnd() } }
                }
            }
            .scrollTargetLayout()
        }
        .contentMargins(.horizontal, 18, for: .scrollContent)
        .scrollTargetBehavior(.viewAligned)
        .scrollIndicators(.hidden)
        .padding(.horizontal, -18)
    }
}

/// For right now's See all: every playlist found for this hour, two to a row.
struct CardsRoute: Hashable {
    let cards: [HomeData.Card]
    let title: String
}

struct CardGridView: View {
    let route: CardsRoute
    @Environment(\.dot) private var dot

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 14) {
                DotHeader(title: route.title, showsBack: true)
                LazyVGrid(columns: [GridItem(.flexible(), spacing: 12), GridItem(.flexible(), spacing: 12)], spacing: 12) {
                    ForEach(route.cards, id: \.id) { card in
                        NavigationLink(value: MusicRoute.playlist(id: card.id, title: card.title)) {
                            PictureCard(url: card.thumb.flatMap(URL.init(string:)), title: card.title, sub: card.subtitle, big: false)
                                .frame(height: 150)
                        }
                        .buttonStyle(DotPressStyle())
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
    }
}

/// Top artists' See all: up to fifty from the last year, two to a row.
struct TopArtistsRoute: Hashable {}

struct TopArtistsView: View {
    @Environment(LibraryStore.self) private var store
    @Environment(\.dot) private var dot

    var body: some View {
        let tops = store.topArtists(days: 365, limit: 50)
        ScrollView {
            VStack(alignment: .leading, spacing: 14) {
                DotHeader(title: "Top artists", showsBack: true)
                LazyVGrid(columns: [GridItem(.flexible(), spacing: 12), GridItem(.flexible(), spacing: 12)], spacing: 12) {
                    ForEach(Array(tops.enumerated()), id: \.offset) { _, top in
                        ArtistCard(name: top.artist, plays: top.plays, seed: top.seed, big: false)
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
    }
}

/// A full chart (Trending's See all).
struct ChartRoute: Hashable {
    let songs: [HomeData.ChartSong]
    let title: String
}

struct ChartListView: View {
    let route: ChartRoute
    @Environment(PlayerEngine.self) private var engine
    @Environment(\.dot) private var dot

    var body: some View {
        let items = route.songs.map(\.item)
        ScrollView {
            VStack(alignment: .leading, spacing: 14) {
                DotHeader(title: route.title, showsBack: true)
                DotPillButton(title: "Play", symbol: "play.fill") { engine.play(items: items) }
                LazyVStack(spacing: 0) {
                    ForEach(Array(items.enumerated()), id: \.offset) { index, item in
                        HStack(spacing: 10) {
                            Text("\(index + 1)").font(.dot(16, bold: true)).foregroundStyle(dot.text2).frame(width: 28)
                            MusicRow(item: item) { engine.play(items: items, start: index) }
                        }
                    }
                }
            }
            .padding(.horizontal, 20)
            .padding(.bottom, dockClearance)
        }
        .scrollIndicators(.hidden)
        .themePage()
        .toolbar(.hidden, for: .navigationBar)
    }
}
