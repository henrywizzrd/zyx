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
    }

    /// Every song imported, in the order it came in.
    private(set) var songs: [Song] = []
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
        }
        Log.add(.data, "offline music loaded: \(songs.count) songs, \(lists.count) playlists")
    }

    func song(_ id: String) -> Song? { songs.first { $0.id == id } }
    func list(_ id: UUID) -> List? { lists.first { $0.id == id } }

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
                            added: Date())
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

    /// Removes the song and its files from the phone (and from any playlist).
    func delete(_ id: String) {
        if let url = Self.audioURL(id) { try? FileManager.default.removeItem(at: url) }
        try? FileManager.default.removeItem(at: Self.coverURL(id))
        songs.removeAll { $0.id == id }
        for k in lists.indices { lists[k].songIDs.removeAll { $0 == id } }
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
        for k in lists.indices where lists[k].id != listID { lists[k].songIDs.removeAll { $0 == songID } }
        guard let k = lists.firstIndex(where: { $0.id == listID }), !lists[k].songIDs.contains(songID) else { return }
        lists[k].songIDs.append(songID)
        save()
        Log.add(.ui, "offline: song moved into a playlist (\(lists[k].songIDs.count) songs now)")
    }

    /// Takes the song out of its playlist: it shows loose on the page again.
    func takeOut(_ songID: String, from listID: UUID) {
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
        let snapshot = Saved(songs: songs, lists: lists)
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
