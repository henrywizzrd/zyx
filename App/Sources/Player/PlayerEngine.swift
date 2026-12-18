import AVFoundation
import MediaPlayer
import Observation
import UIKit
import ZYXCore

/// Where the current song's audio came from.
enum AudioSource: Equatable {
    case phone       // link fetched on the phone
    case server      // link fetched through YouTubeKit's server
    case downloaded  // file saved on the phone
}

/// Where the waiting time went for the current song.
struct LoadTiming: Equatable {
    var linkSeconds: Double?     // getting the stream address (0 when ready ahead or downloaded)
    var soundSeconds: Double?    // from having the address to hearing sound
    var prefetched = false
}

/// Plays the queue with AVPlayer and keeps the lock screen, Control Center and headphone buttons in step.
@MainActor
@Observable
final class PlayerEngine {
    private(set) var queue = PlayQueue()
    private(set) var isPlaying = false
    private(set) var isLoading = false
    private(set) var position: Double = 0
    private(set) var duration: Double = 0
    private(set) var source: AudioSource?
    private(set) var error: String?
    private(set) var timing = LoadTiming()
    private(set) var serverFallback: Bool
    /// Audio mode (the headphones pill of the player): speed, 8D and the sleep timer. Speed and 8D are kept for the
    /// next launch; the sleep timer is not.
    private(set) var speed = PlaybackSpeed(rawValue: UserDefaults.standard.string(forKey: "audio.speed") ?? "") ?? .normal
    private(set) var spinOn = UserDefaults.standard.bool(forKey: "audio.8d")
    private(set) var sleepTimer = SleepTimer.off
    @ObservationIgnored private var spinState: SpinTap.State?
    /// The item the 8D tap is on. The tap stays on it once made: switching 8D only tells the tap to glide in or out.
    @ObservationIgnored private weak var spinItem: AVPlayerItem?
    @ObservationIgnored private var spinAttaching = false
    @ObservationIgnored private var rateGlide: Task<Void, Never>?
    /// Goes up at every load and every start: a song whose tap was still being made when another song was asked for
    /// must not start playing afterwards.
    @ObservationIgnored private var startToken = 0
    /// Fading a song out before the next one, or in as it starts.
    @ObservationIgnored private var fade: Task<Void, Never>?
    @ObservationIgnored private var loadWaiting: String?
    @ObservationIgnored private var fadeInDue = false
    @ObservationIgnored private var sleepTask: Task<Void, Never>?

    @ObservationIgnored private let library: LibraryStore
    @ObservationIgnored private let downloads: DownloadManager
    /// The player of the song that is on. A song that comes in over the end of the one before starts on the other
    /// player (`tailPlayer`), and the two swap: the old song goes on playing its last seconds as the tail.
    @ObservationIgnored private var player = AVPlayer()
    /// Where a seek is going, until the player gets there (`liveTime` reads it meanwhile, so nothing jumps back).
    @ObservationIgnored private var seekTarget: Double?
    @ObservationIgnored private var tailPlayer = AVPlayer()
    @ObservationIgnored private var tailFade: Task<Void, Never>?
    @ObservationIgnored private var crossObserver: Any?
    /// How much louder the song coming in gets every 25 ms (quick after a cut, slow over an overlap).
    @ObservationIgnored private var fadeInStep: Float = 0.07
    /// A speed change in progress: the player still sounding at the old speed, until the other one has started.
    @ObservationIgnored private var speedFrom: AVPlayer?
    @ObservationIgnored private var startAt: Double?
    /// Seconds two songs play together when one follows the other by itself (Apple Music's crossfade).
    /// Chosen in Settings (0 = off, up to 12 s; 4 s until it is changed).
    static let overlapKey = "crossfadeSeconds"
    private var overlap: Double {
        min(12, max(0, UserDefaults.standard.object(forKey: Self.overlapKey) as? Double ?? 4))
    }
    @ObservationIgnored private var timeObserver: Any?
    @ObservationIgnored private var boundaryObserver: Any?
    @ObservationIgnored private var statusObservation: NSKeyValueObservation?
    @ObservationIgnored private var itemObservation: NSKeyValueObservation?
    @ObservationIgnored private var endObserver: NSObjectProtocol?
    @ObservationIgnored private var stallObserver: NSObjectProtocol?
    @ObservationIgnored private var interruptionObserver: NSObjectProtocol?
    @ObservationIgnored private var loadTask: Task<Void, Never>?
    /// Waits for the sound after a stream address is handed to the player (see begin).
    @ObservationIgnored private var startWatch: Task<Void, Never>?
    @ObservationIgnored private var slowRetried: Set<String> = []
    @ObservationIgnored private var artworkImage: UIImage?
    @ObservationIgnored private var resumeAfterInterruption = false
    /// Stream addresses already fetched, by video ID: fetched ahead, or for a song played before. Kept on disk
    /// (LinkCache) so a song played again, even after the app was closed, starts without asking YouTube.
    @ObservationIgnored private var ready: [String: StreamResolver.Resolved] = LinkCache.load() {
        didSet { LinkCache.save(ready) }
    }
    /// Addresses being fetched right now: a song asked for while its address is still being fetched ahead waits for
    /// that same request instead of starting a second one.
    @ObservationIgnored private var pending: [String: Task<StreamResolver.Resolved, Error>] = [:]
    @ObservationIgnored private var linkReadyAt: Date?
    @ObservationIgnored private var currentFromCache = false
    /// The current song plays a fresh FastLink address: if it does not play, YouTubeKit gets one instead.
    @ObservationIgnored private var currentFast = false
    @ObservationIgnored private var endHandled = false
    @ObservationIgnored private var countedPlay = false
    @ObservationIgnored private var titlesLoading: Set<String> = []

