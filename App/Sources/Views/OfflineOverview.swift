import SwiftUI
import ZYXCore

/// Which cards the Your music page shows.
enum OfflineFilter: String, CaseIterable, Identifiable {
    case all, playlists, songs
    var id: String { rawValue }
    var label: String {
        switch self {
        case .all: "All"
        case .playlists: "Playlists"
        case .songs: "Songs"
        }
    }
}

/// The order on the Your music page.
enum OfflineSort: String, CaseIterable, Identifiable {
    case recent, az, played
    var id: String { rawValue }
    var label: String {
        switch self {
        case .recent: "Recently added"
        case .az: "A–Z"
        case .played: "Most played"
        }
    }
}

// MARK: Cards (mock board ProA2: two to a row, the art on the left, name and a quiet line)

/// A playlist or a song in Your music.
struct OfflineCard<Art: View>: View {
    let title: String
    let sub: String
    let art: Art
    @Environment(\.dot) private var dot

    var body: some View {
        HStack(spacing: 10) {
            art.frame(width: 58, height: 58).clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
            VStack(alignment: .leading, spacing: 2) {
                Text(title).font(.dot(16, bold: true)).foregroundStyle(dot.text).lineLimit(2).multilineTextAlignment(.leading)
                Text(sub).font(.dot(12)).foregroundStyle(dot.text2).lineLimit(1)
            }
            Spacer(minLength: 0)
        }
        .padding(8)
        .frame(height: 74)
        .background(DotRaised(radius: 20))
        .contentShape(Rectangle())
    }
}

/// Liked Songs' picture: the purple square with a heart, as on lab.
struct OfflineLikedArt: View {
    var size: CGFloat = 24

    var body: some View {
        Rectangle().fill(Color(hex: 0x5B3CC4))
            .overlay(Image(systemName: "heart.fill").font(.system(size: size)).foregroundStyle(Color(hex: 0xE4DEF7)))
    }
}

/// The sixth card when there is more than fits: three covers stacked, how many more, See all.
struct OfflineMoreCard: View {
    let count: Int
    let covers: [OfflineStore.Song]
    @Environment(\.dot) private var dot

    var body: some View {
        HStack(spacing: 10) {
            ZStack(alignment: .topLeading) {
                ForEach(Array(covers.prefix(3).enumerated()), id: \.element.id) { k, song in
                    OfflineCover(song: song)
                        .frame(width: 40, height: 40)
                        .clipShape(RoundedRectangle(cornerRadius: 10, style: .continuous))
                        .overlay(RoundedRectangle(cornerRadius: 10, style: .continuous).stroke(dot.up, lineWidth: 2))
                        .shadow(color: .black.opacity(0.16), radius: 3, y: 2)
                        .offset(x: CGFloat(k) * 9, y: CGFloat(k) * 5)
                }
            }
            .frame(width: 58, height: 58, alignment: .topLeading)
            VStack(alignment: .leading, spacing: 2) {
                Text("\(count) more").font(.dot(16, bold: true)).foregroundStyle(dot.text)
                Text("See all").font(.dot(12)).foregroundStyle(dot.text2)
            }
            Spacer(minLength: 0)
            Image(systemName: "chevron.right").font(.system(size: 13, weight: .bold)).foregroundStyle(dot.text)
        }
        .padding(.leading, 8)
        .padding(.trailing, 12)
        .frame(height: 74)
        .background(DotRaised(radius: 20))
        .contentShape(Rectangle())
        .accessibilityElement(children: .ignore)
        .accessibilityLabel("\(count) more. See all")
    }
}

/// The + card while Your music has room left.
struct OfflineAddCard: View {
    @Environment(\.dot) private var dot

