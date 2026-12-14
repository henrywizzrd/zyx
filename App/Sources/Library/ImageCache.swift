import UIKit
import ZYXCore

/// Pictures kept in memory and shrunk to a size lists draw cheaply.
/// A song's cover: the downloaded copy first (works offline), then its YouTube Music art, then YouTube's thumbnails.
actor ImageCache {
    static let shared = ImageCache()

    /// NSCache is safe from any thread, so a view can look here without waiting for the actor (`peek`).
    /// Limited by decoded size (120 MB), not only by count: 400 pictures of 640 pt could have held over 600 MB.
    private static let memory: NSCache<NSString, UIImage> = {
        let cache = NSCache<NSString, UIImage>()
        cache.countLimit = 600
        cache.totalCostLimit = 120 * 1024 * 1024
        return cache
    }()

    private var inFlight: [String: Task<UIImage?, Never>] = [:]

    /// Downloaded pictures are kept on disk by the system's URL cache (YouTube's picture servers allow it), so covers
    /// are not downloaded again on every launch. Called once at launch.
    nonisolated static func useDiskCache() {
        URLCache.shared = URLCache(memoryCapacity: 16 * 1024 * 1024, diskCapacity: 300 * 1024 * 1024)
    }

    /// A cover already in memory, without waiting: lets a row show its picture in its first frame instead of a
    /// grey square for a frame or two while scrolling back.
    nonisolated static func peek(song id: String) -> UIImage? {
        memory.object(forKey: ("song:" + id) as NSString)
    }

    /// Cover for a song by video ID. `art` is its YouTube Music picture when known.
    func image(for id: String, art: URL?) async -> UIImage? {
        var candidates: [URL] = [DownloadManager.coverURL(id)]
        if let art { candidates.append(ThumbURL.sized(art)) }
        candidates += StreamResolver.artworkCandidates(id: id)
        return await load(key: "song:" + id, candidates: candidates)
    }

    /// A big cover already in memory (see `largeImage`).
    nonisolated static func peek(large id: String) -> UIImage? {
        memory.object(forKey: ("large:" + id) as NSString)
    }

    /// The cover at the size the full-screen player draws it (up to 1400 px on its long side; lists use 544). The
    /// one-hand player's cover is about 1040 × 1270 px on screen, so the list picture looked blocky there.
    func largeImage(for id: String, art: URL?) async -> UIImage? {
        var candidates: [URL] = []
        if let art { candidates.append(ThumbURL.sized(art, 1200)) }
        candidates += ["maxresdefault", "sddefault"].compactMap { URL(string: "https://i.ytimg.com/vi/\(id)/\($0).jpg") }
        return await load(key: "large:" + id, candidates: candidates, longest: 1400)
    }

    /// Any picture by address (album and artist tiles).
    func image(url: URL) async -> UIImage? {
        let sized = ThumbURL.sized(url)
        return await load(key: sized.absoluteString, candidates: [sized])
    }

    private func load(key: String, candidates: [URL], longest: CGFloat = 640) async -> UIImage? {
        if let hit = Self.memory.object(forKey: key as NSString) { return hit }
        if let running = inFlight[key] { return await running.value }
        // Detached: reading and decoding run in parallel, off this actor. Before, the task ran on the actor, so a
        // screen of covers was decoded one picture at a time.
        let task = Task.detached(priority: .userInitiated) { () -> UIImage? in
            for url in candidates {
                if url.isFileURL {
                    if let data = try? Data(contentsOf: url), let image = Self.prepare(data, longest: longest) { return image }
                    continue
                }
                guard let result = try? await URLSession.shared.data(from: url),
                      (result.1 as? HTTPURLResponse)?.statusCode == 200,
                      let image = Self.prepare(result.0, longest: longest) else { continue }
                return image
            }
            return nil
        }
        inFlight[key] = task
        let image = await task.value
        inFlight[key] = nil
        if let image {
            let cost = Int(image.size.width * image.scale * image.size.height * image.scale * 4)
            Self.memory.setObject(image, forKey: key as NSString, cost: cost)
        }
        return image
    }

    /// Decoded and shrunk off the main thread so scrolling does not stall on it.
    private static func prepare(_ data: Data, longest limit: CGFloat = 640) -> UIImage? {
        guard let image = UIImage(data: data) else { return nil }
        let longest = max(image.size.width, image.size.height)
        guard longest > limit else { return image.preparingForDisplay() ?? image }
        let scale = limit / longest
        return image.preparingThumbnail(of: CGSize(width: image.size.width * scale, height: image.size.height * scale)) ?? image
    }
}
