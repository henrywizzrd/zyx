import Foundation
import Testing
@testable import ZYXCore

@Test func readsLengthAndExpiryFromStreamAddress() throws {
    let url = try #require(URL(string: "https://rr1---sn-abc.googlevideo.com/videoplayback?expire=1765650000&itag=140&dur=270.465&mime=audio%2Fmp4"))
    #expect(StreamURL.duration(of: url) == 270.465)
    #expect(StreamURL.expiry(of: url) == Date(timeIntervalSince1970: 1_765_650_000))
}

@Test func missingOrBadValuesGiveNil() throws {
    let none = try #require(URL(string: "https://example.com/videoplayback?itag=140"))
    #expect(StreamURL.duration(of: none) == nil)
    #expect(StreamURL.expiry(of: none) == nil)
    let bad = try #require(URL(string: "https://example.com/v?dur=abc&expire=x"))
    #expect(StreamURL.duration(of: bad) == nil)
    #expect(StreamURL.expiry(of: bad) == nil)
    let zero = try #require(URL(string: "https://example.com/v?dur=0"))
    #expect(StreamURL.duration(of: zero) == nil)
}

@Test func readsFileSize() throws {
    let url = try #require(URL(string: "https://x.googlevideo.com/videoplayback?clen=4381337&dur=270.465"))
    #expect(StreamURL.contentLength(of: url) == 4_381_337)
    let none = try #require(URL(string: "https://x.googlevideo.com/videoplayback?clen=-3"))
    #expect(StreamURL.contentLength(of: none) == nil)
}
