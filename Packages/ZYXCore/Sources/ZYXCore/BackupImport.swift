import Foundation

/// The main ZYX app's library backup (library_backups.data, see src/data/db.ts LibraryDump in the React Native app).
/// Rows are arrays:
///   tracks    [id, title, artist, album, duration seconds, thumb]
///   liked     [track id, liked at]
///   playlists [id, title, public, created, updated, cover, description]
///   items     [playlist id, track id, position, added at]
///   history   [track id, played at, context kind, context id, context title, context thumb, seconds]
/// Times are Unix milliseconds.
public struct BackupDump: Equatable, Sendable {
    public struct Track: Equatable, Sendable {
        public let id: String
        public let title: String?
        public let artist: String?
        public let duration: Double?
        public let thumb: String?
    }

    public struct PlaylistEntry: Equatable, Sendable {
        public let id: String
        public let title: String
        public let created: Date
        public var songIDs: [String]
    }

    /// A like or a play: which song, when.
    public struct Event: Equatable, Sendable {
        public let id: String
        public let at: Date
    }

    public var tracks: [Track] = []
    public var liked: [Event] = []
    public var playlists: [PlaylistEntry] = []
    public var history: [Event] = []

    /// Reads the `data` JSON object. Rows that are not YouTube video IDs (or are malformed) are skipped.
    public static func parse(_ object: Any?) -> BackupDump? {
        guard let root = object as? [String: Any] else { return nil }
        var dump = BackupDump()
        for row in rows(root["tracks"]) {
            guard let id = row.first as? String, YouTubeLink.isID(id) else { continue }
            dump.tracks.append(Track(id: id, title: string(row, 1), artist: string(row, 2),
                                     duration: number(row, 4).flatMap { $0 > 0 ? $0 : nil }, thumb: string(row, 5)))
        }
        for row in rows(root["liked"]) {
            guard let id = row.first as? String, YouTubeLink.isID(id) else { continue }
            dump.liked.append(Event(id: id, at: date(number(row, 1))))
        }
        var items: [String: [(Double, String)]] = [:]
        for row in rows(root["items"]) {
            guard let list = string(row, 0), let track = string(row, 1), YouTubeLink.isID(track) else { continue }
            items[list, default: []].append((number(row, 2) ?? 0, track))
        }
        for row in rows(root["playlists"]) {
            guard let id = string(row, 0) else { continue }
            let ordered = (items[id] ?? []).sorted { $0.0 < $1.0 }.map(\.1)
            var seen = Set<String>()
            dump.playlists.append(PlaylistEntry(id: id, title: string(row, 1) ?? "Playlist", created: date(number(row, 3)),
                                                songIDs: ordered.filter { seen.insert($0).inserted }))
        }
        for row in rows(root["history"]) {
            guard let id = row.first as? String, YouTubeLink.isID(id) else { continue }
            dump.history.append(Event(id: id, at: date(number(row, 1))))
        }
        return dump
    }

    private static func rows(_ value: Any?) -> [[Any]] { (value as? [Any])?.compactMap { $0 as? [Any] } ?? [] }
    private static func string(_ row: [Any], _ i: Int) -> String? {
        guard row.indices.contains(i), let s = row[i] as? String, !s.isEmpty else { return nil }
        return s
    }
    private static func number(_ row: [Any], _ i: Int) -> Double? {
        guard row.indices.contains(i) else { return nil }
        return (row[i] as? NSNumber)?.doubleValue
    }
    /// Milliseconds (the app's format); a value that looks like seconds is taken as seconds.
    private static func date(_ value: Double?) -> Date {
        guard let value, value > 0 else { return Date(timeIntervalSince1970: 0) }
        return Date(timeIntervalSince1970: value > 100_000_000_000 ? value / 1000 : value)
    }
}

public struct RestoreSummary: Equatable, Sendable {
    public var songs = 0
    public var liked = 0
    public var playlists = 0
    public var plays = 0

    public init() {}
}

extension Library {
    /// Adds a backup to this library without removing anything. Running it twice changes nothing more.
    @discardableResult
    public mutating func merge(_ dump: BackupDump) -> RestoreSummary {
        var summary = RestoreSummary()
        for t in dump.tracks {
            var song = songs[t.id] ?? Song(id: t.id)
            if song.title == nil, let title = t.title { song.title = title }
            if song.artist == nil, let artist = t.artist { song.artist = artist }
            if song.duration == nil, let d = t.duration { song.duration = d }
            if song.thumb == nil, let thumb = t.thumb, thumb.hasPrefix("http") { song.thumb = thumb }
            if songs[t.id] == nil { summary.songs += 1 }
            songs[t.id] = song
        }
        for like in dump.liked where songs[like.id]?.likedAt == nil {
            var song = songs[like.id] ?? Song(id: like.id)
            song.likedAt = like.at
            songs[like.id] = song
            summary.liked += 1
        }
        var plays: [String: (count: Int, last: Date)] = [:]
        for play in dump.history {
            let previous = plays[play.id]
            plays[play.id] = ((previous?.count ?? 0) + 1, max(previous?.last ?? .distantPast, play.at))
        }
        for (id, info) in plays {
            var song = songs[id] ?? Song(id: id)
            if song.lastPlayed.map({ $0 < info.last }) ?? true { song.lastPlayed = info.last }
            song.playCount = max(song.playCount, info.count)
            songs[id] = song
            summary.plays += info.count
        }
        for entry in dump.playlists where !playlists.contains(where: { $0.restoredFrom == entry.id }) {
            playlists.append(Playlist(id: UUID(), name: entry.title, songIDs: entry.songIDs, created: entry.created,
                                      restoredFrom: entry.id))
            for id in entry.songIDs where songs[id] == nil { songs[id] = Song(id: id) }
            summary.playlists += 1
        }
        addPlays(dump.history.map { Play(id: $0.id, at: $0.at) })
        trimHistoryAfterMerge()
        return summary
    }
}