    var body: some View {
        HStack(spacing: 10) {
            Image(systemName: "plus").font(.system(size: 22, weight: .semibold)).foregroundStyle(dot.text)
                .frame(width: 58, height: 58).background(DotRecessed(radius: 14))
            VStack(alignment: .leading, spacing: 2) {
                Text("Add").font(.dot(16, bold: true)).foregroundStyle(dot.text)
                Text("Songs or a playlist").font(.dot(12)).foregroundStyle(dot.text2).lineLimit(2)
            }
            Spacer(minLength: 0)
        }
        .padding(8)
        .frame(height: 74)
        .background(RoundedRectangle(cornerRadius: 20, style: .continuous)
            .strokeBorder(dot.text2.opacity(0.6), style: StrokeStyle(lineWidth: 1.5, dash: [5, 4])))
        .contentShape(Rectangle())
    }
}

/// A section's name, with See all when there is a page behind it.
struct OfflineHeader: View {
    let title: String
    var link: OfflineRoute?
    @Environment(\.dot) private var dot

    var body: some View {
        HStack {
            Text(title).font(.dot(21, bold: true)).foregroundStyle(dot.text)
            Spacer()
            if let link {
                NavigationLink(value: link) {
                    HStack(spacing: 3) {
                        Text("See all").font(.dot(14))
                        Image(systemName: "chevron.right").font(.system(size: 11, weight: .bold))
                    }
                    .foregroundStyle(dot.text2)
                    .frame(minHeight: 44)
                    .contentShape(Rectangle())
                }
                .buttonStyle(DotPressStyle())
            }
        }
        .padding(.horizontal, 4)
        .padding(.bottom, -6)
    }
}

// MARK: Event (Christmas, Tết...): a dark line at the top of Library while one is on or coming

struct LibraryEventRow: View {
    let event: NewTab.Event
    @AppStorage("about.country") private var country = ""
    @AppStorage(NewSource.key) private var sourceRaw = NewSource.youtube.rawValue
    @Environment(\.dot) private var dot

    var body: some View {
        let source = NewSource(rawValue: sourceRaw) ?? .youtube
        let region = NewSource.region(country)
        NavigationLink(value: NewListRoute(kind: .event, source: source, region: region, arg: event.id, label: event.name)) {
            HStack(spacing: 12) {
                Image(systemName: "snowflake").font(.system(size: 15, weight: .semibold)).foregroundStyle(.white)
                    .frame(width: 36, height: 36).background(Circle().fill(Color(white: 0.17)))
                VStack(alignment: .leading, spacing: 1) {
                    Text("\(event.name) songs are on New").font(.dot(15, bold: true)).foregroundStyle(.white).lineLimit(1)
                    Text("\(event.when) · top songs in \(NewSource.countryName(region))")
                        .font(.dot(12)).foregroundStyle(.white.opacity(0.65)).lineLimit(1)
                }
                Spacer(minLength: 0)
                Image(systemName: "chevron.right").font(.system(size: 13, weight: .bold)).foregroundStyle(.white)
            }
            .padding(.horizontal, 14)
            .padding(.vertical, 10)
            .background(RoundedRectangle(cornerRadius: 20, style: .continuous).fill(Color(white: 0.055)))
            .contentShape(Rectangle())
        }
        .buttonStyle(DotPressStyle())
    }

    /// The first event New shows for this region, from the same answer New uses (RPC new_tab).
    static func load(account: AccountStore, source: NewSource, region: String) async -> NewTab.Event? {
        let event = await NewTabCache.load(account: account, source: source, region: region)?.events?.first
        Log.add(.net, "library: event line \(event?.id ?? "none") for \(region)")
        return event
    }
}

/// New's answer (RPC new_tab) kept for half an hour, for the pages outside New that read it: Library's event line
/// and Search's On New.
@MainActor
enum NewTabCache {
    private static var cached: [String: (at: Date, tab: NewTab)] = [:]

    static func load(account: AccountStore, source: NewSource, region: String) async -> NewTab? {
        let key = "\(source.rawValue)-\(region)"
        if let hit = cached[key], Date().timeIntervalSince(hit.at) < 1800 { return hit.tab }
        do {
            let data = try await account.api("rest/v1/rpc/new_tab", body: ["p_source": source.rawValue, "p_region": region])
            let answer = try NewTab.decoder.decode(NewTab.self, from: data)
            cached[key] = (Date(), answer)
            return answer
        } catch {
            Log.add(.net, "new_tab (outside New) failed: \(error.localizedDescription)")
            return nil
        }
    }
}

