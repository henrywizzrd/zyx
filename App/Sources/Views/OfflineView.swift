import SwiftUI
import ZYXCore
import UniformTypeIdentifiers

/// Offline music's pages.
enum OfflineRoute: Hashable {
    case list(UUID)
    /// Your music: everything, with search, filters and an order.
    case all
    case mostPlayed
}

/// Offline music (17/12, Tyson): music imported from the Files app. The folder button in Library's search row
/// turns it on, and Library's playlists give way to it in place: offline playlists first, then loose songs with
/// their artist under the name, then the + card, in Library's layouts, search and A–Z. + opens the Add music popup:
/// Import music from Files or Create playlist. Hold a song and drag it: onto another song, the two become a new
/// playlist; onto a playlist, it moves in. The lifted card is held inside the screen on every side.
struct OfflineSection: View {
    let layout: LibraryView.Layout
    let alphabetical: Bool
    let query: String
    /// The part of the screen Library's page takes, in screen points (the dock floats over its bottom).
    let visible: CGRect
    /// On while a song is lifted, so Library stops scrolling under the finger.
    @Binding var dragging: Bool
    /// Set on the Your music page: every card, filtered, as cards. Left nil in Library, which shows the overview
    /// (Continue, Your music, Recently added, Most played) and, while searching, the matches in Library's layout.
    var full: OfflineFilter? = nil
    var sort: OfflineSort = .recent
    @Environment(PlayerEngine.self) private var engine
    @Environment(LibraryStore.self) private var library
    @Environment(AppModel.self) private var model
    @Environment(\.dot) private var dot
    @State private var adding = false
    /// What to do once the Add music popup has gone (a picker or a prompt can't open while it is leaving).
    @State private var afterSheet: AfterSheet?
    @State private var importing = false
    @State private var importNote: String?
    @State private var report: String?
    @State private var naming: UUID?
    @State private var nameText = ""
    @State private var songActions: String?
    // dragging
    @State private var frames = OfflineFrames()
    @GestureState private var live: Live?
    @State private var lifted: String?
    @State private var hover: String?
    @State private var event: NewTab.Event?
    @Environment(AccountStore.self) private var account
    @AppStorage("about.country") private var country = ""
    @AppStorage(NewSource.key) private var sourceRaw = NewSource.youtube.rawValue

    private enum AfterSheet { case importFiles, createList }

    /// The song being dragged: where the finger went down and where it is now, in screen points.
    private struct Live: Equatable {
        let key: String
        var start: CGPoint?
        var location: CGPoint?
    }

    private var store: OfflineStore { OfflineStore.shared }

    // The body is split in small pieces: one long chain of modifiers with closures in it kept the compiler
    // working for over 45 minutes on the build machine (17/12).
    var body: some View {
        withPrompts
            .sheet(isPresented: $adding, onDismiss: afterAddSheet) { addSheet }
            // The Files picker is a UIKit picker in its own sheet, on a view of its own. Build 119: SwiftUI's
            // fileImporter, on the same view as the Add music sheet, let you pick but Open did nothing (17/12).
            .background { pickerHost }
    }

    private var withOverlay: some View {
        grid
            .onGeometryChange(for: CGPoint.self) { $0.frame(in: .global).origin } action: { frames.origin = $0 }
            .overlay(alignment: .topLeading) { overlays }
            .onChange(of: live != nil) { _, on in liveChanged(on) }
            .onAppear {
                store.share(with: library)
                takeImportRequest()
            }
            .onChange(of: store.askImport) { _, _ in takeImportRequest() }
    }

    private var overlays: some View {
        ZStack(alignment: .topLeading) {
            floatingCard
            dropHint
            if let importNote { note(importNote) }
        }
        .allowsHitTesting(false)
    }

    private var withPrompts: some View {
        withOverlay
            .alert("Name the playlist", isPresented: namingShown) {
                TextField("Name", text: $nameText)
                Button("Cancel", role: .cancel) {}
                Button("Save", action: saveName)
            }
            .alert("Some files were not added", isPresented: reportShown) {
                Button("OK", role: .cancel) {}
            } message: {
                Text(report ?? "")
            }
            // a sheet from the bottom (mock board 30): the system popup floated off the song it was for (18/12)
            .sheet(isPresented: songActionsShown) {
                if let id = songActions, let song = store.song(id) {
                    OfflineSongSheet(song: song) { withAnimation(.easeOut(duration: 0.2)) { store.delete(id) } }
                        .zyx(model)
                        .presentationDetents([.height(400)])
                        .presentationCornerRadius(32)
                }
            }
    }

    private var pickerHost: some View {
        Color.clear.sheet(isPresented: $importing) {
            AudioFilePicker(done: pickerDone).ignoresSafeArea()
        }
    }

    private var namingShown: Binding<Bool> {
        Binding(get: { naming != nil }, set: { if !$0 { naming = nil } })
    }

    private var reportShown: Binding<Bool> {
        Binding(get: { report != nil }, set: { if !$0 { report = nil } })
    }

    private var songActionsShown: Binding<Bool> {
        Binding(get: { songActions != nil }, set: { if !$0 { songActions = nil } })
    }

