import Foundation

/// A row or tile from YouTube Music: a song or video (plays by video ID), an album or an artist (open by browse ID).
public struct MusicItem: Equatable, Hashable, Sendable, Identifiable {
    public enum Kind: String, Sendable { case song, video, album, artist, playlist }

    public let kind: Kind
    public let id: String          // video ID for song/video, browse ID otherwise
    public var title: String
    public var subtitle: String
    public var artist: String?
    public var artistID: String?
    public var album: String?
    public var albumID: String?
    public var duration: Double?
    public var thumbnail: URL?

    public init(kind: Kind, id: String, title: String, subtitle: String = "", artist: String? = nil, artistID: String? = nil,
                album: String? = nil, albumID: String? = nil, duration: Double? = nil, thumbnail: URL? = nil) {
        self.kind = kind
        self.id = id
        self.title = title
        self.subtitle = subtitle
        self.artist = artist
        self.artistID = artistID
        self.album = album
        self.albumID = albumID
        self.duration = duration
        self.thumbnail = thumbnail
    }

    public var isPlayable: Bool { kind == .song || kind == .video }
}

public struct SearchResults: Equatable, Sendable {
    public var top: MusicItem?
    public var songs: [MusicItem] = []
    public var albums: [MusicItem] = []
    public var artists: [MusicItem] = []
    public var playlists: [MusicItem] = []

    public init() {}

    public var isEmpty: Bool { top == nil && songs.isEmpty && albums.isEmpty && artists.isEmpty }
}

public struct Shelf: Equatable, Sendable, Identifiable {
    public var id: String { title }
    public let title: String
    public let items: [MusicItem]
    /// Where "see all" leads, when YouTube offers it.
    public var more: BrowseTarget?

    public init(title: String, items: [MusicItem], more: BrowseTarget? = nil) {
        self.title = title
        self.items = items
        self.more = more
    }
}

/// A page to open: a browse ID and, for genre and "see all" pages, extra params.
public struct BrowseTarget: Equatable, Hashable, Sendable {
    public let browseID: String
    public let params: String?

    public init(browseID: String, params: String? = nil) {
        self.browseID = browseID
        self.params = params
    }
}

/// A mood or genre button on the Moods & genres page.
public struct GenreButton: Equatable, Hashable, Sendable, Identifiable {
    public var id: String { target.browseID + (target.params ?? "") }
    public let title: String
    public let group: String
    public let target: BrowseTarget
}

public struct ArtistPage: Equatable, Sendable {
    public var name: String
    public var thumbnail: URL?
    public var songs: [MusicItem]
    public var shelves: [Shelf]   // albums, singles, similar artists
}

public struct AlbumPage: Equatable, Sendable {
    public var title: String
    public var artist: String?
    public var artistID: String?
    public var year: String?
    public var thumbnail: URL?
    public var tracks: [MusicItem]
    /// The album's audio playlist (OLAK5uy_…); some albums list their tracks only there.
    public var audioPlaylistID: String?
}

/// Reads YouTube Music (WEB_REMIX) responses. Looks renderers up by name anywhere in the document, so small
/// layout changes on YouTube's side do not break it.
public enum YTMusicParser {
    typealias J = JSONWalk

    // MARK: Search

    public static func search(_ json: Any?) -> SearchResults {
        var out = SearchResults()
        if let card = J.findAll("musicCardShelfRenderer", in: json).first { out.top = topCard(card) }
        for row in J.findAll("musicResponsiveListItemRenderer", in: json) {
            guard let item = listItem(row) else { continue }
            switch item.kind {
            case .song, .video:
                if !out.songs.contains(where: { $0.id == item.id }) { out.songs.append(item) }
            case .album:
                if !out.albums.contains(where: { $0.id == item.id }) { out.albums.append(item) }
            case .artist:
                if !out.artists.contains(where: { $0.id == item.id }) { out.artists.append(item) }
            case .playlist:
                if !out.playlists.contains(where: { $0.id == item.id }) { out.playlists.append(item) }
            }
        }
        return out
    }

