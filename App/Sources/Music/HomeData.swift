import Foundation
import ZYXCore

/// Home's data, the same sources as the main app (src/data/homeData.ts, trending.ts, MomentsSection.tsx):
/// - Trending: the weekly "Top songs" chart the ZYX server copies from YouTube Charts (table trending_weekly), for
///   the listener's country, else Global (ZZ). A week older than 18 days counts as stale and is used only when
///   nothing newer exists anywhere.
/// - For right now: YouTube Music playlists for this hour of the listener's day (job from the first-run questions),
///   kept for the day.
/// - Playlist picks: playlists and albums from YouTube Music's Home and Explore.
/// Answers are kept on disk so Home shows them at once next time.
@MainActor
enum HomeData {
    struct Trending: Codable {
        var region: String
        var songs: [ChartSong]
    }

    struct ChartSong: Codable, Hashable {
        let id: String
        let title: String
        let artist: String
        let thumb: String?

        var item: MusicItem {
            MusicItem(kind: .song, id: id, title: title, subtitle: artist, artist: artist, thumbnail: thumb.flatMap(URL.init(string:)))
        }
    }

    struct Card: Codable, Hashable {
        let id: String
        let title: String
        let subtitle: String
        let thumb: String?
        let album: Bool
    }

    // MARK: Trending

    static func trending(country: String, account: AccountStore) async -> Trending? {
        let own = country.isEmpty ? [String]() : [country]
        for region in own + ["ZZ"] {
            if let songs = await week(region, account: account, allowStale: false), !songs.isEmpty {
                let t = Trending(region: region, songs: songs)
                save(t, "trending")
                return t
            }
        }
        for region in own + ["ZZ"] {
            if let songs = await week(region, account: account, allowStale: true), !songs.isEmpty {
                let t = Trending(region: region, songs: songs)
                save(t, "trending")
                return t
            }
        }
        return nil
    }

    static var cachedTrending: Trending? { load("trending") }

    private static func week(_ region: String, account: AccountStore, allowStale: Bool) async -> [ChartSong]? {
        let path = "rest/v1/trending_weekly?select=week_start,video_id,title,artist,thumb,rank&region=eq.\(region)&order=week_start.desc,rank.asc&limit=150"
        guard let data = try? await account.api(path, method: "GET"),
              let rows = JSONWalk.parse(data) as? [[String: Any]], let latest = rows.first?["week_start"] as? String else { return nil }
        if !allowStale {
            let f = DateFormatter()
            f.dateFormat = "yyyy-MM-dd"
            f.timeZone = TimeZone(identifier: "UTC")
            if let d = f.date(from: latest), Date().timeIntervalSince(d) > 18 * 86400 { return nil }
        }
        return rows.filter { $0["week_start"] as? String == latest }.prefix(50).compactMap { r in
            guard let id = r["video_id"] as? String, let title = r["title"] as? String else { return nil }
            return ChartSong(id: id, title: title, artist: r["artist"] as? String ?? "", thumb: r["thumb"] as? String)
        }
    }

    static func regionName(_ code: String) -> String {
        code == "ZZ" ? "Global" : (Locale.current.localizedString(forRegionCode: code) ?? code)
    }

    // MARK: For right now

    struct MomentCards: Codable {
        let day: String
        let key: String
        let cards: [Card]
    }

    static func moments(_ slot: Moments.Slot) async -> [Card] {
        let today = dayKey()
        if let hit: MomentCards = load("moments"), hit.day == today, hit.key == slot.key { return hit.cards }
        guard let found = try? await MusicAPI.playlists(slot.query) else { return [] }
        let cards = found.filter { $0.thumbnail != nil }.prefix(8).map {
            Card(id: $0.id, title: $0.title, subtitle: $0.subtitle, thumb: $0.thumbnail?.absoluteString, album: false)
        }
        if !cards.isEmpty { save(MomentCards(day: today, key: slot.key, cards: Array(cards)), "moments") }
        return Array(cards)
    }

    /// Playlists for any search, as cards (more For right now and Playlist picks while swiping).
    static func playlists(_ query: String) async -> [Card] {
        guard let found = try? await MusicAPI.playlists(query) else { return [] }
        return found.filter { $0.thumbnail != nil }.map {
            Card(id: $0.id, title: $0.title, subtitle: $0.subtitle, thumb: $0.thumbnail?.absoluteString, album: false)
        }
    }

    // MARK: Playlist picks

    static func picks() async -> [Card] {
        async let home = try? MusicAPI.home()
        async let explore = try? MusicAPI.explore()
        let shelves = (await home ?? []) + (await explore ?? [])
        var seen = Set<String>()
        let cards = shelves.flatMap(\.items).filter { ($0.kind == .playlist || $0.kind == .album) && seen.insert($0.id).inserted }
            .prefix(12).map { Card(id: $0.id, title: $0.title, subtitle: $0.subtitle, thumb: $0.thumbnail?.absoluteString, album: $0.kind == .album) }
        if !cards.isEmpty { save(Array(cards), "picks") }
        return Array(cards)
    }

    static var cachedPicks: [Card] { load("picks") ?? [] }

    // MARK: Disk

    private static func url(_ name: String) -> URL {
        FileManager.default.urls(for: .cachesDirectory, in: .userDomainMask)[0].appendingPathComponent("home-\(name).json")
    }

    private static func save<T: Encodable>(_ value: T, _ name: String) {
        if let data = try? JSONEncoder().encode(value) { try? data.write(to: url(name)) }
    }

    private static func load<T: Decodable>(_ name: String) -> T? {
        guard let data = try? Data(contentsOf: url(name)) else { return nil }
        return try? JSONDecoder().decode(T.self, from: data)
    }

    private static func dayKey() -> String {
        let f = DateFormatter()
        f.dateFormat = "yyyy-MM-dd"
        return f.string(from: Date())
    }
}
