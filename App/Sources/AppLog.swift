import Foundation
import Observation
import QuartzCore
import UIKit

/// The app's own log (Settings > App log), in English, made to be copied and sent when something is wrong.
/// Every line says when, which area, what happened and where in the code (file:line function).
///
///     Log.add(.music, "link ready in 412 ms via fast/tv itag 140")
///
/// Areas: app (launch, background, memory), ui (tabs, pages, player), music (queue, links, AVPlayer), net (requests
/// that failed or were slow), data (library, account, import), hitch (the screen stopped drawing for a moment),
/// error. The last 2000 lines are kept in memory and in Caches/app-log.txt, so a log survives a crash or a restart.
enum Log {
    enum Area: String, CaseIterable, Sendable {
        case app, ui, music, net, data, hitch, error
    }

    struct Line: Identifiable, Sendable {
        let id: Int
        let at: Date
        let area: Area
        let text: String
        let place: String

        var stamp: String { Log.clock.string(from: at) }
        var full: String { "\(stamp) [\(area.rawValue)] \(text)  <\(place)>" }
    }

    private static let limit = 2000
    private static let queue = DispatchQueue(label: "zyx.log", qos: .utility)
    nonisolated(unsafe) private static var lines: [Line] = []      // touched on `queue` only
    nonisolated(unsafe) private static var nextID = 0
    nonisolated(unsafe) private static var handle: FileHandle?
    nonisolated(unsafe) private static var started = false

    fileprivate static let clock: DateFormatter = {
        let f = DateFormatter()
        f.locale = Locale(identifier: "en_US_POSIX")
        f.dateFormat = "MM-dd HH:mm:ss.SSS"
        return f
    }()

    private static var file: URL {
        FileManager.default.urls(for: .cachesDirectory, in: .userDomainMask)[0].appendingPathComponent("app-log.txt")
    }

    /// Adds a line. Safe from any thread; costs the caller almost nothing (the work is done on the log's own queue).
    static func add(_ area: Area, _ text: @autoclosure () -> String,
                    file: String = #fileID, function: String = #function, line: Int = #line) {
        let message = text()
        let name = file.split(separator: "/").last.map(String.init) ?? file
        let place = "\(name):\(line) \(function)"
        let now = Date()
        queue.async {
            open()
            nextID += 1
            let entry = Line(id: nextID, at: now, area: area, text: message, place: place)
            lines.append(entry)
            if lines.count > limit { lines.removeFirst(lines.count - limit) }
            if let data = (entry.full + "\n").data(using: .utf8) { try? handle?.write(contentsOf: data) }
            Task { @MainActor in LogFeed.shared.bump() }
        }
    }

    /// Times a piece of work and logs it: `let t = Log.timer()` … `Log.add(.net, "search \(t.ms) ms")`.
    struct Timer {
        let start = CACurrentMediaTime()
        var ms: Int { Int(((CACurrentMediaTime() - start) * 1000).rounded()) }
    }

    static func timer() -> Timer { Timer() }

    /// The lines, oldest first.
    static func snapshot() -> [Line] { queue.sync { lines } }

    static func clear() {
        queue.async {
            lines = []
            try? handle?.truncate(atOffset: 0)
            Task { @MainActor in LogFeed.shared.bump() }
        }
    }

    /// The whole log as text, with the phone and build on top: what "Copy log" puts on the clipboard.
    @MainActor
    static func export(areas: Set<Area>? = nil) -> String {
        let chosen = snapshot().filter { areas?.contains($0.area) ?? true }
        return header() + "\n" + chosen.map(\.full).joined(separator: "\n") + "\n"
    }

