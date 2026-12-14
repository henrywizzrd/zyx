import Foundation

/// The pure parts of getting a stream address straight from YouTube's `/player` API (no network, no JavaScript):
/// which client to pose as, the request body, reading the answer, choosing a format and putting the solved
/// signature and `n` value into its address. The app's FastLink does the network and runs YouTube's player code.
public enum YTPlayerLink {

    // MARK: Clients

    public struct Client: Equatable, Sendable {
        public let key: String          // our own name, remembered as "the client that worked last time"
        public let name: String         // clientName
        public let version: String
        public let nameID: String       // X-Youtube-Client-Name
        public let userAgent: String?
        public let host: String
        public let extra: [String: String]   // deviceMake, deviceModel, osName, osVersion
    }

    /// TVHTML5 (Samsung) and visionOS are the entries YouTubeKit 0.4.12 uses (its InnerTube.swift); WEB_REMIX is the
    /// client ZYX Lab gets every link through (youtubei.js 18.3.0 "YTMUSIC", logs of 13/12/2026).
    public static let clients: [Client] = [
        Client(key: "tv", name: "TVHTML5", version: "5.20260707", nameID: "7",
               userAgent: "Mozilla/5.0 (SMART-TV; Linux; Tizen 2.4.0) AppleWebKit/538.1 (KHTML, like Gecko) Version/2.4.0 TV Safari/538.1",
               host: "www.youtube.com",
               extra: ["deviceMake": "Samsung", "deviceModel": "UKS9800", "osName": "Tizen", "osVersion": "2.4.0"]),
        Client(key: "music", name: "WEB_REMIX", version: "1.20250219.01.00", nameID: "67",
               userAgent: nil, host: "music.youtube.com", extra: [:]),
        Client(key: "vision", name: "VISIONOS", version: "1.02", nameID: "101",
               userAgent: "Mozilla/5.0 (Macintosh; Intel Mac OS X 15_7_3) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/26.0 Safari/605.1.15",
               host: "www.youtube.com",
               extra: ["deviceMake": "Apple", "deviceModel": "RealityDevice17,1", "osName": "visionOS", "osVersion": "26.5.23O471"]),
    ]

    /// The clients to try, the one that worked last time first (the rest keep their order).
    public static func order(lastGood: String?) -> [Client] {
        guard let lastGood, let first = clients.first(where: { $0.key == lastGood }) else { return clients }
        return [first] + clients.filter { $0.key != lastGood }
    }

    // MARK: Session facts

