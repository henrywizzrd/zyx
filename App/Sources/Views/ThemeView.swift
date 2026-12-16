import PhotosUI
import SwiftUI

/// Theme (from the account page):
///  - Style: Dot or Glass
///  - Dot: Appearance System / Light / Dark
///  - Glass: Background Light / Dark / Photo (choose a picture from the phone), Clarity slider (clear → frosted),
///    with a live preview of cards and the dock on that background
///  - Dock: ZYX or Apple Music
/// This page itself stays in Dot; the rest of the app turns to glass screen by screen.
struct ThemeView: View {
    @Environment(\.dot) private var dot
    @AppStorage("dockStyle") private var dockStyle = "zyx"
    @AppStorage(AppTheme.styleKey) private var style: AppTheme.Style = .dot
    @AppStorage(AppTheme.dotSchemeKey) private var dotScheme: AppTheme.DotScheme = .system
    @AppStorage(AppTheme.glassBackgroundKey) private var glassBackground: AppTheme.GlassBackground = .dark
    @AppStorage(AppTheme.clarityKey) private var clarity = 0.3
    @State private var photos = PhotoTheme.shared
    @State private var pick: PhotosPickerItem?

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 18) {
                DotHeader(title: "Theme", showsBack: true)
                section("Style") {
                    HStack(spacing: 10) {
                        choice("Dot", on: style == .dot) { style = .dot } preview: { dotStylePreview }
                        choice("Glass", on: style == .glass) { style = .glass } preview: { glassStylePreview }
                    }
                }
                if style == .dot {
                    section("Appearance") {
                        segment([("System", .system), ("Light", .light), ("Dark", .dark)] as [(String, AppTheme.DotScheme)], $dotScheme)
                    }
                } else {
                    section("Background") {
                        segment([("Light", .light), ("Dark", .dark), ("Photo", .photo)] as [(String, AppTheme.GlassBackground)], $glassBackground)
                        if glassBackground == .photo { photoRow }
                    }
                    section("Clarity") {
                        VStack(spacing: 12) {
                            GlassPreview(background: glassBackground, clarity: clarity)
                                .frame(height: 210)
                            Slider(value: $clarity, in: 0...1) { editing in
                                if !editing {
                                    Log.add(.ui, "theme · glass clarity \(Int(clarity * 100))% · dock \(AppTheme.dockIsFrosted(clarity) ? "frosted (regular)" : "clear")")
                                }
                            }
                                .tint(dot.text)
                                .accessibilityLabel("Glass clarity")
                                .accessibilityValue(clarity < 0.05 ? "Clear" : clarity > 0.95 ? "Frosted" : "\(Int(clarity * 100)) percent frosted")
                            HStack {
                                Text("Clear").font(.dot(14)).foregroundStyle(dot.text2)
                                Spacer()
                                Text(AppTheme.dockIsFrosted(clarity) ? "Dock: frosted" : "Dock: clear")
                                    .font(.dot(14)).foregroundStyle(dot.text2)
                                Spacer()
                                Text("Frosted").font(.dot(14)).foregroundStyle(dot.text2)
                            }
                        }
                        .padding(14)
                        .background(PanelWell(radius: 22))
                    }
                }
                section("Dock") {
                    HStack(spacing: 10) {
                        choice("ZYX", on: dockStyle != "apple") { dockStyle = "zyx" } preview: { zyxPreview }
                        choice("Apple Music", on: dockStyle == "apple") { dockStyle = "apple" } preview: { applePreview }
                    }
                }
            }
            .padding(.horizontal, 20)
            .padding(.bottom, 40)
            .animation(.easeOut(duration: 0.2), value: style)
            .animation(.easeOut(duration: 0.2), value: glassBackground)
        }
        .themePage()
        .toolbar(.hidden, for: .navigationBar)
        .onChange(of: pick) { _, item in
            guard let item else { return }
            Task {
                if let data = try? await item.loadTransferable(type: Data.self) { await photos.set(data) }
                pick = nil
            }
        }
        .onChange(of: style) { _, v in Log.add(.ui, "theme · style \(v.rawValue)") }
        .onChange(of: dotScheme) { _, v in Log.add(.ui, "theme · dot appearance \(v.rawValue)") }
        .onChange(of: glassBackground) { _, v in Log.add(.ui, "theme · glass background \(v.rawValue)") }
    }

    // MARK: Parts

    private func section<C: View>(_ title: String, @ViewBuilder content: () -> C) -> some View {
        VStack(alignment: .leading, spacing: 10) {
            DotSectionTitle(text: title)
            content()
        }
    }

    /// The chosen photo, and a button to pick another from the library.
    private var photoRow: some View {
        HStack(spacing: 12) {
            Group {
                if let photo = photos.photo {
                    Image(uiImage: photo).resizable().scaledToFill()
                } else {
                    Image(systemName: "photo").font(.system(size: 20, weight: .medium)).foregroundStyle(dot.text2)
                        .frame(maxWidth: .infinity, maxHeight: .infinity)
                }
            }
            .frame(width: 52, height: 52)
            .background(DotRaised(radius: 14))
            .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
            VStack(alignment: .leading, spacing: 2) {
                Text(photos.photo == nil ? "No photo yet" : "Your photo").font(.dot(18, bold: true)).foregroundStyle(dot.text)
                Text(photos.working ? "Preparing…" : "From your library").font(.dot(14)).foregroundStyle(dot.text2)
            }
            Spacer(minLength: 0)
            PhotosPicker(selection: $pick, matching: .images) {
                Text(photos.photo == nil ? "Choose" : "Change").font(.dot(16, bold: true)).foregroundStyle(dot.text)
                    .padding(.horizontal, 16).frame(height: 40)
                    .background(DotRaised(radius: 20))
            }
            .buttonStyle(DotPressStyle())
            .disabled(photos.working)
        }
        .padding(12)
        .background(PanelWell(radius: 22))
    }

    /// A row of options in a well; the chosen one is a raised block (as the dock switch in Settings).
    private func segment<T: Hashable>(_ items: [(String, T)], _ selection: Binding<T>) -> some View {
        HStack(spacing: 4) {
            ForEach(items.indices, id: \.self) { i in
                let on = selection.wrappedValue == items[i].1
                Button { selection.wrappedValue = items[i].1 } label: {
                    HStack(spacing: 6) {
                        Text(items[i].0).font(.dot(17, bold: on)).foregroundStyle(on ? dot.text : dot.text2)
                        if on { Circle().fill(dot.red).frame(width: 6, height: 6) }
                    }
                    .frame(maxWidth: .infinity, minHeight: 44)
                    .background { if on { DotRaised(radius: 21) } }
                    .contentShape(Rectangle())
                }
                .buttonStyle(DotPressStyle())
                .accessibilityAddTraits(on ? .isSelected : [])
            }
        }
        .padding(4)
        .background(DotRecessed(radius: 25))
    }

    // each choice is a well; the chosen one holds a raised block with a red dot (as the sign-in steps)
    private func choice<P: View>(_ title: String, on: Bool, action: @escaping () -> Void, @ViewBuilder preview: () -> P) -> some View {
        Button(action: action) {
            VStack(alignment: .leading, spacing: 10) {
                preview().frame(height: 74).frame(maxWidth: .infinity)
                HStack {
                    Text(title).font(.dot(17, bold: true)).foregroundStyle(dot.text)
                    Spacer(minLength: 0)
                    if on { Circle().fill(dot.red).frame(width: 8, height: 8) }
                }
            }
            .padding(12)
            .background { if on { DotRaised(radius: 17) } }
            .padding(6)
            .background(PanelWell(radius: 22))
            .contentShape(Rectangle())
        }
        .buttonStyle(DotPressStyle())
        .accessibilityAddTraits(on ? .isSelected : [])
    }

    // MARK: Small drawings

    private var dotStylePreview: some View {
        HStack(spacing: 8) {
            RoundedRectangle(cornerRadius: 10, style: .continuous).fill(dot.up)
                .shadow(color: .black.opacity(dot.dark ? 0.6 : 0.12), radius: 3, y: 2)
                .overlay(alignment: .topTrailing) { Circle().fill(dot.red).frame(width: 6, height: 6).padding(7) }
            RoundedRectangle(cornerRadius: 10, style: .continuous).fill(dot.dn)
        }
        .padding(.vertical, 6)
    }

    private var glassStylePreview: some View {
        ZStack {
            LinearGradient(colors: [Color(hex: 0x3B6E8F), Color(hex: 0xC98A5B)], startPoint: .topLeading, endPoint: .bottomTrailing)
            Circle().fill(Color(hex: 0xF2D27A)).frame(width: 26).offset(x: 24, y: -14)
            RoundedRectangle(cornerRadius: 10, style: .continuous).fill(.white.opacity(0.18))
                .overlay(RoundedRectangle(cornerRadius: 10, style: .continuous).strokeBorder(.white.opacity(0.6), lineWidth: 1))
                .padding(14)
        }
        .clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))
    }

    private var zyxPreview: some View {
        VStack(spacing: 6) {
            Spacer(minLength: 0)
            Capsule().fill(dot.float).frame(height: 30)
                .overlay(HStack(spacing: 14) { ForEach(0..<4) { _ in Circle().fill(dot.text2).frame(width: 7, height: 7) } })
                .shadow(color: .black.opacity(dot.dark ? 0.6 : 0.12), radius: 4, y: 2)
        }
    }

    private var applePreview: some View {
        VStack(spacing: 6) {
            Spacer(minLength: 0)
            Capsule().fill(dot.float).frame(height: 22)
                .overlay(HStack { RoundedRectangle(cornerRadius: 4).fill(dot.text2).frame(width: 16, height: 16); Spacer() }.padding(.horizontal, 4))
            HStack(spacing: 6) {
                Capsule().fill(dot.float).frame(height: 26)
                    .overlay(HStack(spacing: 12) { ForEach(0..<3) { _ in Circle().fill(dot.text2).frame(width: 6, height: 6) } })
                Circle().fill(dot.float).frame(width: 26, height: 26)
            }
        }
        .shadow(color: .black.opacity(dot.dark ? 0.6 : 0.12), radius: 4, y: 2)
    }
}

