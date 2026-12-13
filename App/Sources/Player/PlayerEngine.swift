import AVFoundation
import MediaPlayer
import Observation
import UIKit
import ZYXCore

struct TrackInfo: Equatable {
    var title: String?
    var artwork: URL?
}

/// Where the waiting time went for the current song, shown on the test screen.
struct LoadTiming: Equatable {
    var linkSeconds: Double?     // getting the stream address (0 when it was fetched ahead)
    var soundSeconds: Double?    // from having the address to hearing sound
    var prefetched = false
}

/// Plays the queue with AVPlayer and keeps the lock screen, Control Center and headphone buttons in step.
@MainActor
@Observable
final class PlayerEngine {
    // What the screen shows
    private(set) var queue = PlayQueue(ids: TestTracks.ids)
    private(set) var info: [String: TrackInfo] = [:]
    private(set) var isPlaying = false
    private(set) var isLoading = false
    private(set) var position: Double = 0
    private(set) var duration: Double = 0
    private(set) var viaServer: Bool?
    private(set) var error: String?
    private(set) var timing = LoadTiming()
    private(set) var serverFallback: Bool

    @ObservationIgnored private let player = AVPlayer()
    @ObservationIgnored private var timeObserver: Any?
    @ObservationIgnored private var boundaryObserver: Any?
    @ObservationIgnored private var statusObservation: NSKeyValueObservation?
    @ObservationIgnored private var itemObservation: NSKeyValueObservation?
    @ObservationIgnored private var endObserver: NSObjectProtocol?
    @ObservationIgnored private var interruptionObserver: NSObjectProtocol?
    @ObservationIgnored private var loadTask: Task<Void, Never>?
    @ObservationIgnored private var prefetchTask: Task<Void, Never>?
    @ObservationIgnored private var artworkImage: UIImage?
    @ObservationIgnored private var resumeAfterInterruption = false
    /// Stream addresses fetched ahead of time, by video ID.
    @ObservationIgnored private var ready: [String: StreamResolver.Resolved] = [:]
    @ObservationIgnored private var linkReadyAt: Date?
    @ObservationIgnored private var currentFromCache = false
    @ObservationIgnored private var endHandled = false

    private static let fallbackKey = "serverFallback"

    init() {
        serverFallback = UserDefaults.standard.object(forKey: Self.fallbackKey) as? Bool ?? true
        try? AVAudioSession.sharedInstance().setCategory(.playback, mode: .default)
        observePlayer()
        setUpRemoteCommands()
    }

    // MARK: Actions

    func setServerFallback(_ on: Bool) {
        serverFallback = on
        UserDefaults.standard.set(on, forKey: Self.fallbackKey)
    }

    /// Adds a pasted link or ID. Starts it right away when nothing is playing. Returns false if it is not a video.
    @discardableResult
    func add(_ text: String) -> Bool {
        guard let id = YouTubeLink.videoID(from: text) else { return false }
        let position = queue.append(id)
        loadTitles()
        if !isPlaying && !isLoading { play(at: position) } else { prefetchNext() }
        return true
    }

    func play(at position: Int) {
        if let id = queue.select(position) { load(id) }
    }

    func togglePlay() {
        isPlaying ? pause() : resume()
    }

    func resume() {
        guard player.currentItem != nil else {
            if let id = queue.current ?? queue.next() { load(id) }
            return
        }
        if duration > 0, position >= duration - 0.5 { seek(to: 0) }
        try? AVAudioSession.sharedInstance().setActive(true)
        player.play()
    }

    func pause() {
        player.pause()
    }

    func next() {
        if let id = queue.next() { load(id) }
    }

    func previous() {
        if position > Core.restartThreshold || !queue.hasPrevious {
            seek(to: 0)
        } else if let id = queue.previous() {
            load(id)
        }
    }

    func seek(to seconds: Double) {
        let target = duration > 0 ? min(max(seconds, 0), duration - 0.5) : max(seconds, 0)
        position = target
        endHandled = false
        player.seek(to: CMTime(seconds: target, preferredTimescale: 600)) { [weak self] _ in
            Task { @MainActor [weak self] in self?.updateNowPlaying() }
        }
    }

    /// Fetches titles for songs in the list that have none yet, one at a time.
    func loadTitles() {
        let missing = queue.ids.filter { info[$0]?.title == nil }
        guard !missing.isEmpty else { return }
        Task { [weak self] in
            for id in missing {
                guard let title = await StreamResolver.title(id: id) else { continue }
                guard let self else { return }
                if self.info[id]?.title == nil { self.info[id, default: TrackInfo()].title = title }
                if id == self.queue.current { self.updateNowPlaying() }
            }
        }
    }

    // MARK: Loading

