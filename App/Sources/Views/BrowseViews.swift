import SwiftUI
import ZYXCore

/// A full section ("see all") or a genre page: every shelf it has, songs as a list, the rest as tile rows.
struct SectionView: View {
    let title: String
    let target: BrowseTarget
    @Environment(PlayerEngine.self) private var engine
    @Environment(\.dot) private var dot
    @State private var shelves: [Shelf]?
    @State private var error: String?

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 24) {
                DotHeader(title: title, showsBack: true)
                if let shelves {
                    if shelves.isEmpty { Text("Nothing here right now.").font(.dot(16)).foregroundStyle(dot.text2) }
                    ForEach(Array(shelves.enumerated()), id: \.offset) { _, shelf in
                        ShelfView(shelf: shelf)
                    }
                } else if let error {
                    Text(error).font(.dot(16)).foregroundStyle(dot.red)
                } else {
                    ProgressView().frame(maxWidth: .infinity).padding(.top, 30)
                }
            }
            .padding(.horizontal, 20)
            .padding(.bottom, dockClearance)
        }
        .scrollIndicators(.hidden)
        .dockCollapsesOnScroll()
        .background(dot.bg)
        .toolbar(.hidden, for: .navigationBar)
        .task {
            guard shelves == nil else { return }
            do { shelves = try await MusicAPI.shelves(target) } catch { self.error = "Couldn't load: \(error.localizedDescription)" }
        }
    }
}

/// One shelf: a song list when it is all songs from a list layout, otherwise a sideways row of tiles.
struct ShelfView: View {
    let shelf: Shelf
    @Environment(PlayerEngine.self) private var engine

    var body: some View {
        let songs = shelf.items.filter(\.isPlayable)
        if songs.count == shelf.items.count && songs.count > 4 && shelf.items.allSatisfy({ $0.artist != nil }) {
            VStack(alignment: .leading, spacing: 4) {
                if let more = shelf.more {
                    NavigationLink(value: MusicRoute.section(title: shelf.title, target: more)) { DotSectionTitle(text: shelf.title) }
                        .buttonStyle(.plain)
                } else if !shelf.title.isEmpty {
                    DotSectionTitle(text: shelf.title)
                }
                LazyVStack(spacing: 0) {
                    ForEach(Array(songs.prefix(8).enumerated()), id: \.element.id) { index, song in
                        MusicRow(item: song) { engine.play(items: songs, start: index) }
                    }
                }
            }
        } else {
            TileRow(title: shelf.title, items: shelf.items, more: shelf.more)
        }
    }
}

/// Moods & genres: grouped buttons; each opens its page.
struct GenresView: View {
    @Environment(\.dot) private var dot
    @State private var buttons: [GenreButton]?
    @State private var error: String?

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 20) {
                DotHeader(title: "Moods & genres", showsBack: true)
                if let buttons {
                    let groups = Dictionary(grouping: buttons, by: \.group)
                    let order = buttons.map(\.group).reduce(into: [String]()) { if !$0.contains($1) { $0.append($1) } }
                    ForEach(order, id: \.self) { group in
                        VStack(alignment: .leading, spacing: 10) {
                            if !group.isEmpty { DotSectionTitle(text: group) }
                            LazyVGrid(columns: [GridItem(.flexible(), spacing: 12), GridItem(.flexible(), spacing: 12)], spacing: 12) {
                                ForEach(groups[group] ?? []) { button in
                                    NavigationLink(value: MusicRoute.section(title: button.title, target: button.target)) {
                                        Text(button.title)
                                            .font(.dot(17, bold: true))
                                            .foregroundStyle(dot.text)
                                            .lineLimit(1)
                                            .frame(maxWidth: .infinity, minHeight: 56, alignment: .leading)
                                            .padding(.horizontal, 14)
                                            .background(DotRaised(radius: 14))
                                    }
                                    .buttonStyle(DotPressStyle())
                                }
                            }
                        }
                    }
                } else if let error {
                    Text(error).font(.dot(16)).foregroundStyle(dot.red)
                } else {
                    ProgressView().frame(maxWidth: .infinity).padding(.top, 30)
                }
            }
            .padding(.horizontal, 20)
            .padding(.bottom, dockClearance)
        }
        .scrollIndicators(.hidden)
        .dockCollapsesOnScroll()
        .background(dot.bg)
        .toolbar(.hidden, for: .navigationBar)
        .task {
            guard buttons == nil else { return }
            do { buttons = try await MusicAPI.genres() } catch { self.error = "Couldn't load: \(error.localizedDescription)" }
        }
    }
}

