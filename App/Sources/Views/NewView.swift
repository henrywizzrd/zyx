import SafariServices
import SwiftUI
import UIKit

/// Home › New: today's song chart for the user's country, from YouTube or Apple Music (Settings › New from).
/// The server stores the charts (Edge Function new-charts-sync) and one RPC, new_tab, answers with everything this
/// page shows. Songs are never played here: tapping one offers to open it in YouTube Music or Apple Music, open
/// it in the browser, or copy its link.
struct NewView: View {
    @Environment(AccountStore.self) private var account
    @Environment(\.dot) private var dot
    @AppStorage("about.country") private var country = ""
    @AppStorage(NewSource.key) private var sourceRaw = NewSource.youtube.rawValue
    @State private var tab: NewTab?
    @State private var failed = false
    @State private var picked: NewPick?

    /// The last answer, so coming back to New shows it at once while a fresh one loads.
    @MainActor private static var cached: NewTab?

    private var source: NewSource { NewSource(rawValue: sourceRaw) ?? .youtube }
    private var region: String { country.isEmpty ? (Locale.current.region?.identifier ?? "VN") : country.uppercased() }

    var body: some View {
        VStack(alignment: .leading, spacing: 28) {
            heading
            content
        }
        .task(id: "\(sourceRaw)-\(region)") { await load() }
        .sheet(item: $picked) { pick in
            NewOpenSheet(pick: pick).presentationDetents([.height(400)])
        }
    }

    // MARK: Pieces

    private var heading: some View {
        VStack(alignment: .leading, spacing: 4) {
            Text("Today").font(.dot(30, bold: true)).foregroundStyle(dot.text)
            HStack(spacing: 4) {
                Text("\(Self.countryName(region)) · \(source.chartName)")
                if let ago = tab.flatMap({ Self.ago($0.updatedAt) }) {
                    Text("·")
                    Circle().fill(dot.red).frame(width: 6, height: 6)
                    Text(ago)
                }
            }
            .font(.dot(14))
            .foregroundStyle(dot.text2)
        }
    }

    @ViewBuilder private var content: some View {
        if let tab, tab.isUsable(for: source, region: region) {
            sections(tab)
        } else if failed {
            note("Couldn't load today's chart. Pull down to try again.")
        } else if tab?.empty == true {
            note("No \(source.name) chart for \(Self.countryName(region)) yet.")
        } else {
            ProgressView().frame(maxWidth: .infinity, minHeight: 200)
        }
    }

    @ViewBuilder private func sections(_ tab: NewTab) -> some View {
        let songs = tab.songs ?? []
        if let first = songs.first { hero(first) }
        if songs.count > 1 { trending(Array(songs.dropFirst())) }
        if let artists = tab.artists, !artists.isEmpty { topArtists(artists) }
        if let rising = tab.rising, !rising.isEmpty { risingFast(rising) }
        if let fresh = tab.newToday, !fresh.isEmpty { newToday(fresh) }
        if let world = tab.world, !world.isEmpty { aroundTheWorld(world) }
        if let shared = tab.shared, !shared.isEmpty { mostShared(shared) }
        Text("Chart data from \(source.name). Tapping a song opens it outside ZYX.")
            .font(.dot(13))
            .foregroundStyle(dot.text2)
            .frame(maxWidth: .infinity)
            .multilineTextAlignment(.center)
    }

    private func note(_ text: String) -> some View {
        Text(text)
            .font(.dot(16))
            .foregroundStyle(dot.text2)
            .frame(maxWidth: .infinity, minHeight: 160)
            .multilineTextAlignment(.center)
    }

    private func title(_ text: String, sub: String? = nil) -> some View {
        VStack(alignment: .leading, spacing: 0) {
            DotSectionTitle(text: text)
            if let sub { Text(sub).font(.dot(14)).foregroundStyle(dot.text2) }
        }
    }

    // MARK: #1

