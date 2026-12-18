import SwiftUI
import QuartzCore
import ZYXCore

enum AppTab: Hashable {
    case home, search, library, live
}

/// Pages opened from the account panel, shown over the app.
enum PanelRoute: String, Identifiable {
    case notifications, collection, history, settings, support, editHome, qr, country, language, theme, importPlaylist, newSource
    var id: String { rawValue }
}

/// What the shell shares with its pages: the tab, the account panel, the Apple Music dock's collapse.
@MainActor
@Observable
final class UIState {
    var tab: AppTab = .home {
        didSet {
            if tab != oldValue {
                Log.add(.ui, "tab \(oldValue) → \(tab)\(returning ? " (edge swipe back)" : "")")
                HitchWatch.shared.measure("tab \(oldValue) → \(tab)", for: 0.45)
                HitchWatch.shared.screen = "\(tab)"
            }
            guard tab != oldValue, !returning else { return }
            history.append(oldValue)
            if history.count > 20 { history.removeFirst() }
        }
    }
    /// Each tab's pushed pages (the edge swipe only changes tab when the open tab shows its first page).
    var paths: [AppTab: NavigationPath] = [:]
    /// Counts taps on the Home tab in the dock: Home goes back to Song and to the top.
    var homeTaps = 0
    @ObservationIgnored private var history: [AppTab] = []
    @ObservationIgnored private var returning = false

    /// Back to the tab open before this one (Home if there is none).
    func backTab() {
        var target: AppTab = .home
        while let last = history.popLast() {
            if last != tab { target = last; break }
        }
        guard target != tab else { return }
        returning = true
        tab = target
        returning = false
    }

    func pathBinding(_ tab: AppTab) -> Binding<NavigationPath> {
        Binding(get: { self.paths[tab] ?? NavigationPath() }, set: { self.paths[tab] = $0 })
    }
    var panelOpen = false {
        didSet { if panelOpen != oldValue { Log.add(.ui, panelOpen ? "account page opened" : "account page closed") } }
    }
    /// A tab picked on the dock: it opens on its first page, whatever page was left open inside it (15/12, Tyson).
    func show(_ tab: AppTab) {
        if !(paths[tab]?.isEmpty ?? true) { paths[tab] = NavigationPath() }
        self.tab = tab
    }

    /// How far the account page is in: 0 = away, 1 = in place. Stepped on the app's own 120 Hz steps; the page, the
    /// app sliding left behind it and the darkening all read it.
    let panel = StepSpring()

    func openPanel() {
        panelOpen = true
        HitchWatch.shared.measure("account page opens", for: 0.5)
        panel.glide(to: 1, stiffness: 300, damping: 34.6)
    }

    func closePanel() {
        guard panelOpen else { return }
        HitchWatch.shared.measure("account page closes", for: 0.5)
        panel.glide(to: 0, stiffness: 300, damping: 34.6)
        Task { @MainActor in
            try? await Task.sleep(for: .milliseconds(450))
            // still on its way out (not opened again meanwhile): take the page away
            if self.panel.goal == 0 { self.panelOpen = false }
        }
    }
    var dockCollapsed = false {
        didSet {
            guard dockCollapsed != oldValue else { return }
            HitchWatch.shared.measure(dockCollapsed ? "dock shrinks" : "dock opens", for: 0.5)
            // lab dockCollapse.ts DOCK_SPRING { stiffness 300, damping 28 }
            dockShrink.glide(to: dockCollapsed ? 1 : 0, stiffness: 300, damping: 28)
        }
    }
    /// How far the Apple Music dock has shrunk, 0 (open) to 1 (round button): moved on the app's own steps.
    let dockShrink = StepSpring()
    /// The player opening out of the mini player (see PlayerStage).
    let player = PlayerStage()
    var route: PanelRoute? {
        didSet {
            Log.add(.ui, route.map { "page \($0.rawValue) opened" } ?? "page closed")
            dockCollapsed = false
            HitchWatch.shared.screen = route.map { "page/\($0.rawValue)" } ?? "\(tab)"
        }
    }
    var focusSearch = 0
}

/// The app behind the account page: moves a little to the left and darkens as the page comes in.
private struct PanelBehind: ViewModifier {
    let panel: StepSpring
    let width: CGFloat

    func body(content: Content) -> some View {
        let p = min(1, max(0, panel.value))
        content
            .offset(x: -width * 0.28 * p)
            .overlay(Color.black.opacity(0.35 * Double(p)).ignoresSafeArea().allowsHitTesting(false))
    }
}

/// The account page itself: in from the right edge.
private struct PanelSlide: ViewModifier {
    let panel: StepSpring
    let width: CGFloat

    func body(content: Content) -> some View {
        content.offset(x: (1 - min(1, max(0, panel.value))) * width)
    }
}

