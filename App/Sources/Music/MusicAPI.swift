import Foundation
import ZYXCore

/// YouTube Music's own web API (InnerTube, client WEB_REMIX): search, artist, album, lyrics.
/// No sign-in and no key; the same requests music.youtube.com makes. Version matches what the main app's
/// youtubei.js sends.
enum MusicAPI {
    private static let base = "https://music.youtube.com/youtubei/v1/"
    private static let clientVersion = "1.20250219.01.00"

    enum Failure: LocalizedError {
        case http(Int)
        case unreadable
        var errorDescription: String? {
            switch self {
            case .http(let code): return "YouTube Music answered \(code)"
            case .unreadable: return "YouTube Music sent something unreadable"
            }
        }
    }

    // Search filters (protobuf, as music.youtube.com sends them): songs only, albums only, artists only.
    private static let songsFilter = "EgWKAQIIAWoMEA4QChADEAQQCRAF"

    static func search(_ query: String) async throws -> SearchResults {
        async let all = post("search", ["query": query])
        async let songsOnly = try? post("search", ["query": query, "params": songsFilter])
        var results = YTMusicParser.search(try await all)
        if let songsJSON = await songsOnly {
            let songs = YTMusicParser.search(songsJSON).songs
            // The filtered list is fuller; keep songs from the mixed list that it lacks (music videos).
            results.songs = songs + results.songs.filter { s in !songs.contains { $0.id == s.id } }
        }
        return results
    }

    static func artist(_ browseID: String) async throws -> ArtistPage {
        guard let page = YTMusicParser.artist(try await post("browse", ["browseId": browseID])) else { throw Failure.unreadable }
        return page
    }

    static func album(_ browseID: String) async throws -> AlbumPage {
        guard var page = YTMusicParser.album(try await post("browse", ["browseId": browseID])) else { throw Failure.unreadable }
        // Some albums list no tracks on their page; their audio playlist (OLAK5uy_…) has them.
        if page.tracks.isEmpty, let list = page.audioPlaylistID {
            let tracks = YTMusicParser.playlistTracks(try await post("browse", ["browseId": "VL" + list]))
            page.tracks = tracks.map { track in
                var t = track
                if t.artist == nil { t.artist = page.artist; t.artistID = page.artistID }
                if t.thumbnail == nil { t.thumbnail = page.thumbnail }
                t.album = page.title
                return t
            }
        }
        return page
    }

    static func home() async throws -> [Shelf] {
        YTMusicParser.shelves(try await post("browse", ["browseId": "FEmusic_home"]))
    }

    /// A genre page, a "see all" page, or any browse page made of shelves.
    static func shelves(_ target: BrowseTarget) async throws -> [Shelf] {
        var fields = ["browseId": target.browseID]
        if let params = target.params { fields["params"] = params }
        return YTMusicParser.shelves(try await post("browse", fields))
    }

    static func genres() async throws -> [GenreButton] {
        YTMusicParser.genres(try await post("browse", ["browseId": "FEmusic_moods_and_genres"]))
    }

    static func playlist(_ browseID: String) async throws -> (title: String?, thumbnail: URL?, tracks: [MusicItem]) {
        let id = browseID.hasPrefix("VL") ? browseID : "VL" + browseID
        return YTMusicParser.playlist(try await post("browse", ["browseId": id]))
    }

    /// A whole playlist for importing: the first page, then the next pages until `limit` songs (lab: getCollection,
    /// up to 1000).
    static func fullPlaylist(_ browseID: String, limit: Int) async throws -> (title: String?, thumbnail: URL?, tracks: [MusicItem]) {
        let id = browseID.hasPrefix("VL") ? browseID : "VL" + browseID
        let first = try await post("browse", ["browseId": id])
        let page = YTMusicParser.playlist(first)
        var tracks = page.tracks
        var token = YTMusicParser.continuation(first)
        var pages = 0
        while let next = token, tracks.count < limit, pages < 20 {
            pages += 1
            guard let more = try? await post("browse", ["continuation": next]) else { break }
            let got = YTMusicParser.playlistTracks(more)
            if got.isEmpty { break }
            tracks += got
            token = YTMusicParser.continuation(more)
        }
        return (page.title, page.thumbnail, Array(tracks.prefix(limit)))
    }

    /// Songs only, for matching an imported Spotify track (lab: searchSongs).
    static func searchSongs(_ query: String) async throws -> [MusicItem] {
        YTMusicParser.search(try await post("search", ["query": query, "params": songsFilter])).songs
    }