// MARK: Continue

/// The offline song played last, with how far it got; Play goes on from there.
struct OfflineContinueCard: View {
    @Environment(PlayerEngine.self) private var engine
    @Environment(\.dot) private var dot

    var body: some View {
        let stats = OfflineStats.shared
        if let id = stats.lastID, let song = OfflineStore.shared.song(id) {
            card(song, stats: stats)
        }
    }

    private func card(_ song: OfflineStore.Song, stats: OfflineStats) -> some View {
        let on = engine.current == song.id
        let position = on ? engine.position : stats.lastPosition
        let length = on ? engine.duration : (song.duration ?? 0)
        let done = length > 0 ? min(1, max(0, position / length)) : 0
        return Button { go(song, stats: stats) } label: {
            HStack(spacing: 14) {
                OfflineCover(song: song).frame(width: 72, height: 72)
                    .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
                VStack(alignment: .leading, spacing: 3) {
                    Text(on ? "Now playing" : "Continue").font(.dot(13)).foregroundStyle(dot.text2)
                    Text(song.title).font(.dot(18, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                    Text(song.artist).font(.dot(13)).foregroundStyle(dot.text2).lineLimit(1)
                    Capsule().fill(dot.dn).frame(height: 4)
                        .overlay(alignment: .leading) {
                            GeometryReader { g in Capsule().fill(dot.text).frame(width: g.size.width * done) }
                        }
                        .padding(.top, 5)
                }
                Image(systemName: on && engine.isPlaying ? "pause.fill" : "play.fill")
                    .font(.system(size: 18)).foregroundStyle(dot.bg)
                    .frame(width: 46, height: 46).background(Circle().fill(dot.text))
            }
            .padding(14)
            .background(DotRaised(radius: 26))
            .contentShape(Rectangle())
        }
        .buttonStyle(DotPressStyle())
        .accessibilityLabel("\(on ? "Now playing" : "Continue"): \(song.title), \(song.artist)")
    }

    private func go(_ song: OfflineStore.Song, stats: OfflineStats) {
        if engine.current == song.id {
            engine.togglePlay()
            return
        }
        let ids = OfflineStore.shared.songs.map(\.id)
        let at = stats.lastPosition
        engine.play(ids, start: ids.firstIndex(of: song.id) ?? 0)
        Log.add(.ui, "library: Continue")
        // back to where it stopped, once the song has loaded (not the last seconds: that would just end it)
        if at > 5, at < (song.duration ?? .infinity) - 5 {
            Task {
                try? await Task.sleep(for: .milliseconds(700))
                if engine.current == song.id { engine.seek(to: at) }
            }
        }
    }
}

// MARK: Recently added

struct OfflineRecentRow: View {
    let importAction: () -> Void
    @Environment(PlayerEngine.self) private var engine
    @Environment(\.dot) private var dot

    var body: some View {
        let songs = Array(OfflineStore.shared.songs.sorted { $0.added > $1.added }.prefix(10))
        VStack(alignment: .leading, spacing: 12) {
            OfflineHeader(title: "Recently added", link: .all)
            ScrollView(.horizontal) {
                LazyHStack(alignment: .top, spacing: 10) {
                    ForEach(Array(songs.enumerated()), id: \.element.id) { k, song in
                        Button { engine.play(songs.map(\.id), start: k) } label: { tile(song) }
                            .buttonStyle(DotPressStyle())
                    }
                    Button(action: importAction) { importTile }
                        .buttonStyle(DotPressStyle())
                        .accessibilityLabel("Import music from Files")
                }
                .padding(.horizontal, 18)
                .padding(.vertical, 2)
            }
            .scrollIndicators(.hidden)
            .padding(.horizontal, -18)
        }
    }

    private func tile(_ song: OfflineStore.Song) -> some View {
        VStack(alignment: .leading, spacing: 6) {
            OfflineCover(song: song).frame(width: 128, height: 128)
                .clipShape(RoundedRectangle(cornerRadius: 18, style: .continuous))
            Text(song.title).font(.dot(15, bold: true)).foregroundStyle(dot.text).lineLimit(1)
            Text(song.artist).font(.dot(13)).foregroundStyle(dot.text2).lineLimit(1)
        }
        .frame(width: 128, alignment: .leading)
    }

    private var importTile: some View {
        VStack(alignment: .leading, spacing: 6) {
            RoundedRectangle(cornerRadius: 18, style: .continuous)
                .strokeBorder(dot.text2.opacity(0.6), style: StrokeStyle(lineWidth: 1.5, dash: [5, 4]))
                .frame(width: 128, height: 128)
                .overlay(Image(systemName: "plus").font(.system(size: 28, weight: .semibold)).foregroundStyle(dot.text))
            Text("Import").font(.dot(15, bold: true)).foregroundStyle(dot.text)
            Text("From Files").font(.dot(13)).foregroundStyle(dot.text2)
        }
        .frame(width: 128, alignment: .leading)
    }
}

// MARK: Most played

/// One row of Most played: rank, cover, name, and a number on the right.
struct OfflineRankRow: View {
    let rank: Int
    let song: OfflineStore.Song
    let trailing: String
    var trailingSub: String?
    @Environment(\.dot) private var dot

    var body: some View {
        HStack(spacing: 12) {
            Text("\(rank)").font(.dot(rank < 4 ? 21 : 16, bold: true))
                .foregroundStyle(rank == 1 ? dot.red : dot.text)
                .frame(width: 28)
            OfflineCover(song: song).frame(width: 50, height: 50)
                .clipShape(RoundedRectangle(cornerRadius: 10, style: .continuous))
            VStack(alignment: .leading, spacing: 2) {
                Text(song.title).font(.dot(16, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                Text(song.artist).font(.dot(13)).foregroundStyle(dot.text2).lineLimit(1)
            }
            Spacer(minLength: 0)
            VStack(alignment: .trailing, spacing: 0) {
                Text(trailing).font(.dot(14, bold: trailingSub != nil)).foregroundStyle(trailingSub != nil ? dot.text : dot.text2)
                    .monospacedDigit()
                if let trailingSub { Text(trailingSub).font(.dot(11)).foregroundStyle(dot.text2) }
            }
        }
        .padding(.vertical, 6)
        .padding(.horizontal, 8)
        .contentShape(Rectangle())
    }
}

/// Library's three most played offline songs this week (all time when the week has none yet).
struct OfflineMostPlayedPreview: View {
    @Environment(PlayerEngine.self) private var engine
    @Environment(\.dot) private var dot

    var body: some View {
        let stats = OfflineStats.shared
        let week = stats.top(.week, limit: 3)
        let top = week.isEmpty ? stats.top(.all, limit: 3) : week
        let songs = top.compactMap { OfflineStore.shared.song($0.id) }
        if !songs.isEmpty {
            VStack(alignment: .leading, spacing: 12) {
                OfflineHeader(title: "Most played", link: .mostPlayed)
                VStack(spacing: 0) {
                    ForEach(Array(songs.enumerated()), id: \.element.id) { k, song in
                        Button { engine.play(songs.map(\.id), start: k) } label: {
                            OfflineRankRow(rank: k + 1, song: song, trailing: song.duration.map { Core.clock($0) } ?? "")
                        }
                        .buttonStyle(DotPressStyle())
                    }
                }
                .padding(6)
                .background(DotRaised(radius: 24))
            }
        }
    }
}

// MARK: Your music (See all, 12 more)

/// Everything in Offline music: Liked Songs, the playlists and the songs, with search, All / Playlists / Songs, and
/// an order. Songs drag onto each other and onto playlists here too.
struct OfflineAllView: View {
    @Environment(\.dot) private var dot
    @Environment(\.dismiss) private var dismiss
    @State private var query = ""
    @State private var filter = OfflineFilter.all
    @AppStorage("offline.all.sort") private var sortRaw = OfflineSort.recent.rawValue
    @State private var dragging = false
    @State private var visible: CGRect = .zero

    private var store: OfflineStore { OfflineStore.shared }
    private var sort: OfflineSort { OfflineSort(rawValue: sortRaw) ?? .recent }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
                top
                search
                chips
                order
                OfflineSection(layout: .columns, alphabetical: false, query: query, visible: visible,
                               dragging: $dragging, full: filter, sort: sort)
            }
            .padding(.horizontal, 18)
            .padding(.bottom, dockClearance)
        }
        .scrollIndicators(.hidden)
        .scrollDisabled(dragging)
        .onGeometryChange(for: CGRect.self) { $0.frame(in: .global) } action: { visible = $0 }
        .dockCollapsesOnScroll()
        .themePage()
        .toolbar(.hidden, for: .navigationBar)
    }

    private var top: some View {
        HStack {
            DotRoundButton(symbol: "chevron.left", label: "Back") { dismiss() }
            Spacer()
            Text("Your music").font(.dot(22, bold: true)).foregroundStyle(dot.text)
            Spacer()
            DotRoundButton(symbol: "plus", label: "Import music from Files") { store.askImport = true }
        }
        .padding(.top, 6)
    }

    private var search: some View {
        HStack(spacing: 10) {
            Image(systemName: "magnifyingglass").font(.system(size: 17, weight: .semibold)).foregroundStyle(dot.text)
            TextField("Search your music", text: $query).font(.dot(16)).foregroundStyle(dot.text)
                .textInputAutocapitalization(.never).autocorrectionDisabled()
            if !query.isEmpty {
                Button { query = "" } label: {
                    Image(systemName: "xmark.circle.fill").foregroundStyle(dot.text2)
                }
                .accessibilityLabel("Clear search")
            }
        }
        .padding(.horizontal, 16)
        .frame(height: 50)
        .background(DotRaised(radius: 25))
    }

    private var chips: some View {
        HStack(spacing: 8) {
            ForEach(OfflineFilter.allCases) { item in
                let on = item == filter
                Button {
                    UISelectionFeedbackGenerator().selectionChanged()
                    withAnimation(.easeOut(duration: 0.18)) { filter = item }
                } label: {
                    HStack(spacing: 6) {
                        Text(item.label).font(.dot(14, bold: true))
                        Text("\(count(item))").font(.dot(14)).opacity(0.6)
                    }
                    .foregroundStyle(on ? dot.bg : dot.text)
                    .padding(.horizontal, 14)
                    .frame(height: 38)
                    .background { if on { Capsule().fill(dot.text) } else { DotRaised(radius: 19) } }
                }
                .buttonStyle(DotPressStyle())
                .accessibilityAddTraits(on ? .isSelected : [])
            }
            Spacer(minLength: 0)
        }
    }

    private func count(_ filter: OfflineFilter) -> Int {
        switch filter {
        case .all: 1 + store.lists.count + store.loose.count
        case .playlists: 1 + store.lists.count
        case .songs: store.songs.count
        }
    }

    private var order: some View {
        Menu {
            Picker("Order", selection: $sortRaw) {
                ForEach(OfflineSort.allCases) { Text($0.label).tag($0.rawValue) }
            }
        } label: {
            HStack(spacing: 4) {
                Text(sort.label).font(.dot(14, bold: true))
                Image(systemName: "chevron.down").font(.system(size: 11, weight: .bold))
            }
            .foregroundStyle(dot.text)
            .frame(minHeight: 36)
            .padding(.horizontal, 4)
            .contentShape(Rectangle())
        }
        .accessibilityLabel("Order: \(sort.label)")
    }
}

// MARK: Most played page

struct OfflineMostPlayedView: View {
    private struct Ranked {
        let song: OfflineStore.Song
        let count: Int
    }

