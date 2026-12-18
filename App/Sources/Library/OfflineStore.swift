import AVFoundation
import Foundation
import Observation
import UIKit

/// Offline music (17/12, Tyson): songs imported from the Files app, kept only on this phone, for the App Store
/// build. Separate from the Library: its own folder and its own `offline.json`, and songs downloaded in the app are
/// never shown here. Each song has an ID starting with `local-`, so it can never be taken for a YouTube video ID.
/// Songs dragged onto each other become a playlist; a song in a playlist is no longer shown loose on the page.
@MainActor
@Observable
final class OfflineStore {
    static let shared = OfflineStore()

    struct Song: Codable, Equatable, Identifiable {
        let id: String
        var title: String
        var artist: String
        var duration: Double?
        /// The audio file's name in the Offline folder.
        var file: String
        /// The file had a cover picture (kept next to it); without one the page shows a note.
        var hasCover: Bool
        let added: Date
        /// The same song on another phone or in a friend's Offline music: its original file name and length
        /// ("song-dem-final|221"). Set at import; older songs get one from their name when loaded.
        var key: String?
        /// Name and artist as read from the file, for Edit song's Restore.
        var fileTitle: String?
        var fileArtist: String?
    }

    struct List: Codable, Equatable, Identifiable {
        let id: UUID
        var name: String
        var songIDs: [String]
        let created: Date
    }

    private struct Saved: Codable {
        var songs: [Song] = []
        var lists: [List] = []
        /// Liked offline songs, newest first (18/12, Tyson: their own Liked Songs, apart from YouTube's).
        /// Optional so files saved before it still load.
        var liked: [String]?
    }

    /// Offline Liked Songs as a playlist page: this ID stands for it wherever a playlist ID goes.
    nonisolated static let likedID = UUID(uuidString: "00000000-0000-0000-0000-00000000004C")!
    /// Songs hearted in Offline music, newest first. Not a playlist: a liked song still shows loose and in its
    /// playlist.
    private(set) var liked: [String] = []

    /// Every song imported, in the order it came in.
    private(set) var songs: [Song] = []
    /// Home's Import music from Files was tapped: the Offline music page opens the Files picker when it shows.
    var askImport = false
    private(set) var lists: [List] = []

    nonisolated static let prefix = "local-"
    nonisolated static func isLocal(_ id: String) -> Bool { id.hasPrefix(prefix) }
    nonisolated static var folder: URL { LibraryStore.folder.appendingPathComponent("Offline", isDirectory: true) }
    nonisolated private static var fileURL: URL { LibraryStore.folder.appendingPathComponent("offline.json") }
    nonisolated static func coverURL(_ id: String) -> URL { folder.appendingPathComponent("\(id).jpg") }
    /// The kinds of audio file iOS plays that are offered in the Files picker.
    nonisolated static let extensions = ["mp3", "m4a", "aac", "wav", "aif", "aiff", "caf", "flac", "mp4", "alac"]

    /// The song's audio file, wherever its extension: looked up on disk, so the player (which knows only the ID)
    /// can find it without asking this store.
    nonisolated static func audioURL(_ id: String) -> URL? {
        for ext in extensions {
            let url = folder.appendingPathComponent("\(id).\(ext)")
            if FileManager.default.fileExists(atPath: url.path) { return url }
        }
        return nil
    }

    private init() {
        if let data = try? Data(contentsOf: Self.fileURL),
           let saved = try? JSONDecoder().decode(Saved.self, from: data) {
            songs = saved.songs
            lists = saved.lists
            liked = saved.liked ?? []
        }
        // songs imported before Edit song: their key and original facts from what they have now
        var filled = false
        for k in songs.indices where songs[k].key == nil {
            songs[k].key = Self.makeKey(songs[k].title, songs[k].duration)
            songs[k].fileTitle = songs[k].title
            songs[k].fileArtist = songs[k].artist
            filled = true
        }
        if filled { save() }
        Log.add(.data, "offline music loaded: \(songs.count) songs, \(lists.count) playlists")
    }

    func song(_ id: String) -> Song? { songs.first { $0.id == id } }
    func list(_ id: UUID) -> List? {
        if id == Self.likedID { return List(id: id, name: "Liked Songs", songIDs: liked, created: .distantPast) }
        return lists.first { $0.id == id }
    }

    // MARK: Liked

    func isLiked(_ id: String) -> Bool { liked.contains(id) }

    func like(_ id: String) {
        guard song(id) != nil, !liked.contains(id) else { return }
        liked.insert(id, at: 0)
        save()
        Log.add(.ui, "offline: song liked (\(liked.count) liked)")
    }

    func unlike(_ id: String) {
        guard liked.contains(id) else { return }
        liked.removeAll { $0 == id }
        save()
        Log.add(.ui, "offline: song unliked (\(liked.count) liked)")
    }

    func toggleLike(_ id: String) {
        if isLiked(id) { unlike(id) } else { like(id) }
    }

    /// Songs not in any playlist, in the order they came in.
    var loose: [Song] {
        let inLists = Set(lists.flatMap(\.songIDs))
        return songs.filter { !inLists.contains($0.id) }
    }

