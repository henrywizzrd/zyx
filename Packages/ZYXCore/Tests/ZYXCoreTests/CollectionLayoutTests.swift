import Foundation
import Testing
@testable import ZYXCore

@Test func layoutHas112Places() {
    #expect(CollectionLayout.places.count == 112)
    #expect(Library.collectionCapacity == 112)
}

@Test func everyPlaceIsFoundAtItsCentre() {
    for (i, p) in CollectionLayout.places.enumerated() {
        #expect(CollectionLayout.place(atX: p.cx, y: p.y + p.h / 2) == i)
    }
}

@Test func surfaceWraps() {
    let p = CollectionLayout.places[0]
    let hit = CollectionLayout.place(atX: p.cx + CollectionLayout.width, y: p.y + p.h / 2 - CollectionLayout.height)
    #expect(hit == 0)
}

@Test func momentFollowsTheDay() {
    var cal = Calendar(identifier: .gregorian)
    cal.timeZone = TimeZone(identifier: "UTC")!
    let at = { (h: Int) in cal.date(from: DateComponents(year: 2026, month: 12, day: 13, hour: h))! }
    #expect(Moments.now(job: "office", date: at(9), calendar: cal).key == "atWork")
    #expect(Moments.now(job: "uni", date: at(9), calendar: cal).key == "inClass")
    #expect(Moments.now(job: "", date: at(3), calendar: cal).key == "sleep")
}

@Test func swapMovesCards() {
    var lib = Library()
    lib.addToCollection("song:aaaaaaaaaaa", at: 3)
    lib.swapInCollection(3, 10)
    #expect(lib.collection[10] == "song:aaaaaaaaaaa")
    #expect(lib.collection[3] == nil)
}