    private func load(_ id: String) {
        loadTask?.cancel()
        player.pause()
        player.replaceCurrentItem(with: nil)
        clearItemObservers()
        isLoading = true
        error = nil
        viaServer = nil
        position = 0
        duration = 0
        timing = LoadTiming()
        artworkImage = nil
        endHandled = false
        updateNowPlaying()
        loadArtwork(for: id)

        // An address fetched ahead is used if it still has at least 10 minutes left.
        if let cached = ready.removeValue(forKey: id), (cached.expires ?? .distantFuture) > Date().addingTimeInterval(600) {
            timing = LoadTiming(linkSeconds: 0, prefetched: true)
            currentFromCache = true
            begin(id: id, resolved: cached)
            return
        }

        let allowServer = serverFallback
        let started = Date()
        loadTask = Task { [weak self] in
            do {
                let resolved = try await StreamResolver.resolve(id: id, allowServer: allowServer)
                guard let self, !Task.isCancelled else { return }
                self.timing = LoadTiming(linkSeconds: Date().timeIntervalSince(started))
                self.currentFromCache = false
                self.begin(id: id, resolved: resolved)
            } catch {
                guard let self, !Task.isCancelled else { return }
                self.isLoading = false
                self.error = error.localizedDescription
                self.updateNowPlaying()
            }
        }
    }

    private func begin(id: String, resolved: StreamResolver.Resolved) {
        viaServer = resolved.viaServer
        if let real = resolved.duration { duration = real }
        linkReadyAt = Date()
        start(AVPlayerItem(url: resolved.url))
        prefetchNext()
    }

    /// Gets the next song's address while this one plays, so "next" and the end of a song start quickly.
    private func prefetchNext() {
        guard let index = queue.index, index + 1 < queue.ids.count else { return }
        let id = queue.ids[index + 1]
        guard ready[id] == nil else { return }
        let allowServer = serverFallback
        prefetchTask?.cancel()
        prefetchTask = Task { [weak self] in
            guard let resolved = try? await StreamResolver.resolve(id: id, allowServer: allowServer) else { return }
            guard let self, !Task.isCancelled else { return }
            self.ready[id] = resolved
        }
    }

    private func start(_ item: AVPlayerItem) {
        itemObservation = item.observe(\.status, options: [.new]) { [weak self] item, _ in
            let failed = item.status == .failed
            let message = item.error?.localizedDescription
            let seconds = item.duration.seconds
            Task { @MainActor [weak self] in self?.itemStatusChanged(failed: failed, message: message, seconds: seconds) }
        }
        endObserver = NotificationCenter.default.addObserver(
            forName: AVPlayerItem.didPlayToEndTimeNotification, object: item, queue: .main
        ) { [weak self] _ in
            Task { @MainActor [weak self] in self?.songEnded() }
        }
        // AVPlayer may keep "playing" silence past the real end (its own length can be wrong), so stop at the real one.
        if duration > 1 {
            let end = NSValue(time: CMTime(seconds: duration - 0.3, preferredTimescale: 600))
            boundaryObserver = player.addBoundaryTimeObserver(forTimes: [end], queue: .main) { [weak self] in
                Task { @MainActor [weak self] in self?.songEnded() }
            }
        }
        player.replaceCurrentItem(with: item)
        try? AVAudioSession.sharedInstance().setActive(true)
        player.play()
    }

    private func clearItemObservers() {
        itemObservation = nil
        if let endObserver { NotificationCenter.default.removeObserver(endObserver) }
        endObserver = nil
        if let boundaryObserver { player.removeTimeObserver(boundaryObserver) }
        boundaryObserver = nil
    }

    private func itemStatusChanged(failed: Bool, message: String?, seconds: Double) {
        if failed {
            // An address fetched ahead may have stopped working (new network, expired): fetch a fresh one once.
            if currentFromCache, let id = queue.current {
                currentFromCache = false
                ready[id] = nil
                load(id)
                return
            }
            isLoading = false
            error = message ?? "The stream could not be played"
        } else if duration == 0, seconds.isFinite, seconds > 0 {
            duration = seconds
        }
        updateNowPlaying()
    }

    private func songEnded() {
        guard !endHandled else { return }
        endHandled = true
        if queue.hasNext {
            next()
        } else {
            player.pause()
            seek(to: 0)
        }
    }

    private func loadArtwork(for id: String) {
        let candidates = StreamResolver.artworkCandidates(id: id)
        Task { [weak self] in
            for url in candidates {
                guard let result = try? await URLSession.shared.data(from: url),
                      (result.1 as? HTTPURLResponse)?.statusCode == 200,
                      let image = UIImage(data: result.0) else { continue }
                guard let self, self.queue.current == id else { return }
                self.info[id, default: TrackInfo()].artwork = url
                self.artworkImage = image
                self.updateNowPlaying()
                return
            }
        }
    }

