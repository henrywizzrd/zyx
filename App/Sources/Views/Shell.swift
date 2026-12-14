import SwiftUI
import ZYXCore

enum AppTab: Hashable {
    case home, search, library, live
}

/// Pages opened from the account panel, shown over the app.
enum PanelRoute: String, Identifiable {
    case notifications, collection, history, settings, support, editHome, qr, country, language
    var id: String { rawValue }
}

/// What the shell shares with its pages: the tab, the account panel, the Apple Music dock's collapse.
@MainActor
@Observable
final class UIState {
    var tab: AppTab = .home {
        didSet {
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
    var panelOpen = false
    var dockCollapsed = false
    var route: PanelRoute?
    var focusSearch = 0
}

/// Pages, the floating dock and the mini player above it, and the account panel.
struct AppShell: View {
    @Environment(PlayerEngine.self) private var engine
    @Environment(AppModel.self) private var model
    @Environment(UIState.self) private var ui
    @Environment(\.dot) private var dot
    @AppStorage("dockStyle") private var dockStyle = "zyx"
    @State private var showPlayer = false
    @State private var panelDrag: CGFloat = 0
    @State private var width: CGFloat = 390

    /// 0 = account page closed, 1 = open; follows the finger while swiping it away.
    private var openness: CGFloat {
        ui.panelOpen ? max(0, 1 - panelDrag / max(width, 1)) : 0
    }

    /// Swipe from the left edge to the right to go back to the screen before.
    private var edgeSwipe: some Gesture {
        DragGesture(minimumDistance: 8)
            .onChanged { g in
                guard g.startLocation.x < 40 else { return }
                panelDrag = max(0, g.translation.width)
            }
            .onEnded { g in
                guard g.startLocation.x < 40 else { return }
                if panelDrag > width * 0.3 || g.predictedEndTranslation.width > width * 0.5 {
                    closePanel()
                } else {
                    withAnimation(.spring(duration: 0.3, bounce: 0)) { panelDrag = 0 }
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
            dot.bg.ignoresSafeArea()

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
                        AppleDock { showPlayer = true }
                    } else {
                        ZyxDock { showPlayer = true }
                    }
                }
                .padding(.horizontal, 14)
                .padding(.bottom, 4)
            }
            // While the account page is open the app behind it moves a little to the left and darkens.
            .offset(x: -width * 0.28 * openness)
            .overlay(Color.black.opacity(0.35 * openness).ignoresSafeArea().allowsHitTesting(false))

            if ui.panelOpen {
                AccountPanel()
                    .offset(x: panelDrag)
                    .transition(.move(edge: .trailing))
                    .simultaneousGesture(edgeSwipe)
                    .zIndex(2)
            }
        }
        .background(GeometryReader { g in Color.clear.onAppear { width = g.size.width }.onChange(of: g.size.width) { _, w in width = w } })
        .overlay(alignment: .topTrailing) {
            FPSBadge().padding(.trailing, 16).padding(.top, 2)
        }
        .fullScreenCover(isPresented: $showPlayer) {
            PlayerView().zyx(model)
        }
        .fullScreenCover(item: $ui.route) { route in
            NavigationStack { PanelPage(route: route).musicDestinations() }.zyx(model)
        }
        .onChange(of: ui.tab) { _, _ in ui.dockCollapsed = false }
    }

    private func closePanel() {
        withAnimation(.spring(duration: 0.3, bounce: 0)) { panelDrag = width }
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.3) {
            var t = Transaction()
            t.disablesAnimations = true
            withTransaction(t) {
                ui.panelOpen = false
                panelDrag = 0
            }
        }
    }

    private func page<Content: View>(_ tab: AppTab, @ViewBuilder _ content: () -> Content) -> some View {
        NavigationStack(path: ui.pathBinding(tab)) { content() }
            .opacity(ui.tab == tab ? 1 : 0)
            .allowsHitTesting(ui.tab == tab)
    }
}

/// The page a panel tile opens.
struct PanelPage: View {
    let route: PanelRoute

