import Foundation
import Testing
@testable import ZYXCore

@Test func playerIDIsReadFromTheIframeAPI() {
    let escaped = #"var scriptUrl = 'https:\/\/www.youtube.com\/s\/player\/0004de42\/www-widgetapi.vflset\/www-widgetapi.js';"#
    #expect(YTPlayerLink.playerID(fromIframeAPI: escaped) == "0004de42")
    #expect(YTPlayerLink.playerID(fromIframeAPI: "https://www.youtube.com/s/player/a1b2c3d4/x.js") == "a1b2c3d4")
    #expect(YTPlayerLink.playerID(fromIframeAPI: "nothing here") == nil)
    #expect(YTPlayerLink.playerURL(id: "0004de42")?.absoluteString
            == "https://www.youtube.com/s/player/0004de42/player_ias.vflset/en_US/base.js")
}

@Test func signatureTimestampIsReadFromThePlayerCode() {
    #expect(YTPlayerLink.signatureTimestamp(fromPlayerJS: "a={b:1,signatureTimestamp:20432,c:2}") == 20432)
    #expect(YTPlayerLink.signatureTimestamp(fromPlayerJS: "x.sts : 19999;") == 19999)
    #expect(YTPlayerLink.signatureTimestamp(fromPlayerJS: "signatureTimestamp:12") == nil)
}

@Test func lastGoodClientGoesFirst() {
    #expect(YTPlayerLink.order(lastGood: nil).map(\.key) == ["tv", "music", "vision"])
    #expect(YTPlayerLink.order(lastGood: "music").map(\.key) == ["music", "tv", "vision"])
    #expect(YTPlayerLink.order(lastGood: "gone").map(\.key) == ["tv", "music", "vision"])
}

@Test func requestBodyCarriesTheClientAndTheTimestamp() throws {
    let music = YTPlayerLink.clients[1]
    let data = YTPlayerLink.requestBody(videoID: "abcdefghijk", client: music, signatureTimestamp: 20432, visitorData: "VIS")
    let body = try #require(JSONWalk.parse(data))
    #expect(JSONWalk.dig(body, "videoId") as? String == "abcdefghijk")
    #expect(JSONWalk.dig(body, "context", "client", "clientName") as? String == "WEB_REMIX")
    #expect(JSONWalk.dig(body, "context", "client", "clientVersion") as? String == "1.20250219.01.00")
    #expect(JSONWalk.dig(body, "context", "client", "visitorData") as? String == "VIS")
    #expect(JSONWalk.dig(body, "playbackContext", "contentPlaybackContext", "signatureTimestamp") as? Int == 20432)
    #expect(YTPlayerLink.requestURL(client: music)?.host == "music.youtube.com")
    let headers = YTPlayerLink.requestHeaders(client: music, visitorData: "VIS")
    #expect(headers["X-Youtube-Client-Name"] == "67")
    #expect(headers["X-Goog-Visitor-Id"] == "VIS")
    #expect(YTPlayerLink.requestHeaders(client: music, visitorData: nil)["X-Goog-Visitor-Id"] == nil)

    let tv = YTPlayerLink.clients[0]
    let tvBody = try #require(JSONWalk.parse(YTPlayerLink.requestBody(videoID: "abcdefghijk", client: tv, signatureTimestamp: nil, visitorData: nil)))
    #expect(JSONWalk.dig(tvBody, "context", "client", "deviceMake") as? String == "Samsung")
    #expect(JSONWalk.dig(tvBody, "playbackContext", "contentPlaybackContext", "signatureTimestamp") == nil)
}

