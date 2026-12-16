import CoreImage
import PhotosUI
import SwiftUI
import UIKit

// MARK: Photo theme store

/// The background photo the user picked in Theme › Photos, and a blurred copy made once when it is picked.
/// The blurred copy is what "baked" glass cards show, so scrolling only moves a picture and never blurs anything.
@MainActor
@Observable
final class PhotoTheme {
    static let shared = PhotoTheme()

    private(set) var photo: UIImage?
    private(set) var blurred: UIImage?
    private(set) var working = false

    private static var folder: URL {
        let url = FileManager.default.urls(for: .applicationSupportDirectory, in: .userDomainMask)[0]
            .appendingPathComponent("PhotoTheme", isDirectory: true)
        try? FileManager.default.createDirectory(at: url, withIntermediateDirectories: true)
        return url
    }
    private static var photoURL: URL { folder.appendingPathComponent("photo.jpg") }
    private static var blurURL: URL { folder.appendingPathComponent("photo-blur.jpg") }

    private init() {
        photo = UIImage(contentsOfFile: Self.photoURL.path)
        blurred = UIImage(contentsOfFile: Self.blurURL.path)
    }

    /// Keeps the picked image (at most 1800 px on the long side) and makes the blurred copy off the main thread.
    func set(_ data: Data) async {
        working = true
        defer { working = false }
        let made = await Task.detached(priority: .userInitiated) { () -> (Data, Data)? in
            guard let source = UIImage(data: data) else { return nil }
            let photo = Self.downscale(source, longSide: 1800)
            guard let blur = Self.blur(photo, radius: 22),
                  let p = photo.jpegData(compressionQuality: 0.9),
                  let b = blur.jpegData(compressionQuality: 0.85) else { return nil }
            return (p, b)
        }.value
        guard let made else {
            Log.add(.error, "theme photo could not be read")
            return
        }
        let (p, b) = made
        try? p.write(to: Self.photoURL, options: .atomic)
        try? b.write(to: Self.blurURL, options: .atomic)
        photo = UIImage(data: p)
        blurred = UIImage(data: b)
        Log.add(.ui, "theme photo set · \(p.count / 1024) KB, blurred copy \(b.count / 1024) KB")
    }

    nonisolated private static func downscale(_ image: UIImage, longSide: CGFloat) -> UIImage {
        let size = image.size
        let scale = min(1, longSide / max(size.width, size.height))
        let target = CGSize(width: (size.width * scale).rounded(), height: (size.height * scale).rounded())
        let format = UIGraphicsImageRendererFormat()
        format.scale = 1
        format.opaque = true
        return UIGraphicsImageRenderer(size: target, format: format).image { _ in
            image.draw(in: CGRect(origin: .zero, size: target))
        }
    }

    /// Blurred at half size (a wide blur hides the lost detail) and scaled back, so it lines up with the photo.
    nonisolated private static func blur(_ image: UIImage, radius: Double) -> UIImage? {
        let small = downscale(image, longSide: max(image.size.width, image.size.height) / 2)
        guard let input = CIImage(image: small) else { return nil }
        let blurred = input.clampedToExtent()
            .applyingFilter("CIGaussianBlur", parameters: [kCIInputRadiusKey: radius])
            .applyingFilter("CIColorControls", parameters: [kCIInputSaturationKey: 1.25])
            .cropped(to: input.extent)
        let context = CIContext(options: [.useSoftwareRenderer: false])
        guard let cg = context.createCGImage(blurred, from: input.extent) else { return nil }
        return downscale(UIImage(cgImage: cg), longSide: max(image.size.width, image.size.height))
    }
}

// MARK: Test page

/// Test page (Theme › Photos): the picked photo as the background, a dock, two tiles and 20 playlist cards in glass,
/// with a switch between the ways of drawing the glass so they can be compared by scrolling on the phone.
///  - Baked: each card shows its piece of the pre-blurred photo (no live blur at all)
///  - Baked + edge: the same, with the rim bent by a Metal shader (Glass.metal)
///  - System: Apple's own Liquid Glass on every card (iOS 26), grouped in one GlassEffectContainer
/// The dock is always Apple's glass. The fps meter runs while the page is open.
struct GlassTestView: View {
    enum Mode: String, CaseIterable, Identifiable {
        case baked = "Baked", edge = "Baked + edge", system = "System"
        var id: String { rawValue }
    }

    @Environment(FPSMeter.self) private var meter
    @Environment(\.dismiss) private var dismiss
    @State private var theme = PhotoTheme.shared
    @State private var mode: Mode = .edge
    @State private var clear = true
    @State private var pick: PhotosPickerItem?
    @State private var meterWasOn = false
    @State private var tab = 0

    private let cards = (0..<20).map { i in
        TestCard(id: i,
                 title: ["Late drive", "Rain on glass", "Morning set", "Slow tide", "Night bus", "Paper moons",
                         "Coastline", "After hours", "Soft static", "Low sun"][i % 10],
                 count: 8 + (i * 7) % 40,
                 hue: Double(i) / 20)
    }