    @MainActor
    static func header() -> String {
        let info = Bundle.main.infoDictionary ?? [:]
        var system = utsname()
        uname(&system)
        let model = withUnsafePointer(to: &system.machine) {
            $0.withMemoryRebound(to: CChar.self, capacity: 1) { String(cString: $0) }
        }
        let defaults = UserDefaults.standard
        let screen = UIScreen.main
        return [
            "ZYX iOS native v\(info["CFBundleShortVersionString"] as? String ?? "?") build \(info["CFBundleVersion"] as? String ?? "?")",
            "device \(model) · iOS \(UIDevice.current.systemVersion) · screen \(Int(screen.bounds.width))x\(Int(screen.bounds.height)) @\(Int(screen.scale))x · max \(screen.maximumFramesPerSecond) fps",
            "appearance \(screen.traitCollection.userInterfaceStyle == .dark ? "dark" : "light") · locale \(Locale.current.identifier) · low power \(ProcessInfo.processInfo.isLowPowerModeEnabled ? "on" : "off") · reduce motion \(UIAccessibility.isReduceMotionEnabled ? "on" : "off")",
            "settings dock=\(defaults.string(forKey: "dockStyle") ?? "zyx") player=\(defaults.string(forKey: "player.look") ?? "vinyl") library=\(defaults.string(forKey: "library.layout") ?? "covers2") fastLinks=\(defaults.object(forKey: "fastLinks") as? Bool ?? true) serverFallback=\(defaults.object(forKey: "serverFallback") as? Bool ?? true)",
            "memory \(memoryMB()) MB used · exported \(clock.string(from: Date()))",
            "----",
        ].joined(separator: "\n")
    }

    /// Megabytes of memory the app holds now (what iOS counts against it).
    static func memoryMB() -> Int {
        var info = task_vm_info_data_t()
        var count = mach_msg_type_number_t(MemoryLayout<task_vm_info_data_t>.size / MemoryLayout<integer_t>.size)
        let result = withUnsafeMutablePointer(to: &info) {
            $0.withMemoryRebound(to: integer_t.self, capacity: Int(count)) { task_info(mach_task_self_, task_flavor_t(TASK_VM_INFO), $0, &count) }
        }
        return result == KERN_SUCCESS ? Int(info.phys_footprint / 1_048_576) : 0
    }

    /// Reads the lines kept from the run before (so a crash can be read after reopening) and opens the file.
    private static func open() {
        guard !started else { return }
        started = true
        let manager = FileManager.default
        if let old = try? String(contentsOf: file, encoding: .utf8) {
            let kept = old.split(separator: "\n", omittingEmptySubsequences: true).suffix(limit / 2)
            for raw in kept {
                nextID += 1
                lines.append(Line(id: nextID, at: .distantPast, area: .app, text: String(raw), place: "earlier run"))
            }
            // keep the file small: write back only what was kept
            try? (kept.joined(separator: "\n") + "\n").write(to: file, atomically: true, encoding: .utf8)
        } else {
            manager.createFile(atPath: file.path, contents: nil)
        }
        handle = try? FileHandle(forWritingTo: file)
        _ = try? handle?.seekToEnd()
    }
}

extension Log.Line {
    /// Lines read back from the run before already hold their own time and place.
    var shown: String { place == "earlier run" ? text : full }
}

/// Lets the log page redraw when lines arrive (at most a few times a second).
@MainActor
@Observable
final class LogFeed {
    static let shared = LogFeed()
    private(set) var version = 0
    @ObservationIgnored private var pending = false

    func bump() {
        guard !pending else { return }
        pending = true
        Task { @MainActor [weak self] in
            try? await Task.sleep(for: .milliseconds(300))
            self?.pending = false
            self?.version += 1
        }
    }
}

/// Watches the screen's refresh: when no frame was drawn for 120 ms or more (a visible stutter) it logs how long, and
/// what the app was showing. Costs one small callback per frame.
@MainActor
final class HitchWatch {
    static let shared = HitchWatch()
    /// What is on screen, set by the shell ("home", "library > playlist", "player/vinyl"…), added to each hitch line.
    var screen = "launch"

    private var link: CADisplayLink?
    private var last: CFTimeInterval = 0
    private var active = true
    private let proxy = Proxy()