    /// One result row (musicResponsiveListItemRenderer).
    public static func listItem(_ row: [String: Any]) -> MusicItem? {
        let columns = (row["flexColumns"] as? [Any] ?? []).map {
            J.dig($0, "musicResponsiveListItemFlexColumnRenderer", "text")
        }
        guard let title = columns.first.flatMap({ J.text($0) }), !title.isEmpty else { return nil }
        let runs = columns.dropFirst().flatMap { (J.dig($0, "runs") as? [[String: Any]]) ?? [] }
        let subtitle = columns.dropFirst().compactMap { J.text($0) }.joined(separator: " • ")
        let thumb = J.bestThumbnail(row["thumbnail"])

        let videoID = (J.dig(row, "playlistItemData", "videoId") as? String)
            ?? (J.first("watchEndpoint", in: row["overlay"]) as? [String: Any])?["videoId"] as? String
            ?? (J.dig(columns.first as Any, "runs", 0, "navigationEndpoint", "watchEndpoint", "videoId") as? String)

        var artist: (String, String?)?
        var album: (String, String?)?
        for run in runs {
            guard let text = run["text"] as? String else { continue }
            let browse = J.dig(run, "navigationEndpoint", "browseEndpoint") as? [String: Any]
            switch pageType(browse) {
            case "MUSIC_PAGE_TYPE_ARTIST", "MUSIC_PAGE_TYPE_USER_CHANNEL":
                if artist == nil { artist = (text, browse?["browseId"] as? String) }
            case "MUSIC_PAGE_TYPE_ALBUM":
                album = (text, browse?["browseId"] as? String)
            default:
                break
            }
        }
        let fixed = J.text(J.dig(row, "fixedColumns", 0, "musicResponsiveListItemFixedColumnRenderer", "text"))
        let duration = (fixed.flatMap(seconds) ?? runs.compactMap { ($0["text"] as? String).flatMap(seconds) }.last)

        if let videoID, YouTubeLink.isID(videoID) {
            let isVideo = (J.first("musicVideoType", in: row) as? String).map { $0 != "MUSIC_VIDEO_TYPE_ATV" } ?? false
            return MusicItem(kind: isVideo ? .video : .song, id: videoID, title: title, subtitle: subtitle,
                             artist: artist?.0, artistID: artist?.1, album: album?.0, albumID: album?.1,
                             duration: duration, thumbnail: thumb)
        }
        let browse = J.dig(row, "navigationEndpoint", "browseEndpoint") as? [String: Any]
        guard let browseID = browse?["browseId"] as? String else { return nil }
        switch pageType(browse) {
        case "MUSIC_PAGE_TYPE_ALBUM":
            return MusicItem(kind: .album, id: browseID, title: title, subtitle: subtitle, artist: artist?.0,
                             artistID: artist?.1, thumbnail: thumb)
        case "MUSIC_PAGE_TYPE_ARTIST":
            return MusicItem(kind: .artist, id: browseID, title: title, subtitle: subtitle, thumbnail: thumb)
        case "MUSIC_PAGE_TYPE_PLAYLIST":
            return MusicItem(kind: .playlist, id: browseID, title: title, subtitle: subtitle, thumbnail: thumb)
        default:
            return nil
        }
    }

    /// The "Top result" card.
    static func topCard(_ card: [String: Any]) -> MusicItem? {
        guard let title = J.text(card["title"]) else { return nil }
        let subtitle = J.text(card["subtitle"]) ?? ""
        let thumb = J.bestThumbnail(card["thumbnail"])
        let titleRun = J.dig(card, "title", "runs", 0, "navigationEndpoint") as? [String: Any]
        if let videoID = (J.dig(titleRun as Any, "watchEndpoint", "videoId") as? String)
            ?? (J.first("watchEndpoint", in: card["buttons"]) as? [String: Any])?["videoId"] as? String,
           YouTubeLink.isID(videoID) {
            let parts = subtitle.components(separatedBy: " • ")
            return MusicItem(kind: .song, id: videoID, title: title, subtitle: subtitle,
                             artist: parts.count > 1 ? parts[1] : parts.first, thumbnail: thumb)
        }
        let browse = J.dig(titleRun as Any, "browseEndpoint") as? [String: Any]
        guard let browseID = browse?["browseId"] as? String else { return nil }
        switch pageType(browse) {
        case "MUSIC_PAGE_TYPE_ARTIST": return MusicItem(kind: .artist, id: browseID, title: title, subtitle: subtitle, thumbnail: thumb)
        case "MUSIC_PAGE_TYPE_ALBUM": return MusicItem(kind: .album, id: browseID, title: title, subtitle: subtitle, thumbnail: thumb)
        default: return nil
        }
    }

    /// A tile in a carousel (musicTwoRowItemRenderer).
    public static func tile(_ item: [String: Any]) -> MusicItem? {
        guard let title = J.text(item["title"]) else { return nil }
        let subtitle = J.text(item["subtitle"]) ?? ""
        let thumb = J.bestThumbnail(item["thumbnailRenderer"])
        if let videoID = J.dig(item, "navigationEndpoint", "watchEndpoint", "videoId") as? String, YouTubeLink.isID(videoID) {
            return MusicItem(kind: .song, id: videoID, title: title, subtitle: subtitle, thumbnail: thumb)
        }
        let browse = J.dig(item, "navigationEndpoint", "browseEndpoint") as? [String: Any]
        guard let browseID = browse?["browseId"] as? String else { return nil }
        switch pageType(browse) {
        case "MUSIC_PAGE_TYPE_ALBUM": return MusicItem(kind: .album, id: browseID, title: title, subtitle: subtitle, thumbnail: thumb)
        case "MUSIC_PAGE_TYPE_ARTIST": return MusicItem(kind: .artist, id: browseID, title: title, subtitle: subtitle, thumbnail: thumb)
        case "MUSIC_PAGE_TYPE_PLAYLIST": return MusicItem(kind: .playlist, id: browseID, title: title, subtitle: subtitle, thumbnail: thumb)
        default: return nil
        }
    }