    @Environment(PlayerEngine.self) private var engine
    @Environment(\.dot) private var dot
    @Environment(\.dismiss) private var dismiss
    @State private var period = OfflineStats.Period.week
    @State private var sharingWeek = false
    @Environment(AppModel.self) private var model

    var body: some View {
        let stats = OfflineStats.shared
        let top = stats.top(period, limit: 10)
        let songs = top.compactMap { item in OfflineStore.shared.song(item.id).map { Ranked(song: $0, count: item.count) } }
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
                HStack {
                    DotRoundButton(symbol: "chevron.left", label: "Back") { dismiss() }
                    Spacer()
                    Text("Most played").font(.dot(22, bold: true)).foregroundStyle(dot.text)
                    Spacer()
                    DotRoundButton(symbol: "square.and.arrow.up", label: "Share my week") { sharingWeek = true }
                }
                .padding(.top, 6)
                periods
                Text(caption(plays: top.reduce(0) { $0 + $1.count })).font(.dot(13)).foregroundStyle(dot.text2).padding(.horizontal, 4)
                if songs.isEmpty {
                    Text("Nothing played for 30 seconds or more yet.")
                        .font(.dot(16)).foregroundStyle(dot.text2)
                        .frame(maxWidth: .infinity, minHeight: 160)
                } else {
                    buttons(songs.map { $0.song.id })
                    VStack(spacing: 0) {
                        ForEach(Array(songs.enumerated()), id: \.offset) { k, item in
                            Button { engine.play(songs.map { $0.song.id }, start: k) } label: {
                                OfflineRankRow(rank: k + 1, song: item.song, trailing: "\(item.count)",
                                               trailingSub: item.count == 1 ? "play" : "plays")
                            }
                            .buttonStyle(DotPressStyle())
                        }
                    }
                    .padding(6)
                    .background(DotRaised(radius: 24))
                }
                Text("Counted when a song plays for 30 seconds or more.")
                    .font(.dot(12)).foregroundStyle(dot.text2)
                    .frame(maxWidth: .infinity)
                    .padding(.top, 4)
            }
            .padding(.horizontal, 18)
            .padding(.bottom, dockClearance)
        }
        .scrollIndicators(.hidden)
        .dockCollapsesOnScroll()
        .themePage()
        .toolbar(.hidden, for: .navigationBar)
        .sheet(isPresented: $sharingWeek) { ShareWeekSheet().zyx(model).presentationDetents([.large]) }
    }

    private var periods: some View {
        HStack(spacing: 0) {
            ForEach(OfflineStats.Period.allCases) { item in
                let on = item == period
                Button {
                    UISelectionFeedbackGenerator().selectionChanged()
                    withAnimation(.easeOut(duration: 0.18)) { period = item }
                } label: {
                    Text(item.label).font(.dot(14, bold: on)).foregroundStyle(on ? dot.text : dot.text2)
                        .frame(maxWidth: .infinity, minHeight: 38)
                        .background { if on { DotRecessed(radius: 19) } }
                        .contentShape(Rectangle())
                }
                .buttonStyle(DotPressStyle())
                .accessibilityAddTraits(on ? .isSelected : [])
            }
        }
        .padding(4)
        .background(DotRaised(radius: 23))
    }

    private func caption(plays: Int) -> String {
        let count = plays == 1 ? "1 play" : "\(plays) plays"
        guard period != .all else { return "\(count) on this iPhone" }
        let f = DateFormatter()
        f.setLocalizedDateFormatFromTemplate("MMM d")
        return "\(f.string(from: OfflineStats.start(of: period))) – \(f.string(from: Date())) · \(count)"
    }

    private func buttons(_ ids: [String]) -> some View {
        HStack(spacing: 10) {
            Button { engine.play(ids) } label: {
                HStack(spacing: 8) {
                    Image(systemName: "play.fill").font(.system(size: 15))
                    Text(ids.count == 1 ? "Play" : "Play top \(ids.count)").font(.dot(17, bold: true))
                }
                .foregroundStyle(dot.bg)
                .frame(maxWidth: .infinity).frame(height: 52)
                .background(Capsule().fill(dot.text))
            }
            Button { engine.play(ids.shuffled()) } label: {
                Image(systemName: "shuffle").font(.system(size: 17, weight: .semibold)).foregroundStyle(dot.text)
                    .frame(width: 52, height: 52).background(DotRaised(radius: 26))
            }
            .accessibilityLabel("Shuffle")
        }
        .buttonStyle(DotPressStyle())
    }
}