/// Pages, the floating dock and the mini player above it, and the account panel.
struct AppShell: View {
    @Environment(PlayerEngine.self) private var engine
    @Environment(AppModel.self) private var model
    @Environment(UIState.self) private var ui
    @Environment(\.dot) private var dot
    @AppStorage("dockStyle") private var dockStyle = "zyx"
    @State private var width: CGFloat = 390

    /// Swipe from the left edge to the right to go back to the screen before. It lives on its own thin strip along the
    /// edge (see body), so a swipe that ends over a tile never opens that tile (14/12, Tyson): the tiles never get
    /// the touch at all.
    private var edgeSwipe: some Gesture {
        DragGesture(minimumDistance: 4, coordinateSpace: .global)
            .onChanged { g in
                // the page follows the finger
                ui.panel.jump(to: 1 - min(1, max(0, g.translation.width) / max(width, 1)))
            }
            .onEnded { g in
                if g.translation.width > width * 0.3 || g.predictedEndTranslation.width > width * 0.5 {
                    ui.closePanel()
                } else {
                    ui.panel.glide(to: 1, stiffness: 300, damping: 34.6)
                }
            }
    }

    /// Every tab but Home and Library: swipe from the left edge to the right to go back to the tab open before it
    /// (only on the tab's first page; a pushed page goes back with the system's own swipe).
    private var tabBackSwipe: some Gesture {
        DragGesture(minimumDistance: 12, coordinateSpace: .global)
            .onEnded { g in
                guard g.startLocation.x < 28, !ui.panelOpen, ui.tab != .home, ui.tab != .library,
                      (ui.paths[ui.tab]?.isEmpty ?? true),
                      abs(g.translation.width) > abs(g.translation.height) * 1.5,
                      g.translation.width > width * 0.25 || g.predictedEndTranslation.width > width * 0.45
                else { return }
                UISelectionFeedbackGenerator().selectionChanged()
                withAnimation(.easeOut(duration: 0.2)) { ui.backTab() }
            }
    }

    var body: some View {
        @Bindable var ui = ui
        ZStack(alignment: .bottom) {
            ThemeBackground().ignoresSafeArea()

            ZStack(alignment: .bottom) {
                ZStack {
                    page(.home) { HomeView() }
                    page(.search) { SearchView() }
                    page(.library) { LibraryView() }
                    page(.live) { LiveView() }
                }
                .simultaneousGesture(tabBackSwipe)

                Group {
                    if dockStyle == "apple" {
                        AppleDock { ui.player.open(from: $0) }
                    } else {
                        ZyxDock { ui.player.open(from: $0) }
                    }
                }
                .environment(\.insideFloatingGlass, true)
                .padding(.horizontal, 14)
                .padding(.bottom, 4)
            }
            // While the account page is open the app behind it moves a little to the left and darkens.
            .modifier(PanelBehind(panel: ui.panel, width: width))

            if ui.panelOpen {
                AccountPanel()
                    .overlay(alignment: .leading) {
                        Color.clear
                            .frame(width: 30)
                            .contentShape(Rectangle())
                            .gesture(edgeSwipe)
                            .ignoresSafeArea()
                            .accessibilityHidden(true)
                    }
                    .modifier(PanelSlide(panel: ui.panel, width: width))
                    .transition(.identity)
                    .zIndex(2)
            }
        }
        .background(GeometryReader { g in Color.clear.onAppear { width = g.size.width }.onChange(of: g.size.width) { _, w in width = w } })
        .overlay(alignment: .topTrailing) {
            FPSBadge().padding(.trailing, 16).padding(.top, 2)
        }
        .hiddenUnderPlayer()
        // The player grows out of the mini player and goes back into it (lab PlayerTransition): it lives over the
        // app, not in a system cover, so the dock can sink and the pill can stretch as it opens.
        .overlay {
            GeometryReader { geo in
                let ins = geo.safeAreaInsets
                PlayerLayer(size: CGSize(width: geo.size.width + ins.leading + ins.trailing,
                                         height: geo.size.height + ins.top + ins.bottom), insets: ins)
                    .ignoresSafeArea()
            }
        }
        .fullScreenCover(item: $ui.route) { route in
            PanelCover(route: route).zyx(model)
        }
        // Edit song and a friend's .zyxsong file, on a view of their own (one cover per view)
        .background { SongEditHost() }
        .background { PresenceDriver() }
        .onOpenURL { url in
            if url.pathExtension.lowercased() == "zyxsong" { SongEdits.shared.open(url) }
        }
        .onChange(of: ui.tab) { _, _ in ui.dockCollapsed = false }
        .onChange(of: ui.paths[ui.tab]?.count ?? 0) { old, new in
            ui.dockCollapsed = false
            let now = CACurrentMediaTime()
            let sinceTap = now - PressClock.released
            let tap = new > old && sinceTap < 3 ? " · \(Int((sinceTap * 1000).rounded())) ms after the tap" : ""
            Log.add(.ui, "\(ui.tab): pushed pages \(old) → \(new)\(tap)")
            if new > old {
                PressClock.pushed = now
                HitchWatch.shared.measure("page opens", for: 0.55)
            }
            HitchWatch.shared.screen = new > 0 ? "\(ui.tab) > page \(new)" : "\(ui.tab)"
        }
    }

