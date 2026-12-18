import SwiftUI
import ZYXCore

/// Search, the round button by the dock (mock boards SrchA0–A2, 18/12, Tyson). Before typing: Recent (Delete all,
/// or Nothing here), your artists from the files, ways into New. While typing: a top result, then what matches on
/// this iPhone (songs, playlists, lines of your own lyrics) and, last, songs on today's charts, which open in
/// YouTube Music, Apple Music or the browser. Nothing here is fetched from YouTube.
struct SearchView: View {
    @Environment(PlayerEngine.self) private var engine
    @Environment(AccountStore.self) private var account
    @Environment(UIState.self) private var ui
    @Environment(\.dot) private var dot
    @AppStorage("about.country") private var country = ""
    @AppStorage(NewSource.key) private var sourceRaw = NewSource.youtube.rawValue
    @State private var query = ""
    @State private var filter = Filter.all
    @State private var recent: [String] = UserDefaults.standard.stringArray(forKey: "recentSearches") ?? []
    @State private var charts: [NewTab.Song] = []
    @State private var event: NewTab.Event?
    @State private var picked: NewPick?
    @FocusState private var focused: Bool

    private enum Filter: String, CaseIterable, Identifiable {
        case all, songs, playlists, lyrics, new
        var id: String { rawValue }
        var label: String {
            switch self {
            case .all: "All"
            case .songs: "Songs"
            case .playlists: "Playlists"
            case .lyrics: "Lyrics"
            case .new: "New"
            }
        }
    }

    private struct LyricHit: Identifiable {
        let song: OfflineStore.Song
        let line: String
        let time: Double?
        var id: String { song.id }
    }

    private var store: OfflineStore { OfflineStore.shared }
    private var source: NewSource { NewSource(rawValue: sourceRaw) ?? .youtube }
    private var region: String { NewSource.region(country) }
    private var text: String { query.trimmingCharacters(in: .whitespaces) }

    var body: some View {
        VStack(spacing: 0) {
            header
            ScrollView {
                VStack(alignment: .leading, spacing: 16) {
                    if text.isEmpty { start } else { results }
                }
                .padding(.horizontal, 18)
                .padding(.top, 4)
                .padding(.bottom, dockClearance)
            }
            .scrollIndicators(.hidden)
            .scrollDismissesKeyboard(.immediately)
        }
        .themePage()
        .toolbar(.hidden, for: .navigationBar)
        .musicDestinations()
        .task(id: "\(sourceRaw)-\(region)") { await loadNew() }
        .sheet(item: $picked) { pick in
            NewOpenSheet(pick: pick).presentationDetents([.height(400)])
        }
    }

    // MARK: Field

    private var header: some View {
        HStack(spacing: 10) {
            HStack(spacing: 10) {
                Image(systemName: "magnifyingglass").font(.system(size: 17, weight: .semibold)).foregroundStyle(dot.text)
                TextField("Songs, artists, playlists, lyrics", text: $query)
                    .font(.dot(17)).foregroundStyle(dot.text)
                    .textInputAutocapitalization(.never).autocorrectionDisabled()
                    .submitLabel(.search)
                    .focused($focused)
                    .onSubmit { remember(text) }
                if !query.isEmpty {
                    Button { query = "" } label: { Image(systemName: "xmark.circle.fill").foregroundStyle(dot.text2) }
                        .accessibilityLabel("Clear")
                }
            }
            .padding(.horizontal, 14)
            .frame(height: 50)
            .background(DotRecessed(radius: 25))
            if focused || !query.isEmpty {
                Button {
                    query = ""
                    focused = false
                } label: {
                    Text("Cancel").font(.dot(16, bold: true)).foregroundStyle(dot.text).frame(minHeight: 44)
                }
                .transition(.opacity.combined(with: .move(edge: .trailing)))
            }
        }
        .animation(.easeOut(duration: 0.18), value: focused || !query.isEmpty)
        .tabHeaderRow()
        .padding(.horizontal, 18)
        .padding(.bottom, 10)
    }

    // MARK: Before typing

    @ViewBuilder private var start: some View {
        recentSection
        artistsSection
        newSection
    }