    var body: some View {
        switch route {
        case .notifications: NotificationsView()
        case .collection: CollectionView()
        case .history: MuseumView()
        case .settings: SettingsView()
        case .support: SupportView()
        case .editHome: EditHomeView()
        case .qr: QRView()
        case .country: CountryPicker()
        case .language: LanguagePicker()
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
    let onOpenPlayer: () -> Void
    @Environment(UIState.self) private var ui
    @Environment(PlayerEngine.self) private var engine
    @Environment(\.dot) private var dot
    @Environment(\.accessibilityReduceMotion) private var reduce
    @State private var lens = DockLens()
    @State private var pillX: CGFloat = 0

    var body: some View {
        VStack(spacing: 8) {
            if engine.current != nil {
                MiniPlayer(onOpen: onOpenPlayer)
                    .transition(.move(edge: .bottom).combined(with: .opacity))
            }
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
                        .offset(x: pillX)
                        .opacity(Double(1 - lens.on * 0.9))
                    HStack(spacing: 0) {
                        ForEach(tabs.indices, id: \.self) { i in
                            tab(tabs[i], ws: ws, wa: wa)
                                .opacity(lens.baseOpacity(cellLeft: layout.left(i), cell: ws))
                        }
                    }
                    .animation(.spring(response: 0.42, dampingFraction: 0.8), value: ui.tab)
                    DockLensView(lens: lens, cell: ws, rowWidth: inner, rowHeight: 54, wellHeight: 54, reduce: reduce) {
                        HStack(spacing: 0) {
                            ForEach(tabs.indices, id: \.self) { i in tab(tabs[i], ws: ws, wa: wa) }
                        }
                    }
                }
                .frame(width: inner, height: 54)
                .frame(maxHeight: .infinity)
                .contentShape(Rectangle())
                .gesture(lens.gesture(layout: layout, pillLeft: pillX + (wa - ws) / 2, reduce: reduce) { i, fromLens in
                    choose(i, fromLens: fromLens, tabs: tabs, ws: ws, wa: wa, inner: inner)
                })
                .onAppear { pillX = CGFloat(index) * ws }
                .onChange(of: ui.tab) { _, _ in
                    let i = TabInfo.all.firstIndex { $0.tab == ui.tab } ?? 0
                    withAnimation(DockSpring.snap) { pillX = CGFloat(i) * ws }
                }
                .onChange(of: ws) { _, _ in pillX = CGFloat(index) * ws }
            }
            .padding(6)
            .frame(height: 66)
            .floating(33)
            .scaleEffect(lens.press)
        }
        .animation(.easeOut(duration: 0.25), value: engine.current != nil)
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
            var t = Transaction()
            t.disablesAnimations = true
            withTransaction(t) { pillX = min(max(0, lens.x + ws / 2 - wa / 2), inner - wa) }
        } else if ui.tab != tabs[i].tab {
            UISelectionFeedbackGenerator().selectionChanged()
        }
        let target = CGFloat(i) * ws
        if tabs[i].tab == .home { ui.homeTaps += 1 }
        Task { @MainActor in
            ui.tab = tabs[i].tab
            withAnimation(DockSpring.snap) { pillX = target }
        }
    }

    private func tab(_ info: TabInfo, ws: CGFloat, wa: CGFloat) -> some View {
        let on = ui.tab == info.tab
        return HStack(spacing: 0) {
            Image(systemName: info.symbol)
                .font(.system(size: 21, weight: .semibold))
                .scaleEffect(on ? 1.06 : 1)
                .frame(width: ws)
            // The name comes out of the glyph: it fades in, grows from the glyph's side and slides right.
            Text(info.label)
                .font(.dot(19, bold: true))
                .lineLimit(1)
                .fixedSize()
                .opacity(on ? 1 : 0)
                .scaleEffect(on ? 1 : 0.55, anchor: .leading)
                .offset(x: on ? -4 : -16)
                .frame(width: on ? max(0, wa - ws) : 0, alignment: .leading)
                .clipped()
        }
        .foregroundStyle(on ? dot.red : dot.text)
        .frame(width: on ? wa : ws, height: 54, alignment: .leading)
        .contentShape(Rectangle())
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(info.label)
        .accessibilityAddTraits(on ? [.isButton, .isSelected] : .isButton)
        .accessibilityAction { ui.tab = info.tab }
    }
}

