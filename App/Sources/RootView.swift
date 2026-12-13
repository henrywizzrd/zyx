import SwiftUI
import ZYXCore

// M0: the first screen, only to prove the app builds, installs and runs. Dot look: plain paper, ink, one red dot.
struct RootView: View {
    @Environment(\.colorScheme) private var scheme

    private var info: [String: Any] { Bundle.main.infoDictionary ?? [:] }
    private var version: String { info["CFBundleShortVersionString"] as? String ?? "?" }
    private var build: String { info["CFBundleVersion"] as? String ?? "?" }

    var body: some View {
        let ink = scheme == .dark ? Color(white: 0.95) : Color(white: 0.08)
        let paper = scheme == .dark ? Color(white: 0.04) : Color(red: 0.95, green: 0.95, blue: 0.94)
        ZStack {
            paper.ignoresSafeArea()
            VStack(spacing: 14) {
                HStack(alignment: .top, spacing: 6) {
                    Text(Core.name)
                        .font(.custom(DotFont.bold, size: 72))
                        .foregroundStyle(ink)
                    Circle()
                        .fill(DotColor.red(scheme))
                        .frame(width: 12, height: 12)
                        .padding(.top, 10)
                }
                Text("iOS native · M0")
                    .font(.custom(DotFont.bold, size: 20))
                    .foregroundStyle(ink.opacity(0.6))
                Text("v\(version) (\(build))")
                    .font(.system(.footnote, design: .monospaced))
                    .foregroundStyle(ink.opacity(0.4))
            }
        }
    }
}

enum DotFont {
    // PostScript name inside ZyxDot-Bold.ttf
    static let bold = "ZyxDot-Bold"
}

enum DotColor {
    // Same red as DOT_RED in the React Native app (src/components/kit/DotMark.tsx)
    static func red(_ scheme: ColorScheme) -> Color {
        scheme == .dark
            ? Color(red: 0xFF / 255, green: 0x45 / 255, blue: 0x3A / 255)
            : Color(red: 0xD4 / 255, green: 0x2E / 255, blue: 0x24 / 255)
    }
}
