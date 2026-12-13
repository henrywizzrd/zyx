import Foundation

public struct LyricLine: Equatable, Sendable {
    public let time: Double?   // seconds; nil for plain lyrics
    public let text: String

    public init(time: Double?, text: String) {
        self.time = time
        self.text = text
    }
}

public struct Lyrics: Equatable, Sendable {
    public let lines: [LyricLine]
    public let source: String

    public var isSynced: Bool { lines.contains { $0.time != nil } }

    public init(lines: [LyricLine], source: String) {
        self.lines = lines
        self.source = source
    }

    public static func plain(_ text: String, source: String) -> Lyrics {
        Lyrics(lines: text.components(separatedBy: .newlines).map { LyricLine(time: nil, text: $0.trimmingCharacters(in: .whitespaces)) },
               source: source)
    }

    /// The line playing at `position` (the last line whose time has passed), for synced lyrics.
    public func currentIndex(at position: Double) -> Int? {
        guard isSynced else { return nil }
        return lines.lastIndex { ($0.time ?? .infinity) <= position + 0.15 }
    }
}

public enum LRC {
    /// Parses "[01:23.45] text" lines; a line may carry several times. Sorted by time.
    public static func parse(_ text: String) -> [LyricLine] {
        var out: [LyricLine] = []
        for raw in text.components(separatedBy: .newlines) {
            var rest = Substring(raw.trimmingCharacters(in: .whitespaces))
            var times: [Double] = []
            while rest.hasPrefix("["), let close = rest.firstIndex(of: "]") {
                let tag = rest[rest.index(after: rest.startIndex)..<close]
                guard let t = time(tag) else { break }
                times.append(t)
                rest = rest[rest.index(after: close)...]
            }
            let line = rest.trimmingCharacters(in: .whitespaces)
            for t in times { out.append(LyricLine(time: t, text: line)) }
        }
        return out.sorted { ($0.time ?? 0) < ($1.time ?? 0) }
    }

    /// "01:23.45" → 83.45
    static func time(_ tag: Substring) -> Double? {
        let parts = tag.split(separator: ":")
        guard parts.count == 2, let m = Double(parts[0]), let s = Double(parts[1]), m >= 0, s >= 0, s < 60 else { return nil }
        return m * 60 + s
    }
}

public enum TitleCleaner {
    /// Drops "(feat. …)", "(Official Video)", "[Remastered]"… so lyric lookups match the song.
    public static func clean(_ title: String) -> String {
        let pattern = #"\s*[\(\[][^\)\]]*(feat|ft\.|with|remaster|official|video|audio|lyric|live|version|remix|mv)[^\)\]]*[\)\]]"#
        let cleaned = title.replacingOccurrences(of: pattern, with: "", options: [.regularExpression, .caseInsensitive])
        return cleaned.trimmingCharacters(in: .whitespaces)
    }

    /// "Artist - Song (Official Video)" (a music video title) → ("Artist", "Song").
    public static func split(_ title: String) -> (artist: String, song: String)? {
        for separator in [" - ", " – ", " — "] {
            let parts = title.components(separatedBy: separator)
            if parts.count >= 2 {
                return (parts[0].trimmingCharacters(in: .whitespaces), clean(parts.dropFirst().joined(separator: separator)))
            }
        }
        return nil
    }
}
