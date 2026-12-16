import CoreImage.CIFilterBuiltins
import SwiftUI
import ZYXCore

/// The account page from the avatar (src/components/AccountDrawer.tsx on lab), as Tyson's 16/12 mock in Dot:
/// the name with "Account ›" and the streak on one line; Notifications and My QR code as two small tiles; My Collection
/// across with its progress; Theme and History, Import and Edit Home; a shimmering Support ZYX bar; then Country,
/// Language and Settings in one list. Every tile is recessed (in dark mode a step lighter than the page so the depth
/// shows).
struct AccountPanel: View {
    @Environment(UIState.self) private var ui
    @Environment(AccountStore.self) private var account
    @Environment(LibraryStore.self) private var store
    @Environment(\.dot) private var dot
    @AppStorage("about.country") private var country = ""
    @AppStorage("about.language") private var language = ""
    @State private var unread = 0

    var body: some View {
        let lib = store.library
        let used = lib.collection.compactMap { $0 }.count
        let streak = ListeningStats(plays: lib.plays).streak()
        VStack(alignment: .leading, spacing: 12) {
            // name, then Account › and the streak on the same line
            HStack(spacing: 12) {
                Circle().fill(dot.text2.opacity(0.5))
                    .overlay(Text(String((account.session?.username ?? "Z").prefix(1)).uppercased()).font(.dot(24, bold: true)).foregroundStyle(.white))
                    .padding(3).frame(width: 56, height: 56).background(PanelWell(radius: 28))
                VStack(alignment: .leading, spacing: 2) {
                    Text(account.session?.username ?? "Guest").font(.dot(26, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                    HStack(spacing: 12) {
                        Button { go(.settings) } label: {
                            HStack(spacing: 2) {
                                Text(account.isSignedIn ? "Account" : "Sign in").font(.dot(16))
                                Image(systemName: "chevron.right").font(.system(size: 11, weight: .semibold))
                            }
                            .foregroundStyle(dot.text2)
                        }
                        .buttonStyle(.plain)
                        HStack(spacing: 3) {
                            Image(systemName: "flame").font(.system(size: 12, weight: .semibold))
                            Text(streak == 1 ? "1 day" : "\(streak) days").font(.dot(16))
                        }
                        .foregroundStyle(dot.text2)
                        .accessibilityElement(children: .combine)
                    }
                }
                Spacer(minLength: 0)
            }

            HStack(spacing: 10) {
                mini("bell", "Notifications", alert: unread > 0) { go(.notifications) }
                mini("qrcode", "My QR code") { go(.qr) }
            }

            // My Collection across, with how full it is
            Button { go(.collection) } label: {
                VStack(alignment: .leading, spacing: 2) {
                    Image(systemName: "globe").font(.system(size: 20, weight: .medium)).foregroundStyle(dot.text)
                    Spacer(minLength: 6)
                    Text("My Collection").font(.dot(20, bold: true)).foregroundStyle(dot.text)
                    Text("\(used) of \(Library.collectionCapacity) places").font(.dot(15)).foregroundStyle(dot.text2)
                    GeometryReader { g in
                        let w = g.size.width * CGFloat(used) / CGFloat(max(1, Library.collectionCapacity))
                        ZStack(alignment: .leading) {
                            Capsule().fill(dot.dark ? Color(hex: 0x050505) : Color(hex: 0xCFCFCB))
                            Capsule().fill(dot.text).frame(width: w)
                            Circle().fill(dot.red).frame(width: 6, height: 6).offset(x: max(0, w - 3))
                        }
                    }
                    .frame(height: 6)
                    .padding(.top, 8)
                }
                .padding(14)
                .frame(maxWidth: .infinity, minHeight: 112, alignment: .leading)
                .background(PanelWell(radius: 22))
                .contentShape(Rectangle())
            }
            .buttonStyle(DotPressStyle())

            Grid(horizontalSpacing: 10, verticalSpacing: 10) {
                GridRow {
                    tile("paintpalette", "Theme", "Dot · \(dot.dark ? "Dark" : "Light")", swatches: true) { go(.theme) }
                    tile("clock", "History", "What you played") { go(.history) }
                }
                GridRow {
                    tile("square.and.arrow.down", "Import", "From other apps") { go(.importPlaylist) }
                    tile("slider.horizontal.3", "Edit Home", "Sections, order") { go(.editHome) }
                }
            }

            SupportBar { go(.support) }

            VStack(spacing: 0) {
                row("globe", "Country", value: country.isEmpty ? "—" : country) { go(.country) }
                Rectangle().fill(dot.text.opacity(0.07)).frame(height: 1)
                row("character.bubble", "Language", value: (language.isEmpty ? "en" : language) == "vi" ? "Tiếng Việt" : "English") { go(.language) }
                Rectangle().fill(dot.text.opacity(0.07)).frame(height: 1)
                row("gearshape", "Settings", value: nil) { go(.settings) }
            }
            .background(PanelWell(radius: 22))
            Spacer(minLength: 0)
        }
        .padding(.horizontal, 20)
        .padding(.top, 24)
        .padding(.bottom, 16)
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        // A full page over the app (Tyson's sketch 14/12), with the phone's rounded corners and a soft shadow on
        // its left edge while it slides in.
        .background(
            RoundedRectangle(cornerRadius: 46, style: .continuous)
                .fill(dot.bg)
                .shadow(color: .black.opacity(dot.dark ? 0.8 : 0.18), radius: 16, x: -4, y: 0)
                .ignoresSafeArea()
        )
        .task(id: account.session?.userID) { await loadUnread() }
    }

    private func go(_ route: PanelRoute) {
        ui.closePanel()
        ui.route = route
    }

    private func mini(_ symbol: String, _ title: String, alert: Bool = false, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            HStack(spacing: 8) {
                Image(systemName: symbol).font(.system(size: 15, weight: .semibold))
                Text(title).font(.dot(17, bold: true)).lineLimit(1).minimumScaleFactor(0.8)
                Spacer(minLength: 0)
            }
            .foregroundStyle(dot.text)
            .padding(.horizontal, 14)
            .frame(maxWidth: .infinity, minHeight: 48)
            .background(PanelWell(radius: 22))
            .overlay(alignment: .topTrailing) {
                if alert { Circle().fill(dot.red).frame(width: 7, height: 7).padding(10) }
            }
            .contentShape(Rectangle())
        }
        .buttonStyle(DotPressStyle())
        .accessibilityLabel(alert ? "\(title), \(unread) new" : title)
    }

    private func tile(_ symbol: String, _ title: String, _ sub: String, swatches: Bool = false, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            VStack(alignment: .leading, spacing: 0) {
                HStack {
                    Image(systemName: symbol).font(.system(size: 19, weight: .medium)).foregroundStyle(dot.text)
                    Spacer(minLength: 0)
                    if swatches {
                        HStack(spacing: 4) {
                            ForEach([Color(hex: 0x1A1A1A), Color(hex: 0xFFD43B), Color(hex: 0x6750A4), Color(hex: 0x9EB7FF)], id: \.self) { c in
                                RoundedRectangle(cornerRadius: 3).fill(c).frame(width: 10, height: 10)
                                    .overlay(RoundedRectangle(cornerRadius: 3).stroke(dot.text2.opacity(0.5), lineWidth: 0.5))
                            }
                        }
                    }
                }
                Spacer(minLength: 10)
                Text(title).font(.dot(19, bold: true)).foregroundStyle(dot.text).lineLimit(1).minimumScaleFactor(0.8)
                Text(sub).font(.dot(14)).foregroundStyle(dot.text2).lineLimit(1)
            }
            .padding(14)
            .frame(maxWidth: .infinity, minHeight: 100, alignment: .leading)
            .background(PanelWell(radius: 22))
            .contentShape(Rectangle())
        }
        .buttonStyle(DotPressStyle())
    }

