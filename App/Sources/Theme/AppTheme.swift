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
    /// Glass kind, Clear (false) or Frosted (true). Apple's glass has only these two (17/12: chosen over a slider).
    static let frostedKey = "themeGlassFrosted"
    /// Test switch (17/12): wrap each page in one GlassEffectContainer (build 109's look, glass bent the cards'
    /// own covers and text) or not (the fix). Off by default; to be removed once the comparison is done.
    static let groupGlassKey = "themeGlassGroupTest"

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

    /// DotPalette.clarity is 0 for Clear and 1 for Frosted; Apple's glass is `.clear` or `.regular` from it.
    static func dockIsFrosted(_ clarity: Double) -> Bool { clarity > 0.5 }
}
