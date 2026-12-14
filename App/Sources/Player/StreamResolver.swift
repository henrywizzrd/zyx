import Foundation
import Observation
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
        /// Got through FastLink (nil in links saved before it existed).
        var fast: Bool? = nil
    }

    enum Failure: LocalizedError {
        case noAudio
        var errorDescription: String? { "No playable audio stream" }
    }

    /// Settings > Test tools > Fast links (on unless turned off): FastLink first, YouTubeKit if it fails.
    static let fastKey = "fastLinks"
    static var fastEnabled: Bool { UserDefaults.standard.object(forKey: fastKey) as? Bool ?? true }

    static func resolve(id: String, allowServer: Bool) async throws -> Resolved {
        let started = Date()
        var fastNote = ""
        if fastEnabled, !distrusted.contains(id) {
            do {
                let (resolved, trace) = try await FastLink.shared.resolve(id: id)
                await LinkLog.shared.record("Fast: \(trace.text)")
                Log.add(.music, "\(id): fast link · \(trace.text)")
                return resolved
            } catch {
                if Task.isCancelled { throw error }
                fastNote = " (fast path: \(error.localizedDescription))"
                Log.add(.error, "\(id): fast link failed after \(Self.ms(since: started)) ms: \(error.localizedDescription)")
            }
        }
        do {
            let resolved = try await attempt(id: id, methods: [.local], viaServer: false)
            await LinkLog.shared.record("YouTubeKit: \(Self.ms(since: started)) ms\(fastNote)")
            Log.add(.music, "\(id): YouTubeKit link in \(Self.ms(since: started)) ms (from the start, fast path included)")
            return resolved
        } catch {
            Log.add(.error, "\(id): YouTubeKit local failed after \(Self.ms(since: started)) ms: \(error) · server fallback \(allowServer)")
            guard allowServer, !Task.isCancelled else { throw error }
            let resolved = try await attempt(id: id, methods: [.remote], viaServer: true)
            await LinkLog.shared.record("YouTubeKit server: \(Self.ms(since: started)) ms\(fastNote)")
            return resolved
        }
    }

    /// A fast link that did not play: this song goes through YouTubeKit from now on (until the app restarts).
    static func distrustFast(_ id: String) { distrusted.insert(id) }

    private static let distrusted = IDSet()

    /// A song whose audio-only stream did not start in time: its one-file MP4 is asked for first from now on (until
    /// the app restarts).
    static func markSlowToStart(_ id: String) { slow.insert(id) }
    static func isSlowToStart(_ id: String) -> Bool { slow.contains(id) }
    private static let slow = IDSet()

    private static func ms(since date: Date) -> Int { Int((Date().timeIntervalSince(date) * 1000).rounded()) }

    private static func attempt(id: String, methods: [YouTube.ExtractionMethod], viaServer: Bool) async throws -> Resolved {
        let streams = try await YouTube(videoID: id, methods: methods).streams
        let audio = streams.filterAudioOnly()
        // picture and sound in one MP4, smallest: starts at once whatever its length (see YTPlayerLink.candidates)
        let muxed = streams.filterVideoAndAudio().filter { $0.fileExtension == .mp4 && $0.isNativelyPlayable }.lowestResolutionStream()
        let plain = audio.filter({ $0.fileExtension == .m4a }).highestAudioBitrateStream()
            ?? audio.filter({ $0.isNativelyPlayable }).highestAudioBitrateStream()
        let long = (plain.flatMap { StreamURL.duration(of: $0.url) } ?? 0) >= YTPlayerLink.longStreamSeconds
        guard let stream = (isSlowToStart(id) || long ? muxed ?? plain : plain ?? muxed) else { throw Failure.noAudio }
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

/// A set of video IDs that any thread may read or change.
final class IDSet: @unchecked Sendable {
    private var ids: Set<String> = []
    private let lock = NSLock()

    func insert(_ id: String) {
        lock.lock()
        ids.insert(id)
        lock.unlock()
    }

    func contains(_ id: String) -> Bool {
        lock.lock()
        defer { lock.unlock() }
        return ids.contains(id)
    }
}

/// How the last links were got and how long each step took, for Settings > Test tools.
@MainActor
@Observable
final class LinkLog {
    static let shared = LinkLog()
    private(set) var lines: [String] = []

    func record(_ line: String) {
        lines.insert(line, at: 0)
        if lines.count > 4 { lines.removeLast() }
    }
}
