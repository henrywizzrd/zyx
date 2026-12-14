import Foundation

/// My Collection's places, the same layout as the main app (src/data/collection.ts): a flat surface 1080 x 1170
/// points that wraps both ways, covered in cards of four widths packed in masonry columns. Fixed seed, so every
/// phone gets the same 112 places and a saved collection always fits.
public enum CollectionLayout {
    public struct Place: Equatable, Sendable {
        public let x: Double, y: Double, w: Double, h: Double
        public var cx: Double { x + w / 2 }
        public var cy: Double { (y + h / 2).truncatingRemainder(dividingBy: CollectionLayout.height) }
    }

    public static let unit = 30.0
    public static let width = 36 * unit   // 1080
    public static let height = 39 * unit  // 1170
    public static let gap = 7.0

    public static let places: [Place] = {
        var seed: Int64 = 11
        func rnd() -> Double {
            seed = (seed * 16807) % 2147483647
            return Double(seed) / 2147483647
        }
        let rows = 39.0
        var out: [Place] = []
        var colX = 0.0
        for cw in [6.0, 3, 4, 2, 6, 3, 2, 4, 6] {
            var blocks: [(split: Bool, h: Double)] = []
            var sum = 0.0
            while sum < rows - 1.2 {
                let split = cw >= 4 && rnd() < (cw == 6 ? 0.6 : 0.3)
                let h = split ? (cw / 2) * 1.3 : cw * 1.3
                blocks.append((split, h))
                sum += h
            }
            let k = rows / sum
            var y = rnd() * rows * unit
            for b in blocks {
                let h = b.h * k * unit
                let x = colX * unit
                let w = cw * unit
                let yy = y.truncatingRemainder(dividingBy: height)
                if b.split {
                    out.append(Place(x: x, y: yy, w: w / 2, h: h))
                    out.append(Place(x: x + w / 2, y: yy, w: w / 2, h: h))
                } else {
                    out.append(Place(x: x, y: yy, w: w, h: h))
                }
                y += h
            }
            colX += cw
        }
        return out
    }()

    /// The place under a point of the surface (any coordinates; they wrap).
    public static func place(atX x: Double, y: Double) -> Int? {
        let px = wrap(x, width), py = wrap(y, height)
        return places.firstIndex { p in
            guard px >= p.x, px < p.x + p.w else { return false }
            let dy = wrap(py - p.y, height)
            return dy < p.h
        }
    }

    public static func wrap(_ v: Double, _ size: Double) -> Double {
        let r = v.truncatingRemainder(dividingBy: size)
        return r < 0 ? r + size : r
    }
}

/// What fits this hour of this person's day (Home "For right now", from src/components/MomentsSection.tsx).
public enum Moments {
    public struct Slot: Equatable, Sendable {
        public let from: Double
        public let key: String
        public let title: String
        public let query: String
    }

    static let office: [Slot] = [
        Slot(from: 5, key: "wakeUp", title: "Waking up", query: "playlist nhạc buổi sáng nhẹ nhàng"),
        Slot(from: 6.5, key: "beforeWork", title: "Before work", query: "playlist nhạc trước giờ đi làm"),
        Slot(from: 8, key: "atWork", title: "At work", query: "playlist nhạc làm việc văn phòng tập trung"),
        Slot(from: 11.5, key: "lunch", title: "Lunch break", query: "playlist nhạc chill giờ nghỉ trưa"),
        Slot(from: 13.5, key: "afternoonWork", title: "Afternoon at work", query: "playlist lofi làm việc buổi chiều"),
        Slot(from: 17.5, key: "wayHome", title: "On the way home", query: "playlist nhạc tan làm đi đường"),
        Slot(from: 19, key: "evening", title: "Evening", query: "playlist nhạc thư giãn buổi tối"),
        Slot(from: 22.5, key: "sleep", title: "Winding down for bed", query: "playlist nhạc dễ ngủ"),
    ]
    static let student: [Slot] = [
        Slot(from: 5, key: "wakeUp", title: "Waking up", query: "playlist nhạc buổi sáng năng lượng"),
        Slot(from: 6.5, key: "beforeClass", title: "On the way to class", query: "playlist nhạc trên đường đi học"),
        Slot(from: 8, key: "inClass", title: "Study time", query: "playlist nhạc học bài tập trung"),
        Slot(from: 11.5, key: "lunch", title: "Lunch break", query: "playlist nhạc chill giờ nghỉ trưa"),
        Slot(from: 13.5, key: "study", title: "Afternoon study", query: "playlist lofi học bài"),
        Slot(from: 17, key: "workout", title: "Workout", query: "playlist nhạc tập thể dục sôi động"),
        Slot(from: 19, key: "homework", title: "Homework", query: "playlist nhạc làm bài tập buổi tối"),
        Slot(from: 22.5, key: "sleep", title: "Winding down for bed", query: "playlist nhạc dễ ngủ"),
    ]
    static let free: [Slot] = [
        Slot(from: 5, key: "wakeUp", title: "Waking up", query: "playlist nhạc buổi sáng nhẹ nhàng"),
        Slot(from: 8, key: "deepWork", title: "Deep work", query: "playlist nhạc tập trung không lời"),
        Slot(from: 11.5, key: "lunch", title: "Lunch break", query: "playlist nhạc chill giờ nghỉ trưa"),
        Slot(from: 13.5, key: "create", title: "Making things", query: "playlist nhạc sáng tạo cảm hứng"),
        Slot(from: 17.5, key: "workout", title: "Workout", query: "playlist nhạc tập gym sôi động"),
        Slot(from: 19, key: "evening", title: "Evening", query: "playlist nhạc thư giãn buổi tối"),
        Slot(from: 22.5, key: "sleep", title: "Winding down for bed", query: "playlist nhạc dễ ngủ"),
    ]