/// ZYX dock (src/components/ZyxDock.tsx on lab): one bar holding every tab, Search included. Closed tabs are glyphs;
/// the open tab is wider and its name slides out of its glyph. One pressed-in pill glides to the tab you tap while
/// the other tabs move aside (a spring, no bounce past the end). The mini player is a pill above it.
struct ZyxDock: View {
    let onOpenPlayer: () -> Void
    @Environment(UIState.self) private var ui
    @Environment(PlayerEngine.self) private var engine
    @Environment(\.dot) private var dot
    var body: some View {
        VStack(spacing: 8) {
            if engine.current != nil {
                MiniPlayer(onOpen: onOpenPlayer)
                    .transition(.move(edge: .bottom).combined(with: .opacity))
            }
            GeometryReader { geo in
                let tabs = TabInfo.all
                let inner = geo.size.width
                let ws = min(58, inner / (CGFloat(tabs.count) + 1.2))   // a closed tab
                let wa = inner - ws * CGFloat(tabs.count - 1)           // the open one takes the rest
                let index = CGFloat(tabs.firstIndex { $0.tab == ui.tab } ?? 0)
                ZStack(alignment: .leading) {
                    // One pressed-in pill under the open tab; every tab before it is closed, so it sits at index × ws.
                    DotRecessed(radius: 27)
                        .frame(width: wa, height: 54)
                        .offset(x: index * ws)
                    HStack(spacing: 0) {
                        ForEach(tabs, id: \.label) { info in
                            tab(info, ws: ws, wa: wa)
                        }
                    }
                }
                .frame(maxHeight: .infinity)
                .animation(.spring(response: 0.42, dampingFraction: 0.8), value: ui.tab)
            }
            .padding(6)
            .frame(height: 66)
            .floating(33)
        }
        .animation(.easeOut(duration: 0.25), value: engine.current != nil)
    }

    private func tab(_ info: TabInfo, ws: CGFloat, wa: CGFloat) -> some View {
        let on = ui.tab == info.tab
        return Button {
            guard !on else { return }
            UISelectionFeedbackGenerator().selectionChanged()
            ui.tab = info.tab
        } label: {
            HStack(spacing: 0) {
                Image(systemName: info.symbol)
                    .font(.system(size: 21, weight: .semibold))
                    .scaleEffect(on ? 1.06 : 1)
                    .frame(width: ws)
                // The name comes out of the glyph: it fades in, grows from the glyph's side and slides right.
                Text(info.label)
                    .font(.dot(19, bold: true))
                    .lineLimit(1)
                    .fixedSize()
                    .opacity(on ? 1 : 0)
                    .scaleEffect(on ? 1 : 0.55, anchor: .leading)
                    .offset(x: on ? -4 : -16)
                    .frame(width: on ? max(0, wa - ws) : 0, alignment: .leading)
                    .clipped()
            }
            .foregroundStyle(on ? dot.red : dot.text)
            .frame(width: on ? wa : ws, height: 54, alignment: .leading)
            .contentShape(Rectangle())
        }
        .buttonStyle(DotPressStyle())
        .accessibilityLabel(info.label)
        .accessibilityAddTraits(on ? .isSelected : [])
    }
}

/// Apple Music dock (src/components/AppleDock.tsx on lab): a tab bar plus a separate round Search button, the mini
/// player above. Scrolling down shrinks the bar to a round button with the open tab; the mini player drops between
/// it and Search. Scrolling up opens it again.
struct AppleDock: View {
    let onOpenPlayer: () -> Void
    @Environment(UIState.self) private var ui
    @Environment(PlayerEngine.self) private var engine
    @Environment(\.dot) private var dot

