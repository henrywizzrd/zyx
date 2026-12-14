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

    /// Any picture by address (album and artist tiles).
    func image(url: URL) async -> UIImage? {
        let sized = ThumbURL.sized(url)
        return await load(key: sized.absoluteString, candidates: [sized])
    }

    private func load(key: String, candidates: [URL]) async -> UIImage? {
        if let hit = Self.memory.object(forKey: key as NSString) { return hit }
        if let running = inFlight[key] { return await running.value }
        // Detached: reading and decoding run in parallel, off this actor. Before, the task ran on the actor, so a
        // screen of covers was decoded one picture at a time.
        let task = Task.detached(priority: .userInitiated) { () -> UIImage? in
            for url in candidates {
                if url.isFileURL {
                    if let data = try? Data(contentsOf: url), let image = Self.prepare(data) { return image }
                    continue
                }
                guard let result = try? await URLSession.shared.data(from: url),
                      (result.1 as? HTTPURLResponse)?.statusCode == 200,
                      let image = Self.prepare(result.0) else { continue }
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
    private static func prepare(_ data: Data) -> UIImage? {
        guard let image = UIImage(data: data) else { return nil }
        let longest = max(image.size.width, image.size.height)
        guard longest > 640 else { return image.preparingForDisplay() ?? image }
        let scale = 640 / longest
        return image.preparingThumbnail(of: CGSize(width: image.size.width * scale, height: image.size.height * scale)) ?? image
    }
}
