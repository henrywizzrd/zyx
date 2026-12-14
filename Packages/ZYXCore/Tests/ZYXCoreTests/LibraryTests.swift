import Foundation
import Testing
@testable import ZYXCore

private let t0 = Date(timeIntervalSince1970: 1_000_000)

@Test func likeTogglesAndListsNewestFirst() {
    var lib = Library()
    let likedA = lib.toggleLike("a", at: t0)
    let likedB = lib.toggleLike("b", at: t0.addingTimeInterval(10))
    #expect(likedA && likedB)
    #expect(lib.liked.map(\.id) == ["b", "a"])
    let stillLiked = lib.toggleLike("a")
    #expect(!stillLiked)
    #expect(lib.liked.map(\.id) == ["b"])
}

@Test func historyCountsPlaysAndOrdersByLastPlay() {
    var lib = Library()
    lib.notePlayed("a", at: t0)
    lib.notePlayed("b", at: t0.addingTimeInterval(5))
    lib.notePlayed("a", at: t0.addingTimeInterval(9))
    #expect(lib.history.map(\.id) == ["a", "b"])
    #expect(lib.song("a").playCount == 2)
}

@Test func historyIsTrimmedButKeptSongsSurvive() {
    var lib = Library()
    lib.toggleLike("old-liked", at: t0)
    lib.notePlayed("old-liked", at: t0)
    lib.notePlayed("old-plain", at: t0.addingTimeInterval(1))
    for i in 0..<Library.historyLimit {
        lib.notePlayed("s\(i)", at: t0.addingTimeInterval(Double(100 + i)))
    }
    #expect(lib.history.count == Library.historyLimit)
    #expect(lib.songs["old-plain"] == nil)
    #expect(lib.songs["old-liked"]?.isLiked == true)
    #expect(lib.songs["old-liked"]?.lastPlayed == nil)
}

@Test func titlesAndDurationsIgnoreBadValues() {
    var lib = Library()
    lib.setTitle("  Song  ", for: "a")
    lib.setTitle("   ", for: "a")
    lib.setDuration(.nan, for: "a")
    lib.setDuration(212, for: "a")
    #expect(lib.song("a").title == "Song")
    #expect(lib.song("a").duration == 212)
    #expect(lib.song("unknown").title == nil)
}

@Test func downloadsListAndRemoval() {
    var lib = Library()
    lib.setDownloaded("a", at: t0)
    lib.setDownloaded("b", at: t0.addingTimeInterval(1))
    #expect(lib.downloads.map(\.id) == ["b", "a"])
    lib.setDownloaded("b", at: nil)
    #expect(lib.downloads.map(\.id) == ["a"])
}

@Test func playlistsCreateAddRemoveRenameDelete() throws {
    var lib = Library()
    let id = lib.createPlaylist(named: "  ", at: t0)
    #expect(lib.playlist(id)?.name == "New playlist")
    let addedA = lib.add("a", to: id)
    let addedB = lib.add("b", to: id)
    let addedTwice = lib.add("a", to: id)
    #expect(addedA && addedB && !addedTwice)
    #expect(lib.playlist(id)?.songIDs == ["a", "b"])
    lib.renamePlaylist(id, to: "Road")
    lib.renamePlaylist(id, to: " ")
    #expect(lib.playlist(id)?.name == "Road")
    lib.remove("a", from: id)
    #expect(lib.playlist(id)?.songIDs == ["b"])
    let second = lib.createPlaylist(named: "Second", at: t0)
    #expect(lib.playlists.first?.id == second)
    lib.deletePlaylist(id)
    #expect(lib.playlist(id) == nil)
}

@Test func movingSongsInAPlaylist() {
    var lib = Library()
    let id = lib.createPlaylist(named: "P")
    for s in ["a", "b", "c", "d"] { lib.add(s, to: id) }
    lib.moveSong(in: id, from: [0], to: 3)          // a after c
    #expect(lib.playlist(id)?.songIDs == ["b", "c", "a", "d"])
    lib.moveSong(in: id, from: [3], to: 0)          // d to the top
    #expect(lib.playlist(id)?.songIDs == ["d", "b", "c", "a"])
}

@Test func survivesAJSONRoundTrip() throws {
    var lib = Library()
    lib.toggleLike("a", at: t0)
    let id = lib.createPlaylist(named: "P", at: t0)
    lib.add("a", to: id)
    let data = try JSONEncoder().encode(lib)
    #expect(try JSONDecoder().decode(Library.self, from: data) == lib)
}