    private static let fallbackKey = "serverFallback"

    init(library: LibraryStore, downloads: DownloadManager) {
        self.library = library
        self.downloads = downloads
        serverFallback = UserDefaults.standard.object(forKey: Self.fallbackKey) as? Bool ?? true
        try? AVAudioSession.sharedInstance().setCategory(.playback, mode: .default)
        observePlayer()
        setUpRemoteCommands()
        downloads.allowServer = { [weak self] in self?.serverFallback ?? true }
        // get the YouTube session ready now, so the first song does not wait for it
        if StreamResolver.fastEnabled {
            Task.detached(priority: .utility) { await FastLink.shared.warmUp() }
        }
    }

    var current: String? { queue.current }

    // MARK: Actions

    func setServerFallback(_ on: Bool) {
        serverFallback = on
        UserDefaults.standard.set(on, forKey: Self.fallbackKey)
    }

    /// Plays a list (a playlist, Liked songs, a Home row) from `start`.
    func play(_ ids: [String], start: Int = 0) {
        guard let id = queue.replace(with: ids, start: start) else { return }
        load(id)
    }

    /// Plays songs from search, an album or an artist, keeping their title, artist and cover in the Library.
    func play(items: [MusicItem], start: Int = 0) {
        let playable = items.filter(\.isPlayable)
        guard !playable.isEmpty else { return }
        remember(playable)
        let startID = items.indices.contains(start) ? items[start].id : playable[0].id
        play(playable.map(\.id), start: playable.firstIndex { $0.id == startID } ?? 0)
    }

    func remember(_ items: [MusicItem]) {
        library.update { lib in
            for item in items where item.isPlayable {
                lib.remember(item.id, title: item.title, artist: item.artist, duration: item.duration, thumb: item.thumbnail)
            }
        }
    }

    func playNext(_ id: String) {
        guard queue.current != nil else { play([id]); return }
        queue.insertNext(id)
        prefetchNext()
        updateNowPlaying()
    }

    func addToQueue(_ id: String) {
        guard queue.current != nil else { play([id]); return }
        queue.append(id)
        prefetchNext()
        updateNowPlaying()
    }

    func play(at position: Int) {
        if let id = queue.select(position) { load(id) }
    }

    /// A pasted link or ID: plays now when nothing is playing, otherwise goes next. False if it is not a video.
    @discardableResult
    func add(link text: String, playNow: Bool) -> Bool {
        guard let id = YouTubeLink.videoID(from: text) else { return false }
        if playNow || queue.current == nil {
            if queue.current == nil { play([id]) } else { queue.insertNext(id); next() }
        } else {
            playNext(id)
        }
        ensureTitles([id])
        return true
    }

    /// The exact playing time, read from the player itself: `position` changes only twice a second, which made
    /// anything drawn from it move in jumps (the lyric timeline, 18/12).
    func liveTime() -> Double {
        if let seekTarget { return seekTarget }
        let t = player.currentTime().seconds
        return t.isFinite ? t : position
    }

    func togglePlay() {
        isPlaying ? pause() : resume()
    }

    // MARK: Audio mode

