import Observation
import SwiftUI
import UIKit

/// Checks GitHub for a newer test build (the "ios-native-latest" pre-release) when the app opens.
/// A native app cannot replace its own code, so it points to the new IPA: SideStore installs it from a link;
/// for ESign the link is copied to paste into "Import from URL".
@MainActor
@Observable
final class UpdateChecker {
    private(set) var latestBuild: Int?
    @ObservationIgnored private var checkedAt: Date?

    static let ipaURL = URL(string: "https://github.com/henrywizzrd/zyx/releases/download/ios-native-latest/ZYX-iOS-native-unsigned.ipa")!
    private static let releaseAPI = URL(string: "https://api.github.com/repos/henrywizzrd/zyx/releases/tags/ios-native-latest")!

    var currentBuild: Int { Int(Bundle.main.infoDictionary?["CFBundleVersion"] as? String ?? "") ?? 0 }
    var hasUpdate: Bool { (latestBuild ?? 0) > currentBuild }

    func check() async {
        if let checkedAt, Date().timeIntervalSince(checkedAt) < 600 { return }
        checkedAt = Date()
        var request = URLRequest(url: Self.releaseAPI)
        request.setValue("application/vnd.github+json", forHTTPHeaderField: "Accept")
        guard let result = try? await URLSession.shared.data(for: request),
              (result.1 as? HTTPURLResponse)?.statusCode == 200,
              let object = try? JSONSerialization.jsonObject(with: result.0) as? [String: Any],
              let name = object["name"] as? String else { return }
        // Title is "ZYX iOS native test (build N)".
        let digits = name.components(separatedBy: "build ").last?.prefix { $0.isNumber } ?? ""
        latestBuild = Int(digits)
    }

    func installWithSideStore() {
        var parts = URLComponents(string: "sidestore://install")!
        parts.queryItems = [URLQueryItem(name: "url", value: Self.ipaURL.absoluteString)]
        if let url = parts.url { UIApplication.shared.open(url) }
    }

    func copyLinkForESign() {
        UIPasteboard.general.string = Self.ipaURL.absoluteString
    }
}

struct UpdateBanner: View {
    @Environment(UpdateChecker.self) private var updates
    @Environment(\.dot) private var dot
    @State private var copied = false

    var body: some View {
        if updates.hasUpdate, let build = updates.latestBuild {
            VStack(alignment: .leading, spacing: 10) {
                HStack(spacing: 8) {
                    Circle().fill(dot.red).frame(width: 7, height: 7)
                    Text("Build \(build) is ready (you have \(updates.currentBuild))")
                        .font(.dot(16, bold: true)).foregroundStyle(dot.text)
                }
                HStack(spacing: 10) {
                    DotPillButton(title: copied ? "Link copied" : "Copy link for ESign", symbol: copied ? "checkmark" : "doc.on.doc") {
                        updates.copyLinkForESign()
                        copied = true
                    }
                    DotPillButton(title: "SideStore", symbol: "arrow.down.app") { updates.installWithSideStore() }
                }
                if copied {
                    Text("Open ESign, tap +, choose Import from URL and paste.").font(.dot(13)).foregroundStyle(dot.text2)
                }
            }
            .padding(14)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(DotRaised(radius: 18))
        }
    }
}

/// The app's own loading screen: exactly the picture of the iOS launch screen, so the two look like one screen, and it
/// fades into the app. Dot style (14/12, Tyson, direction A): ZX AL set in dots in a well pressed into the page, one
/// red dot at its top right, on the Dot page colour (the LaunchLogo and LaunchBackground assets, 220 × 276 pt, in
/// the middle of the whole screen). On the dark page the well is lighter than the page so it reads as pressed in.
struct SplashView: View {
    var body: some View {
        ZStack {
            Color("LaunchBackground")
            Image("LaunchLogo")
        }
        .ignoresSafeArea()
        .accessibilityHidden(true)
    }
}