    /// A song's radio ("Up next" on YouTube Music), without the song itself.
    static func radio(videoID: String) async throws -> [MusicItem] {
        let json = try await post("next", ["videoId": videoID, "playlistId": "RDAMVM" + videoID])
        return YTMusicParser.radio(json).filter { $0.id != videoID }
    }

    /// Playlists for a search (Home "For right now").
    static func playlists(_ query: String) async throws -> [MusicItem] {
        YTMusicParser.search(try await post("search", ["query": query])).playlists
    }

    static func explore() async throws -> [Shelf] {
        YTMusicParser.shelves(try await post("browse", ["browseId": "FEmusic_explore"]))
    }

    /// Timed lyrics YouTube Music keeps for this exact video (LyricFind / Musixmatch), asked as the Android app,
    /// like the main app's getYTLyrics.
    static func timedLyrics(videoID: String) async -> Lyrics? {
        guard let next = try? await post("next", ["videoId": videoID]),
              let browseID = YTMusicParser.lyricsBrowseID(next) else { return nil }
        let body: [String: Any] = ["browseId": browseID, "context": ["client": [
            "clientName": "ANDROID_MUSIC", "clientVersion": "7.21.50",
            "hl": Locale.current.language.languageCode?.identifier ?? "en", "gl": Locale.current.region?.identifier ?? "US"]]]
        var request = URLRequest(url: URL(string: base + "browse?prettyPrint=false")!)
        request.httpMethod = "POST"
        request.httpBody = try? JSONSerialization.data(withJSONObject: body)
        request.setValue("application/json", forHTTPHeaderField: "Content-Type")
        request.timeoutInterval = 15
        guard let result = try? await URLSession.shared.data(for: request),
              let json = JSONWalk.parse(result.0),
              let model = JSONWalk.first("timedLyricsModel", in: json) as? [String: Any],
              let raw = JSONWalk.dig(model, "lyricsData", "timedLyricsData") as? [[String: Any]], !raw.isEmpty else { return nil }
        let timed = raw.allSatisfy { JSONWalk.dig($0, "cueRange", "startTimeMilliseconds") != nil }
        let lines = raw.map { item -> LyricLine in
            let ms = JSONWalk.dig(item, "cueRange", "startTimeMilliseconds")
            let t = (ms as? NSNumber)?.doubleValue ?? (ms as? String).flatMap(Double.init)
            return LyricLine(time: timed ? (t ?? 0) / 1000 : nil, text: (item["lyricLine"] as? String ?? "").trimmingCharacters(in: .whitespaces))
        }
        let source = (JSONWalk.dig(model, "lyricsData", "sourceMessage") as? String ?? "YouTube Music").replacingOccurrences(of: "Source: ", with: "")
        return Lyrics(lines: lines, source: source)
    }

    /// Plain lyrics from YouTube Music (from LyricFind / Musixmatch), if the song has them.
    static func lyrics(videoID: String) async throws -> (text: String, source: String?)? {
        let next = try await post("next", ["videoId": videoID])
        guard let browseID = YTMusicParser.lyricsBrowseID(next) else { return nil }
        return YTMusicParser.lyrics(try await post("browse", ["browseId": browseID]))
    }

    private static func post(_ endpoint: String, _ fields: [String: String]) async throws -> Any {
        var body: [String: Any] = fields
        body["context"] = [
            "client": [
                "clientName": "WEB_REMIX",
                "clientVersion": clientVersion,
                "hl": Locale.current.language.languageCode?.identifier ?? "en",
                "gl": Locale.current.region?.identifier ?? "US",
            ],
        ]
        var request = URLRequest(url: URL(string: base + endpoint + "?prettyPrint=false")!)
        request.httpMethod = "POST"
        request.httpBody = try JSONSerialization.data(withJSONObject: body)
        request.setValue("application/json", forHTTPHeaderField: "Content-Type")
        request.setValue("https://music.youtube.com", forHTTPHeaderField: "Origin")
        request.setValue("https://music.youtube.com/", forHTTPHeaderField: "Referer")
        request.timeoutInterval = 15
        let timer = Log.timer()
        let what = "ytmusic \(endpoint) \(fields["browseId"] ?? fields["query"] ?? fields["videoId"] ?? (fields["continuation"] == nil ? "" : "continuation"))"
        let result: (Data, URLResponse)
        do {
            result = try await URLSession.shared.data(for: request)
        } catch {
            if !Task.isCancelled { Log.add(.net, "\(what): failed after \(timer.ms) ms: \(error.localizedDescription)") }
            throw error
        }
        let (data, response) = result
        let code = (response as? HTTPURLResponse)?.statusCode ?? 0
        guard (200...299).contains(code) else {
            Log.add(.net, "\(what): HTTP \(code) after \(timer.ms) ms")
            throw Failure.http(code)
        }
        if timer.ms > 1500 { Log.add(.net, "\(what): slow, \(timer.ms) ms, \(data.count / 1024) KB") }
        guard let json = JSONWalk.parse(data) else {
            Log.add(.net, "\(what): answer is not JSON (\(data.count) bytes)")
            throw Failure.unreadable
        }
        return json
    }
}

