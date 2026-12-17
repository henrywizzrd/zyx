import SwiftUI
import UniformTypeIdentifiers

/// Offline music's pages.
enum OfflineRoute: Hashable {
    case home
    case list(UUID)
}

/// Offline music (17/12, Tyson): music imported from the Files app, opened from the folder button in Library.
/// Laid out as Library's playlists (the same four layouts and A–Z), playlists first, then loose songs with their
/// artist under the name, then the + card. + opens the Add music popup: Import music from Files or Create playlist.
/// Hold a song and drag it: onto another song, the two become a new playlist; onto a playlist, it moves in. The
/// lifted card is held inside the screen, so it can never be dragged out of it.
struct OfflineView: View {
    @Environment(PlayerEngine.self) private var engine
    @Environment(LibraryStore.self) private var library
    @Environment(\.dot) private var dot
    @AppStorage("offline.layout") private var layoutRaw = LibraryView.Layout.covers2.rawValue
    @AppStorage("offline.az") private var alphabetical = false
    @State private var query = ""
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
    @State private var area: CGSize = .zero

    private enum AfterSheet { case importFiles, createList }

    /// The song being dragged: where the finger went down and where it is now, in the page's space.
    private struct Live: Equatable {
        let key: String
        var start: CGPoint?
        var location: CGPoint?
    }

    private var store: OfflineStore { OfflineStore.shared }
    private var layout: LibraryView.Layout { LibraryView.Layout(rawValue: layoutRaw) ?? .covers2 }

    var body: some View {
        ZStack(alignment: .topLeading) {
            ScrollView {
                VStack(alignment: .leading, spacing: 16) {
                    DotHeader(title: "Offline music", showsBack: true) {
                        DotRoundButton(symbol: "plus", label: "Add music") { adding = true }
                    }
                    Text("Music you add from Files. It stays on this iPhone.")
                        .font(.dot(16)).foregroundStyle(dot.text2)
                    controls
                    grid
                }
                .padding(.horizontal, 18)
                .padding(.bottom, dockClearance)
            }
            .scrollIndicators(.hidden)
            .scrollDisabled(live != nil)
            .dockCollapsesOnScroll()

            floatingCard
            dropHint
            if let importNote { note(importNote) }
        }
        .coordinateSpace(name: "offline")
        .onGeometryChange(for: CGSize.self) { $0.size } action: { area = $0 }
        .onChange(of: live?.key) { _, key in
            if key == nil { lifted = nil; hover = nil }
        }
        .themePage()
        .toolbar(.hidden, for: .navigationBar)
        .onAppear { store.share(with: library) }
        .sheet(isPresented: $adding, onDismiss: afterAddSheet) { addSheet }
        .fileImporter(isPresented: $importing, allowedContentTypes: [.audio], allowsMultipleSelection: true) { result in
            switch result {
            case .success(let urls): runImport(urls)
            case .failure(let error): report = error.localizedDescription
            }
        }
        .alert("Name the playlist", isPresented: Binding(get: { naming != nil }, set: { if !$0 { naming = nil } })) {
            TextField("Name", text: $nameText)
            Button("Cancel", role: .cancel) {}
            Button("Save") { if let naming { store.rename(naming, to: nameText) } }
        }
        .alert("Some files were not added", isPresented: Binding(get: { report != nil }, set: { if !$0 { report = nil } })) {
            Button("OK", role: .cancel) {}
        } message: {
            Text(report ?? "")
        }
        .confirmationDialog(store.song(songActions ?? "")?.title ?? "Song",
                            isPresented: Binding(get: { songActions != nil }, set: { if !$0 { songActions = nil } }),
                            titleVisibility: .visible) {
            Button("Delete from this iPhone", role: .destructive) {
                if let id = songActions { withAnimation(.easeOut(duration: 0.2)) { store.delete(id) } }
            }
        } message: {
            Text("Drag the song onto another song or a playlist to group them.")
        }
    }

    // MARK: Search, order, layout