    /// Home's Import music from Files: open the Files picker here, once.
    private func takeImportRequest() {
        guard store.askImport else { return }
        store.askImport = false
        Task {
            try? await Task.sleep(for: .milliseconds(400))
            importing = true
        }
    }

    private func liveChanged(_ on: Bool) {
        dragging = on
        if !on {
            lifted = nil
            hover = nil
        }
    }

    private func saveName() {
        if let naming { store.rename(naming, to: nameText) }
    }

    private func deleteChosenSong() {
        guard let id = songActions else { return }
        withAnimation(.easeOut(duration: 0.2)) { store.delete(id) }
    }

    private func pickerDone(_ urls: [URL]?) {
        importing = false
        if let urls {
            runImport(urls)
        } else {
            Log.add(.ui, "offline: file picker cancelled")
        }
    }

    // MARK: Cards

    private var listsShown: [OfflineStore.List] {
        var lists = store.lists.filter { query.isEmpty || $0.name.localizedCaseInsensitiveContains(query) }
        if alphabetical || (full != nil && sort == .az) {
            lists.sort { $0.name.localizedStandardCompare($1.name) == .orderedAscending }
        }
        return lists
    }

    private var songsShown: [OfflineStore.Song] {
        var songs = (full == .songs ? store.songs : store.loose).filter {
            query.isEmpty || $0.title.localizedCaseInsensitiveContains(query) || $0.artist.localizedCaseInsensitiveContains(query)
        }
        if full != nil {
            switch sort {
            case .recent: songs.sort { $0.added > $1.added }
            case .az: songs.sort { $0.title.localizedStandardCompare($1.title) == .orderedAscending }
            case .played:
                let stats = OfflineStats.shared
                songs.sort { stats.count($0.id) > stats.count($1.id) }
            }
        } else if alphabetical {
            songs.sort { $0.title.localizedStandardCompare($1.title) == .orderedAscending }
        }
        return songs
    }

    /// Cards in two columns (Your music) rather than Library's layout (search results).
    private var cards: Bool { full != nil || query.isEmpty }

    private var likedShown: Bool { query.isEmpty || "Liked Songs".localizedCaseInsensitiveContains(query) }

    /// "liked", "l:<playlist>", "s:<song>", then "add" or "more".
    private var keys: [String] {
        let lists = listsShown.map { "l:" + $0.id.uuidString }
        let songs = songsShown.map { "s:" + $0.id }
        switch full {
        case .all?: return (likedShown ? ["liked"] : []) + lists + songs
        case .playlists?: return (likedShown ? ["liked"] : []) + lists
        case .songs?: return songs
        case nil:
            guard query.isEmpty else { return lists + songs }
            // Library: six cards at most, two to a row (mock ProA2). Over six, the sixth is "N more"; under six, a +.
            let all = ["liked"] + lists + songs
            if all.count > 6 { return Array(all.prefix(5)) + ["more"] }
            return all.count < 6 ? all + ["add"] : all
        }
    }

    /// How many the "more" card stands for, and covers of songs behind it.
    private var moreCount: Int { 1 + store.lists.count + store.loose.count - 5 }
    private var moreCovers: [OfflineStore.Song] {
        let hidden = Array(store.loose.dropFirst(max(0, 4 - store.lists.count)).prefix(3))
        return hidden.isEmpty ? Array(store.songs.suffix(3)) : hidden
    }

    @ViewBuilder private var grid: some View {
        if full == nil, query.isEmpty {
            if store.songs.isEmpty {
                OfflineWelcome { importing = true }
            } else {
                overview
            }
        } else {
            listing
        }
    }

