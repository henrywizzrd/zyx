import SafariServices
import SwiftUI
import UIKit

/// Home › New: today's song chart for the user's country, from YouTube or Apple Music (Settings › New from).
/// The server stores the charts (Edge Function new-charts-sync); the RPC new_tab answers with everything this page
/// shows, new_list with the longer lists behind each See all. Songs are never played here: tapping one offers to open
/// it in YouTube Music or Apple Music, open it in the browser, copy its link, or open one of its artists.
struct NewView: View {
    @Environment(AccountStore.self) private var account
    @Environment(\.dot) private var dot
    @AppStorage("about.country") private var country = ""
    @AppStorage(NewSource.key) private var sourceRaw = NewSource.youtube.rawValue
    @State private var tab: NewTab?
    @State private var failed = false
    @State private var picked: NewPick?
    @State private var artist: NewArtistRoute?
    @State private var eventId: String?

    /// The last answer, so coming back to New shows it at once while a fresh one loads.
    @MainActor private static var cached: NewTab?

    private var source: NewSource { NewSource(rawValue: sourceRaw) ?? .youtube }
    private var region: String { NewSource.region(country) }

    var body: some View {
        VStack(alignment: .leading, spacing: 28) {
            heading
            content
        }
        .task(id: "\(sourceRaw)-\(region)") { await load() }
        .newSongSheet($picked, artist: $artist)
    }

    // MARK: Pieces

