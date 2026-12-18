import CoreImage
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

    /// Drops a song's cover from memory, so the next look reads the new one from disk (Edit song).
    nonisolated static func forget(song id: String) {
        memory.removeObject(forKey: ("song:" + id) as NSString)
        memory.removeObject(forKey: ("large:" + id) as NSString)
    }

    /// Cover for a song by video ID. `art` is its YouTube Music picture when known.
    func image(for id: String, art: URL?) async -> UIImage? {
        var candidates: [URL] = [DownloadManager.coverURL(id)]
        // a song imported from Files has only its own cover: YouTube knows nothing of it
        if !OfflineStore.isLocal(id) {
            if let art { candidates.append(ThumbURL.sized(art)) }
            candidates += StreamResolver.artworkCandidates(id: id)
        }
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
        if OfflineStore.isLocal(id) {
            candidates.append(DownloadManager.coverURL(id))
        } else {
            if let art { candidates.append(ThumbURL.sized(art, 1200)) }
            candidates += ["maxresdefault", "sddefault"].compactMap { URL(string: "https://i.ytimg.com/vi/\(id)/\($0).jpg") }
        }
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

    private static let sharpener = CIContext()

    /// Up to twice the size (Lanczos) with an unsharp mask. It makes edges crisper; it cannot bring back detail the
    /// uploaded picture never had.
    private static func sharpened(_ image: UIImage, toLongest target: CGFloat) -> UIImage? {
        guard let source = image.cgImage else { return nil }
        let longest = CGFloat(max(source.width, source.height))
        guard longest > 0 else { return nil }
        let scale = min(2, target / longest)
        var picture = CIImage(cgImage: source)
        if scale > 1.05 {
            picture = picture.applyingFilter("CILanczosScaleTransform", parameters: ["inputScale": scale, "inputAspectRatio": 1.0])
        }
        picture = picture.applyingFilter("CIUnsharpMask", parameters: ["inputRadius": 1.8, "inputIntensity": 0.6])
        guard let made = sharpener.createCGImage(picture, from: picture.extent.integral) else { return nil }
        return UIImage(cgImage: made)
    }

    /// Decoded and shrunk off the main thread so scrolling does not stall on it.
    private static func prepare(_ data: Data, longest limit: CGFloat = 640) -> UIImage? {
        guard let image = UIImage(data: data) else { return nil }
        let longest = max(image.size.width, image.size.height)
        guard longest > limit else {
            // a small picture meant for the full-screen player: drawn bigger with a sharper resampler and its edges
            // brought out, instead of being stretched soft on screen
            if limit > 640, longest < 1000, let better = sharpened(image, toLongest: limit) { return better }
            return image.preparingForDisplay() ?? image
        }
        let scale = limit / longest
        return image.preparingThumbnail(of: CGSize(width: image.size.width * scale, height: image.size.height * scale)) ?? image
    }
}
