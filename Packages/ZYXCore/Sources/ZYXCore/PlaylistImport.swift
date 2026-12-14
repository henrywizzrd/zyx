import Foundation

/// The pure parts of importing a playlist or album from a link, ported from ZYX Lab (src/screens/ImportScreen.tsx and
/// src/music/spotifyImport.ts): reading links, reading Spotify's pages and answers, and matching a Spotify track to
/// the closest song in ZYX's catalogue. The app does the network (App/Sources/Music/PlaylistImporter.swift).
public enum PlaylistImport {

    // MARK: Links

    public enum Kind: String, Codable, Sendable { case playlist, album }

    public struct Ref: Equatable, Sendable {
        public let kind: Kind
        public let id: String
    }

    /// music.youtube.com / youtube.com links: playlist?list=ID (playlists and album playlists OLAK5uy_…),
    /// browse/MPREb_… (albums). RD… lists are automatic mixes, not real lists.
    public static func youTubeList(_ text: String) -> Ref? {
        let s = text.trimmingCharacters(in: .whitespacesAndNewlines)
        guard s.range(of: #"(?:music\.)?youtube\.com|youtu\.be"#, options: [.regularExpression, .caseInsensitive]) != nil else { return nil }
        if let album = group(#"/browse/(MPREb_[A-Za-z0-9_-]+)"#, in: s) { return Ref(kind: .album, id: album) }
        if let list = group(#"[?&]list=([A-Za-z0-9_-]{10,})"#, in: s), !list.hasPrefix("RD") { return Ref(kind: .playlist, id: list) }
        return nil
    }

    /// open.spotify.com/playlist/ID, open.spotify.com/intl-vi/album/ID, spotify:playlist:ID
    public static func spotifyRef(_ text: String) -> Ref? {
        let pattern = #"(?:open\.spotify\.com/(?:intl-[a-z-]+/)?|spotify:)(playlist|album)[/:]([A-Za-z0-9]{10,40})"#
        guard let regex = try? NSRegularExpression(pattern: pattern, options: .caseInsensitive),
              let m = regex.firstMatch(in: text, range: NSRange(text.startIndex..., in: text)),
              let kindRange = Range(m.range(at: 1), in: text), let idRange = Range(m.range(at: 2), in: text),
              let kind = Kind(rawValue: text[kindRange].lowercased()) else { return nil }
        return Ref(kind: kind, id: String(text[idRange]))
    }

    /// A share link (spotify.link/…, spotify.app.link/…) ends on a page that names the real list, sometimes escaped
    /// (open.spotify.com\/playlist\/ID, / or %2F): try every form.
    public static func spotifyRef(inPage page: String, finalURL: String?) -> Ref? {
        if let finalURL, let ref = spotifyRef(finalURL) { return ref }
        let unescaped = page.replacingOccurrences(of: #"/"#, with: "/", options: .caseInsensitive)
            .replacingOccurrences(of: #"\/"#, with: "/")
        let decoded = unescaped.removingPercentEncoding ?? unescaped
        return spotifyRef(page) ?? spotifyRef(unescaped) ?? spotifyRef(decoded)
    }

    // MARK: Spotify lists

    public struct Track: Codable, Equatable, Sendable {
        public let title: String
        public let artists: [String]
        public let duration: Int   // seconds, 0 = unknown

        public init(title: String, artists: [String], duration: Int) {
            self.title = title
            self.artists = artists
            self.duration = duration
        }
    }

    /// cut: Spotify stopped the reading after `at` songs (429); waitSeconds = how long it asked to wait, when it said.
    public struct Cut: Codable, Equatable, Sendable {
        public let at: Int
        public let waitSeconds: Int?
        public init(at: Int, waitSeconds: Int?) { self.at = at; self.waitSeconds = waitSeconds }
    }

    public struct SpotifyList: Codable, Equatable, Sendable {
        public let kind: Kind
        public let id: String
        public var name: String
        public var cover: String?
        public var tracks: [Track]
        public var total: Int
        public var cut: Cut?

        public var isComplete: Bool { cut == nil && tracks.count >= total }
    }

    /// What the embed page gives: the list, the anonymous token for the rest, and how many entries it listed
    /// (paging continues from there, entries without a title included).
    public struct EmbedPage: Equatable, Sendable {
        public var list: SpotifyList
        public let token: String?
        public let seen: Int
    }

    /// The JSON the embed page carries in its __NEXT_DATA__ script.
    public static func embedData(_ html: String) -> String? {
        group(#"<script[^>]*id="__NEXT_DATA__"[^>]*>([\s\S]*?)</script>"#, in: html)
    }

    /// Reads the page's JSON without depending on its exact shape (Spotify reshuffles it often): the first object with
    /// a `trackList` and a name, and the first `accessToken`.
    public static func embedPage(_ json: Any?, ref: Ref) -> EmbedPage? {
        var entity: [String: Any]?
        var token: String?
        walkObjects(json) { o in
            if entity == nil, o["trackList"] is [Any], (o["name"] ?? o["title"]) is String { entity = o }
            if token == nil, let t = o["accessToken"] as? String { token = t }
        }
        guard let e = entity, let rows = e["trackList"] as? [Any] else { return nil }
        var tracks: [Track] = []
        for row in rows {
            guard let t = row as? [String: Any], let title = t["title"] as? String, !title.isEmpty else { continue }
            let ms = (t["duration"] as? NSNumber)?.doubleValue ?? 0
            tracks.append(Track(title: title, artists: splitArtists(t["subtitle"] as? String), duration: Int((ms / 1000).rounded())))
        }
        var cover: String?
        walkObjects(e["coverArt"] ?? e["visualIdentity"] ?? e) { o in
            if cover == nil, let url = o["url"] as? String,
               url.range(of: #"^https://.*(scdn|spotifycdn|mosaic)"#, options: .regularExpression) != nil { cover = url }
        }
        let name = (e["name"] as? String) ?? (e["title"] as? String) ?? ""
        let list = SpotifyList(kind: ref.kind, id: ref.id, name: name, cover: cover, tracks: tracks, total: tracks.count, cut: nil)
        return EmbedPage(list: list, token: token, seen: rows.count)
    }

    /// "A, B & C feat. D" → ["A", "B", "C", "D"]
    public static func splitArtists(_ text: String?) -> [String] {
        guard let text else { return [] }
        return text.replacingOccurrences(of: #",\s*|\s*&\s*|\s+feat\.?\s+"#, with: "\u{1F}", options: [.regularExpression, .caseInsensitive])
            .split(separator: "\u{1F}").map { $0.trimmingCharacters(in: .whitespaces) }.filter { !$0.isEmpty }
    }

    /// One page of api.spotify.com/v1/{kind}s/{id}/tracks: its tracks, the total and the next page's address.
    public static func apiPage(_ json: Any?) -> (tracks: [Track], total: Int?, next: String?) {
        guard let o = json as? [String: Any] else { return ([], nil, nil) }
        var tracks: [Track] = []
        for item in (o["items"] as? [Any]) ?? [] {
            let t = ((item as? [String: Any])?["track"] as? [String: Any]) ?? (item as? [String: Any]) ?? [:]
            guard let name = t["name"] as? String, !name.isEmpty else { continue }
            if let type = t["type"] as? String, type != "track" { continue }
            let artists = ((t["artists"] as? [[String: Any]]) ?? []).compactMap { $0["name"] as? String }.filter { !$0.isEmpty }
            let ms = (t["duration_ms"] as? NSNumber)?.doubleValue ?? 0
            tracks.append(Track(title: name, artists: artists, duration: Int((ms / 1000).rounded())))
        }
        return (tracks, (o["total"] as? NSNumber)?.intValue, o["next"] as? String)
    }

    // MARK: Spotify web player route ("pathfinder")

    public enum PathfinderQuery: String, CaseIterable, Sendable {
        case contents = "fetchPlaylistContents"
        case playlist = "fetchPlaylist"
    }

    /// The values the Lab falls back to (taken from Metrolist) when the web player can't be read.
    public static let fallbackClientID = "d8a5ed958d274c2e8ee717e6a4b0971d"
    public static let fallbackClientVersion = "1.2.96.390.gd46a85db"
    public static let fallbackContentsHash = "e4b2953f160e58e38ac025d79b5a9b3aceee5c4c716598e9830bfceb69faff5f"

    /// Client id and version from the web player page (plain, or inside its base64 appServerConfig block).
    public static func webPlayerClient(_ html: String) -> (id: String?, version: String?) {
        var config = html
        if let b64 = group(#"<script[^>]*id="appServerConfig"[^>]*>([^<]+)</script>"#, in: html),
           let data = Data(base64Encoded: b64.trimmingCharacters(in: .whitespacesAndNewlines)),
           let text = String(data: data, encoding: .utf8) {
            config += text
        }
        return (group(#""clientId"\s*:\s*"([0-9a-f]{32})""#, in: config), group(#""clientVersion"\s*:\s*"([0-9][^"]{4,40})""#, in: config))
    }

    /// The web player's scripts, the main one first and vendor bundles last.
    public static func webPlayerScripts(_ html: String) -> [String] {
        var seen = Set<String>()
        var scripts: [String] = []
        for url in all(#"https://open\.spotifycdn\.com/cdn/build/[^"'\s]+?\.js"#, in: html) where seen.insert(url).inserted {
            scripts.append(url)
        }
        func rank(_ u: String) -> Int {
            if u.range(of: #"/web-player\.[0-9a-f]+\.js$"#, options: .regularExpression) != nil { return 0 }
            return u.contains("vendor") ? 2 : 1
        }
        return scripts.enumerated().sorted { (rank($0.element), $0.offset) < (rank($1.element), $1.offset) }.map(\.element)
    }

    /// A persisted query's hash in a web player script: "fetchPlaylist","query","<64 hex>".
    public static func queryHash(_ js: String, _ query: PathfinderQuery) -> String? {
        group(#"["']"# + query.rawValue + #"["']\s*,\s*["']query["']\s*,\s*["']([0-9a-f]{64})["']"#, in: js)
    }

    public static func pathfinderBody(_ query: PathfinderQuery, hash: String, playlistID: String, offset: Int, limit: Int) -> Data {
        var variables: [String: Any] = ["uri": "spotify:playlist:\(playlistID)", "offset": offset, "limit": limit,
                                        "includeEpisodeContentRatingsV2": true]
        if query == .playlist { variables["enableWatchFeedEntrypoint"] = false }
        let body: [String: Any] = ["variables": variables, "operationName": query.rawValue,
                                   "extensions": ["persistedQuery": ["version": 1, "sha256Hash": hash]]]
        return (try? JSONSerialization.data(withJSONObject: body, options: [.sortedKeys])) ?? Data()
    }

    /// One page of a pathfinder answer: the tracks (local files and podcast episodes left out), the playlist's total,
    /// or why there is none.
    public static func pathfinderPage(_ json: Any?, status: Int) -> (tracks: [Track], itemCount: Int, total: Int?, why: String?) {
        let content = JSONWalk.dig(json, "data", "playlistV2", "content") as? [String: Any]
        guard let items = content?["items"] as? [Any] else {
            let why = (JSONWalk.dig(json, "errors", 0, "message") as? String)
                ?? (JSONWalk.dig(json, "data", "playlistV2", "__typename") as? String)
                ?? "HTTP \(status)"
            return ([], 0, nil, why)
        }
        var tracks: [Track] = []
        for item in items {
            let d = (JSONWalk.dig(item, "itemV2", "data") ?? JSONWalk.dig(item, "track", "data") ?? JSONWalk.dig(item, "data")) as? [String: Any]
            guard let d, let name = d["name"] as? String, !name.isEmpty else { continue }
            if (d["uri"] as? String)?.hasPrefix("spotify:local:") == true { continue }
            if let type = d["__typename"] as? String, type != "Track" { continue }
            let artists = ((JSONWalk.dig(d, "artists", "items") as? [Any]) ?? []).compactMap { JSONWalk.dig($0, "profile", "name") as? String }.filter { !$0.isEmpty }
            let ms = (JSONWalk.dig(d, "trackDuration", "totalMilliseconds") as? NSNumber)?.doubleValue ?? 0
            tracks.append(Track(title: name, artists: artists, duration: Int((ms / 1000).rounded())))
        }
        return (tracks, items.count, (content?["totalCount"] as? NSNumber)?.intValue, nil)
    }

    // MARK: Matching

    public static let matchMinimum = 0.55
    private static let versionWords = ["remix", "live", "acoustic", "instrumental", "karaoke", "cover", "sped up", "slowed", "lofi", "lo-fi", "nightcore", "remaster"]

    /// Lower case, no accents (đ → d), letters and digits only, single spaces.
    public static func normalized(_ s: String) -> String {
        let folded = s.lowercased().folding(options: .diacriticInsensitive, locale: Locale(identifier: "en_US_POSIX"))
            .replacingOccurrences(of: "đ", with: "d")
        let cleaned = folded.replacingOccurrences(of: #"[^a-z0-9\s]"#, with: " ", options: .regularExpression)
        return cleaned.replacingOccurrences(of: #"\s+"#, with: " ", options: .regularExpression).trimmingCharacters(in: .whitespaces)
    }

    /// The title without "(feat. …)", "[…]" or " - Remastered 2011".
    public static func coreTitle(_ s: String) -> String {
        let noBrackets = s.replacingOccurrences(of: #"\s*[(\[].*?[)\]]"#, with: " ", options: .regularExpression)
        return normalized(noBrackets.replacingOccurrences(of: #"\s+-\s+.*$"#, with: "", options: .regularExpression))
    }

    static func overlap(_ a: String, _ b: String) -> Double {
        let A = Set(a.split(separator: " ")), B = Set(b.split(separator: " "))
        guard !A.isEmpty, !B.isEmpty else { return 0 }
        return Double(A.intersection(B).count) / Double(max(A.count, B.count))
    }

    static func versionOf(_ s: String) -> String {
        let n = normalized(s)
        return versionWords.filter { n.contains($0) }.sorted().joined(separator: ",")
    }

    /// How close a catalogue song is to a Spotify track: title 50%, artist 30%, length 20%; a remix / live / sped-up
    /// version loses 0.25 unless the Spotify track is that version too.
    public static func score(_ want: Track, title: String, artist: String, duration: Double?) -> Double {
        let wantCore = coreTitle(want.title), gotCore = coreTitle(title)
        let titleScore = wantCore == gotCore ? 1 : overlap(wantCore, gotCore)
        let gotArtists = normalized(artist)
        let artistScore: Double
        if want.artists.isEmpty {
            artistScore = 0.5
        } else {
            artistScore = want.artists.contains { a in let n = normalized(a); return !n.isEmpty && gotArtists.contains(n) } ? 1 : 0
        }
        var lengthScore = 0.5
        if want.duration > 0, let duration, duration > 0 {
            let d = abs(Double(want.duration) - duration)
            lengthScore = d <= 3 ? 1 : d <= 10 ? 0.7 : d <= 30 ? 0.3 : 0
        }
        let version = versionOf(want.title) == versionOf(title) ? 0 : -0.25
        return titleScore * 0.5 + artistScore * 0.3 + lengthScore * 0.2 + version
    }

    /// What to search for: the title without brackets, then the first artist.
    public static func searchQuery(_ want: Track) -> String {
        let title = want.title.replacingOccurrences(of: #"\s*[(\[].*?[)\]]"#, with: "", options: .regularExpression)
        return "\(title) \(want.artists.first ?? "")".trimmingCharacters(in: .whitespaces)
    }

    /// The best of the first 8 results, if it scores at least `matchMinimum`.
    public static func bestMatch(_ want: Track, in songs: [MusicItem]) -> MusicItem? {
        var best: MusicItem?
        var bestScore = -1.0
        for song in songs.prefix(8) where song.isPlayable {
            let s = score(want, title: song.title, artist: song.artist ?? song.subtitle, duration: song.duration)
            if s > bestScore { best = song; bestScore = s }
        }
        return bestScore >= matchMinimum ? best : nil
    }

    // MARK: Building the playlist

    /// Spotify order kept: every match is added, repeats included (another version that matched the same song too),
    /// and the repeats and the songs not found are listed for the user.
    public struct Outcome: Equatable, Sendable {
        public let songIDs: [String]
        public let repeats: [(from: Track, sameAs: String)]
        public let missing: [Track]

        public static func == (a: Outcome, b: Outcome) -> Bool {
            a.songIDs == b.songIDs && a.missing == b.missing && a.repeats.map(\.from) == b.repeats.map(\.from)
                && a.repeats.map(\.sameAs) == b.repeats.map(\.sameAs)
        }
    }

    public static func outcome(tracks: [Track], matches: [MusicItem?]) -> Outcome {
        var ids: [String] = []
        var repeats: [(Track, String)] = []
        var missing: [Track] = []
        var seen: [String: String] = [:]
        for (i, track) in tracks.enumerated() {
            guard i < matches.count, let song = matches[i] else { missing.append(track); continue }
            if let first = seen[song.id] { repeats.append((track, first)) } else { seen[song.id] = song.title }
            ids.append(song.id)
        }
        return Outcome(songIDs: ids, repeats: repeats, missing: missing)
    }

    // MARK: Helpers

    private static func walkObjects(_ value: Any?, depth: Int = 0, _ visit: ([String: Any]) -> Void) {
        guard depth <= 40 else { return }
        if let array = value as? [Any] {
            for v in array { walkObjects(v, depth: depth + 1, visit) }
        } else if let object = value as? [String: Any] {
            visit(object)
            for key in object.keys.sorted() { walkObjects(object[key], depth: depth + 1, visit) }
        }
    }

    public static func group(_ pattern: String, in text: String) -> String? {
        guard let regex = try? NSRegularExpression(pattern: pattern),
              let m = regex.firstMatch(in: text, range: NSRange(text.startIndex..., in: text)),
              m.numberOfRanges > 1, let r = Range(m.range(at: 1), in: text) else { return nil }
        return String(text[r])
    }

    static func all(_ pattern: String, in text: String) -> [String] {
        guard let regex = try? NSRegularExpression(pattern: pattern) else { return [] }
        return regex.matches(in: text, range: NSRange(text.startIndex..., in: text)).compactMap {
            Range($0.range, in: text).map { String(text[$0]) }
        }
    }
}