/// The Glass preview in Theme: the chosen background, two tiles and a card in glass at the current clarity, and the
/// dock in Apple's glass (clear or frosted), so the slider can be judged before the app changes.
private struct GlassPreview: View {
    let background: AppTheme.GlassBackground
    let clarity: Double
    @State private var photos = PhotoTheme.shared

    private static let space = "themeGlassPreview"

    var body: some View {
        GeometryReader { geo in
            let usePhoto = background == .photo && photos.photo != nil
            let dark = background != .light
            let color = background == .light ? Color(hex: 0xECECEA) : Color(hex: 0x0A0A0A)
            let backdrop = GlassBackdrop(photo: usePhoto ? photos.photo : nil, blurred: usePhoto ? photos.blurred : nil,
                                         color: color, size: geo.size, space: Self.space)
            let ink: Color = dark ? .white : Color(hex: 0x0E0E0E)
            ZStack {
                color
                if usePhoto, let photo = photos.photo {
                    Image(uiImage: photo).resizable().scaledToFill().frame(width: geo.size.width, height: geo.size.height).clipped()
                }
                VStack(spacing: 10) {
                    HStack(spacing: 10) {
                        tile("Liked Songs", symbol: "heart.fill", ink: ink, dark: dark, backdrop: backdrop)
                        tile("Late drive", symbol: "music.note", ink: ink, dark: dark, backdrop: backdrop)
                    }
                    tile("Recently played", symbol: "clock", ink: ink, dark: dark, backdrop: backdrop)
                    Spacer(minLength: 0)
                    HStack(spacing: 0) {
                        ForEach(["house.fill", "magnifyingglass", "square.stack.fill", "dot.radiowaves.left.and.right"], id: \.self) {
                            Image(systemName: $0).font(.system(size: 16, weight: .semibold)).foregroundStyle(ink)
                                .frame(maxWidth: .infinity)
                        }
                    }
                    .frame(height: 46)
                    .floatingGlass(clarity: clarity, in: Capsule())
                }
                .padding(12)
            }
            .coordinateSpace(.named(Self.space))
            .clipShape(RoundedRectangle(cornerRadius: 18, style: .continuous))
        }
        .allowsHitTesting(false)   // a picture only; its scaled-to-fill photo must not take touches around it
        .accessibilityElement(children: .ignore)
        .accessibilityLabel("Preview of glass cards and dock")
    }

    private func tile(_ title: String, symbol: String, ink: Color, dark: Bool, backdrop: GlassBackdrop) -> some View {
        HStack(spacing: 8) {
            Image(systemName: symbol).font(.system(size: 14, weight: .semibold))
            Text(title).font(.dot(15, bold: true)).lineLimit(1)
            Spacer(minLength: 0)
        }
        .foregroundStyle(ink)
        .shadow(color: dark ? .black.opacity(0.35) : .clear, radius: 2, y: 1)
        .padding(.horizontal, 12)
        .frame(height: 44)
        .background(GlassSurface(backdrop: backdrop, radius: 16, clarity: clarity, dark: dark))
    }
}
