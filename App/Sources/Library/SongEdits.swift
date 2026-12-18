import AVFoundation
import Foundation
import Observation
import UIKit
import ZYXCore

/// Edit song (18/12, Tyson): a person's own name, artist, album, lyrics and cover for a song imported from Files.
/// Kept on this phone (`songedits.json`) and, when signed in, in the account (table `song_edits`, covers in the
/// private bucket `song-covers`), so another phone with the same file gets them too. A `.zyxsong` file carries the
/// same edits to a friend (cover and lyrics, never the music). Lyrics are only what the person types or opens:
/// nothing is looked up for them here.
@MainActor
@Observable
final class SongEdits {
    static let shared = SongEdits()

    /// One timed line: its words, when it starts and when it ends (seconds).
    struct Line: Codable, Equatable, Identifiable {
        var id = UUID()
        var start: Double
        var end: Double
        var text: String
    }

    struct EditLyrics: Codable, Equatable {
        /// Timed: the lines light up on time. Text: a page of words that does not move with the music.
        var timed: Bool
        var text: String
        var lines: [Line]

        var isEmpty: Bool { lines.isEmpty && text.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty }
    }

    struct Edit: Codable, Equatable {
        var key: String
        var album: String?
        var lyrics: EditLyrics?
        var updated: Date
    }

    /// The part of a timed song with no words that shows ♪ in the player: at least this long.
    nonisolated static let musicGap: Double = 3
    /// The line the player draws as dots (a part with no words).
    nonisolated static let musicMark = "\u{266A}"

    /// By offline song ID.
    private(set) var byID: [String: Edit] = [:]
    /// A `.zyxsong` someone opened, waiting for the person to choose the song it goes on.
    var incoming: Shared?
    /// The song Edit song is open on.
    var editing: String?

    /// Opens Edit song once the menu or popup it was chosen in has gone (two can't show at once).
    func startEditing(_ id: String?) {
        guard let id else { return }
        Task {
            try? await Task.sleep(for: .milliseconds(350))
            editing = id
            Log.add(.ui, "edit song: opened")
        }
    }

    nonisolated private static var fileURL: URL { LibraryStore.folder.appendingPathComponent("songedits.json") }

    private init() {
        if let data = try? Data(contentsOf: Self.fileURL),
           let saved = try? JSONDecoder().decode([String: Edit].self, from: data) {
            byID = saved
        }
    }

    func edit(_ id: String) -> Edit? { byID[id] }

    private func persist() {
        do {
            try FileManager.default.createDirectory(at: LibraryStore.folder, withIntermediateDirectories: true)
            try JSONEncoder().encode(byID).write(to: Self.fileURL, options: .atomic)
        } catch {
            Log.add(.error, "song edits could not be saved: \(error)")
        }
    }

    // MARK: Saving an edit

    enum CoverChange: Equatable {
        case keep
        case picture(Data)   // a square JPEG
        case none
        case fromFile
    }

    /// Saves what Edit song shows: on the phone at once, then in the account when signed in.
    func save(_ id: String, title: String, artist: String, album: String, lyrics: EditLyrics?, cover: CoverChange,
              library: LibraryStore, account: AccountStore) {
        let offline = OfflineStore.shared
        guard let song = offline.song(id) else { return }
        offline.rename(id, title: title, artist: artist)
        if let saved = offline.song(id) {
            library.update { lib in
                lib.setTitle(saved.title, for: id)
                lib.setArtist(saved.artist, for: id)
            }
        }
        switch cover {
        case .keep: break
        case .picture(let jpeg): offline.setCover(id, jpeg: jpeg)
        case .none: offline.setCover(id, jpeg: nil)
        case .fromFile: offline.restoreCover(id)
        }
        if cover != .keep { CoverVersions.shared.changed(id) }
        let cleanAlbum = album.trimmingCharacters(in: .whitespacesAndNewlines)
        let keptLyrics = (lyrics?.isEmpty ?? true) ? nil : lyrics.map(Self.tidy)
        let key = song.key ?? OfflineStore.makeKey(song.title, song.duration)
        byID[id] = Edit(key: key, album: cleanAlbum.isEmpty ? nil : cleanAlbum, lyrics: keptLyrics, updated: Date())
        persist()
        Log.add(.ui, "edit song: saved · lyrics \(keptLyrics.map { $0.timed ? "timed, \($0.lines.count) lines" : "text" } ?? "none") · cover \(Self.name(cover))")
        Task { await push(id, account: account) }
    }