    /// Slower and faster change the pitch too (varispeed), like the slowed / sped up versions of songs.
    func setSpeed(_ speed: PlaybackSpeed) {
        guard speed != self.speed else { return }
        self.speed = speed
        UserDefaults.standard.set(speed.rawValue, forKey: "audio.speed")
        Log.add(.music, "speed → \(speed.rawValue) (\(speed.rate)x)")
        player.currentItem?.audioTimePitchAlgorithm = .varispeed
        player.defaultRate = speed.rate
        // A new choice takes over from wherever the change before it has got to.
        rateGlide?.cancel()
        guard player.rate != 0 else {
            updateNowPlaying()
            return
        }
        fade?.cancel()
        fadeInDue = false
        let to = speed.rate
        rateGlide = Task { [weak self] in
            // Tapping through the speeds: the song keeps playing as it is until the taps stop (0.7 s), then changes
            // once to the speed that was left chosen (14/12, Tyson). Back on the speed it already plays at: nothing.
            try? await Task.sleep(for: .milliseconds(700))
            guard !Task.isCancelled, let self else { return }
            guard self.player.rate != 0, abs(self.player.rate - to) > 0.001 else {
                self.player.volume = 1
                self.updateNowPlaying()
                return
            }
            // The iOS player drops its sound for a moment whenever its speed is changed, in one step or in six
            // (builds 88 and 92, Tyson). So the speed of the player that is sounding is left alone: the same song is
            // started on the other player at the new speed, at the same place, and the two cross over.
            if self.crossToSpeed() { return }
            let from = self.player.rate
            let steps = 6
            for i in 1...steps {
                guard self.player.rate != 0 else { break }   // paused meanwhile: play() starts at the new speed
                let t = Float(i) / Float(steps)
                self.player.rate = from + (to - from) * t
                if i < steps {
                    try? await Task.sleep(for: .milliseconds(85))
                    if Task.isCancelled { return }
                }
            }
            self.player.volume = 1
            Log.add(.music, "speed: slid from \(from)x to \(to)x in \(steps) steps")
            self.updateNowPlaying()
        }
    }

    /// Starts the song that is on again on the other player, at the speed now chosen and a little ahead of where it
    /// is, without touching the one that is sounding. When the new one sounds it is lined up and they cross over
    /// (see playbackStatusChanged). False when that cannot be done here (nothing streaming, a song change under way).
    private func crossToSpeed() -> Bool {
        guard player.rate != 0, loadWaiting == nil, speedFrom == nil, tailPlayer.currentItem == nil,
              let url = (player.currentItem?.asset as? AVURLAsset)?.url else { return false }
        let now = player.currentTime().seconds
        guard now.isFinite, duration - now > 8 else { return false }
        Log.add(.music, "speed: \(speed.rate)x starts on the other player at \(Int(now)) s, to cross over")
        clearItemObservers()
        detachPlayerObservers()
        let old = player
        player = tailPlayer
        tailPlayer = old
        attachPlayerObservers(initial: false)
        speedFrom = old
        startAt = now + 1
        linkReadyAt = nil
        start(AVPlayerItem(url: url))
        // never left waiting: if the new one has not sounded after 6 s, the old one is stopped and the new one is
        // let in, so the app is not left following a player that never plays
        Task { [weak self] in
            try? await Task.sleep(for: .seconds(6))
            guard let self, self.speedFrom === old else { return }
            Log.add(.error, "speed: the other player did not start in 6 s")
            self.speedFrom = nil
            old.pause()
            old.replaceCurrentItem(with: nil)
            self.player.volume = 1
        }
        return true
    }

    /// The new-speed player has just started: put it exactly where the old one is, then cross over in 0.4 s.
    private func crossOverSpeed(from old: AVPlayer) {
        let target = CMTime(seconds: old.currentTime().seconds + 0.12, preferredTimescale: 600)
        let new = player
        new.seek(to: target, toleranceBefore: .zero, toleranceAfter: .zero) { [weak self] _ in
            Task { @MainActor [weak self] in
                guard let self, self.player === new else { return }
                self.tailFade?.cancel()
                self.tailFade = Task {
                    let steps = 16
                    for i in 1...steps {
                        try? await Task.sleep(for: .milliseconds(25))
                        if Task.isCancelled { return }
                        let t = Float(i) / Float(steps)
                        old.volume = 1 - t
                        new.volume = t
                    }
                    old.pause()
                    old.replaceCurrentItem(with: nil)
                }
                Log.add(.music, "speed: crossed over to \(self.speed.rate)x")
            }
        }
    }

    /// 8D on or off. The effect is put on the song playing and on every song after it.
    func setSpin(_ on: Bool) {
        guard on != spinOn else { return }
        spinOn = on
        UserDefaults.standard.set(on, forKey: "audio.8d")
        // once 8D has been used, every song gets its tap before it starts (see start), so switching is instant
        if on { UserDefaults.standard.set(true, forKey: "audio.8d.armed") }
        Log.add(.music, "8D \(on ? "on" : "off")")
        // The tap already on this song just glides the effect in or out: nothing is put on or taken off the player,
        // so switching 8D again and again stays smooth.
        if let item = player.currentItem, item === spinItem, let state = spinState {
            state.on = on
        } else if on, let item = player.currentItem {
            attachSpin(to: item)
        }
    }