    private final class Proxy: NSObject {
        var onFrame: ((CFTimeInterval) -> Void)?
        @objc func tick(_ link: CADisplayLink) { onFrame?(link.timestamp) }
    }

    func start() {
        guard link == nil else { return }
        proxy.onFrame = { [weak self] time in MainActor.assumeIsolated { self?.frame(time) } }
        let link = CADisplayLink(target: proxy, selector: #selector(Proxy.tick(_:)))
        link.add(to: .main, forMode: .common)
        self.link = link
    }

    /// The app left the screen or came back: the gap in between is not a hitch.
    func setActive(_ on: Bool) {
        active = on
        last = 0
        link?.isPaused = !on
    }

    // One movement being measured (the player opening, the dock shrinking…): how many frames the app got to draw
    // while it ran and the longest wait between two of them. Stutters under 120 ms never reach the hitch line.
    private struct Motion {
        let name: String
        let start: CFTimeInterval
        let until: CFTimeInterval
        var frames = 0
        var worst: CFTimeInterval = 0
        var late = 0
        /// Refreshes in which an animated view was worked out again: SwiftUI's own steps, which may be fewer than
        /// the refreshes the app was called for.
        var steps = 0
    }
    private var stepStamp: CFTimeInterval = 0

    /// Called by animated views each time SwiftUI works them out during a movement.
    func viewStep() {
        guard motion != nil, stepStamp != last else { return }
        stepStamp = last
        motion?.steps += 1
    }
    private var motion: Motion?
    private var waiting: (name: String, seconds: Double)?

    /// Measures the next `seconds` of frames and logs one line for them. A new call ends the one before.
    func measure(_ name: String, for seconds: Double) {
        if let motion { report(motion, until: last) }
        motion = nil
        waiting = (name, seconds)
        fast(for: seconds + 0.15)
    }

    // Build 56 on a 16 Pro Max: every movement ran at a steady 60 frames a second until the FPS badge was on (its
    // own refresh link asks for 120), then at 120. Nothing else in the app asks the screen for its full speed, so
    // this link asks for it while something moves and lets go afterwards (the screen falls back, saving battery).
    private var fastUntil: CFTimeInterval = 0
    private var isFast = false

    /// Asks the screen for 120 frames a second for the next `seconds`.
    func fast(for seconds: Double) {
        fastUntil = max(fastUntil, CACurrentMediaTime() + seconds)
        guard !isFast else { return }
        isFast = true
        link?.preferredFrameRateRange = CAFrameRateRange(minimum: 80, maximum: 120, preferred: 120)
    }

    private func report(_ m: Motion, until time: CFTimeInterval) {
        let span = time - m.start
        guard m.frames > 0, span > 0 else { return }
        Log.add(.hitch, "motion \(m.name): \(m.frames) frames in \(Int((span * 1000).rounded())) ms (\(Int((Double(m.frames) / span).rounded())) fps), longest wait \(Int((m.worst * 1000).rounded())) ms, \(m.late) over 20 ms, views redrawn in \(m.steps) of them")
    }

    private func frame(_ time: CFTimeInterval) {
        defer { last = time }
        if isFast, time > fastUntil {
            isFast = false
            link?.preferredFrameRateRange = .default
        }
        guard active, last > 0 else { return }
        let gap = time - last
        if gap >= 0.12 {
            Log.add(.hitch, "no frame for \(Int((gap * 1000).rounded())) ms on \(screen) · memory \(Log.memoryMB()) MB")
        }
        if let w = waiting {
            waiting = nil
            motion = Motion(name: w.name, start: time, until: time + w.seconds)
        } else if var m = motion {
            m.frames += 1
            m.worst = max(m.worst, gap)
            if gap > 0.02 { m.late += 1 }
            if time >= m.until {
                report(m, until: time)
                motion = nil
            } else {
                motion = m
            }
        }
    }
}