    var body: some View {
        GeometryReader { root in
            let screen = CGSize(width: root.size.width + root.safeAreaInsets.leading + root.safeAreaInsets.trailing,
                                height: root.size.height + root.safeAreaInsets.top + root.safeAreaInsets.bottom)
            ZStack {
                background(screen)
                ScrollView {
                    content(screen)
                        .padding(.horizontal, 16)
                        .padding(.top, 8)
                        .padding(.bottom, 120)
                }
                .scrollIndicators(.hidden)
            }
            .safeAreaInset(edge: .top, spacing: 0) { topBar }
            .overlay(alignment: .bottom) { dock.padding(.bottom, 8) }
        }
        .toolbar(.hidden, for: .navigationBar)
        .onAppear {
            meterWasOn = meter.isOn
            if !meter.isOn { meter.setOn(true) }
        }
        .onDisappear { if !meterWasOn { meter.setOn(false) } }
        // the reading of the way just left, so the log shows each way's fps side by side
        .onChange(of: mode) { old, new in
            Log.add(.ui, "glass test · \(old.rawValue) ran at \(meter.fps) fps, worst \(Int(meter.worstMs.rounded())) ms → \(new.rawValue)")
        }
        .onChange(of: pick) { _, item in
            guard let item else { return }
            Task {
                if let data = try? await item.loadTransferable(type: Data.self) { await theme.set(data) }
                pick = nil
            }
        }
    }

    // MARK: Parts

    @ViewBuilder
    private func background(_ screen: CGSize) -> some View {
        Group {
            if let photo = theme.photo {
                Image(uiImage: photo).resizable().scaledToFill()
            } else {
                LinearGradient(colors: [Color(red: 0.15, green: 0.35, blue: 0.55), Color(red: 0.85, green: 0.55, blue: 0.35)],
                               startPoint: .top, endPoint: .bottom)
            }
        }
        .frame(width: screen.width, height: screen.height)
        .clipped()
        .ignoresSafeArea()
    }

    private var topBar: some View {
        VStack(spacing: 8) {
            HStack(spacing: 10) {
                Button { dismiss() } label: {
                    Image(systemName: "chevron.left").font(.system(size: 17, weight: .semibold))
                        .frame(width: 40, height: 40)
                }
                .accessibilityLabel("Back")
                .background(.ultraThinMaterial, in: Circle())
                Text("\(meter.fps) fps · \(Int(meter.worstMs.rounded())) ms")
                    .font(.system(size: 13, weight: .semibold, design: .monospaced))
                    .foregroundStyle(meter.fps >= 110 ? Color.primary : Color.red)
                    .padding(.horizontal, 10).frame(height: 32)
                    .background(.ultraThinMaterial, in: Capsule())
                Spacer(minLength: 0)
                PhotosPicker(selection: $pick, matching: .images) {
                    Label(theme.working ? "Working…" : "Photo", systemImage: "photo")
                        .font(.system(size: 14, weight: .semibold))
                        .padding(.horizontal, 12).frame(height: 36)
                }
                .background(.ultraThinMaterial, in: Capsule())
                .disabled(theme.working)
            }
            Picker("Glass", selection: $mode) {
                ForEach(Mode.allCases) { Text($0.rawValue).tag($0) }
            }
            .pickerStyle(.segmented)
            if mode == .system {
                Toggle("Clear glass (off: regular)", isOn: $clear).font(.system(size: 14))
                    .padding(.horizontal, 12).frame(height: 36)
                    .background(.ultraThinMaterial, in: Capsule())
            }
        }
        .foregroundStyle(.primary)
        .padding(.horizontal, 16)
        .padding(.bottom, 8)
    }