    /// Puts what the app needs to show these songs (name, artist, length) where the player and the covers look,
    /// so the mini player and the full player show them like any other song. Changes nothing when already there.
    func share(with library: LibraryStore) {
        library.update { lib in
            for song in songs {
                lib.remember(song.id, title: song.title, artist: song.artist, duration: song.duration, thumb: nil)
            }
        }
    }

    // MARK: Importing

    struct ImportResult {
        var added: [Song] = []
        /// File name and why it was left out.
        var failed: [(name: String, reason: String)] = []
    }

    /// Copies each picked file into the Offline folder and reads its name, artist, cover and length from the file.
    /// A file iOS cannot play is not kept.
    func importFiles(_ urls: [URL], into library: LibraryStore) async -> ImportResult {
        let timer = Log.timer()
        var result = ImportResult()
        try? FileManager.default.createDirectory(at: Self.folder, withIntermediateDirectories: true)
        for url in urls {
            let name = url.lastPathComponent
            let id = Self.prefix + UUID().uuidString.lowercased()
            let ext = url.pathExtension.lowercased()
            guard Self.extensions.contains(ext) else {
                result.failed.append((name, "not a kind of audio file iOS plays"))
                continue
            }
            let target = Self.folder.appendingPathComponent("\(id).\(ext)")
            let scoped = url.startAccessingSecurityScopedResource()
            defer { if scoped { url.stopAccessingSecurityScopedResource() } }
            do {
                try FileManager.default.copyItem(at: url, to: target)
            } catch {
                result.failed.append((name, "could not be copied (\(error.localizedDescription))"))
                continue
            }
            let facts = await Self.readFacts(of: target, id: id)
            guard facts.playable else {
                try? FileManager.default.removeItem(at: target)
                try? FileManager.default.removeItem(at: Self.coverURL(id))
                result.failed.append((name, "iOS cannot play it"))
                continue
            }
            let fallback = url.deletingPathExtension().lastPathComponent
            let song = Song(id: id,
                            title: facts.title?.nonEmpty ?? fallback,
                            artist: facts.artist?.nonEmpty ?? "Unknown artist",
                            duration: facts.duration,
                            file: target.lastPathComponent,
                            hasCover: facts.cover,
                            added: Date(),
                            key: Self.makeKey(fallback, facts.duration),
                            fileTitle: facts.title?.nonEmpty ?? fallback,
                            fileArtist: facts.artist?.nonEmpty ?? "Unknown artist")
            songs.append(song)
            result.added.append(song)
        }
        save()
        share(with: library)
        let reasons = result.failed.map { "\($0.name): \($0.reason)" }.joined(separator: "; ")
        Log.add(.data, "offline: imported \(result.added.count) of \(urls.count) files in \(timer.ms) ms\(reasons.isEmpty ? "" : " · left out: " + reasons)")
        return result
    }

    private struct Facts {
        var playable = false
        var title: String?
        var artist: String?
        var duration: Double?
        var cover = false
    }

    nonisolated private static func readFacts(of url: URL, id: String) async -> Facts {
        let asset = AVURLAsset(url: url)
        var facts = Facts()
        facts.playable = (try? await asset.load(.isPlayable)) ?? false
        guard facts.playable else { return facts }
        if let time = try? await asset.load(.duration), time.seconds.isFinite, time.seconds > 0 {
            facts.duration = time.seconds
        }
        let items = (try? await asset.load(.commonMetadata)) ?? []
        func text(_ key: AVMetadataIdentifier) async -> String? {
            guard let item = AVMetadataItem.metadataItems(from: items, filteredByIdentifier: key).first else { return nil }
            return try? await item.load(.stringValue)
        }
        facts.title = await text(.commonIdentifierTitle)
        facts.artist = await text(.commonIdentifierArtist)
        if let item = AVMetadataItem.metadataItems(from: items, filteredByIdentifier: .commonIdentifierArtwork).first,
           let data = try? await item.load(.dataValue),
           let image = UIImage(data: data) {
            // kept at most 800 px on its long side: lists show it small, the player at most screen width
            let side = max(image.size.width, image.size.height)
            let scale = min(1, 800 / max(side, 1))
            let size = CGSize(width: image.size.width * scale, height: image.size.height * scale)
            let small = UIGraphicsImageRenderer(size: size).image { _ in image.draw(in: CGRect(origin: .zero, size: size)) }
            if (try? small.jpegData(compressionQuality: 0.85)?.write(to: coverURL(id), options: .atomic)) != nil {
                facts.cover = true
            }
        }
        return facts
    }

    // MARK: Changes

    /// "Sóng Đêm (final).m4a", 221.4 s → "sóng đêm (final)|221"
    nonisolated static func makeKey(_ name: String, _ duration: Double?) -> String {
        let clean = name.lowercased().trimmingCharacters(in: .whitespacesAndNewlines)
        return "\(clean)|\(Int((duration ?? 0).rounded()))"
    }