    private var recentSection: some View {
        VStack(alignment: .leading, spacing: 10) {
            HStack {
                Text("Recent").font(.dot(21, bold: true)).foregroundStyle(dot.text)
                Spacer()
                if !recent.isEmpty {
                    Button {
                        withAnimation(.easeOut(duration: 0.2)) { recent = [] }
                        UserDefaults.standard.set(recent, forKey: "recentSearches")
                        Log.add(.ui, "search: recent cleared")
                    } label: {
                        Text("Delete all").font(.dot(14, bold: true)).foregroundStyle(dot.red).frame(minHeight: 44)
                    }
                }
            }
            .padding(.horizontal, 4)
            if recent.isEmpty {
                Text("Nothing here").font(.dot(14)).foregroundStyle(dot.text2)
                    .frame(maxWidth: .infinity).padding(.vertical, 18)
                    .background(DotRecessed(radius: 22))
            } else {
                VStack(spacing: 0) {
                    ForEach(recent, id: \.self) { term in recentRow(term) }
                }
                .padding(6)
                .background(DotRaised(radius: 22))
            }
        }
    }

    private func recentRow(_ term: String) -> some View {
        HStack(spacing: 12) {
            Button { query = term } label: {
                HStack(spacing: 12) {
                    Image(systemName: "clock").font(.system(size: 15)).foregroundStyle(dot.text2)
                    Text(term).font(.dot(16)).foregroundStyle(dot.text).lineLimit(1)
                    Spacer(minLength: 0)
                }
                .frame(minHeight: 40)
                .contentShape(Rectangle())
            }
            .buttonStyle(DotPressStyle())
            Button {
                withAnimation(.easeOut(duration: 0.2)) { recent.removeAll { $0 == term } }
                UserDefaults.standard.set(recent, forKey: "recentSearches")
            } label: {
                Image(systemName: "xmark").font(.system(size: 13, weight: .bold)).foregroundStyle(dot.text2)
                    .frame(width: 40, height: 40)
            }
            .accessibilityLabel("Remove \(term)")
        }
        .padding(.leading, 8)
    }

    /// Artists named in the files, most songs first ("Unknown artist" left out).
    private var artists: [(name: String, songs: [OfflineStore.Song])] {
        let groups = Dictionary(grouping: store.songs.filter { $0.artist != "Unknown artist" }, by: \.artist)
        return groups.map { (name: $0.key, songs: $0.value) }
            .sorted { $0.songs.count != $1.songs.count ? $0.songs.count > $1.songs.count : $0.name < $1.name }
    }