    private func attachSpin(to item: AVPlayerItem) {
        guard !spinAttaching else { return }
        spinAttaching = true
        Task { [weak self] in
            // the audio track is known once the stream's header has been read
            var track: AVAssetTrack?
            for _ in 0..<40 {
                track = try? await item.asset.loadTracks(withMediaType: .audio).first
                if track != nil || Task.isCancelled { break }
                try? await Task.sleep(for: .milliseconds(250))
            }
            guard let self else { return }
            self.spinAttaching = false
            guard self.player.currentItem === item else {
                // another song started meanwhile: the tap goes on that one
                if self.spinOn, let now = self.player.currentItem { self.attachSpin(to: now) }
                return
            }
            guard self.spinOn else { return }
            guard let track else {
                Log.add(.error, "8D: this stream has no audio track to work on")
                return
            }
            let state = SpinTap.State()
            guard let mix = SpinTap.mix(for: track, state: state) else {
                Log.add(.error, "8D: the audio tap could not be made")
                return
            }
            item.audioMix = mix
            self.spinState = state
            self.spinItem = item
            Log.add(.music, "8D: tap on \(self.queue.current ?? "?")")
        }
    }

    func startSleep(minutes: Int) {
        sleepTask?.cancel()
        let end = Date().addingTimeInterval(Double(minutes) * 60)
        sleepTimer = .at(end, minutes: minutes)
        Log.add(.music, "sleep timer: \(minutes) min")
        sleepTask = Task { [weak self] in
            try? await Task.sleep(for: .seconds(minutes * 60))
            guard !Task.isCancelled, let self else { return }
            Log.add(.music, "sleep timer: time is up, pausing")
            self.sleepTimer = .off
            self.pause()
        }
    }

    func sleepAtEndOfTrack() {
        sleepTask?.cancel()
        sleepTimer = .endOfTrack
        Log.add(.music, "sleep timer: end of this song")
    }

    func cancelSleep() {
        sleepTask?.cancel()
        sleepTimer = .off
    }

    func resume() {
        guard player.currentItem != nil else {
            if let id = queue.current ?? queue.next() { load(id) }
            return
        }
        if duration > 0, position >= duration - 0.5 { seek(to: 0) }
        try? AVAudioSession.sharedInstance().setActive(true)
        if !fadeInDue {
            // never left quiet by a fade that was stopped half way
            fade?.cancel()
            player.volume = 1
        }
        player.play()
    }

    func pause() {
        stopTail()
        player.pause()
    }

    // MARK: Overlap between songs

    /// The song before stops at once (the user paused, or picked another song).
    private func stopTail() {
        speedFrom = nil
        startAt = nil
        tailFade?.cancel()
        tailFade = nil
        tailPlayer.pause()
        tailPlayer.replaceCurrentItem(with: nil)
    }

    /// The last seconds of a song that ends by itself: the next song starts on the other player and comes in while
    /// this one goes out. Only when the next song can start at once (its address is ready, or it is downloaded);
    /// otherwise the song ends as before and the next one fades in after it.
    private func beginOverlap() {
        guard !endHandled, repeatMode != .one, sleepTimer != .endOfTrack, loadWaiting == nil, player.rate != 0,
              let index = queue.index, queue.ids.indices.contains(index + 1) else { return }
        let nextID = queue.ids[index + 1]
        guard downloads.localAudio(nextID) != nil || usableLink(nextID) != nil else {
            Log.add(.music, "overlap: \(nextID) is not ready, the song will end as usual")
            return
        }
        Log.add(.music, "overlap: \(nextID) comes in over the last \(Int(overlap)) s of \(queue.current ?? "?")")
        stopTail()
        // everything that watches the song and the player moves over to the other player
        clearItemObservers()
        detachPlayerObservers()
        let old = player
        player = tailPlayer
        tailPlayer = old
        attachPlayerObservers(initial: false)
        let seconds = overlap
        tailFade = Task {
            let steps = max(1, Int(seconds * 20))
            for i in 1...steps {
                try? await Task.sleep(for: .milliseconds(50))
                if Task.isCancelled { return }
                old.volume = max(0, 1 - Float(i) / Float(steps))
            }
            old.pause()
            old.replaceCurrentItem(with: nil)
        }
        fadeInStep = Float(0.025 / max(0.5, seconds))
        guard let id = queue.next() else { return }
        loadNow(id)
    }

    /// Next song. At the end of the queue the song's radio is added first (like the main app's suggestions),
    /// so Next always works, from the lock screen too.
    func next() {
        if queue.hasNext {
            if let id = queue.next() { load(id) }
            return
        }
        Task { [weak self] in
            guard let self else { return }
            await self.extendWithRadio()
            if self.queue.hasNext, let id = self.queue.next() { self.load(id) }
        }
    }

    enum RepeatMode { case off, all, one }
    private(set) var repeatMode: RepeatMode = .off
    private(set) var shuffled = false

    /// Shuffle: mixes the songs after the current one (turning it off keeps the new order).
    func toggleShuffle() {
        shuffled.toggle()
        if shuffled {
            queue.shuffleUpcoming()
            prefetchNext()
        }
    }

    /// Off → all (start the list again at the end) → one (repeat this song) → off.
    func cycleRepeat() {
        switch repeatMode {
        case .off: repeatMode = .all
        case .all: repeatMode = .one
        case .one: repeatMode = .off
        }
    }

