import AVFoundation
import MediaPlayer
import Observation
import UIKit
import ZYXCore

struct TrackInfo: Equatable {
    var title: String?
    var artwork: URL?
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
    private(set) var serverFallback: Bool

    @ObservationIgnored private let player = AVPlayer()
    @ObservationIgnored private var timeObserver: Any?
    @ObservationIgnored private var statusObservation: NSKeyValueObservation?
    @ObservationIgnored private var itemObservation: NSKeyValueObservation?
    @ObservationIgnored private var endObserver: NSObjectProtocol?
    @ObservationIgnored private var interruptionObserver: NSObjectProtocol?
    @ObservationIgnored private var loadTask: Task<Void, Never>?
    @ObservationIgnored private var artworkImage: UIImage?
    @ObservationIgnored private var resumeAfterInterruption = false

    private static let fallbackKey = "serverFallback"

    init() {
        serverFallback = UserDefaults.standard.object(forKey: Self.fallbackKey) as? Bool ?? true
        try? AVAudioSession.sharedInstance().setCategory(.playback, mode: .default)
        player.automaticallyWaitsToMinimizeStalling = true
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
        if !isPlaying && !isLoading { play(at: position) }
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
        position = seconds
        player.seek(to: CMTime(seconds: seconds, preferredTimescale: 600)) { [weak self] _ in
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
        itemObservation = nil
        if let endObserver { NotificationCenter.default.removeObserver(endObserver) }
        endObserver = nil
        isLoading = true
        error = nil
        viaServer = nil
        position = 0
        duration = 0
        artworkImage = nil
        updateNowPlaying()

        let allowServer = serverFallback
        loadTask = Task { [weak self] in
            do {
                let resolved = try await StreamResolver.resolve(id: id, allowServer: allowServer)
                guard let self, !Task.isCancelled else { return }
                var track = self.info[id] ?? TrackInfo()
                if let title = resolved.title, !title.isEmpty { track.title = title }
                track.artwork = resolved.artwork ?? StreamResolver.fallbackArtwork(id: id)
                self.info[id] = track
                self.viaServer = resolved.viaServer
                self.start(AVPlayerItem(url: resolved.url))
                self.loadArtwork(for: id)
            } catch {
                guard let self, !Task.isCancelled else { return }
                self.isLoading = false
                self.error = error.localizedDescription
                self.updateNowPlaying()
            }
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
        player.replaceCurrentItem(with: item)
        try? AVAudioSession.sharedInstance().setActive(true)
        player.play()
    }

    private func itemStatusChanged(failed: Bool, message: String?, seconds: Double) {
        isLoading = false
        if failed {
            error = message ?? "The stream could not be played"
        } else if seconds.isFinite, seconds > 0 {
            duration = seconds
        }
        updateNowPlaying()
    }

    private func songEnded() {
        if queue.hasNext {
            next()
        } else {
            player.pause()
            seek(to: 0)
        }
    }

    private func loadArtwork(for id: String) {
        guard let url = info[id]?.artwork else { return }
        Task { [weak self] in
            guard let result = try? await URLSession.shared.data(from: url),
                  let image = UIImage(data: result.0) else { return }
            guard let self, self.queue.current == id else { return }
            self.artworkImage = image
            self.updateNowPlaying()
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
            let playing = player.timeControlStatus != .paused
            Task { @MainActor [weak self] in
                guard let self, self.isPlaying != playing else { return }
                self.isPlaying = playing
                self.updateNowPlaying()
            }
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

    private func tick(_ seconds: Double) {
        guard seconds.isFinite else { return }
        position = seconds
        if duration == 0, let d = player.currentItem?.duration.seconds, d.isFinite, d > 0 {
            duration = d
            updateNowPlaying()
        }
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
