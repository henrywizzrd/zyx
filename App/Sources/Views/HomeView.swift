import SwiftUI
import ZYXCore

/// Home: Recently played and Downloaded as recessed trays (cover, title and label in one tray), then Start here.
struct HomeView: View {
    @Environment(PlayerEngine.self) private var engine
    @Environment(LibraryStore.self) private var store
    @Environment(\.dot) private var dot

    var body: some View {
        let history = Array(store.library.history.prefix(20)).map(\.id)
        let downloads = Array(store.library.downloads.prefix(20)).map(\.id)
        ScrollView {
            VStack(alignment: .leading, spacing: 28) {
                HStack(alignment: .top, spacing: 4) {
                    Text(Core.name).font(.dot(40, bold: true)).foregroundStyle(dot.text)
                    Circle().fill(dot.red).frame(width: 8, height: 8).padding(.top, 6)
                    Spacer()
                }
                .padding(.top, 8)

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

                VStack(alignment: .leading, spacing: 8) {
                    DotSectionTitle(text: history.isEmpty ? "Start here" : "More to play")
                    LazyVStack(spacing: 0) {
                        ForEach(Array(StarterTracks.ids.enumerated()), id: \.offset) { index, id in
                            SongRow(id: id) { engine.play(StarterTracks.ids, start: index) }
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
        .onAppear { engine.ensureTitles(StarterTracks.ids + history + downloads) }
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