    private var controls: some View {
        HStack(spacing: 8) {
            HStack(spacing: 8) {
                Image(systemName: "magnifyingglass").foregroundStyle(dot.text2)
                TextField("Search offline music", text: $query).font(.dot(17)).foregroundStyle(dot.text)
            }
            .padding(.horizontal, 14)
            .frame(height: 46)
            .background(DotRecessed(radius: 23))
            Button { withAnimation(.easeOut(duration: 0.2)) { alphabetical.toggle() } } label: {
                Group {
                    if alphabetical {
                        Text("A–Z").font(.system(size: 13, weight: .heavy))
                    } else {
                        Image(systemName: "line.3.horizontal").font(.system(size: 19, weight: .semibold))
                    }
                }
                .foregroundStyle(dot.text)
                .frame(width: 46, height: 46)
                .background(DotRaised(radius: 23))
            }
            .buttonStyle(DotPressStyle())
            .accessibilityLabel(alphabetical ? "Order: A to Z" : "Order: as added")
            Button {
                UISelectionFeedbackGenerator().selectionChanged()
                withAnimation(.easeOut(duration: 0.18)) { layoutRaw = layout.next.rawValue }
            } label: {
                Image(systemName: layout.symbol).font(.system(size: 19, weight: .semibold)).foregroundStyle(dot.text)
                    .frame(width: 46, height: 46).background(DotRaised(radius: 23))
            }
            .buttonStyle(DotPressStyle())
            .accessibilityLabel("Layout: \(layout.label)")
        }
    }

    // MARK: Cards

    private var listsShown: [OfflineStore.List] {
        var lists = store.lists.filter { query.isEmpty || $0.name.localizedCaseInsensitiveContains(query) }
        if alphabetical { lists.sort { $0.name.localizedStandardCompare($1.name) == .orderedAscending } }
        return lists
    }

    private var songsShown: [OfflineStore.Song] {
        var songs = store.loose.filter {
            query.isEmpty || $0.title.localizedCaseInsensitiveContains(query) || $0.artist.localizedCaseInsensitiveContains(query)
        }
        if alphabetical { songs.sort { $0.title.localizedStandardCompare($1.title) == .orderedAscending } }
        return songs
    }

    /// "l:<playlist>", "s:<song>", then "add" (left out while searching).
    private var keys: [String] {
        listsShown.map { "l:" + $0.id.uuidString } + songsShown.map { "s:" + $0.id } + (query.isEmpty ? ["add"] : [])
    }

    @ViewBuilder private var grid: some View {
        let shown = keys
        if shown.isEmpty {
            Text("Nothing here matches \"\(query)\".").font(.dot(16)).foregroundStyle(dot.text2).padding(.vertical, 12)
        }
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
        if key == "add" {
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
                .accessibilityAction(named: "Delete from this iPhone") { songActions = song.id }
        }
    }

    private var small: Bool { layout == .list || layout == .columns }

    private func songTile(_ song: OfflineStore.Song) -> some View {
        LibraryTile(layout: layout, title: song.title, sub: song.artist, art: OfflineCover(song: song))
    }

    private func listTile(_ list: OfflineStore.List) -> some View {
        LibraryTile(layout: layout, title: list.name, sub: list.songIDs.count == 1 ? "1 song" : "\(list.songIDs.count) songs",
                    art: OfflineListCover(list: list))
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
            .sequenced(before: DragGesture(minimumDistance: 0, coordinateSpace: .named("offline")))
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
            $0.key != key && $0.key != "add" && onPage.contains($0.key) && $0.value.contains(point)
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
            let x = min(max(0, frame.minX + now.x - start.x), max(0, area.width - frame.width))
            let y = min(max(0, frame.minY + now.y - start.y), max(0, area.height - frame.height))
            songTile(song)
                .frame(width: frame.width, height: frame.height)
                .scaleEffect(1.05)
                .shadow(color: .black.opacity(0.25), radius: 20, x: 0, y: 14)
                .position(x: x + frame.width / 2, y: y + frame.height / 2)
                .allowsHitTesting(false)
        }
    }

    @ViewBuilder private var dropHint: some View {
        if live != nil, moved {
            let text: String = {
                guard let hover else { return "Drop on a song or a playlist" }
                if hover.hasPrefix("s:") { return "Drop to make a playlist" }
                let name = UUID(uuidString: String(hover.dropFirst(2))).flatMap { store.list($0)?.name } ?? "the playlist"
                return "Drop into \(name)"
            }()
            note(text)
        }
    }

    private func note(_ text: String) -> some View {
        Text(text)
            .font(.dot(16, bold: true)).foregroundStyle(dot.bg).lineLimit(1)
            .padding(.horizontal, 18).padding(.vertical, 10)
            .background(Capsule().fill(dot.text))
            .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .bottom)
            .padding(.bottom, dockClearance - 20)
            .allowsHitTesting(false)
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
}