    /// Library with music (mock ProA2): the event line, Continue, Your music, Recently added, Most played.
    private var overview: some View {
        VStack(alignment: .leading, spacing: 16) {
            if let event { LibraryEventRow(event: event) }
            OfflineContinueCard()
            OfflineHeader(title: "Your music")
            cardGrid(keys)
            if store.lists.isEmpty {
                Text("Hold a song and drop it on another to make a playlist.")
                    .font(.dot(13)).foregroundStyle(dot.text2)
                    .multilineTextAlignment(.center)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 12).padding(.horizontal, 14)
                    .background(DotRecessed(radius: 18))
            }
            OfflineRecentRow { importing = true }
            OfflineMostPlayedPreview()
        }
        .task(id: "\(sourceRaw)-\(country)") {
            let source = NewSource(rawValue: sourceRaw) ?? .youtube
            let found = await LibraryEventRow.load(account: account, source: source, region: NewSource.region(country))
            withAnimation(.easeOut(duration: 0.2)) { event = found }
        }
    }

    private func cardGrid(_ shown: [String]) -> some View {
        LazyVGrid(columns: [GridItem(.flexible(), spacing: 10), GridItem(.flexible(), spacing: 10)], spacing: 10) {
            ForEach(shown, id: \.self) { cell($0) }
        }
    }

    @ViewBuilder private var listing: some View {
        let shown = keys
        if shown.isEmpty {
            Text(query.isEmpty ? "Nothing here yet." : "Nothing here matches \"\(query)\".")
                .font(.dot(16)).foregroundStyle(dot.text2).padding(.vertical, 12)
        }
        if cards {
            cardGrid(shown)
        } else {
            layoutGrid(shown)
        }
    }

    @ViewBuilder private func layoutGrid(_ shown: [String]) -> some View {
        switch layout {
        case .list:
            LazyVStack(spacing: 8) { ForEach(shown, id: \.self) { cell($0) } }
        case .columns:
            LazyVGrid(columns: [GridItem(.flexible(), spacing: 8), GridItem(.flexible(), spacing: 8)], spacing: 8) {
                ForEach(shown, id: \.self) { cell($0) }
            }
        case .covers2, .covers3:
            let cols = layout == .covers2 ? 2 : 3
            let gap: CGFloat = layout == .covers2 ? 10 : 8
            LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: gap, alignment: .top), count: cols), spacing: gap) {
                ForEach(shown, id: \.self) { cell($0) }
            }
        }
    }

    @ViewBuilder private func cell(_ key: String) -> some View {
        if key == "liked" {
            NavigationLink(value: OfflineRoute.list(OfflineStore.likedID)) {
                OfflineCard(title: "Liked Songs", sub: "Playlist · \(store.liked.count)", art: OfflineLikedArt())
            }
            .buttonStyle(DotPressStyle())
            .modifier(Measured(key: key, frames: frames))
            .overlay { if hover == key { dropRing } }
        } else if key == "more" {
            NavigationLink(value: OfflineRoute.all) { OfflineMoreCard(count: moreCount, covers: moreCovers) }
                .buttonStyle(DotPressStyle())
        } else if key == "add", cards {
            Button { adding = true } label: { OfflineAddCard() }
                .buttonStyle(DotPressStyle())
                .accessibilityLabel("Add music")
        } else if key == "add" {
            Button { adding = true } label: {
                LibraryTile(layout: layout, title: "Add music", sub: "Playlist or files", art:
                    RoundedRectangle(cornerRadius: 12, style: .continuous)
                        .strokeBorder(dot.text2.opacity(0.6), style: StrokeStyle(lineWidth: 1.5, dash: [5, 4]))
                        .overlay(Image(systemName: "plus").font(.system(size: small ? 22 : 30)).foregroundStyle(dot.text)))
            }
            .buttonStyle(DotPressStyle())
            .accessibilityLabel("Add music")
        } else if key.hasPrefix("l:"), let id = UUID(uuidString: String(key.dropFirst(2))), let list = store.list(id) {
            NavigationLink(value: OfflineRoute.list(id)) { listTile(list) }
                .buttonStyle(DotPressStyle())
                .contextMenu {
                    Button { nameText = list.name; naming = id } label: { Label("Rename", systemImage: "pencil") }
                    Button(role: .destructive) { withAnimation(.easeOut(duration: 0.2)) { store.deleteList(id) } } label: {
                        Label("Delete playlist", systemImage: "trash")
                    }
                }
                .modifier(Measured(key: key, frames: frames))
                .overlay { if hover == key { dropRing } }
        } else if key.hasPrefix("s:"), let song = store.song(String(key.dropFirst(2))) {
            songTile(song)
                .contentShape(Rectangle())
                .opacity(live?.key == key && moved ? 0.25 : 1)
                .scaleEffect(lifted == key && !moved ? 1.04 : 1)
                .animation(.easeOut(duration: 0.15), value: lifted == key)
                .onTapGesture { play(song.id) }
                .gesture(dragGesture(key))
                .modifier(Measured(key: key, frames: frames))
                .overlay { if hover == key { dropRing } }
                .accessibilityAddTraits(.isButton)
                .accessibilityAction(named: "Edit song") { SongEdits.shared.startEditing(song.id) }
                .accessibilityAction(named: "Delete from this iPhone") { songActions = song.id }
        }
    }

    private var small: Bool { !cards && (layout == .list || layout == .columns) }

    @ViewBuilder private func songTile(_ song: OfflineStore.Song) -> some View {
        if cards {
            OfflineCard(title: song.title, sub: song.artist, art: OfflineCover(song: song))
        } else {
            LibraryTile(layout: layout, title: song.title, sub: song.artist, art: OfflineCover(song: song))
        }
    }

    @ViewBuilder private func listTile(_ list: OfflineStore.List) -> some View {
        if cards {
            OfflineCard(title: list.name, sub: "Playlist · \(list.songIDs.count)", art: OfflineListCover(list: list))
        } else {
            LibraryTile(layout: layout, title: list.name, sub: list.songIDs.count == 1 ? "1 song" : "\(list.songIDs.count) songs",
                        art: OfflineListCover(list: list))
        }
    }

    private var dropRing: some View {
        RoundedRectangle(cornerRadius: small ? 16 : 20, style: .continuous)
            .stroke(dot.text, lineWidth: 3)
            .padding(-3)
            .allowsHitTesting(false)
    }

    private func play(_ id: String) {
        let ids = songsShown.map(\.id)
        engine.play(ids, start: ids.firstIndex(of: id) ?? 0)
    }

    // MARK: Dragging

    /// The finger moved far enough for this to be a drag, not a long press.
    private var moved: Bool {
        guard let start = live?.start, let now = live?.location else { return false }
        return hypot(now.x - start.x, now.y - start.y) > 8
    }

    private func dragGesture(_ key: String) -> some Gesture {
        LongPressGesture(minimumDuration: 0.35)
            .sequenced(before: DragGesture(minimumDistance: 0, coordinateSpace: .global))
            .updating($live) { value, state, _ in
                guard case .second(true, let drag) = value else { return }
                if state == nil { state = Live(key: key) }
                if let drag {
                    if state?.start == nil { state?.start = drag.startLocation }
                    state?.location = drag.location
                }
            }
            .onChanged { value in
                guard case .second(true, let drag) = value else { return }
                if lifted != key {
                    lifted = key
                    UIImpactFeedbackGenerator(style: .medium).impactOccurred()
                }
                if let drag { findTarget(at: drag.location, dragging: key) }
            }
            .onEnded { value in
                guard case .second(true, let drag) = value else { return }
                finish(key, drag: drag)
            }
    }

    /// The card under the finger that the song can be dropped on (another song or a playlist).
    private func findTarget(at point: CGPoint, dragging key: String) {
        // only cards on the page now (a song moved into a playlist keeps its last place in the list of frames)
        let onPage = Set(keys)
        let found = frames.byKey.first {
            $0.key != key && $0.key != "add" && $0.key != "more" && onPage.contains($0.key) && $0.value.contains(point)
        }?.key
        guard found != hover else { return }
        if found != nil { UISelectionFeedbackGenerator().selectionChanged() }
        withAnimation(.easeOut(duration: 0.12)) { hover = found }
    }

    private func finish(_ key: String, drag: DragGesture.Value?) {
        let songID = String(key.dropFirst(2))
        let distance = drag.map { hypot($0.translation.width, $0.translation.height) } ?? 0
        let target = hover
        if distance <= 8 {
            // held without moving: the song's actions
            songActions = songID
        } else if target == "liked" {
            withAnimation(.spring(duration: 0.3, bounce: 0.1)) { store.like(songID) }
            UINotificationFeedbackGenerator().notificationOccurred(.success)
        } else if let target, target.hasPrefix("s:") {
            let other = String(target.dropFirst(2))
            withAnimation(.spring(duration: 0.3, bounce: 0.1)) {
                naming = store.createList(named: "New playlist", songIDs: [other, songID])
            }
            nameText = "New playlist"
            UINotificationFeedbackGenerator().notificationOccurred(.success)
        } else if let target, target.hasPrefix("l:"), let listID = UUID(uuidString: String(target.dropFirst(2))) {
            withAnimation(.spring(duration: 0.3, bounce: 0.1)) { store.move(songID, into: listID) }
            UINotificationFeedbackGenerator().notificationOccurred(.success)
        }
        lifted = nil
        hover = nil
    }

    /// The lifted card follows the finger, held inside the screen on every side.
    @ViewBuilder private var floatingCard: some View {
        if let live, moved, let start = live.start, let now = live.location,
           let frame = frames.byKey[live.key], let song = store.song(String(live.key.dropFirst(2))) {
            // held inside the part of the screen the page shows, then turned into this section's own points
            let x = min(max(visible.minX, frame.minX + now.x - start.x), max(visible.minX, visible.maxX - frame.width))
            // the dock and mini player sit over the bottom of the page: the card stays above them
            let bottom = visible.maxY - (dockClearance - 20)
            let y = min(max(visible.minY, frame.minY + now.y - start.y), max(visible.minY, bottom - frame.height))
            songTile(song)
                .frame(width: frame.width, height: frame.height)
                .scaleEffect(1.05)
                .shadow(color: .black.opacity(0.25), radius: 20, x: 0, y: 14)
                .position(x: x - frames.origin.x + frame.width / 2, y: y - frames.origin.y + frame.height / 2)
        }
    }

    @ViewBuilder private var dropHint: some View {
        if live != nil, moved {
            let text: String = {
                guard let hover else { return "Drop on a song or a playlist" }
                if hover == "liked" { return "Drop into Liked Songs" }
                if hover.hasPrefix("s:") { return "Drop to make a playlist" }
                let name = UUID(uuidString: String(hover.dropFirst(2))).flatMap { store.list($0)?.name } ?? "the playlist"
                return "Drop into \(name)"
            }()
            note(text)
        }
    }

    /// A line in a dark capsule near the bottom of the screen, above the dock.
    private func note(_ text: String) -> some View {
        Text(text)
            .font(.dot(16, bold: true)).foregroundStyle(dot.bg).lineLimit(1)
            .padding(.horizontal, 18).padding(.vertical, 10)
            .background(Capsule().fill(dot.text))
            .fixedSize()
            .position(x: visible.midX - frames.origin.x, y: visible.maxY - dockClearance + 40 - frames.origin.y)
            .transition(.opacity)
    }

    // MARK: Adding

    private var addSheet: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text("Add music").font(.dot(24, bold: true)).foregroundStyle(dot.text).padding(.top, 26).padding(.horizontal, 4)
            option("doc.badge.plus", "Import music from Files", "MP3, M4A, WAV or FLAC. Pick as many as you like") {
                afterSheet = .importFiles
                adding = false
            }
            option("text.badge.plus", "Create playlist", "An empty playlist to drag songs into") {
                afterSheet = .createList
                adding = false
            }
            Button { adding = false } label: {
                Text("Cancel").font(.dot(18, bold: true)).foregroundStyle(dot.text)
                    .frame(maxWidth: .infinity, minHeight: 52).background(DotRecessed(radius: 26))
            }
            .buttonStyle(DotPressStyle())
        }
        .padding(.horizontal, 16)
        .padding(.bottom, 12)
        .frame(maxHeight: .infinity, alignment: .top)
        .presentationDetents([.height(360)])
        .presentationCornerRadius(34)
        .presentationDragIndicator(.visible)
        .presentationBackground(dot.bg)
    }

    private func option(_ symbol: String, _ title: String, _ line: String, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            HStack(spacing: 14) {
                Image(systemName: symbol).font(.system(size: 22, weight: .semibold)).foregroundStyle(dot.text)
                    .frame(width: 52, height: 52).background(DotRecessed(radius: 16))
                VStack(alignment: .leading, spacing: 2) {
                    Text(title).font(.dot(19, bold: true)).foregroundStyle(dot.text)
                    Text(line).font(.dot(15)).foregroundStyle(dot.text2).multilineTextAlignment(.leading)
                }
                Spacer(minLength: 0)
            }
            .padding(14)
            .background(DotRaised(radius: 22))
            .contentShape(Rectangle())
        }
        .buttonStyle(DotPressStyle())
    }

    private func afterAddSheet() {
        defer { afterSheet = nil }
        switch afterSheet {
        case .importFiles:
            importing = true
        case .createList:
            withAnimation(.spring(duration: 0.3, bounce: 0.1)) { naming = store.createList(named: "New playlist") }
            nameText = "New playlist"
        case nil:
            break
        }
    }

    private func runImport(_ urls: [URL]) {
        Log.add(.ui, "offline: file picker gave \(urls.count) files")
        guard !urls.isEmpty else { return }
        withAnimation { importNote = urls.count == 1 ? "Adding 1 song…" : "Adding \(urls.count) songs…" }
        Task {
            let result = await store.importFiles(urls, into: library)
            withAnimation { importNote = nil }
            if !result.failed.isEmpty {
                report = result.failed.map { "\($0.name): \($0.reason)" }.joined(separator: "\n")
            }
        }
    }
}

