import AVKit
import MediaPlayer
import SwiftUI
import ZYXCore

/// The player, the main app's "Vinyl" look (src/screens/VinylPlayer.tsx on lab):
/// - the background is the cover, blurred and darkened, so the screen takes the song's colours
/// - a huge record has its centre in the top-left corner of the screen, so only a quarter shows; its label is the
///   cover and turns slowly while playing (3 turns a minute)
/// - the time bar curves along the record's edge, nearly from one side of the screen to the other, with the times
///   following the curve; touch or drag along it to seek
/// - left column: lyrics, queue, shuffle, repeat; right: a vertical volume bar
/// - bottom middle, top to bottom: artist, title, a pill (like | audio output), then ◀◀ ▶ ▶▶
/// Swipe down or tap the grabber to close.
struct PlayerView: View {
    @Environment(PlayerEngine.self) private var engine
    @Environment(LibraryStore.self) private var store
    @Environment(AppModel.self) private var model
    @Environment(\.dismiss) private var dismiss
    @State private var scrub: Double?
    @State private var showQueue = false
    @State private var showLyrics = false
    @State private var dragDown: CGFloat = 0
    @State private var spin = Spin()

    private static let accent = Color(hex: 0xE8C9A0)
    private static let ink = Color(hex: 0xF3EEE8)
    private static let ink2 = Color.white.opacity(0.68)
    private static let label: CGFloat = 0.84   // the cover label is 84% of the record
    private static let edge: CGFloat = 14      // the time bar ends this far from the screen's sides

