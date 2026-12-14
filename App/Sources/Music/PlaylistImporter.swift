import Foundation
import ZYXCore

/// Importing a playlist or album from a link, as ZYX Lab does (src/screens/ImportScreen.tsx, src/music/spotifyImport.ts).
///  - YouTube Music: the songs are already in ZYX's catalogue, so they are copied in order (up to 1000).
///  - Spotify: Spotify's Web API no longer gives other people's playlists to small apps, so the public embed page
///    (open.spotify.com/embed/...) is read on the phone: name, cover and the first ~100 tracks. Longer playlists are read
///    through the web player's own route (pathfinder) with the anonymous token the embed page carries, then
///    api.spotify.com as a fallback; if Spotify refuses both, the import keeps what it got and says how many were left
///    out. Each track is then looked up by title + artist in ZYX's catalogue and the closest version is kept.
/// Everything runs on the phone, straight to YouTube / Spotify; nothing goes through a ZYX server.
enum PlaylistImporter {
    typealias PI = PlaylistImport

    /// The desktop web player: on a phone User-Agent Spotify serves the mobile web player, which has no fetchPlaylist query.
    private static let desktopUA = "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
    private static let phoneUA = "Mozilla/5.0 (iPhone; CPU iPhone OS 18_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/18.0 Mobile/15E148 Safari/604.1"

    // MARK: YouTube Music

    struct Collection {
        let title: String
        let songs: [MusicItem]
    }

    static func youTube(_ ref: PI.Ref) async throws -> Collection {
        switch ref.kind {
        case .album:
            let album = try await MusicAPI.album(ref.id)
            return Collection(title: album.title, songs: album.tracks.filter(\.isPlayable))
        case .playlist:
            let list = try await MusicAPI.fullPlaylist(ref.id, limit: 1000)
            return Collection(title: list.title ?? "YouTube Music", songs: list.tracks)
        }
    }

    // MARK: Spotify list

    static func spotifyList(_ text: String) async -> PI.SpotifyList? {
        guard let ref = await resolveSpotify(text.trimmingCharacters(in: .whitespacesAndNewlines)) else { return nil }
        if let kept = cachedList(ref) { return kept }
        guard var page = await embed(ref) else { return nil }
        let seen = page.seen
        var done = false
        // Playlists: the web player's route first, for the whole list (keeps Spotify's own order and count)
        if let token = page.token, ref.kind == .playlist, seen >= 90 {
            if case let .tracks(tracks, total) = await pathfinder(playlistID: ref.id, token: token), tracks.count >= page.list.tracks.count {
                page.list.tracks = tracks
                page.list.total = max(total, tracks.count)
                done = true
            }
        }
        // Old route (albums, or when the one above didn't work): api.spotify.com from where the page stopped
        if !done, let token = page.token, seen >= (ref.kind == .album ? 45 : 90) {
            let more = await apiTracks(ref, token: token, from: seen)
            page.list.tracks += more.tracks
            if let total = more.total { page.list.total = max(total, page.list.tracks.count) }
            if let refused = more.refusedWait { page.list.cut = PI.Cut(at: page.list.tracks.count, waitSeconds: refused) }
        }
        page.list.total = max(page.list.total, page.list.tracks.count)
        keep(page.list)
        return page.list
    }

