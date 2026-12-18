import SwiftUI

// The pages behind the New tab: one See all page per section, each with its own layout (mock boards 17-22), and the
// artist page (board 23). Lists load 20 at a time from the RPC new_list as the user scrolls to the end.

enum NewListKind: String, Hashable {
    case songs, artists, rising, newToday = "new", world, shared
}

struct NewListRoute: Hashable {
    let kind: NewListKind
    let source: NewSource
    let region: String
}

struct NewArtistRoute: Hashable, Identifiable {
    let name: String
    let appleId: String?
    var id: String { name }
}

// MARK: See all

struct NewListView: View {
    let route: NewListRoute
    @Environment(AccountStore.self) private var account
    @Environment(\.dot) private var dot
    @State private var songs: [NewTab.Song] = []
    @State private var artists: [NewTab.Artist] = []
    @State private var shared: [NewTab.Shared] = []
    @State private var world: [NewTab.World] = []
    @State private var loading = false
    @State private var done = false
    @State private var failed = false
    @State private var picked: NewPick?
    @State private var artist: NewArtistRoute?

    private static let page = 20

    var body: some View {
        ScrollView {
            LazyVStack(alignment: .leading, spacing: 16) {
                DotHeader(title: heading, showsBack: true)
                Text(subheading).font(.dot(14)).foregroundStyle(dot.text2).padding(.top, -10)
                content
                footer
            }
            .padding(.horizontal, 18)
            .padding(.bottom, dockClearance)
        }
        .scrollIndicators(.hidden)
        .themePage()
        .toolbar(.hidden, for: .navigationBar)
        .task { await more() }
        .newSongSheet($picked, artist: $artist)
    }

    private var country: String { NewSource.countryName(route.region) }

    private var heading: String {
        switch route.kind {
        case .songs: "Top songs"
        case .artists: "Top artists"
        case .rising: "Rising fast"
        case .newToday: "New today"
        case .world: "#1 around the world"
        case .shared: "Most shared on ZYX"
        }
    }

    private var subheading: String {
        switch route.kind {
        case .songs: "\(country) · \(route.source.chartName)"
        case .artists: "\(country) · most songs on Apple Music's top 100"
        case .rising: "\(country) · biggest climbs since yesterday"
        case .newToday: "\(country) · just entered the chart"
        case .world: "\(world.count) countries · \(route.source.chartName)"
        case .shared: "From the Feed this week"
        }
    }

    @ViewBuilder private var content: some View {
        switch route.kind {
        case .songs: songsPage
        case .artists: artistsPage
        case .rising: risingPage
        case .newToday: newPage
        case .world: worldPage
        case .shared: sharedPage
        }
    }

    /// Loads the next 20 when the end of the list comes into view; at the end, a line that says so.
    @ViewBuilder private var footer: some View {
        if failed {
            Button("Couldn't load. Try again") { failed = false; Task { await more() } }
                .font(.dot(15, bold: true)).foregroundStyle(dot.text)
                .frame(maxWidth: .infinity, minHeight: 52)
        } else if !done {
            HStack(spacing: 10) {
                ProgressView()
                Text("Loading 20 more").font(.dot(15)).foregroundStyle(dot.text2)
            }
            .frame(maxWidth: .infinity, minHeight: 52)
            .onAppear { Task { await more() } }
        } else if route.kind == .songs, songs.count > 3 {
            VStack(alignment: .leading, spacing: 4) {
                Text("That's the top \(songs.count) for \(country)").font(.dot(18, bold: true)).foregroundStyle(dot.text)
                Text("The chart stops here. See what's #1 in other countries:").font(.dot(14)).foregroundStyle(dot.text2)
                NavigationLink(value: NewListRoute(kind: .world, source: route.source, region: route.region)) {
                    Text("#1 around the world").font(.dot(16, bold: true)).foregroundStyle(dot.text)
                        .frame(maxWidth: .infinity, minHeight: 44).background(DotRecessed(radius: 22))
                }
                .buttonStyle(DotPressStyle())
                .padding(.top, 6)
            }
            .padding(16)
            .background(DotRaised(radius: 22))
        }
    }

    // MARK: Top songs: #1 poster, #2-#3 side by side, then the list