    var body: some View {
        let id = engine.current ?? ""
        let song = store.song(id)
        GeometryReader { outer in
          let insets = outer.safeAreaInsets
          GeometryReader { geo in
            let w = geo.size.width
            let h = geo.size.height
            let g = Geo(width: w, height: h, bottomInset: insets.bottom)
            let bottom = insets.bottom + 12
            ZStack(alignment: .topLeading) {
                background(id)
                record(id, g: g)
                timeBar(g)
                // left column
                VStack(spacing: 8) {
                    icon("music.note.list", "Lyrics", on: false) { showLyrics = true }
                    icon("text.badge.plus", "Queue", on: false) { showQueue = true }
                    icon("shuffle", "Shuffle", on: engine.shuffled) { engine.toggleShuffle() }
                    icon(engine.repeatMode == .one ? "repeat.1" : "repeat", "Repeat", on: engine.repeatMode != .off) { engine.cycleRepeat() }
                }
                .padding(.leading, 12)
                .offset(y: g.iconsTop)

                // volume, bottom right
                VStack(spacing: 6) {
                    Text("+").font(.system(size: 15, weight: .bold)).foregroundStyle(Self.ink2)
                    VolumeBar().frame(width: 40)
                    Text("−").font(.system(size: 15, weight: .bold)).foregroundStyle(Self.ink2)
                }
                .frame(width: 40, height: 230)
                .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .bottomTrailing)
                .padding(.trailing, 18)
                .padding(.bottom, bottom)

                // artist, title, pill, transport
                VStack(spacing: 12) {
                    VStack(spacing: 2) {
                        Text(song.artist ?? "").font(.dot(17)).foregroundStyle(Self.ink2).lineLimit(1)
                        Text(song.title ?? "Loading…").font(.dot(30, bold: true)).foregroundStyle(Self.ink).lineLimit(1)
                        if let error = engine.error {
                            Text("Couldn't play: \(error)").font(.dot(14)).foregroundStyle(.red.opacity(0.9)).lineLimit(1)
                        }
                    }
                    .padding(.horizontal, 64)
                    .padding(.bottom, 4)
                    HStack(spacing: 0) {
                        Button { _ = store.update { $0.toggleLike(id) } } label: {
                            Image(systemName: song.isLiked ? "heart.fill" : "heart").font(.system(size: 21, weight: .medium))
                                .foregroundStyle(song.isLiked ? Self.accent : Self.ink)
                                .frame(width: 52, height: 46)
                        }
                        .accessibilityLabel(song.isLiked ? "Remove from Liked" : "Like")
                        Rectangle().fill(.white.opacity(0.28)).frame(width: 1, height: 20)
                        RoutePicker().frame(width: 52, height: 46).accessibilityLabel("Audio output")
                    }
                    .padding(.horizontal, 8)
                    .background(Capsule().fill(.ultraThinMaterial).environment(\.colorScheme, .dark))
                    .overlay(Capsule().strokeBorder(.white.opacity(0.12), lineWidth: 0.5))
                    HStack(spacing: 6) {
                        control("backward.fill", "Previous", filled: false) { engine.previous() }
                        Button { engine.togglePlay() } label: {
                            Group {
                                if engine.isLoading {
                                    ProgressView().tint(Color(hex: 0x1B1510))
                                } else {
                                    Image(systemName: engine.isPlaying ? "pause.fill" : "play.fill").font(.system(size: 28))
                                }
                            }
                            .foregroundStyle(Color(hex: 0x1B1510))
                            .frame(width: 62, height: 56)
                            .background(RoundedRectangle(cornerRadius: 16, style: .continuous).fill(Self.accent))
                        }
                        .buttonStyle(DotPressStyle())
                        .accessibilityLabel(engine.isPlaying ? "Pause" : "Play")
                        control("forward.fill", "Next", filled: false) { engine.next() }
                    }
                    .padding(6)
                    .background(RoundedRectangle(cornerRadius: 22, style: .continuous).fill(.ultraThinMaterial).environment(\.colorScheme, .dark))
                    .overlay(RoundedRectangle(cornerRadius: 22, style: .continuous).strokeBorder(.white.opacity(0.12), lineWidth: 0.5))
                }
                .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .bottom)
                .padding(.bottom, bottom)

                // grabber
                Button { dismiss() } label: {
                    Capsule().fill(.white.opacity(0.45)).frame(width: 40, height: 5)
                        .padding(.vertical, 8).padding(.horizontal, 24)
                }
                .frame(maxWidth: .infinity)
                .padding(.top, insets.top + 4)
                .accessibilityLabel("Close player")
            }
            .frame(width: w, height: h)
          }
          .ignoresSafeArea()
        }
        .offset(y: dragDown)
        .gesture(
            DragGesture(minimumDistance: 20)
                .onChanged { g in if g.translation.height > 0, abs(g.translation.height) > abs(g.translation.width) { dragDown = g.translation.height } }
                .onEnded { g in
                    if g.translation.height > 140 || g.predictedEndTranslation.height > 400 { dismiss() }
                    else { withAnimation(.spring(duration: 0.3)) { dragDown = 0 } }
                }
        )
        .statusBarHidden(false)
        .preferredColorScheme(.dark)
        .sheet(isPresented: $showQueue) { QueueSheet().zyx(model).presentationDetents([.medium, .large]) }
        .sheet(isPresented: $showLyrics) { LyricsSheet().zyx(model).presentationDetents([.medium, .large]) }
        .onChange(of: engine.isPlaying, initial: true) { _, playing in spin.set(playing: playing) }
    }

    // MARK: Geometry (useGeo in VinylPlayer.tsx, portrait)

    struct Geo {
        let R: CGFloat, r: CGFloat, rt: CGFloat
        let a0: CGFloat, a1: CGFloat      // the time bar: song start, song end (angles, screen y down)
        let ta0: CGFloat, ta1: CGFloat    // where the two times sit
        let iconsTop: CGFloat

        init(width W: CGFloat, height H: CGFloat, bottomInset: CGFloat) {
            R = (min(W * 1.46, H - 270 - bottomInset * 0.5)).rounded()
            r = R + 18
            rt = r + 14
            let m = PlayerView.edge
            let short: CGFloat = 0.125
            func cut(_ s: CGFloat, _ e: CGFloat) -> (CGFloat, CGFloat) { (s + (e - s) * short, e - (e - s) * short) }
            let A0 = acos(min(1, m / r)), A1 = acos(min(1, (W - m) / r))
            let bar = cut(A0, A1)
            a0 = bar.0
            a1 = bar.1
            let times = cut(acos(min(1, m / rt)), acos(min(1, (W - m) / rt)))
            ta0 = times.0
            ta1 = times.1
            iconsTop = r * sin(A0) + 38
        }
    }

    // MARK: Parts

    private func background(_ id: String) -> some View {
        ZStack {
            Color(hex: 0x1B1510)
            CoverImage(id: id, radius: 0)
                .scaleEffect(1.6)
                .blur(radius: 60)
                .opacity(0.9)
            LinearGradient(colors: [.black.opacity(0.15), .black.opacity(0.45)], startPoint: .top, endPoint: .bottom)
        }
        .clipped()
    }

    /// The record: black disc with fine grooves, the cover as its label, turning while playing.
    private func record(_ id: String, g: Geo) -> some View {
        let R = g.R, LR = g.R * Self.label
        return ZStack {
            Circle().fill(Color(hex: 0x0B0B0B))
            Canvas { ctx, size in
                let c = CGPoint(x: size.width / 2, y: size.height / 2)
                var rr = LR + 4
                while rr < R - 2 {
                    ctx.stroke(Path(ellipseIn: CGRect(x: c.x - rr, y: c.y - rr, width: rr * 2, height: rr * 2)),
                               with: .color(.white.opacity(0.035)), lineWidth: 1)
                    rr += 3.5
                }
            }
            TimelineView(.animation(paused: !engine.isPlaying)) { t in
                CoverImage(id: id, radius: LR)
                    .frame(width: LR * 2, height: LR * 2)
                    .clipShape(Circle())
                    .rotationEffect(.degrees(spin.angle(at: t.date)))
            }
            Circle().strokeBorder(.black.opacity(0.6), lineWidth: 6).frame(width: LR * 2 + 6, height: LR * 2 + 6)
        }
        .frame(width: R * 2, height: R * 2)
        .offset(x: -R, y: -R)
        .shadow(color: .black.opacity(0.5), radius: 20)
        .allowsHitTesting(false)
    }

    /// The time bar along the record's edge; the knob follows the song, touch or drag along it to seek.
    private func timeBar(_ g: Geo) -> some View {
        let duration = max(engine.duration, 1)
        let k = CGFloat(min(1, max(0, (scrub ?? engine.position) / duration)))
        let angle = g.a0 + (g.a1 - g.a0) * k
        let knob = CGPoint(x: g.r * cos(angle), y: g.r * sin(angle))
        return ZStack(alignment: .topLeading) {
            arc(g.r, from: g.a0, to: g.a1).stroke(.white.opacity(0.22), style: StrokeStyle(lineWidth: 3, lineCap: .round))
            arc(g.r, from: g.a0, to: angle).stroke(Self.accent, style: StrokeStyle(lineWidth: 3, lineCap: .round))
            Circle().fill(.white).frame(width: scrub == nil ? 13 : 18, height: scrub == nil ? 13 : 18)
                .position(knob)
            timeLabel(Core.clock(scrub ?? engine.position), g.rt, g.ta0, leading: true)
            timeLabel(Core.clock(engine.duration), g.rt, g.ta1, leading: false)
        }
        .contentShape(arcHitShape(g))
        .gesture(
            DragGesture(minimumDistance: 0)
                .onChanged { v in scrub = seconds(at: v.location, g: g, duration: duration) }
                .onEnded { v in
                    engine.seek(to: seconds(at: v.location, g: g, duration: duration))
                    scrub = nil
                }
        )
    }

    private func arc(_ radius: CGFloat, from: CGFloat, to: CGFloat) -> Path {
        var p = Path()
        p.addArc(center: .zero, radius: radius, startAngle: .radians(from), endAngle: .radians(to), clockwise: to < from)
        return p
    }

    /// A band along the arc that takes the touches (so the rest of the screen stays free).
    private func arcHitShape(_ g: Geo) -> some Shape {
        arc(g.r, from: g.a0 + 0.04, to: g.a1 - 0.04).strokedPath(StrokeStyle(lineWidth: 56, lineCap: .round))
    }

    private func seconds(at point: CGPoint, g: Geo, duration: Double) -> Double {
        let theta = atan2(point.y, point.x)
        let k = (theta - g.a0) / (g.a1 - g.a0)
        return Double(min(1, max(0, k))) * duration
    }

    /// A time on the curve, turned along it (the foot on the curve, the top towards the record).
    private func timeLabel(_ text: String, _ radius: CGFloat, _ angle: CGFloat, leading: Bool) -> some View {
        Text(text)
            .font(.system(size: 13, weight: .semibold))
            .foregroundStyle(Self.ink2)
            .fixedSize()
            .rotationEffect(.radians(Double(angle) - .pi / 2), anchor: .center)
            .position(x: radius * cos(angle) + (leading ? 14 : -14), y: radius * sin(angle) + 4)
    }

    private func icon(_ symbol: String, _ label: String, on: Bool, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Image(systemName: symbol).font(.system(size: 21, weight: .medium))
                .foregroundStyle(on ? Self.accent : Self.ink2)
                .frame(width: 44, height: 40)
        }
        .accessibilityLabel(label)
        .accessibilityAddTraits(on ? .isSelected : [])
    }

    private func control(_ symbol: String, _ label: String, filled: Bool, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Image(systemName: symbol).font(.system(size: 24)).foregroundStyle(Self.ink)
                .frame(width: 62, height: 56)
        }
        .buttonStyle(DotPressStyle())
        .accessibilityLabel(label)
    }
}

