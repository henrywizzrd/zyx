import Foundation
import YouTubeKit

/// Turns a YouTube video ID into a playable audio URL.
/// First on the phone itself; if that fails and the server fallback is on, through YouTubeKit's remote server
/// (remote-production.youtubekit.dev, run by the library's author). The server sees the video ID and the phone's IP.
enum StreamResolver {
    struct Resolved {
        let url: URL
        let viaServer: Bool
        let title: String?
        let artwork: URL?
    }

    enum Failure: LocalizedError {
        case noAudio
        var errorDescription: String? { "No playable audio stream" }
    }

    static func resolve(id: String, allowServer: Bool) async throws -> Resolved {
        do {
            return try await attempt(id: id, methods: [.local], viaServer: false)
        } catch {
            guard allowServer, !Task.isCancelled else { throw error }
            return try await attempt(id: id, methods: [.remote], viaServer: true)
        }
    }

    private static func attempt(id: String, methods: [YouTube.ExtractionMethod], viaServer: Bool) async throws -> Resolved {
        let video = YouTube(videoID: id, methods: methods)
        let audio = try await video.streams.filterAudioOnly()
        guard let stream = audio.filter({ $0.fileExtension == .m4a }).highestAudioBitrateStream()
                ?? audio.filter({ $0.isNativelyPlayable }).highestAudioBitrateStream()
        else { throw Failure.noAudio }
        // Metadata always comes from the phone (the library ignores `methods` for it), so it may be missing.
        let meta = try? await video.metadata
        return Resolved(url: stream.url, viaServer: viaServer, title: meta?.title, artwork: meta?.thumbnail?.url)
    }

    /// Title only, for the list. Cheap enough to run for a handful of songs.
    static func title(id: String) async -> String? {
        try? await YouTube(videoID: id).metadata?.title
    }

    /// YouTube's own thumbnail address, used when metadata has none.
    static func fallbackArtwork(id: String) -> URL? {
        URL(string: "https://i.ytimg.com/vi/\(id)/hqdefault.jpg")
    }
}
