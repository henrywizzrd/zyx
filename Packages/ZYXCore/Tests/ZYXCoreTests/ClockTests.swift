import Testing
@testable import ZYXCore

@Test func clockFormatsMinutesAndHours() {
    #expect(Core.clock(7) == "0:07")
    #expect(Core.clock(185.9) == "3:05")
    #expect(Core.clock(3729) == "1:02:09")
}

@Test func clockHandlesBadValues() {
    #expect(Core.clock(0) == "0:00")
    #expect(Core.clock(-4) == "0:00")
    #expect(Core.clock(.nan) == "0:00")
    #expect(Core.clock(.infinity) == "0:00")
}