    @ViewBuilder private var songsPage: some View {
        if let first = songs.first {
            Button { picked = NewPick(first, source: route.source) } label: { poster(first) }
                .buttonStyle(DotPressStyle())
        }
        if songs.count > 1 {
            HStack(alignment: .top, spacing: 10) {
                ForEach(songs.dropFirst().prefix(2)) { song in
                    Button { picked = NewPick(song, source: route.source) } label: { pairCard(song) }
                        .buttonStyle(DotPressStyle())
                }
            }
        }
        ForEach(songs.dropFirst(3)) { song in
            Button { picked = NewPick(song, source: route.source) } label: {
                NewListRow(rank: song.rank, art: song.artworkURL, round: false, title: song.title,
                           sub: song.artist ?? "", change: song.change)
            }
            .buttonStyle(DotPressStyle())
        }
    }

    private func poster(_ song: NewTab.Song) -> some View {
        VStack(alignment: .leading, spacing: 12) {
            RemoteImage(url: song.artworkURL, radius: 20).frame(height: 250)
            HStack(alignment: .lastTextBaseline, spacing: 14) {
                Text("1").font(.dot(88, bold: true)).foregroundStyle(dot.text)
                VStack(alignment: .leading, spacing: 2) {
                    Text(song.title).font(.dot(24, bold: true)).foregroundStyle(dot.text).lineLimit(2)
                    Text(NewSource.byline(song)).font(.dot(15)).foregroundStyle(dot.text2).lineLimit(1)
                }
            }
            .padding(.horizontal, 6)
        }
        .padding(10)
        .background(DotRaised(radius: 28))
    }