    // MARK: Player state

    private func observePlayer() {
        timeObserver = player.addPeriodicTimeObserver(
            forInterval: CMTime(seconds: 0.5, preferredTimescale: 600), queue: .main
        ) { [weak self] time in
            let seconds = time.seconds
            Task { @MainActor [weak self] in self?.tick(seconds) }
        }
        statusObservation = player.observe(\.timeControlStatus, options: [.initial, .new]) { [weak self] player, _ in
            let status = player.timeControlStatus
            Task { @MainActor [weak self] in self?.playbackStatusChanged(status) }
        }
        interruptionObserver = NotificationCenter.default.addObserver(
            forName: AVAudioSession.interruptionNotification, object: nil, queue: .main
        ) { [weak self] note in
            let info = note.userInfo
            let type = (info?[AVAudioSessionInterruptionTypeKey] as? UInt).flatMap { AVAudioSession.InterruptionType(rawValue: $0) }
            let options = AVAudioSession.InterruptionOptions(rawValue: info?[AVAudioSessionInterruptionOptionKey] as? UInt ?? 0)
            Task { @MainActor [weak self] in self?.interrupted(type: type, shouldResume: options.contains(.shouldResume)) }
        }
    }

    private func playbackStatusChanged(_ status: AVPlayer.TimeControlStatus) {
        if status == .playing, let readyAt = linkReadyAt {
            timing.soundSeconds = Date().timeIntervalSince(readyAt)
            linkReadyAt = nil
            isLoading = false
        }
        let playing = status != .paused
        guard isPlaying != playing else { return }
        isPlaying = playing
        updateNowPlaying()
    }

    private func tick(_ seconds: Double) {
        guard seconds.isFinite else { return }
        position = duration > 0 ? min(seconds, duration) : seconds
    }

    /// A call or another app took the audio. Resume afterwards if we were playing and iOS says it is fine.
    private func interrupted(type: AVAudioSession.InterruptionType?, shouldResume: Bool) {
        switch type {
        case .began:
            resumeAfterInterruption = isPlaying
        case .ended:
            if resumeAfterInterruption && shouldResume { resume() }
            resumeAfterInterruption = false
        default:
            break
        }
    }

    // MARK: Lock screen and Control Center

    private func setUpRemoteCommands() {
        let center = MPRemoteCommandCenter.shared()
        center.playCommand.addTarget { [weak self] _ in
            Task { @MainActor [weak self] in self?.resume() }
            return .success
        }
        center.pauseCommand.addTarget { [weak self] _ in
            Task { @MainActor [weak self] in self?.pause() }
            return .success
        }
        center.togglePlayPauseCommand.addTarget { [weak self] _ in
            Task { @MainActor [weak self] in self?.togglePlay() }
            return .success
        }
        center.nextTrackCommand.addTarget { [weak self] _ in
            Task { @MainActor [weak self] in self?.next() }
            return .success
        }
        center.previousTrackCommand.addTarget { [weak self] _ in
            Task { @MainActor [weak self] in self?.previous() }
            return .success
        }
        center.changePlaybackPositionCommand.addTarget { [weak self] event in
            guard let event = event as? MPChangePlaybackPositionCommandEvent else { return .commandFailed }
            let time = event.positionTime
            Task { @MainActor [weak self] in self?.seek(to: time) }
            return .success
        }
    }

    private func updateNowPlaying() {
        let center = MPRemoteCommandCenter.shared()
        center.nextTrackCommand.isEnabled = queue.hasNext
        center.previousTrackCommand.isEnabled = queue.current != nil

        guard let id = queue.current else {
            MPNowPlayingInfoCenter.default().nowPlayingInfo = nil
            return
        }
        var nowPlaying: [String: Any] = [
            MPMediaItemPropertyTitle: info[id]?.title ?? id,
            MPMediaItemPropertyArtist: "ZYX iOS",
            MPNowPlayingInfoPropertyElapsedPlaybackTime: position,
            MPNowPlayingInfoPropertyPlaybackRate: isPlaying ? 1.0 : 0.0,
        ]
        if duration > 0 { nowPlaying[MPMediaItemPropertyPlaybackDuration] = duration }
        if let artworkImage { nowPlaying[MPMediaItemPropertyArtwork] = Self.artwork(artworkImage) }
        MPNowPlayingInfoCenter.default().nowPlayingInfo = nowPlaying
    }

    /// Built outside the main actor: iOS asks for the picture on a background queue.
    nonisolated private static func artwork(_ image: UIImage) -> MPMediaItemArtwork {
        MPMediaItemArtwork(boundsSize: image.size) { _ in image }
    }
}
