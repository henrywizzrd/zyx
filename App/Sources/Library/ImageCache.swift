import UIKit
import ZYXCore

/// Pictures kept in memory and shrunk to a size lists draw cheaply.
/// A song's cover: the downloaded copy first (works offline), then its YouTube Music art, then YouTube's thumbnails.
actor ImageCache {
    static let shared = ImageCache()

    private let memory = NSCache<NSString, UIImage>()
    private var inFlight: [String: Task<UIImage?, Never>] = [:]

    init() {
        memory.countLimit = 400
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
        if let hit = memory.object(forKey: key as NSString) { return hit }
        if let running = inFlight[key] { return await running.value }
        let task = Task<UIImage?, Never> {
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
        if let image { memory.setObject(image, forKey: key as NSString) }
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