    /// Back to what the file says: its name, artist and cover, no album, no lyrics.
    func restore(_ id: String, library: LibraryStore, account: AccountStore) {
        guard let song = OfflineStore.shared.song(id) else { return }
        save(id, title: song.fileTitle ?? song.title, artist: song.fileArtist ?? song.artist, album: "", lyrics: nil,
             cover: .fromFile, library: library, account: account)
        Log.add(.ui, "edit song: restored from the file")
    }

    private static func name(_ cover: CoverChange) -> String {
        switch cover {
        case .keep: "kept"
        case .picture: "new picture"
        case .none: "removed"
        case .fromFile: "from the file"
        }
    }

    /// Lines in time order, each ending before the next starts, empty ones dropped.
    nonisolated static func tidy(_ lyrics: EditLyrics) -> EditLyrics {
        var out = lyrics
        var lines = lyrics.lines.filter { !$0.text.trimmingCharacters(in: .whitespaces).isEmpty }.sorted { $0.start < $1.start }
        for k in lines.indices {
            lines[k].text = lines[k].text.trimmingCharacters(in: .whitespaces)
            if k + 1 < lines.count { lines[k].end = min(lines[k].end, lines[k + 1].start) }
            lines[k].end = max(lines[k].end, lines[k].start + 0.3)
        }
        out.lines = lines
        return out
    }

    // MARK: What the player shows

    /// The person's own lyrics for this song, as the player reads them. Timed: a ♪ line where at least
    /// `musicGap` seconds have no words (before the first line too).
    func lyrics(for id: String) -> Lyrics? {
        guard let mine = byID[id]?.lyrics, !mine.isEmpty else { return nil }
        return Self.playerLyrics(mine)
    }

    nonisolated static func playerLyrics(_ mine: EditLyrics) -> Lyrics {
        // Text, or Timed with no line placed yet: the words as a page
        guard mine.timed, !mine.lines.isEmpty else { return .plain(mine.text, source: "added by you") }
        var out: [LyricLine] = []
        let lines = mine.lines.sorted { $0.start < $1.start }
        if let first = lines.first, first.start >= musicGap { out.append(LyricLine(time: 0, text: musicMark)) }
        for (k, line) in lines.enumerated() {
            out.append(LyricLine(time: line.start, text: line.text))
            let next = k + 1 < lines.count ? lines[k + 1].start : nil
            if let next, next - line.end >= musicGap { out.append(LyricLine(time: line.end, text: musicMark)) }
        }
        return Lyrics(lines: out, source: "added by you")
    }

    // MARK: The account

    private struct Row: Codable {
        let song_key: String
        let title: String?
        let artist: String?
        let album: String?
        let lyrics: EditLyrics?
        let has_cover: Bool
        let updated_at: String?
    }

    private func coverPath(_ user: String, _ key: String) -> String {
        // the key holds a file name: base64 of it keeps the path to plain letters
        let safe = key.data(using: .utf8)!.base64EncodedString()
            .replacingOccurrences(of: "/", with: "_").replacingOccurrences(of: "+", with: "-").replacingOccurrences(of: "=", with: "")
        return "song-covers/\(user)/\(safe.prefix(120)).jpg"
    }

    /// Sends one song's edit to the account (nothing when signed out).
    func push(_ id: String, account: AccountStore) async {
        guard let user = account.userID, let song = OfflineStore.shared.song(id), let edit = byID[id] else { return }
        let timer = Log.timer()
        do {
            if song.hasCover, let jpeg = try? Data(contentsOf: OfflineStore.coverURL(id)) {
                try await account.putFile(coverPath(user, edit.key), data: jpeg, type: "image/jpeg")
            } else {
                try? await account.deleteFile(coverPath(user, edit.key))
            }
            var body: [String: Any] = ["user_id": user, "song_key": edit.key, "title": song.title, "artist": song.artist,
                                       "album": edit.album ?? NSNull(), "has_cover": song.hasCover,
                                       "updated_at": ISO8601DateFormatter().string(from: edit.updated)]
            if let lyrics = edit.lyrics, let data = try? JSONEncoder().encode(lyrics),
               let json = try? JSONSerialization.jsonObject(with: data) {
                body["lyrics"] = json
            } else {
                body["lyrics"] = NSNull()
            }
            try await account.api("rest/v1/song_edits?on_conflict=user_id,song_key", body: body,
                                  prefer: "resolution=merge-duplicates,return=minimal")
            Log.add(.net, "edit song: saved to the account in \(timer.ms) ms")
        } catch {
            Log.add(.net, "edit song: account save failed: \(error.localizedDescription)")
        }
    }

