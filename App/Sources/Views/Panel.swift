import CoreImage.CIFilterBuiltins
import SwiftUI
import ZYXCore

/// The account page from the avatar (src/components/AccountDrawer.tsx on lab), drawn in Dot as a bento grid:
/// Notifications and My QR code, Import and Streak, My Collection across, History and Settings, then two columns
/// of pills: Country and Language on the left, Edit Home and Support on the right.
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
        VStack(alignment: .leading, spacing: 14) {
            HStack(spacing: 12) {
                Circle().fill(dot.text2.opacity(0.5))
                    .overlay(Text(String((account.session?.username ?? "Z").prefix(1)).uppercased()).font(.dot(26, bold: true)).foregroundStyle(.white))
                    .padding(4).frame(width: 64, height: 64).background(DotRaised(radius: 32))
                VStack(alignment: .leading, spacing: 0) {
                    Text(account.session?.username ?? "Guest").font(.dot(26, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                    Text(account.isSignedIn ? (account.session?.email ?? "") : "Not signed in").font(.dot(15)).foregroundStyle(dot.text2).lineLimit(1)
                }
                Spacer(minLength: 0)
                Button { go(.settings) } label: {
                    Text(account.isSignedIn ? "Account" : "Sign in").font(.dot(17, bold: true)).foregroundStyle(dot.text)
                        .padding(.horizontal, 14).frame(height: 40).background(DotRaised(radius: 20))
                }
                .buttonStyle(DotPressStyle())
            }

            Grid(horizontalSpacing: 10, verticalSpacing: 10) {
                GridRow {
                    tile("bell.fill", "Notifications", unread > 0 ? "\(unread) new" : "All read", badge: unread) { go(.notifications) }
                    tile("qrcode", "My QR code", "Share profile") { go(.qr) }
                }
                GridRow {
                    tile("square.and.arrow.down", "Import", "From your account") { Task { await account.restore() } }
                    tile("flame.fill", "Streak", streak == 1 ? "1 day" : "\(streak) days") {}
                }
                GridRow {
                    Button { go(.collection) } label: {
                        HStack(spacing: 12) {
                            CollectionThumb().frame(width: 112, height: 84)
                            VStack(alignment: .leading, spacing: 2) {
                                Text("My Collection").font(.dot(21, bold: true)).foregroundStyle(dot.text)
                                Text("\(used) of \(Library.collectionCapacity) places").font(.dot(15)).foregroundStyle(dot.text2)
                            }
                            Spacer(minLength: 0)
                            Image(systemName: "arrow.right").foregroundStyle(dot.text2).padding(.trailing, 8)
                        }
                        .padding(8)
                        .background(DotRaised(radius: 22))
                        .contentShape(Rectangle())
                    }
                    .buttonStyle(DotPressStyle())
                    .gridCellColumns(2)
                }
                GridRow {
                    tile("clock.fill", "History", "Day by day") { go(.history) }
                    tile("gearshape.fill", "Settings", "App, account") { go(.settings) }
                }
            }

            Grid(horizontalSpacing: 10, verticalSpacing: 8) {
                GridRow {
                    pill("globe", "Country", value: country.isEmpty ? "—" : country) { go(.country) }
                    pill("slider.horizontal.3", "Edit Home") { go(.editHome) }
                }
                GridRow {
                    pill("character.bubble", "Language", value: language.isEmpty ? "EN" : language.uppercased()) { go(.language) }
                    pill("heart", "Support") { go(.support) }
                }
            }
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

    private func tile(_ symbol: String, _ title: String, _ sub: String, badge: Int = 0, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            VStack(alignment: .leading, spacing: 10) {
                Image(systemName: symbol).font(.system(size: 17, weight: .semibold)).foregroundStyle(dot.text)
                    .frame(width: 40, height: 40).background(DotRecessed(radius: 20))
                VStack(alignment: .leading, spacing: 0) {
                    Text(title).font(.dot(19, bold: true)).foregroundStyle(dot.text).lineLimit(1).minimumScaleFactor(0.8)
                    Text(sub).font(.dot(14)).foregroundStyle(dot.text2).lineLimit(1)
                }
            }
            .padding(14)
            .frame(maxWidth: .infinity, minHeight: 104, alignment: .leading)
            .background(DotRaised(radius: 22))
            .overlay(alignment: .topTrailing) {
                if badge > 0 {
                    Text("\(badge)").font(.dot(14, bold: true)).foregroundStyle(.white)
                        .padding(.horizontal, 7).frame(minWidth: 22, minHeight: 22).background(Capsule().fill(dot.red)).padding(12)
                }
            }
            .contentShape(Rectangle())
        }
        .buttonStyle(DotPressStyle())
    }

    private func pill(_ symbol: String, _ title: String, value: String? = nil, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            HStack(spacing: 8) {
                Image(systemName: symbol).font(.system(size: 14, weight: .semibold))
                Text(title).font(.dot(17)).lineLimit(1).minimumScaleFactor(0.8)
                Spacer(minLength: 0)
                if let value { Text(value).font(.dot(17, bold: true)) }
            }
            .foregroundStyle(dot.text)
            .padding(.horizontal, 14)
            .frame(maxWidth: .infinity, minHeight: 46)
            .background(DotRecessed(radius: 23))
            .contentShape(Capsule())
        }
        .buttonStyle(DotPressStyle())
    }

    private func loadUnread() async {
        guard account.isSignedIn,
              let data = try? await account.api("rest/v1/notifications?select=id&read_at=is.null&limit=99", method: "GET"),
              let rows = JSONWalk.parse(data) as? [Any] else { unread = 0; return }
        unread = rows.count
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
