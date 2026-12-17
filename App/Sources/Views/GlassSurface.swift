import SwiftUI
import UIKit

/// What glass surfaces sit on: the background picture (sharp and pre-blurred) or a plain colour, its size, and the
/// coordinate space it fills (nil: the whole screen, `.global`), so each surface can show the part of it that is
/// right behind it. `dim` darkens a photo a little so white text stays readable.
struct GlassBackdrop {
    var photo: UIImage?
    var blurred: UIImage?
    var color: Color
    var size: CGSize
    var space: String?
    var dim: Double = 0
}

/// The background picture of a backdrop, drawn at its full size (no offset yet).
private struct BackdropPicture: View {
    let backdrop: GlassBackdrop
    var blur: Double = 0

    var body: some View {
        ZStack {
            backdrop.color
            if let photo = backdrop.photo {
                Image(uiImage: photo).resizable().scaledToFill()
                if blur > 0, let blurred = backdrop.blurred {
                    Image(uiImage: blurred).resizable().scaledToFill().opacity(blur)
                }
                Color.black.opacity(backdrop.dim)
            }
        }
        .frame(width: backdrop.size.width, height: backdrop.size.height)
        .clipped()
    }
}

private extension View {
    /// Moves a full-size backdrop picture back by where this view is, so it lines up with the real background.
    func alignedToBackdrop(_ space: String?) -> some View {
        visualEffect { content, proxy in
            let f = space.map { proxy.frame(in: .named($0)) } ?? proxy.frame(in: .global)
            return content.offset(x: -f.minX, y: -f.minY)
        }
    }
}

/// A glass card or tile made without any live blur, so a page full of them scrolls at full speed:
///  - the part of the background behind it, sharp, with the pre-blurred copy over it (`clarity` 0 → 1: clear →
///    frosted)
///  - the rim bent by Glass.metal (glassEdge), at every clarity, so even clear glass shows refraction
///  - a veil that grows with clarity (lighter when raised, darker when recessed), and a rim highlight
struct GlassSurface: View {
    enum Kind { case raised, recessed }

    let backdrop: GlassBackdrop
    var radius: CGFloat
    var clarity: Double
    var dark: Bool
    var kind: Kind = .raised

    var body: some View {
        let shape = RoundedRectangle(cornerRadius: radius, style: .continuous)
        let r = radius
        // a narrow, gentle rim: the first values (16 pt, bend 0.9, colour split 0.12) smeared the picture into
        // streaks and rainbow lines across the cards (17/12)
        let bezel = min(10, radius * 0.6)
        let recessed = kind == .recessed
        ZStack {
            // Only with a photo: over a plain colour the picture and the bent rim show nothing, so they are skipped.
            // The picture is screen-sized and only moved when drawn, so it takes no touches (it would cover
            // buttons far from this surface, 17/12: most buttons could not be tapped).
            if backdrop.photo != nil {
                Color.clear.overlay(alignment: .topLeading) {
                    BackdropPicture(backdrop: backdrop, blur: clarity)
                        .alignedToBackdrop(backdrop.space)
                }
                .clipShape(shape)
                .visualEffect { content, proxy in
                    content.layerEffect(ShaderLibrary.glassEdge(.float2(proxy.size), .float(r), .float(bezel), .float(0.4),
                                                                .float(0.04)),
                                        maxSampleOffset: .zero)
                }
                .allowsHitTesting(false)
            }
            shape.fill(veil(recessed: recessed))
            if recessed {
                // pressed into the glass: a soft shade along the top inner edge
                shape.stroke(Color.black.opacity(dark ? 0.45 : 0.16), lineWidth: 4)
                    .blur(radius: 3)
                    .offset(y: 2)
                    .clipShape(shape)
            }
            shape.strokeBorder(LinearGradient(colors: rim(recessed: recessed), startPoint: .topLeading, endPoint: .bottomTrailing),
                               lineWidth: 1)
        }
        .compositingGroup()
        .shadow(color: .black.opacity(recessed ? 0 : (dark ? 0.22 : 0.08)), radius: 10, y: 4)
    }

    private func veil(recessed: Bool) -> Color {
        if recessed { return .black.opacity(dark ? 0.10 + 0.12 * clarity : 0.03 + 0.05 * clarity) }
        return dark ? .white.opacity(0.03 + 0.07 * clarity) : .white.opacity(0.10 + 0.30 * clarity)
    }

    private func rim(recessed: Bool) -> [Color] {
        if recessed { return [.black.opacity(dark ? 0.3 : 0.08), .white.opacity(0.04), .white.opacity(dark ? 0.3 : 0.7)] }
        return [.white.opacity(dark ? 0.5 : 0.9), .white.opacity(0.06), .white.opacity(dark ? 0.25 : 0.6)]
    }
}

/// The page background: the Dot colour, or in Glass the backdrop (photo or plain colour), lined up with the
/// screen so glass on the page matches it.
struct ThemeBackground: View {
    @Environment(\.dot) private var dot
    @Environment(\.glassBackdrop) private var backdrop

    var body: some View {
        if dot.glass, let backdrop {
            if backdrop.photo == nil {
                backdrop.color
            } else {
                Color.clear
                    .overlay(alignment: .topLeading) {
                        // screen-sized and moved only when drawn: no touches, or it would cover other views
                        BackdropPicture(backdrop: backdrop).alignedToBackdrop(backdrop.space).allowsHitTesting(false)
                    }
                    .clipped()
                    .contentShape(Rectangle())
            }
        } else {
            dot.bg
        }
    }
}

