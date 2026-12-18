import SwiftUI
import UIKit
import ZYXCore

/// A song's cover from the image cache (downloaded copy first, then YouTube).
struct CoverImage: View {
    let id: String
    var radius: CGFloat = 8
    /// The full-screen player's cover: the list picture shows at once, then a sharper one takes its place.
    var large = false
    /// In the player: a new song's cover fades in over the one before instead of replacing it at once.
    var fades = false
    /// The picture and the song (and cover version) it belongs to: a reused row never shows the song before's
    /// cover, and a cover changed in Edit song never shows the old one.
    @State private var image: (key: String, picture: UIImage)?
    @State private var sharp: (key: String, picture: UIImage)?
    @Environment(LibraryStore.self) private var store
    @Environment(\.dot) private var dot

    /// The song plus how many times its cover was changed in Edit song: a new key loads the cover again.
    private var key: String { "\(id)#\(CoverVersions.shared.version(id))" }

    /// The sharp picture when asked for and ready, otherwise the list picture.
    private var picture: UIImage? {
        let key = self.key
        if large {
            if let sharp, sharp.key == key { return sharp.picture }
            if let ready = ImageCache.peek(large: id) { return ready }
        }
        if let image, image.key == key { return image.picture }
        return ImageCache.peek(song: id)
    }

    var body: some View {
        Rectangle()
            .fill(dot.dn)
            .overlay {
                // a cover already in memory shows in the first frame (no grey square while the cache is asked)
                if let picture {
                    Image(uiImage: picture).resizable().scaledToFill()
                        .id(fades ? key : "")
                        .transition(.opacity)
                }
            }
            .animation(fades ? .easeInOut(duration: 0.45) : nil, value: picture == nil ? "" : key)
            .clipShape(RoundedRectangle(cornerRadius: radius, style: .continuous))
            .task(id: key) {
                let key = self.key
                let art = store.song(id).thumb.flatMap(URL.init(string:))
                if let ready = ImageCache.peek(song: id) {
                    image = (key, ready)
                } else if let loaded = await ImageCache.shared.image(for: id, art: art) {
                    image = (key, loaded)
                }
                guard large else { return }
                if let ready = ImageCache.peek(large: id) {
                    sharp = (key, ready)
                } else if let loaded = await ImageCache.shared.largeImage(for: id, art: art) {
                    sharp = (key, loaded)
                }
            }
    }
}

/// How many times each song's cover was changed in Edit song while the app runs. Covers on screen read it, so
/// the mini player and the full player load the new cover at once (18/12: they kept showing none, or the old one).
@MainActor
@Observable
final class CoverVersions {
    static let shared = CoverVersions()
    private var counts: [String: Int] = [:]

    func version(_ id: String) -> Int { counts[id] ?? 0 }

    /// The cover on disk changed: drop it from memory and let every view showing it load it again.
    func changed(_ id: String) {
        ImageCache.forget(song: id)
        counts[id, default: 0] += 1
    }
}

/// A picture by address (album and artist tiles).
struct RemoteImage: View {
    let url: URL?
    var radius: CGFloat = 8
    @State private var image: UIImage?
    @Environment(\.dot) private var dot

    var body: some View {
        Rectangle()
            .fill(dot.dn)
            .overlay {
                if let image {
                    Image(uiImage: image).resizable().scaledToFill()
                }
            }
            .clipShape(RoundedRectangle(cornerRadius: radius, style: .continuous))
            .task(id: url) {
                guard let url else { return }
                image = await ImageCache.shared.image(url: url)
            }
    }
}

/// One song in a list: cover, title, a line under it, the red dot when it is playing, and the song menu.
struct SongRow: View {
    let id: String
    var playlist: UUID?
    let onTap: () -> Void
    @Environment(PlayerEngine.self) private var engine
    @Environment(LibraryStore.self) private var store
    @Environment(DownloadManager.self) private var downloads
    @Environment(\.dot) private var dot

    var body: some View {
        let song = store.song(id)
        HStack(spacing: 12) {
            Button(action: onTap) {
                HStack(spacing: 12) {
                    CoverImage(id: id, radius: 8)
                        .frame(width: 52, height: 52)
                    VStack(alignment: .leading, spacing: 3) {
                        Text(song.title ?? "Loading…")
                            .font(.dot(17, bold: true))
                            .foregroundStyle(dot.text)
                            .lineLimit(1)
                        Text(subtitle(song))
                            .font(.dot(14))
                            .foregroundStyle(dot.text2)
                            .lineLimit(1)
                    }
                    Spacer(minLength: 0)
                    if engine.current == id {
                        Circle().fill(dot.red).frame(width: 7, height: 7)
                            .accessibilityLabel("Playing")
                    }
                }
                .contentShape(Rectangle())
            }
            .buttonStyle(.plain)

            SongMenu(id: id, playlist: playlist) {
                Image(systemName: "ellipsis")
                    .font(.system(size: 16, weight: .semibold))
                    .foregroundStyle(dot.text2)
                    .frame(width: 36, height: 44)
                    .contentShape(Rectangle())
            }
        }
        .frame(height: 64)
    }