/// Lyrics in the same order the main app looks: YouTube Music, then LRCLIB with timings, then plain text.
enum LyricsService {
    /// Same order as the main app (src/music/lyrics.ts): YouTube Music's timed lyrics for this video, SimpMusic's
    /// lyrics timed by the community for this video, LRCLIB by name and real length, then plain text.
    static func find(id: String, title: String?, artist: String?, duration: Double) async -> Lyrics? {
        // lyrics the person added in Edit song come first, and are never replaced by a lookup
        if OfflineStore.isLocal(id), let mine = await MainActor.run(body: { SongEdits.shared.lyrics(for: id) }) {
            return mine
        }
        var plain: Lyrics?
        // a song imported from Files has no YouTube video: only LRCLIB, by its name, can know its lyrics
        let local = OfflineStore.isLocal(id)
        if !local, let timed = await MusicAPI.timedLyrics(videoID: id) {
            if timed.isSynced { return timed }
            plain = timed
        }
        if !local, let simp = await simpMusic(id: id) {
            if simp.isSynced { return simp }
            if plain == nil { plain = simp }
        }
        if !local, plain == nil, let yt = try? await MusicAPI.lyrics(videoID: id) {
            plain = .plain(yt.text, source: yt.source?.replacingOccurrences(of: "Source: ", with: "") ?? "YouTube Music")
        }
        if let title {
            let split = TitleCleaner.split(title)
            let song = artist == nil ? (split?.song ?? TitleCleaner.clean(title)) : TitleCleaner.clean(title)
            let singer = artist?.components(separatedBy: ",").first?.trimmingCharacters(in: .whitespaces) ?? split?.artist
            if let found = await lrclib(song: song, artist: singer, duration: duration) {
                if found.isSynced { return found }
                if plain == nil { plain = found }
            }
        }
        return plain
    }

    private static func simpMusic(id: String) async -> Lyrics? {
        guard let url = URL(string: "https://api-lyrics.simpmusic.org/v1/" + id),
              let result = try? await URLSession.shared.data(from: url),
              let json = JSONWalk.parse(result.0) as? [String: Any] else { return nil }
        let item = (json["data"] as? [[String: Any]])?.first ?? json["data"] as? [String: Any]
        if let synced = item?["syncedLyrics"] as? String {
            let lines = LRC.parse(synced)
            if !lines.isEmpty { return Lyrics(lines: lines, source: "SimpMusic Lyrics") }
        }
        if let text = item?["plainLyric"] as? String, !text.isEmpty { return .plain(text, source: "SimpMusic Lyrics") }
        return nil
    }

    private struct LRCLIBItem: Decodable {
        let duration: Double?
        let syncedLyrics: String?
        let plainLyrics: String?
    }

    /// LRCLIB (free, no key). Only takes timed lyrics whose length is within 3 s of the song playing.
    private static func lrclib(song: String, artist: String?, duration: Double) async -> Lyrics? {
        var parts = URLComponents(string: "https://lrclib.net/api/search")!
        parts.queryItems = [URLQueryItem(name: "track_name", value: song)]
        if let artist { parts.queryItems?.append(URLQueryItem(name: "artist_name", value: artist)) }
        guard let url = parts.url,
              let result = try? await URLSession.shared.data(from: url),
              let items = try? JSONDecoder().decode([LRCLIBItem].self, from: result.0) else { return nil }
        let near = duration > 0 ? items.filter { abs(($0.duration ?? 0) - duration) <= 3 } : []
        for item in near.sorted(by: { abs(($0.duration ?? 0) - duration) < abs(($1.duration ?? 0) - duration) }) {
            if let synced = item.syncedLyrics {
                let lines = LRC.parse(synced)
                if !lines.isEmpty { return Lyrics(lines: lines, source: "LRCLIB") }
            }
        }
        if let text = (near + items).compactMap(\.plainLyrics).first, !text.isEmpty {
            return .plain(text, source: "LRCLIB")
        }
        return nil
    }
}