    // MARK: Artist and album

    public static func artist(_ json: Any?) -> ArtistPage? {
        let header = J.findAll("musicImmersiveHeaderRenderer", in: json).first
            ?? J.findAll("musicVisualHeaderRenderer", in: json).first
            ?? J.findAll("musicResponsiveHeaderRenderer", in: json).first
        guard let header, let name = J.text(header["title"]) else { return nil }
        let songs = (J.findAll("musicShelfRenderer", in: json).first.map { shelf in
            J.findAll("musicResponsiveListItemRenderer", in: shelf).compactMap(listItem).filter(\.isPlayable)
        }) ?? []
        let shelves: [Shelf] = J.findAll("musicCarouselShelfRenderer", in: json).compactMap { carousel in
            let title = J.text(J.dig(carousel, "header", "musicCarouselShelfBasicHeaderRenderer", "title")) ?? ""
            let items = J.findAll("musicTwoRowItemRenderer", in: carousel).compactMap(tile)
                .filter { $0.kind == .album || $0.kind == .artist || $0.kind == .song }
            return items.isEmpty || title.isEmpty ? nil : Shelf(title: title, items: items)
        }
        return ArtistPage(name: name, thumbnail: J.bestThumbnail(header["thumbnail"]), songs: songs, shelves: shelves)
    }

    public static func album(_ json: Any?) -> AlbumPage? {
        let header = J.findAll("musicResponsiveHeaderRenderer", in: json).first
            ?? J.findAll("musicDetailHeaderRenderer", in: json).first
        guard let header, let title = J.text(header["title"]) else { return nil }
        let strapline = header["straplineTextOne"] ?? header["subtitle"]
        let artistRun = (J.dig(strapline as Any, "runs") as? [[String: Any]])?.first {
            J.dig($0, "navigationEndpoint", "browseEndpoint") != nil
        }
        let artist = (artistRun?["text"] as? String) ?? J.text(header["straplineTextOne"])
        let artistID = J.dig(artistRun as Any, "navigationEndpoint", "browseEndpoint", "browseId") as? String
        let year = J.text(header["subtitle"])?.components(separatedBy: " • ").first { $0.count == 4 && Int($0) != nil }
        let thumb = J.bestThumbnail(header["thumbnail"])
        let tracks = J.findAll("musicResponsiveListItemRenderer", in: json).compactMap(listItem).filter(\.isPlayable).map { track in
            var t = track
            if t.artist == nil { t.artist = artist; t.artistID = artistID }
            if t.thumbnail == nil { t.thumbnail = thumb }
            t.album = title
            return t
        }
        let audioPlaylist = J.first("audioPlaylistId", in: json) as? String
        return AlbumPage(title: title, artist: artist, artistID: artistID, year: year, thumbnail: thumb,
                         tracks: tracks, audioPlaylistID: audioPlaylist)
    }

    /// Songs of a playlist page (used for an album's audio playlist).
    public static func playlistTracks(_ json: Any?) -> [MusicItem] {
        let rows = J.findAll("musicResponsiveListItemRenderer", in: json).compactMap(listItem)
        let panel = J.findAll("playlistPanelVideoRenderer", in: json).compactMap { v -> MusicItem? in
            guard let id = v["videoId"] as? String, YouTubeLink.isID(id), let title = J.text(v["title"]) else { return nil }
            return MusicItem(kind: .song, id: id, title: title, subtitle: J.text(v["shortBylineText"]) ?? "",
                             artist: J.text(v["shortBylineText"]), duration: J.text(v["lengthText"]).flatMap(seconds),
                             thumbnail: J.bestThumbnail(v["thumbnail"]))
        }
        return (rows + panel).filter(\.isPlayable)
    }

    // MARK: Home, sections, genres, playlists