    /// The current player's id, from https://www.youtube.com/iframe_api (which names it as `…\/s\/player\/0004de42\/…`).
    public static func playerID(fromIframeAPI text: String) -> String? {
        firstGroup(#"player\\?/([0-9a-zA-Z_-]{6,16})\\?/"#, in: text)
    }

    public static func playerURL(id: String) -> URL? {
        URL(string: "https://www.youtube.com/s/player/\(id)/player_ias.vflset/en_US/base.js")
    }

    /// The signature timestamp inside the player code; `/player` must be told which player will solve its signatures.
    public static func signatureTimestamp(fromPlayerJS js: String) -> Int? {
        firstGroup(#"(?:signatureTimestamp|sts)\s*:\s*([0-9]{5,8})"#, in: js).flatMap { Int($0) }
    }

    // MARK: Request

    public static func requestURL(client: Client) -> URL? {
        URL(string: "https://\(client.host)/youtubei/v1/player?prettyPrint=false")
    }

    public static func requestHeaders(client: Client, visitorData: String?) -> [String: String] {
        var headers = [
            "Content-Type": "application/json",
            "Accept-Language": "en-US,en",
            "Origin": "https://\(client.host)",
            "X-Youtube-Client-Name": client.nameID,
            "X-Youtube-Client-Version": client.version,
            "User-Agent": client.userAgent ?? "Mozilla/5.0",
        ]
        if let visitorData, !visitorData.isEmpty { headers["X-Goog-Visitor-Id"] = visitorData }
        return headers
    }

    public static func requestBody(videoID: String, client: Client, signatureTimestamp: Int?, visitorData: String?) -> Data {
        var clientContext: [String: Any] = ["clientName": client.name, "clientVersion": client.version, "hl": "en"]
        for (key, value) in client.extra { clientContext[key] = value }
        if let visitorData, !visitorData.isEmpty { clientContext["visitorData"] = visitorData }
        var playback: [String: Any] = ["html5Preference": "HTML5_PREF_WANTS"]
        if let signatureTimestamp { playback["signatureTimestamp"] = signatureTimestamp }
        let body: [String: Any] = [
            "context": ["client": clientContext],
            "videoId": videoID,
            "playbackContext": ["contentPlaybackContext": playback],
            "contentCheckOk": true,
            "racyCheckOk": true,
        ]
        return (try? JSONSerialization.data(withJSONObject: body, options: [.sortedKeys])) ?? Data()
    }

    // MARK: Answer

    public struct Format: Equatable, Sendable {
        public let itag: Int
        public let mimeType: String
        public let bitrate: Int
        /// The address when YouTube gives it plainly, or the one inside `signatureCipher`.
        public let url: String
        /// The scrambled signature to solve, and the query name the solved one goes under.
        public let cipher: String?
        public let signatureName: String
        /// False for a dubbed track (another language than the original).
        public let isOriginalAudio: Bool

        public var isAudioOnly: Bool { mimeType.hasPrefix("audio/") }
        /// AAC in an MP4 container: what AVPlayer plays (it does not play WebM / Opus).
        public var isPlayable: Bool { mimeType.contains("mp4a") && (mimeType.hasPrefix("audio/mp4") || mimeType.hasPrefix("video/mp4")) }

        /// The `n` value in the address, which the player code must transform or YouTube throttles / refuses the stream.
        public var n: String? { YTPlayerLink.queryValue("n", in: url) }
        /// The stream's length in seconds, when its address says (`dur`).
        public var seconds: Double? { YTPlayerLink.queryValue("dur", in: url).flatMap { Double($0) } }
    }

    public struct Answer: Equatable, Sendable {
        public let status: String?
        public let reason: String?
        public let videoID: String?
        public let visitorData: String?
        public let formats: [Format]
        /// Seconds of ads before the song. Their stream addresses answer 403 until the ads could have been watched,
        /// and asking earlier can make them fail for good (YouTubeKit issue 94), so such an answer is not used.
        public let hasPrerollAds: Bool

        public var isPlayable: Bool { status == "OK" }

        /// Deleted, private or blocked for good: no other client will do better. ("Sign in to confirm you're not a
        /// bot" is a temporary refusal of this client, not that.)
        public var isGone: Bool {
            guard !isPlayable, let reason = reason?.lowercased(), !reason.contains("not a bot") else { return false }
            return ["private", "removed", "deleted", "terminated", "no longer available", "not available", "unavailable", "copyright"]
                .contains { reason.contains($0) }
        }
    }

    public static func parse(_ data: Data) -> Answer? {
        guard let root = JSONWalk.parse(data) as? JSONWalk.Object else { return nil }
        let playability = root["playabilityStatus"] as? JSONWalk.Object
        let streaming = root["streamingData"] as? JSONWalk.Object
        let raw = ((streaming?["adaptiveFormats"] as? [Any]) ?? []) + ((streaming?["formats"] as? [Any]) ?? [])
        let formats = raw.compactMap { ($0 as? JSONWalk.Object).flatMap(format) }
        return Answer(
            status: playability?["status"] as? String,
            reason: playability?["reason"] as? String,
            videoID: JSONWalk.dig(root, "videoDetails", "videoId") as? String,
            visitorData: JSONWalk.dig(root, "responseContext", "visitorData") as? String,
            formats: formats,
            hasPrerollAds: hasPrerollAds(root)
        )
    }

    private static func format(_ f: JSONWalk.Object) -> Format? {
        guard let itag = f["itag"] as? Int, let mime = f["mimeType"] as? String else { return nil }
        if let drm = f["drmFamilies"] as? [Any], !drm.isEmpty { return nil }
        var url = f["url"] as? String
        var cipher: String?
        var name = "signature"
        if url == nil, let packed = (f["signatureCipher"] as? String) ?? (f["cipher"] as? String) {
            let parts = formValues(packed)
            url = parts["url"]
            cipher = parts["s"]
            name = parts["sp"] ?? "signature"
        }
        guard let url, !url.isEmpty else { return nil }
        let isDefault = JSONWalk.dig(f, "audioTrack", "audioIsDefault") as? Bool
        return Format(itag: itag, mimeType: mime, bitrate: (f["bitrate"] as? Int) ?? 0, url: url,
                      cipher: cipher, signatureName: name, isOriginalAudio: isDefault ?? true)
    }

    private static func hasPrerollAds(_ root: JSONWalk.Object) -> Bool {
        let placements = (root["adPlacements"] as? [Any]) ?? []
        let start = placements.contains {
            (JSONWalk.dig($0, "adPlacementRenderer", "config", "adPlacementConfig", "kind") as? String) == "AD_PLACEMENT_KIND_START"
        }
        let slots = (root["adSlots"] as? [Any]) ?? []
        let before = slots.contains {
            (JSONWalk.dig($0, "adSlotRenderer", "adSlotMetadata", "triggerEvent") as? String) == "SLOT_TRIGGER_EVENT_BEFORE_CONTENT"
        }
        return start || before
    }

    // MARK: Choosing

    /// The formats worth trying, best first: the original-language AAC audio (highest bitrate first), then MP4 with
    /// picture and sound in one file (itag 18, what ZYX Lab plays), smallest first.
    ///
    /// The one-file MP4 goes first for a long stream (15 minutes or more) or when asked (`muxedFirst`: the audio did
    /// not start). On an iPhone a 72-minute audio-only stream showed the spinner for two minutes and then failed,
    /// twice, while songs of a few minutes start in under a second (14/12/2026): the audio-only file is cut into
    /// fragments and the player seems to read through it before it starts, where the one-file MP4 carries its index
    /// at the front and starts at once whatever its length.
    public static let longStreamSeconds: Double = 15 * 60

    public static func candidates(_ formats: [Format], muxedFirst: Bool = false) -> [Format] {
        let playable = formats.filter(\.isPlayable)
        let audio = playable.filter { $0.isAudioOnly && $0.isOriginalAudio }.sorted { $0.bitrate > $1.bitrate }
        let muxed = playable.filter { !$0.isAudioOnly }.sorted { $0.bitrate < $1.bitrate }
        let long = (audio.first?.seconds ?? 0) >= longStreamSeconds
        return muxedFirst || long ? Array(muxed.prefix(1)) + Array(audio.prefix(1)) : Array(audio.prefix(1)) + Array(muxed.prefix(1))
    }

    /// Whether these formats are a long song's (see `longStreamSeconds`).
    public static func isLong(_ formats: [Format]) -> Bool {
        let audio = formats.filter(\.isPlayable).filter { $0.isAudioOnly && $0.isOriginalAudio }.sorted { $0.bitrate > $1.bitrate }
        return (audio.first?.seconds ?? 0) >= longStreamSeconds
    }

    /// For a long song, or one whose audio-only stream did not start: the one-file MP4 and nothing else. Empty when
    /// this client's answer has none (the visionOS client lists only separate streams), so the caller goes on to the
    /// next client instead of handing back the audio-only stream that was to be avoided (build 78's log: a long song
    /// got itag 140 twice this way and waited over two minutes).
    public static func oneFile(_ formats: [Format]) -> [Format] {
        Array(formats.filter(\.isPlayable).filter { !$0.isAudioOnly }.sorted { $0.bitrate < $1.bitrate }.prefix(1))
    }

    // MARK: Final address

    /// The address with the solved signature added and `n` replaced. Nil when a needed value is missing.
    public static func finalURL(_ format: Format, signature: String?, n: String?) -> URL? {
        guard var parts = URLComponents(string: format.url) else { return nil }
        var items = parts.percentEncodedQueryItems ?? []
        if format.cipher != nil {
            guard let signature, !signature.isEmpty else { return nil }
            items.removeAll { $0.name == format.signatureName }
            items.append(URLQueryItem(name: format.signatureName, value: encode(signature)))
        }
        if format.n != nil {
            guard let n, !n.isEmpty, let index = items.firstIndex(where: { $0.name == "n" }) else { return nil }
            items[index] = URLQueryItem(name: "n", value: encode(n))
        }
        parts.percentEncodedQueryItems = items
        return parts.url
    }

    // MARK: Small helpers

    static func queryValue(_ name: String, in url: String) -> String? {
        URLComponents(string: url)?.queryItems?.first { $0.name == name }?.value
    }

    /// "a=1&b=x%20y" → ["a": "1", "b": "x y"] (the layout of `signatureCipher`).
    static func formValues(_ packed: String) -> [String: String] {
        var values: [String: String] = [:]
        for pair in packed.split(separator: "&") {
            let sides = pair.split(separator: "=", maxSplits: 1, omittingEmptySubsequences: false)
            guard sides.count == 2 else { continue }
            let value = String(sides[1]).replacingOccurrences(of: "+", with: " ")
            values[String(sides[0])] = value.removingPercentEncoding ?? value
        }
        return values
    }

    private static func encode(_ value: String) -> String {
        var allowed = CharacterSet.alphanumerics
        allowed.insert(charactersIn: "-._~")
        return value.addingPercentEncoding(withAllowedCharacters: allowed) ?? value
    }

    private static func firstGroup(_ pattern: String, in text: String) -> String? {
        guard let regex = try? NSRegularExpression(pattern: pattern),
              let match = regex.firstMatch(in: text, range: NSRange(text.startIndex..., in: text)),
              match.numberOfRanges > 1, let range = Range(match.range(at: 1), in: text) else { return nil }
        return String(text[range])
    }
}