    @ViewBuilder private var artistsSection: some View {
        let list = Array(artists.prefix(12))
        if !list.isEmpty {
            VStack(alignment: .leading, spacing: 10) {
                Text("Your artists").font(.dot(21, bold: true)).foregroundStyle(dot.text).padding(.horizontal, 4)
                ScrollView(.horizontal) {
                    LazyHStack(alignment: .top, spacing: 12) {
                        ForEach(list, id: \.name) { item in
                            Button { query = item.name; remember(item.name) } label: {
                                VStack(spacing: 4) {
                                    OfflineCover(song: item.songs.first(where: \.hasCover) ?? item.songs[0])
                                        .frame(width: 80, height: 80).clipShape(Circle())
                                    Text(item.name).font(.dot(13, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                                    Text(item.songs.count == 1 ? "1 song" : "\(item.songs.count) songs")
                                        .font(.dot(11)).foregroundStyle(dot.text2)
                                }
                                .frame(width: 86)
                            }
                            .buttonStyle(DotPressStyle())
                        }
                    }
                    .padding(.horizontal, 18)
                }
                .scrollIndicators(.hidden)
                .padding(.horizontal, -18)
            }
        }
    }

    private var newSection: some View {
        VStack(alignment: .leading, spacing: 10) {
            Text("Look around New").font(.dot(21, bold: true)).foregroundStyle(dot.text).padding(.horizontal, 4)
            FlowRow(spacing: 8) {
                chip("Top songs in \(NewSource.countryName(region))", NewListRoute(kind: .songs, source: source, region: region))
                chip("Rising fast", NewListRoute(kind: .rising, source: source, region: region))
                if let event {
                    chip(event.name, NewListRoute(kind: .event, source: source, region: region, arg: event.id, label: event.name), dark: true)
                }
                chip("New today", NewListRoute(kind: .newToday, source: source, region: region))
            }
        }
    }

    private func chip(_ title: String, _ route: NewListRoute, dark: Bool = false) -> some View {
        NavigationLink(value: route) {
            Text(title).font(.dot(14, bold: true)).foregroundStyle(dark ? dot.bg : dot.text)
                .padding(.horizontal, 14).frame(height: 38)
                .background { if dark { Capsule().fill(dot.text) } else { DotRaised(radius: 19) } }
        }
        .buttonStyle(DotPressStyle())
    }

    // MARK: Typing

    private var songHits: [OfflineStore.Song] {
        store.songs.filter { $0.title.localizedStandardContains(text) || $0.artist.localizedStandardContains(text) }
            .sorted { a, b in
                let ap = a.title.lowercased().hasPrefix(text.lowercased())
                let bp = b.title.lowercased().hasPrefix(text.lowercased())
                return ap != bp ? ap : a.title.localizedStandardCompare(b.title) == .orderedAscending
            }
    }

    private var listHits: [OfflineStore.List] {
        var lists = store.lists.filter { $0.name.localizedStandardContains(text) }
        if "Liked Songs".localizedStandardContains(text), let liked = store.list(OfflineStore.likedID) { lists.insert(liked, at: 0) }
        return lists
    }

    private var lyricHits: [LyricHit] {
        var hits: [LyricHit] = []
        for (id, edit) in SongEdits.shared.byID {
            guard let song = store.song(id), let lyrics = edit.lyrics, !lyrics.isEmpty else { continue }
            if lyrics.timed, !lyrics.lines.isEmpty {
                if let line = lyrics.lines.sorted(by: { $0.start < $1.start }).first(where: { $0.text.localizedStandardContains(text) }) {
                    hits.append(LyricHit(song: song, line: line.text, time: line.start))
                }
            } else if let line = lyrics.text.components(separatedBy: .newlines).first(where: { $0.localizedStandardContains(text) }) {
                hits.append(LyricHit(song: song, line: line.trimmingCharacters(in: .whitespaces), time: nil))
            }
        }
        return hits.sorted { $0.song.title < $1.song.title }
    }

    private var chartHits: [NewTab.Song] {
        charts.filter { $0.title.localizedStandardContains(text) || ($0.artist ?? "").localizedStandardContains(text) }
    }

    @ViewBuilder private var results: some View {
        let songs = songHits
        let lists = listHits
        let lyrics = lyricHits
        let chart = chartHits
        if songs.isEmpty && lists.isEmpty && lyrics.isEmpty && chart.isEmpty {
            nothing
        } else {
            if let top = songs.first, filter == .all { topCard(top, songs: songs) }
            filters
            if (filter == .all || filter == .songs), !songs.isEmpty {
                group("On this iPhone") {
                    ForEach(Array((filter == .all ? Array(songs.dropFirst().prefix(6)) : songs).enumerated()), id: \.element.id) { _, song in
                        songRow(song, sub: "Song · \(song.artist)") { playSong(song, in: songs) }
                    }
                }
            }
            if (filter == .all || filter == .playlists), !lists.isEmpty {
                group("Playlists") {
                    ForEach(lists) { list in
                        NavigationLink(value: OfflineRoute.list(list.id)) { listRow(list) }
                            .buttonStyle(DotPressStyle())
                            .simultaneousGesture(TapGesture().onEnded { remember(text) })
                    }
                }
            }
            if (filter == .all || filter == .lyrics), !lyrics.isEmpty {
                group("In lyrics") {
                    ForEach(lyrics) { hit in
                        songRow(hit.song, sub: nil, lyric: hit) { playLyric(hit) }
                    }
                }
            }
            if (filter == .all || filter == .new), !chart.isEmpty {
                group("On New") {
                    ForEach(chart.prefix(filter == .all ? 5 : 30)) { song in
                        Button {
                            remember(text)
                            picked = NewPick(song, source: source)
                        } label: { chartRow(song) }
                        .buttonStyle(DotPressStyle())
                    }
                }
                Text("Songs on New open in \(source == .youtube ? "YouTube Music" : "Apple Music") or the browser")
                    .font(.dot(12)).foregroundStyle(dot.text2).frame(maxWidth: .infinity)
            }
        }
    }

    private var filters: some View {
        ScrollView(.horizontal) {
            HStack(spacing: 8) {
                ForEach(Filter.allCases) { item in
                    let on = item == filter
                    Button {
                        UISelectionFeedbackGenerator().selectionChanged()
                        filter = item
                    } label: {
                        Text(item.label).font(.dot(14, bold: true)).foregroundStyle(on ? dot.bg : dot.text)
                            .padding(.horizontal, 14).frame(height: 36)
                            .background { if on { Capsule().fill(dot.text) } else { DotRaised(radius: 18) } }
                    }
                    .buttonStyle(DotPressStyle())
                    .accessibilityAddTraits(on ? .isSelected : [])
                }
            }
            .padding(.horizontal, 18)
        }
        .scrollIndicators(.hidden)
        .padding(.horizontal, -18)
    }

    private func group<Content: View>(_ title: String, @ViewBuilder _ content: () -> Content) -> some View {
        VStack(alignment: .leading, spacing: 10) {
            Text(title).font(.dot(21, bold: true)).foregroundStyle(dot.text).padding(.horizontal, 4)
            VStack(spacing: 0) { content() }
                .padding(6)
                .background(DotRaised(radius: 24))
        }
    }

    private func topCard(_ song: OfflineStore.Song, songs: [OfflineStore.Song]) -> some View {
        Button { playSong(song, in: songs) } label: {
            HStack(spacing: 14) {
                OfflineCover(song: song).frame(width: 84, height: 84)
                    .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
                VStack(alignment: .leading, spacing: 3) {
                    Text("Top result · on this iPhone").font(.dot(12)).foregroundStyle(dot.text2)
                    Text(song.title).font(.dot(22, bold: true)).foregroundStyle(dot.text).lineLimit(2)
                    Text("Song · \(song.artist)").font(.dot(13)).foregroundStyle(dot.text2).lineLimit(1)
                }
                Spacer(minLength: 0)
                Image(systemName: "play.fill").font(.system(size: 18)).foregroundStyle(dot.bg)
                    .frame(width: 46, height: 46).background(Circle().fill(dot.text))
            }
            .padding(14)
            .background(DotRaised(radius: 24))
            .contentShape(Rectangle())
        }
        .buttonStyle(DotPressStyle())
    }

    private func songRow(_ song: OfflineStore.Song, sub: String?, lyric: LyricHit? = nil, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            HStack(spacing: 12) {
                OfflineCover(song: song).frame(width: 48, height: 48)
                    .clipShape(RoundedRectangle(cornerRadius: 10, style: .continuous))
                VStack(alignment: .leading, spacing: 2) {
                    Text(song.title).font(.dot(16, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                    if let lyric {
                        (Text(marked("\u{201C}\(lyric.line)\u{201D}")) + Text(lyric.time.map { " · " + Core.clock($0) } ?? ""))
                            .font(.dot(13)).foregroundStyle(dot.text2).lineLimit(1)
                    } else if let sub {
                        Text(sub).font(.dot(13)).foregroundStyle(dot.text2).lineLimit(1)
                    }
                }
                Spacer(minLength: 0)
            }
            .padding(.vertical, 6).padding(.horizontal, 8)
            .contentShape(Rectangle())
        }
        .buttonStyle(DotPressStyle())
    }

    /// The words typed, picked out in the lyric line.
    private func marked(_ line: String) -> AttributedString {
        var out = AttributedString(line)
        if let range = out.range(of: text, options: [.caseInsensitive, .diacriticInsensitive]) {
            out[range].backgroundColor = dot.red.opacity(0.18)
            out[range].foregroundColor = dot.text
        }
        return out
    }

    private func listRow(_ list: OfflineStore.List) -> some View {
        HStack(spacing: 12) {
            Group {
                if list.id == OfflineStore.likedID { OfflineLikedArt(size: 18) } else { OfflineListCover(list: list) }
            }
            .frame(width: 48, height: 48)
            .clipShape(RoundedRectangle(cornerRadius: 10, style: .continuous))
            VStack(alignment: .leading, spacing: 2) {
                Text(list.name).font(.dot(16, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                Text(list.songIDs.count == 1 ? "Playlist · 1 song" : "Playlist · \(list.songIDs.count) songs")
                    .font(.dot(13)).foregroundStyle(dot.text2)
            }
            Spacer(minLength: 0)
        }
        .padding(.vertical, 6).padding(.horizontal, 8)
        .contentShape(Rectangle())
    }

    private func chartRow(_ song: NewTab.Song) -> some View {
        HStack(spacing: 12) {
            RemoteImage(url: song.artworkURL, radius: 10).frame(width: 48, height: 48)
            VStack(alignment: .leading, spacing: 2) {
                Text(song.title).font(.dot(16, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                Text("\(song.artist ?? "") · #\(song.rank) in \(NewSource.countryName(region))")
                    .font(.dot(13)).foregroundStyle(dot.text2).lineLimit(1)
            }
            Spacer(minLength: 0)
            Image(systemName: "ellipsis").font(.system(size: 15, weight: .bold)).foregroundStyle(dot.text2)
        }
        .padding(.vertical, 6).padding(.horizontal, 8)
        .contentShape(Rectangle())
    }

    private var nothing: some View {
        VStack(spacing: 8) {
            Image(systemName: "magnifyingglass").font(.system(size: 22, weight: .semibold)).foregroundStyle(dot.text)
                .frame(width: 56, height: 56).background(DotRecessed(radius: 28))
            Text("Nothing for \u{201C}\(text)\u{201D}").font(.dot(19, bold: true)).foregroundStyle(dot.text)
                .multilineTextAlignment(.center)
            Text("Not on this iPhone and not on today's charts. Check the spelling, or import the song from Files.")
                .font(.dot(14)).foregroundStyle(dot.text2).multilineTextAlignment(.center)
            Button {
                Log.add(.ui, "search: Import music from Files (nothing found)")
                store.askImport = true
                ui.show(.library)
            } label: {
                HStack(spacing: 8) {
                    Image(systemName: "folder.badge.plus").font(.system(size: 15, weight: .semibold))
                    Text("Import music from Files").font(.dot(15, bold: true))
                }
                .foregroundStyle(dot.bg)
                .padding(.horizontal, 18).frame(height: 46)
                .background(Capsule().fill(dot.text))
            }
            .buttonStyle(DotPressStyle())
            .padding(.top, 8)
        }
        .padding(.vertical, 28).padding(.horizontal, 18)
        .frame(maxWidth: .infinity)
        .background(DotRaised(radius: 24))
    }

    // MARK: Actions

    private func playSong(_ song: OfflineStore.Song, in songs: [OfflineStore.Song]) {
        remember(text)
        engine.play(songs.map(\.id), start: songs.firstIndex(of: song) ?? 0)
    }

    /// Plays the song from the matching line (timed lyrics), or from the start.
    private func playLyric(_ hit: LyricHit) {
        remember(text)
        engine.play([hit.song.id])
        if let time = hit.time, time > 1 {
            Task {
                try? await Task.sleep(for: .milliseconds(700))
                if engine.current == hit.song.id { engine.seek(to: max(0, time - 1)) }
            }
        }
    }

    private func remember(_ term: String) {
        let clean = term.trimmingCharacters(in: .whitespaces)
        guard !clean.isEmpty else { return }
        recent = Array(([clean] + recent.filter { $0.caseInsensitiveCompare(clean) != .orderedSame }).prefix(10))
        UserDefaults.standard.set(recent, forKey: "recentSearches")
    }

    /// Today's chart songs New shows for this region (top, rising, new today, fresh), for On New.
    private func loadNew() async {
        guard let tab = await NewTabCache.load(account: account, source: source, region: region) else { return }
        var seen = Set<String>()
        charts = ((tab.songs ?? []) + (tab.rising ?? []) + (tab.newToday ?? []) + (tab.fresh ?? [])).filter { seen.insert($0.id).inserted }
        event = tab.events?.first
    }
}

/// Chips that wrap onto the next line when the row is full.
struct FlowRow: Layout {
    var spacing: CGFloat = 8

    func sizeThatFits(proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) -> CGSize {
        let width = proposal.width ?? .infinity
        var x: CGFloat = 0, y: CGFloat = 0, row: CGFloat = 0, widest: CGFloat = 0
        for view in subviews {
            let size = view.sizeThatFits(.unspecified)
            if x > 0, x + size.width > width {
                y += row + spacing
                x = 0
                row = 0
            }
            x += size.width + spacing
            row = max(row, size.height)
            widest = max(widest, x - spacing)
        }
        return CGSize(width: min(widest, width), height: y + row)
    }

    func placeSubviews(in bounds: CGRect, proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) {
        var x = bounds.minX, y = bounds.minY, row: CGFloat = 0
        for view in subviews {
            let size = view.sizeThatFits(.unspecified)
            if x > bounds.minX, x + size.width > bounds.maxX {
                y += row + spacing
                x = bounds.minX
                row = 0
            }
            view.place(at: CGPoint(x: x, y: y), proposal: ProposedViewSize(size))
            x += size.width + spacing
            row = max(row, size.height)
        }
    }
}