    /// Takes the account's edits for songs on this phone that are newer than the phone's own (another phone, or
    /// this phone before the app was reinstalled).
    func pull(account: AccountStore, library: LibraryStore) async {
        guard let user = account.userID else { return }
        let offline = OfflineStore.shared
        guard !offline.songs.isEmpty else { return }
        do {
            let data = try await account.api("rest/v1/song_edits?select=song_key,title,artist,album,lyrics,has_cover,updated_at",
                                             method: "GET")
            let rows = try JSONDecoder().decode([Row].self, from: data)
            var taken = 0
            for row in rows {
                guard let song = offline.songs.first(where: { $0.key == row.song_key }) else { continue }
                let theirs = row.updated_at.flatMap(Self.parseDate) ?? .distantPast
                if let mine = byID[song.id], mine.updated >= theirs { continue }
                offline.rename(song.id, title: row.title ?? song.title, artist: row.artist ?? song.artist)
                if let saved = offline.song(song.id) {
                    library.update { lib in
                        lib.setTitle(saved.title, for: song.id)
                        lib.setArtist(saved.artist, for: song.id)
                    }
                }
                if row.has_cover, let jpeg = try? await account.getFile(coverPath(user, row.song_key)) {
                    offline.setCover(song.id, jpeg: jpeg)
                    CoverVersions.shared.changed(song.id)
                }
                byID[song.id] = Edit(key: row.song_key, album: row.album, lyrics: row.lyrics, updated: theirs)
                taken += 1
            }
            if taken > 0 { persist() }
            Log.add(.net, "edit song: \(rows.count) edits in the account, \(taken) taken on this phone")
        } catch {
            Log.add(.net, "edit song: reading the account failed: \(error.localizedDescription)")
        }
    }

    nonisolated private static func parseDate(_ text: String) -> Date? {
        let full = ISO8601DateFormatter()
        full.formatOptions = [.withInternetDateTime, .withFractionalSeconds]
        return full.date(from: text) ?? ISO8601DateFormatter().date(from: text)
    }

    // MARK: Sharing with a friend (.zyxsong)

    /// What a `.zyxsong` file holds: the edits and how to find the same song, never the music.
    struct Shared: Codable, Identifiable {
        var v = 1
        let key: String
        let title: String
        let artist: String
        let album: String?
        let duration: Double?
        let lyrics: EditLyrics?
        /// The cover as JPEG, base64.
        let cover: String?
        var id: String { key }
    }

    /// Writes the song's edits to a `.zyxsong` file to send. Nil when the song is gone.
    func exportFile(_ id: String) -> URL? {
        guard let song = OfflineStore.shared.song(id) else { return nil }
        let edit = byID[id]
        let cover = song.hasCover ? (try? Data(contentsOf: OfflineStore.coverURL(id)))?.base64EncodedString() : nil
        let shared = Shared(key: song.key ?? OfflineStore.makeKey(song.title, song.duration), title: song.title,
                            artist: song.artist, album: edit?.album, duration: song.duration, lyrics: edit?.lyrics, cover: cover)
        let name = song.title.components(separatedBy: CharacterSet(charactersIn: "/\\:?*\"<>|")).joined(separator: " ")
        let url = FileManager.default.temporaryDirectory.appendingPathComponent("\(name).zyxsong")
        do {
            try JSONEncoder().encode(shared).write(to: url, options: .atomic)
            Log.add(.ui, "edit song: shared file made (\(cover == nil ? "no cover" : "with cover"), \(edit?.lyrics == nil ? "no lyrics" : "lyrics"))")
            return url
        } catch {
            Log.add(.error, "edit song: shared file failed: \(error)")
            return nil
        }
    }

    /// Reads a `.zyxsong` someone opened. It waits in `incoming` for the person to choose the song.
    func open(_ url: URL) {
        let scoped = url.startAccessingSecurityScopedResource()
        defer { if scoped { url.stopAccessingSecurityScopedResource() } }
        guard let data = try? Data(contentsOf: url), let shared = try? JSONDecoder().decode(Shared.self, from: data) else {
            Log.add(.error, "edit song: a .zyxsong file could not be read")
            return
        }
        incoming = shared
        Log.add(.ui, "edit song: shared file opened (\(shared.lyrics == nil ? "no lyrics" : "lyrics"), \(shared.cover == nil ? "no cover" : "cover"))")
    }