    @ViewBuilder
    private func content(_ screen: CGSize) -> some View {
        let grid = VStack(spacing: 12) {
            HStack(spacing: 12) {
                tile("Notifications", symbol: "bell", screen: screen)
                tile("My QR code", symbol: "qrcode", screen: screen)
            }
            LazyVGrid(columns: [GridItem(.flexible(), spacing: 12), GridItem(.flexible(), spacing: 12)], spacing: 12) {
                ForEach(cards) { card in playlistCard(card, screen: screen) }
            }
        }
        if mode == .system {
            if #available(iOS 26.0, *) {
                GlassEffectContainer(spacing: 12) { grid }
            } else {
                grid
            }
        } else {
            grid
        }
    }

    private func tile(_ title: String, symbol: String, screen: CGSize) -> some View {
        HStack(spacing: 10) {
            Image(systemName: symbol).font(.system(size: 17, weight: .semibold))
            Text(title).font(.system(size: 15, weight: .semibold)).lineLimit(1)
            Spacer(minLength: 0)
        }
        .foregroundStyle(.white)
        .shadow(color: .black.opacity(0.35), radius: 2, y: 1)
        .padding(.horizontal, 14)
        .frame(height: 56)
        .glassCard(mode: mode, clear: clear, radius: 20, screen: screen, blurred: theme.blurred)
    }

    private func playlistCard(_ card: TestCard, screen: CGSize) -> some View {
        VStack(alignment: .leading, spacing: 8) {
            RoundedRectangle(cornerRadius: 14, style: .continuous)
                .fill(LinearGradient(colors: [Color(hue: card.hue, saturation: 0.55, brightness: 0.85),
                                              Color(hue: card.hue + 0.12, saturation: 0.7, brightness: 0.45)],
                                     startPoint: .topLeading, endPoint: .bottomTrailing))
                .aspectRatio(1, contentMode: .fit)
                .overlay(Image(systemName: "music.note").font(.system(size: 28, weight: .semibold))
                    .foregroundStyle(.white.opacity(0.85)))
            Text(card.title).font(.system(size: 15, weight: .semibold)).lineLimit(1)
            Text("\(card.count) songs").font(.system(size: 13)).opacity(0.8)
        }
        .foregroundStyle(.white)
        .shadow(color: .black.opacity(0.3), radius: 2, y: 1)
        .padding(10)
        .glassCard(mode: mode, clear: clear, radius: 22, screen: screen, blurred: theme.blurred)
    }

    @ViewBuilder
    private var dock: some View {
        let row = HStack(spacing: 0) {
            ForEach(Array(["house.fill", "magnifyingglass", "square.stack.fill", "dot.radiowaves.left.and.right"].enumerated()),
                    id: \.offset) { i, symbol in
                Button { tab = i } label: {
                    Image(systemName: symbol).font(.system(size: 20, weight: .semibold))
                        .foregroundStyle(i == tab ? Color.primary : Color.secondary)
                        .frame(maxWidth: .infinity, minHeight: 56)
                        .contentShape(Rectangle())
                }
                .accessibilityLabel(["Home", "Search", "Library", "Live"][i])
            }
        }
        .padding(.horizontal, 8)
        .frame(height: 64)
        .padding(.horizontal, 16)

        if #available(iOS 26.0, *) {
            row.glassEffect(.clear.interactive(), in: Capsule())
                .padding(.horizontal, 16)
        } else {
            row.background(.ultraThinMaterial, in: Capsule()).padding(.horizontal, 16)
        }
    }
}

private struct TestCard: Identifiable {
    let id: Int
    let title: String
    let count: Int
    let hue: Double
}

// MARK: Glass card background

private extension View {
    @ViewBuilder
    func glassCard(mode: GlassTestView.Mode, clear: Bool, radius: CGFloat, screen: CGSize, blurred: UIImage?) -> some View {
        let shape = RoundedRectangle(cornerRadius: radius, style: .continuous)
        switch mode {
        case .baked, .edge:
            background(BakedGlass(blurred: blurred, screen: screen, radius: radius, edge: mode == .edge))
        case .system:
            if #available(iOS 26.0, *) {
                glassEffect(clear ? .clear : .regular, in: shape)
            } else {
                background(.ultraThinMaterial, in: shape)
            }
        }
    }
}

/// A card's glass made from the pre-blurred photo: the part of it that sits behind the card, a light veil,
/// a rim and (edge on) the bent rim from Glass.metal. Nothing here blurs; scrolling just moves the picture.
private struct BakedGlass: View {
    let blurred: UIImage?
    let screen: CGSize
    let radius: CGFloat
    let edge: Bool

    var body: some View {
        let shape = RoundedRectangle(cornerRadius: radius, style: .continuous)
        ZStack {
            Color.clear.overlay(alignment: .topLeading) {
                Group {
                    if let blurred {
                        Image(uiImage: blurred).resizable().scaledToFill()
                    } else {
                        Color.white.opacity(0.12)
                    }
                }
                .frame(width: screen.width, height: screen.height)
                .clipped()
                // line the picture up with the background: move it back by where the card is on screen
                .visualEffect { content, proxy in
                    let f = proxy.frame(in: .global)
                    return content.offset(x: -f.minX, y: -f.minY)
                }
            }
            .clipShape(shape)
            .visualEffect { content, proxy in
                content.layerEffect(ShaderLibrary.glassEdge(.float2(proxy.size), .float(radius), .float(edge ? 16 : 0),
                                                            .float(0.9), .float(0.12)),
                                    maxSampleOffset: .zero, isEnabled: edge)
            }
            shape.fill(.white.opacity(0.06))
            shape.strokeBorder(LinearGradient(colors: [.white.opacity(0.55), .white.opacity(0.08), .white.opacity(0.3)],
                                              startPoint: .topLeading, endPoint: .bottomTrailing),
                               lineWidth: 1)
        }
        .compositingGroup()
        .shadow(color: .black.opacity(0.18), radius: 10, y: 4)
    }
}