    private func page<Content: View>(_ tab: AppTab, @ViewBuilder _ content: () -> Content) -> some View {
        NavigationStack(path: ui.pathBinding(tab)) { content() }
            .opacity(ui.tab == tab ? 1 : 0)
            .allowsHitTesting(ui.tab == tab)
    }
}

/// A page opened from the account page, over the app. On its first page a swipe from the left edge to the right
/// slides it away with the finger, back to the app (14/12, Tyson: Settings could not be swiped back); a page pushed
/// inside it goes back with the system's own swipe.
struct PanelCover: View {
    let route: PanelRoute
    @Environment(UIState.self) private var ui
    @Environment(\.dot) private var dot
    @State private var path = NavigationPath()
    @State private var drag: CGFloat = 0

    var body: some View {
        GeometryReader { geo in
            let width = geo.size.width
            NavigationStack(path: $path) { PanelPage(route: route).musicDestinations() }
                .themePage()
                .overlay(alignment: .leading) {
                    if path.isEmpty {
                        Color.clear
                            .frame(width: 24)
                            .contentShape(Rectangle())
                            .gesture(DragGesture(minimumDistance: 4, coordinateSpace: .global)
                                .onChanged { g in drag = max(0, g.translation.width) }
                                .onEnded { g in
                                    if drag > width * 0.3 || g.predictedEndTranslation.width > width * 0.5 {
                                        close(width: width)
                                    } else {
                                        withAnimation(.spring(duration: 0.3, bounce: 0)) { drag = 0 }
                                    }
                                })
                            .ignoresSafeArea()
                            .accessibilityHidden(true)
                    }
                }
                .offset(x: drag)
        }
        // nothing of the system's behind the page: the app shows as the page slides away
        .presentationBackground(.clear)
    }

    private func close(width: CGFloat) {
        UISelectionFeedbackGenerator().selectionChanged()
        withAnimation(.spring(duration: 0.28, bounce: 0)) { drag = width } completion: {
            var t = Transaction()
            t.disablesAnimations = true
            withTransaction(t) { ui.route = nil }
        }
    }
}

/// The page a panel tile opens.
struct PanelPage: View {
    let route: PanelRoute

    var body: some View {
        switch route {
        case .notifications: NotificationsView()
        case .collection: CollectionView().keepsDotStyle()
        case .history: MuseumView()
        case .settings: SettingsView()
        case .support: SupportView()
        case .editHome: EditHomeView()
        case .qr: QRView()
        case .country: CountryPicker()
        case .language: LanguagePicker()
        case .newSource: NewSourcePicker()
        case .theme: ThemeView()
        case .importPlaylist: ImportView()
        }
    }
}

// MARK: Tabs

struct TabInfo {
    let tab: AppTab
    let label: String
    let symbol: String
    static let all = [
        TabInfo(tab: .home, label: "Home", symbol: "house.fill"),
        TabInfo(tab: .search, label: "Search", symbol: "magnifyingglass"),
        TabInfo(tab: .library, label: "Library", symbol: "square.stack.fill"),
        TabInfo(tab: .live, label: "Live", symbol: "dot.radiowaves.left.and.right"),
    ]
}

/// ZYX dock (src/components/ZyxDock.tsx on lab): one bar holding every tab, Search included. Closed tabs are glyphs;
/// the open tab is wider and its name slides out of its glyph. One pressed-in pill glides to the tab you tap while
/// the other tabs move aside (a spring, no bounce past the end). The mini player is a pill above it.
struct ZyxDock: View {
    /// Called with the mini player pill's frame on the screen: the player opens out of it.
    let onOpenPlayer: (CGRect) -> Void
    @State private var frame: CGRect = .zero
    @Environment(UIState.self) private var ui
    @Environment(PlayerEngine.self) private var engine
    @Environment(\.dot) private var dot
    @Environment(\.accessibilityReduceMotion) private var reduce
    @State private var lens = DockLens()
    /// Which tab is open, as a number that glides from the old tab to the new one on the app's own 120 Hz steps. The
    /// pill, the tabs after it and the names all read it, so they move together.
    @State private var open = StepSpring()

