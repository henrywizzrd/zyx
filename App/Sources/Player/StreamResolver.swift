import Foundation
import YouTubeKit
import ZYXCore

/// Turns a YouTube video ID into a playable audio URL.
/// First on the phone itself; if that fails and the server fallback is on, through YouTubeKit's remote server
/// (remote-production.youtubekit.dev, run by the library's author). The server sees the video ID and the phone's IP.
enum StreamResolver {
    struct Resolved: Codable {
        let url: URL
        let viaServer: Bool
        /// Real length from the stream address; nil if YouTube left it out.
        let duration: Double?
        let expires: Date?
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
        let audio = try await YouTube(videoID: id, methods: methods).streams.filterAudioOnly()
        guard let stream = audio.filter({ $0.fileExtension == .m4a }).highestAudioBitrateStream()
                ?? audio.filter({ $0.isNativelyPlayable }).highestAudioBitrateStream()
        else { throw Failure.noAudio }
        return Resolved(
            url: stream.url,
            viaServer: viaServer,
            duration: StreamURL.duration(of: stream.url),
            expires: StreamURL.expiry(of: stream.url)
        )
    }

    /// Title only, for the list. Runs apart from playback so it never delays the sound.
    static func title(id: String) async -> String? {
        try? await YouTube(videoID: id).metadata?.title
    }

    /// YouTube's own thumbnails, best first. hq720 is 16:9 without black bars but not every video has it.
    static func artworkCandidates(id: String) -> [URL] {
        ["hq720", "mqdefault"].compactMap { URL(string: "https://i.ytimg.com/vi/\(id)/\($0).jpg") }
    }
}