/// Where each card is on the Offline music page, kept out of SwiftUI's sight: storing it in state would redraw the
/// page on every scroll step.
final class OfflineFrames {
    var byKey: [String: CGRect] = [:]
    /// Where the offline section starts on the screen.
    var origin: CGPoint = .zero
}

/// Reports a card's place in the page to the drag, without redrawing the page.
private struct Measured: ViewModifier {
    let key: String
    let frames: OfflineFrames

    func body(content: Content) -> some View {
        content.onGeometryChange(for: CGRect.self) { $0.frame(in: .global) } action: { rect in
            frames.byKey[key] = rect
        }
    }
}

/// A song's cover from its file, or a note when the file had none.
struct OfflineCover: View {
    let song: OfflineStore.Song
    @Environment(\.dot) private var dot

    var body: some View {
        if song.hasCover {
            CoverImage(id: song.id, radius: 0)
        } else {
            Rectangle().fill(dot.dn)
                .overlay(Image(systemName: "music.note").font(.system(size: 24, weight: .semibold)).foregroundStyle(dot.text2))
        }
    }
}

/// A playlist's cover: its first four songs, or the first one when it has fewer.
struct OfflineListCover: View {
    let list: OfflineStore.List
    @Environment(\.dot) private var dot

    var body: some View {
        let songs = list.songIDs.compactMap { OfflineStore.shared.song($0) }
        if songs.count >= 4 {
            GeometryReader { g in
                let side = (g.size.width - 2) / 2
                VStack(spacing: 2) {
                    HStack(spacing: 2) {
                        OfflineCover(song: songs[0]).frame(width: side, height: side).clipped()
                        OfflineCover(song: songs[1]).frame(width: side, height: side).clipped()
                    }
                    HStack(spacing: 2) {
                        OfflineCover(song: songs[2]).frame(width: side, height: side).clipped()
                        OfflineCover(song: songs[3]).frame(width: side, height: side).clipped()
                    }
                }
            }
        } else if let first = songs.first {
            OfflineCover(song: first)
        } else {
            Rectangle().fill(dot.dn)
                .overlay(Image(systemName: "music.note.list").font(.system(size: 22, weight: .semibold)).foregroundStyle(dot.text2))
        }
    }
}