    private func subtitle(_ song: Song) -> String {
        if let progress = downloads.progress[id] { return "Downloading \(Int(progress * 100))%" }
        var parts: [String] = []
        if let artist = song.artist { parts.append(artist) }
        if let d = song.duration { parts.append(Core.clock(d)) }
        if song.isDownloaded { parts.append("Downloaded") }
        if song.isLiked { parts.append("Liked") }
        return parts.isEmpty ? "YouTube" : parts.joined(separator: " · ")
    }
}

/// The actions every song has: play next, queue, like, download, playlists.
struct SongMenu<Label: View>: View {
    let id: String
    var playlist: UUID?
    @ViewBuilder let label: () -> Label
    /// Set for tiles: a tap plays, a long press opens the menu.
    var primaryAction: (() -> Void)? = nil
    /// Set for search and album rows: its facts are saved to the Library before any action.
    var item: MusicItem? = nil
    @Environment(PlayerEngine.self) private var engine
    @Environment(LibraryStore.self) private var store
    @Environment(DownloadManager.self) private var downloads
    @State private var naming = false
    @State private var newName = ""

    private func prepare() {
        if let item { engine.remember([item]) }
    }

    @ViewBuilder private var items: some View {
        let song = store.song(id)
        Button { prepare(); engine.playNext(id) } label: { SwiftUI.Label("Play next", systemImage: "text.insert") }
        Button { prepare(); engine.addToQueue(id) } label: { SwiftUI.Label("Add to queue", systemImage: "text.append") }
        Button {
            prepare()
            store.update { $0.toggleLike(id) }
        } label: {
            SwiftUI.Label(song.isLiked ? "Remove from Liked" : "Like", systemImage: song.isLiked ? "heart.slash" : "heart")
        }
        if downloads.isDownloading(id) {
            Button(role: .destructive) { downloads.cancel(id) } label: { SwiftUI.Label("Stop download", systemImage: "xmark.circle") }
        } else if song.isDownloaded {
            Button(role: .destructive) { downloads.remove(id) } label: { SwiftUI.Label("Remove download", systemImage: "trash") }
        } else {
            Button { prepare(); downloads.download(id) } label: { SwiftUI.Label("Download", systemImage: "arrow.down.circle") }
        }
        Menu {
            Button { naming = true } label: { SwiftUI.Label("New playlist…", systemImage: "plus") }
            ForEach(store.library.playlists) { list in
                Button(list.name) { prepare(); store.update { $0.add(id, to: list.id) } }
                    .disabled(list.songIDs.contains(id))
            }
        } label: {
            SwiftUI.Label("Add to playlist", systemImage: "text.badge.plus")
        }
        if let playlist {
            Button(role: .destructive) {
                store.update { $0.remove(id, from: playlist) }
            } label: {
                SwiftUI.Label("Remove from this playlist", systemImage: "minus.circle")
            }
        }
    }

    var body: some View {
        Group {
            if let primaryAction {
                Menu { items } label: { label() } primaryAction: { primaryAction() }
            } else {
                Menu { items } label: { label() }
            }
        }
        .buttonStyle(.plain)
        .alert("New playlist", isPresented: $naming) {
            TextField("Name", text: $newName)
            Button("Cancel", role: .cancel) { newName = "" }
            Button("Create") {
                prepare()
                store.update { lib in
                    let list = lib.createPlaylist(named: newName)
                    lib.add(id, to: list)
                }
                newName = ""
            }
        }
    }
}

/// Page header with an optional back button, drawn in the pixel font.
struct DotHeader<Trailing: View>: View {
    let title: String
    var showsBack = false
    @ViewBuilder var trailing: () -> Trailing
    @Environment(\.dismiss) private var dismiss
    @Environment(\.dot) private var dot

    var body: some View {
        HStack(spacing: 12) {
            if showsBack {
                DotRoundButton(symbol: "chevron.left", label: "Back") { dismiss() }
            }
            Text(title)
                .font(.dot(34, bold: true))
                .foregroundStyle(dot.text)
                .lineLimit(1)
                .minimumScaleFactor(0.6)
            Spacer(minLength: 0)
            trailing()
        }
        .padding(.top, 8)
    }
}

extension DotHeader where Trailing == EmptyView {
    init(title: String, showsBack: Bool = false) {
        self.init(title: title, showsBack: showsBack) { EmptyView() }
    }
}

extension View {
    /// The top row of a tab (ZYX at the left, the avatar at the right when there is one): the same height and the
    /// same place on every tab, so the wordmark does not jump when the tab changes (14/12, Tyson: Library's sat
    /// 7 pt higher than Home's, its row being only as tall as its title).
    func tabHeaderRow() -> some View {
        frame(height: 52).padding(.top, 4)
    }
}

/// Space left at the bottom of every page so the last row can scroll above the dock and mini player.
let dockClearance: CGFloat = 170