    var body: some View {
        VStack(spacing: 8) {
            // the pill is the top 54 pt of the dock. It is always there, empty before the first song (14/12, Tyson:
            // the dock keeps one layout from the moment the app opens)
            MiniPlayer(onOpen: { onOpenPlayer(CGRect(x: frame.minX, y: frame.minY, width: frame.width, height: 54)) })
                .fadesIntoPlayer(until: 0.12)
            GeometryReader { geo in
                let tabs = TabInfo.all
                let n = tabs.count
                let inner = geo.size.width
                let ws = min(58, inner / (CGFloat(n) + 1.2))   // a closed tab
                let wa = inner - ws * CGFloat(n - 1)           // the open one takes the rest
                let index = tabs.firstIndex { $0.tab == ui.tab } ?? 0
                let layout = Self.layout(index: index, count: n, ws: ws, wa: wa, inner: inner)
                ZStack(alignment: .topLeading) {
                    // One pressed-in pill under the open tab; every tab before it is closed, so it sits at index × ws.
                    DotRecessed(radius: 27)
                        .frame(width: wa, height: 54)
                        .scaleEffect(x: lens.pillStretch)
                        .modifier(ZyxSlide(open: open, place: { $0 * ws }))
                        .opacity(Double(1 - lens.on * 0.9))
                    // every tab is as wide as an open one and placed by an offset: the tabs after the open one are pushed
                    // right by the extra width. Nothing is resized (lab ZyxDock.tsx DockTab), and the pill and the tabs
                    // move on the same spring, so they stay together.
                    ZStack(alignment: .topLeading) {
                        ForEach(tabs.indices, id: \.self) { i in
                            tab(tabs[i], index: i, ws: ws, wa: wa)
                                .modifier(ZyxSlide(open: open, place: { Self.left(i, open: $0, ws: ws, wa: wa) }))
                                .opacity(lens.baseOpacity(cellLeft: layout.left(i), cell: ws))
                        }
                    }
                    .frame(width: inner, height: 54, alignment: .topLeading)
                    DockLensView(lens: lens, cell: ws, rowWidth: inner, rowHeight: 54, wellHeight: 54, reduce: reduce) {
                        ZStack(alignment: .topLeading) {
                            ForEach(tabs.indices, id: \.self) { i in
                                tab(tabs[i], index: i, ws: ws, wa: wa)
                                    .modifier(ZyxSlide(open: open, place: { Self.left(i, open: $0, ws: ws, wa: wa) }))
                            }
                        }
                        .frame(width: inner, height: 54, alignment: .topLeading)
                    }
                }
                .frame(width: inner, height: 54)
                .frame(maxHeight: .infinity)
                .contentShape(Rectangle())
                .gesture(lens.gesture(layout: layout, pillLeft: open.goal * ws + (wa - ws) / 2, reduce: reduce) { i, fromLens in
                    choose(i, fromLens: fromLens, tabs: tabs, ws: ws, wa: wa, inner: inner)
                })
                .onAppear { open.jump(to: CGFloat(index)) }
                .onChange(of: ui.tab) { _, _ in
                    let i = TabInfo.all.firstIndex { $0.tab == ui.tab } ?? 0
                    open.glide(to: CGFloat(i), stiffness: 420, damping: 32)
                }
            }
            .padding(6)
            .frame(height: 66)
            .floating(33)
            .scaleEffect(lens.press)
            .sinksWithPlayer()
        }
        .onGeometryChange(for: CGRect.self) { $0.frame(in: .global) } action: { frame = $0 }
    }

    /// Cells of the row: closed tabs are ws wide, the open one wa (its glyph at its left, then its name).
    static func layout(index: Int, count: Int, ws: CGFloat, wa: CGFloat, inner: CGFloat) -> DockRowLayout {
        let openLeft = CGFloat(index) * ws
        return DockRowLayout(
            origin: 0, width: inner, lensCell: ws, count: count,
            index: { x in
                let i: Int
                if x < openLeft { i = Int(x / ws) }
                else if x < openLeft + wa { i = index }
                else { i = index + 1 + Int((x - openLeft - wa) / ws) }
                return min(count - 1, max(0, i))
            },
            left: { i in CGFloat(i) * ws + (i > index ? wa - ws : 0) })
    }

    private func choose(_ i: Int, fromLens: Bool, tabs: [TabInfo], ws: CGFloat, wa: CGFloat, inner: CGFloat) {
        guard tabs.indices.contains(i) else { return }
        if fromLens {
            // the pill comes back where the lens was let go (centred on it), then glides to the tab
            open.jump(to: min(max(0, lens.x + ws / 2 - wa / 2), inner - wa) / max(ws, 1))
        } else if ui.tab != tabs[i].tab {
            UISelectionFeedbackGenerator().selectionChanged()
        }
        if tabs[i].tab == .home { ui.homeTaps += 1 }
        Task { @MainActor in
            ui.show(tabs[i].tab)
            open.glide(to: CGFloat(i), stiffness: 420, damping: 32)
        }
    }

    /// One tab, always as wide as an open one: its glyph, then its name, which fades in and slides 14 pt out of the
    /// glyph as the tab opens.
    /// Where tab `i` starts while the open tab is at `open` (a whole number at rest, in between while it glides): the
    /// tabs after the open one are pushed right by the open tab's extra width.
    static func left(_ i: Int, open: CGFloat, ws: CGFloat, wa: CGFloat) -> CGFloat {
        CGFloat(i) * ws + (wa - ws) * min(1, max(0, CGFloat(i) - open))
    }