/// Reports a card's place in the page to the drag, without redrawing the page.
private struct Measured: ViewModifier {
    let key: String
    let frames: OfflineFrames

    func body(content: Content) -> some View {
        content.onGeometryChange(for: CGRect.self) { $0.frame(in: .named("offline")) } action: { rect in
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

/// One offline playlist: Play, Shuffle and its songs. Hold a song to take it out (it goes back onto the page) or
/// to delete it from the phone.
struct OfflineListView: View {
    let id: UUID
    @Environment(PlayerEngine.self) private var engine
    @Environment(\.dot) private var dot
    @Environment(\.dismiss) private var dismiss
    @State private var renaming = false
    @State private var newName = ""
    @State private var deleting = false

    private var store: OfflineStore { OfflineStore.shared }

    var body: some View {
        let list = store.list(id)
        let songs = (list?.songIDs ?? []).compactMap { store.song($0) }
        ScrollView {
            VStack(alignment: .leading, spacing: 18) {
                DotHeader(title: list?.name ?? "Playlist", showsBack: true) {
                    if list != nil {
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
                Text(songs.count == 1 ? "1 song" : "\(songs.count) songs").font(.dot(15)).foregroundStyle(dot.text2)
                if songs.isEmpty {
                    Text(list == nil ? "This playlist was deleted." : "Drag songs onto this playlist on the Offline music page.")
                        .font(.dot(16)).foregroundStyle(dot.text2).padding(.vertical, 12)
                } else {
                    HStack(spacing: 12) {
                        DotPillButton(title: "Play", symbol: "play.fill") { engine.play(songs.map(\.id)) }
                        DotPillButton(title: "Shuffle", symbol: "shuffle") { engine.play(songs.map(\.id).shuffled()) }
                    }
                    LazyVStack(spacing: 8) {
                        ForEach(Array(songs.enumerated()), id: \.element.id) { index, song in
                            row(song) { engine.play(songs.map(\.id), start: index) }
                        }
                    }
                }
            }
            .padding(.horizontal, 20)
            .padding(.bottom, dockClearance)
        }
        .scrollIndicators(.hidden)
        .dockCollapsesOnScroll()
        .themePage()
        .toolbar(.hidden, for: .navigationBar)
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
    }

    private func row(_ song: OfflineStore.Song, play: @escaping () -> Void) -> some View {
        Button(action: play) {
            HStack(spacing: 12) {
                OfflineCover(song: song).frame(width: 52, height: 52)
                    .clipShape(RoundedRectangle(cornerRadius: 10, style: .continuous))
                VStack(alignment: .leading, spacing: 2) {
                    Text(song.title).font(.dot(17, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                    Text(song.artist).font(.dot(14)).foregroundStyle(dot.text2).lineLimit(1)
                }
                Spacer(minLength: 0)
                if engine.current == song.id {
                    Image(systemName: "speaker.wave.2.fill").foregroundStyle(dot.text2)
                }
            }
            .padding(6)
            .background(DotRecessed(radius: 16))
            .contentShape(Rectangle())
        }
        .buttonStyle(DotPressStyle())
        .contextMenu {
            Button { withAnimation { store.takeOut(song.id, from: id) } } label: {
                Label("Take out of playlist", systemImage: "arrow.up.right.square")
            }
            Button(role: .destructive) { withAnimation { store.delete(song.id) } } label: {
                Label("Delete from this iPhone", systemImage: "trash")
            }
        }
    }
}
