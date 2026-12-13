import Foundation

/// The list of songs to play (by YouTube video ID) and which one is current.
public struct PlayQueue: Equatable, Sendable {
    public private(set) var ids: [String]
    public private(set) var index: Int?

    public init(ids: [String] = [], index: Int? = nil) {
        self.ids = ids
        self.index = index.flatMap { ids.indices.contains($0) ? $0 : nil }
    }

    public var current: String? { index.map { ids[$0] } }
    public var hasNext: Bool { index.map { $0 + 1 < ids.count } ?? !ids.isEmpty }
    public var hasPrevious: Bool { (index ?? 0) > 0 }

    /// Plays a new list (a playlist, Liked songs…) starting at `start`. Returns the song to play.
    @discardableResult
    public mutating func replace(with ids: [String], start: Int = 0) -> String? {
        self.ids = ids
        index = nil
        return select(start)
    }

    /// Puts a song right after the current one ("Play next"). Returns its position.
    @discardableResult
    public mutating func insertNext(_ id: String) -> Int {
        let position = index.map { $0 + 1 } ?? ids.count
        ids.insert(id, at: position)
        return position
    }

    /// Adds a song at the end. Returns its position.
    @discardableResult
    public mutating func append(_ id: String) -> Int {
        ids.append(id)
        return ids.count - 1
    }

    /// Makes the song at `position` current and returns its ID, or nil if there is no such position.
    @discardableResult
    public mutating func select(_ position: Int) -> String? {
        guard ids.indices.contains(position) else { return nil }
        index = position
        return ids[position]
    }

    /// Moves to the next song. With nothing current yet, starts at the first one.
    public mutating func next() -> String? {
        select(index.map { $0 + 1 } ?? 0)
    }

    /// Shuffles the songs after the current one (the current song keeps playing).
    public mutating func shuffleUpcoming<G: RandomNumberGenerator>(using generator: inout G) {
        let start = (index ?? -1) + 1
        guard start < ids.count - 1 else { return }
        ids[start...].shuffle(using: &generator)
    }

    public mutating func shuffleUpcoming() {
        var g = SystemRandomNumberGenerator()
        shuffleUpcoming(using: &g)
    }

    public mutating func previous() -> String? {
        guard let i = index, i > 0 else { return nil }
        return select(i - 1)
    }
}

extension Core {
    /// Pressing "previous" after this many seconds restarts the song instead of going back one song.
    public static let restartThreshold: Double = 3
}