    private func row(_ symbol: String, _ title: String, value: String?, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            HStack(spacing: 12) {
                Image(systemName: symbol).font(.system(size: 16, weight: .medium)).frame(width: 22)
                Text(title).font(.dot(18))
                Spacer(minLength: 0)
                if let value { Text(value).font(.dot(16)).foregroundStyle(dot.text2) } else {
                    Image(systemName: "chevron.right").font(.system(size: 12, weight: .semibold)).foregroundStyle(dot.text2)
                }
            }
            .foregroundStyle(dot.text)
            .padding(.horizontal, 14)
            .frame(height: 46)
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
    }

    private func loadUnread() async {
        guard account.isSignedIn,
              let data = try? await account.api("rest/v1/notifications?select=id&read_at=is.null&limit=99", method: "GET"),
              let rows = JSONWalk.parse(data) as? [Any] else { unread = 0; return }
        unread = rows.count
    }
}

/// A well in the account page. Dark mode: a step lighter than the page (#151515 on #0A0A0A) with a deeper inner shadow
/// and a lit lower edge, so it reads as pressed in (Tyson 16/12: the app's #030303 well was too dark to see).
struct PanelWell: View {
    var radius: CGFloat
    @Environment(\.dot) private var dot

    var body: some View {
        if dot.dark {
            RoundedRectangle(cornerRadius: radius, style: .continuous)
                .fill(Color(hex: 0x151515)
                    .shadow(.inner(color: .black, radius: 3.5, x: 0, y: 3))
                    .shadow(.inner(color: .white.opacity(0.12), radius: 0, x: 0, y: -1)))
        } else {
            DotRecessed(radius: radius)
        }
    }
}

