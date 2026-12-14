import Foundation
import Testing
@testable import ZYXCore

private func json(_ text: String) throws -> Any {
    try #require(JSONWalk.parse(Data(text.utf8)))
}

private func browse(_ id: String, _ type: String) -> String {
    #"{"browseEndpoint":{"browseId":"\#(id)","browseEndpointContextSupportedConfigs":{"browseEndpointContextMusicConfig":{"pageType":"\#(type)"}}}}"#
}

private let songRow = """
{"musicResponsiveListItemRenderer":{
  "thumbnail":{"musicThumbnailRenderer":{"thumbnail":{"thumbnails":[{"url":"https://lh3/a=w60","width":60},{"url":"https://lh3/a=w120","width":120}]}}},
  "flexColumns":[
    {"musicResponsiveListItemFlexColumnRenderer":{"text":{"runs":[{"text":"Song One"}]}}},
    {"musicResponsiveListItemFlexColumnRenderer":{"text":{"runs":[
      {"text":"Song"},{"text":" • "},
      {"text":"Artist A","navigationEndpoint":\(browse("UCartist", "MUSIC_PAGE_TYPE_ARTIST"))},
      {"text":" • "},
      {"text":"Album X","navigationEndpoint":\(browse("MPREalbum", "MUSIC_PAGE_TYPE_ALBUM"))},
      {"text":" • "},{"text":"3:05"}]}}}],
  "playlistItemData":{"videoId":"abcDEF12-_9"}}}
"""

private let albumRow = """
{"musicResponsiveListItemRenderer":{
  "flexColumns":[
    {"musicResponsiveListItemFlexColumnRenderer":{"text":{"runs":[{"text":"Album X"}]}}},
    {"musicResponsiveListItemFlexColumnRenderer":{"text":{"runs":[{"text":"Album"},{"text":" • "},{"text":"Artist A"}]}}}],
  "navigationEndpoint":\(browse("MPREalbum", "MUSIC_PAGE_TYPE_ALBUM"))}}
"""

private let artistRow = """
{"musicResponsiveListItemRenderer":{
  "flexColumns":[{"musicResponsiveListItemFlexColumnRenderer":{"text":{"runs":[{"text":"Artist A"}]}}}],
  "navigationEndpoint":\(browse("UCartist", "MUSIC_PAGE_TYPE_ARTIST"))}}
"""