    /// A mix for an artist or a song: the song, then its radio.
    func startMix(seed id: String) {
        play([id])
        Task { [weak self] in await self?.extendWithRadio() }
    }

    private var extending = false
    private func extendWithRadio() async {
        guard !extending, let seed = queue.current, !OfflineStore.isLocal(seed) else { return }
        extending = true
        defer { extending = false }
        guard let items = try? await MusicAPI.radio(videoID: seed) else { return }
        let fresh = items.filter { !queue.ids.contains($0.id) }.prefix(20)
        remember(Array(fresh))
        for item in fresh { queue.append(item.id) }
        prefetchNext()
        updateNowPlaying()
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
        seekTarget = target
        player.seek(to: CMTime(seconds: target, preferredTimescale: 600)) { [weak self] _ in
            Task { @MainActor [weak self] in
                if self?.seekTarget == target { self?.seekTarget = nil }
                self?.updateNowPlaying()
            }
        }
    }

    /// Fetches titles we don't have yet, one at a time, and keeps them in the Library.
    func ensureTitles(_ ids: [String]) {
        // songs imported from Files have their names from the file; YouTube is never asked for them
        let missing = ids.filter { !OfflineStore.isLocal($0) && library.song($0).title == nil && !titlesLoading.contains($0) }
        guard !missing.isEmpty else { return }
        titlesLoading.formUnion(missing)
        Task { [weak self] in
            for id in missing {
                let title = await StreamResolver.title(id: id)
                guard let self else { return }
                self.titlesLoading.remove(id)
                if let title { self.library.update { $0.setTitle(title, for: id) } }
                if id == self.queue.current { self.updateNowPlaying() }
            }
        }
    }

    // MARK: Loading

    /// Changing songs is not a cut: the song playing fades out quickly (0.15 s), the next one fades in as its sound
    /// starts (see playbackStatusChanged). Asked for several songs while fading: the last one asked for is loaded.
    private func load(_ id: String) {
        stopTail()
        guard player.rate != 0, player.currentItem != nil else {
            loadWaiting = nil
            fade?.cancel()
            loadNow(id)
            return
        }
        if loadWaiting != nil {
            loadWaiting = id
            return
        }
        loadWaiting = id
        rateGlide?.cancel()
        fade?.cancel()
        fade = Task { [weak self] in
            for _ in 0..<6 {
                guard let self else { return }
                self.player.volume = max(0, self.player.volume - 0.17)
                try? await Task.sleep(for: .milliseconds(25))
            }
            guard let self, let id = self.loadWaiting else { return }
            self.loadWaiting = nil
            self.loadNow(id)
        }
    }

    private func loadNow(_ id: String) {
        Log.add(.music, "load \(id) \"\(library.song(id).title ?? "?")\" · queue \((queue.index ?? 0) + 1)/\(queue.ids.count) · shuffle \(shuffled) repeat \(repeatMode)")
        loadTask?.cancel()
        startWatch?.cancel()
        player.pause()
        player.replaceCurrentItem(with: nil)
        startToken &+= 1
        rateGlide?.cancel()
        clearItemObservers()
        isLoading = true
        error = nil
        source = nil
        position = 0
        duration = library.song(id).duration ?? 0
        timing = LoadTiming()
        artworkImage = nil
        endHandled = false
        countedPlay = false
        ensureTitles([id])
        updateNowPlaying()
        loadArtwork(for: id)

        if let file = downloads.localAudio(id) {
            timing = LoadTiming(linkSeconds: 0, prefetched: true)
            currentFromCache = false
            currentFast = false
            Log.add(.music, "\(id): playing the downloaded file")
            begin(id: id, url: file, source: .downloaded, realDuration: nil)
            return
        }

        // A long song's saved address for the audio-only stream is not used: that stream takes minutes to start
        // (build 64: 12 s were lost waiting on one before the one-file MP4 was asked for). A fresh one is fetched.
        if let cached = ready[id],
           (cached.duration ?? library.song(id).duration ?? 0) >= YTPlayerLink.longStreamSeconds,
           URLComponents(url: cached.url, resolvingAgainstBaseURL: false)?.queryItems?.first(where: { $0.name == "mime" })?.value?.hasPrefix("audio") == true {
            Log.add(.music, "\(id): saved link is the audio-only stream of a long song, asking for the one-file MP4")
            ready[id] = nil
            StreamResolver.markSlowToStart(id)
        }

        // An address already fetched is used if it still has at least 10 minutes left. If it no longer plays
        // (another network, the phone's address changed), itemStatusChanged fetches a fresh one once.
        if let cached = usableLink(id) {
            timing = LoadTiming(linkSeconds: 0, prefetched: true)
            currentFromCache = true
            currentFast = false
            Log.add(.music, "\(id): link from cache (fast=\(cached.fast == true), server=\(cached.viaServer), expires in \(Int((cached.expires ?? Date()).timeIntervalSinceNow / 60)) min, host \(cached.url.host ?? "?"))")
            begin(id: id, url: cached.url, source: cached.viaServer ? .server : .phone, realDuration: cached.duration)
            return
        }

        let prefetching = pending[id] != nil
        let started = Date()
        loadTask = Task { [weak self] in
            do {
                guard let self else { return }
                let resolved = try await self.link(for: id)
                guard !Task.isCancelled, self.queue.current == id else { return }
                self.timing = LoadTiming(linkSeconds: Date().timeIntervalSince(started), prefetched: prefetching)
                self.currentFromCache = false
                self.currentFast = resolved.fast == true
                Log.add(.music, "\(id): link ready in \(Int(Date().timeIntervalSince(started) * 1000)) ms (fast=\(resolved.fast == true), server=\(resolved.viaServer), shared a request already running=\(prefetching), itag \(URLComponents(url: resolved.url, resolvingAgainstBaseURL: false)?.queryItems?.first { $0.name == "itag" }?.value ?? "?"), host \(resolved.url.host ?? "?"))")
                self.begin(id: id, url: resolved.url, source: resolved.viaServer ? .server : .phone, realDuration: resolved.duration)
            } catch {
                guard let self, !Task.isCancelled else { return }
                Log.add(.error, "\(id): no link after \(Int(Date().timeIntervalSince(started) * 1000)) ms: \(error.localizedDescription)")
                self.isLoading = false
                self.error = error.localizedDescription
                self.updateNowPlaying()
            }
        }
    }