private let sampleAnswer = #"""
{
  "responseContext": {"visitorData": "Cgt2aXNpdG9y"},
  "playabilityStatus": {"status": "OK"},
  "videoDetails": {"videoId": "abcdefghijk"},
  "streamingData": {
    "formats": [
      {"itag": 18, "mimeType": "video/mp4; codecs=\"avc1.42001E, mp4a.40.2\"", "bitrate": 500000,
       "signatureCipher": "s=AB%3DCD&sp=sig&url=https%3A%2F%2Frr1.googlevideo.com%2Fvideoplayback%3Fexpire%3D1800000000%26n%3DOLDN%26dur%3D200.5%26mime%3Dvideo%252Fmp4"}
    ],
    "adaptiveFormats": [
      {"itag": 137, "mimeType": "video/mp4; codecs=\"avc1.640028\"", "bitrate": 4000000, "url": "https://rr1.googlevideo.com/videoplayback?n=V"},
      {"itag": 251, "mimeType": "audio/webm; codecs=\"opus\"", "bitrate": 140000, "url": "https://rr1.googlevideo.com/videoplayback?n=W"},
      {"itag": 139, "mimeType": "audio/mp4; codecs=\"mp4a.40.5\"", "bitrate": 50000, "url": "https://rr1.googlevideo.com/videoplayback?itag=139&n=LOW"},
      {"itag": 140, "mimeType": "audio/mp4; codecs=\"mp4a.40.2\"", "bitrate": 130000, "url": "https://rr1.googlevideo.com/videoplayback?itag=140&n=OLDN&sig=DONE"},
      {"itag": 140, "mimeType": "audio/mp4; codecs=\"mp4a.40.2\"", "bitrate": 131000, "url": "https://rr1.googlevideo.com/videoplayback?itag=140&n=DUB",
       "audioTrack": {"displayName": "German", "id": "de.3", "audioIsDefault": false}},
      {"itag": 141, "mimeType": "audio/mp4; codecs=\"mp4a.40.2\"", "bitrate": 256000, "url": "https://x/y", "drmFamilies": ["WIDEVINE"]}
    ]
  }
}
"""#

@Test func answerIsParsedAndTheRightFormatsAreChosen() throws {
    let answer = try #require(YTPlayerLink.parse(Data(sampleAnswer.utf8)))
    #expect(answer.isPlayable)
    #expect(!answer.isGone)
    #expect(!answer.hasPrerollAds)
    #expect(answer.videoID == "abcdefghijk")
    #expect(answer.visitorData == "Cgt2aXNpdG9y")
    #expect(answer.formats.count == 6)   // the DRM one is dropped

    let picks = YTPlayerLink.candidates(answer.formats)
    #expect(picks.map(\.itag) == [140, 18])           // original AAC first, then the muxed MP4; no video-only, no Opus, no dub
    #expect(picks[0].bitrate == 130000)
    #expect(picks[0].cipher == nil)
    #expect(picks[0].n == "OLDN")
    #expect(picks[1].cipher == "AB=CD")
    #expect(picks[1].signatureName == "sig")
    #expect(picks[1].n == "OLDN")
}

@Test func finalAddressGetsTheSignatureAndTheNewN() throws {
    let answer = try #require(YTPlayerLink.parse(Data(sampleAnswer.utf8)))
    let picks = YTPlayerLink.candidates(answer.formats)

    // plain address: only n changes, everything else stays as it was
    let plain = try #require(YTPlayerLink.finalURL(picks[0], signature: nil, n: "NEW-n_1"))
    #expect(plain.absoluteString == "https://rr1.googlevideo.com/videoplayback?itag=140&n=NEW-n_1&sig=DONE")
    #expect(YTPlayerLink.finalURL(picks[0], signature: nil, n: nil) == nil)

    // ciphered address: the solved signature goes under `sp`, n is replaced, encoded values stay encoded
    let solved = try #require(YTPlayerLink.finalURL(picks[1], signature: "SIG=1", n: "NEWN"))
    let text = solved.absoluteString
    #expect(text.contains("n=NEWN"))
    #expect(!text.contains("OLDN"))
    #expect(text.contains("sig=SIG%3D1"))
    #expect(text.contains("mime=video%2Fmp4"))
    #expect(StreamURL.duration(of: solved) == 200.5)
    #expect(StreamURL.expiry(of: solved) == Date(timeIntervalSince1970: 1_800_000_000))
    #expect(YTPlayerLink.finalURL(picks[1], signature: nil, n: "NEWN") == nil)
}

@Test func unplayableAnswersAreTold() throws {
    let gone = try #require(YTPlayerLink.parse(Data(#"{"playabilityStatus":{"status":"ERROR","reason":"This video is private"}}"#.utf8)))
    #expect(!gone.isPlayable)
    #expect(gone.isGone)
    #expect(gone.formats.isEmpty)

    let bot = try #require(YTPlayerLink.parse(Data(#"{"playabilityStatus":{"status":"LOGIN_REQUIRED","reason":"Sign in to confirm you're not a bot"}}"#.utf8)))
    #expect(!bot.isPlayable)
    #expect(!bot.isGone)

    let ads = try #require(YTPlayerLink.parse(Data(#"""
    {"playabilityStatus":{"status":"OK"},
     "adPlacements":[{"adPlacementRenderer":{"config":{"adPlacementConfig":{"kind":"AD_PLACEMENT_KIND_START"}}}}]}
    """#.utf8)))
    #expect(ads.hasPrerollAds)
    let slots = try #require(YTPlayerLink.parse(Data(#"""
    {"playabilityStatus":{"status":"OK"},
     "adSlots":[{"adSlotRenderer":{"adSlotMetadata":{"triggerEvent":"SLOT_TRIGGER_EVENT_BEFORE_CONTENT"}}}]}
    """#.utf8)))
    #expect(slots.hasPrerollAds)
    #expect(YTPlayerLink.parse(Data("not json".utf8)) == nil)
}

@Test func longStreamsAndSlowStartsTakeTheOneFileMP4First() {
    func format(_ itag: Int, _ mime: String, _ bitrate: Int, dur: String) -> YTPlayerLink.Format {
        YTPlayerLink.Format(itag: itag, mimeType: mime, bitrate: bitrate,
                            url: "https://rr1.googlevideo.com/videoplayback?itag=\(itag)&dur=\(dur)&n=abc",
                            cipher: nil, signatureName: "signature", isOriginalAudio: true)
    }
    let short = [format(140, "audio/mp4; codecs=\"mp4a.40.2\"", 130_000, dur: "251.3"),
                 format(18, "video/mp4; codecs=\"avc1.42001E, mp4a.40.2\"", 500_000, dur: "251.3")]
    #expect(YTPlayerLink.candidates(short).map(\.itag) == [140, 18])
    #expect(YTPlayerLink.candidates(short, muxedFirst: true).map(\.itag) == [18, 140])
    let long = [format(140, "audio/mp4; codecs=\"mp4a.40.2\"", 130_000, dur: "4359.0"),
                format(18, "video/mp4; codecs=\"avc1.42001E, mp4a.40.2\"", 500_000, dur: "4359.0")]
    #expect(YTPlayerLink.candidates(long).map(\.itag) == [18, 140])
    #expect(long[0].seconds == 4359)
    // a long song takes the one-file MP4 or nothing: a client that lists only separate streams gives nothing
    #expect(YTPlayerLink.isLong(long))
    #expect(!YTPlayerLink.isLong(short))
    #expect(YTPlayerLink.oneFile(long).map(\.itag) == [18])
    #expect(YTPlayerLink.oneFile([long[0]]).isEmpty)
}