/// A YouTube Music playlist (mixes, charts, other people's playlists).
struct YTPlaylistView: View {
    let id: String
    let title: String
    @Environment(PlayerEngine.self) private var engine
    @Environment(\.dot) private var dot
    @State private var page: (title: String?, thumbnail: URL?, tracks: [MusicItem])?
    @State private var error: String?

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                DotHeader(title: "", showsBack: true)
                RemoteImage(url: page?.thumbnail, radius: 18)
                    .frame(width: 220, height: 220)
                    .padding(6)
                    .background(DotRaised(radius: 24))
                    .frame(maxWidth: .infinity)
                Text(page?.title ?? title).font(.dot(30, bold: true)).foregroundStyle(dot.text).lineLimit(3)
                if let page {
                    Text("\(page.tracks.count) songs").font(.dot(15)).foregroundStyle(dot.text2)
                    if !page.tracks.isEmpty {
                        HStack(spacing: 12) {
                            DotPillButton(title: "Play", symbol: "play.fill") { engine.play(items: page.tracks) }
                            DotPillButton(title: "Shuffle", symbol: "shuffle") { engine.play(items: page.tracks.shuffled()) }
                        }
                    }
                    LazyVStack(spacing: 0) {
                        ForEach(Array(page.tracks.enumerated()), id: \.element.id) { index, track in
                            MusicRow(item: track) { engine.play(items: page.tracks, start: index) }
                        }
                    }
                } else if let error {
                    Text(error).font(.dot(16)).foregroundStyle(dot.red)
                } else {
                    ProgressView().frame(maxWidth: .infinity).padding(.top, 20)
                }
            }
            .padding(.horizontal, 20)
            .padding(.bottom, dockClearance)
        }
        .scrollIndicators(.hidden)
        .dockCollapsesOnScroll()
        .background(dot.bg)
        .toolbar(.hidden, for: .navigationBar)
        .task {
            guard page == nil else { return }
            do { page = try await MusicAPI.playlist(id) } catch { self.error = "Couldn't load this playlist: \(error.localizedDescription)" }
        }
    }
}

// MARK: Museum

/// Your Museum: a month calendar of what you played. Each day with plays shows its most played song's cover;
/// tap a day for its songs. Today's board on top: most played today, minutes, streak. All from this phone.
struct MuseumView: View {
    @Environment(PlayerEngine.self) private var engine
    @Environment(LibraryStore.self) private var store
    @Environment(\.dot) private var dot
    @State private var month = Calendar.current.date(from: Calendar.current.dateComponents([.year, .month], from: Date())) ?? Date()
    @State private var picked: Date?