/// The label's turn: 3 turns a minute while playing; stops where it is on pause.
struct Spin {
    private var base: Double = 0
    private var since: Date?

    func angle(at date: Date) -> Double {
        guard let since else { return base }
        return base + date.timeIntervalSince(since) * 18   // 3 rpm = 18° a second
    }

    mutating func set(playing: Bool) {
        if playing, since == nil {
            since = Date()
        } else if !playing, since != nil {
            base = angle(at: Date())
            since = nil
        }
    }
}

/// The system's output picker (AirPods, speaker, AirPlay) behind the headphones icon.
struct RoutePicker: UIViewRepresentable {
    func makeUIView(context: Context) -> AVRoutePickerView {
        let view = AVRoutePickerView()
        view.tintColor = UIColor(white: 0.95, alpha: 1)
        view.activeTintColor = UIColor(red: 0.91, green: 0.79, blue: 0.63, alpha: 1)
        view.prioritizesVideoDevices = false
        return view
    }

    func updateUIView(_ view: AVRoutePickerView, context: Context) {}
}

/// A vertical volume bar for the phone's volume. iOS only lets apps set the volume through MPVolumeView's slider,
/// so a hidden one is kept and driven from here; the bar follows the hardware buttons too.
struct VolumeBar: View {
    @State private var level: Float = AVAudioSession.sharedInstance().outputVolume
    @State private var holder = VolumeHolder()