@Test func searchSortsRowsBySongAlbumArtist() throws {
    let doc = try json(#"{"contents":{"shelves":[{"musicShelfRenderer":{"contents":[\#(songRow),\#(albumRow),\#(artistRow),\#(songRow)]}}]}}"#)
    let r = YTMusicParser.search(doc)
    #expect(r.songs.count == 1)
    let song = try #require(r.songs.first)
    #expect(song.id == "abcDEF12-_9")
    #expect(song.title == "Song One")
    #expect(song.artist == "Artist A")
    #expect(song.artistID == "UCartist")
    #expect(song.album == "Album X")
    #expect(song.albumID == "MPREalbum")
    #expect(song.duration == 185)
    #expect(song.thumbnail?.absoluteString == "https://lh3/a=w120")
    #expect(r.albums.map(\.id) == ["MPREalbum"])
    #expect(r.artists.map(\.id) == ["UCartist"])
}

@Test func albumPageReadsHeaderAndTracks() throws {
    let doc = try json("""
    {"header":{"musicResponsiveHeaderRenderer":{
       "title":{"runs":[{"text":"Album X"}]},
       "straplineTextOne":{"runs":[{"text":"Artist A","navigationEndpoint":\(browse("UCartist", "MUSIC_PAGE_TYPE_ARTIST"))}]},
       "subtitle":{"runs":[{"text":"Album"},{"text":" • "},{"text":"2021"}]},
       "thumbnail":{"musicThumbnailRenderer":{"thumbnail":{"thumbnails":[{"url":"https://lh3/cover","width":544}]}}}}},
     "audioPlaylistId":"OLAK5uy_test",
     "tracks":[\(songRow)]}
    """)
    let page = try #require(YTMusicParser.album(doc))
    #expect(page.title == "Album X")
    #expect(page.artist == "Artist A")
    #expect(page.artistID == "UCartist")
    #expect(page.year == "2021")
    #expect(page.audioPlaylistID == "OLAK5uy_test")
    #expect(page.tracks.first?.album == "Album X")
}

@Test func artistPageReadsSongsAndShelves() throws {
    let tile = """
    {"musicTwoRowItemRenderer":{"title":{"runs":[{"text":"Album X"}]},"subtitle":{"runs":[{"text":"2021"}]},
     "navigationEndpoint":\(browse("MPREalbum", "MUSIC_PAGE_TYPE_ALBUM"))}}
    """
    let doc = try json("""
    {"header":{"musicImmersiveHeaderRenderer":{"title":{"runs":[{"text":"Artist A"}]}}},
     "a":{"musicShelfRenderer":{"contents":[\(songRow)]}},
     "b":{"musicCarouselShelfRenderer":{"header":{"musicCarouselShelfBasicHeaderRenderer":{"title":{"runs":[{"text":"Albums"}]}}},
          "contents":[\(tile)]}}}
    """)
    let page = try #require(YTMusicParser.artist(doc))
    #expect(page.name == "Artist A")
    #expect(page.songs.map(\.id) == ["abcDEF12-_9"])
    #expect(page.shelves.first?.title == "Albums")
    #expect(page.shelves.first?.items.first?.kind == .album)
}

@Test func lyricsBrowseIdAndText() throws {
    let next = try json(#"{"tabs":[{"tabRenderer":{"endpoint":{"browseEndpoint":{"browseId":"FEmusic_x"}}}},{"tabRenderer":{"endpoint":{"browseEndpoint":{"browseId":"MPLYt_abc"}}}}]}"#)
    #expect(YTMusicParser.lyricsBrowseID(next) == "MPLYt_abc")
    let page = try json(#"{"x":{"musicDescriptionShelfRenderer":{"description":{"runs":[{"text":"line one\nline two"}]},"footer":{"runs":[{"text":"Source: LyricFind"}]}}}}"#)
    let lyrics = try #require(YTMusicParser.lyrics(page))
    #expect(lyrics.text == "line one\nline two")
    #expect(lyrics.source == "Source: LyricFind")
}

@Test func durationText() {
    #expect(YTMusicParser.seconds("3:05") == 185)
    #expect(YTMusicParser.seconds("1:02:09") == 3729)
    #expect(YTMusicParser.seconds("Song") == nil)
    #expect(YTMusicParser.seconds("12") == nil)
}

@Test func homeShelvesAndGenres() throws {
    let tile = #"{"musicTwoRowItemRenderer":{"title":{"runs":[{"text":"Mix"}]},"navigationEndpoint":{"browseEndpoint":{"browseId":"VLRDmix","browseEndpointContextSupportedConfigs":{"browseEndpointContextMusicConfig":{"pageType":"MUSIC_PAGE_TYPE_PLAYLIST"}}}}}}"#
    let doc = try json(#"{"a":{"musicCarouselShelfRenderer":{"header":{"musicCarouselShelfBasicHeaderRenderer":{"title":{"runs":[{"text":"Mixed for you"}]},"moreContentButton":{"buttonRenderer":{"navigationEndpoint":{"browseEndpoint":{"browseId":"FEmusic_more","params":"abc"}}}}}},"contents":[\#(tile)]}}}"#)
    let shelves = YTMusicParser.shelves(doc)
    #expect(shelves.first?.title == "Mixed for you")
    #expect(shelves.first?.items.first?.kind == .playlist)
    #expect(shelves.first?.more == BrowseTarget(browseID: "FEmusic_more", params: "abc"))

    let genres = try json(#"{"g":{"gridRenderer":{"header":{"gridHeaderRenderer":{"title":{"runs":[{"text":"Moods"}]}}},"items":[{"musicNavigationButtonRenderer":{"buttonText":{"runs":[{"text":"Chill"}]},"clickCommand":{"browseEndpoint":{"browseId":"FEmusic_moods_and_genres_category","params":"p1"}}}}]}}}"#)
    let buttons = YTMusicParser.genres(genres)
    #expect(buttons.map(\.title) == ["Chill"])
    #expect(buttons.first?.group == "Moods")
    #expect(buttons.first?.target.params == "p1")
}

@Test func playlistContinuationTokenIsFound() {
    let newer = #"{"contents":[{"continuationItemRenderer":{"continuationEndpoint":{"continuationCommand":{"token":"NEW"}}}}]}"#
    let older = #"{"continuations":[{"nextContinuationData":{"continuation":"OLD"}}]}"#
    #expect(YTMusicParser.continuation(JSONWalk.parse(Data(newer.utf8))) == "NEW")
    #expect(YTMusicParser.continuation(JSONWalk.parse(Data(older.utf8))) == "OLD")
    #expect(YTMusicParser.continuation(JSONWalk.parse(Data("{}".utf8))) == nil)
}