/// Support ZYX: a well holding a pink-to-teal gradient that drifts slowly, with a soft sheen passing over it.
/// Reduce Motion: the gradient stands still and there is no sheen.
struct SupportBar: View {
    let action: () -> Void
    @Environment(\.accessibilityReduceMotion) private var reduce

    var body: some View {
        Button(action: action) {
            HStack(spacing: 12) {
                Image(systemName: "heart").font(.system(size: 19, weight: .semibold))
                VStack(alignment: .leading, spacing: 0) {
                    Text("Support ZYX").font(.dot(19, bold: true))
                    Text("Keep ZYX going").font(.dot(14)).opacity(0.88)
                }
                Spacer(minLength: 0)
                Image(systemName: "chevron.right").font(.system(size: 14, weight: .semibold))
            }
            .foregroundStyle(.white)
            .shadow(color: .black.opacity(0.25), radius: 1, y: 1)
            .padding(.horizontal, 16)
            .frame(maxWidth: .infinity, minHeight: 62)
            .background {
                TimelineView(.animation(minimumInterval: 1 / 30, paused: reduce)) { tl in
                    let t = reduce ? 0 : tl.date.timeIntervalSinceReferenceDate
                    GeometryReader { g in
                        let w = g.size.width
                        let drift = CGFloat(t.truncatingRemainder(dividingBy: 7) / 7)
                        let sheen = CGFloat((t.truncatingRemainder(dividingBy: 3.2)) / 3.2)
                        ZStack(alignment: .leading) {
                            LinearGradient(colors: [Color(hex: 0xE8558F), Color(hex: 0x9A55F0), Color(hex: 0x4A78F0), Color(hex: 0x25B5AE),
                                                    Color(hex: 0xE8558F), Color(hex: 0x9A55F0), Color(hex: 0x4A78F0)],
                                           startPoint: .leading, endPoint: .trailing)
                                .frame(width: w * 3)
                                .offset(x: -drift * w * 2)
                            if !reduce {
                                LinearGradient(colors: [.white.opacity(0), .white.opacity(0.4), .white.opacity(0)], startPoint: .leading, endPoint: .trailing)
                                    .frame(width: w * 0.35)
                                    .rotationEffect(.degrees(18))
                                    .offset(x: -w * 0.4 + sheen * w * 1.8)
                            }
                        }
                    }
                }
                .clipShape(RoundedRectangle(cornerRadius: 22, style: .continuous))
                .overlay(RoundedRectangle(cornerRadius: 22, style: .continuous)
                    .stroke(.white.opacity(0.25), lineWidth: 1).blendMode(.overlay))
                .shadow(color: .black.opacity(0.35), radius: 3, y: 2)
            }
            .contentShape(Rectangle())
        }
        .buttonStyle(DotPressStyle())
    }
}

