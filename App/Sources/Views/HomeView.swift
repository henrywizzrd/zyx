import SwiftUI
import ZYXCore

/// Home: Recently played and Downloaded as recessed trays (cover, title and label in one tray), shortcuts to
/// My Collection, Museum and Moods & genres, then YouTube Music's Home shelves (Start here if they can't load).
struct HomeView: View {
    @Environment(PlayerEngine.self) private var engine
    @Environment(LibraryStore.self) private var store
    @Environment(UpdateChecker.self) private var updates
    @Environment(\.dot) private var dot
    @State private var shelves: [Shelf]?
    @State private var shelvesFailed = false
    @State private var showFeed = false

    var body: some View {
        let history = Array(store.library.history.prefix(20)).map(\.id)
        let downloads = Array(store.library.downloads.prefix(20)).map(\.id)
        ScrollView {
            VStack(alignment: .leading, spacing: 28) {
                HStack(alignment: .top, spacing: 4) {
                    Text(Core.name).font(.dot(40, bold: true)).foregroundStyle(dot.text)
                    Circle().fill(dot.red).frame(width: 8, height: 8).padding(.top, 6)
                    Spacer()
                    NavigationLink(value: MusicRoute.notifications) {
                        Image(systemName: "bell.fill")
                            .font(.system(size: 16, weight: .semibold))
                            .foregroundStyle(dot.text)
                            .frame(width: 44, height: 44)
                            .background(DotRaised(radius: 22))
                    }
                    .buttonStyle(DotPressStyle())
                    .accessibilityLabel("Notifications")
                }
                .padding(.top, 8)

                UpdateBanner()

                // Songs / Feed: pill switches sit in the page in Dot (recessed), the chosen side raised.
                HStack(spacing: 4) {
                    switchSide("Songs", on: !showFeed) { showFeed = false }
                    switchSide("Feed", on: showFeed) { showFeed = true }
                }
                .padding(4)
                .background(DotRecessed(radius: 24))

                if showFeed {
                    FeedView()
                } else {

                HStack(spacing: 12) {
                    shortcut("My Collection", symbol: "globe.americas.fill", route: .collection)
                    shortcut("Museum", symbol: "calendar", route: .museum)
                    shortcut("Genres", symbol: "square.grid.2x2.fill", route: .genres)
                }

                if !history.isEmpty {
                    trayRow("Recently played", ids: history) { id in
                        let plays = store.song(id).playCount
                        return plays == 1 ? "Played once" : "Played \(plays) times"
                    }
                }
                if !downloads.isEmpty {
                    trayRow("Downloaded", ids: downloads) { id in
                        store.song(id).duration.map { Core.clock($0) } ?? "Offline"
                    }
                }

                if let shelves, !shelves.isEmpty {
                    ForEach(Array(shelves.enumerated()), id: \.offset) { _, shelf in
                        ShelfView(shelf: shelf)
                    }
                } else if shelves == nil && !shelvesFailed {
                    ProgressView().frame(maxWidth: .infinity).padding(.vertical, 20)
                } else {
                    VStack(alignment: .leading, spacing: 8) {
                        DotSectionTitle(text: "Start here")
                        LazyVStack(spacing: 0) {
                            ForEach(Array(StarterTracks.ids.enumerated()), id: \.offset) { index, id in
                                SongRow(id: id) { engine.play(StarterTracks.ids, start: index) }
                            }
                        }
                    }
                }
                }
            }
            .padding(.horizontal, 20)
            .padding(.bottom, dockClearance)
        }
        .scrollIndicators(.hidden)
        .background(dot.bg)
        .toolbar(.hidden, for: .navigationBar)
        .musicDestinations()
        .onAppear { engine.ensureTitles(history + downloads) }
        .task {
            guard shelves == nil else { return }
            do {
                shelves = try await MusicAPI.home()
            } catch {
                shelvesFailed = true
                engine.ensureTitles(StarterTracks.ids)
            }
        }
        .refreshable {
            if let fresh = try? await MusicAPI.home() { shelves = fresh }
        }
    }

    private func switchSide(_ title: String, on: Bool, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Text(title)
                .font(.dot(17, bold: true))
                .foregroundStyle(on ? dot.text : dot.text2)
                .frame(maxWidth: .infinity, minHeight: 40)
                .background { if on { DotRaised(radius: 20) } }
        }
        .buttonStyle(DotPressStyle())
    }

    /// A raised shortcut card (cards are raised in Dot).
    private func shortcut(_ title: String, symbol: String, route: MusicRoute) -> some View {
        NavigationLink(value: route) {
            VStack(alignment: .leading, spacing: 8) {
                Image(systemName: symbol).font(.system(size: 18, weight: .semibold))
                Text(title).font(.dot(15, bold: true)).lineLimit(1).minimumScaleFactor(0.8)
            }
            .foregroundStyle(dot.text)
            .padding(12)
            .frame(maxWidth: .infinity, minHeight: 78, alignment: .leading)
            .background(DotRaised(radius: 16))
        }
        .buttonStyle(DotPressStyle())
    }

    /// A row of recessed trays scrolling sideways. Tap plays from that song; long press opens the song menu.
    private func trayRow(_ title: String, ids: [String], label: @escaping (String) -> String) -> some View {
        VStack(alignment: .leading, spacing: 10) {
            DotSectionTitle(text: title)
            ScrollView(.horizontal) {
                LazyHStack(spacing: 12) {
                    ForEach(Array(ids.enumerated()), id: \.offset) { index, id in
                        SongMenu(id: id) {
                            tray(id: id, label: label(id))
                        } primaryAction: {
                            engine.play(ids, start: index)
                        }
                    }
                }
                .padding(.horizontal, 20)
                .padding(.vertical, 4)
            }
            .scrollIndicators(.hidden)
            .padding(.horizontal, -20)
        }
    }

    private func tray(id: String, label: String) -> some View {
        VStack(alignment: .leading, spacing: 6) {
            CoverImage(id: id, radius: 10)
                .frame(width: 132, height: 132)
            Text(store.song(id).title ?? "Loading…")
                .font(.dot(15, bold: true))
                .foregroundStyle(dot.text)
                .lineLimit(1)
            Text(label)
                .font(.dot(13))
                .foregroundStyle(dot.text2)
                .lineLimit(1)
        }
        .frame(width: 132)
        .padding(8)
        .padding(.bottom, 3)
        .background(DotRecessed(radius: 18))
        .overlay(alignment: .topTrailing) {
            if engine.current == id {
                Circle().fill(dot.red).frame(width: 7, height: 7).padding(14)
            }
        }
    }
}
