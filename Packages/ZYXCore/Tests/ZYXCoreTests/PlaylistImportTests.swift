import Foundation
import Testing
@testable import ZYXCore

private typealias PI = PlaylistImport

@Test func youTubeLinksAreRead() {
    #expect(PI.youTubeList("https://music.youtube.com/playlist?list=PLabcdefghij12") == PI.Ref(kind: .playlist, id: "PLabcdefghij12"))
    #expect(PI.youTubeList("https://www.youtube.com/watch?v=x&list=OLAK5uy_abcdefg") == PI.Ref(kind: .playlist, id: "OLAK5uy_abcdefg"))
    #expect(PI.youTubeList("https://music.youtube.com/browse/MPREb_Abc123") == PI.Ref(kind: .album, id: "MPREb_Abc123"))
    #expect(PI.youTubeList("https://music.youtube.com/watch?v=x&list=RDAMVMabcdefghij") == nil)   // a mix
    #expect(PI.youTubeList("https://open.spotify.com/playlist/37i9dQZF1DXcBWIGoYBM5M") == nil)
}

@Test func spotifyLinksAreRead() {
    #expect(PI.spotifyRef("https://open.spotify.com/playlist/37i9dQZF1DXcBWIGoYBM5M?si=1") == PI.Ref(kind: .playlist, id: "37i9dQZF1DXcBWIGoYBM5M"))
    #expect(PI.spotifyRef("https://open.spotify.com/intl-vi/album/4aawyAB9vmqN3uQ7FjRGTy") == PI.Ref(kind: .album, id: "4aawyAB9vmqN3uQ7FjRGTy"))
    #expect(PI.spotifyRef("spotify:playlist:37i9dQZF1DXcBWIGoYBM5M") == PI.Ref(kind: .playlist, id: "37i9dQZF1DXcBWIGoYBM5M"))
    #expect(PI.spotifyRef("https://spotify.link/abc") == nil)
    let escaped = #"<a href="https:\/\/open.spotify.com\/playlist\/37i9dQZF1DXcBWIGoYBM5M">"#
    #expect(PI.spotifyRef(inPage: escaped, finalURL: "https://spotify.app.link/x") == PI.Ref(kind: .playlist, id: "37i9dQZF1DXcBWIGoYBM5M"))
    #expect(PI.spotifyRef(inPage: "", finalURL: "https://open.spotify.com/album/4aawyAB9vmqN3uQ7FjRGTy") == PI.Ref(kind: .album, id: "4aawyAB9vmqN3uQ7FjRGTy"))
}