    private var heading: some View {
        VStack(alignment: .leading, spacing: 4) {
            Text("Today").font(.dot(30, bold: true)).foregroundStyle(dot.text)
            HStack(spacing: 4) {
                Text("\(NewSource.countryName(region)) · \(source.chartName)")
                if let ago = tab.flatMap({ NewSource.ago($0.updatedAt) }) {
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
            note("No \(source.name) chart for \(NewSource.countryName(region)) yet.")
        } else {
            ProgressView().frame(maxWidth: .infinity, minHeight: 200)
        }
    }

    @ViewBuilder private func sections(_ tab: NewTab) -> some View {
        let songs = tab.songs ?? []
        let counts = tab.counts
        if let first = songs.first { hero(first) }
        if songs.count > 1 { trending(Array(songs.dropFirst()), total: counts?.songs ?? songs.count) }
        if let fresh = tab.fresh, !fresh.isEmpty { freshThisWeek(fresh, total: counts?.fresh ?? fresh.count) }
        if let events = tab.events, !events.isEmpty { eventCard(events) }
        if let albums = tab.albums, !albums.isEmpty {
            shelf("Top albums", albums, kind: .albums, total: counts?.albums ?? albums.count, wide: false)
        }
        if let videos = tab.videos, !videos.isEmpty {
            shelf("Top music videos", videos, kind: .videos, total: counts?.videos ?? videos.count, wide: true)
        }
        if let playlists = tab.playlists, !playlists.isEmpty {
            shelf("Top playlists", playlists, kind: .playlists, total: counts?.playlists ?? playlists.count, wide: false)
        }
        if let genres = tab.genres, !genres.isEmpty { byGenre(genres) }
        if let artists = tab.artists, !artists.isEmpty { topArtists(artists, total: counts?.artists ?? artists.count) }
        if let rising = tab.rising, !rising.isEmpty { risingFast(rising, total: counts?.rising ?? rising.count) }
        if let fresh = tab.newToday, !fresh.isEmpty { newToday(fresh, total: counts?.newToday ?? fresh.count) }
        if let world = tab.world, !world.isEmpty { aroundTheWorld(world) }
        if let shared = tab.shared, !shared.isEmpty { mostShared(shared, total: counts?.shared ?? shared.count) }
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

    /// Apple Music only rows say so when New reads YouTube.
    private var fromApple: String? { source == .apple ? nil : "From Apple Music" }

    /// The pressed-in "See all N" bar, as under Home's other sections.
    private func seeAll(_ count: Int?, _ kind: NewListKind, arg: String? = nil, label: String? = nil) -> some View {
        NavigationLink(value: NewListRoute(kind: kind, source: source, region: region, arg: arg, label: label)) {
            Text(count.map { "See all \($0)" } ?? "See all").font(.dot(17, bold: true)).foregroundStyle(dot.text)
                .frame(maxWidth: .infinity, minHeight: 44).background(DotRecessed(radius: 22))
        }
        .buttonStyle(DotPressStyle())
    }

    // MARK: #1

    private func hero(_ song: NewTab.Song) -> some View {
        Button { picked = NewPick(song, source: source) } label: {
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
            Text(NewSource.byline(song)).font(.dot(15)).foregroundStyle(dot.text2).lineLimit(1)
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

    private func trending(_ songs: [NewTab.Song], total: Int) -> some View {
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
            seeAll(total, .songs)
        }
    }

    private func trendingCard(_ song: NewTab.Song) -> some View {
        Button { picked = NewPick(song, source: source) } label: {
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

    // MARK: Top artists (always from Apple Music: its credits name real artists, YouTube's only channels)

    private func topArtists(_ artists: [NewTab.Artist], total: Int) -> some View {
        VStack(alignment: .leading, spacing: 12) {
            title("Top artists", sub: source == .apple ? nil : "From Apple Music")
            ScrollView(.horizontal) {
                LazyHStack(alignment: .top, spacing: 10) {
                    ForEach(Array(artists.prefix(10).enumerated()), id: \.offset) { index, artist in
                        NavigationLink(value: NewArtistRoute(name: artist.name, appleId: artist.artistId)) {
                            artistTile(artist, rank: index + 1)
                        }
                        .buttonStyle(DotPressStyle())
                    }
                }
                .padding(.horizontal, 18)
            }
            .scrollIndicators(.hidden)
            .padding(.horizontal, -18)
            if total > 10 { seeAll(total, .artists) }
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
            Text("\(artist.songs) in top 100").font(.dot(12)).foregroundStyle(dot.text2)
        }
        .frame(width: 84)
    }

    // MARK: Rising fast, New today

    private func risingFast(_ songs: [NewTab.Song], total: Int) -> some View {
        VStack(alignment: .leading, spacing: 12) {
            title("Rising fast", sub: "Biggest climbs since yesterday")
            ForEach(songs) { song in
                Button { picked = NewPick(song, source: source) } label: {
                    NewListRow(rank: nil, art: song.artworkURL, round: false, title: song.title,
                               sub: "\(song.artist ?? "") · now #\(song.rank)", change: song.change)
                }
                .buttonStyle(DotPressStyle())
            }
            if total > songs.count { seeAll(total, .rising) }
        }
    }

    private func newToday(_ songs: [NewTab.Song], total: Int) -> some View {
        VStack(alignment: .leading, spacing: 12) {
            title("New today", sub: "Just entered the chart")
            HStack(alignment: .top, spacing: 8) {
                ForEach(songs.prefix(3)) { song in
                    newCard(song)
                }
                ForEach(0..<max(0, 3 - songs.count), id: \.self) { _ in Color.clear.frame(maxWidth: .infinity) }
            }
            if total > songs.count { seeAll(total, .newToday) }
        }
    }

    private func newCard(_ song: NewTab.Song) -> some View {
        Button { picked = NewPick(song, source: source) } label: {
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
            seeAll(nil, .world)
        }
    }

    private func worldCard(_ item: NewTab.World) -> some View {
        Button { picked = NewPick(item, source: source) } label: {
            VStack(alignment: .leading, spacing: 8) {
                Text("#1 in \(NewSource.countryName(item.region))").font(.dot(13, bold: true)).foregroundStyle(dot.text2).lineLimit(1)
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

    private func mostShared(_ items: [NewTab.Shared], total: Int) -> some View {
        VStack(alignment: .leading, spacing: 12) {
            title("Most shared on ZYX", sub: "From the Feed this week")
            ForEach(Array(items.enumerated()), id: \.offset) { index, item in
                Button { picked = NewPick(item) } label: {
                    NewListRow(rank: index + 1, art: item.artworkURL, round: false, title: item.title ?? "",
                               sub: "\(item.artist ?? "") · shared \(item.shares) times")
                }
                .buttonStyle(DotPressStyle())
            }
            if total > items.count { seeAll(total, .shared) }
        }
    }

    // MARK: Fresh this week (released in the last 14 days and already on the chart)

    private func freshThisWeek(_ songs: [NewTab.Song], total: Int) -> some View {
        VStack(alignment: .leading, spacing: 12) {
            title("Fresh this week", sub: [fromApple, "Released in the last two weeks"].compactMap { $0 }.joined(separator: " · "))
            ScrollView(.horizontal) {
                LazyHStack(alignment: .top, spacing: 10) {
                    ForEach(songs.prefix(10)) { song in
                        Button { picked = NewPick(song, source: .apple) } label: {
                            VStack(alignment: .leading, spacing: 6) {
                                RemoteImage(url: song.artworkURL, radius: 14).frame(width: 126, height: 126)
                                Text(song.title).font(.dot(15, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                                Text(NewSource.released(song.releaseDate) ?? song.artist ?? "")
                                    .font(.dot(13)).foregroundStyle(dot.text2).lineLimit(1)
                            }
                            .padding(7)
                            .frame(width: 140)
                            .background(DotRaised(radius: 20))
                        }
                        .buttonStyle(DotPressStyle())
                    }
                }
                .padding(.horizontal, 18)
                .padding(.vertical, 4)
            }
            .scrollIndicators(.hidden)
            .padding(.horizontal, -18)
            if total > 10 { seeAll(total, .fresh) }
        }
    }

    // MARK: Event (Christmas, Tết...): chips when two overlap, new songs first

    private func eventCard(_ events: [NewTab.Event]) -> some View {
        let event = events.first { $0.id == eventId } ?? events[0]
        let fresh = event.fresh ?? []
        let shown = fresh.isEmpty ? (event.top ?? []) : fresh
        return VStack(alignment: .leading, spacing: 12) {
            title(event.name, sub: event.when)
            if events.count > 1 {
                HStack(spacing: 8) {
                    ForEach(events) { item in
                        Button { eventId = item.id } label: {
                            Text(item.name).font(.dot(14, bold: true))
                                .foregroundStyle(item.id == event.id ? dot.bg : dot.text)
                                .padding(.horizontal, 14).frame(height: 36)
                                .background {
                                    if item.id == event.id { Capsule().fill(dot.text) } else { DotRecessed(radius: 18) }
                                }
                        }
                        .buttonStyle(DotPressStyle())
                    }
                }
            }
            Text(fresh.isEmpty ? "Most played this season" : "New this season").font(.dot(14)).foregroundStyle(dot.text2)
            ScrollView(.horizontal) {
                LazyHStack(alignment: .top, spacing: 10) {
                    ForEach(shown.prefix(8)) { song in
                        Button { picked = NewPick(song) } label: {
                            VStack(alignment: .leading, spacing: 6) {
                                RemoteImage(url: song.artworkURL, radius: 14).frame(width: 126, height: 126)
                                Text(song.title).font(.dot(15, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                                Text(song.artist ?? "").font(.dot(13)).foregroundStyle(dot.text2).lineLimit(1)
                            }
                            .padding(7)
                            .frame(width: 140)
                            .background(DotRaised(radius: 20))
                        }
                        .buttonStyle(DotPressStyle())
                    }
                }
                .padding(.horizontal, 18)
                .padding(.vertical, 4)
            }
            .scrollIndicators(.hidden)
            .padding(.horizontal, -18)
            NavigationLink(value: NewListRoute(kind: .event, source: source, region: region, arg: event.id, label: event.name)) {
                Text("See more").font(.dot(17, bold: true)).foregroundStyle(dot.text)
                    .frame(maxWidth: .infinity, minHeight: 44).background(DotRecessed(radius: 22))
            }
            .buttonStyle(DotPressStyle())
        }
    }

    // MARK: Top albums, music videos, playlists (Apple Music)

    private func shelf(_ name: String, _ items: [NewTab.Song], kind: NewListKind, total: Int, wide: Bool) -> some View {
        VStack(alignment: .leading, spacing: 12) {
            title(name, sub: fromApple)
            ScrollView(.horizontal) {
                LazyHStack(alignment: .top, spacing: 10) {
                    ForEach(items.prefix(10)) { item in
                        Button { picked = NewPick(item, source: .apple) } label: {
                            VStack(alignment: .leading, spacing: 6) {
                                RemoteImage(url: item.artworkURL, radius: 14)
                                    .frame(width: wide ? 226 : 126, height: wide ? 127 : 126)
                                HStack(spacing: 6) {
                                    Text("\(item.rank)").foregroundStyle(dot.text2)
                                    Text(item.title).foregroundStyle(dot.text)
                                }
                                .font(.dot(15, bold: true))
                                .lineLimit(1)
                                Text(item.artist ?? "").font(.dot(13)).foregroundStyle(dot.text2).lineLimit(1)
                            }
                            .padding(7)
                            .frame(width: wide ? 240 : 140)
                            .background(DotRaised(radius: 20))
                        }
                        .buttonStyle(DotPressStyle())
                    }
                }
                .padding(.horizontal, 18)
                .padding(.vertical, 4)
            }
            .scrollIndicators(.hidden)
            .padding(.horizontal, -18)
            if total > 10 { seeAll(total, kind) }
        }
    }

    // MARK: Top by genre: one chip per genre on today's chart

    private func byGenre(_ genres: [NewTab.Genre]) -> some View {
        VStack(alignment: .leading, spacing: 12) {
            title("Top by genre", sub: fromApple)
            ScrollView(.horizontal) {
                HStack(spacing: 8) {
                    ForEach(genres.prefix(12), id: \.name) { genre in
                        NavigationLink(value: NewListRoute(kind: .genre, source: source, region: region, arg: genre.name, label: genre.name)) {
                            HStack(spacing: 6) {
                                Text(genre.name).foregroundStyle(dot.text)
                                Text("\(genre.count)").foregroundStyle(dot.text2)
                            }
                            .font(.dot(15, bold: true))
                            .padding(.horizontal, 16)
                            .frame(height: 44)
                            .background(DotRaised(radius: 22))
                        }
                        .buttonStyle(DotPressStyle())
                    }
                }
                .padding(.horizontal, 18)
                .padding(.vertical, 4)
            }
            .scrollIndicators(.hidden)
            .padding(.horizontal, -18)
        }
    }

    // MARK: Loading

    private func load() async {
        let source = self.source
        let region = self.region
        if tab == nil { tab = Self.cached }
        let timer = Log.timer()
        do {
            let data = try await account.api("rest/v1/rpc/new_tab", body: ["p_source": source.rawValue, "p_region": region])
            let answer = try NewTab.decoder.decode(NewTab.self, from: data)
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
}

/// Up green / down red with the number of places.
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

/// One row in New's lists: rank, art, title, a quiet line under it, and the change since yesterday.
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
                Text("\(rank)").font(.dot(15, bold: true)).foregroundStyle(dot.text2).frame(width: 28)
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

// MARK: Source setting and text helpers

/// Where New gets its charts and where its songs open (Settings › New from). YouTube Music by default.
enum NewSource: String, CaseIterable, Hashable {
    case youtube, apple
    static let key = "new.source"

    var name: String { self == .youtube ? "YouTube Music" : "Apple Music" }
    var chartName: String { self == .youtube ? "YouTube chart" : "Apple Music chart" }
    var browserHost: String { self == .youtube ? "music.youtube.com" : "music.apple.com" }

    /// The user's country (Settings › Country), else the phone's region, else Vietnam.
    static func region(_ country: String) -> String {
        country.isEmpty ? (Locale.current.region?.identifier ?? "VN") : country.uppercased()
    }

    static func countryName(_ code: String) -> String {
        if code == "US" { return "the US" }
        if code == "GB" { return "the UK" }
        if code == "KR" { return "Korea" }
        return Locale(identifier: "en").localizedString(forRegionCode: code) ?? code
    }

    static func byline(_ song: NewTab.Song) -> String {
        guard let views = song.views else { return song.artist ?? "" }
        let shown = views.formatted(.number.notation(.compactName))
        return [song.artist, "\(shown) views"].compactMap { $0 }.joined(separator: " · ")
    }

    static func ago(_ stamp: String?) -> String? {
        guard let stamp else { return nil }
        let parser = ISO8601DateFormatter()
        parser.formatOptions = [.withInternetDateTime, .withFractionalSeconds]
        guard let date = parser.date(from: stamp) ?? ISO8601DateFormatter().date(from: stamp) else { return nil }
        let minutes = max(0, Int(Date().timeIntervalSince(date) / 60))
        if minutes < 60 { return "\(max(1, minutes))m ago" }
        if minutes < 60 * 48 { return "\(minutes / 60)h ago" }
        return "\(minutes / 1440)d ago"
    }

    /// "2026-12-05" → "Out 5 Dec"
    static func released(_ day: String?) -> String? {
        guard let day, day.count >= 10 else { return nil }
        let parser = DateFormatter()
        parser.locale = Locale(identifier: "en_US_POSIX")
        parser.dateFormat = "yyyy-MM-dd"
        guard let date = parser.date(from: String(day.prefix(10))) else { return nil }
        return "Out " + date.formatted(.dateTime.day().month(.abbreviated))
    }

    /// "OSAD & Hà An Huy", "A, B feat. C", "A x B" → one name each, as the server's chart_artist_names does.
    static func names(_ credit: String?) -> [String] {
        guard let credit, !credit.isEmpty else { return [] }
        let pattern = #"\s*(,|&|\s(feat\.?|ft\.?|x|with)\s)\s*"#
        guard let regex = try? NSRegularExpression(pattern: pattern, options: [.caseInsensitive]) else { return [credit] }
        let marked = regex.stringByReplacingMatches(in: credit, range: NSRange(credit.startIndex..., in: credit), withTemplate: "\u{1F}")
        return marked.split(separator: "\u{1F}").map { $0.trimmingCharacters(in: .whitespaces) }.filter { !$0.isEmpty }
    }
}

// MARK: What the RPCs answer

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
    let fresh: [Song]?
    let events: [Event]?
    let albums: [Song]?
    let videos: [Song]?
    let playlists: [Song]?
    let genres: [Genre]?
    let counts: Counts?

    static var decoder: JSONDecoder {
        let d = JSONDecoder()
        d.keyDecodingStrategy = .convertFromSnakeCase
        return d
    }

    func isUsable(for source: NewSource, region: String) -> Bool {
        self.source == source.rawValue && self.region == region && empty != true && !(songs ?? []).isEmpty
    }

    struct Counts: Decodable {
        let songs: Int?
        let artists: Int?
        let rising: Int?
        let newToday: Int?
        let shared: Int?
        let fresh: Int?
        let albums: Int?
        let videos: Int?
        let playlists: Int?
    }

    struct Genre: Decodable, Hashable {
        let name: String
        let count: Int
    }

    /// A season on New (Christmas, Tết...): server function new_event.
    struct Event: Decodable, Hashable, Identifiable {
        let id: String
        let name: String
        let daysTo: Int?
        let running: Bool?
        let top: [EventSong]?
        let fresh: [EventSong]?
        let climber: Song?

        var when: String {
            if running == true { return "On now" }
            guard let days = daysTo else { return "Coming up" }
            return days == 1 ? "Tomorrow" : "In \(days) days"
        }
    }

    /// A song for an event, from Apple Music charts or its new releases.
    struct EventSong: Decodable, Hashable, Identifiable {
        let id: String
        let title: String
        let artist: String?
        let artistId: String?
        let artwork: String?
        let link: String?
        let anyLink: String?
        let rank: Int?
        let best: Int?
        let countries: Int?
        let releaseDate: String?
        var artworkURL: URL? { artwork.flatMap(URL.init(string:)) }
    }

    struct Song: Decodable, Identifiable, Hashable {
        let rank: Int
        let id: String
        let title: String
        let artist: String?
        let artistId: String?
        let artwork: String?
        let link: String?
        let views: Int?
        let change: Int?
        let isNew: Bool?
        let from: Int?
        let releaseDate: String?
        var artworkURL: URL? { artwork.flatMap(URL.init(string:)) }
    }

    struct Artist: Decodable, Hashable {
        let name: String
        let songs: Int
        let best: Int
        let artwork: String?
        let artistId: String?
        let titles: [Title]?
        var artworkURL: URL? { artwork.flatMap(URL.init(string:)) }

        struct Title: Decodable, Hashable {
            let rank: Int
            let title: String
            let artwork: String?
            let link: String?
            let id: String
            var artworkURL: URL? { artwork.flatMap(URL.init(string:)) }
        }
    }

    struct World: Decodable, Hashable {
        let region: String
        let id: String
        let title: String
        let artist: String?
        let artistId: String?
        let artwork: String?
        let link: String?
        var artworkURL: URL? { artwork.flatMap(URL.init(string:)) }
    }

    struct Shared: Decodable, Hashable {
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
    /// Apple Music: every credited artist, each opening its own page. YouTube: none (the credit is a channel).
    let names: [String]
    /// YouTube: the channel, opened in YouTube Music.
    let channel: URL?

    init(title: String, artist: String?, artistId: String?, art: URL?, link: URL, source: NewSource) {
        self.title = title
        self.artist = artist
        self.art = art
        self.link = link
        self.source = source
        names = source == .apple ? NewSource.names(artist) : []
        channel = source == .youtube ? artistId.flatMap { URL(string: "https://music.youtube.com/channel/\($0)") } : nil
    }

    init?(_ song: NewTab.Song, source: NewSource) {
        guard let link = song.link.flatMap(URL.init(string:)) else { return nil }
        self.init(title: song.title, artist: song.artist, artistId: song.artistId, art: song.artworkURL, link: link, source: source)
    }

    init?(_ item: NewTab.World, source: NewSource) {
        guard let link = item.link.flatMap(URL.init(string:)) else { return nil }
        self.init(title: item.title, artist: item.artist, artistId: item.artistId, art: item.artworkURL, link: link, source: source)
    }

    /// Event songs are Apple Music songs: the country's own link, else the one from another storefront.
    init?(_ song: NewTab.EventSong) {
        guard let link = (song.link ?? song.anyLink).flatMap(URL.init(string:)) else { return nil }
        self.init(title: song.title, artist: song.artist, artistId: song.artistId, art: song.artworkURL, link: link, source: .apple)
    }

    /// Songs shared on the Feed are YouTube songs whatever the chart source is.
    init?(_ item: NewTab.Shared) {
        guard let link = URL(string: "https://music.youtube.com/watch?v=\(item.id)") else { return nil }
        self.init(title: item.title ?? "", artist: item.artist, artistId: nil, art: item.artworkURL, link: link, source: .youtube)
    }
}

extension View {
    /// The song sheet, plus the push to an artist page when one of the song's names is tapped in it.
    func newSongSheet(_ picked: Binding<NewPick?>, artist: Binding<NewArtistRoute?>) -> some View {
        sheet(item: picked) { pick in
            NewOpenSheet(pick: pick) { name in artist.wrappedValue = NewArtistRoute(name: name, appleId: nil) }
                .presentationDetents([.height(pick.names.isEmpty && pick.channel == nil ? 400 : 460)])
        }
        .navigationDestination(item: artist) { NewArtistView(route: $0).logsShown("artist (new)") }
    }
}

struct NewOpenSheet: View {
    let pick: NewPick
    var onArtist: (String) -> Void = { _ in }
    @Environment(\.dismiss) private var dismiss
    @Environment(\.openURL) private var openURL
    @Environment(\.dot) private var dot
    @State private var browsing = false
    @State private var copied = false

    var body: some View {
        VStack(alignment: .leading, spacing: 10) {
            songLine
            people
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

    /// One chip per credited artist (Apple Music), or the channel (YouTube Music).
    @ViewBuilder private var people: some View {
        if !pick.names.isEmpty {
            ScrollView(.horizontal) {
                HStack(spacing: 8) {
                    ForEach(pick.names, id: \.self) { name in
                        Button {
                            Log.add(.ui, "new: open artist \(name)")
                            dismiss()
                            DispatchQueue.main.asyncAfter(deadline: .now() + 0.35) { onArtist(name) }
                        } label: {
                            chip(name, symbol: "person.fill")
                        }
                        .buttonStyle(DotPressStyle())
                    }
                }
            }
            .scrollIndicators(.hidden)
        } else if let channel = pick.channel {
            Button {
                Log.add(.ui, "new: open channel")
                openURL(channel)
                dismiss()
            } label: {
                chip(pick.artist ?? "Channel", symbol: "play.rectangle.fill")
            }
            .buttonStyle(DotPressStyle())
        }
    }

    private func chip(_ name: String, symbol: String) -> some View {
        HStack(spacing: 8) {
            Image(systemName: symbol).font(.system(size: 13, weight: .semibold))
            Text(name).font(.dot(15, bold: true)).lineLimit(1)
            Image(systemName: "chevron.right").font(.system(size: 11, weight: .bold)).foregroundStyle(dot.text2)
        }
        .foregroundStyle(dot.text)
        .padding(.horizontal, 14)
        .frame(height: 40)
        .background(DotRecessed(radius: 20))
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