@Test func playLogAndStats() {
    var cal = Calendar(identifier: .gregorian)
    cal.timeZone = TimeZone(identifier: "UTC")!
    let day = Date(timeIntervalSince1970: 1_700_000_000)   // 2023-11-14 22:13 UTC
    var lib = Library()
    lib.notePlayed("a", at: day)
    lib.notePlayed("b", at: day.addingTimeInterval(60))
    lib.notePlayed("a", at: day.addingTimeInterval(120))
    lib.notePlayed("c", at: day.addingTimeInterval(-86_400))
    #expect(lib.plays.count == 4)
    let stats = ListeningStats(plays: lib.plays, calendar: cal)
    #expect(stats.topSongs(on: day).first?.id == "a")
    #expect(stats.streak(today: day) == 2)
    #expect(stats.minutes(on: day, length: { $0 == "a" ? 120 : 60 }) == 5)
    #expect(stats.topSongs(limit: 1).first?.id == "a")
}

@Test func collectionSlots() {
    var lib = Library()
    #expect(lib.collection.count == Library.collectionCapacity)
    let first = lib.addToCollection("song:a")
    let placed = lib.addToCollection("song:b", at: 10)
    let again = lib.addToCollection("song:a")
    #expect(first && placed && !again)
    #expect(lib.collection[0] == "song:a")
    #expect(lib.collection[10] == "song:b")
    lib.removeFromCollection(at: 0)
    #expect(lib.collection[0] == nil)
}

@Test func playlistsMoveToAPlaceInTheList() {
    var lib = Library()
    let c = lib.createPlaylist(named: "C")
    let b = lib.createPlaylist(named: "B")
    let a = lib.createPlaylist(named: "A")   // newest first: A, B, C
    #expect(lib.playlists.map(\.name) == ["A", "B", "C"])
    lib.movePlaylist(a, to: 2)
    #expect(lib.playlists.map(\.name) == ["B", "C", "A"])
    lib.movePlaylist(c, to: 0)
    #expect(lib.playlists.map(\.name) == ["C", "B", "A"])
    lib.movePlaylist(b, to: 99)
    #expect(lib.playlists.map(\.name) == ["C", "A", "B"])
    lib.movePlaylist(UUID(), to: 0)
    #expect(lib.playlists.map(\.name) == ["C", "A", "B"])
}

@Test func playsAreLoggedInOrderWithoutRepeats() {
    var lib = Library()
    let t0 = Date(timeIntervalSince1970: 1_800_000_000)
    lib.notePlayed("a", at: t0)
    lib.notePlayed("b", at: t0)                           // same second, another song: kept
    lib.notePlayed("a", at: t0.addingTimeInterval(0.4))   // same song, same second: the same play
    lib.notePlayed("a", at: t0.addingTimeInterval(60))
    lib.notePlayed("c", at: t0.addingTimeInterval(-3600)) // older than the last one: sorted into place
    #expect(lib.plays.count == 4)
    #expect(lib.plays.first?.id == "c")
    #expect(lib.plays.last?.id == "a")
    #expect(Set(lib.plays.dropFirst().prefix(2).map(\.id)) == ["a", "b"])
    #expect(lib.plays.map(\.at) == lib.plays.map(\.at).sorted())
}

@Test func artistNumbersComeFromThePlayLog() {
    var lib = Library()
    let now = Date(timeIntervalSince1970: 1_800_000_000)
    lib.remember("s1", title: "One", artist: "Mono, Guest", duration: 200, thumb: nil)
    lib.remember("s2", title: "Two", artist: "Mono", duration: 100, thumb: nil)
    lib.remember("s3", title: "Three", artist: "Other", duration: 100, thumb: nil)
    lib.notePlayed("s1", at: now.addingTimeInterval(-40 * 86400))   // outside 30 days
    lib.notePlayed("s2", at: now.addingTimeInterval(-300))
    lib.notePlayed("s2", at: now.addingTimeInterval(-200))
    lib.notePlayed("s3", at: now.addingTimeInterval(-100))
    lib.notePlayed("nobody", at: now.addingTimeInterval(-50))       // no artist known: left out

    let month = lib.topArtists(days: 30, limit: 5, now: now)
    #expect(month.map(\.artist) == ["Mono", "Other"])
    #expect(month.first?.plays == 2)
    #expect(month.first?.seed == "s2")
    #expect(lib.topArtists(days: 365, limit: 5, now: now).first?.plays == 3)

    let mono = lib.listening(to: "mono")
    #expect(mono.plays == 3)
    #expect(mono.top == "s2")
    #expect(mono.topPlays == 2)
    #expect(mono.last == now.addingTimeInterval(-200))
    #expect(lib.listening(to: "Nobody Else").plays == 0)
}