    private func tab(_ info: TabInfo, index: Int, ws: CGFloat, wa: CGFloat) -> some View {
        let on = ui.tab == info.tab
        return HStack(spacing: 0) {
            Image(systemName: info.symbol)
                .font(.system(size: 21, weight: .semibold))
                .frame(width: ws)
            Text(info.label)
                .font(.dot(19, bold: true))
                .lineLimit(1)
                .modifier(ZyxName(open: open, index: index))
                .frame(width: max(0, wa - ws - 6), alignment: .leading)
        }
        .foregroundStyle(on ? dot.red : dot.text)
        .frame(width: wa, height: 54, alignment: .leading)
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(info.label)
        .accessibilityAddTraits(on ? [.isButton, .isSelected] : .isButton)
        .accessibilityAction { ui.show(info.tab) }
    }
}

/// Places a piece of the ZYX dock by where the open tab is. Only this modifier is worked out again on every step.
private struct ZyxSlide: ViewModifier {
    let open: StepSpring
    let place: (CGFloat) -> CGFloat

    func body(content: Content) -> some View {
        content.offset(x: place(open.value))
    }
}

/// A tab's name: slides out of its icon and shows as its tab opens, goes back as it closes (lab: 14 pt).
private struct ZyxName: ViewModifier {
    let open: StepSpring
    let index: Int

    func body(content: Content) -> some View {
        let on = min(1, max(0, 1 - abs(CGFloat(index) - open.value)))
        content.opacity(Double(on)).offset(x: -20 + 14 * on)
    }
}

/// Glass style only: the Apple Music dock's glass as two shapes that change size as the dock shrinks, the bar into the
/// round button and the wide mini player into the short one. The pieces themselves fade between their two layouts,
/// but Apple's glass drawn below full opacity turns flat and milky (17/12 recording: the bar washed out while
/// scrolling), so in Glass their own glass is left out (hidesOwnGlass) and only their content fades over these.
private struct DockGlassMorph: View {
    let W: CGFloat, H: CGFloat, miniH: CGFloat, gap: CGFloat, miniGap: CGFloat, fullW: CGFloat, shortW: CGFloat
    @Environment(UIState.self) private var ui
    @Environment(\.dot) private var dot

    var body: some View {
        let c = min(1, max(0, ui.dockShrink.value))
        let drop = H + miniGap - (H - miniH) / 2
        ZStack(alignment: .bottomLeading) {
            // mini player: wide above the bar (open) → short beside the round button, level with it (shrunk)
            Color.clear
                .frame(width: W + (shortW - W) * c, height: miniH)
                .floatingGlass(clarity: dot.clarity, in: Capsule())
                .offset(x: (H + gap) * c, y: -(H + miniGap) + drop * c)
                .fadesIntoPlayer(until: 0.22)
            // the bar narrows into the round button, from the leading edge
            Color.clear
                .frame(width: fullW + (H - fullW) * c, height: H)
                .floatingGlass(clarity: dot.clarity, in: Capsule())
                .sinksWithPlayer()
        }
        .allowsHitTesting(false)
    }
}

/// Apple Music dock (src/components/AppleDock.tsx on lab): a tab bar plus a separate round Search button, the mini
/// player above. Scrolling down shrinks the bar to a round button with the open tab; the mini player drops between
/// it and Search. Scrolling up opens it again.
struct AppleDock: View {
    /// Called with the tapped mini player pill's frame on the screen: the player opens out of it.
    let onOpenPlayer: (CGRect) -> Void
    @State private var frame: CGRect = .zero
    @Environment(UIState.self) private var ui
    @Environment(PlayerEngine.self) private var engine
    @Environment(\.dot) private var dot

    private var tabs: [TabInfo] { TabInfo.all.filter { $0.tab != .search } }
    @Environment(\.accessibilityReduceMotion) private var reduce
    @State private var lens = DockLens()
    /// Where the chosen tab's pill is. Stepped on the app's own 120 Hz steps: SwiftUI's own animation clock redraws
    /// only every other refresh on the 16 Pro Max (build 69's log), which made the slide look like 60 fps.
    @State private var pill = StepSpring()
    /// The tab the round button shows while the dock is shrunk (Search has no tab: the one open before it).
    @State private var lastTab: AppTab = .home

    private func appleCell(_ info: TabInfo, width: CGFloat) -> some View {
        let on = ui.tab == info.tab
        return VStack(spacing: 1) {
            Image(systemName: info.symbol).font(.system(size: 19, weight: .semibold))
            Text(info.label).font(.dot(14, bold: on))
        }
        .foregroundStyle(dot.text)
        .frame(width: width, height: 62)
        .contentShape(Rectangle())
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(info.label)
        .accessibilityAddTraits(on ? [.isButton, .isSelected] : .isButton)
        .accessibilityAction { ui.show(info.tab) }
    }

    // lab AppleDock.tsx AM: bar height, gap to Search, mini player height, gap above the bar
    private static let H: CGFloat = 62
    private static let gap: CGFloat = 10
    private static let miniH: CGFloat = 52
    private static let miniGap: CGFloat = 8