    var body: some View {
        let stats = ListeningStats(plays: store.library.plays)
        let calendar = stats.calendar
        ScrollView {
            VStack(alignment: .leading, spacing: 20) {
                DotHeader(title: "Museum", showsBack: true)
                todayBoard(stats)
                HStack {
                    DotRoundButton(symbol: "chevron.left", label: "Previous month") { shift(-1) }
                    Spacer()
                    Text(month.formatted(.dateTime.month(.wide).year())).font(.dot(20, bold: true)).foregroundStyle(dot.text)
                    Spacer()
                    DotRoundButton(symbol: "chevron.right", label: "Next month") { shift(1) }
                }
                let days = monthDays(calendar)
                LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: 6), count: 7), spacing: 6) {
                    ForEach(calendar.veryShortWeekdaySymbols.indices, id: \.self) { i in
                        Text(calendar.veryShortWeekdaySymbols[(i + calendar.firstWeekday - 1) % 7])
                            .font(.dot(13)).foregroundStyle(dot.text2)
                    }
                    ForEach(Array(days.enumerated()), id: \.offset) { _, day in
                        if let day {
                            dayCell(day, stats: stats)
                        } else {
                            Color.clear.frame(height: 48)
                        }
                    }
                }
                if let picked {
                    let songs = stats.topSongs(on: picked)
                    VStack(alignment: .leading, spacing: 4) {
                        DotSectionTitle(text: picked.formatted(.dateTime.weekday(.wide).day().month(.wide)))
                        if songs.isEmpty { Text("No plays this day.").font(.dot(15)).foregroundStyle(dot.text2) }
                        ForEach(Array(songs.enumerated()), id: \.offset) { index, entry in
                            SongRow(id: entry.id) { engine.play(songs.map(\.id), start: index) }
                        }
                    }
                }
            }
            .padding(.horizontal, 20)
            .padding(.bottom, dockClearance)
        }
        .scrollIndicators(.hidden)
        .dockCollapsesOnScroll()
        .background(dot.bg)
        .toolbar(.hidden, for: .navigationBar)
    }

    private func todayBoard(_ stats: ListeningStats) -> some View {
        let top = stats.topSongs(on: Date()).first
        return HStack(spacing: 14) {
            if let top {
                CoverImage(id: top.id, radius: 12).frame(width: 72, height: 72)
            }
            VStack(alignment: .leading, spacing: 4) {
                Text("Today").font(.dot(14)).foregroundStyle(dot.text2)
                Text(top.flatMap { store.song($0.id).title } ?? "Nothing played yet")
                    .font(.dot(18, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                Text("\(stats.minutes(on: Date(), length: { store.song($0).duration })) min · \(stats.streak()) day streak")
                    .font(.dot(14)).foregroundStyle(dot.text2)
            }
            Spacer(minLength: 0)
        }
        .padding(14)
        .background(DotRaised(radius: 20))
    }

    private func dayCell(_ day: Date, stats: ListeningStats) -> some View {
        let top = stats.topSongs(on: day).first
        let number = Calendar.current.component(.day, from: day)
        let isPicked = picked.map { Calendar.current.isDate($0, inSameDayAs: day) } ?? false
        return Button { picked = day } label: {
            ZStack(alignment: .bottomTrailing) {
                if let top {
                    CoverImage(id: top.id, radius: 8)
                } else {
                    DotRecessed(radius: 8)
                }
                Text("\(number)")
                    .font(.dot(12, bold: true))
                    .foregroundStyle(top == nil ? dot.text2 : .white)
                    .shadow(color: .black.opacity(top == nil ? 0 : 0.6), radius: 2)
                    .padding(4)
            }
            .frame(height: 48)
            .overlay {
                if isPicked { RoundedRectangle(cornerRadius: 8, style: .continuous).stroke(dot.red, lineWidth: 2) }
            }
        }
        .buttonStyle(.plain)
        .accessibilityLabel(day.formatted(date: .complete, time: .omitted))
    }

    private func monthDays(_ calendar: Calendar) -> [Date?] {
        guard let range = calendar.range(of: .day, in: .month, for: month) else { return [] }
        let weekday = calendar.component(.weekday, from: month)
        let lead = (weekday - calendar.firstWeekday + 7) % 7
        return Array(repeating: nil, count: lead) + range.compactMap { calendar.date(byAdding: .day, value: $0 - 1, to: month) }
    }

    private func shift(_ months: Int) {
        if let next = Calendar.current.date(byAdding: .month, value: months, to: month) { month = next }
    }
}