    /// Every shelf on a browse page (Home, a genre, a "see all" page): carousels of tiles or of song rows,
    /// plus plain song lists and tile grids.
    public static func shelves(_ json: Any?) -> [Shelf] {
        var out: [Shelf] = []
        for carousel in J.findAll("musicCarouselShelfRenderer", in: json) {
            let header = J.dig(carousel, "header", "musicCarouselShelfBasicHeaderRenderer")
            guard let title = J.text(J.dig(header as Any, "title")) else { continue }
            let tiles = J.findAll("musicTwoRowItemRenderer", in: carousel).compactMap(tile)
            let rows = J.findAll("musicResponsiveListItemRenderer", in: carousel).compactMap(listItem)
            let items = tiles + rows
            guard !items.isEmpty else { continue }
            out.append(Shelf(title: title, items: items, more: target(J.dig(header as Any, "moreContentButton"))))
        }
        for grid in J.findAll("gridRenderer", in: json) {
            let title = J.text(J.dig(grid, "header", "gridHeaderRenderer", "title")) ?? ""
            let items = J.findAll("musicTwoRowItemRenderer", in: grid).compactMap(tile)
            if !items.isEmpty { out.append(Shelf(title: title, items: items)) }
        }
        for shelf in J.findAll("musicShelfRenderer", in: json) {
            let title = J.text(shelf["title"]) ?? ""
            let items = J.findAll("musicResponsiveListItemRenderer", in: shelf).compactMap(listItem)
            if !items.isEmpty { out.append(Shelf(title: title, items: items)) }
        }
        return out
    }

    public static func genres(_ json: Any?) -> [GenreButton] {
        var out: [GenreButton] = []
        let groups = J.findAll("gridRenderer", in: json)
        for grid in groups.isEmpty ? [[:]] : groups {
            let group = J.text(J.dig(grid, "header", "gridHeaderRenderer", "title")) ?? ""
            let source: Any = groups.isEmpty ? (json ?? [:]) : grid
            for button in J.findAll("musicNavigationButtonRenderer", in: source) {
                guard let title = J.text(button["buttonText"]),
                      let target = target(button["clickCommand"]) else { continue }
                if !out.contains(where: { $0.target == target }) { out.append(GenreButton(title: title, group: group, target: target)) }
            }
        }
        return out
    }

    /// The token for a playlist's next page: the newer layout (continuationItemRenderer) or the older one
    /// (nextContinuationData). Nil on the last page.
    public static func continuation(_ json: Any?) -> String? {
        if let command = J.first("continuationCommand", in: json) as? [String: Any], let token = command["token"] as? String { return token }
        if let data = J.first("nextContinuationData", in: json) as? [String: Any], let token = data["continuation"] as? String { return token }
        return nil
    }

    /// Title and songs of a YouTube Music playlist page (VL…).
    public static func playlist(_ json: Any?) -> (title: String?, thumbnail: URL?, tracks: [MusicItem]) {
        let header = J.findAll("musicResponsiveHeaderRenderer", in: json).first
            ?? J.findAll("musicDetailHeaderRenderer", in: json).first
            ?? J.findAll("musicEditablePlaylistDetailHeaderRenderer", in: json).first
        return (J.text(header?["title"]), J.bestThumbnail(header?["thumbnail"]), playlistTracks(json))
    }

    static func target(_ value: Any?) -> BrowseTarget? {
        guard let browse = J.first("browseEndpoint", in: value) as? [String: Any],
              let id = browse["browseId"] as? String else { return nil }
        return BrowseTarget(browseID: id, params: browse["params"] as? String)
    }

    // MARK: Lyrics

    /// From the "next" response: the browse ID of the Lyrics tab (MPLY…), if the song has lyrics on YouTube Music.
    public static func lyricsBrowseID(_ json: Any?) -> String? {
        J.findAll("browseEndpoint", in: json).compactMap { $0["browseId"] as? String }.first { $0.hasPrefix("MPLY") }
    }

    /// Plain lyrics text and its source line ("Source: LyricFind") from the lyrics browse response.
    public static func lyrics(_ json: Any?) -> (text: String, source: String?)? {
        guard let shelf = J.findAll("musicDescriptionShelfRenderer", in: json).first,
              let text = J.text(shelf["description"]), !text.isEmpty else { return nil }
        return (text, J.text(shelf["footer"]))
    }

    // MARK: Helpers

    static func pageType(_ browse: [String: Any]?) -> String? {
        J.dig(browse as Any, "browseEndpointContextSupportedConfigs", "browseEndpointContextMusicConfig", "pageType") as? String
    }

    /// "3:05" → 185, "1:02:09" → 3729.
    public static func seconds(_ text: String) -> Double? {
        let parts = text.trimmingCharacters(in: .whitespaces).split(separator: ":")
        guard (2...3).contains(parts.count), parts.allSatisfy({ !$0.isEmpty && $0.allSatisfy(\.isNumber) }) else { return nil }
        return parts.reduce(0) { $0 * 60 + Double($1)! }
    }
}
