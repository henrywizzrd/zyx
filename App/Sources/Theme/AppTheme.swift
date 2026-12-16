import SwiftUI

/// The app's theme, chosen in Theme (account page):
///  - style: Dot (solid, raised and recessed) or Glass (everything in glass over a background)
///  - Dot: System / Light / Dark
///  - Glass: background Light / Dark / Photo (a picture from the phone's library), and how clear the glass is
/// All four are kept in UserDefaults through @AppStorage with the keys below.
enum AppTheme {
    static let styleKey = "themeStyle"
    static let dotSchemeKey = "themeDotScheme"
    static let glassBackgroundKey = "themeGlassBackground"
    static let clarityKey = "themeGlassClarity"

    enum Style: String, CaseIterable { case dot, glass }
    enum DotScheme: String, CaseIterable { case system, light, dark }
    enum GlassBackground: String, CaseIterable { case light, dark, photo }

    /// The light or dark mode the app is forced into; nil follows the phone.
    /// Glass over a photo is drawn as dark (white text with a soft shadow, as on ZYX Lab).
    static func scheme(style: Style, dot: DotScheme, glass: GlassBackground) -> ColorScheme? {
        switch style {
        case .dot:
            switch dot {
            case .system: return nil
            case .light: return .light
            case .dark: return .dark
            }
        case .glass:
            return glass == .light ? .light : .dark
        }
    }

    /// Clarity 0 = fully clear, 1 = frosted. Apple's own glass (dock, mini player) has only two kinds:
    /// clear up to half the slider, regular (frosted, still a little see-through) past it.
    static func dockIsFrosted(_ clarity: Double) -> Bool { clarity > 0.5 }
}
