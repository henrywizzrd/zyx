import Foundation
import Observation
import ZYXCore

/// Library files are written one at a time, off the main thread, in the order they were asked for.
private let libraryWriter = DispatchQueue(label: "zyx.library.save", qos: .utility)

/// Keeps the Library in a JSON file in Application Support and saves shortly after each change.
@MainActor
@Observable
final class LibraryStore {
    private(set) var library: Library

    @ObservationIgnored private var saveTask: Task<Void, Never>?
    /// Lists and numbers worked out from the library (sorted lists, top artists, hours), kept until it changes.
    /// Before, every screen worked them out again each time it was drawn: a sort of every song for "liked", a walk
    /// through up to 5000 plays for the top artists.
    @ObservationIgnored private var memo: [String: AnyObject] = [:]
    private final class Box<T> {
        let value: T
        init(_ value: T) { self.value = value }
    }

    nonisolated static var folder: URL {
        FileManager.default.urls(for: .applicationSupportDirectory, in: .userDomainMask)[0]
    }

    nonisolated private static var fileURL: URL { folder.appendingPathComponent("library.json") }

    init() {
        let timer = Log.timer()
        let data = try? Data(contentsOf: Self.fileURL)
        do {
            library = try data.map { try JSONDecoder().decode(Library.self, from: $0) } ?? Library()
        } catch {
            Log.add(.error, "library file could not be read (\(data?.count ?? 0) bytes), starting empty: \(error)")
            library = Library()
        }
        Log.add(.data, "library loaded in \(timer.ms) ms: \(library.songs.count) songs, \(library.playlists.count) playlists, \(library.plays.count) plays, \((data?.count ?? 0) / 1024) KB")
    }

    func song(_ id: String) -> Song { library.song(id) }

    /// The change is made on a copy and kept only if something is different, so a change that changes nothing
    /// (remembering a song we already know) no longer redraws every screen that shows the library.
    @discardableResult
    func update<T>(_ change: (inout Library) -> T) -> T {
        var copy = library
        let result = change(&copy)
        if copy != library {
            library = copy
            memo.removeAll(keepingCapacity: true)
            scheduleSave()
        }
        return result
    }

    // MARK: Worked out once per change

    private func cached<T>(_ key: String, _ make: (Library) -> T) -> T {
        let lib = library   // read through the observed property, so views still redraw when the library changes
        if let hit = memo[key] as? Box<T> { return hit.value }
        let value = make(lib)
        memo[key] = Box(value)
        return value
    }

    /// Changes every hour, so numbers that depend on "now" are not kept for longer.
    private var hour: Int { Int(Date().timeIntervalSince1970 / 3600) }

    var liked: [Song] { cached("liked") { $0.liked } }
    var history: [Song] { cached("history") { $0.history } }
    var downloads: [Song] { cached("downloads") { $0.downloads } }
    var likedCount: Int { liked.count }

    func topArtists(days: Int = 30, limit: Int = 6) -> [(artist: String, plays: Int, seed: String)] {
        cached("top:\(days):\(limit):\(hour)") { $0.topArtists(days: days, limit: limit) }
    }

    func secondsThisMonth() -> Double {
        cached("month:\(hour)") { $0.secondsThisMonth() }
    }

    func listening(to artist: String) -> Library.ArtistListening {
        cached("artist:\(artist.lowercased())") { $0.listening(to: artist) }
    }

    /// Writes right away (the app is going to the background): waits for the file to be on disk.
    func saveNow() {
        saveTask?.cancel()
        let snapshot = library
        libraryWriter.sync { Self.write(snapshot) }
    }

    /// Half a second after the last change, off the main thread (encoding a few thousand songs and plays on the
    /// main thread was a visible hitch after every like, play or title).
    private func scheduleSave() {
        saveTask?.cancel()
        saveTask = Task { [weak self] in
            try? await Task.sleep(for: .milliseconds(500))
            guard let self, !Task.isCancelled else { return }
            let snapshot = self.library
            libraryWriter.async { Self.write(snapshot) }
        }
    }

    nonisolated private static func write(_ library: Library) {
        let timer = Log.timer()
        do {
            try FileManager.default.createDirectory(at: folder, withIntermediateDirectories: true)
            let data = try JSONEncoder().encode(library)
            try data.write(to: fileURL, options: .atomic)
            if timer.ms > 150 { Log.add(.data, "library saved in \(timer.ms) ms (\(data.count / 1024) KB, \(library.songs.count) songs, \(library.plays.count) plays)") }
        } catch {
            Log.add(.error, "library save failed: \(error)")
        }
    }
}
