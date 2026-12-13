import Foundation
import Testing
@testable import ZYXCore

@Test func lrcParsesTimesAndRepeats() {
    let lines = LRC.parse("[ar:Someone]\n[00:12.50]first\n[00:05.00][01:00.00]chorus\nno time here")
    #expect(lines.map(\.time) == [5, 12.5, 60])
    #expect(lines.map(\.text) == ["chorus", "first", "chorus"])
}

@Test func currentLineFollowsPosition() {
    let lyrics = Lyrics(lines: LRC.parse("[00:01.00]a\n[00:05.00]b\n[00:09.00]c"), source: "test")
    #expect(lyrics.currentIndex(at: 0) == nil)
    #expect(lyrics.currentIndex(at: 5.2) == 1)
    #expect(lyrics.currentIndex(at: 100) == 2)
    #expect(Lyrics.plain("x\ny", source: "t").currentIndex(at: 3) == nil)
}

@Test func titleCleaning() {
    #expect(TitleCleaner.clean("Song (feat. Someone) [Official Video]") == "Song")
    #expect(TitleCleaner.split("Artist - Song (Official Music Video)")?.artist == "Artist")
    #expect(TitleCleaner.split("Artist - Song (Official Music Video)")?.song == "Song")
    #expect(TitleCleaner.split("Just a title") == nil)
}

private let backupJSON = """
{"v":1,
 "tracks":[["abcDEF12-_9","Song One","Artist A","Album X",185,"https://lh3/a"],["spotify:xyz","Bad","B",null,0,null]],
 "liked":[["abcDEF12-_9",1700000000000]],
 "playlists":[["p1","Road",0,1690000000000,1690000000000,null,null]],
 "items":[["p1","zzzzzzzzzzz",2,0],["p1","abcDEF12-_9",1,0],["p1","abcDEF12-_9",3,0]],
 "saved":[],
 "history":[["abcDEF12-_9",1700000100000,"","","",null,30],["abcDEF12-_9",1700000200000,"","","",null,30]]}
"""

@Test func backupParsesAndSkipsNonYouTubeRows() throws {
    let dump = try #require(BackupDump.parse(JSONWalk.parse(Data(backupJSON.utf8))))
    #expect(dump.tracks.map(\.id) == ["abcDEF12-_9"])
    #expect(dump.tracks.first?.duration == 185)
    #expect(dump.liked.first?.at == Date(timeIntervalSince1970: 1_700_000_000))
    #expect(dump.playlists.first?.songIDs == ["abcDEF12-_9", "zzzzzzzzzzz"])
    #expect(dump.history.count == 2)
}

@Test func mergeAddsOnceAndKeepsLocalFacts() throws {
    let dump = try #require(BackupDump.parse(JSONWalk.parse(Data(backupJSON.utf8))))
    var lib = Library()
    lib.setTitle("My own title", for: "abcDEF12-_9")
    let first = lib.merge(dump)
    #expect(first.liked == 1)
    #expect(first.playlists == 1)
    #expect(lib.song("abcDEF12-_9").title == "My own title")
    #expect(lib.song("abcDEF12-_9").artist == "Artist A")
    #expect(lib.song("abcDEF12-_9").playCount == 2)
    #expect(lib.song("abcDEF12-_9").lastPlayed == Date(timeIntervalSince1970: 1_700_000_200))
    #expect(lib.playlists.first?.name == "Road")
    let second = lib.merge(dump)
    #expect(second.liked == 0)
    #expect(second.playlists == 0)
    #expect(lib.playlists.count == 1)
}

@Test func rememberFillsOnlyMissingFacts() throws {
    var lib = Library()
    lib.setTitle("Kept", for: "a")
    lib.remember("a", title: "New", artist: "Art", duration: 100, thumb: URL(string: "https://lh3/x"))
    #expect(lib.song("a").title == "Kept")
    #expect(lib.song("a").artist == "Art")
    #expect(lib.song("a").thumb == "https://lh3/x")
}