/// How a playlist page shows its cover (Theme › Playlist cover, 18/12, Tyson): across the whole top, fading into
/// the page, or as a rounded square in the middle.
enum PlaylistCover: String {
    case full, square
    static let key = "playlist.cover"
}

/// One offline playlist (mock board P-A, 18/12): the cover at the top, the name, how many songs and how long, one big
/// Play with Shuffle and Add beside it, then the songs numbered with their length. Hold a song to take it out or
/// to delete it from the phone.
struct OfflineListView: View {
    let id: UUID
    @Environment(PlayerEngine.self) private var engine
    @Environment(AppModel.self) private var model
    @Environment(\.dot) private var dot
    @Environment(\.dismiss) private var dismiss
    @AppStorage(PlaylistCover.key) private var coverStyle = PlaylistCover.full.rawValue
    @State private var renaming = false
    @State private var newName = ""
    @State private var deleting = false
    @State private var adding = false

    private var store: OfflineStore { OfflineStore.shared }
    private var square: Bool { coverStyle == PlaylistCover.square.rawValue }
    /// Offline music's Liked Songs, shown as a playlist page.
    private var isLiked: Bool { id == OfflineStore.likedID }

    var body: some View {
        let list = store.list(id)
        let songs = (list?.songIDs ?? []).compactMap { store.song($0) }
        ScrollView {
            VStack(alignment: .leading, spacing: 0) {
                top(list: list, songs: songs)
                VStack(alignment: .leading, spacing: 16) {
                    titleBlock(list: list, songs: songs)
                    actions(songs)
                    LazyVStack(spacing: 4) {
                        ForEach(Array(songs.enumerated()), id: \.element.id) { index, song in
                            row(song, number: index + 1) { engine.play(songs.map(\.id), start: index) }
                        }
                    }
                    hint(empty: songs.isEmpty, gone: list == nil)
                }
                .padding(.horizontal, 18)
            }
            .padding(.bottom, dockClearance)
        }
        .scrollIndicators(.hidden)
        .ignoresSafeArea(edges: square ? [] : .top)
        .dockCollapsesOnScroll()
        .themePage()
        .toolbar(.hidden, for: .navigationBar)
        .overlay(alignment: .top) { buttons(list: list) }
        .alert("Rename playlist", isPresented: $renaming) {
            TextField("Name", text: $newName)
            Button("Cancel", role: .cancel) {}
            Button("Save") { store.rename(id, to: newName) }
        }
        .confirmationDialog("Delete \(list?.name ?? "playlist")?", isPresented: $deleting, titleVisibility: .visible) {
            Button("Delete playlist", role: .destructive) {
                dismiss()
                store.deleteList(id)
            }
        } message: {
            Text("Its songs go back onto the Offline music page.")
        }
        .sheet(isPresented: $adding) {
            OfflineAddSongs(listID: id).zyx(model).presentationDetents([.medium, .large])
        }
    }