    /// Share links (spotify.link/…, spotify.app.link/…) redirect to open.spotify.com: follow them.
    private static func resolveSpotify(_ text: String) async -> PI.Ref? {
        if let direct = PI.spotifyRef(text) { return direct }
        guard let raw = PI.group(#"(https?://\S+)"#, in: text), raw.lowercased().contains("spotify"), let url = URL(string: raw) else { return nil }
        var request = URLRequest(url: url)
        request.setValue(phoneUA, forHTTPHeaderField: "User-Agent")
        request.timeoutInterval = 15
        guard let result = try? await URLSession.shared.data(for: request) else { return nil }
        let (data, response) = (result.0, result.1)
        return PI.spotifyRef(inPage: String(decoding: data, as: UTF8.self), finalURL: response.url?.absoluteString)
    }

    private static func embed(_ ref: PI.Ref) async -> PI.EmbedPage? {
        guard let url = URL(string: "https://open.spotify.com/embed/\(ref.kind.rawValue)/\(ref.id)") else { return nil }
        var request = URLRequest(url: url)
        request.setValue(phoneUA, forHTTPHeaderField: "User-Agent")
        request.setValue("en", forHTTPHeaderField: "Accept-Language")
        request.timeoutInterval = 15
        guard let result = try? await URLSession.shared.data(for: request),
              (result.1 as? HTTPURLResponse)?.statusCode == 200,
              let raw = PI.embedData(String(decoding: result.0, as: UTF8.self)) else { return nil }
        return PI.embedPage(JSONWalk.parse(Data(raw.utf8)), ref: ref)
    }

    /// Tracks after the first page with the embed page's anonymous token; stops quietly when Spotify says no.
    private static func apiTracks(_ ref: PI.Ref, token: String, from: Int) async -> (tracks: [PI.Track], total: Int?, refusedWait: Int?) {
        var out: [PI.Track] = []
        var total: Int?
        var next: String? = "https://api.spotify.com/v1/\(ref.kind.rawValue)s/\(ref.id)/tracks?offset=\(from)&limit=50"
        var retries = 0
        var pages = 0
        while let address = next, let url = URL(string: address), pages < 100 {
            var request = URLRequest(url: url)
            request.setValue("Bearer \(token)", forHTTPHeaderField: "Authorization")
            request.timeoutInterval = 15
            guard let result = try? await URLSession.shared.data(for: request), let http = result.1 as? HTTPURLResponse else { break }
            let data = result.0
            if http.statusCode != 200 {
                // 429 = slow down; Retry-After says how long (seconds). Wait if it's up to 30 s, else give up
                let wait = Int(http.value(forHTTPHeaderField: "Retry-After") ?? "")
                if http.statusCode == 429, retries < 2, let wait, wait <= 30 {
                    retries += 1
                    try? await Task.sleep(for: .milliseconds(max(1, wait) * 1000 + 300))
                    continue
                }
                return (out, total, (wait ?? 0) > 0 ? wait : 0)
            }
            retries = 0
            pages += 1
            let page = PI.apiPage(JSONWalk.parse(data))
            out += page.tracks
            total = page.total ?? total
            next = page.next
        }
        return (out, total, nil)
    }

    // MARK: Pathfinder (the web player's route)

    private enum PathfinderResult {
        case tracks([PI.Track], Int)
        case failed(String)
    }

    private struct WebInfo: Codable {
        var at: Date
        var clientID: String
        var clientVersion: String
        var hashes: [String: String]
    }

    private static let infoKey = "import.spotifyWebInfo"
    private static let clientTokenKey = "import.spotifyClientToken"
    private static let clientTokenUntilKey = "import.spotifyClientTokenUntil"
    private static let queryKey = "import.spotifyPathfinderQuery"
    private static let pageSize = 50

    /// Query hashes, client id and version from the web player itself, kept for a week (the Lab's fallbacks otherwise).
    private static func webInfo(fresh: Bool) async -> WebInfo {
        let defaults = UserDefaults.standard
        let kept = defaults.data(forKey: infoKey).flatMap { try? JSONDecoder().decode(WebInfo.self, from: $0) }
        if !fresh, let kept, Date().timeIntervalSince(kept.at) < 7 * 24 * 3600 { return kept }
        var info = WebInfo(at: Date(), clientID: PI.fallbackClientID, clientVersion: PI.fallbackClientVersion, hashes: [:])
        if let html = await text("https://open.spotify.com/", ua: desktopUA) {
            let client = PI.webPlayerClient(html)
            info.clientID = client.id ?? info.clientID
            info.clientVersion = client.version ?? info.clientVersion
            for src in PI.webPlayerScripts(html).prefix(8) {
                guard let js = await text(src, ua: desktopUA) else { continue }
                for query in PI.PathfinderQuery.allCases where info.hashes[query.rawValue] == nil {
                    if let hash = PI.queryHash(js, query) { info.hashes[query.rawValue] = hash }
                }
                if info.hashes.count == PI.PathfinderQuery.allCases.count { break }
            }
        }
        // keep what we knew if this read found less
        info.hashes = (kept?.hashes ?? [:]).merging(info.hashes) { _, new in new }
        if info.hashes[PI.PathfinderQuery.contents.rawValue] == nil { info.hashes[PI.PathfinderQuery.contents.rawValue] = PI.fallbackContentsHash }
        if let data = try? JSONEncoder().encode(info) { defaults.set(data, forKey: infoKey) }
        return info
    }

    private static func clientToken(_ info: WebInfo, fresh: Bool) async -> String? {
        let defaults = UserDefaults.standard
        if !fresh, let token = defaults.string(forKey: clientTokenKey), Date().timeIntervalSince1970 < defaults.double(forKey: clientTokenUntilKey) {
            return token
        }
        guard let url = URL(string: "https://clienttoken.spotify.com/v1/clienttoken") else { return nil }
        let deviceID = (0..<32).map { _ in String("0123456789abcdef".randomElement()!) }.joined()
        let body: [String: Any] = ["client_data": [
            "client_version": info.clientVersion, "client_id": info.clientID,
            "js_sdk_data": ["device_brand": "unknown", "device_model": "unknown", "os": "windows", "os_version": "NT 10.0",
                            "device_id": deviceID, "device_type": "computer"]]]
        var request = URLRequest(url: url)
        request.httpMethod = "POST"
        request.httpBody = try? JSONSerialization.data(withJSONObject: body)
        for (k, v) in ["Accept": "application/json", "Content-Type": "application/json", "User-Agent": desktopUA,
                       "Origin": "https://open.spotify.com", "Referer": "https://open.spotify.com/"] {
            request.setValue(v, forHTTPHeaderField: k)
        }
        request.timeoutInterval = 15
        guard let result = try? await URLSession.shared.data(for: request), (result.1 as? HTTPURLResponse)?.statusCode == 200,
              let token = JSONWalk.dig(JSONWalk.parse(result.0), "granted_token", "token") as? String else { return nil }
        let data = result.0
        let life = (JSONWalk.dig(JSONWalk.parse(data), "granted_token", "expires_after_seconds") as? NSNumber)?.doubleValue ?? 1_209_600
        defaults.set(token, forKey: clientTokenKey)
        defaults.set(Date().timeIntervalSince1970 + life - 60, forKey: clientTokenUntilKey)
        return token
    }

    private static func pathfinderPage(token: String, clientToken: String?, info: WebInfo, query: PI.PathfinderQuery,
                                       hash: String, id: String, offset: Int) async -> (page: (tracks: [PI.Track], itemCount: Int, total: Int?, why: String?), status: Int, retryAfter: Int?) {
        guard let url = URL(string: "https://api-partner.spotify.com/pathfinder/v2/query") else { return (([], 0, nil, "bad address"), 0, nil) }
        var request = URLRequest(url: url)
        request.httpMethod = "POST"
        request.httpBody = PI.pathfinderBody(query, hash: hash, playlistID: id, offset: offset, limit: pageSize)
        var headers = ["Authorization": "Bearer \(token)", "app-platform": "WebPlayer", "spotify-app-version": info.clientVersion,
                       "Accept": "application/json", "Accept-Language": "en", "Content-Type": "application/json;charset=UTF-8",
                       "Origin": "https://open.spotify.com", "Referer": "https://open.spotify.com/", "User-Agent": desktopUA]
        if let clientToken { headers["client-token"] = clientToken }
        for (k, v) in headers { request.setValue(v, forHTTPHeaderField: k) }
        request.timeoutInterval = 15
        guard let result = try? await URLSession.shared.data(for: request), let http = result.1 as? HTTPURLResponse else {
            return (([], 0, nil, "no answer"), 0, nil)
        }
        let data = result.0
        return (PI.pathfinderPage(JSONWalk.parse(data), status: http.statusCode), http.statusCode,
                Int(http.value(forHTTPHeaderField: "Retry-After") ?? ""))
    }

    /// Every track of a playlist, in order, or why this route doesn't work right now.
    private static func pathfinder(playlistID id: String, token: String) async -> PathfinderResult {
        var info = await webInfo(fresh: false)
        var ctoken = await clientToken(info, fresh: false)
        // the query that worked last time first
        let last = UserDefaults.standard.string(forKey: queryKey)
        let order = PI.PathfinderQuery.allCases.sorted { ($0.rawValue == last ? 0 : 1) < ($1.rawValue == last ? 0 : 1) }
        var chosen: PI.PathfinderQuery?
        var first: (tracks: [PI.Track], itemCount: Int, total: Int?, why: String?)?
        var why = ""
        for round in 0..<2 where chosen == nil {
            for query in order {
                guard let hash = info.hashes[query.rawValue] else { continue }
                let answer = await pathfinderPage(token: token, clientToken: ctoken, info: info, query: query, hash: hash, id: id, offset: 0)
                if answer.page.why == nil {
                    chosen = query
                    first = answer.page
                    break
                }
                why = "\(query.rawValue): \(answer.page.why ?? "")"
                if answer.status == 429 { return .failed(why) }
            }
            if chosen == nil, round == 0 {
                // second round with everything fresh: query hashes, client id / version and client token
                info = await webInfo(fresh: true)
                ctoken = await clientToken(info, fresh: true)
            }
        }
        guard let query = chosen, let hash = info.hashes[query.rawValue], var page = first else { return .failed(why.isEmpty ? "no query to try" : why) }
        UserDefaults.standard.set(query.rawValue, forKey: queryKey)
        var tracks: [PI.Track] = []
        var total = Int.max
        var offset = 0
        for n in 0..<200 where offset < total {
            if n > 0 {
                var answer = await pathfinderPage(token: token, clientToken: ctoken, info: info, query: query, hash: hash, id: id, offset: offset)
                if answer.status == 429, let wait = answer.retryAfter, wait > 0, wait <= 5 {
                    try? await Task.sleep(for: .milliseconds(wait * 1000 + 300))
                    answer = await pathfinderPage(token: token, clientToken: ctoken, info: info, query: query, hash: hash, id: id, offset: offset)
                }
                guard answer.page.why == nil else { break }   // keep what we have; the caller reports the shortfall
                page = answer.page
            }
            total = page.total ?? offset + page.itemCount
            tracks += page.tracks
            if page.itemCount == 0 { break }
            offset += page.itemCount
        }
        return .tracks(tracks, total == Int.max ? tracks.count : total)
    }

    private static func text(_ address: String, ua: String) async -> String? {
        guard let url = URL(string: address) else { return nil }
        var request = URLRequest(url: url)
        request.setValue(ua, forHTTPHeaderField: "User-Agent")
        request.setValue("en", forHTTPHeaderField: "Accept-Language")
        request.timeoutInterval = 15
        guard let result = try? await URLSession.shared.data(for: request) else { return nil }
        return String(decoding: result.0, as: UTF8.self)
    }

    // MARK: Lists read in the last 24 hours (importing the same playlist again doesn't ask Spotify again)

    private static let cacheKey = "import.spotifyLists"

    private struct Kept: Codable {
        let at: Date
        let list: PI.SpotifyList
    }

    private static func cachedList(_ ref: PI.Ref) -> PI.SpotifyList? {
        guard let data = UserDefaults.standard.data(forKey: cacheKey),
              let all = try? JSONDecoder().decode([String: Kept].self, from: data),
              let hit = all["\(ref.kind.rawValue):\(ref.id)"], Date().timeIntervalSince(hit.at) < 24 * 3600, hit.list.isComplete else { return nil }
        return hit.list
    }

    private static func keep(_ list: PI.SpotifyList) {
        guard list.isComplete else { return }   // an incomplete list is worth trying again
        let defaults = UserDefaults.standard
        var all = defaults.data(forKey: cacheKey).flatMap { try? JSONDecoder().decode([String: Kept].self, from: $0) } ?? [:]
        all["\(list.kind.rawValue):\(list.id)"] = Kept(at: Date(), list: list)
        let newest = all.sorted { $0.value.at > $1.value.at }.prefix(5)
        if let data = try? JSONEncoder().encode(Dictionary(uniqueKeysWithValues: newest.map { ($0.key, $0.value) })) {
            defaults.set(data, forKey: cacheKey)
        }
    }

    // MARK: Matching

    static func match(_ want: PI.Track) async -> MusicItem? {
        let query = PI.searchQuery(want)
        var songs = try? await MusicAPI.searchSongs(query)
        if songs == nil { songs = try? await MusicAPI.searchSongs(query) }   // one retry: the first search after a while can time out
        return PI.bestMatch(want, in: songs ?? [])
    }

    /// Every track looked up, 3 at a time, keeping Spotify's order. `progress(done, found)` on the main actor.
    static func matchAll(_ tracks: [PI.Track], progress: @escaping @MainActor (Int, Int) -> Void) async -> [MusicItem?] {
        var out = [MusicItem?](repeating: nil, count: tracks.count)
        var done = 0, found = 0
        await withTaskGroup(of: (Int, MusicItem?).self) { group in
            var next = 0
            for _ in 0..<min(3, tracks.count) {
                let i = next
                next += 1
                group.addTask { (i, await match(tracks[i])) }
            }
            while let (i, song) = await group.next() {
                out[i] = song
                done += 1
                if song != nil { found += 1 }
                let (d, f) = (done, found)
                await progress(d, f)
                if Task.isCancelled { group.cancelAll(); break }
                if next < tracks.count {
                    let j = next
                    next += 1
                    group.addTask { (j, await match(tracks[j])) }
                }
            }
        }
        return out
    }
}
