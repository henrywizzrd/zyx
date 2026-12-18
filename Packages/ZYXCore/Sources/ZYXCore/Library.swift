import Foundation

/// One play of a song.
public struct Play: Codable, Equatable, Sendable {
    public let id: String
    public let at: Date

    public init(id: String, at: Date) {
        self.id = id
        self.at = at
    }
}

/// A song the app knows about, by YouTube video ID.
public struct Song: Codable, Equatable, Identifiable, Sendable {
    public let id: String
    public var title: String?
    public var artist: String?
    /// Square cover art from YouTube Music, when known (YouTube's video thumbnail is used otherwise).
    public var thumb: String?
    public var duration: Double?
    public var likedAt: Date?
    public var lastPlayed: Date?
    public var playCount: Int
    public var downloadedAt: Date?

    public init(id: String) {
        self.id = id
        playCount = 0
    }

    public var isLiked: Bool { likedAt != nil }
    public var isDownloaded: Bool { downloadedAt != nil }
}

public struct Playlist: Codable, Equatable, Identifiable, Sendable {
    public let id: UUID
    public var name: String
    public var songIDs: [String]
    public let created: Date
    /// The main app's playlist ID when this came from a restored backup, so restoring again adds no copy.
    public var restoredFrom: String?

    public init(id: UUID, name: String, songIDs: [String], created: Date, restoredFrom: String? = nil) {
        self.id = id
        self.name = name
        self.songIDs = songIDs
        self.created = created
        self.restoredFrom = restoredFrom
    }
}

/// Everything the user keeps on the phone: songs they played, liked or downloaded, and their playlists.
/// Plain value with no file access, so every rule here is unit tested.
public struct Library: Codable, Equatable, Sendable {
    public internal(set) var songs: [String: Song] = [:]
    public internal(set) var playlists: [Playlist] = []
    /// Every play, oldest first (optional so libraries saved before it existed still load).
    public internal(set) var playLog: [Play]?

    public var plays: [Play] { playLog ?? [] }

    /// My Collection: the cards on the globe, by slot. "song:<video id>" or "list:<playlist UUID>"; nil is empty.
    public internal(set) var collectionSlots: [String?]?
    /// One slot per place of the globe layout (CollectionLayout), 112 like the main app.
    public static let collectionCapacity = CollectionLayout.places.count

    public var collection: [String?] {
        let slots = Array((collectionSlots ?? []).prefix(Self.collectionCapacity))
        return slots + Array(repeating: nil, count: max(0, Self.collectionCapacity - slots.count))
    }

    /// Edit mode: the card at `from` goes to `to`; whatever was at `to` takes its old place.
    public mutating func swapInCollection(_ from: Int, _ to: Int) {
        var slots = collection
        guard slots.indices.contains(from), slots.indices.contains(to), from != to else { return }
        slots.swapAt(from, to)
        collectionSlots = slots
    }

    /// Puts an item on the globe: at `slot` if given and empty, else the first empty slot. False when full or already there.
    @discardableResult
    public mutating func addToCollection(_ key: String, at slot: Int? = nil) -> Bool {
        var slots = collection
        guard !slots.contains(key) else { return false }
        let target = slot.flatMap { slots.indices.contains($0) && slots[$0] == nil ? $0 : nil } ?? slots.firstIndex(where: { $0 == nil })
        guard let target else { return false }
        slots[target] = key
        collectionSlots = slots
        return true
    }

    public mutating func removeFromCollection(at slot: Int) {
        var slots = collection
        guard slots.indices.contains(slot) else { return }
        slots[slot] = nil
        collectionSlots = slots
    }

    public var collectionIsFull: Bool { !collection.contains(where: { $0 == nil }) }
    public static let playLogLimit = 5000

    public static let historyLimit = 100

    public init() {}

    public func song(_ id: String) -> Song { songs[id] ?? Song(id: id) }

    private mutating func edit(_ id: String, _ change: (inout Song) -> Void) {
        var song = songs[id] ?? Song(id: id)
        change(&song)
        songs[id] = song
    }

    // MARK: Song facts

    public mutating func setTitle(_ title: String, for id: String) {
        let clean = title.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !clean.isEmpty else { return }
        edit(id) { $0.title = clean }
    }

    /// The artist a person typed for a song they imported (Edit song). Empty clears it.
    public mutating func setArtist(_ artist: String, for id: String) {
        let clean = artist.trimmingCharacters(in: .whitespacesAndNewlines)
        edit(id) { $0.artist = clean.isEmpty ? nil : clean }
    }

    /// Facts from a search result or album: filled in only where we know nothing yet (except a better cover).
    public mutating func remember(_ id: String, title: String?, artist: String?, duration: Double?, thumb: URL?) {
        edit(id) { song in
            if song.title == nil, let title, !title.isEmpty { song.title = title }
            if song.artist == nil, let artist, !artist.isEmpty { song.artist = artist }
            if song.duration == nil, let duration, duration > 0 { song.duration = duration }
            if let thumb { song.thumb = thumb.absoluteString }
        }
    }

    public mutating func setDuration(_ seconds: Double, for id: String) {
        guard seconds.isFinite, seconds > 0 else { return }
        edit(id) { $0.duration = seconds }
    }

    /// Likes or unlikes. Returns whether the song is liked afterwards.
    @discardableResult
    public mutating func toggleLike(_ id: String, at date: Date = Date()) -> Bool {
        var liked = false
        edit(id) { song in
            song.likedAt = song.likedAt == nil ? date : nil
            liked = song.likedAt != nil
        }
        return liked
    }

    public mutating func notePlayed(_ id: String, at date: Date = Date()) {
        edit(id) {
            $0.lastPlayed = date
            $0.playCount += 1
        }
        addPlays([Play(id: id, at: date)])
        trimHistory()
    }