    // MARK: Top

    /// The first song with a cover gives the playlist its picture; the four first songs when none has one.
    @ViewBuilder private func picture(_ songs: [OfflineStore.Song], list: OfflineStore.List?) -> some View {
        if isLiked {
            OfflineLikedArt(size: square ? 64 : 90)
        } else if let first = songs.first(where: \.hasCover) {
            CoverImage(id: first.id, radius: 0, large: true)
        } else if let list {
            OfflineListCover(list: list)
        } else {
            Rectangle().fill(dot.dn)
        }
    }

    @ViewBuilder private func top(list: OfflineStore.List?, songs: [OfflineStore.Song]) -> some View {
        if square {
            picture(songs, list: list)
                .frame(width: 200, height: 200)
                .clipShape(RoundedRectangle(cornerRadius: 30, style: .continuous))
                .shadow(color: .black.opacity(0.2), radius: 16, y: 10)
                .frame(maxWidth: .infinity)
                .padding(.top, 64)
                .padding(.bottom, 18)
        } else {
            GeometryReader { g in
                picture(songs, list: list)
                    .frame(width: g.size.width, height: g.size.height)
                    .clipped()
                    .overlay(alignment: .bottom) {
                        LinearGradient(colors: [dot.bg.opacity(0), dot.bg], startPoint: .top, endPoint: .bottom)
                            .frame(height: g.size.height * 0.45)
                    }
            }
            .frame(height: 340)
            .padding(.bottom, -40)
        }
    }

    /// Back and More float over the cover.
    private func buttons(list: OfflineStore.List?) -> some View {
        HStack {
            DotRoundButton(symbol: "chevron.left", label: "Back") { dismiss() }
            Spacer()
            if list != nil, !isLiked {
                Menu {
                    Button { newName = list?.name ?? ""; renaming = true } label: { Label("Rename", systemImage: "pencil") }
                    Button(role: .destructive) { deleting = true } label: { Label("Delete playlist", systemImage: "trash") }
                } label: {
                    Image(systemName: "ellipsis").font(.system(size: 18, weight: .bold)).foregroundStyle(dot.text)
                        .frame(width: 46, height: 46).background(DotRaised(radius: 23))
                }
                .accessibilityLabel("More")
            }
        }
        .padding(.horizontal, 18)
        .padding(.top, 6)
    }

    private func titleBlock(list: OfflineStore.List?, songs: [OfflineStore.Song]) -> some View {
        let seconds = songs.compactMap(\.duration).reduce(0, +)
        let minutes = Int((seconds / 60).rounded())
        let count = songs.count == 1 ? "1 song" : "\(songs.count) songs"
        return VStack(alignment: square ? .center : .leading, spacing: 4) {
            Text(isLiked ? "Offline music" : "Offline playlist").font(.dot(13, bold: true)).foregroundStyle(dot.text2)
            Text(list?.name ?? "Playlist").font(.dot(42, bold: true)).foregroundStyle(dot.text)
                .lineLimit(2).minimumScaleFactor(0.6)
                .multilineTextAlignment(square ? .center : .leading)
            Text(seconds > 0 ? "\(count) · \(max(1, minutes)) min · on this iPhone" : "\(count) · on this iPhone")
                .font(.dot(15)).foregroundStyle(dot.text2)
        }
        .frame(maxWidth: .infinity, alignment: square ? .center : .leading)
    }