    private func hero(_ song: NewTab.Song) -> some View {
        Button { open(song) } label: {
            VStack(alignment: .leading, spacing: 12) {
                RemoteImage(url: song.artworkURL, radius: 20)
                    .frame(height: 190)
                HStack(alignment: .center, spacing: 12) {
                    heroText(song)
                    Spacer(minLength: 0)
                    Text("#1")
                        .font(.dot(22, bold: true))
                        .foregroundStyle(dot.bg)
                        .frame(width: 52, height: 52)
                        .background(Circle().fill(dot.text))
                }
                .padding(.horizontal, 6)
                .padding(.bottom, 4)
            }
            .padding(10)
            .background(DotRaised(radius: 28))
        }
        .buttonStyle(DotPressStyle())
    }

    private func heroText(_ song: NewTab.Song) -> some View {
        VStack(alignment: .leading, spacing: 4) {
            Text("Top song today").font(.dot(14)).foregroundStyle(dot.text2)
            Text(song.title).font(.dot(26, bold: true)).foregroundStyle(dot.text).lineLimit(2)
            Text(Self.byline(song)).font(.dot(15)).foregroundStyle(dot.text2).lineLimit(1)
            if let change = song.change, change != 0 {
                HStack(spacing: 4) {
                    NewChange(change: change)
                    Text("since yesterday").foregroundStyle(dot.text2)
                }
                .font(.dot(14))
            }
        }
    }

    // MARK: Trending songs

    private func trending(_ songs: [NewTab.Song]) -> some View {
        VStack(alignment: .leading, spacing: 12) {
            title("Trending songs")
            ScrollView(.horizontal) {
                LazyHStack(spacing: 10) {
                    ForEach(songs.prefix(19)) { song in
                        trendingCard(song)
                    }
                }
                .padding(.horizontal, 18)
                .padding(.vertical, 4)
            }
            .scrollIndicators(.hidden)
            .padding(.horizontal, -18)
            seeAll(songs.count + 1, .songs(tab?.songs ?? songs, source, region))
        }
    }

    private func trendingCard(_ song: NewTab.Song) -> some View {
        Button { open(song) } label: {
            VStack(alignment: .leading, spacing: 6) {
                RemoteImage(url: song.artworkURL, radius: 14).aspectRatio(1, contentMode: .fit)
                HStack(spacing: 6) {
                    Text("\(song.rank)").foregroundStyle(dot.text2)
                    Text(song.title).foregroundStyle(dot.text)
                }
                .font(.dot(15, bold: true))
                .lineLimit(1)
                HStack(spacing: 6) {
                    Text(song.artist ?? "").lineLimit(1)
                    Spacer(minLength: 0)
                    if let change = song.change, change != 0 { NewChange(change: change) }
                }
                .font(.dot(13))
                .foregroundStyle(dot.text2)
            }
            .padding(7)
            .frame(width: 140)
            .background(DotRaised(radius: 20))
        }
        .buttonStyle(DotPressStyle())
    }

    // MARK: Top artists

    private func topArtists(_ artists: [NewTab.Artist]) -> some View {
        VStack(alignment: .leading, spacing: 12) {
            title("Top artists")
            ScrollView(.horizontal) {
                LazyHStack(alignment: .top, spacing: 10) {
                    ForEach(Array(artists.prefix(10).enumerated()), id: \.offset) { index, artist in
                        artistTile(artist, rank: index + 1)
                    }
                }
                .padding(.horizontal, 18)
            }
            .scrollIndicators(.hidden)
            .padding(.horizontal, -18)
            if artists.count > 10 { seeAll(artists.count, .artists(artists, region)) }
        }
    }

    private func artistTile(_ artist: NewTab.Artist, rank: Int) -> some View {
        VStack(spacing: 6) {
            RemoteImage(url: artist.artworkURL, radius: 38).frame(width: 76, height: 76)
            HStack(spacing: 4) {
                Text("\(rank)").foregroundStyle(dot.text2)
                Text(artist.name).foregroundStyle(dot.text)
            }
            .font(.dot(14, bold: true))
            .lineLimit(1)
            Text("\(artist.songs) in top 50").font(.dot(12)).foregroundStyle(dot.text2)
        }
        .frame(width: 84)
    }

