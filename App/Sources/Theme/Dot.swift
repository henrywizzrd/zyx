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

extension EnvironmentValues {
    var dot: DotPalette {
        get { self[DotPaletteKey.self] }
        set { self[DotPaletteKey.self] = newValue }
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
        RoundedRectangle(cornerRadius: radius, style: .continuous)
            .fill(dot.dn
                .shadow(.inner(color: .black.opacity(dot.dark ? 1 : 0.14), radius: dot.dark ? 3 : 2.5, x: 0, y: 2))
                .shadow(.inner(color: .white.opacity(dot.dark ? 0.07 : 0.9), radius: 0, x: 0, y: -1)))
    }
}

extension View {
    func raised(_ radius: CGFloat) -> some View { background(DotRaised(radius: radius)) }
    func floating(_ radius: CGFloat) -> some View { background(DotRaised(radius: radius, floating: true)) }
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
                .background(DotRaised(radius: size / 2))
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
            .background(DotRecessed(radius: 20))
            .contentShape(Capsule())
        }
        .buttonStyle(DotPressStyle())
    }
}

/// Press feedback: a small scale down, quick.
struct DotPressStyle: ButtonStyle {
    /// Size while pressed (the lab's round Search button grows to 1.12 instead of shrinking).
    var scale: CGFloat = 0.96

    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .scaleEffect(configuration.isPressed ? scale : 1)
            .animation(.easeOut(duration: 0.12), value: configuration.isPressed)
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