/// Theme (from the account page): which dock the app uses, shown as it looks, and Photos (for now the glass test page).
struct ThemeView: View {
    @Environment(\.dot) private var dot
    @AppStorage("dockStyle") private var dockStyle = "zyx"

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 18) {
                DotHeader(title: "Theme", showsBack: true)
                VStack(alignment: .leading, spacing: 10) {
                    DotSectionTitle(text: "Dock")
                    HStack(spacing: 10) {
                        choice("ZYX", on: dockStyle != "apple") { dockStyle = "zyx" } preview: { zyxPreview }
                        choice("Apple Music", on: dockStyle == "apple") { dockStyle = "apple" } preview: { applePreview }
                    }
                }
                VStack(alignment: .leading, spacing: 10) {
                    DotSectionTitle(text: "Photos")
                    // for now this opens the glass test page (photo background, glass dock, tiles and cards)
                    NavigationLink { GlassTestView() } label: {
                        HStack(spacing: 12) {
                            Image(systemName: "photo.on.rectangle").font(.system(size: 20, weight: .medium)).foregroundStyle(dot.text)
                                .frame(width: 44, height: 44).background(DotRaised(radius: 14))
                            VStack(alignment: .leading, spacing: 2) {
                                Text("Photos").font(.dot(19, bold: true)).foregroundStyle(dot.text)
                                Text("Glass test").font(.dot(14)).foregroundStyle(dot.text2)
                            }
                            Spacer(minLength: 0)
                            Image(systemName: "chevron.right").font(.system(size: 14, weight: .semibold)).foregroundStyle(dot.text2)
                        }
                        .padding(14)
                        .background(PanelWell(radius: 22))
                        .contentShape(Rectangle())
                    }
                    .buttonStyle(DotPressStyle())
                    .accessibilityElement(children: .combine)
                }
            }
            .padding(.horizontal, 20)
            .padding(.bottom, 40)
        }
        .background(dot.bg)
        .toolbar(.hidden, for: .navigationBar)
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

    // small drawings of the two docks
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

/// A small dark picture of the globe's cards for the panel tile.
struct CollectionThumb: View {
    var body: some View {
        let colors: [Color] = [Color(hex: 0x6B2E2E), Color(hex: 0xA39A7E), Color(hex: 0x2F4A5C), Color(hex: 0x7B6A8F), Color(hex: 0x4F5D3F), Color(hex: 0x8C6A55)]
        let spots: [(CGFloat, CGFloat, CGFloat)] = [(14, 12, 26), (44, 8, 34), (82, 16, 22), (20, 44, 32), (56, 48, 24), (84, 44, 20)]
        ZStack(alignment: .topLeading) {
            RoundedRectangle(cornerRadius: 16, style: .continuous).fill(Color(hex: 0x141416))
            ForEach(spots.indices, id: \.self) { i in
                RoundedRectangle(cornerRadius: spots[i].2 * 0.22, style: .continuous)
                    .fill(colors[i])
                    .frame(width: spots[i].2, height: spots[i].2)
                    .offset(x: spots[i].0, y: spots[i].1)
            }
        }
        .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
    }
}

// MARK: Pages from the panel