    private func begin(id: String, url: URL, source: AudioSource, realDuration: Double?) {
        self.source = source
        if let realDuration {
            duration = realDuration
            library.update { $0.setDuration(realDuration, for: id) }
        }
        linkReadyAt = Date()
        start(AVPlayerItem(url: url))
        prefetchNext()
        guard source != .downloaded else { return }
        startWatch?.cancel()
        startWatch = Task { [weak self] in
            try? await Task.sleep(for: .seconds(12))
            guard let self, !Task.isCancelled else { return }
            self.startTookTooLong(id, url: url)
        }
    }

    /// No sound 12 s after the player got the address (14/12/2026: a 72-minute song showed the spinner for two
    /// minutes, then the player gave up). Says what the player is waiting for, and asks once for the one-file MP4
    /// of this song, which starts without reading the whole stream.
    private func startTookTooLong(_ id: String, url: URL) {
        guard queue.current == id, linkReadyAt != nil, player.timeControlStatus != .paused else { return }
        let itag = URLComponents(url: url, resolvingAgainstBaseURL: false)?.queryItems?.first { $0.name == "itag" }?.value ?? "?"
        let end = player.currentItem?.loadedTimeRanges.last?.timeRangeValue.end.seconds ?? 0
        let loaded = end.isFinite ? Int(end) : 0
        let again = !slowRetried.contains(id)
        Log.add(.error, "\(id): no sound 12 s after the link · itag \(itag) · fast=\(currentFast) cache=\(currentFromCache) · waiting: \(player.reasonForWaitingToPlay?.rawValue ?? "nothing") · loaded \(loaded) s · \(again ? "asking for the one-file MP4" : "already asked for the one-file MP4, still waiting")")
        guard again else { return }
        slowRetried.insert(id)
        StreamResolver.markSlowToStart(id)
        ready[id] = nil
        load(id)
    }

    /// Gets the next and the previous songs' addresses while this one plays, so "next", "previous" and the end of a
    /// song start without waiting.
    private func prefetchNext() {
        guard let index = queue.index else { return }
        for i in [index + 1, index - 1] where queue.ids.indices.contains(i) {
            let id = queue.ids[i]
            guard usableLink(id) == nil, pending[id] == nil, downloads.localAudio(id) == nil else { continue }
            ensureTitles([id])
            Task { [weak self] in _ = try? await self?.link(for: id) }
        }
    }

    /// A fetched address with at least 10 minutes left, or nil.
    private func usableLink(_ id: String) -> StreamResolver.Resolved? {
        guard let cached = ready[id] else { return nil }
        guard (cached.expires ?? .distantPast) > Date().addingTimeInterval(600) else {
            ready[id] = nil
            return nil
        }
        return cached
    }

    /// Fetches a song's address once: callers asking while it is being fetched share the same request. The result is
    /// kept (with an expiry: YouTube's own, or 3 hours when the address has none, as in the Lab).
    private func link(for id: String) async throws -> StreamResolver.Resolved {
        if let running = pending[id] { return try await running.value }
        let allowServer = serverFallback
        let task = Task { try await StreamResolver.resolve(id: id, allowServer: allowServer) }
        pending[id] = task
        defer { pending[id] = nil }
        let got = try await task.value
        let kept = StreamResolver.Resolved(url: got.url, viaServer: got.viaServer, duration: got.duration,
                                           expires: got.expires ?? Date().addingTimeInterval(3 * 3600), fast: got.fast)
        ready[id] = kept
        return kept
    }

