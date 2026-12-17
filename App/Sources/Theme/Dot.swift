import SwiftUI
import UIKit

/// Dot style: black and white with one red dot, solid surfaces, depth from raised and recessed shapes.
/// Colours match the React Native app's DOT_LIGHT / DOT_DARK and DOT_LOOK_* in src/theme/skin.ts.
struct DotPalette {
    let dark: Bool
    let bg: Color       // page
    let up: Color       // raised surface: cards, round buttons
    let dn: Color       // recessed surface: trays, fields, chosen tab, pill buttons
    let float: Color    // dock and mini player
    let text: Color
    let text2: Color
    let border: Color
    let red: Color
    /// Glass style (Theme › Style › Glass): surfaces are glass over the background, see GlassSurface.swift.
    var glass = false
    /// Glass clarity, 0 clear → 1 frosted (Theme › Clarity).
    var clarity = 0.3

    /// Colours for the Glass style. Dark is used over the dark background and over photos (white text).
    /// up / dn / float are see-through, for the few places that fill a shape with them directly.
    static func glassPalette(_ scheme: ColorScheme, clarity: Double) -> DotPalette {
        scheme == .dark
            ? DotPalette(dark: true, bg: Color(hex: 0x0A0A0A), up: .white.opacity(0.14), dn: .black.opacity(0.22),
                         float: .white.opacity(0.14), text: Color(hex: 0xF7F7F4), text2: .white.opacity(0.72),
                         border: .white.opacity(0.18), red: Color(hex: 0xFF453A), glass: true, clarity: clarity)
            : DotPalette(dark: false, bg: Color(hex: 0xECECEA), up: .white.opacity(0.55), dn: .black.opacity(0.06),
                         float: .white.opacity(0.55), text: Color(hex: 0x0E0E0E), text2: Color(hex: 0x4A4A46),
                         border: .white.opacity(0.7), red: Color(hex: 0xD42E24), glass: true, clarity: clarity)
    }

    static func of(_ scheme: ColorScheme) -> DotPalette {
        scheme == .dark
            ? DotPalette(dark: true, bg: Color(hex: 0x0A0A0A), up: Color(hex: 0x1A1A1A), dn: Color(hex: 0x030303),
                         float: Color(hex: 0x1C1C1C), text: Color(hex: 0xF2F2EE), text2: Color(hex: 0x8C8C87),
                         border: Color(hex: 0x262626), red: Color(hex: 0xFF453A))
            : DotPalette(dark: false, bg: Color(hex: 0xECECEA), up: Color(hex: 0xFBFBFA), dn: Color(hex: 0xDFDFDC),
                         float: Color(hex: 0xFBFBFA), text: Color(hex: 0x0E0E0E), text2: Color(hex: 0x6F6F6A),
                         border: Color(hex: 0xD4D4D0), red: Color(hex: 0xD42E24))
    }
}

private struct DotPaletteKey: EnvironmentKey {
    static let defaultValue = DotPalette.of(.light)
}

private struct GlassBackdropKey: EnvironmentKey {
    static let defaultValue: GlassBackdrop? = nil
}

extension EnvironmentValues {
    var dot: DotPalette {
        get { self[DotPaletteKey.self] }
        set { self[DotPaletteKey.self] = newValue }
    }
    /// What glass surfaces show through in the Glass style (set at the app's root, nil in Dot).
    var glassBackdrop: GlassBackdrop? {
        get { self[GlassBackdropKey.self] }
        set { self[GlassBackdropKey.self] = newValue }
    }
}

extension Color {
    init(hex: UInt32) {
        self.init(red: Double((hex >> 16) & 0xFF) / 255, green: Double((hex >> 8) & 0xFF) / 255, blue: Double(hex & 0xFF) / 255)
    }
}

extension Font {
    /// Every text in Dot uses the pixel font (Handjet-based, has Vietnamese).
    static func dot(_ size: CGFloat, bold: Bool = false) -> Font {
        .custom(bold ? "ZyxDot-Bold" : "ZyxDot-Regular", size: size)
    }
}

// MARK: Surfaces

/// Raised: light top edge plus a soft shadow under it.
struct DotRaised: View {
    var radius: CGFloat
    var floating = false
    @Environment(\.dot) private var dot

    var body: some View {
        if dot.glass {
            ThemedGlass(radius: radius, floating: floating)
        } else {
            solid
        }
    }

    private var solid: some View {
        RoundedRectangle(cornerRadius: radius, style: .continuous)
            .fill((floating ? dot.float : dot.up)
                .shadow(.inner(color: dot.dark ? .white.opacity(0.10) : .white, radius: 0, x: 0, y: 1)))
            .shadow(color: .black.opacity(dot.dark ? 0.6 : 0.07), radius: dot.dark ? 0.5 : 1, x: 0, y: 1)
            .shadow(color: .black.opacity(dot.dark ? (floating ? 0.8 : 0.7) : (floating ? 0.16 : 0.09)),
                    radius: floating ? 13 : 8, x: 0, y: floating ? 12 : 8)
    }
}

