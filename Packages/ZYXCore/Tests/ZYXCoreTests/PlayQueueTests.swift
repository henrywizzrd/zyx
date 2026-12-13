import Testing
@testable import ZYXCore

@Test func nextStartsAtTheFirstSongAndStopsAtTheEnd() {
    var q = PlayQueue(ids: ["a", "b", "c"])
    #expect(q.current == nil)
    #expect(q.hasNext)
    #expect(q.next() == "a")
    #expect(q.next() == "b")
    #expect(q.next() == "c")
    #expect(!q.hasNext)
    #expect(q.next() == nil)
    #expect(q.current == "c")
}

@Test func previousStopsAtTheFirstSong() {
    var q = PlayQueue(ids: ["a", "b"], index: 1)
    #expect(q.hasPrevious)
    #expect(q.previous() == "a")
    #expect(!q.hasPrevious)
    #expect(q.previous() == nil)
    #expect(q.current == "a")
}

@Test func selectAndAppend() {
    var q = PlayQueue()
    #expect(!q.hasNext)
    #expect(q.select(0) == nil)
    #expect(q.append("x") == 0)
    #expect(q.append("y") == 1)
    #expect(q.select(1) == "y")
    #expect(q.select(5) == nil)
    #expect(q.current == "y")
}

@Test func badStartIndexIsIgnored() {
    #expect(PlayQueue(ids: ["a"], index: 3).current == nil)
}