    /// Scrolling shrinks the dock (lab 11/12: nothing is resized). Two shapes are laid out once, the full bar and the
    /// round button, and so are two mini players, the wide one above the bar and the short one beside the button;
    /// `c` (0 = open, 1 = shrunk, on the lab's spring) only fades and moves between them.
    var body: some View {
        let collapsed = ui.dockCollapsed
        let H = Self.H, gap = Self.gap, miniH = Self.miniH
        let hasSong = true   // the mini player is always there, empty before the first song
        GeometryReader { geo in
            let W = geo.size.width
            let fullW = W - H - gap
            let shortW = max(0, W - H * 2 - gap * 2)
            let drop = H + Self.miniGap - (H - miniH) / 2   // open: above the bar; shrunk: level with it
            let squeeze = 1 - (1 - H / max(fullW, 1)) * 0.45
            ZStack(alignment: .bottomLeading) {
                if dot.glass {
                    DockGlassMorph(W: W, H: H, miniH: miniH, gap: gap, miniGap: Self.miniGap, fullW: fullW, shortW: shortW)
                }
                if hasSong {
                    // the wide pill is the top of the dock; the short one sits level with the bar, after the round button
                    MiniPlayer(onOpen: { onOpenPlayer(CGRect(x: frame.minX, y: frame.minY, width: frame.width, height: miniH)) },
                               height: miniH)
                        .environment(\.hidesOwnGlass, dot.glass)
                        .frame(width: W)
                        .modifier(DockShrink { c in
                            .init(opacity: Double(max(0, 1 - c / 0.55)), x: (H + gap) * 0.5 * c, y: drop * c)
                        })
                        .fadesIntoPlayer(until: 0.22)
                        .offset(y: -(H + Self.miniGap))
                        .allowsHitTesting(!collapsed)
                        .accessibilityHidden(collapsed)
                        .transition(.move(edge: .bottom).combined(with: .opacity))
                    MiniPlayer(onOpen: {
                        onOpenPlayer(CGRect(x: frame.minX + H + gap, y: frame.maxY - H + (H - miniH) / 2,
                                            width: max(0, frame.width - H * 2 - gap * 2), height: miniH))
                    }, height: miniH, showsNext: shortW >= 230)
                        .environment(\.hidesOwnGlass, dot.glass)
                        .frame(width: shortW)
                        .modifier(DockShrink { c in
                            .init(opacity: Double(max(0, (c - 0.45) / 0.55)), y: -drop * (1 - c))
                        })
                        .fadesIntoPlayer(until: 0.22)
                        .offset(x: H + gap, y: -(H - miniH) / 2)
                        .allowsHitTesting(collapsed)
                        .accessibilityHidden(!collapsed)
                }

                // the full bar's shape: fades out and narrows towards the left
                Color.clear
                    .frame(width: fullW, height: H)
                    .floating(H / 2)
                    .environment(\.hidesOwnGlass, dot.glass)
                    .scaleEffect(lens.press)
                    .modifier(DockShrink { c in
                        .init(opacity: Double(max(0, 1 - c / 0.6)), scaleX: 1 - (1 - squeeze) * c, anchor: .leading)
                    })
                    .sinksWithPlayer()
                    .allowsHitTesting(false)

                // the round button it becomes, with the open tab's glyph: a tap opens the dock again
                Button { ui.dockCollapsed = false } label: {
                    Image(systemName: (TabInfo.all.first { $0.tab == lastTab } ?? TabInfo.all[0]).symbol)
                        .font(.system(size: 21, weight: .semibold))
                        .foregroundStyle(dot.text)
                        .frame(width: H, height: H)
                        .floating(H / 2)
                        .environment(\.hidesOwnGlass, dot.glass)
                        .contentShape(Circle())
                }
                .buttonStyle(DotPressStyle())
                .modifier(DockShrink { c in
                    .init(opacity: Double(max(0, (c - 0.35) / 0.65)), scaleX: 1.18 - 0.18 * c, scaleY: 1.18 - 0.18 * c)
                })
                .sinksWithPlayer()
                .allowsHitTesting(collapsed)
                .accessibilityHidden(!collapsed)
                .accessibilityLabel("Show the tab bar")

                tabRow(width: fullW)
                    .scaleEffect(lens.press)
                    .modifier(DockShrink { c in .init(opacity: Double(max(0, 1 - c * 2.2))) })
                    .sinksWithPlayer()
                    .allowsHitTesting(!collapsed)
                    .accessibilityHidden(collapsed)

                searchButton.offset(x: W - H).sinksWithPlayer()
            }
            .frame(width: W, height: geo.size.height, alignment: .bottomLeading)
        }
        .frame(height: H + (hasSong ? Self.miniGap + miniH : 0))
        .onGeometryChange(for: CGRect.self) { $0.frame(in: .global) } action: { frame = $0 }
        .padding(.horizontal, 6)   // lab: 20 pt from the screen edge (the shell gives 14)
        .onChange(of: ui.tab) { _, tab in if tab != .search { lastTab = tab } }
        .onAppear { if ui.tab != .search { lastTab = ui.tab } }
    }