/// Settings: account, dock style, test tools.
struct SettingsView: View {
    @Environment(PlayerEngine.self) private var engine
    @Environment(DownloadManager.self) private var downloads
    @Environment(FPSMeter.self) private var meter
    @Environment(\.dot) private var dot
    @AppStorage("dockStyle") private var dockStyle = "zyx"
    @AppStorage(StreamResolver.fastKey) private var fastLinks = true
    @AppStorage(PlayerEngine.overlapKey) private var crossfade = 4.0

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 20) {
                DotHeader(title: "Settings", showsBack: true)
                AccountSection()
                // as on lab (Settings → Import a playlist)
                NavigationLink(value: ImportRoute.playlist) {
                    HStack(spacing: 12) {
                        Image(systemName: "square.and.arrow.down").font(.system(size: 18, weight: .semibold)).foregroundStyle(dot.text)
                        VStack(alignment: .leading, spacing: 2) {
                            Text("Import a playlist").font(.dot(17, bold: true)).foregroundStyle(dot.text)
                            Text("Paste a Spotify or YouTube Music playlist or album link and ZYX rebuilds it")
                                .font(.dot(14)).foregroundStyle(dot.text2).multilineTextAlignment(.leading)
                        }
                        Spacer(minLength: 0)
                        Image(systemName: "chevron.right").font(.system(size: 14, weight: .semibold)).foregroundStyle(dot.text2)
                    }
                    .padding(16)
                    .background(DotRaised(radius: 20))
                }
                .buttonStyle(DotPressStyle())
                VStack(alignment: .leading, spacing: 10) {
                    DotSectionTitle(text: "Dock")
                    HStack(spacing: 4) {
                        side("ZYX", on: dockStyle != "apple") { dockStyle = "zyx" }
                        side("Apple Music", on: dockStyle == "apple") { dockStyle = "apple" }
                    }
                    .padding(4)
                    .background(DotRecessed(radius: 25))
                }
                VStack(alignment: .leading, spacing: 10) {
                    DotSectionTitle(text: "Crossfade")
                    VStack(alignment: .leading, spacing: 8) {
                        HStack {
                            Text("Songs play together for").font(.dot(17)).foregroundStyle(dot.text)
                            Spacer(minLength: 8)
                            Text(crossfade < 1 ? "Off" : "\(Int(crossfade)) s").font(.dot(17, bold: true)).foregroundStyle(dot.text)
                                .monospacedDigit()
                        }
                        Slider(value: $crossfade, in: 0...12, step: 1) {
                            Text("Crossfade")
                        } minimumValueLabel: {
                            Text("0").font(.dot(14)).foregroundStyle(dot.text2)
                        } maximumValueLabel: {
                            Text("12").font(.dot(14)).foregroundStyle(dot.text2)
                        }
                        .tint(dot.red)
                        Text("When a song ends by itself, the next one comes in over its last seconds.")
                            .font(.dot(14)).foregroundStyle(dot.text2)
                    }
                    .padding(16)
                    .background(DotRaised(radius: 20))
                }
                VStack(alignment: .leading, spacing: 14) {
                    DotSectionTitle(text: "Test tools")
                    NavigationLink(value: LogRoute.log) {
                        HStack(spacing: 10) {
                            Image(systemName: "doc.text.magnifyingglass").font(.system(size: 17, weight: .semibold))
                            VStack(alignment: .leading, spacing: 2) {
                                Text("App log").font(.dot(17, bold: true))
                                Text("What the app did, with the place in the code. Copy it and send it.").font(.dot(14)).foregroundStyle(dot.text2)
                                    .multilineTextAlignment(.leading)
                            }
                            Spacer(minLength: 0)
                            Image(systemName: "chevron.right").font(.system(size: 14, weight: .semibold)).foregroundStyle(dot.text2)
                        }
                        .foregroundStyle(dot.text)
                    }
                    .buttonStyle(DotPressStyle())
                    toggle("Server fallback", "If the phone can't get a link, ask YouTubeKit's server",
                           isOn: Binding(get: { engine.serverFallback }, set: { engine.setServerFallback($0) }))
                    toggle("Fast links", "Ask YouTube directly with a session kept ready; off = YouTubeKit only",
                           isOn: Binding(get: { fastLinks }, set: { fastLinks = $0 }))
                    if !LinkLog.shared.lines.isEmpty {
                        VStack(alignment: .leading, spacing: 4) {
                            Text("Last links").font(.dot(14, bold: true)).foregroundStyle(dot.text)
                            ForEach(Array(LinkLog.shared.lines.enumerated()), id: \.offset) { line in
                                Text(line.element).font(.system(size: 11, design: .monospaced)).foregroundStyle(dot.text2)
                                    .fixedSize(horizontal: false, vertical: true)
                            }
                        }
                    }
                    toggle("FPS meter", "Shows frames per second and the longest frame at the top",
                           isOn: Binding(get: { meter.isOn }, set: { meter.setOn($0) }))
                    Text("Downloads use \(ByteCountFormatter.string(fromByteCount: downloads.usedBytes(), countStyle: .file))")
                        .font(.dot(14)).foregroundStyle(dot.text2)
                    Text(buildLabel).font(.dot(13)).foregroundStyle(dot.text2)
                }
                .padding(16)
                .background(DotRaised(radius: 20))
            }
            .padding(.horizontal, 20)
            .padding(.bottom, 40)
        }
        .background(dot.bg)
        .toolbar(.hidden, for: .navigationBar)
    }

    private func side(_ title: String, on: Bool, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Text(title).font(.dot(18, bold: on)).foregroundStyle(on ? dot.text : dot.text2)
                .frame(maxWidth: .infinity, minHeight: 42)
                .background { if on { DotRaised(radius: 21) } }
        }
        .buttonStyle(DotPressStyle())
    }

    private func toggle(_ title: String, _ detail: String, isOn: Binding<Bool>) -> some View {
        Toggle(isOn: isOn) {
            VStack(alignment: .leading, spacing: 2) {
                Text(title).font(.dot(17, bold: true)).foregroundStyle(dot.text)
                Text(detail).font(.dot(14)).foregroundStyle(dot.text2)
            }
        }
        .tint(dot.red)
    }

    private var buildLabel: String {
        let info = Bundle.main.infoDictionary ?? [:]
        return "ZYX iOS v\(info["CFBundleShortVersionString"] as? String ?? "?") (\(info["CFBundleVersion"] as? String ?? "?"))"
    }
}