    private func start(_ item: AVPlayerItem) {
        itemObservation = item.observe(\.status, options: [.new]) { [weak self] item, _ in
            let failed = item.status == .failed
            let message = item.error?.localizedDescription
            let seconds = item.duration.seconds
            Task { @MainActor [weak self] in self?.itemStatusChanged(failed: failed, message: message, seconds: seconds) }
        }
        if let stallObserver { NotificationCenter.default.removeObserver(stallObserver) }
        stallObserver = NotificationCenter.default.addObserver(
            forName: AVPlayerItem.playbackStalledNotification, object: item, queue: .main
        ) { [weak item] _ in
            let event = item?.accessLog()?.events.last
            Log.add(.music, "playback stalled · stalls \(event?.numberOfStalls ?? -1) · observed \(Int((event?.observedBitrate ?? 0) / 1000)) kbps · indicated \(Int((event?.indicatedBitrate ?? 0) / 1000)) kbps")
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
        item.audioTimePitchAlgorithm = .varispeed
        startToken &+= 1
        guard spinOn || UserDefaults.standard.bool(forKey: "audio.8d.armed") else {
            play(item)
            return
        }
        // 8D has been used on this phone: the tap goes on the song before it starts playing, switched off or on.
        // Putting a tap on a song that is already playing makes the player drop its sound for a moment (build 81);
        // with the tap there from the start, switching 8D only tells it to glide in or out.
        let token = startToken
        // not later than 2.5 s: the song starts without the tap rather than wait on a stream that is slow to open
        let fallback = Task { [weak self] in
            try? await Task.sleep(for: .milliseconds(2500))
            guard !Task.isCancelled, let self, self.startToken == token, self.player.currentItem !== item else { return }
            Log.add(.music, "8D: the song's audio track was not known after 2.5 s, starting without the tap")
            self.play(item)
        }
        Task { [weak self] in
            let track = try? await item.asset.loadTracks(withMediaType: .audio).first
            fallback.cancel()
            guard let self, self.startToken == token, self.player.currentItem !== item else { return }
            if let track {
                let state = SpinTap.State()
                state.on = self.spinOn
                if let mix = SpinTap.mix(for: track, state: state) {
                    item.audioMix = mix
                    self.spinState = state
                    self.spinItem = item
                }
            }
            self.play(item)
        }
    }

    private func play(_ item: AVPlayerItem) {
        player.volume = 0
        fadeInDue = true
        player.replaceCurrentItem(with: item)
        if let startAt {
            self.startAt = nil
            item.seek(to: CMTime(seconds: startAt, preferredTimescale: 600), completionHandler: nil)
        }
        try? AVAudioSession.sharedInstance().setActive(true)
        player.defaultRate = speed.rate
        player.play()
        // a little before the end, the next song may come in over this one
        let seconds = overlap
        if seconds >= 1, duration > max(30, seconds * 3) {
            let at = NSValue(time: CMTime(seconds: duration - seconds, preferredTimescale: 600))
            crossObserver = player.addBoundaryTimeObserver(forTimes: [at], queue: .main) { [weak self] in
                Task { @MainActor [weak self] in self?.beginOverlap() }
            }
        }
    }

    private func clearItemObservers() {
        itemObservation = nil
        if let endObserver { NotificationCenter.default.removeObserver(endObserver) }
        endObserver = nil
        if let stallObserver { NotificationCenter.default.removeObserver(stallObserver) }
        stallObserver = nil
        if let boundaryObserver { player.removeTimeObserver(boundaryObserver) }
        boundaryObserver = nil
        if let crossObserver { player.removeTimeObserver(crossObserver) }
        crossObserver = nil
    }

    private func itemStatusChanged(failed: Bool, message: String?, seconds: Double) {
        if failed {
            Log.add(.error, "AVPlayerItem failed for \(queue.current ?? "?"): \(message ?? "no message") · from cache=\(currentFromCache) fast=\(currentFast) · \(player.currentItem?.errorLog()?.events.last.map { "errorLog status \($0.errorStatusCode) \($0.errorDomain) \($0.errorComment ?? "")" } ?? "no errorLog")")
            // An address fetched ahead may have stopped working (new network, expired): fetch a fresh one once.
            if currentFromCache, let id = queue.current {
                currentFromCache = false
                ready[id] = nil
                load(id)
                return
            }
            // A fresh fast address that does not play: get this song's address through YouTubeKit, once.
            if currentFast, let id = queue.current {
                currentFast = false
                ready[id] = nil
                StreamResolver.distrustFast(id)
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
        Log.add(.music, "ended \(queue.current ?? "?") at \(Int(position))/\(Int(duration)) s · has next \(queue.hasNext)")
        if sleepTimer == .endOfTrack {
            Log.add(.music, "sleep timer: the song ended, stopping here")
            sleepTimer = .off
            player.pause()
            return
        }
        if repeatMode == .one {
            seek(to: 0)
            player.play()
            endHandled = false
            return
        }
        if repeatMode == .all, !queue.hasNext, let first = queue.ids.first, queue.ids.count > 1 {
            _ = queue.select(0)
            load(first)
            return
        }
        next()
    }

    private func loadArtwork(for id: String) {
        Task { [weak self] in
            let art = self?.library.song(id).thumb.flatMap(URL.init(string:))
            guard let image = await ImageCache.shared.image(for: id, art: art) else { return }
            guard let self, self.queue.current == id else { return }
            self.artworkImage = image
            self.updateNowPlaying()
        }
    }

    // MARK: Player state

    /// What follows the player that is on: its clock and whether it is playing. `initial` false when taking over
    /// from the other player in the middle of a song change, so the app does not see a pause that is not one.
    private func attachPlayerObservers(initial: Bool) {
        timeObserver = player.addPeriodicTimeObserver(
            forInterval: CMTime(seconds: 0.5, preferredTimescale: 600), queue: .main
        ) { [weak self] time in
            let seconds = time.seconds
            Task { @MainActor [weak self] in self?.tick(seconds) }
        }
        statusObservation = player.observe(\.timeControlStatus, options: initial ? [.initial, .new] : [.new]) { [weak self] player, _ in
            let status = player.timeControlStatus
            Task { @MainActor [weak self] in self?.playbackStatusChanged(status) }
        }
    }

    private func detachPlayerObservers() {
        if let timeObserver { player.removeTimeObserver(timeObserver) }
        timeObserver = nil
        statusObservation = nil
    }

    private func observePlayer() {
        attachPlayerObservers(initial: true)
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
        if status == .playing {
            if fadeInDue, let old = speedFrom {
                // a speed change: this player comes in over the one still sounding at the old speed
                fadeInDue = false
                speedFrom = nil
                if old.currentItem != nil, old.rate != 0 { crossOverSpeed(from: old) } else { player.volume = 1 }
            }
            if fadeInDue {
                fadeInDue = false
                fade?.cancel()
                let step = fadeInStep
                fadeInStep = 0.07
                fade = Task { [weak self] in
                    while let self, self.player.volume < 1 {
                        self.player.volume = min(1, self.player.volume + step)
                        try? await Task.sleep(for: .milliseconds(25))
                        if Task.isCancelled { return }
                    }
                }
            }
            if let readyAt = linkReadyAt {
                timing.soundSeconds = Date().timeIntervalSince(readyAt)
                Log.add(.music, "\(queue.current ?? "?"): sound \(Int(Date().timeIntervalSince(readyAt) * 1000)) ms after the link (link took \(Int((timing.linkSeconds ?? 0) * 1000)) ms, ready ahead=\(timing.prefetched))")
                linkReadyAt = nil
                isLoading = false
            }
            if !countedPlay, let id = queue.current {
                countedPlay = true
                // songs imported from Files are not kept in the history for now (17/12, Tyson): Home uses the
                // history to ask YouTube for more music, and YouTube knows nothing of them
                if !OfflineStore.isLocal(id) { library.update { $0.notePlayed(id) } }
            }
        }
        let playing = status != .paused
        guard isPlaying != playing else { return }
        isPlaying = playing
        updateNowPlaying()
    }

    private func tick(_ seconds: Double) {
        guard seconds.isFinite else { return }
        position = duration > 0 ? min(seconds, duration) : seconds
        if let id = queue.current, OfflineStore.isLocal(id) {
            OfflineStats.shared.tick(id: id, position: position, playing: isPlaying)
        }
    }

    /// A call or another app took the audio. Resume afterwards if we were playing and iOS says it is fine.
    private func interrupted(type: AVAudioSession.InterruptionType?, shouldResume: Bool) {
        switch type {
        case .began:
            Log.add(.music, "audio interrupted (was playing=\(isPlaying))")
            resumeAfterInterruption = isPlaying
        case .ended:
            Log.add(.music, "interruption ended (resume=\(resumeAfterInterruption && shouldResume))")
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
        // Always on while a song is loaded: Next adds the radio at the end of the queue, Previous restarts.
        center.nextTrackCommand.isEnabled = queue.current != nil
        center.previousTrackCommand.isEnabled = queue.current != nil

        guard let id = queue.current else {
            MPNowPlayingInfoCenter.default().nowPlayingInfo = nil
            return
        }
        var nowPlaying: [String: Any] = [
            MPMediaItemPropertyTitle: library.song(id).title ?? id,
            MPMediaItemPropertyArtist: library.song(id).artist ?? "ZYX",
            MPNowPlayingInfoPropertyElapsedPlaybackTime: position,
            MPNowPlayingInfoPropertyPlaybackRate: isPlaying ? Double(speed.rate) : 0.0,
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