    /// The chosen tab's pill, the tabs and the lens (hold or drag), in a row `width` wide.
    private func tabRow(width: CGFloat) -> some View {
        let n = tabs.count
        let tw = (width - 8) / CGFloat(n)
        let index = tabs.firstIndex { $0.tab == ui.tab }
        let layout = DockRowLayout(
            origin: 4, width: tw * CGFloat(n), lensCell: tw, count: n,
            index: { x in min(n - 1, max(0, Int(x / tw))) },
            left: { CGFloat($0) * tw })
        return ZStack(alignment: .topLeading) {
            // the chosen tab's pressed-in pill: slides (stretching a little) to the tab you tap. On Search it stays
            // under the tab that was open, faded out (lab: idx < 0)
            DotRecessed(radius: 27)
                .frame(width: tw, height: 54)
                .scaleEffect(x: lens.pillStretch)
                .modifier(StepOffset(x: pill, base: 4, y: 4))
                .opacity(index == nil ? 0 : Double(1 - lens.on * 0.9))
            HStack(spacing: 0) {
                ForEach(tabs.indices, id: \.self) { i in
                    appleCell(tabs[i], width: tw)
                        .opacity(lens.baseOpacity(cellLeft: CGFloat(i) * tw, cell: tw))
                }
            }
            .offset(x: 4)
            DockLensView(lens: lens, cell: tw, rowWidth: tw * CGFloat(n), rowHeight: 62, wellHeight: 54, reduce: reduce) {
                HStack(spacing: 0) {
                    ForEach(tabs.indices, id: \.self) { i in appleCell(tabs[i], width: tw) }
                }
            }
            .offset(x: 4)
        }
        .frame(width: width, height: Self.H, alignment: .topLeading)
        .contentShape(Rectangle())
        .gesture(lens.gesture(layout: layout, pillLeft: pill.goal, reduce: reduce) { i, fromLens in
            guard tabs.indices.contains(i) else { return }
            if fromLens {
                pill.jump(to: lens.x)   // the pill comes back where the lens was let go
            } else if ui.tab != tabs[i].tab {
                UISelectionFeedbackGenerator().selectionChanged()
            }
            let target = CGFloat(i) * tw
            if tabs[i].tab == .home { ui.homeTaps += 1 }
            Task { @MainActor in
                ui.show(tabs[i].tab)
                pill.glide(to: target, stiffness: 420, damping: 32)
            }
        })
        .onAppear { pill.jump(to: CGFloat(index ?? 0) * tw) }
        .onChange(of: ui.tab) { _, _ in
            guard let i = tabs.firstIndex(where: { $0.tab == ui.tab }) else { return }
            pill.glide(to: CGFloat(i) * tw, stiffness: 420, damping: 32)
        }
        .onChange(of: tw) { _, _ in pill.jump(to: CGFloat(index ?? 0) * tw) }
    }

    /// The separate round Search button. On the Search page it is pressed in like a chosen tab: a well inside the
    /// button, 6 pt from its edge (lab), not the whole button sunk.
    private var searchButton: some View {
        let on = ui.tab == .search
        return Button {
            UISelectionFeedbackGenerator().selectionChanged()
            ui.show(.search)
        } label: {
            Image(systemName: "magnifyingglass")
                .font(.system(size: 21, weight: .semibold))
                .foregroundStyle(dot.text)
                .frame(width: Self.H, height: Self.H)
                .background {
                    ZStack {
                        DotRaised(radius: Self.H / 2, floating: true)
                        if on { DotRecessed(radius: Self.H / 2 - 6).padding(6).transition(.opacity) }
                    }
                }
                .contentShape(Circle())
        }
        .buttonStyle(DotPressStyle(scale: 1.12))
        .animation(.easeOut(duration: 0.18), value: on)
        .accessibilityLabel("Search")
        .accessibilityAddTraits(on ? .isSelected : [])
    }
}

/// The mini player pill: the cover's left side follows the pill's curve, its right side keeps small corners and it
/// runs a third wider than tall; a filled round play button and Next.
struct MiniPlayer: View {
    let onOpen: () -> Void
    /// 54 in the ZYX dock (cover 51 × 38), 52 in the Apple Music dock (cover 48 × 36), as on lab.
    var height: CGFloat = 54
    /// Off in a pill too narrow for it (the short pill beside the round button on a narrow screen: the song's name
    /// was cut to one letter).
    var showsNext = true
    @Environment(PlayerEngine.self) private var engine
    @Environment(LibraryStore.self) private var store
    @Environment(\.dot) private var dot