/// Support ZYX: the same two links as the main app's Support page.
struct SupportView: View {
    @Environment(\.dot) private var dot

    var body: some View {
        VStack(alignment: .leading, spacing: 16) {
            DotHeader(title: "Support ZYX", showsBack: true)
            Text("ZYX is free. If you'd like to help keep it going:").font(.dot(17)).foregroundStyle(dot.text2)
            link("Ko-fi", "https://ko-fi.com/henrywizzrd")
            link("PayPal", "https://paypal.me/Tysonneee")
            Spacer()
        }
        .padding(.horizontal, 20)
        .background(dot.bg)
        .toolbar(.hidden, for: .navigationBar)
    }

    private func link(_ title: String, _ url: String) -> some View {
        Link(destination: URL(string: url)!) {
            HStack {
                Text(title).font(.dot(20, bold: true))
                Spacer()
                Image(systemName: "arrow.up.right")
            }
            .foregroundStyle(dot.text)
            .padding(16)
            .background(DotRaised(radius: 20))
        }
    }
}

/// Your profile's QR code (zyx://u/<id>, as in the main app).
struct QRView: View {
    @Environment(AccountStore.self) private var account
    @Environment(\.dot) private var dot

    var body: some View {
        VStack(alignment: .leading, spacing: 16) {
            DotHeader(title: "My QR code", showsBack: true)
            if let id = account.session?.userID, let image = Self.qr("zyx://u/\(id)") {
                Image(uiImage: image).interpolation(.none).resizable().scaledToFit()
                    .padding(20).background(RoundedRectangle(cornerRadius: 24).fill(.white))
                    .padding(8).background(DotRaised(radius: 30))
                Text("Friends scan this in ZYX to open your profile.").font(.dot(16)).foregroundStyle(dot.text2)
            } else {
                Text("Sign in to get your QR code.").font(.dot(17)).foregroundStyle(dot.text2)
            }
            Spacer()
        }
        .padding(.horizontal, 20)
        .background(dot.bg)
        .toolbar(.hidden, for: .navigationBar)
    }

    static func qr(_ text: String) -> UIImage? {
        let filter = CIFilter.qrCodeGenerator()
        filter.message = Data(text.utf8)
        guard let output = filter.outputImage?.transformed(by: CGAffineTransform(scaleX: 10, y: 10)),
              let cg = CIContext().createCGImage(output, from: output.extent) else { return nil }
        return UIImage(cgImage: cg)
    }
}

/// Which Home sections show (Edit Home).
struct EditHomeView: View {
    @Environment(\.dot) private var dot
    @AppStorage("home.hidden") private var hidden = ""

