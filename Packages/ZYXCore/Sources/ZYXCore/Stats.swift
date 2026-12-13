import Foundation

/// Listening numbers worked out from the play log (Museum calendar, today's board, Stats).
public struct ListeningStats: Sendable {
    public let calendar: Calendar
    private let byDay: [Date: [Play]]

    public init(plays: [Play], calendar: Calendar = .current) {
        self.calendar = calendar
        byDay = Dictionary(grouping: plays) { calendar.startOfDay(for: $0.at) }
    }

    public func plays(on day: Date) -> [Play] { byDay[calendar.startOfDay(for: day)] ?? [] }

    /// Songs of a day, most played first (ties: played last first).
    public func topSongs(on day: Date) -> [(id: String, count: Int)] {
        let plays = plays(on: day)
        let counts = Dictionary(grouping: plays, by: \.id).mapValues(\.count)
        let last = Dictionary(plays.map { ($0.id, $0.at) }, uniquingKeysWith: max)
        return counts.map { (id: $0.key, count: $0.value) }
            .sorted { $0.count != $1.count ? $0.count > $1.count : (last[$0.id] ?? .distantPast) > (last[$1.id] ?? .distantPast) }
    }

    /// Minutes listened on a day, from each song's length (a play counts as the whole song).
    public func minutes(on day: Date, length: (String) -> Double?) -> Int {
        Int((plays(on: day).reduce(0) { $0 + (length($1.id) ?? 180) } / 60).rounded())
    }

    /// Days in a row with at least one play, ending today (or yesterday, if nothing yet today).
    public func streak(today: Date = Date()) -> Int {
        var day = calendar.startOfDay(for: today)
        if byDay[day] == nil, let yesterday = calendar.date(byAdding: .day, value: -1, to: day) { day = yesterday }
        var count = 0
        while byDay[day] != nil {
            count += 1
            guard let previous = calendar.date(byAdding: .day, value: -1, to: day) else { break }
            day = previous
        }
        return count
    }

    /// Most played songs over all time in the log.
    public func topSongs(limit: Int) -> [(id: String, count: Int)] {
        let counts = Dictionary(grouping: byDay.values.flatMap { $0 }, by: \.id).mapValues(\.count)
        return Array(counts.map { (id: $0.key, count: $0.value) }.sorted { $0.count > $1.count }.prefix(limit))
    }
}