@Test func embedPageIsRead() throws {
    let html = #"""
    <html><script id="__NEXT_DATA__" type="application/json">{"props":{"pageProps":{"state":{"settings":{"session":{"accessToken":"TOK"}},
    "data":{"entity":{"name":"Chill Mix","coverArt":{"sources":[{"url":"https://i.scdn.co/image/abc"}]},
    "trackList":[{"title":"Song A","subtitle":"Artist 1, Artist 2","duration":201500},{"title":"","subtitle":"x"},
                 {"title":"Song B","subtitle":"Solo feat. Guest","duration":0}]}}}}}}</script></html>
    """#
    let raw = try #require(PI.embedData(html))
    let page = try #require(PI.embedPage(JSONWalk.parse(Data(raw.utf8)), ref: PI.Ref(kind: .playlist, id: "abc1234567")))
    #expect(page.list.name == "Chill Mix")
    #expect(page.token == "TOK")
    #expect(page.seen == 3)
    #expect(page.list.cover == "https://i.scdn.co/image/abc")
    #expect(page.list.tracks == [PI.Track(title: "Song A", artists: ["Artist 1", "Artist 2"], duration: 202),
                                 PI.Track(title: "Song B", artists: ["Solo", "Guest"], duration: 0)])
    #expect(page.list.total == 2)
    #expect(PI.splitArtists("A & B, C feat. D") == ["A", "B", "C", "D"])
}

@Test func apiAndPathfinderPagesAreRead() throws {
    let api = #"{"total":120,"next":"https://api.spotify.com/v1/x?offset=150","items":[{"track":{"name":"T1","type":"track","duration_ms":180000,"artists":[{"name":"A"}]}},{"track":{"name":"Ep","type":"episode"}}]}"#
    let page = PI.apiPage(JSONWalk.parse(Data(api.utf8)))
    #expect(page.tracks == [PI.Track(title: "T1", artists: ["A"], duration: 180)])
    #expect(page.total == 120)
    #expect(page.next?.hasSuffix("offset=150") == true)

    let pf = #"""
    {"data":{"playlistV2":{"content":{"totalCount":300,"items":[
      {"itemV2":{"data":{"__typename":"Track","name":"P1","uri":"spotify:track:1","trackDuration":{"totalMilliseconds":200400},"artists":{"items":[{"profile":{"name":"X"}}]}}}},
      {"itemV2":{"data":{"__typename":"Track","name":"Local","uri":"spotify:local:abc"}}},
      {"itemV2":{"data":{"__typename":"Episode","name":"Pod"}}}]}}}}
    """#
    let p = PI.pathfinderPage(JSONWalk.parse(Data(pf.utf8)), status: 200)
    #expect(p.tracks == [PI.Track(title: "P1", artists: ["X"], duration: 200)])
    #expect(p.itemCount == 3)
    #expect(p.total == 300)
    #expect(p.why == nil)
    let refused = PI.pathfinderPage(JSONWalk.parse(Data(#"{"errors":[{"message":"PersistedQueryNotFound"}]}"#.utf8)), status: 400)
    #expect(refused.why == "PersistedQueryNotFound")
    #expect(PI.pathfinderPage(nil, status: 429).why == "HTTP 429")

    let body = try #require(JSONWalk.parse(PI.pathfinderBody(.playlist, hash: "h", playlistID: "ID", offset: 50, limit: 50)))
    #expect(JSONWalk.dig(body, "variables", "uri") as? String == "spotify:playlist:ID")
    #expect(JSONWalk.dig(body, "variables", "enableWatchFeedEntrypoint") as? Bool == false)
    #expect(JSONWalk.dig(body, "extensions", "persistedQuery", "sha256Hash") as? String == "h")
}

@Test func webPlayerFactsAreRead() {
    let config = Data(#"{"clientId":"0123456789abcdef0123456789abcdef","clientVersion":"1.2.3.456.gabc"}"#.utf8).base64EncodedString()
    let html = #"<script id="appServerConfig" type="text/plain">\#(config)</script>"#
        + #"<script src="https://open.spotifycdn.com/cdn/build/web-player/vendor~web-player.aa.js"></script>"#
        + #"<script src="https://open.spotifycdn.com/cdn/build/web-player/other.bb.js"></script>"#
        + #"<script src="https://open.spotifycdn.com/cdn/build/web-player/web-player.0f1e2d.js"></script>"#
    let client = PI.webPlayerClient(html)
    #expect(client.id == "0123456789abcdef0123456789abcdef")
    #expect(client.version == "1.2.3.456.gabc")
    #expect(PI.webPlayerScripts(html).map { $0.components(separatedBy: "/").last! } == ["web-player.0f1e2d.js", "other.bb.js", "vendor~web-player.aa.js"])
    let hash = String(repeating: "ab", count: 32)
    #expect(PI.queryHash(#"x("fetchPlaylistContents","query","\#(hash)")"#, .contents) == hash)
    #expect(PI.queryHash(#"x("fetchPlaylist","query","\#(hash)")"#, .contents) == nil)
}

@Test func matchingPicksTheClosestVersion() {
    #expect(PI.normalized("Đừng Làm Trái Tim Anh Đau!") == "dung lam trai tim anh dau")
    #expect(PI.coreTitle("Yesterday - Remastered 2009") == "yesterday")
    #expect(PI.coreTitle("Song (feat. X) [Live]") == "song")

    let want = PI.Track(title: "Blinding Lights", artists: ["The Weeknd"], duration: 200)
    let original = MusicItem(kind: .song, id: "aaaaaaaaaaa", title: "Blinding Lights", artist: "The Weeknd", duration: 201)
    let remix = MusicItem(kind: .song, id: "bbbbbbbbbbb", title: "Blinding Lights (Remix)", artist: "The Weeknd", duration: 201)
    let other = MusicItem(kind: .song, id: "ccccccccccc", title: "Something Else", artist: "Someone", duration: 100)
    #expect(PI.score(want, title: original.title, artist: original.artist!, duration: original.duration) > 0.99)
    #expect(PI.bestMatch(want, in: [other, remix, original]) == original)
    #expect(PI.bestMatch(want, in: [other]) == nil)
    #expect(PI.searchQuery(PI.Track(title: "Song (feat. X)", artists: ["A", "B"], duration: 0)) == "Song A")
}

@Test func outcomeKeepsOrderRepeatsAndMissing() {
    let t = (0..<4).map { PI.Track(title: "T\($0)", artists: [], duration: 0) }
    let a = MusicItem(kind: .song, id: "aaaaaaaaaaa", title: "A")
    let b = MusicItem(kind: .song, id: "bbbbbbbbbbb", title: "B")
    let out = PI.outcome(tracks: t, matches: [a, nil, b, a])
    #expect(out.songIDs == ["aaaaaaaaaaa", "bbbbbbbbbbb", "aaaaaaaaaaa"])
    #expect(out.missing == [t[1]])
    #expect(out.repeats.count == 1)
    #expect(out.repeats.first?.from == t[3])
    #expect(out.repeats.first?.sameAs == "A")
}

@Test func importedPlaylistKeepsRepeats() {
    var lib = Library()
    let id = lib.createPlaylist(named: "Imported", songIDs: ["a", "b", "a"])
    #expect(lib.playlist(id)?.songIDs == ["a", "b", "a"])
    #expect(lib.playlists.first?.id == id)
}