    var body: some View {
        GeometryReader { geo in
            let h = geo.size.height
            ZStack(alignment: .bottom) {
                Capsule().fill(.white.opacity(0.22)).frame(width: 6)
                Capsule().fill(.white.opacity(0.92)).frame(width: 6, height: max(6, h * CGFloat(level)))
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .contentShape(Rectangle())
            .gesture(DragGesture(minimumDistance: 0).onChanged { v in
                let value = Float(min(1, max(0, 1 - v.location.y / max(h, 1))))
                level = value
                holder.set(value)
            })
            .background(HiddenVolumeView(holder: holder).frame(width: 1, height: 1).opacity(0.01))
        }
        .onReceive(NotificationCenter.default.publisher(for: Notification.Name("SystemVolumeDidChange")).receive(on: RunLoop.main)) { _ in
            level = AVAudioSession.sharedInstance().outputVolume
        }
        .onAppear { level = AVAudioSession.sharedInstance().outputVolume }
        .accessibilityElement()
        .accessibilityLabel("Volume")
        .accessibilityValue("\(Int(level * 100)) percent")
        .accessibilityAdjustableAction { dir in
            let step: Float = dir == .increment ? 0.0625 : -0.0625
            level = min(1, max(0, level + step))
            holder.set(level)
        }
    }
}

final class VolumeHolder {
    weak var slider: UISlider?
    func set(_ value: Float) { slider?.setValue(value, animated: false); slider?.sendActions(for: .valueChanged) }
}

struct HiddenVolumeView: UIViewRepresentable {
    let holder: VolumeHolder

    func makeUIView(context: Context) -> MPVolumeView {
        let view = MPVolumeView(frame: CGRect(x: -100, y: -100, width: 1, height: 1))
        view.showsVolumeSlider = true
        holder.slider = view.subviews.compactMap { $0 as? UISlider }.first
        return view
    }

    func updateUIView(_ view: MPVolumeView, context: Context) {
        if holder.slider == nil { holder.slider = view.subviews.compactMap { $0 as? UISlider }.first }
    }
}
