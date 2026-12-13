import Observation
import QuartzCore
import SwiftUI

/// Counts screen refreshes each second and the longest gap between two, to see if scrolling holds 120 fps.
@MainActor
@Observable
final class FPSMeter {
    private(set) var isOn = UserDefaults.standard.bool(forKey: "fpsMeter")
    private(set) var fps = 0
    private(set) var worstMs = 0.0

    @ObservationIgnored private var link: CADisplayLink?
    @ObservationIgnored private let proxy = DisplayLinkProxy()
    @ObservationIgnored private var frames = 0
    @ObservationIgnored private var windowStart: CFTimeInterval = 0
    @ObservationIgnored private var lastFrame: CFTimeInterval = 0
    @ObservationIgnored private var worst: CFTimeInterval = 0

    init() {
        if isOn { start() }
    }

    func setOn(_ on: Bool) {
        isOn = on
        UserDefaults.standard.set(on, forKey: "fpsMeter")
        on ? start() : stop()
    }

    private func start() {
        guard link == nil else { return }
        proxy.onFrame = { [weak self] link in
            MainActor.assumeIsolated { self?.frame(link.timestamp) }
        }
        let link = CADisplayLink(target: proxy, selector: #selector(DisplayLinkProxy.tick(_:)))
        link.preferredFrameRateRange = CAFrameRateRange(minimum: 80, maximum: 120, preferred: 120)
        link.add(to: .main, forMode: .common)
        self.link = link
        frames = 0
        windowStart = 0
        lastFrame = 0
        worst = 0
    }

    private func stop() {
        link?.invalidate()
        link = nil
    }

    private func frame(_ time: CFTimeInterval) {
        if lastFrame > 0 { worst = max(worst, time - lastFrame) }
        lastFrame = time
        if windowStart == 0 { windowStart = time }
        frames += 1
        if time - windowStart >= 1 {
            fps = Int((Double(frames) / (time - windowStart)).rounded())
            worstMs = worst * 1000
            frames = 0
            worst = 0
            windowStart = time
        }
    }
}

final class DisplayLinkProxy: NSObject {
    var onFrame: (CADisplayLink) -> Void = { _ in }
    @objc func tick(_ link: CADisplayLink) { onFrame(link) }
}

struct FPSBadge: View {
    @Environment(FPSMeter.self) private var meter
    @Environment(\.dot) private var dot

    var body: some View {
        if meter.isOn {
            Text("\(meter.fps) fps · \(Int(meter.worstMs.rounded())) ms")
                .font(.system(size: 11, weight: .semibold, design: .monospaced))
                .foregroundStyle(meter.fps >= 110 ? dot.text : dot.red)
                .padding(.horizontal, 8)
                .frame(height: 22)
                .background(DotRaised(radius: 11))
                .allowsHitTesting(false)
        }
    }
}
