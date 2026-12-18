import Foundation
import Observation

/// What Offline music has been playing, kept on this phone only (`offlinestats.json`): each song's plays, and the
/// last song with where it stopped, for Library's Continue card and Most played (18/12, Tyson).
/// A play counts once a song has played for 30 seconds in one go; playing it again from the start counts again.
@MainActor
@Observable
final class OfflineStats {
    static let shared = OfflineStats()

    nonisolated static let countAfter: Double = 30

    enum Period: String, CaseIterable, Identifiable {
        case week, month, all
        var id: String { rawValue }
        var label: String {
            switch self {
            case .week: "This week"
            case .month: "This month"
            case .all: "All time"
            }
        }
    }

    private struct Saved: Codable {
        var plays: [String: [Date]] = [:]
        var lastID: String?
        var lastPosition: Double = 0
        /// Seconds listened each day ("2026-12-18"), for My week. Optional so older files still load.
        var daily: [String: Double]?
    }

    /// Seconds listened each day, by "yyyy-MM-dd".
    @ObservationIgnored private(set) var daily: [String: Double] = [:]

    /// When each song was played, oldest first.
    private(set) var plays: [String: [Date]] = [:]
    /// The offline song played last. Changes only when another song comes on, so pages showing it do not redraw
    /// twice a second.
    private(set) var lastID: String?
    /// Where the last song was, in seconds. Not watched: it moves every half second.
    @ObservationIgnored private(set) var lastPosition: Double = 0

    @ObservationIgnored private var runID: String?
    @ObservationIgnored private var runSeconds: Double = 0
    @ObservationIgnored private var runCounted = false
    @ObservationIgnored private var previous: Double = 0
    @ObservationIgnored private var savedAt = Date.distantPast

    private static var fileURL: URL { LibraryStore.folder.appendingPathComponent("offlinestats.json") }

    private init() {
        if let data = try? Data(contentsOf: Self.fileURL), let saved = try? JSONDecoder().decode(Saved.self, from: data) {
            plays = saved.plays
            lastID = saved.lastID
            lastPosition = saved.lastPosition
            daily = saved.daily ?? [:]
        }
    }

    /// The player's clock, twice a second, while an offline song is on.
    func tick(id: String, position: Double, playing: Bool) {
        if id != runID || position + 5 < previous {
            // another song, or the same one again from the start
            runID = id
            runSeconds = 0
            runCounted = false
            previous = position
        }
        if id != lastID { lastID = id }
        let step = position - previous
        if playing, step > 0, step < 2 {
            runSeconds += step
            daily[Self.dayKey(Date()), default: 0] += step
        }
        previous = position
        lastPosition = position
        if !runCounted, runSeconds >= Self.countAfter {
            runCounted = true
            plays[id, default: []].append(Date())
            save()
            Log.add(.music, "offline: play counted (\(plays[id]?.count ?? 0) plays of this song)")
        } else if Date().timeIntervalSince(savedAt) > 15 {
            save()
        }
    }

    /// Plays of each song since the start of the period, most first; songs no longer on the phone are left out.
    func top(_ period: Period, limit: Int = 10) -> [(id: String, count: Int)] {
        let since = Self.start(of: period)
        let store = OfflineStore.shared
        return plays.compactMap { id, dates -> (id: String, count: Int)? in
            guard store.song(id) != nil else { return nil }
            let count = dates.filter { $0 >= since }.count
            return count > 0 ? (id, count) : nil
        }
        .sorted { $0.count != $1.count ? $0.count > $1.count : $0.id < $1.id }
        .prefix(limit)
        .map { $0 }
    }

    func count(_ id: String) -> Int { plays[id]?.count ?? 0 }

    nonisolated static func dayKey(_ date: Date) -> String {
        let c = Calendar.current.dateComponents([.year, .month, .day], from: date)
        return String(format: "%04d-%02d-%02d", c.year ?? 0, c.month ?? 0, c.day ?? 0)
    }

    /// Minutes listened on each of the last 7 days, oldest first.
    func lastSevenDays() -> [(day: Date, minutes: Int)] {
        let cal = Calendar.current
        let today = cal.startOfDay(for: Date())
        return (0..<7).reversed().compactMap { back in
            guard let day = cal.date(byAdding: .day, value: -back, to: today) else { return nil }
            return (day, Int(((daily[Self.dayKey(day)] ?? 0) / 60).rounded()))
        }
    }

    /// Minutes listened since the start of the period.
    func minutes(_ period: Period) -> Int {
        let since = Self.dayKey(Self.start(of: period))
        let total = daily.filter { $0.key >= since }.values.reduce(0, +)
        return Int((total / 60).rounded())
    }

    /// The last 7 days, the calendar month so far, or everything.
    static func start(of period: Period) -> Date {
        let cal = Calendar.current
        switch period {
        case .week: return cal.date(byAdding: .day, value: -6, to: cal.startOfDay(for: Date())) ?? Date()
        case .month: return cal.dateInterval(of: .month, for: Date())?.start ?? Date()
        case .all: return .distantPast
        }
    }

    private func save() {
        savedAt = Date()
        let snapshot = Saved(plays: plays, lastID: lastID, lastPosition: lastPosition, daily: daily)
        do {
            try FileManager.default.createDirectory(at: LibraryStore.folder, withIntermediateDirectories: true)
            try JSONEncoder().encode(snapshot).write(to: Self.fileURL, options: .atomic)
        } catch {
            Log.add(.error, "offline stats could not be saved: \(error)")
        }
    }
}

/// The heart in the player and menus: offline songs go to Offline music's own Liked Songs, others to Library's.
@MainActor
enum Likes {
    static func isLiked(_ id: String, in store: LibraryStore) -> Bool {
        OfflineStore.isLocal(id) ? OfflineStore.shared.isLiked(id) : store.song(id).isLiked
    }

    /// Only offline songs can be liked in the native app (18/12, Tyson: liking YouTube songs is gone).
    static func toggle(_ id: String, in store: LibraryStore) {
        guard OfflineStore.isLocal(id) else { return }
        OfflineStore.shared.toggleLike(id)
    }
}
