import Testing
@testable import ZYXCore

@Test func readsIDsFromCommonLinks() {
    let id = "abcDEF12-_9"
    let links = [
        id,
        "  \(id)\n",
        "https://www.youtube.com/watch?v=\(id)",
        "https://youtube.com/watch?v=\(id)&t=42s",
        "https://m.youtube.com/watch?feature=share&v=\(id)",
        "https://music.youtube.com/watch?v=\(id)&list=RDAMVM\(id)",
        "youtube.com/watch?v=\(id)",
        "https://youtu.be/\(id)?si=xyz",
        "https://www.youtube.com/shorts/\(id)",
        "https://www.youtube.com/embed/\(id)",
        "https://www.youtube.com/live/\(id)?feature=share",
    ]
    for link in links {
        #expect(YouTubeLink.videoID(from: link) == id, "\(link)")
    }
}

@Test func rejectsWhatIsNotAVideo() {
    let bad = [
        "",
        "hello",
        "abcDEF12-_",          // 10 characters
        "abcDEF12-_9x",        // 12 characters
        "abcDEF12-.9",         // "." is not allowed
        "https://example.com/watch?v=abcDEF12-_9",
        "https://notyoutube.com/watch?v=abcDEF12-_9",
        "https://www.youtube.com/playlist?list=PL123",
        "https://www.youtube.com/@channel",
    ]
    for text in bad {
        #expect(YouTubeLink.videoID(from: text) == nil, "\(text)")
    }
}