private struct InsideFloatingGlassKey: EnvironmentKey {
    static let defaultValue = false
}

extension EnvironmentValues {
    /// True inside the dock, the mini player and popups (Apple's glass floating over the page): surfaces in there
    /// are plain tints, since glass made from the background would show the wallpaper instead of the page.
    var insideFloatingGlass: Bool {
        get { self[InsideFloatingGlassKey.self] }
        set { self[InsideFloatingGlassKey.self] = newValue }
    }
    /// True inside a button's label (DotPressStyle): its glass reacts to the touch (Apple's interactive glass).
    var glassInteractive: Bool {
        get { self[GlassInteractiveKey.self] }
        set { self[GlassInteractiveKey.self] = newValue }
    }
}

private struct GlassInteractiveKey: EnvironmentKey {
    static let defaultValue = false
}

private struct HidesOwnGlassKey: EnvironmentKey {
    static let defaultValue = false
}

extension EnvironmentValues {
    /// True for dock pieces whose glass is drawn by DockGlassMorph instead (Glass style): their own floating glass
    /// is left out, so no glass is ever faded (Apple's glass below full opacity turns flat and milky).
    var hidesOwnGlass: Bool {
        get { self[HidesOwnGlassKey.self] }
        set { self[HidesOwnGlassKey.self] = newValue }
    }
}

/// Glass versions of the Dot surfaces, used by DotRaised / DotRecessed / PanelWell when the style is Glass.
/// Since 17/12 every card, tile, well and button is Apple's own glass, like the dock (Clear or Frosted from Theme);
/// raised and recessed look the same (no pressed-in look in Glass). GlassSurface (glass made from the background
/// picture) is kept in the code but no longer used here.
struct ThemedGlass: View {
    let radius: CGFloat
    var kind: GlassSurface.Kind = .raised
    var floating = false
    @Environment(\.dot) private var dot
    @Environment(\.glassBackdrop) private var backdrop
    @Environment(\.insideFloatingGlass) private var inside
    @Environment(\.glassInteractive) private var interactive
    @Environment(\.hidesOwnGlass) private var hidesOwn

    var body: some View {
        let shape = RoundedRectangle(cornerRadius: radius, style: .continuous)
        if floating && hidesOwn {
            Color.clear
        } else if floating {
            // over scrolling content: Apple's own glass, Clear or Frosted as chosen in Theme
            Color.clear.floatingGlass(clarity: dot.clarity, in: shape, interactive: interactive)
        } else if inside {
            // a pill or well inside the dock or a popup: a tint on the glass it sits in
            shape.fill(kind == .raised ? Color.white.opacity(dot.dark ? 0.16 : 0.55)
                                       : Color.black.opacity(dot.dark ? 0.24 : 0.08))
        } else if backdrop != nil {
            Color.clear.floatingGlass(clarity: dot.clarity, in: shape, interactive: interactive)
        } else {
            shape.fill(kind == .raised ? dot.up : dot.dn)
        }
    }
}

private struct ThemePage: ViewModifier {
    @Environment(\.dot) private var dot
    @AppStorage(AppTheme.groupGlassKey) private var group = false

    @ViewBuilder
    func body(content: Content) -> some View {
        if dot.glass && group {
            if #available(iOS 26.0, *) {
                GlassEffectContainer(spacing: 0) { content }
                    .background(ThemeBackground().ignoresSafeArea())
            } else {
                content.background(ThemeBackground().ignoresSafeArea())
            }
        } else {
            content.background(ThemeBackground().ignoresSafeArea())
        }
    }
}

/// Keeps the Dot look (solid surfaces, Dot colours) for screens with their own backdrop: the player, its lyrics and
/// the Collection globe. Glass made from the wallpaper would not match what is behind them.
private struct KeepsDotStyle: ViewModifier {
    @Environment(\.colorScheme) private var scheme

    func body(content: Content) -> some View {
        content
            .environment(\.dot, DotPalette.of(scheme))
            .environment(\.glassBackdrop, nil)
    }
}

extension View {
    func keepsDotStyle() -> some View { modifier(KeepsDotStyle()) }

    /// The page background that follows the theme, under the safe areas too. Only with the test switch on (Theme ›
    /// Glass › Group glass) is the page also one GlassEffectContainer: build 109 did that for every page and the
    /// glass bent the covers, text and icons inside the cards and melted the header into cards scrolling under it.
    func themePage() -> some View {
        modifier(ThemePage())
    }

    /// Apple's own glass (dock, mini player, and in Glass every card and button): Clear or Frosted as chosen in
    /// Theme (`.clear` / `.regular`). Before iOS 26 a material.
    @ViewBuilder
    func floatingGlass<S: Shape>(clarity: Double, in shape: S, interactive: Bool = false) -> some View {
        if #available(iOS 26.0, *) {
            glassEffect((AppTheme.dockIsFrosted(clarity) ? Glass.regular : Glass.clear).interactive(interactive), in: shape)
        } else {
            background(AppTheme.dockIsFrosted(clarity) ? Material.regularMaterial : Material.ultraThinMaterial, in: shape)
        }
    }
}