    static let sections: [(String, String)] = [("playlists", "Your playlists"), ("recent", "Recently played"), ("moments", "For right now"),
                                                ("trending", "Trending"), ("artists", "Top artists"), ("recommended", "Recommended for you"),
                                                ("picks", "Playlist picks")]

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
                DotHeader(title: "Edit Home", showsBack: true)
                ForEach(Self.sections.indices, id: \.self) { i in
                    let key = Self.sections[i].0
                    let title = Self.sections[i].1
                    Toggle(isOn: Binding(get: { !hidden.split(separator: ",").contains(Substring(key)) },
                                         set: { on in
                                             var set = Set(hidden.split(separator: ",").map(String.init))
                                             if on { set.remove(key) } else { set.insert(key) }
                                             hidden = set.sorted().joined(separator: ",")
                                         })) {
                        Text(title).font(.dot(18, bold: true)).foregroundStyle(dot.text)
                    }
                    .tint(dot.red)
                    .padding(14)
                    .background(DotRaised(radius: 18))
                }
            }
            .padding(.horizontal, 20)
        }
        .background(dot.bg)
        .toolbar(.hidden, for: .navigationBar)
    }
}

struct CountryPicker: View {
    @Environment(AccountStore.self) private var account
    @Environment(\.dismiss) private var dismiss
    @Environment(\.dot) private var dot
    @AppStorage("about.country") private var country = ""
    @AppStorage("about.age") private var age = ""
    @AppStorage("about.job") private var job = ""
    @AppStorage("about.language") private var language = ""
    @State private var query = ""

    var body: some View {
        let regions = Locale.Region.isoRegions
            .compactMap { r in Locale.current.localizedString(forRegionCode: r.identifier).map { (r.identifier, $0) } }
            .filter { query.isEmpty || $0.1.localizedCaseInsensitiveContains(query) }
            .sorted { $0.1 < $1.1 }
        ScrollView {
            LazyVStack(alignment: .leading, spacing: 4) {
                DotHeader(title: "Country", showsBack: true)
                Text("Trending on Home follows your country.").font(.dot(16)).foregroundStyle(dot.text2)
                TextField("Search", text: $query).font(.dot(18)).padding(.horizontal, 14).frame(height: 46).background(DotRecessed(radius: 23))
                    .padding(.vertical, 8)
                ForEach(regions.indices, id: \.self) { i in
                    let code = regions[i].0
                    let name = regions[i].1
                    Button {
                        country = code
                        Task { await account.saveAbout(country: code, age: age.isEmpty ? nil : age, job: job.isEmpty ? nil : job, language: language.isEmpty ? "en" : language) }
                        dismiss()
                    } label: {
                        HStack {
                            Text(name).font(.dot(18)).foregroundStyle(dot.text)
                            Spacer()
                            if country == code { Circle().fill(dot.red).frame(width: 8, height: 8) }
                        }
                        .frame(height: 44)
                        .contentShape(Rectangle())
                    }
                    .buttonStyle(.plain)
                }
            }
            .padding(.horizontal, 20)
        }
        .background(dot.bg)
        .toolbar(.hidden, for: .navigationBar)
    }
}

struct LanguagePicker: View {
    static let options: [(String, String)] = [("en", "English"), ("vi", "Tiếng Việt")]
    @Environment(\.dismiss) private var dismiss
    @Environment(\.dot) private var dot
    @AppStorage("about.language") private var language = ""

    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            DotHeader(title: "Language", showsBack: true)
            ForEach(Self.options.indices, id: \.self) { i in
                let code = Self.options[i].0
                let name = Self.options[i].1
                Button { language = code; dismiss() } label: {
                    HStack {
                        Text(name).font(.dot(19, bold: true)).foregroundStyle(dot.text)
                        Spacer()
                        if (language.isEmpty ? "en" : language) == code { Circle().fill(dot.red).frame(width: 8, height: 8) }
                    }
                    .padding(16)
                    .background(DotRaised(radius: 20))
                }
                .buttonStyle(DotPressStyle())
            }
            Text("The iOS app's screens are in English for now; your choice is saved for when Vietnamese arrives.")
                .font(.dot(15)).foregroundStyle(dot.text2)
            Spacer()
        }
        .padding(.horizontal, 20)
        .background(dot.bg)
        .toolbar(.hidden, for: .navigationBar)
    }
}