    /// The song in this phone's Offline music the shared edits are for: same key, else nil.
    func match(_ shared: Shared) -> OfflineStore.Song? {
        OfflineStore.shared.songs.first { $0.key == shared.key }
    }

    /// The closest songs by name and length, for the person to pick from.
    func closest(_ shared: Shared) -> [OfflineStore.Song] {
        let name = shared.key.components(separatedBy: "|").first ?? shared.title.lowercased()
        func score(_ song: OfflineStore.Song) -> Double {
            let a = (song.key?.components(separatedBy: "|").first ?? song.title.lowercased())
            let same = Set(a.split(separator: " ")).intersection(Set(name.split(separator: " "))).count
            let gap = abs((song.duration ?? 0) - (shared.duration ?? 0))
            return Double(same) * 10 - min(gap, 60)
        }
        return OfflineStore.shared.songs.sorted { score($0) > score($1) }
    }

    /// Puts a friend's edits on one of this phone's songs.
    func apply(_ shared: Shared, to id: String, library: LibraryStore, account: AccountStore) {
        let cover: CoverChange = shared.cover.flatMap { Data(base64Encoded: $0) }.map { .picture($0) } ?? .keep
        save(id, title: shared.title, artist: shared.artist, album: shared.album ?? "", lyrics: shared.lyrics,
             cover: cover, library: library, account: account)
        incoming = nil
        Log.add(.ui, "edit song: a friend's edits added")
    }
}

/// The loudness of a song file, read once, for the lyric timeline's waveform: one value from 0 to 1 per bar.
enum Waveform {
    @MainActor private static var memory: [String: [Float]] = [:]

    @MainActor
    static func load(_ id: String, bars: Int = 1200) async -> [Float] {
        if let ready = memory[id] { return ready }
        guard let url = OfflineStore.audioURL(id) else { return [] }
        let timer = Log.timer()
        let peaks = await Task.detached(priority: .userInitiated) { await read(url, bars: bars) }.value
        memory[id] = peaks
        Log.add(.music, "edit song: waveform read in \(timer.ms) ms (\(peaks.count) bars)")
        return peaks
    }

    private static func read(_ url: URL, bars: Int) async -> [Float] {
        let asset = AVURLAsset(url: url)
        let track = try? await asset.loadTracks(withMediaType: .audio).first
        let seconds = (try? await asset.load(.duration))?.seconds ?? 0
        guard let track, seconds > 0, let reader = try? AVAssetReader(asset: asset) else { return [] }
        let settings: [String: Any] = [AVFormatIDKey: kAudioFormatLinearPCM, AVLinearPCMBitDepthKey: 16,
                                       AVLinearPCMIsFloatKey: false, AVLinearPCMIsBigEndianKey: false,
                                       AVLinearPCMIsNonInterleaved: false, AVSampleRateKey: 8000, AVNumberOfChannelsKey: 1]
        let output = AVAssetReaderTrackOutput(track: track, outputSettings: settings)
        guard reader.canAdd(output) else { return [] }
        reader.add(output)
        guard reader.startReading() else { return [] }
        // 8000 samples a second, mono: each bar is the loudest sample of its slice
        let perBar = max(1, Int(seconds * 8000) / bars)
        var peaks: [Float] = []
        peaks.reserveCapacity(bars + 1)
        var loudest: Int16 = 0
        var count = 0
        while let buffer = output.copyNextSampleBuffer(), let block = CMSampleBufferGetDataBuffer(buffer) {
            var length = 0
            var pointer: UnsafeMutablePointer<CChar>?
            guard CMBlockBufferGetDataPointer(block, atOffset: 0, lengthAtOffsetOut: nil, totalLengthOut: &length,
                                              dataPointerOut: &pointer) == kCMBlockBufferNoErr, let pointer else { continue }
            pointer.withMemoryRebound(to: Int16.self, capacity: length / 2) { samples in
                for k in 0..<(length / 2) {
                    let v = samples[k] == Int16.min ? Int16.max : abs(samples[k])
                    if v > loudest { loudest = v }
                    count += 1
                    if count >= perBar {
                        peaks.append(Float(loudest) / Float(Int16.max))
                        loudest = 0
                        count = 0
                    }
                }
            }
        }
        if count > 0 { peaks.append(Float(loudest) / Float(Int16.max)) }
        // louder parts stand out without the quiet ones vanishing
        let top = max(peaks.max() ?? 1, 0.01)
        return peaks.map { sqrt($0 / top) }
    }
}