    /// `job` is the first-run answer (student, working, between, na) or an older one (school, uni, office, freelance).
    public static func now(job: String, date: Date = Date(), calendar: Calendar = .current) -> Slot {
        let day: [Slot] = (job == "school" || job == "uni" || job == "student") ? student : (job == "freelance" || job == "creative") ? free : office
        let parts = calendar.dateComponents([.hour, .minute], from: date)
        let h = Double(parts.hour ?? 0) + Double(parts.minute ?? 0) / 60
        var cur = day[day.count - 1]
        for s in day where h >= s.from { cur = s }
        return cur
    }
}

extension Library {
    /// The artists played most in the last `days` days (first name of the artist line), with their most played song.
    public func topArtists(days: Int = 30, limit: Int = 6, now: Date = Date()) -> [(artist: String, plays: Int, seed: String)] {
        let since = now.addingTimeInterval(-Double(days) * 86400)
        var counts: [String: Int] = [:]
        var songCounts: [String: [String: Int]] = [:]
        // each song's first artist is worked out once, not once per play (a favourite song has hundreds of plays)
        var names: [String: String?] = [:]
        let log = plays
        // the log is oldest first: skip straight to the first play of the period
        var low = 0, high = log.count
        while low < high {
            let mid = (low + high) / 2
            if log[mid].at < since { low = mid + 1 } else { high = mid }
        }
        for play in log[low...] {
            let name: String
            if let known = names[play.id] {
                guard let known else { continue }
                name = known
            } else {
                let first = Self.firstArtist(songs[play.id]?.artist)
                names[play.id] = first
                guard let first else { continue }
                name = first
            }
            counts[name, default: 0] += 1
            songCounts[name, default: [:]][play.id, default: 0] += 1
        }
        return counts.sorted { $0.value > $1.value || ($0.value == $1.value && $0.key < $1.key) }
            .prefix(limit)
            .compactMap { name, n in
                guard let seed = songCounts[name]?.max(by: { $0.value < $1.value })?.key else { return nil }
                return (name, n, seed)
            }
    }

    /// "A, B" → "A" (nil when there is no artist).
    static func firstArtist(_ line: String?) -> String? {
        guard let line, !line.isEmpty else { return nil }
        let name = (line.firstIndex(of: ",").map { String(line[..<$0]) } ?? line).trimmingCharacters(in: .whitespaces)
        return name.isEmpty ? nil : name
    }

    public struct ArtistListening: Equatable, Sendable {
        public let plays: Int
        public let top: String?
        public let topPlays: Int
        public let last: Date?
    }

    /// How much this phone played an artist (first name of each song's artist line), and its most played song.
    public func listening(to artist: String) -> ArtistListening {
        let key = artist.lowercased()
        var match: [String: Bool] = [:]
        var count = 0
        var bySong: [String: Int] = [:]
        var last: [String: Date] = [:]
        for play in plays {
            let same: Bool
            if let known = match[play.id] {
                same = known
            } else {
                same = Self.firstArtist(songs[play.id]?.artist)?.lowercased() == key
                match[play.id] = same
            }
            guard same else { continue }
            count += 1
            bySong[play.id, default: 0] += 1
            if (last[play.id] ?? .distantPast) < play.at { last[play.id] = play.at }
        }
        let top = bySong.max { $0.value != $1.value ? $0.value < $1.value : $0.key > $1.key }
        return ArtistListening(plays: count, top: top?.key, topPlays: top?.value ?? 0, last: top.flatMap { last[$0.key] })
    }

    /// Seconds listened this month, from the play log and each song's length.
    public func secondsThisMonth(now: Date = Date(), calendar: Calendar = .current) -> Double {
        guard let start = calendar.dateInterval(of: .month, for: now)?.start else { return 0 }
        return plays.filter { $0.at >= start }.reduce(0) { $0 + (song($1.id).duration ?? 180) }
    }
}

extension YTMusicParser {
    /// The "Up next" list of a radio (next endpoint with playlistId RDAMVM<id>).
    public static func radio(_ json: Any?) -> [MusicItem] {
        J.findAll("playlistPanelVideoRenderer", in: json).compactMap { r in
            guard let id = r["videoId"] as? String, YouTubeLink.isID(id), let title = J.text(r["title"]) else { return nil }
            let byline = J.text(r["longBylineText"]) ?? J.text(r["shortBylineText"]) ?? ""
            let artist = byline.components(separatedBy: " • ").first
            return MusicItem(kind: .song, id: id, title: title, subtitle: byline, artist: artist,
                             duration: J.text(r["lengthText"]).flatMap(seconds), thumbnail: J.bestThumbnail(r["thumbnail"]))
        }
    }
}
