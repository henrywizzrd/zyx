import UIKit

/// Covers by video ID: the downloaded copy first (works offline), then YouTube's thumbnails.
/// Kept in memory, shrunk to a size lists can draw cheaply.
actor ImageCache {
    static let shared = ImageCache()

    private let memory = NSCache<NSString, UIImage>()
    private var inFlight: [String: Task<UIImage?, Never>] = [:]

    init() {
        memory.countLimit = 300
    }

    func image(for id: String) async -> UIImage? {
        if let hit = memory.object(forKey: id as NSString) { return hit }
        if let running = inFlight[id] { return await running.value }
        let task = Task<UIImage?, Never> {
            let local = DownloadManager.coverURL(id)
            if let data = try? Data(contentsOf: local), let image = Self.prepare(data) { return image }
            for url in StreamResolver.artworkCandidates(id: id) {
                guard let result = try? await URLSession.shared.data(from: url),
                      (result.1 as? HTTPURLResponse)?.statusCode == 200,
                      let image = Self.prepare(result.0) else { continue }
                return image
            }
            return nil
        }
        inFlight[id] = task
        let image = await task.value
        inFlight[id] = nil
        if let image { memory.setObject(image, forKey: id as NSString) }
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