/// Recessed: pressed into the page, inner shadow at the top and a light line at the bottom.
struct DotRecessed: View {
    var radius: CGFloat
    @Environment(\.dot) private var dot

    var body: some View {
        if dot.glass {
            ThemedGlass(radius: radius, kind: .recessed)
        } else {
            solid
        }
    }

    private var solid: some View {
        RoundedRectangle(cornerRadius: radius, style: .continuous)
            .fill(dot.dn
                .shadow(.inner(color: .black.opacity(dot.dark ? 1 : 0.14), radius: dot.dark ? 3 : 2.5, x: 0, y: 2))
                .shadow(.inner(color: .white.opacity(dot.dark ? 0.07 : 0.9), radius: 0, x: 0, y: -1)))
    }
}

extension View {
    func raised(_ radius: CGFloat) -> some View { background(DotRaised(radius: radius)) }
    /// Dock, mini player, popups. In Glass: Apple's glass, and what is inside it is drawn as plain tints, not as
    /// more glass over the background (it floats over the page, not on the background).
    func floating(_ radius: CGFloat) -> some View {
        background(DotRaised(radius: radius, floating: true)).environment(\.insideFloatingGlass, true)
    }
    func recessed(_ radius: CGFloat) -> some View { background(DotRecessed(radius: radius)) }
}

/// A round raised button with an SF Symbol, 44 pt touch area at least.
struct DotRoundButton: View {
    let symbol: String
    let label: String
    var size: CGFloat = 44
    var iconSize: CGFloat = 17
    let action: () -> Void
    @Environment(\.dot) private var dot

    var body: some View {
        Button(action: action) {
            Image(systemName: symbol)
                .font(.system(size: iconSize, weight: .semibold))
                .foregroundStyle(dot.text)
                .frame(width: size, height: size)
                // Glass: these sit in headers over scrolling content, so Apple's own glass (DotRaised floating)
                .background(DotRaised(radius: size / 2, floating: dot.glass))
                .contentShape(Circle())
        }
        .buttonStyle(DotPressStyle())
        .accessibilityLabel(label)
    }
}

/// A recessed pill button (Play, Shuffle…): pill buttons sit in the page in Dot.
struct DotPillButton: View {
    let title: String
    var symbol: String?
    let action: () -> Void
    @Environment(\.dot) private var dot

    var body: some View {
        Button(action: action) {
            HStack(spacing: 6) {
                if let symbol { Image(systemName: symbol).font(.system(size: 13, weight: .semibold)) }
                Text(title).font(.dot(16, bold: true))
            }
            .foregroundStyle(dot.text)
            .padding(.horizontal, 18)
            .frame(height: 40)
            // Glass: Apple's glass, since pill buttons also sit on covers and pictures (Play on a mix card)
            .background { if dot.glass { DotRaised(radius: 20, floating: true) } else { DotRecessed(radius: 20) } }
            .contentShape(Capsule())
        }
        .buttonStyle(DotPressStyle())
    }
}

/// Press feedback: a small scale down, quick.
/// When the last Dot button was let go: the log compares it with when a page was pushed and shown (17/12, Tyson:
/// See all pages felt slow to open; the log had no line for that wait).
@MainActor
enum PressClock {
    static var released: CFTimeInterval = 0
    static var pushed: CFTimeInterval = 0
}

struct DotPressStyle: ButtonStyle {
    /// Size while pressed (the lab's round Search button grows to 1.12 instead of shrinking).
    var scale: CGFloat = 0.96

    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            // in Glass the button's glass reacts to the touch itself (Apple's interactive glass)
            .environment(\.glassInteractive, true)
            .scaleEffect(configuration.isPressed ? scale : 1)
            .animation(.easeOut(duration: 0.12), value: configuration.isPressed)
            .onChange(of: configuration.isPressed) { _, pressed in
                if !pressed { PressClock.released = CACurrentMediaTime() }
            }
    }
}

/// Section title used on Home and Library.
struct DotSectionTitle: View {
    let text: String
    @Environment(\.dot) private var dot

    var body: some View {
        Text(text)
            .font(.dot(22, bold: true))
            .foregroundStyle(dot.text)
            .frame(maxWidth: .infinity, alignment: .leading)
    }
}

/// Lets a pushed page be swiped back even though the navigation bar is hidden (Dot draws its own headers).
extension UINavigationController: UIGestureRecognizerDelegate {
    override open func viewDidLoad() {
        super.viewDidLoad()
        interactivePopGestureRecognizer?.delegate = self
    }

    public func gestureRecognizerShouldBegin(_ gestureRecognizer: UIGestureRecognizer) -> Bool {
        viewControllers.count > 1
    }
}