    private func actions(_ songs: [OfflineStore.Song]) -> some View {
        HStack(spacing: 10) {
            Button { engine.play(songs.map(\.id)) } label: {
                HStack(spacing: 8) {
                    Image(systemName: "play.fill").font(.system(size: 16))
                    Text("Play").font(.dot(18, bold: true))
                }
                .foregroundStyle(dot.bg)
                .frame(maxWidth: .infinity).frame(height: 54)
                .background(Capsule().fill(dot.text))
            }
            .disabled(songs.isEmpty)
            .opacity(songs.isEmpty ? 0.4 : 1)
            round("shuffle", "Shuffle") { engine.play(songs.map(\.id).shuffled()) }
                .disabled(songs.isEmpty)
            round("plus", "Add songs") { adding = true }
        }
        .buttonStyle(DotPressStyle())
    }

    private func round(_ symbol: String, _ label: String, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Image(systemName: symbol).font(.system(size: 18, weight: .semibold)).foregroundStyle(dot.text)
                .frame(width: 54, height: 54).background(DotRaised(radius: 27))
        }
        .accessibilityLabel(label)
    }

    @ViewBuilder private func hint(empty: Bool, gone: Bool) -> some View {
        if gone {
            Text("This playlist was deleted.").font(.dot(16)).foregroundStyle(dot.text2)
        } else {
            Button { adding = true } label: {
                HStack(spacing: 10) {
                    Image(systemName: "plus").font(.system(size: 15, weight: .bold))
                    Text(isLiked
                         ? (empty ? "No liked songs yet. Tap to add some, or tap the heart in the player"
                                  : "Tap to add songs, or tap the heart in the player")
                         : (empty ? "No songs yet. Tap to add some, or drag songs here on the Offline music page"
                                  : "Tap to add songs, or drag them here on the Offline music page"))
                        .font(.dot(14)).multilineTextAlignment(.leading)
                    Spacer(minLength: 0)
                }
                .foregroundStyle(dot.text2)
                .padding(14)
                .background(RoundedRectangle(cornerRadius: 18, style: .continuous)
                    .strokeBorder(dot.text2.opacity(0.6), style: StrokeStyle(lineWidth: 1.5, dash: [5, 4])))
                .contentShape(Rectangle())
            }
            .buttonStyle(DotPressStyle())
            .padding(.top, 6)
        }
    }

    // MARK: Songs

    private func row(_ song: OfflineStore.Song, number: Int, play: @escaping () -> Void) -> some View {
        let playing = engine.current == song.id
        return Button(action: play) {
            HStack(spacing: 12) {
                Text("\(number)").font(.dot(15, bold: true)).foregroundStyle(dot.text2).frame(width: 24)
                OfflineCover(song: song).frame(width: 50, height: 50)
                    .clipShape(RoundedRectangle(cornerRadius: 10, style: .continuous))
                VStack(alignment: .leading, spacing: 2) {
                    Text(song.title).font(.dot(17, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                    Text(song.artist).font(.dot(14)).foregroundStyle(dot.text2).lineLimit(1)
                }
                Spacer(minLength: 0)
                if playing {
                    Image(systemName: "chart.bar.fill").font(.system(size: 15)).foregroundStyle(dot.red)
                        .symbolEffect(.variableColor.iterative, isActive: engine.isPlaying)
                } else if let d = song.duration {
                    Text(Core.clock(d)).font(.dot(14)).foregroundStyle(dot.text2).monospacedDigit()
                }
            }
            .padding(.vertical, 6)
            .padding(.leading, 4)
            .padding(.trailing, 10)
            .background { if playing { DotRaised(radius: 16) } }
            .contentShape(Rectangle())
        }
        .buttonStyle(DotPressStyle())
        .contextMenu {
            Button { SongEdits.shared.startEditing(song.id) } label: { Label("Edit song", systemImage: "pencil") }
            Button { withAnimation { store.takeOut(song.id, from: id) } } label: {
                Label(isLiked ? "Remove from Liked Songs" : "Take out of playlist",
                      systemImage: isLiked ? "heart.slash" : "arrow.up.right.square")
            }
            Button(role: .destructive) { withAnimation { store.delete(song.id) } } label: {
                Label("Delete from ZYX", systemImage: "trash")
            }
        }
    }
}

/// The + on a playlist page: the offline songs not in it yet; tap one to add it.
struct OfflineAddSongs: View {
    let listID: UUID
    @Environment(\.dot) private var dot
    @Environment(\.dismiss) private var dismiss

    var body: some View {
        let store = OfflineStore.shared
        let inList = Set(store.list(listID)?.songIDs ?? [])
        let songs = store.songs.filter { !inList.contains($0.id) }
        VStack(alignment: .leading, spacing: 12) {
            HStack {
                Text("Add songs").font(.dot(22, bold: true)).foregroundStyle(dot.text)
                Spacer()
                Button("Done") { dismiss() }.font(.dot(16, bold: true)).foregroundStyle(dot.text)
            }
            if songs.isEmpty {
                Text("Every song in Offline music is already here. Import more from Files on the Offline music page.")
                    .font(.dot(15)).foregroundStyle(dot.text2)
                Spacer()
            } else {
                ScrollView {
                    LazyVStack(spacing: 6) {
                        ForEach(songs) { song in
                            Button {
                                withAnimation { store.move(song.id, into: listID) }
                                UISelectionFeedbackGenerator().selectionChanged()
                            } label: {
                                HStack(spacing: 12) {
                                    OfflineCover(song: song).frame(width: 46, height: 46)
                                        .clipShape(RoundedRectangle(cornerRadius: 10, style: .continuous))
                                    VStack(alignment: .leading, spacing: 2) {
                                        Text(song.title).font(.dot(16, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                                        Text(song.artist).font(.dot(13)).foregroundStyle(dot.text2).lineLimit(1)
                                    }
                                    Spacer(minLength: 0)
                                    Image(systemName: "plus.circle.fill").font(.system(size: 24)).foregroundStyle(dot.text)
                                }
                                .padding(8)
                                .background(DotRecessed(radius: 16))
                            }
                            .buttonStyle(DotPressStyle())
                        }
                    }
                }
            }
        }
        .padding(20)
        .background(dot.bg.ignoresSafeArea())
    }
}

/// The Files app's picker for audio, several at a time. Each picked file comes back as a copy the app may read
/// (asCopy), so no access has to be asked for; nil when cancelled.
struct AudioFilePicker: UIViewControllerRepresentable {
    let done: ([URL]?) -> Void

    func makeUIViewController(context: Context) -> UIDocumentPickerViewController {
        let picker = UIDocumentPickerViewController(forOpeningContentTypes: [.audio], asCopy: true)
        picker.allowsMultipleSelection = true
        picker.delegate = context.coordinator
        return picker
    }

    func updateUIViewController(_ controller: UIDocumentPickerViewController, context: Context) {}

    func makeCoordinator() -> Coordinator { Coordinator(done: done) }

    final class Coordinator: NSObject, UIDocumentPickerDelegate {
        let done: ([URL]?) -> Void
        init(done: @escaping ([URL]?) -> Void) { self.done = done }

        func documentPicker(_ controller: UIDocumentPickerViewController, didPickDocumentsAt urls: [URL]) { done(urls) }
        func documentPickerWasCancelled(_ controller: UIDocumentPickerViewController) { done(nil) }
    }
}

/// What a held song can do (mock board 30): its cover and name, then Edit song and Delete from this iPhone.
struct OfflineSongSheet: View {
    let song: OfflineStore.Song
    let delete: () -> Void
    @Environment(\.dot) private var dot
    @Environment(\.dismiss) private var dismiss

    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack(spacing: 12) {
                OfflineCover(song: song).frame(width: 56, height: 56)
                    .clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))
                VStack(alignment: .leading, spacing: 2) {
                    Text(song.title).font(.dot(19, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                    Text(song.artist).font(.dot(14)).foregroundStyle(dot.text2).lineLimit(1)
                }
                Spacer(minLength: 0)
            }
            .padding(.bottom, 4)
            row("pencil", "Edit song", "Cover, name, artist, lyrics", tint: dot.text) {
                dismiss()
                SongEdits.shared.startEditing(song.id)
            }
            let liked = OfflineStore.shared.isLiked(song.id)
            row(liked ? "heart.slash" : "heart", liked ? "Remove from Liked Songs" : "Add to Liked Songs",
                "Offline music's own Liked Songs", tint: dot.text) {
                OfflineStore.shared.toggleLike(song.id)
                dismiss()
            }
            row("trash", "Delete from ZYX", "The file in the Files app stays", tint: dot.red) {
                dismiss()
                delete()
            }
            Text("Tip: drag a song onto another song or a playlist to group them.")
                .font(.dot(13)).foregroundStyle(dot.text2).padding(.horizontal, 4)
        }
        .padding(.horizontal, 20)
        .padding(.top, 24)
        .frame(maxHeight: .infinity, alignment: .top)
        .background(dot.bg.ignoresSafeArea())
    }

    private func row(_ symbol: String, _ title: String, _ sub: String, tint: Color, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            HStack(spacing: 14) {
                Image(systemName: symbol).font(.system(size: 17, weight: .semibold)).foregroundStyle(tint)
                    .frame(width: 42, height: 42).background(DotRecessed(radius: 21))
                VStack(alignment: .leading, spacing: 2) {
                    Text(title).font(.dot(18, bold: true)).foregroundStyle(tint)
                    Text(sub).font(.dot(13)).foregroundStyle(dot.text2)
                }
                Spacer(minLength: 0)
            }
            .padding(12)
            .background(DotRaised(radius: 20))
            .contentShape(Rectangle())
        }
        .buttonStyle(DotPressStyle())
    }
}