    /// The file's original cover, kept aside the first time a person changes it (Edit song's Restore).
    nonisolated static func originalCoverURL(_ id: String) -> URL { folder.appendingPathComponent("\(id).orig.jpg") }

    /// Name and artist from Edit song.
    func rename(_ id: String, title: String, artist: String) {
        guard let k = songs.firstIndex(where: { $0.id == id }) else { return }
        let t = title.trimmingCharacters(in: .whitespacesAndNewlines)
        let a = artist.trimmingCharacters(in: .whitespacesAndNewlines)
        if !t.isEmpty { songs[k].title = t }
        songs[k].artist = a.isEmpty ? "Unknown artist" : a
        save()
    }

    /// A new cover (nil: none). The file's own cover is kept aside the first time, so it can be put back.
    func setCover(_ id: String, jpeg: Data?) {
        guard let k = songs.firstIndex(where: { $0.id == id }) else { return }
        let url = Self.coverURL(id)
        let original = Self.originalCoverURL(id)
        if FileManager.default.fileExists(atPath: url.path), !FileManager.default.fileExists(atPath: original.path) {
            try? FileManager.default.copyItem(at: url, to: original)
        }
        if let jpeg {
            try? FileManager.default.createDirectory(at: Self.folder, withIntermediateDirectories: true)
            try? jpeg.write(to: url, options: .atomic)
            songs[k].hasCover = true
        } else {
            try? FileManager.default.removeItem(at: url)
            songs[k].hasCover = false
        }
        save()
    }

    /// Puts the file's own cover back (or none, when it came without one).
    func restoreCover(_ id: String) {
        guard let k = songs.firstIndex(where: { $0.id == id }) else { return }
        let url = Self.coverURL(id)
        let original = Self.originalCoverURL(id)
        if FileManager.default.fileExists(atPath: original.path) {
            try? FileManager.default.removeItem(at: url)
            try? FileManager.default.copyItem(at: original, to: url)
            songs[k].hasCover = true
        } else if FileManager.default.fileExists(atPath: url.path) {
            songs[k].hasCover = true
        }
        save()
    }

    func hasOriginalCover(_ id: String) -> Bool {
        FileManager.default.fileExists(atPath: Self.originalCoverURL(id).path)
    }

    /// Removes the song and its files from the phone (and from any playlist).
    func delete(_ id: String) {
        if let url = Self.audioURL(id) { try? FileManager.default.removeItem(at: url) }
        try? FileManager.default.removeItem(at: Self.coverURL(id))
        try? FileManager.default.removeItem(at: Self.originalCoverURL(id))
        songs.removeAll { $0.id == id }
        for k in lists.indices { lists[k].songIDs.removeAll { $0 == id } }
        liked.removeAll { $0 == id }
        save()
        Log.add(.ui, "offline: song deleted")
    }

    @discardableResult
    func createList(named name: String, songIDs: [String] = []) -> UUID {
        // a song is in one playlist at a time
        for k in lists.indices { lists[k].songIDs.removeAll { songIDs.contains($0) } }
        let list = List(id: UUID(), name: name, songIDs: songIDs, created: Date())
        lists.insert(list, at: 0)
        save()
        Log.add(.ui, "offline: playlist created with \(songIDs.count) songs")
        return list.id
    }

    /// Moves the song into the playlist (out of any other one).
    func move(_ songID: String, into listID: UUID) {
        if listID == Self.likedID { like(songID); return }
        for k in lists.indices where lists[k].id != listID { lists[k].songIDs.removeAll { $0 == songID } }
        guard let k = lists.firstIndex(where: { $0.id == listID }), !lists[k].songIDs.contains(songID) else { return }
        lists[k].songIDs.append(songID)
        save()
        Log.add(.ui, "offline: song moved into a playlist (\(lists[k].songIDs.count) songs now)")
    }

    /// Takes the song out of its playlist: it shows loose on the page again.
    func takeOut(_ songID: String, from listID: UUID) {
        if listID == Self.likedID { unlike(songID); return }
        guard let k = lists.firstIndex(where: { $0.id == listID }) else { return }
        lists[k].songIDs.removeAll { $0 == songID }
        save()
    }

    func rename(_ listID: UUID, to name: String) {
        let clean = name.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !clean.isEmpty, let k = lists.firstIndex(where: { $0.id == listID }) else { return }
        lists[k].name = clean
        save()
    }

    /// Deletes the playlist only: its songs go back onto the page.
    func deleteList(_ listID: UUID) {
        lists.removeAll { $0.id == listID }
        save()
        Log.add(.ui, "offline: playlist deleted, its songs are loose again")
    }

    private func save() {
        let snapshot = Saved(songs: songs, lists: lists, liked: liked)
        do {
            try FileManager.default.createDirectory(at: LibraryStore.folder, withIntermediateDirectories: true)
            try JSONEncoder().encode(snapshot).write(to: Self.fileURL, options: .atomic)
        } catch {
            Log.add(.error, "offline music could not be saved: \(error)")
        }
    }
}

private extension String {
    var nonEmpty: String? {
        let clean = trimmingCharacters(in: .whitespacesAndNewlines)
        return clean.isEmpty ? nil : clean
    }
}