    // MARK: Rising fast, New today

    private func risingFast(_ songs: [NewTab.Song]) -> some View {
        VStack(alignment: .leading, spacing: 12) {
            title("Rising fast", sub: "Biggest climbs since yesterday")
            ForEach(songs) { song in
                row(art: song.artworkURL, title: song.title, sub: "\(song.artist ?? "") · now #\(song.rank)") {
                    if let change = song.change { NewChange(change: change).font(.dot(15, bold: true)) }
                } action: { open(song) }
            }
        }
    }

    private func newToday(_ songs: [NewTab.Song]) -> some View {
        VStack(alignment: .leading, spacing: 12) {
            title("New today", sub: "Just entered the top 50")
            HStack(alignment: .top, spacing: 8) {
                ForEach(songs.prefix(3)) { song in
                    newCard(song)
                }
                ForEach(0..<max(0, 3 - songs.count), id: \.self) { _ in Color.clear.frame(maxWidth: .infinity) }
            }
        }
    }

    private func newCard(_ song: NewTab.Song) -> some View {
        Button { open(song) } label: {
            VStack(alignment: .leading, spacing: 6) {
                RemoteImage(url: song.artworkURL, radius: 12).aspectRatio(1, contentMode: .fit)
                Text(song.title).font(.dot(15, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                Text("#\(song.rank) · \(song.artist ?? "")").font(.dot(13)).foregroundStyle(dot.text2).lineLimit(1)
            }
            .padding(6)
            .frame(maxWidth: .infinity)
            .background(DotRaised(radius: 16))
        }
        .buttonStyle(DotPressStyle())
    }

    // MARK: Around the world

    private func aroundTheWorld(_ items: [NewTab.World]) -> some View {
        VStack(alignment: .leading, spacing: 12) {
            title("Around the world")
            LazyVGrid(columns: [GridItem(.flexible(), spacing: 10), GridItem(.flexible(), spacing: 10)], spacing: 10) {
                ForEach(items, id: \.region) { item in
                    worldCard(item)
                }
            }
            seeAll(nil, .world(source, region))
        }
    }

    /// The pressed-in "See all" bar, as under Home's other sections.
    private func seeAll(_ count: Int?, _ route: NewRoute) -> some View {
        NavigationLink(value: route) {
            Text(count.map { "See all \($0)" } ?? "See all").font(.dot(17, bold: true)).foregroundStyle(dot.text)
                .frame(maxWidth: .infinity, minHeight: 44).background(DotRecessed(radius: 22))
        }
        .buttonStyle(DotPressStyle())
    }

    private func worldCard(_ item: NewTab.World) -> some View {
        Button { open(item) } label: {
            VStack(alignment: .leading, spacing: 8) {
                Text("#1 in \(Self.countryName(item.region))").font(.dot(13, bold: true)).foregroundStyle(dot.text2).lineLimit(1)
                RemoteImage(url: item.artworkURL, radius: 12).frame(height: 112)
                VStack(alignment: .leading, spacing: 2) {
                    Text(item.title).font(.dot(15, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                    Text(item.artist ?? "").font(.dot(13)).foregroundStyle(dot.text2).lineLimit(1)
                }
            }
            .padding(10)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(DotRaised(radius: 20))
        }
        .buttonStyle(DotPressStyle())
    }

    // MARK: Most shared on ZYX

    private func mostShared(_ items: [NewTab.Shared]) -> some View {
        VStack(alignment: .leading, spacing: 12) {
            title("Most shared on ZYX", sub: "From the Feed this week")
            ForEach(Array(items.enumerated()), id: \.offset) { index, item in
                row(art: item.artworkURL, title: item.title ?? "", sub: "\(item.artist ?? "") · shared \(item.shares) times",
                    rank: index + 1) {
                    EmptyView()
                } action: { open(item) }
            }
        }
    }

    // MARK: Shared row

    private func row<Trailing: View>(art: URL?, title: String, sub: String, rank: Int? = nil,
                                     @ViewBuilder trailing: () -> Trailing, action: @escaping () -> Void) -> some View {
        let end = trailing()
        return Button(action: action) {
            HStack(spacing: 12) {
                if let rank {
                    Text("\(rank)").font(.dot(15)).foregroundStyle(dot.text2).frame(width: 22)
                }
                RemoteImage(url: art, radius: 10).frame(width: 46, height: 46)
                VStack(alignment: .leading, spacing: 2) {
                    Text(title).font(.dot(16, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                    Text(sub).font(.dot(13)).foregroundStyle(dot.text2).lineLimit(1)
                }
                Spacer(minLength: 0)
                end.padding(.trailing, 8)
            }
            .padding(6)
            .background(DotRaised(radius: 16))
        }
        .buttonStyle(DotPressStyle())
    }

    // MARK: Opening a song

    private func open(_ song: NewTab.Song) {
        guard let link = song.link.flatMap(URL.init(string:)) else { return }
        picked = NewPick(title: song.title, artist: song.artist, art: song.artworkURL, link: link, source: source)
    }

    private func open(_ item: NewTab.World) {
        guard let link = item.link.flatMap(URL.init(string:)) else { return }
        picked = NewPick(title: item.title, artist: item.artist, art: item.artworkURL, link: link, source: source)
    }

    /// Songs shared on the Feed are YouTube songs whatever the chart source is.
    private func open(_ item: NewTab.Shared) {
        guard let link = URL(string: "https://music.youtube.com/watch?v=\(item.id)") else { return }
        picked = NewPick(title: item.title ?? "", artist: item.artist, art: item.artworkURL, link: link, source: .youtube)
    }

    // MARK: Loading

    private func load() async {
        let source = self.source
        let region = self.region
        if tab == nil { tab = Self.cached }
        let timer = Log.timer()
        do {
            let data = try await account.api("rest/v1/rpc/new_tab", body: ["p_source": source.rawValue, "p_region": region])
            let decoder = JSONDecoder()
            decoder.keyDecodingStrategy = .convertFromSnakeCase
            let answer = try decoder.decode(NewTab.self, from: data)
            tab = answer
            Self.cached = answer
            failed = false
            Log.add(.net, "new: \(source.rawValue) \(region) · \(answer.songs?.count ?? 0) songs in \(timer.ms) ms")
        } catch {
            if Task.isCancelled { return }
            failed = tab == nil
            Log.add(.net, "new: \(source.rawValue) \(region) failed: \(error.localizedDescription)")
        }
    }

    // MARK: Text helpers

    static func countryName(_ code: String) -> String {
        if code == "US" { return "the US" }
        if code == "GB" { return "the UK" }
        if code == "KR" { return "Korea" }
        return Locale.current.localizedString(forRegionCode: code) ?? code
    }

    private static func byline(_ song: NewTab.Song) -> String {
        guard let views = song.views else { return song.artist ?? "" }
        let shown = views.formatted(.number.notation(.compactName))
        return [song.artist, "\(shown) views"].compactMap { $0 }.joined(separator: " · ")
    }

    private static func ago(_ stamp: String?) -> String? {
        guard let stamp else { return nil }
        let parser = ISO8601DateFormatter()
        parser.formatOptions = [.withInternetDateTime, .withFractionalSeconds]
        guard let date = parser.date(from: stamp) ?? ISO8601DateFormatter().date(from: stamp) else { return nil }
        let minutes = max(0, Int(Date().timeIntervalSince(date) / 60))
        if minutes < 60 { return "\(max(1, minutes))m ago" }
        if minutes < 60 * 48 { return "\(minutes / 60)h ago" }
        return "\(minutes / 1440)d ago"
    }
}

/// Up green / down red with the number of places, as on the mock.
struct NewChange: View {
    let change: Int

    var body: some View {
        HStack(spacing: 2) {
            Image(systemName: change > 0 ? "arrow.up" : "arrow.down").font(.system(size: 11, weight: .bold))
            Text("\(abs(change))")
        }
        .foregroundStyle(change > 0 ? Color(hex: 0x2F7D4B) : Color(hex: 0xB23A31))
    }
}

// MARK: Source setting

/// Where New gets its charts and where its songs open (Settings › New from). YouTube Music by default.
enum NewSource: String, CaseIterable {
    case youtube, apple
    static let key = "new.source"

    var name: String { self == .youtube ? "YouTube Music" : "Apple Music" }
    var chartName: String { self == .youtube ? "YouTube chart" : "Apple Music chart" }
    var browserHost: String { self == .youtube ? "music.youtube.com" : "music.apple.com" }
}

// MARK: What new_tab answers

struct NewTab: Decodable {
    let source: String
    let region: String
    let empty: Bool?
    let updatedAt: String?
    let songs: [Song]?
    let artists: [Artist]?
    let rising: [Song]?
    let newToday: [Song]?
    let world: [World]?
    let shared: [Shared]?

    func isUsable(for source: NewSource, region: String) -> Bool {
        self.source == source.rawValue && self.region == region && empty != true && !(songs ?? []).isEmpty
    }

    struct Song: Decodable, Identifiable, Hashable {
        let rank: Int
        let id: String
        let title: String
        let artist: String?
        let artwork: String?
        let link: String?
        let views: Int?
        let change: Int?
        var artworkURL: URL? { artwork.flatMap(URL.init(string:)) }
    }

    struct Artist: Decodable, Hashable {
        let name: String
        let songs: Int
        let best: Int
        let artwork: String?
        var artworkURL: URL? { artwork.flatMap(URL.init(string:)) }
    }

    struct World: Decodable, Hashable {
        let region: String
        let id: String
        let title: String
        let artist: String?
        let artwork: String?
        let link: String?
        var artworkURL: URL? { artwork.flatMap(URL.init(string:)) }
    }

    struct Shared: Decodable {
        let id: String
        let title: String?
        let artist: String?
        let artwork: String?
        let shares: Int
        var artworkURL: URL? { artwork.flatMap(URL.init(string:)) }
    }
}

// MARK: The sheet a tapped song opens

struct NewPick: Identifiable {
    let id = UUID()
    let title: String
    let artist: String?
    let art: URL?
    let link: URL
    let source: NewSource
}

struct NewOpenSheet: View {
    let pick: NewPick
    @Environment(\.dismiss) private var dismiss
    @Environment(\.openURL) private var openURL
    @Environment(\.dot) private var dot
    @State private var browsing = false
    @State private var copied = false

    var body: some View {
        VStack(alignment: .leading, spacing: 10) {
            songLine
            option("play.fill", "Open in \(pick.source.name)", "Listen in the \(pick.source == .youtube ? "YouTube Music" : "Music") app") {
                Log.add(.ui, "new: open in \(pick.source.rawValue) app")
                openURL(pick.link)
                dismiss()
            }
            option("safari", "Open in browser", pick.source.browserHost) {
                Log.add(.ui, "new: open in browser")
                browsing = true
            }
            option("link", copied ? "Link copied" : "Copy link", "Paste it anywhere") {
                UIPasteboard.general.url = pick.link
                UINotificationFeedbackGenerator().notificationOccurred(.success)
                copied = true
                Log.add(.ui, "new: link copied")
            }
            Button("Cancel") { dismiss() }
                .font(.dot(18, bold: true))
                .foregroundStyle(dot.text)
                .frame(maxWidth: .infinity, minHeight: 50)
                .background(DotRecessed(radius: 25))
                .buttonStyle(DotPressStyle())
        }
        .padding(.horizontal, 16)
        .padding(.top, 20)
        .frame(maxHeight: .infinity, alignment: .top)
        .background(dot.bg.ignoresSafeArea())
        .sheet(isPresented: $browsing) {
            SafariView(url: pick.link).ignoresSafeArea()
        }
    }

    private var songLine: some View {
        HStack(spacing: 12) {
            RemoteImage(url: pick.art, radius: 12).frame(width: 52, height: 52)
            VStack(alignment: .leading, spacing: 2) {
                Text(pick.title).font(.dot(19, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                Text(pick.artist ?? "").font(.dot(14)).foregroundStyle(dot.text2).lineLimit(1)
            }
        }
        .padding(.horizontal, 4)
        .padding(.bottom, 4)
    }

    private func option(_ symbol: String, _ title: String, _ sub: String, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            HStack(spacing: 14) {
                Image(systemName: symbol)
                    .font(.system(size: 19, weight: .semibold))
                    .foregroundStyle(dot.text)
                    .frame(width: 46, height: 46)
                    .background(DotRecessed(radius: 15))
                VStack(alignment: .leading, spacing: 2) {
                    Text(title).font(.dot(18, bold: true)).foregroundStyle(dot.text)
                    Text(sub).font(.dot(14)).foregroundStyle(dot.text2)
                }
                Spacer(minLength: 0)
            }
            .padding(.horizontal, 12)
            .padding(.vertical, 10)
            .background(DotRaised(radius: 22))
        }
        .buttonStyle(DotPressStyle())
    }
}

/// The page inside the app's own browser sheet, so "Open in browser" never jumps into the other app.
struct SafariView: UIViewControllerRepresentable {
    let url: URL

    func makeUIViewController(context: Context) -> SFSafariViewController {
        SFSafariViewController(url: url)
    }

    func updateUIViewController(_ controller: SFSafariViewController, context: Context) {}
}

// MARK: Settings › New from

struct NewSourcePicker: View {
    @Environment(\.dismiss) private var dismiss
    @Environment(\.dot) private var dot
    @AppStorage(NewSource.key) private var sourceRaw = NewSource.youtube.rawValue

    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            DotHeader(title: "New from", showsBack: true)
            Text("Where the New tab gets its charts, and where songs open when you tap them. Charts follow your Country.")
                .font(.dot(15))
                .foregroundStyle(dot.text2)
            ForEach(NewSource.allCases, id: \.self) { source in
                choice(source)
            }
            Text("No app? You can still open any song in the browser.").font(.dot(14)).foregroundStyle(dot.text2)
            Spacer()
        }
        .padding(.horizontal, 20)
        .themePage()
        .toolbar(.hidden, for: .navigationBar)
    }

    private func choice(_ source: NewSource) -> some View {
        Button {
            sourceRaw = source.rawValue
            Log.add(.ui, "settings: New from \(source.rawValue)")
            dismiss()
        } label: {
            HStack {
                VStack(alignment: .leading, spacing: 2) {
                    Text(source.name).font(.dot(19, bold: true)).foregroundStyle(dot.text)
                    Text("Songs open in \(source.name)").font(.dot(14)).foregroundStyle(dot.text2)
                }
                Spacer()
                if sourceRaw == source.rawValue { Circle().fill(dot.red).frame(width: 8, height: 8) }
            }
            .padding(16)
            .background(DotRaised(radius: 20))
        }
        .buttonStyle(DotPressStyle())
    }
}

// MARK: See all

enum NewRoute: Hashable {
    case songs([NewTab.Song], NewSource, String)
    case artists([NewTab.Artist], String)
    case world(NewSource, String)
}

/// The full lists behind New's See all bars: the top 50 songs, the top artists, and #1 in every country.
struct NewListView: View {
    let route: NewRoute
    @Environment(AccountStore.self) private var account
    @Environment(\.dot) private var dot
    @State private var world: [NewTab.World]?
    @State private var picked: NewPick?

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 10) {
                DotHeader(title: heading, showsBack: true)
                rows
            }
            .padding(.horizontal, 20)
            .padding(.bottom, dockClearance)
        }
        .scrollIndicators(.hidden)
        .themePage()
        .toolbar(.hidden, for: .navigationBar)
        .task { await loadWorld() }
        .sheet(item: $picked) { pick in
            NewOpenSheet(pick: pick).presentationDetents([.height(400)])
        }
    }

    private var heading: String {
        switch route {
        case .songs(_, _, let region): "Top songs · \(NewView.countryName(region))"
        case .artists(_, let region): "Top artists · \(NewView.countryName(region))"
        case .world: "#1 around the world"
        }
    }

    @ViewBuilder private var rows: some View {
        switch route {
        case .songs(let songs, let source, _):
            LazyVStack(spacing: 8) {
                ForEach(songs) { song in
                    songRow(song, source: source)
                }
            }
        case .artists(let artists, _):
            LazyVStack(spacing: 8) {
                ForEach(Array(artists.enumerated()), id: \.offset) { index, artist in
                    NewListRow(rank: index + 1, art: artist.artworkURL, round: true, title: artist.name,
                               sub: "\(artist.songs) in top 50 · best #\(artist.best)")
                }
            }
        case .world(let source, _):
            if let world {
                LazyVStack(spacing: 8) {
                    ForEach(world, id: \.region) { item in
                        Button { open(item, source: source) } label: {
                            NewListRow(rank: nil, art: item.artworkURL, round: false, title: item.title,
                                       sub: "\(NewView.countryName(item.region)) · \(item.artist ?? "")")
                        }
                        .buttonStyle(DotPressStyle())
                    }
                }
            } else {
                ProgressView().frame(maxWidth: .infinity, minHeight: 200)
            }
        }
    }

    private func songRow(_ song: NewTab.Song, source: NewSource) -> some View {
        Button {
            guard let link = song.link.flatMap(URL.init(string:)) else { return }
            picked = NewPick(title: song.title, artist: song.artist, art: song.artworkURL, link: link, source: source)
        } label: {
            NewListRow(rank: song.rank, art: song.artworkURL, round: false, title: song.title, sub: song.artist ?? "",
                       change: song.change)
        }
        .buttonStyle(DotPressStyle())
    }

    private func open(_ item: NewTab.World, source: NewSource) {
        guard let link = item.link.flatMap(URL.init(string:)) else { return }
        picked = NewPick(title: item.title, artist: item.artist, art: item.artworkURL, link: link, source: source)
    }

    /// #1 in every country comes from its own RPC, new_world, only when this page opens.
    private func loadWorld() async {
        guard case .world(let source, let region) = route, world == nil else { return }
        do {
            let data = try await account.api("rest/v1/rpc/new_world", body: ["p_source": source.rawValue])
            let all = try JSONDecoder().decode([NewTab.World].self, from: data)
            // the user's own country first, then by name
            world = all.sorted { a, b in
                if (a.region == region) != (b.region == region) { return a.region == region }
                return NewView.countryName(a.region) < NewView.countryName(b.region)
            }
            Log.add(.net, "new: #1 in \(all.count) countries")
        } catch {
            if Task.isCancelled { return }
            world = []
            Log.add(.net, "new: #1 around the world failed: \(error.localizedDescription)")
        }
    }
}

/// One row in New's full lists: rank, art, title, a quiet line under it, and the change since yesterday.
struct NewListRow: View {
    let rank: Int?
    let art: URL?
    let round: Bool
    let title: String
    let sub: String
    var change: Int? = nil
    @Environment(\.dot) private var dot

    var body: some View {
        HStack(spacing: 12) {
            if let rank {
                Text("\(rank)").font(.dot(15, bold: true)).foregroundStyle(dot.text2).frame(width: 26)
            }
            RemoteImage(url: art, radius: round ? 23 : 10).frame(width: 46, height: 46)
            VStack(alignment: .leading, spacing: 2) {
                Text(title).font(.dot(16, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                Text(sub).font(.dot(13)).foregroundStyle(dot.text2).lineLimit(1)
            }
            Spacer(minLength: 0)
            if let change, change != 0 { NewChange(change: change).font(.dot(14)).padding(.trailing, 8) }
        }
        .padding(6)
        .background(DotRaised(radius: 16))
    }
}