    mutating func addPlays(_ new: [Play]) {
        var log = playLog ?? []
        // One play that is not older than the last one (every song played on this phone): add it at the end. Only the
        // entries of that same second can be the same play. Before, each play rebuilt a set of up to 5000 keys and
        // sorted the whole log.
        if new.count == 1, let play = new.first, log.last.map({ $0.at <= play.at }) ?? true {
            let second = Int(play.at.timeIntervalSince1970)
            var i = log.count - 1
            while i >= 0, Int(log[i].at.timeIntervalSince1970) == second {
                if log[i].id == play.id { return }
                i -= 1
            }
            log.append(play)
            if log.count > Self.playLogLimit { log.removeFirst(log.count - Self.playLogLimit) }
            playLog = log
            return
        }
        let known = Set(log.map { "\($0.id)@\(Int($0.at.timeIntervalSince1970))" })
        log += new.filter { !known.contains("\($0.id)@\(Int($0.at.timeIntervalSince1970))") }
        log.sort { $0.at < $1.at }
        if log.count > Self.playLogLimit { log.removeFirst(log.count - Self.playLogLimit) }
        playLog = log
    }

    public mutating func setDownloaded(_ id: String, at date: Date?) {
        edit(id) { $0.downloadedAt = date }
    }

    mutating func trimHistoryAfterMerge() { trimHistory() }

    /// Keeps only the newest plays so the file stays small. Liked, downloaded and playlist songs keep their facts.
    private mutating func trimHistory() {
        let played = songs.values.filter { $0.lastPlayed != nil }
        guard played.count > Self.historyLimit else { return }
        let keep = Set(played.sorted { $0.lastPlayed! > $1.lastPlayed! }.prefix(Self.historyLimit).map(\.id))
        let inPlaylists = Set(playlists.flatMap(\.songIDs))
        for song in played where !keep.contains(song.id) {
            if song.isLiked || song.isDownloaded || inPlaylists.contains(song.id) {
                songs[song.id]?.lastPlayed = nil
            } else {
                songs[song.id] = nil
            }
        }
    }

    // MARK: Lists

    public var history: [Song] {
        songs.values.filter { $0.lastPlayed != nil }.sorted { $0.lastPlayed! > $1.lastPlayed! }
    }

    public var liked: [Song] {
        songs.values.filter(\.isLiked).sorted { $0.likedAt! > $1.likedAt! }
    }

    public var downloads: [Song] {
        songs.values.filter(\.isDownloaded).sorted { $0.downloadedAt! > $1.downloadedAt! }
    }

    // MARK: Playlists

    public func playlist(_ id: UUID) -> Playlist? { playlists.first { $0.id == id } }

    @discardableResult
    public mutating func createPlaylist(named name: String, at date: Date = Date()) -> UUID {
        let clean = name.trimmingCharacters(in: .whitespacesAndNewlines)
        let playlist = Playlist(id: UUID(), name: clean.isEmpty ? "New playlist" : clean, songIDs: [], created: date)
        playlists.insert(playlist, at: 0)
        return playlist.id
    }

    /// A playlist made from an import: the songs in the given order, repeats kept (as on lab, so the playlist is the
    /// same as on Spotify / YouTube Music). Songs not known yet are added to the library.
    @discardableResult
    public mutating func createPlaylist(named name: String, songIDs: [String], at date: Date = Date()) -> UUID {
        let id = createPlaylist(named: name, at: date)
        if let i = playlists.firstIndex(where: { $0.id == id }) { playlists[i].songIDs = songIDs }
        for songID in songIDs where songs[songID] == nil { songs[songID] = Song(id: songID) }
        return id
    }

    public mutating func renamePlaylist(_ id: UUID, to name: String) {
        let clean = name.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !clean.isEmpty, let i = playlists.firstIndex(where: { $0.id == id }) else { return }
        playlists[i].name = clean
    }

    public mutating func deletePlaylist(_ id: UUID) {
        playlists.removeAll { $0.id == id }
    }

    /// Moves a playlist to `index` in the list (your own order in Library). Out-of-range indexes go to the end.
    public mutating func movePlaylist(_ id: UUID, to index: Int) {
        guard let from = playlists.firstIndex(where: { $0.id == id }) else { return }
        let list = playlists.remove(at: from)
        playlists.insert(list, at: min(max(0, index), playlists.count))
    }

    /// Adds a song at the end. A song already in the playlist is not added twice. Returns whether it was added.
    @discardableResult
    public mutating func add(_ songID: String, to playlistID: UUID) -> Bool {
        guard let i = playlists.firstIndex(where: { $0.id == playlistID }),
              !playlists[i].songIDs.contains(songID) else { return false }
        playlists[i].songIDs.append(songID)
        if songs[songID] == nil { songs[songID] = Song(id: songID) }
        return true
    }

    public mutating func remove(_ songID: String, from playlistID: UUID) {
        guard let i = playlists.firstIndex(where: { $0.id == playlistID }) else { return }
        playlists[i].songIDs.removeAll { $0 == songID }
    }

    public mutating func moveSong(in playlistID: UUID, from source: IndexSet, to destination: Int) {
        guard let i = playlists.firstIndex(where: { $0.id == playlistID }) else { return }
        var ids = playlists[i].songIDs
        let moving = source.sorted().filter { ids.indices.contains($0) }.map { ids[$0] }
        let target = destination - source.filter { $0 < destination }.count
        for index in source.sorted(by: >) where ids.indices.contains(index) { ids.remove(at: index) }
        ids.insert(contentsOf: moving, at: min(max(target, 0), ids.count))
        playlists[i].songIDs = ids
    }
}