    private var tabs: [TabInfo] { TabInfo.all.filter { $0.tab != .search } }
    @Environment(\.accessibilityReduceMotion) private var reduce
    @State private var lens = DockLens()
    @State private var pillX: CGFloat = 0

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
        .accessibilityAction { ui.tab = info.tab }
    }

    var body: some View {
        let collapsed = ui.dockCollapsed
        VStack(spacing: 8) {
            if engine.current != nil, !collapsed {
                MiniPlayer(onOpen: onOpenPlayer).transition(.move(edge: .bottom).combined(with: .opacity))
            }
            HStack(spacing: 10) {
                if collapsed {
                    let open = TabInfo.all.first { $0.tab == ui.tab } ?? TabInfo.all[0]
                    round(open.symbol, label: open.label, on: false) { ui.dockCollapsed = false }
                    if engine.current != nil {
                        MiniPlayer(onOpen: onOpenPlayer).transition(.opacity)
                    } else {
                        Spacer()
                    }
                } else {
                    GeometryReader { geo in
                        let n = tabs.count
                        let tw = (geo.size.width - 8) / CGFloat(n)
                        let index = tabs.firstIndex { $0.tab == ui.tab }
                        let layout = DockRowLayout(
                            origin: 4, width: tw * CGFloat(n), lensCell: tw, count: n,
                            index: { x in min(n - 1, max(0, Int(x / tw))) },
                            left: { CGFloat($0) * tw })
                        ZStack(alignment: .topLeading) {
                            // the chosen tab's pressed-in pill: slides (stretching a little) to the tab you tap
                            DotRecessed(radius: 27)
                                .frame(width: tw, height: 54)
                                .scaleEffect(x: lens.pillStretch)
                                .offset(x: 4 + pillX, y: 4)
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
                        .frame(width: geo.size.width, height: 62, alignment: .topLeading)
                        .contentShape(Rectangle())
                        .gesture(lens.gesture(layout: layout, pillLeft: pillX, reduce: reduce) { i, fromLens in
                            guard tabs.indices.contains(i) else { return }
                            if fromLens {
                                var t = Transaction()
                                t.disablesAnimations = true
                                withTransaction(t) { pillX = lens.x }   // the pill comes back where the lens was let go
                            } else if ui.tab != tabs[i].tab {
                                UISelectionFeedbackGenerator().selectionChanged()
                            }
                            let target = CGFloat(i) * tw
                            if tabs[i].tab == .home { ui.homeTaps += 1 }
                            Task { @MainActor in
                                ui.tab = tabs[i].tab
                                withAnimation(DockSpring.snap) { pillX = target }
                            }
                        })
                        .onAppear { pillX = CGFloat(index ?? 0) * tw }
                        .onChange(of: ui.tab) { _, _ in
                            guard let i = tabs.firstIndex(where: { $0.tab == ui.tab }) else { return }
                            withAnimation(DockSpring.snap) { pillX = CGFloat(i) * tw }
                        }
                        .onChange(of: tw) { _, _ in pillX = CGFloat(index ?? 0) * tw }
                    }
                    .frame(height: 62)
                    .floating(31)
                    .scaleEffect(lens.press)
                }
                round("magnifyingglass", label: "Search", on: ui.tab == .search) { ui.tab = .search }
            }
        }
        .animation(.spring(duration: 0.35, bounce: 0.1), value: collapsed)
        .animation(.easeOut(duration: 0.25), value: engine.current != nil)
    }

    private func round(_ symbol: String, label: String, on: Bool, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Image(systemName: symbol)
                .font(.system(size: 21, weight: .semibold))
                .foregroundStyle(dot.text)
                .frame(width: 62, height: 62)
                .background { if on { DotRecessed(radius: 31) } else { DotRaised(radius: 31, floating: true) } }
                .contentShape(Circle())
        }
        .buttonStyle(DotPressStyle())
        .accessibilityLabel(label)
    }
}

/// The mini player pill: the cover's left side follows the pill's curve, its right side keeps small corners and it
/// runs a third wider than tall; a filled round play button and Next.
struct MiniPlayer: View {
    let onOpen: () -> Void
    @Environment(PlayerEngine.self) private var engine
    @Environment(LibraryStore.self) private var store
    @Environment(\.dot) private var dot

    var body: some View {
        let id = engine.current ?? ""
        let song = store.song(id)
        HStack(spacing: 10) {
            Button(action: onOpen) {
                HStack(spacing: 10) {
                    CoverImage(id: id, radius: 0)
                        .frame(width: 51, height: 38)
                        .clipShape(UnevenRoundedRectangle(topLeadingRadius: 19, bottomLeadingRadius: 19,
                                                          bottomTrailingRadius: 9, topTrailingRadius: 9, style: .continuous))
                    VStack(alignment: .leading, spacing: 0) {
                        Text(song.title ?? "Loading…").font(.dot(17, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                        if engine.error != nil {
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
            .accessibilityLabel("Open player")

            Button { engine.togglePlay() } label: {
                Image(systemName: engine.isPlaying ? "pause.fill" : "play.fill")
                    .font(.system(size: 16))
                    .foregroundStyle(dot.bg)
                    .frame(width: 38, height: 38)
                    .background(Circle().fill(dot.text))
                    .frame(width: 44, height: 44)
            }
            .buttonStyle(DotPressStyle())
            .accessibilityLabel(engine.isPlaying ? "Pause" : "Play")

            Button { engine.next() } label: {
                Image(systemName: "forward.fill")
                    .font(.system(size: 18))
                    .foregroundStyle(dot.text)
                    .frame(width: 40, height: 44)
            }
            .buttonStyle(DotPressStyle())
            .accessibilityLabel("Next")
        }
        .padding(.leading, 8)
        .padding(.trailing, 4)
        .frame(height: 54)
        .floating(27)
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
            withAnimation(.spring(duration: 0.38, bounce: 0)) { ui.panelOpen = true }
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
            HStack { ZyxWordmark(); Spacer(); AvatarButton() }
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
        .padding(.top, 8)
        .background(dot.bg)
        .toolbar(.hidden, for: .navigationBar)
    }
}