    var body: some View {
        let id = engine.current ?? ""
        let song = store.song(id)
        // nothing has been played yet: the pill keeps its place and says so, its buttons are dimmed
        let empty = engine.current == nil
        let artShape = UnevenRoundedRectangle(topLeadingRadius: height / 2 - 8, bottomLeadingRadius: height / 2 - 8,
                                              bottomTrailingRadius: 9, topTrailingRadius: 9, style: .continuous)
        HStack(spacing: 10) {
            Button(action: onOpen) {
                HStack(spacing: 10) {
                    Group {
                        if empty {
                            artShape.fill(dot.dn)
                                .overlay(Image(systemName: "music.note").font(.system(size: 15, weight: .semibold)).foregroundStyle(dot.text2))
                        } else {
                            CoverImage(id: id, radius: 0).clipShape(artShape)
                        }
                    }
                    .frame(width: (height - 16) * 4 / 3, height: height - 16)
                    VStack(alignment: .leading, spacing: 0) {
                        Text(empty ? "No music yet" : (song.title ?? "Loading…")).font(.dot(17, bold: true))
                            .foregroundStyle(empty ? dot.text2 : dot.text).lineLimit(1)
                        if empty {
                            Text("Pick a song to play").font(.dot(14)).foregroundStyle(dot.text2).lineLimit(1)
                        } else if engine.error != nil {
                            Text("Couldn't play").font(.dot(14)).foregroundStyle(dot.red)
                        } else {
                            Text(engine.isLoading ? "Loading…" : (song.artist ?? "")).font(.dot(14)).foregroundStyle(dot.text2).lineLimit(1)
                        }
                    }
                    Spacer(minLength: 0)
                }
                .contentShape(Rectangle())
            }
            .buttonStyle(.plain)
            .disabled(empty)
            .accessibilityLabel(empty ? "No music yet" : "Open player")

            Button { engine.togglePlay() } label: {
                Image(systemName: engine.isPlaying ? "pause.fill" : "play.fill")
                    .font(.system(size: 16))
                    .foregroundStyle(dot.bg)
                    .frame(width: 38, height: 38)
                    .background(Circle().fill(dot.text))
                    .frame(width: 44, height: 44)
            }
            .buttonStyle(DotPressStyle())
            .disabled(empty)
            .opacity(empty ? 0.3 : 1)
            .accessibilityLabel(engine.isPlaying ? "Pause" : "Play")

            if showsNext {
                Button { engine.next() } label: {
                    Image(systemName: "forward.fill")
                        .font(.system(size: 18))
                        .foregroundStyle(dot.text)
                        .frame(width: 40, height: 44)
                }
                .buttonStyle(DotPressStyle())
                .disabled(empty)
                .opacity(empty ? 0.3 : 1)
                .accessibilityLabel("Next")
            }
        }
        .padding(.leading, 8)
        .padding(.trailing, 4)
        .frame(height: height)
        .floating(height / 2)
    }
}

// MARK: Shared header parts

/// The ZYX wordmark with its red dot (the spot the pixel Alex has in the main app; no Alex here).
struct ZyxWordmark: View {
    var size: CGFloat = 34
    @Environment(\.dot) private var dot

    var body: some View {
        HStack(alignment: .top, spacing: 3) {
            Text(Core.name).font(.dot(size, bold: true)).foregroundStyle(dot.text)
            Circle().fill(dot.red).frame(width: 7, height: 7).padding(.top, 4)
        }
        .accessibilityLabel("ZYX")
    }
}

/// The round avatar at the top right; opens the account panel.
struct AvatarButton: View {
    @Environment(UIState.self) private var ui
    @Environment(AccountStore.self) private var account
    @Environment(\.dot) private var dot

    var body: some View {
        Button {
            ui.openPanel()
        } label: {
            Circle()
                .fill(dot.text2.opacity(0.5))
                .overlay(Text(initial).font(.dot(20, bold: true)).foregroundStyle(.white))
                .padding(4)
                .frame(width: 46, height: 46)
                .background(DotRaised(radius: 23))
        }
        .buttonStyle(DotPressStyle())
        .accessibilityLabel("Account")
    }

    private var initial: String {
        String((account.session?.username ?? "Z").prefix(1)).uppercased()
    }
}

/// Live listening rooms are not in the iOS app yet.
struct LiveView: View {
    @Environment(\.dot) private var dot

    var body: some View {
        VStack(alignment: .leading, spacing: 16) {
            HStack { ZyxWordmark(); Spacer(); AvatarButton() }.tabHeaderRow()
            Text("Live").font(.dot(34, bold: true)).foregroundStyle(dot.text)
            VStack(alignment: .leading, spacing: 8) {
                Image(systemName: "dot.radiowaves.left.and.right").font(.system(size: 28, weight: .semibold)).foregroundStyle(dot.text)
                Text("Listening rooms are coming to the iOS app").font(.dot(20, bold: true)).foregroundStyle(dot.text)
                Text("Open the main ZYX app to join or start a room for now.").font(.dot(16)).foregroundStyle(dot.text2)
            }
            .padding(16)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(DotRaised(radius: 24))
            Spacer()
        }
        .padding(.horizontal, 18)
        .themePage()
        .toolbar(.hidden, for: .navigationBar)
    }
}