    private func pairCard(_ song: NewTab.Song) -> some View {
        VStack(alignment: .leading, spacing: 8) {
            RemoteImage(url: song.artworkURL, radius: 14).aspectRatio(1, contentMode: .fit)
            HStack(alignment: .lastTextBaseline, spacing: 8) {
                Text("\(song.rank)").font(.dot(44, bold: true)).foregroundStyle(dot.text)
                VStack(alignment: .leading, spacing: 0) {
                    Text(song.title).font(.dot(15, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                    Text(song.artist ?? "").font(.dot(13)).foregroundStyle(dot.text2).lineLimit(1)
                }
            }
            .padding(.horizontal, 4)
        }
        .padding(8)
        .frame(maxWidth: .infinity)
        .background(DotRaised(radius: 22))
    }

    // MARK: Top artists: #1 in the spotlight

    @ViewBuilder private var artistsPage: some View {
        if let first = artists.first {
            NavigationLink(value: NewArtistRoute(name: first.name, appleId: first.artistId)) { spotlight(first) }
                .buttonStyle(DotPressStyle())
        }
        if artists.count > 1 {
            HStack(alignment: .top, spacing: 10) {
                ForEach(Array(artists.dropFirst().prefix(2).enumerated()), id: \.offset) { index, artist in
                    NavigationLink(value: NewArtistRoute(name: artist.name, appleId: artist.artistId)) {
                        artistCard(artist, rank: index + 2)
                    }
                    .buttonStyle(DotPressStyle())
                }
            }
        }
        ForEach(Array(artists.dropFirst(3).enumerated()), id: \.offset) { index, artist in
            NavigationLink(value: NewArtistRoute(name: artist.name, appleId: artist.artistId)) {
                NewListRow(rank: index + 4, art: artist.artworkURL, round: true, title: artist.name,
                           sub: "\(artist.songs) songs in top 100 · best #\(artist.best)")
            }
            .buttonStyle(DotPressStyle())
        }
    }

    private func spotlight(_ artist: NewTab.Artist) -> some View {
        VStack(spacing: 10) {
            ZStack(alignment: .topTrailing) {
                RemoteImage(url: artist.artworkURL, radius: 80)
                    .frame(width: 160, height: 160)
                    .padding(6)
                    .overlay(Circle().stroke(dot.text, lineWidth: 2))
                Text("1").font(.dot(20, bold: true)).foregroundStyle(dot.bg)
                    .frame(width: 44, height: 44).background(Circle().fill(dot.text))
            }
            Text(artist.name).font(.dot(30, bold: true)).foregroundStyle(dot.text).multilineTextAlignment(.center)
            HStack(spacing: 8) {
                stat("\(artist.songs)", "songs in top 100")
                stat("#\(artist.best)", "highest song")
            }
            VStack(spacing: 6) {
                ForEach(artist.titles?.prefix(3).map { $0 } ?? [], id: \.id) { song in
                    HStack(spacing: 10) {
                        Text("#\(song.rank)").font(.dot(14, bold: true)).foregroundStyle(dot.text2).frame(width: 36, alignment: .leading)
                        RemoteImage(url: song.artworkURL, radius: 8).frame(width: 36, height: 36)
                        Text(song.title).font(.dot(15, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                        Spacer(minLength: 0)
                    }
                }
            }
            .padding(.top, 4)
        }
        .padding(.horizontal, 18)
        .padding(.vertical, 20)
        .frame(maxWidth: .infinity)
        .background(DotRaised(radius: 32))
    }

    private func stat(_ value: String, _ label: String) -> some View {
        VStack(spacing: 0) {
            Text(value).font(.dot(20, bold: true)).foregroundStyle(dot.text)
            Text(label).font(.dot(12)).foregroundStyle(dot.text2)
        }
        .padding(.horizontal, 12)
        .padding(.vertical, 8)
        .background(DotRecessed(radius: 16))
    }

    private func artistCard(_ artist: NewTab.Artist, rank: Int) -> some View {
        VStack(spacing: 6) {
            ZStack(alignment: .topTrailing) {
                RemoteImage(url: artist.artworkURL, radius: 48).frame(width: 96, height: 96)
                Text("\(rank)").font(.dot(14, bold: true)).foregroundStyle(dot.bg)
                    .frame(width: 30, height: 30).background(Circle().fill(dot.text))
            }
            Text(artist.name).font(.dot(17, bold: true)).foregroundStyle(dot.text).lineLimit(1)
            Text("\(artist.songs) songs in top 100").font(.dot(13)).foregroundStyle(dot.text2)
        }
        .padding(14)
        .frame(maxWidth: .infinity)
        .background(DotRaised(radius: 24))
    }

    // MARK: Rising fast: the climb is the headline

    @ViewBuilder private var risingPage: some View {
        if let first = songs.first {
            Button { picked = NewPick(first, source: route.source) } label: {
                HStack(spacing: 14) {
                    RemoteImage(url: first.artworkURL, radius: 18).frame(width: 120, height: 120)
                    VStack(alignment: .leading, spacing: 4) {
                        Text("+\(first.change ?? 0)").font(.dot(64, bold: true)).foregroundStyle(Color(hex: 0x2F7D4B))
                        Text(first.title).font(.dot(20, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                        Text(climb(first)).font(.dot(14)).foregroundStyle(dot.text2).lineLimit(1)
                    }
                    Spacer(minLength: 0)
                }
                .padding(16)
                .background(DotRaised(radius: 28))
            }
            .buttonStyle(DotPressStyle())
        }
        ForEach(songs.dropFirst()) { song in
            Button { picked = NewPick(song, source: route.source) } label: {
                HStack(spacing: 12) {
                    Text("+\(song.change ?? 0)").font(.dot(24, bold: true)).foregroundStyle(Color(hex: 0x2F7D4B))
                        .frame(width: 60, alignment: .trailing)
                    RemoteImage(url: song.artworkURL, radius: 10).frame(width: 46, height: 46)
                    VStack(alignment: .leading, spacing: 2) {
                        Text(song.title).font(.dot(16, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                        Text(climb(song)).font(.dot(13)).foregroundStyle(dot.text2).lineLimit(1)
                    }
                    Spacer(minLength: 0)
                }
                .padding(8)
                .background(DotRaised(radius: 16))
            }
            .buttonStyle(DotPressStyle())
        }
    }

    private func climb(_ song: NewTab.Song) -> String {
        let from = song.from.map { "#\($0) → " } ?? ""
        return "\(song.artist ?? "") · \(from)#\(song.rank)"
    }

    // MARK: New today: highest debut first

    @ViewBuilder private var newPage: some View {
        if let first = songs.first {
            Button { picked = NewPick(first, source: route.source) } label: {
                ZStack(alignment: .bottom) {
                    RemoteImage(url: first.artworkURL, radius: 28).frame(height: 300)
                    HStack {
                        VStack(alignment: .leading, spacing: 0) {
                            Text("Highest debut").font(.dot(13)).foregroundStyle(dot.text2)
                            Text(first.title).font(.dot(20, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                            Text(first.artist ?? "").font(.dot(14)).foregroundStyle(dot.text2).lineLimit(1)
                        }
                        Spacer(minLength: 8)
                        VStack(alignment: .trailing, spacing: 0) {
                            Text("in at").font(.dot(13)).foregroundStyle(dot.text2)
                            Text("#\(first.rank)").font(.dot(34, bold: true)).foregroundStyle(dot.text)
                        }
                    }
                    .padding(.horizontal, 14)
                    .padding(.vertical, 12)
                    .background(RoundedRectangle(cornerRadius: 20).fill(dot.bg.opacity(0.94)))
                    .padding(12)
                }
            }
            .buttonStyle(DotPressStyle())
        }
        LazyVGrid(columns: [GridItem(.flexible(), spacing: 10), GridItem(.flexible(), spacing: 10)], spacing: 10) {
            ForEach(songs.dropFirst()) { song in
                Button { picked = NewPick(song, source: route.source) } label: {
                    VStack(alignment: .leading, spacing: 6) {
                        RemoteImage(url: song.artworkURL, radius: 14).aspectRatio(1, contentMode: .fit)
                        Text(song.title).font(.dot(15, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                        Text("in at #\(song.rank) · \(song.artist ?? "")").font(.dot(13)).foregroundStyle(dot.text2).lineLimit(1)
                    }
                    .padding(8)
                    .background(DotRaised(radius: 20))
                }
                .buttonStyle(DotPressStyle())
            }
        }
    }

    // MARK: #1 around the world: your country, then by continent

    @ViewBuilder private var worldPage: some View {
        if let mine = world.first(where: { $0.region == route.region }) {
            Button { picked = NewPick(mine, source: route.source) } label: {
                HStack(spacing: 14) {
                    RemoteImage(url: mine.artworkURL, radius: 18).frame(width: 110, height: 110)
                    VStack(alignment: .leading, spacing: 2) {
                        Text("#1 where you are · \(country)").font(.dot(13)).foregroundStyle(dot.text2)
                        Text(mine.title).font(.dot(21, bold: true)).foregroundStyle(dot.text).lineLimit(2)
                        Text(mine.artist ?? "").font(.dot(14)).foregroundStyle(dot.text2).lineLimit(1)
                    }
                    Spacer(minLength: 0)
                }
                .padding(12)
                .background(DotRaised(radius: 28))
            }
            .buttonStyle(DotPressStyle())
        }
        ForEach(NewContinent.allCases, id: \.self) { continent in
            let items = world.filter { NewContinent.of($0.region) == continent && $0.region != route.region }
                .sorted { NewSource.countryName($0.region) < NewSource.countryName($1.region) }
            if !items.isEmpty {
                VStack(alignment: .leading, spacing: 10) {
                    HStack(alignment: .lastTextBaseline) {
                        Text(continent.rawValue).font(.dot(22, bold: true)).foregroundStyle(dot.text)
                        Spacer()
                        Text("\(items.count) countries").font(.dot(14)).foregroundStyle(dot.text2)
                    }
                    LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: 8), count: 3), spacing: 8) {
                        ForEach(items, id: \.region) { item in
                            Button { picked = NewPick(item, source: route.source) } label: { worldTile(item) }
                                .buttonStyle(DotPressStyle())
                        }
                    }
                }
            }
        }
    }

    private func worldTile(_ item: NewTab.World) -> some View {
        VStack(alignment: .leading, spacing: 6) {
            Text(NewSource.countryName(item.region)).font(.dot(12, bold: true)).foregroundStyle(dot.text2).lineLimit(1)
            RemoteImage(url: item.artworkURL, radius: 12).aspectRatio(1, contentMode: .fit)
            Text(item.title).font(.dot(14, bold: true)).foregroundStyle(dot.text).lineLimit(1)
            Text(item.artist ?? "").font(.dot(12)).foregroundStyle(dot.text2).lineLimit(1)
        }
        .padding(8)
        .background(DotRaised(radius: 18))
    }

    // MARK: Most shared on ZYX

    @ViewBuilder private var sharedPage: some View {
        if let first = shared.first {
            Button { picked = NewPick(first) } label: {
                VStack(alignment: .leading, spacing: 12) {
                    HStack(spacing: 14) {
                        RemoteImage(url: first.artworkURL, radius: 16).frame(width: 96, height: 96)
                        VStack(alignment: .leading, spacing: 2) {
                            Text(first.title ?? "").font(.dot(22, bold: true)).foregroundStyle(dot.text).lineLimit(2)
                            Text(first.artist ?? "").font(.dot(14)).foregroundStyle(dot.text2).lineLimit(1)
                        }
                        Spacer(minLength: 0)
                    }
                    HStack(alignment: .lastTextBaseline, spacing: 8) {
                        Text("\(first.shares)").font(.dot(56, bold: true)).foregroundStyle(dot.text)
                        Text(first.shares == 1 ? "share this week" : "shares this week").font(.dot(16)).foregroundStyle(dot.text2)
                    }
                    Text("Shared songs open in YouTube Music").font(.dot(14)).foregroundStyle(dot.text2)
                        .padding(.horizontal, 12).padding(.vertical, 10)
                        .frame(maxWidth: .infinity, alignment: .leading)
                        .background(DotRecessed(radius: 16))
                }
                .padding(16)
                .background(DotRaised(radius: 28))
            }
            .buttonStyle(DotPressStyle())
        }
        ForEach(Array(shared.dropFirst().enumerated()), id: \.offset) { index, item in
            Button { picked = NewPick(item) } label: {
                HStack(spacing: 12) {
                    Text("\(index + 2)").font(.dot(15, bold: true)).foregroundStyle(dot.text2).frame(width: 28)
                    RemoteImage(url: item.artworkURL, radius: 10).frame(width: 46, height: 46)
                    VStack(alignment: .leading, spacing: 2) {
                        Text(item.title ?? "").font(.dot(16, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                        Text(item.artist ?? "").font(.dot(13)).foregroundStyle(dot.text2).lineLimit(1)
                    }
                    Spacer(minLength: 0)
                    VStack(alignment: .trailing, spacing: 0) {
                        Text("\(item.shares)").font(.dot(18, bold: true)).foregroundStyle(dot.text)
                        Text("shares").font(.dot(11)).foregroundStyle(dot.text2)
                    }
                    .padding(.trailing, 10)
                }
                .padding(6)
                .background(DotRaised(radius: 16))
            }
            .buttonStyle(DotPressStyle())
        }
    }

    // MARK: Loading

    private var loaded: Int {
        switch route.kind {
        case .songs, .rising, .newToday: songs.count
        case .artists: artists.count
        case .shared: shared.count
        case .world: world.count
        }
    }

    private func more() async {
        guard !loading, !done else { return }
        loading = true
        defer { loading = false }
        do {
            if route.kind == .world {
                let data = try await account.api("rest/v1/rpc/new_world", body: ["p_source": route.source.rawValue])
                world = try NewTab.decoder.decode([NewTab.World].self, from: data)
                done = true
                Log.add(.net, "new: #1 in \(world.count) countries")
                return
            }
            let body: [String: Any] = ["p_source": route.source.rawValue, "p_region": route.region,
                                       "p_kind": route.kind.rawValue, "p_offset": loaded, "p_limit": Self.page]
            let data = try await account.api("rest/v1/rpc/new_list", body: body)
            let got: Int
            switch route.kind {
            case .artists:
                let page = try NewTab.decoder.decode([NewTab.Artist].self, from: data)
                artists += page
                got = page.count
            case .shared:
                let page = try NewTab.decoder.decode([NewTab.Shared].self, from: data)
                shared += page
                got = page.count
            default:
                let page = try NewTab.decoder.decode([NewTab.Song].self, from: data)
                let known = Set(songs.map(\.id))
                songs += page.filter { !known.contains($0.id) }
                got = page.count
            }
            if got < Self.page { done = true }
            Log.add(.net, "new: \(route.kind.rawValue) +\(got) (now \(loaded))")
        } catch {
            if Task.isCancelled { return }
            failed = true
            Log.add(.net, "new: \(route.kind.rawValue) list failed: \(error.localizedDescription)")
        }
    }
}

/// Continents for #1 around the world, in the order they are shown.
enum NewContinent: String, CaseIterable {
    case asia = "Asia"
    case americas = "Americas"
    case europe = "Europe"
    case middleEastAfrica = "Middle East and Africa"
    case oceania = "Oceania"

    static func of(_ region: String) -> NewContinent {
        switch region {
        case "VN", "KR", "JP", "IN", "ID", "TH", "PH", "MY", "SG", "TW", "HK": .asia
        case "AU", "NZ": .oceania
        case "US", "CA", "BR", "MX", "AR", "CL", "CO", "PE", "EC", "BO", "PY", "UY", "CR", "PA", "GT", "HN", "NI", "SV", "DO": .americas
        case "TR", "IL", "SA", "AE", "EG", "ZA", "NG", "KE": .middleEastAfrica
        default: .europe
        }
    }
}

// MARK: Artist page

/// An artist from Apple Music: their songs on today's charts (RPC new_artist), and their top songs and releases from
/// Apple's public iTunes Search API (no key; about 20 calls a minute per device, so each artist is fetched once and
/// kept for the session). There is no artist photo without a paid Apple Music API key: the newest artwork stands in.
struct NewArtistView: View {
    let route: NewArtistRoute
    @Environment(AccountStore.self) private var account
    @Environment(\.dot) private var dot
    @Environment(\.openURL) private var openURL
    @AppStorage("about.country") private var country = ""
    @State private var info: NewArtistInfo?
    @State private var picked: NewPick?
    @State private var artist: NewArtistRoute?

    @MainActor private static var cache: [String: NewArtistInfo] = [:]

    private var region: String { NewSource.region(country) }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 22) {
                cover
                VStack(alignment: .leading, spacing: 22) {
                    nameBlock
                    stats
                    openButton
                    if let charts = info?.charts, !charts.isEmpty { chartSection(charts) }
                    if let songs = info?.songs, !songs.isEmpty { songSection(songs) }
                    if let albums = info?.albums, !albums.isEmpty { albumSection(albums) }
                    if info == nil { ProgressView().frame(maxWidth: .infinity, minHeight: 120) }
                    Text("Artist info from Apple Music. Songs open outside ZYX.")
                        .font(.dot(13)).foregroundStyle(dot.text2).frame(maxWidth: .infinity)
                }
                .padding(.horizontal, 18)
                .padding(.top, -120)
            }
            .padding(.bottom, dockClearance)
        }
        .scrollIndicators(.hidden)
        .ignoresSafeArea(edges: .top)
        .overlay(alignment: .topLeading) { DotHeader(title: "", showsBack: true).padding(.horizontal, 18) }
        .themePage()
        .toolbar(.hidden, for: .navigationBar)
        .task { await load() }
        .newSongSheet($picked, artist: $artist)
    }

    private var cover: some View {
        RemoteImage(url: info?.heroArt, radius: 0)
            .frame(height: 420)
            .frame(maxWidth: .infinity)
            .clipped()
            .overlay {
                LinearGradient(colors: [dot.bg.opacity(0), dot.bg], startPoint: .center, endPoint: .bottom)
            }
    }

    private var nameBlock: some View {
        VStack(alignment: .leading, spacing: 2) {
            Text(["Artist", info?.genre].compactMap { $0 }.joined(separator: " · "))
                .font(.dot(13, bold: true)).foregroundStyle(dot.text2)
            Text(route.name).font(.dot(46, bold: true)).foregroundStyle(dot.text).lineLimit(2).minimumScaleFactor(0.6)
        }
    }

    @ViewBuilder private var stats: some View {
        if let charts = info?.charts, !charts.isEmpty {
            let here = charts.filter { $0.region == region }.map(\.rank).min()
            let countries = Set(charts.map(\.region)).count
            let songs = Set(charts.map(\.id)).count
            HStack(spacing: 8) {
                if let here { stat("#\(here)", "in \(NewSource.countryName(region)) today") }
                stat("\(songs)", songs == 1 ? "song on charts" : "songs on charts")
                stat("\(countries)", countries == 1 ? "country" : "countries")
            }
        }
    }

    private func stat(_ value: String, _ label: String) -> some View {
        VStack(alignment: .leading, spacing: 0) {
            Text(value).font(.dot(22, bold: true)).foregroundStyle(dot.text)
            Text(label).font(.dot(12)).foregroundStyle(dot.text2).lineLimit(2)
        }
        .padding(.horizontal, 12)
        .padding(.vertical, 10)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(DotRecessed(radius: 16))
    }

    @ViewBuilder private var openButton: some View {
        if let link = info?.link {
            Button {
                Log.add(.ui, "new: artist opened in Apple Music")
                openURL(link)
            } label: {
                Text("Open in Apple Music").font(.dot(17, bold: true)).foregroundStyle(dot.bg)
                    .frame(maxWidth: .infinity, minHeight: 50)
                    .background(Capsule().fill(dot.text))
            }
            .buttonStyle(DotPressStyle())
        }
    }

    private func chartSection(_ charts: [NewArtistInfo.Chart]) -> some View {
        VStack(alignment: .leading, spacing: 10) {
            DotSectionTitle(text: "On the charts today")
            ForEach(charts.prefix(8), id: \.key) { entry in
                Button {
                    if let link = URL(string: entry.link ?? "") {
                        picked = NewPick(title: entry.title, artist: entry.artist, artistId: nil, art: entry.artworkURL, link: link, source: .apple)
                    }
                } label: {
                    HStack(spacing: 12) {
                        RemoteImage(url: entry.artworkURL, radius: 10).frame(width: 46, height: 46)
                        VStack(alignment: .leading, spacing: 2) {
                            Text(entry.title).font(.dot(16, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                            Text(entry.artist ?? "").font(.dot(13)).foregroundStyle(dot.text2).lineLimit(1)
                        }
                        Spacer(minLength: 0)
                        VStack(alignment: .trailing, spacing: 0) {
                            Text("#\(entry.rank)").font(.dot(20, bold: true)).foregroundStyle(dot.text)
                            Text(NewSource.countryName(entry.region)).font(.dot(11)).foregroundStyle(dot.text2)
                        }
                        .padding(.trailing, 8)
                    }
                    .padding(6)
                    .background(DotRaised(radius: 16))
                }
                .buttonStyle(DotPressStyle())
            }
        }
    }

    private func songSection(_ songs: [NewArtistInfo.Item]) -> some View {
        VStack(alignment: .leading, spacing: 6) {
            VStack(alignment: .leading, spacing: 0) {
                DotSectionTitle(text: "Top songs")
                Text("From Apple Music").font(.dot(14)).foregroundStyle(dot.text2)
            }
            ForEach(Array(songs.prefix(10).enumerated()), id: \.offset) { index, song in
                Button {
                    if let link = song.link {
                        picked = NewPick(title: song.title, artist: song.artist, artistId: nil, art: song.art, link: link, source: .apple)
                    }
                } label: {
                    HStack(spacing: 12) {
                        Text("\(index + 1)").font(.dot(15, bold: true)).foregroundStyle(dot.text2).frame(width: 22)
                        RemoteImage(url: song.art, radius: 8).frame(width: 44, height: 44)
                        VStack(alignment: .leading, spacing: 2) {
                            Text(song.title).font(.dot(16, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                            Text(song.sub).font(.dot(13)).foregroundStyle(dot.text2).lineLimit(1)
                        }
                        Spacer(minLength: 0)
                    }
                    .padding(.vertical, 4)
                    .contentShape(Rectangle())
                }
                .buttonStyle(DotPressStyle())
            }
        }
    }

    private func albumSection(_ albums: [NewArtistInfo.Item]) -> some View {
        VStack(alignment: .leading, spacing: 10) {
            DotSectionTitle(text: "Albums and singles")
            ScrollView(.horizontal) {
                LazyHStack(alignment: .top, spacing: 12) {
                    ForEach(Array(albums.enumerated()), id: \.offset) { _, album in
                        Button {
                            if let link = album.link { openURL(link) }
                        } label: {
                            VStack(alignment: .leading, spacing: 6) {
                                RemoteImage(url: album.art, radius: 16).frame(width: 140, height: 140)
                                Text(album.title).font(.dot(15, bold: true)).foregroundStyle(dot.text).lineLimit(2)
                                Text(album.sub).font(.dot(13)).foregroundStyle(dot.text2).lineLimit(1)
                            }
                            .frame(width: 140, alignment: .leading)
                        }
                        .buttonStyle(DotPressStyle())
                    }
                }
                .padding(.horizontal, 18)
            }
            .scrollIndicators(.hidden)
            .padding(.horizontal, -18)
        }
    }

    // MARK: Loading

    private func load() async {
        if let cached = Self.cache[route.name] { info = cached; return }
        var next = NewArtistInfo()
        do {
            let data = try await account.api("rest/v1/rpc/new_artist", body: ["p_name": route.name])
            let answer = try NewTab.decoder.decode(NewArtistInfo.Answer.self, from: data)
            next.charts = answer.charts
            next.appleId = route.appleId ?? answer.appleId
        } catch {
            Log.add(.net, "new: artist charts failed: \(error.localizedDescription)")
        }
        info = next
        await next.loadCatalog(name: route.name, storefront: region.lowercased())
        info = next
        Self.cache[route.name] = next
        Log.add(.net, "new: artist \(route.name) · \(next.charts.count) chart entries, \(next.songs.count) songs, \(next.albums.count) releases")
    }
}

/// What the artist page shows. Charts come from our server; songs, releases, genre and the Apple Music link from
/// the iTunes Search API.
struct NewArtistInfo {
    var appleId: String?
    var charts: [Chart] = []
    var songs: [Item] = []
    var albums: [Item] = []
    var genre: String?
    var link: URL?

    var heroArt: URL? {
        (albums.first?.art ?? charts.first?.artworkURL ?? songs.first?.art).map { url in
            URL(string: url.absoluteString.replacingOccurrences(of: "600x600bb", with: "1000x1000bb")) ?? url
        }
    }

    struct Answer: Decodable {
        let appleId: String?
        let charts: [Chart]
    }

    struct Chart: Decodable {
        let region: String
        let rank: Int
        let id: String
        let title: String
        let artist: String?
        let artwork: String?
        let link: String?
        var artworkURL: URL? { artwork.flatMap(URL.init(string:)) }
        var key: String { "\(region)-\(id)" }
    }

    struct Item {
        let title: String
        let sub: String
        let artist: String?
        let art: URL?
        let link: URL?
    }

    private struct Lookup: Decodable {
        let results: [Entry]
    }

    private struct Entry: Decodable {
        let wrapperType: String?
        let artistId: Int?
        let artistName: String?
        let artistLinkUrl: String?
        let primaryGenreName: String?
        let trackName: String?
        let collectionName: String?
        let collectionType: String?
        let releaseDate: String?
        let artworkUrl100: String?
        let trackViewUrl: String?
        let collectionViewUrl: String?
        let trackCount: Int?
    }

    private static func get(_ path: String, _ query: [String: String]) async throws -> [Entry] {
        var parts = URLComponents(string: "https://itunes.apple.com/\(path)")!
        parts.queryItems = query.map { URLQueryItem(name: $0.key, value: $0.value) }
        let (data, response) = try await URLSession.shared.data(from: parts.url!)
        guard (response as? HTTPURLResponse)?.statusCode == 200 else { return [] }
        return try JSONDecoder().decode(Lookup.self, from: data).results
    }

    private static func art(_ s: String?) -> URL? {
        s.flatMap { URL(string: $0.replacingOccurrences(of: "100x100bb", with: "600x600bb")) }
    }

    private static func year(_ s: String?) -> String? { s.map { String($0.prefix(4)) } }

    /// Finds the artist's Apple id by name when the chart did not give one, then reads their songs and releases.
    mutating func loadCatalog(name: String, storefront: String) async {
        do {
            if appleId == nil {
                let found = try await Self.get("search", ["term": name, "entity": "musicArtist", "country": storefront, "limit": "5"])
                let exact = found.first { $0.artistName?.caseInsensitiveCompare(name) == .orderedSame } ?? found.first
                appleId = exact?.artistId.map(String.init)
            }
            guard let id = appleId else { return }
            let songs = try await Self.get("lookup", ["id": id, "entity": "song", "limit": "10", "country": storefront])
            if let me = songs.first(where: { $0.wrapperType == "artist" }) {
                genre = me.primaryGenreName
                link = me.artistLinkUrl.flatMap(URL.init(string:))
            }
            self.songs = songs.filter { $0.wrapperType == "track" }.compactMap { e in
                guard let title = e.trackName else { return nil }
                let sub = [e.collectionName, Self.year(e.releaseDate)].compactMap { $0 }.joined(separator: " · ")
                return Item(title: title, sub: sub, artist: e.artistName, art: Self.art(e.artworkUrl100),
                            link: e.trackViewUrl.flatMap(URL.init(string:)))
            }
            let albums = try await Self.get("lookup", ["id": id, "entity": "album", "limit": "15", "country": storefront])
            self.albums = albums.filter { $0.wrapperType == "collection" }
                .sorted { ($0.releaseDate ?? "") > ($1.releaseDate ?? "") }
                .compactMap { e in
                    guard let title = e.collectionName else { return nil }
                    let kind = (e.trackCount ?? 0) <= 3 ? "Single" : "Album"
                    let sub = [kind, Self.year(e.releaseDate)].compactMap { $0 }.joined(separator: " · ")
                    return Item(title: title.replacingOccurrences(of: " - Single", with: "").replacingOccurrences(of: " - EP", with: ""),
                                sub: sub, artist: e.artistName, art: Self.art(e.artworkUrl100),
                                link: e.collectionViewUrl.flatMap(URL.init(string:)))
                }
            if link == nil { link = URL(string: "https://music.apple.com/\(storefront)/artist/\(id)") }
        } catch {
            Log.add(.net, "new: Apple catalog for \(name) failed: \(error.localizedDescription)")
        }
    }
}
