import Foundation

/// Stream addresses kept on disk between launches (Caches/stream-links.json), so a song played again starts without
/// asking YouTube. Addresses expire (YouTube puts the time in them, usually ~6 hours); expired ones are dropped
/// when read and when written. An address that no longer plays (the phone's network changed) is fetched again by
/// PlayerEngine.
enum LinkCache {
    private static let limit = 300
    private static let queue = DispatchQueue(label: "zyx.link-cache", qos: .utility)
    nonisolated(unsafe) private static var generation = 0  // touched on `queue` only

    private static var file: URL {
        FileManager.default.urls(for: .cachesDirectory, in: .userDomainMask)[0].appendingPathComponent("stream-links.json")
    }

    static func load() -> [String: StreamResolver.Resolved] {
        guard let data = try? Data(contentsOf: file),
              let all = try? JSONDecoder().decode([String: StreamResolver.Resolved].self, from: data)
        else { return [:] }
        let soon = Date().addingTimeInterval(600)
        return all.filter { ($0.value.expires ?? .distantPast) > soon }
    }

    /// Writes in the background; when several changes come quickly, only the last one is written.
    static func save(_ links: [String: StreamResolver.Resolved]) {
        queue.async {
            generation += 1
            let mine = generation
            queue.asyncAfter(deadline: .now() + 0.5) { write(links, if: mine) }
        }
    }

    /// Runs on `queue` only (generation is read and written there alone).
    private static func write(_ links: [String: StreamResolver.Resolved], if mine: Int) {
        guard mine == generation else { return }
        let now = Date()
        let kept = links
            .filter { ($0.value.expires ?? .distantPast) > now }
            .sorted { ($0.value.expires ?? .distantPast) > ($1.value.expires ?? .distantPast) }
            .prefix(limit)
        let dict = Dictionary(uniqueKeysWithValues: kept.map { ($0.key, $0.value) })
        guard let data = try? JSONEncoder().encode(dict) else { return }
        try? data.write(to: file, options: .atomic)
    }
}
