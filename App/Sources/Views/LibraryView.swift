import SwiftUI
import ZYXCore

enum SongListKind: Hashable {
    case liked, downloads, history

    var title: String {
        switch self {
        case .liked: return "Liked"
        case .downloads: return "Downloads"
        case .history: return "History"
        }
    }

    var symbol: String {
        switch self {
        case .liked: return "heart.fill"
        case .downloads: return "arrow.down.circle.fill"
        case .history: return "clock.fill"
        }
    }
}

/// Library: Liked, Downloads and History tiles, the user's playlists, and the test tools.
struct LibraryView: View {
    @Environment(PlayerEngine.self) private var engine
    @Environment(LibraryStore.self) private var store
    @Environment(DownloadManager.self) private var downloads
    @Environment(FPSMeter.self) private var meter
    @Environment(\.dot) private var dot
    @State private var naming = false
    @State private var newName = ""
    @State private var renaming: Playlist?

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 24) {
                DotHeader(title: "Library") {
                    DotRoundButton(symbol: "plus", label: "New playlist") { naming = true }
                }

                HStack(spacing: 12) {
                    tile(.liked, count: store.library.liked.count)
                    tile(.downloads, count: store.library.downloads.count)
                    tile(.history, count: store.library.history.count)
                }

                VStack(alignment: .leading, spacing: 8) {
                    DotSectionTitle(text: "Playlists")
                    if store.library.playlists.isEmpty {
                        Text("No playlists yet. Make one with + or from a song's menu.")
                            .font(.dot(15))
                            .foregroundStyle(dot.text2)
                            .padding(.vertical, 8)
                    }
                    LazyVStack(spacing: 0) {
                        ForEach(store.library.playlists) { list in
                            NavigationLink(value: list.id) { playlistRow(list) }
                                .buttonStyle(.plain)
                                .contextMenu {
                                    Button { renaming = list; newName = list.name } label: { Label("Rename", systemImage: "pencil") }
                                    Button(role: .destructive) {
                                        store.update { $0.deletePlaylist(list.id) }
                                    } label: { Label("Delete", systemImage: "trash") }
                                }
                        }
                    }
                }

                AccountSection()
                tools
            }
            .padding(.horizontal, 20)
            .padding(.bottom, dockClearance)
        }
        .scrollIndicators(.hidden)
        .background(dot.bg)
        .toolbar(.hidden, for: .navigationBar)
        .navigationDestination(for: SongListKind.self) { SongListView(kind: $0) }
        .navigationDestination(for: UUID.self) { PlaylistView(id: $0) }
        .musicDestinations()
        .alert("New playlist", isPresented: $naming) {
            TextField("Name", text: $newName)
            Button("Cancel", role: .cancel) { newName = "" }
            Button("Create") { store.update { $0.createPlaylist(named: newName) }; newName = "" }
        }
        .alert("Rename playlist", isPresented: Binding(get: { renaming != nil }, set: { if !$0 { renaming = nil } })) {
            TextField("Name", text: $newName)
            Button("Cancel", role: .cancel) { renaming = nil }
            Button("Save") {
                if let list = renaming { store.update { $0.renamePlaylist(list.id, to: newName) } }
                renaming = nil
            }
        }
    }

    /// Cards are raised in Dot.
    private func tile(_ kind: SongListKind, count: Int) -> some View {
        NavigationLink(value: kind) {
            VStack(alignment: .leading, spacing: 10) {
                Image(systemName: kind.symbol).font(.system(size: 20, weight: .semibold))
                Spacer(minLength: 0)
                Text(kind.title).font(.dot(17, bold: true))
                Text("\(count)").font(.dot(14)).foregroundStyle(dot.text2)
            }
            .foregroundStyle(dot.text)
            .padding(14)
            .frame(maxWidth: .infinity, minHeight: 112, alignment: .leading)
            .background(DotRaised(radius: 18))
            .contentShape(Rectangle())
        }
        .buttonStyle(DotPressStyle())
    }

    private func playlistRow(_ list: Playlist) -> some View {
        HStack(spacing: 12) {
            Group {
                if let first = list.songIDs.first {
                    CoverImage(id: first, radius: 10)
                } else {
                    Image(systemName: "music.note.list")
                        .font(.system(size: 20))
                        .foregroundStyle(dot.text2)
                        .frame(maxWidth: .infinity, maxHeight: .infinity)
                        .background(DotRecessed(radius: 10))
                }
            }
            .frame(width: 56, height: 56)
            VStack(alignment: .leading, spacing: 3) {
                Text(list.name).font(.dot(17, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                Text(list.songIDs.count == 1 ? "1 song" : "\(list.songIDs.count) songs")
                    .font(.dot(14)).foregroundStyle(dot.text2)
            }
            Spacer(minLength: 0)
            Image(systemName: "chevron.right").font(.system(size: 13, weight: .semibold)).foregroundStyle(dot.text2)
        }
        .frame(height: 68)
        .contentShape(Rectangle())
    }

    /// Switches for testing this build: the server fallback and the fps meter.
    private var tools: some View {
        VStack(alignment: .leading, spacing: 14) {
            DotSectionTitle(text: "Test tools")
            toggle("Server fallback", "If the phone can't get a link, ask YouTubeKit's server",
                   isOn: Binding(get: { engine.serverFallback }, set: { engine.setServerFallback($0) }))
            toggle("FPS meter", "Shows frames per second and the longest frame at the top",
                   isOn: Binding(get: { meter.isOn }, set: { meter.setOn($0) }))
            Text("Downloads use \(ByteCountFormatter.string(fromByteCount: downloads.usedBytes(), countStyle: .file))")
                .font(.dot(14))
                .foregroundStyle(dot.text2)
            Text(buildLabel).font(.dot(13)).foregroundStyle(dot.text2)
        }
        .padding(16)
        .background(DotRaised(radius: 20))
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

/// Liked, Downloads or History as a list, with Play and Shuffle.
struct SongListView: View {
    let kind: SongListKind
    @Environment(PlayerEngine.self) private var engine
    @Environment(LibraryStore.self) private var store
    @Environment(\.dot) private var dot

    var body: some View {
        let ids: [String] = {
            switch kind {
            case .liked: return store.library.liked.map(\.id)
            case .downloads: return store.library.downloads.map(\.id)
            case .history: return store.library.history.map(\.id)
            }
        }()
        SongListPage(title: kind.title, ids: ids, playlist: nil, emptyText: emptyText)
    }

    private var emptyText: String {
        switch kind {
        case .liked: return "Songs you like show up here."
        case .downloads: return "Download songs from their menu to play them offline."
        case .history: return "Songs you play show up here."
        }
    }
}

struct PlaylistView: View {
    let id: UUID
    @Environment(LibraryStore.self) private var store

    var body: some View {
        if let list = store.library.playlist(id) {
            SongListPage(title: list.name, ids: list.songIDs, playlist: id,
                         emptyText: "Add songs from their menu: Add to playlist.")
        } else {
            SongListPage(title: "Playlist", ids: [], playlist: nil, emptyText: "This playlist was deleted.")
        }
    }
}

/// The shared page for any list of songs.
struct SongListPage: View {
    let title: String
    let ids: [String]
    let playlist: UUID?
    let emptyText: String
    @Environment(PlayerEngine.self) private var engine
    @Environment(\.dot) private var dot

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 18) {
                DotHeader(title: title, showsBack: true)
                Text(ids.count == 1 ? "1 song" : "\(ids.count) songs")
                    .font(.dot(15)).foregroundStyle(dot.text2)
                if ids.isEmpty {
                    Text(emptyText).font(.dot(16)).foregroundStyle(dot.text2).padding(.vertical, 12)
                } else {
                    HStack(spacing: 12) {
                        DotPillButton(title: "Play", symbol: "play.fill") { engine.play(ids) }
                        DotPillButton(title: "Shuffle", symbol: "shuffle") { engine.play(ids.shuffled()) }
                    }
                    LazyVStack(spacing: 0) {
                        ForEach(Array(ids.enumerated()), id: \.offset) { index, id in
                            SongRow(id: id, playlist: playlist) { engine.play(ids, start: index) }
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
        .onAppear { engine.ensureTitles(ids) }
    }
}
