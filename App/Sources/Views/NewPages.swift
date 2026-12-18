import SwiftUI

// The pages behind the New tab: one See all page per section, each with its own layout (mock boards 17-22), and the
// artist page (board 23). Lists load 20 at a time from the RPC new_list as the user scrolls to the end.

enum NewListKind: String, Hashable {
    case songs, artists, rising, newToday = "new", world, shared
    case fresh, albums, videos, playlists, genre, event

    /// These lists exist on Apple Music only, so their songs open there whatever New reads.
    var appleOnly: Bool { [.fresh, .albums, .videos, .playlists, .genre, .event, .artists].contains(self) }
}

struct NewListRoute: Hashable {
    let kind: NewListKind
    let source: NewSource
    let region: String
    /// The genre name or event id for .genre and .event, and the name to show for it.
    var arg: String? = nil
    var label: String? = nil

    /// What the RPC new_list calls this list.
    var serverKind: String {
        switch kind {
        case .genre: "genre:\(arg ?? "")"
        case .event: "event:\(arg ?? "")"
        default: kind.rawValue
        }
    }
}

struct NewArtistRoute: Hashable, Identifiable {
    let name: String
    let appleId: String?
    var id: String { name }
}

// MARK: See all

struct NewListView: View {
    let route: NewListRoute
    @Environment(AccountStore.self) private var account
    @Environment(\.dot) private var dot
    @State private var songs: [NewTab.Song] = []
    @State private var artists: [NewTab.Artist] = []
    @State private var shared: [NewTab.Shared] = []
    @State private var world: [NewTab.World] = []
    @State private var eventSongs: [NewTab.EventSong] = []
    @State private var event: NewTab.Event?
    @State private var loading = false
    @State private var done = false
    @State private var failed = false
    @State private var picked: NewPick?
    @State private var artist: NewArtistRoute?

    private static let page = 20

    var body: some View {
        ScrollView {
            LazyVStack(alignment: .leading, spacing: 16) {
                DotHeader(title: heading, showsBack: true)
                Text(subheading).font(.dot(14)).foregroundStyle(dot.text2).padding(.top, -10)
                content
                footer
            }
            .padding(.horizontal, 18)
            .padding(.bottom, dockClearance)
        }
        .scrollIndicators(.hidden)
        .themePage()
        .toolbar(.hidden, for: .navigationBar)
        .task { await more() }
        .newSongSheet($picked, artist: $artist)
    }

    private var country: String { NewSource.countryName(route.region) }

    private var heading: String {
        switch route.kind {
        case .songs: "Top songs"
        case .artists: "Top artists"
        case .rising: "Rising fast"
        case .newToday: "New today"
        case .world: "#1 around the world"
        case .shared: "Most shared on ZYX"
        case .fresh: "Fresh this week"
        case .albums: "Top albums"
        case .videos: "Top music videos"
        case .playlists: "Top playlists"
        case .genre: route.label ?? "Genre"
        case .event: route.label ?? "This season"
        }
    }

    private var pickSource: NewSource { route.kind.appleOnly ? .apple : route.source }

    private var subheading: String {
        switch route.kind {
        case .songs: "\(country) · \(route.source.chartName)"
        case .artists: "\(country) · most songs on Apple Music's top 100"
        case .rising: "\(country) · biggest climbs since yesterday"
        case .newToday: "\(country) · just entered the chart"
        case .world: "\(world.count) countries · \(route.source.chartName)"
        case .shared: "From the Feed this week"
        case .fresh: "\(country) · released in the last two weeks · Apple Music"
        case .albums, .videos, .playlists: "\(country) · Apple Music"
        case .genre: "\(country) · on today's Apple Music top 100"
        case .event: [event?.when, "\(country) first, then the world · Apple Music"].compactMap { $0 }.joined(separator: " · ")
        }
    }

    @ViewBuilder private var content: some View {
        switch route.kind {
        case .songs: songsPage
        case .artists: artistsPage
        case .rising: risingPage
        case .newToday: newPage
        case .world: worldPage
        case .shared: sharedPage
        case .fresh, .genre: plainPage
        case .albums, .playlists: gridPage(wide: false)
        case .videos: gridPage(wide: true)
        case .event: eventPage
        }
    }

    /// Loads the next 20 when the end of the list comes into view; at the end, a line that says so.
    @ViewBuilder private var footer: some View {
        if failed {
            Button("Couldn't load. Try again") { failed = false; Task { await more() } }
                .font(.dot(15, bold: true)).foregroundStyle(dot.text)
                .frame(maxWidth: .infinity, minHeight: 52)
        } else if !done {
            HStack(spacing: 10) {
                ProgressView()
                Text("Loading 20 more").font(.dot(15)).foregroundStyle(dot.text2)
            }
            .frame(maxWidth: .infinity, minHeight: 52)
            .onAppear { Task { await more() } }
        } else if route.kind == .songs, songs.count > 3 {
            VStack(alignment: .leading, spacing: 4) {
                Text("That's the top \(songs.count) for \(country)").font(.dot(18, bold: true)).foregroundStyle(dot.text)
                Text("The chart stops here. See what's #1 in other countries:").font(.dot(14)).foregroundStyle(dot.text2)
                NavigationLink(value: NewListRoute(kind: .world, source: route.source, region: route.region)) {
                    Text("#1 around the world").font(.dot(16, bold: true)).foregroundStyle(dot.text)
                        .frame(maxWidth: .infinity, minHeight: 44).background(DotRecessed(radius: 22))
                }
                .buttonStyle(DotPressStyle())
                .padding(.top, 6)
            }
            .padding(16)
            .background(DotRaised(radius: 22))
        }
    }

    // MARK: Top songs: #1 poster, #2-#3 side by side, then the list

    @ViewBuilder private var songsPage: some View {
        if let first = songs.first {
            Button { picked = NewPick(first, source: route.source) } label: { poster(first) }
                .buttonStyle(DotPressStyle())
        }
        if songs.count > 1 {
            HStack(alignment: .top, spacing: 10) {
                ForEach(songs.dropFirst().prefix(2)) { song in
                    Button { picked = NewPick(song, source: route.source) } label: { pairCard(song) }
                        .buttonStyle(DotPressStyle())
                }
            }
        }
        ForEach(songs.dropFirst(3)) { song in
            Button { picked = NewPick(song, source: route.source) } label: {
                NewListRow(rank: song.rank, art: song.artworkURL, round: false, title: song.title,
                           sub: song.artist ?? "", change: song.change)
            }
            .buttonStyle(DotPressStyle())
        }
    }

    private func poster(_ song: NewTab.Song) -> some View {
        VStack(alignment: .leading, spacing: 12) {
            RemoteImage(url: song.artworkURL, radius: 20).frame(height: 250)
            HStack(alignment: .lastTextBaseline, spacing: 14) {
                Text("1").font(.dot(88, bold: true)).foregroundStyle(dot.text)
                VStack(alignment: .leading, spacing: 2) {
                    Text(song.title).font(.dot(24, bold: true)).foregroundStyle(dot.text).lineLimit(2)
                    Text(NewSource.byline(song)).font(.dot(15)).foregroundStyle(dot.text2).lineLimit(1)
                }
            }
            .padding(.horizontal, 6)
        }
        .padding(10)
        .background(DotRaised(radius: 28))
    }

    private func pairCard(_ song: NewTab.Song) -> some View {
        VStack(alignment: .leading, spacing: 8) {
            RemoteImage(url: song.artworkURL, radius: 14).aspectRatio(1, contentMode: .fit)
            HStack(alignment: .lastTextBaseline, spacing: 8) {
                Text("\(song.rank)").font(.dot(44, bold: true)).foregroundStyle(dot.text)
                VStack(alignment: .leading, spacing: 0) {
                    Text(song.title).font(.dot(15, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                    Text(song.artist ?? "").font(.dot(13)).foregroundStyle(dot.text2).lineLimit(1)
                }
            }
            .padding(.horizontal, 4)
        }
        .padding(8)
        .frame(maxWidth: .infinity)
        .background(DotRaised(radius: 22))
    }

    // MARK: Top artists: #1 in the spotlight

    @ViewBuilder private var artistsPage: some View {
        if let first = artists.first {
            NavigationLink(value: NewArtistRoute(name: first.name, appleId: first.artistId)) { spotlight(first) }
                .buttonStyle(DotPressStyle())
        }
        if artists.count > 1 {
            HStack(alignment: .top, spacing: 10) {
                ForEach(Array(artists.dropFirst().prefix(2).enumerated()), id: \.offset) { index, artist in
                    NavigationLink(value: NewArtistRoute(name: artist.name, appleId: artist.artistId)) {
                        artistCard(artist, rank: index + 2)
                    }
                    .buttonStyle(DotPressStyle())
                }
            }
        }
        ForEach(Array(artists.dropFirst(3).enumerated()), id: \.offset) { index, artist in
            NavigationLink(value: NewArtistRoute(name: artist.name, appleId: artist.artistId)) {
                NewListRow(rank: index + 4, art: artist.artworkURL, round: true, title: artist.name,
                           sub: "\(artist.songs) songs in top 100 · best #\(artist.best)")
            }
            .buttonStyle(DotPressStyle())
        }
    }

    private func spotlight(_ artist: NewTab.Artist) -> some View {
        VStack(spacing: 10) {
            ZStack(alignment: .topTrailing) {
                RemoteImage(url: artist.artworkURL, radius: 80)
                    .frame(width: 160, height: 160)
                    .padding(6)
                    .overlay(Circle().stroke(dot.text, lineWidth: 2))
                Text("1").font(.dot(20, bold: true)).foregroundStyle(dot.bg)
                    .frame(width: 44, height: 44).background(Circle().fill(dot.text))
            }
            Text(artist.name).font(.dot(30, bold: true)).foregroundStyle(dot.text).multilineTextAlignment(.center)
            HStack(spacing: 8) {
                stat("\(artist.songs)", "songs in top 100")
                stat("#\(artist.best)", "highest song")
            }
            VStack(spacing: 6) {
                ForEach(artist.titles?.prefix(3).map { $0 } ?? [], id: \.id) { song in
                    HStack(spacing: 10) {
                        Text("#\(song.rank)").font(.dot(14, bold: true)).foregroundStyle(dot.text2).frame(width: 36, alignment: .leading)
                        RemoteImage(url: song.artworkURL, radius: 8).frame(width: 36, height: 36)
                        Text(song.title).font(.dot(15, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                        Spacer(minLength: 0)
                    }
                }
            }
            .padding(.top, 4)
        }
        .padding(.horizontal, 18)
        .padding(.vertical, 20)
        .frame(maxWidth: .infinity)
        .background(DotRaised(radius: 32))
    }

    private func stat(_ value: String, _ label: String) -> some View {
        VStack(spacing: 0) {
            Text(value).font(.dot(20, bold: true)).foregroundStyle(dot.text)
            Text(label).font(.dot(12)).foregroundStyle(dot.text2)
        }
        .padding(.horizontal, 12)
        .padding(.vertical, 8)
        .background(DotRecessed(radius: 16))
    }

    private func artistCard(_ artist: NewTab.Artist, rank: Int) -> some View {
        VStack(spacing: 6) {
            ZStack(alignment: .topTrailing) {
                RemoteImage(url: artist.artworkURL, radius: 48).frame(width: 96, height: 96)
                Text("\(rank)").font(.dot(14, bold: true)).foregroundStyle(dot.bg)
                    .frame(width: 30, height: 30).background(Circle().fill(dot.text))
            }
            Text(artist.name).font(.dot(17, bold: true)).foregroundStyle(dot.text).lineLimit(1)
            Text("\(artist.songs) songs in top 100").font(.dot(13)).foregroundStyle(dot.text2)
        }
        .padding(14)
        .frame(maxWidth: .infinity)
        .background(DotRaised(radius: 24))
    }

    // MARK: Rising fast: the climb is the headline

    @ViewBuilder private var risingPage: some View {
        if let first = songs.first {
            Button { picked = NewPick(first, source: route.source) } label: {
                HStack(spacing: 14) {
                    RemoteImage(url: first.artworkURL, radius: 18).frame(width: 120, height: 120)
                    VStack(alignment: .leading, spacing: 4) {
                        Text("+\(first.change ?? 0)").font(.dot(64, bold: true)).foregroundStyle(Color(hex: 0x2F7D4B))
                        Text(first.title).font(.dot(20, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                        Text(climb(first)).font(.dot(14)).foregroundStyle(dot.text2).lineLimit(1)
                    }
                    Spacer(minLength: 0)
                }
                .padding(16)
                .background(DotRaised(radius: 28))
            }
            .buttonStyle(DotPressStyle())
        }
        ForEach(songs.dropFirst()) { song in
            Button { picked = NewPick(song, source: route.source) } label: {
                HStack(spacing: 12) {
                    Text("+\(song.change ?? 0)").font(.dot(24, bold: true)).foregroundStyle(Color(hex: 0x2F7D4B))
                        .frame(width: 60, alignment: .trailing)
                    RemoteImage(url: song.artworkURL, radius: 10).frame(width: 46, height: 46)
                    VStack(alignment: .leading, spacing: 2) {
                        Text(song.title).font(.dot(16, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                        Text(climb(song)).font(.dot(13)).foregroundStyle(dot.text2).lineLimit(1)
                    }
                    Spacer(minLength: 0)
                }
                .padding(8)
                .background(DotRaised(radius: 16))
            }
            .buttonStyle(DotPressStyle())
        }
    }

    private func climb(_ song: NewTab.Song) -> String {
        let from = song.from.map { "#\($0) → " } ?? ""
        return "\(song.artist ?? "") · \(from)#\(song.rank)"
    }

    // MARK: New today: highest debut first

    @ViewBuilder private var newPage: some View {
        if let first = songs.first {
            Button { picked = NewPick(first, source: route.source) } label: {
                ZStack(alignment: .bottom) {
                    RemoteImage(url: first.artworkURL, radius: 28).frame(height: 300)
                    HStack {
                        VStack(alignment: .leading, spacing: 0) {
                            Text("Highest debut").font(.dot(13)).foregroundStyle(dot.text2)
                            Text(first.title).font(.dot(20, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                            Text(first.artist ?? "").font(.dot(14)).foregroundStyle(dot.text2).lineLimit(1)
                        }
                        Spacer(minLength: 8)
                        VStack(alignment: .trailing, spacing: 0) {
                            Text("in at").font(.dot(13)).foregroundStyle(dot.text2)
                            Text("#\(first.rank)").font(.dot(34, bold: true)).foregroundStyle(dot.text)
                        }
                    }
                    .padding(.horizontal, 14)
                    .padding(.vertical, 12)
                    .background(RoundedRectangle(cornerRadius: 20).fill(dot.bg.opacity(0.94)))
                    .padding(12)
                }
            }
            .buttonStyle(DotPressStyle())
        }
        LazyVGrid(columns: [GridItem(.flexible(), spacing: 10), GridItem(.flexible(), spacing: 10)], spacing: 10) {
            ForEach(songs.dropFirst()) { song in
                Button { picked = NewPick(song, source: route.source) } label: {
                    VStack(alignment: .leading, spacing: 6) {
                        RemoteImage(url: song.artworkURL, radius: 14).aspectRatio(1, contentMode: .fit)
                        Text(song.title).font(.dot(15, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                        Text("in at #\(song.rank) · \(song.artist ?? "")").font(.dot(13)).foregroundStyle(dot.text2).lineLimit(1)
                    }
                    .padding(8)
                    .background(DotRaised(radius: 20))
                }
                .buttonStyle(DotPressStyle())
            }
        }
    }

    // MARK: #1 around the world: your country, then by continent

    @ViewBuilder private var worldPage: some View {
        if let mine = world.first(where: { $0.region == route.region }) {
            Button { picked = NewPick(mine, source: route.source) } label: {
                HStack(spacing: 14) {
                    RemoteImage(url: mine.artworkURL, radius: 18).frame(width: 110, height: 110)
                    VStack(alignment: .leading, spacing: 2) {
                        Text("#1 where you are · \(country)").font(.dot(13)).foregroundStyle(dot.text2)
                        Text(mine.title).font(.dot(21, bold: true)).foregroundStyle(dot.text).lineLimit(2)
                        Text(mine.artist ?? "").font(.dot(14)).foregroundStyle(dot.text2).lineLimit(1)
                    }
                    Spacer(minLength: 0)
                }
                .padding(12)
                .background(DotRaised(radius: 28))
            }
            .buttonStyle(DotPressStyle())
        }
        ForEach(NewContinent.allCases, id: \.self) { continent in
            let items = world.filter { NewContinent.of($0.region) == continent && $0.region != route.region }
                .sorted { NewSource.countryName($0.region) < NewSource.countryName($1.region) }
            if !items.isEmpty {
                VStack(alignment: .leading, spacing: 10) {
                    HStack(alignment: .lastTextBaseline) {
                        Text(continent.rawValue).font(.dot(22, bold: true)).foregroundStyle(dot.text)
                        Spacer()
                        Text("\(items.count) countries").font(.dot(14)).foregroundStyle(dot.text2)
                    }
                    LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: 8), count: 3), spacing: 8) {
                        ForEach(items, id: \.region) { item in
                            Button { picked = NewPick(item, source: route.source) } label: { worldTile(item) }
                                .buttonStyle(DotPressStyle())
                        }
                    }
                }
            }
        }
    }

    private func worldTile(_ item: NewTab.World) -> some View {
        VStack(alignment: .leading, spacing: 6) {
            Text(NewSource.countryName(item.region)).font(.dot(12, bold: true)).foregroundStyle(dot.text2).lineLimit(1)
            RemoteImage(url: item.artworkURL, radius: 12).aspectRatio(1, contentMode: .fit)
            Text(item.title).font(.dot(14, bold: true)).foregroundStyle(dot.text).lineLimit(1)
            Text(item.artist ?? "").font(.dot(12)).foregroundStyle(dot.text2).lineLimit(1)
        }
        .padding(8)
        .background(DotRaised(radius: 18))
    }

    // MARK: Most shared on ZYX

    @ViewBuilder private var sharedPage: some View {
        if let first = shared.first {
            Button { picked = NewPick(first) } label: {
                VStack(alignment: .leading, spacing: 12) {
                    HStack(spacing: 14) {
                        RemoteImage(url: first.artworkURL, radius: 16).frame(width: 96, height: 96)
                        VStack(alignment: .leading, spacing: 2) {
                            Text(first.title ?? "").font(.dot(22, bold: true)).foregroundStyle(dot.text).lineLimit(2)
                            Text(first.artist ?? "").font(.dot(14)).foregroundStyle(dot.text2).lineLimit(1)
                        }
                        Spacer(minLength: 0)
                    }
                    HStack(alignment: .lastTextBaseline, spacing: 8) {
                        Text("\(first.shares)").font(.dot(56, bold: true)).foregroundStyle(dot.text)
                        Text(first.shares == 1 ? "share this week" : "shares this week").font(.dot(16)).foregroundStyle(dot.text2)
                    }
                    Text("Shared songs open in YouTube Music").font(.dot(14)).foregroundStyle(dot.text2)
                        .padding(.horizontal, 12).padding(.vertical, 10)
                        .frame(maxWidth: .infinity, alignment: .leading)
                        .background(DotRecessed(radius: 16))
                }
                .padding(16)
                .background(DotRaised(radius: 28))
            }
            .buttonStyle(DotPressStyle())
        }
        ForEach(Array(shared.dropFirst().enumerated()), id: \.offset) { index, item in
            Button { picked = NewPick(item) } label: {
                HStack(spacing: 12) {
                    Text("\(index + 2)").font(.dot(15, bold: true)).foregroundStyle(dot.text2).frame(width: 28)
                    RemoteImage(url: item.artworkURL, radius: 10).frame(width: 46, height: 46)
                    VStack(alignment: .leading, spacing: 2) {
                        Text(item.title ?? "").font(.dot(16, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                        Text(item.artist ?? "").font(.dot(13)).foregroundStyle(dot.text2).lineLimit(1)
                    }
                    Spacer(minLength: 0)
                    VStack(alignment: .trailing, spacing: 0) {
                        Text("\(item.shares)").font(.dot(18, bold: true)).foregroundStyle(dot.text)
                        Text("shares").font(.dot(11)).foregroundStyle(dot.text2)
                    }
                    .padding(.trailing, 10)
                }
                .padding(6)
                .background(DotRaised(radius: 16))
            }
            .buttonStyle(DotPressStyle())
        }
    }

    // MARK: Fresh, genre: the list with dates

    @ViewBuilder private var plainPage: some View {
        ForEach(songs) { song in
            Button { picked = NewPick(song, source: pickSource) } label: {
                NewListRow(rank: song.rank, art: song.artworkURL, round: false, title: song.title,
                           sub: [song.artist, NewSource.released(song.releaseDate)].compactMap { $0 }.joined(separator: " · "),
                           change: song.change)
            }
            .buttonStyle(DotPressStyle())
        }
    }

    // MARK: Albums, playlists (squares), music videos (wide)

    @ViewBuilder private func gridPage(wide: Bool) -> some View {
        LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: 10), count: wide ? 1 : 2), spacing: 10) {
            ForEach(songs) { item in
                Button { picked = NewPick(item, source: .apple) } label: {
                    VStack(alignment: .leading, spacing: 6) {
                        RemoteImage(url: item.artworkURL, radius: 14).aspectRatio(wide ? 16 / 9 : 1, contentMode: .fit)
                        HStack(alignment: .lastTextBaseline, spacing: 8) {
                            Text("\(item.rank)").font(.dot(item.rank <= 3 ? 34 : 18, bold: true)).foregroundStyle(dot.text)
                            VStack(alignment: .leading, spacing: 0) {
                                Text(item.title).font(.dot(15, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                                Text(item.artist ?? "").font(.dot(13)).foregroundStyle(dot.text2).lineLimit(1)
                            }
                        }
                        .padding(.horizontal, 4)
                    }
                    .padding(8)
                    .background(DotRaised(radius: 20))
                }
                .buttonStyle(DotPressStyle())
            }
        }
    }

    // MARK: Event (layout A): most played as the poster, the fastest climber under it, new songs, then the top list

    @ViewBuilder private var eventPage: some View {
        if let first = eventSongs.first {
            Button { picked = NewPick(first) } label: { eventPoster(first) }
                .buttonStyle(DotPressStyle())
        }
        if let climber = event?.climber {
            Button { picked = NewPick(climber, source: .apple) } label: {
                HStack(spacing: 12) {
                    RemoteImage(url: climber.artworkURL, radius: 10).frame(width: 52, height: 52)
                    VStack(alignment: .leading, spacing: 2) {
                        Text("Climbing fastest").font(.dot(13)).foregroundStyle(dot.text2)
                        Text(climber.title).font(.dot(16, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                        Text(climb(climber)).font(.dot(13)).foregroundStyle(dot.text2).lineLimit(1)
                    }
                    Spacer(minLength: 0)
                    Text("+\(climber.change ?? 0)").font(.dot(26, bold: true)).foregroundStyle(Color(hex: 0x2F7D4B))
                        .padding(.trailing, 6)
                }
                .padding(8)
                .background(DotRaised(radius: 18))
            }
            .buttonStyle(DotPressStyle())
        }
        let fresh = event?.fresh ?? []
        if !fresh.isEmpty { freshShelf("New this season", Array(fresh.prefix(6))) }
        if eventSongs.count > 1 {
            DotSectionTitle(text: "Top songs this season").padding(.top, 6)
        }
        ForEach(Array(eventSongs.dropFirst().enumerated()), id: \.element.id) { index, song in
            Button { picked = NewPick(song) } label: {
                NewListRow(rank: index + 2, art: song.artworkURL, round: false, title: song.title, sub: eventLine(song))
            }
            .buttonStyle(DotPressStyle())
            // the rest of the season's new songs, mixed into the list so it does not read as one long chart
            if index == 7, fresh.count > 6 { freshShelf("Also new", Array(fresh.dropFirst(6).prefix(6))) }
        }
    }

    private func eventPoster(_ song: NewTab.EventSong) -> some View {
        VStack(alignment: .leading, spacing: 12) {
            RemoteImage(url: song.artworkURL, radius: 20).frame(height: 250)
            HStack(alignment: .lastTextBaseline, spacing: 14) {
                Text("1").font(.dot(88, bold: true)).foregroundStyle(dot.text)
                VStack(alignment: .leading, spacing: 2) {
                    Text("Most played this season").font(.dot(13)).foregroundStyle(dot.text2)
                    Text(song.title).font(.dot(24, bold: true)).foregroundStyle(dot.text).lineLimit(2)
                    Text(eventLine(song)).font(.dot(15)).foregroundStyle(dot.text2).lineLimit(1)
                }
            }
            .padding(.horizontal, 6)
        }
        .padding(10)
        .background(DotRaised(radius: 28))
    }

    private func eventLine(_ song: NewTab.EventSong) -> String {
        var parts: [String] = [song.artist ?? ""]
        if let rank = song.rank { parts.append("#\(rank) in \(country)") }
        else if let best = song.best { parts.append("best #\(best)") }
        if let n = song.countries, n > 1 { parts.append("charting in \(n) countries") }
        return parts.joined(separator: " · ")
    }

    private func freshShelf(_ name: String, _ items: [NewTab.EventSong]) -> some View {
        VStack(alignment: .leading, spacing: 10) {
            DotSectionTitle(text: name)
            ScrollView(.horizontal) {
                LazyHStack(alignment: .top, spacing: 10) {
                    ForEach(items) { song in
                        Button { picked = NewPick(song) } label: {
                            VStack(alignment: .leading, spacing: 6) {
                                RemoteImage(url: song.artworkURL, radius: 14).frame(width: 126, height: 126)
                                Text(song.title).font(.dot(15, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                                Text(NewSource.released(song.releaseDate) ?? song.artist ?? "")
                                    .font(.dot(13)).foregroundStyle(dot.text2).lineLimit(1)
                            }
                            .padding(7)
                            .frame(width: 140)
                            .background(DotRaised(radius: 20))
                        }
                        .buttonStyle(DotPressStyle())
                    }
                }
                .padding(.horizontal, 18)
                .padding(.vertical, 4)
            }
            .scrollIndicators(.hidden)
            .padding(.horizontal, -18)
        }
        .padding(.vertical, 6)
    }

    // MARK: Loading

    private var loaded: Int {
        switch route.kind {
        case .songs, .rising, .newToday, .fresh, .albums, .videos, .playlists, .genre: songs.count
        case .event: eventSongs.count
        case .artists: artists.count
        case .shared: shared.count
        case .world: world.count
        }
    }

    private func more() async {
        guard !loading, !done else { return }
        loading = true
        defer { loading = false }
        do {
            if route.kind == .world {
                let data = try await account.api("rest/v1/rpc/new_world", body: ["p_source": route.source.rawValue])
                world = try NewTab.decoder.decode([NewTab.World].self, from: data)
                done = true
                Log.add(.net, "new: #1 in \(world.count) countries")
                return
            }
            if route.kind == .event, event == nil, let id = route.arg {
                let data = try await account.api("rest/v1/rpc/new_event", body: ["p_id": id, "p_region": route.region])
                event = try NewTab.decoder.decode(NewTab.Event.self, from: data)
            }
            let body: [String: Any] = ["p_source": route.source.rawValue, "p_region": route.region,
                                       "p_kind": route.serverKind, "p_offset": loaded, "p_limit": Self.page]
            let data = try await account.api("rest/v1/rpc/new_list", body: body)
            let got: Int
            switch route.kind {
            case .artists:
                let page = try NewTab.decoder.decode([NewTab.Artist].self, from: data)
                artists += page
                got = page.count
            case .shared:
                let page = try NewTab.decoder.decode([NewTab.Shared].self, from: data)
                shared += page
                got = page.count
            case .event:
                let page = try NewTab.decoder.decode([NewTab.EventSong].self, from: data)
                let known = Set(eventSongs.map(\.id))
                eventSongs += page.filter { !known.contains($0.id) }
                got = page.count
            default:
                let page = try NewTab.decoder.decode([NewTab.Song].self, from: data)
                let known = Set(songs.map(\.id))
                songs += page.filter { !known.contains($0.id) }
                got = page.count
            }
            if got < Self.page { done = true }
            Log.add(.net, "new: \(route.serverKind) +\(got) (now \(loaded))")
        } catch {
            if Task.isCancelled { return }
            failed = true
            Log.add(.net, "new: \(route.serverKind) list failed: \(error.localizedDescription)")
        }
    }
}

/// Continents for #1 around the world, in the order they are shown.
enum NewContinent: String, CaseIterable {
    case asia = "Asia"
    case americas = "Americas"
    case europe = "Europe"
    case middleEastAfrica = "Middle East and Africa"
    case oceania = "Oceania"

    static func of(_ region: String) -> NewContinent {
        switch region {
        case "VN", "KR", "JP", "IN", "ID", "TH", "PH", "MY", "SG", "TW", "HK": .asia
        case "AU", "NZ": .oceania
        case "US", "CA", "BR", "MX", "AR", "CL", "CO", "PE", "EC", "BO", "PY", "UY", "CR", "PA", "GT", "HN", "NI", "SV", "DO": .americas
        case "TR", "IL", "SA", "AE", "EG", "ZA", "NG", "KE": .middleEastAfrica
        default: .europe
        }
    }
}

// MARK: Artist page

/// An artist from Apple Music, laid out like their page there: latest release, songs on today's charts, top songs,
/// albums, singles and EPs, music videos, songs they appear on, and the artists they work with.
/// Charts come from our server (RPC new_artist); everything else from Apple's public iTunes Search API (no key,
/// about 20 calls a minute per device: one page makes up to five, so each artist is fetched once per session).
/// There is no artist photo without a paid Apple Music API key: the newest artwork stands in.
struct NewArtistView: View {
    let route: NewArtistRoute
    @Environment(AccountStore.self) private var account
    @Environment(\.dot) private var dot
    @Environment(\.openURL) private var openURL
    @AppStorage("about.country") private var country = ""
    @State private var info: NewArtistInfo?
    @State private var picked: NewPick?
    @State private var artist: NewArtistRoute?

    @MainActor private static var cache: [String: NewArtistInfo] = [:]
    private static let coverHeight: CGFloat = 420

    private var region: String { NewSource.region(country) }

    var body: some View {
        GeometryReader { outer in
            ScrollView {
                VStack(alignment: .leading, spacing: 0) {
                    // the artwork runs up under the status bar and stretches when the page is pulled down (18/12:
                    // it used to start below the status bar and leave a band when pulled)
                    cover.padding(.top, -outer.safeAreaInsets.top)
                    sections.padding(.top, -110)
                }
                .padding(.bottom, dockClearance)
            }
            .scrollIndicators(.hidden)
        }
        .overlay(alignment: .topLeading) { DotHeader(title: "", showsBack: true).padding(.horizontal, 18) }
        .themePage()
        .toolbar(.hidden, for: .navigationBar)
        .task { await load() }
        .newSongSheet($picked, artist: $artist)
    }

    private var cover: some View {
        RemoteImage(url: info?.heroArt, radius: 0)
            .frame(height: Self.coverHeight)
            .frame(maxWidth: .infinity)
            .clipped()
            .overlay {
                LinearGradient(stops: [.init(color: dot.bg.opacity(0), location: 0.35),
                                       .init(color: dot.bg.opacity(0.75), location: 0.75),
                                       .init(color: dot.bg, location: 1)],
                               startPoint: .top, endPoint: .bottom)
            }
            .visualEffect { content, geo in
                let pull = max(0, geo.frame(in: .scrollView).minY)
                return content.scaleEffect(1 + pull / 420, anchor: .bottom)
            }
    }

    private var sections: some View {
        VStack(alignment: .leading, spacing: 26) {
            nameBlock
            stats
            openButton
            if info == nil { ProgressView().frame(maxWidth: .infinity, minHeight: 120) }
            if let info {
                if let latest = info.latest { latestRelease(latest) }
                if !info.charts.isEmpty { chartSection(info.charts) }
                if !info.songs.isEmpty { songSection(info.songs) }
                if !info.albums.isEmpty { shelf("Albums", info.albums) }
                if !info.singles.isEmpty { shelf("Singles and EPs", info.singles) }
                if !info.videos.isEmpty { videoShelf(info.videos) }
                if !info.appearsOn.isEmpty { shelf("Appears on", info.appearsOn) }
                if !info.workedWith.isEmpty { workedWith(info.workedWith) }
            }
            Text("Artist info from Apple Music. Songs open outside ZYX.")
                .font(.dot(13)).foregroundStyle(dot.text2).frame(maxWidth: .infinity)
        }
        .padding(.horizontal, 18)
    }

    private var nameBlock: some View {
        VStack(alignment: .leading, spacing: 2) {
            Text(["Artist", info?.genre].compactMap { $0 }.joined(separator: " · "))
                .font(.dot(13, bold: true)).foregroundStyle(dot.text2)
            Text(route.name).font(.dot(46, bold: true)).foregroundStyle(dot.text).lineLimit(2).minimumScaleFactor(0.6)
        }
    }

    @ViewBuilder private var stats: some View {
        if let charts = info?.charts, !charts.isEmpty {
            let here = charts.filter { $0.region == region }.map(\.rank).min()
            let countries = Set(charts.map(\.region)).count
            let songs = Set(charts.map(\.id)).count
            HStack(spacing: 8) {
                if let here { stat("#\(here)", "in \(NewSource.countryName(region)) today") }
                stat("\(songs)", songs == 1 ? "song on charts" : "songs on charts")
                stat("\(countries)", countries == 1 ? "country" : "countries")
            }
        }
    }

    private func stat(_ value: String, _ label: String) -> some View {
        VStack(alignment: .leading, spacing: 0) {
            Text(value).font(.dot(22, bold: true)).foregroundStyle(dot.text)
            Text(label).font(.dot(12)).foregroundStyle(dot.text2).lineLimit(2)
        }
        .padding(.horizontal, 12)
        .padding(.vertical, 10)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(DotRecessed(radius: 16))
    }

    @ViewBuilder private var openButton: some View {
        if let link = info?.link {
            Button {
                Log.add(.ui, "new: artist opened in Apple Music")
                openURL(link)
            } label: {
                Text("Open in Apple Music").font(.dot(17, bold: true)).foregroundStyle(dot.bg)
                    .frame(maxWidth: .infinity, minHeight: 50)
                    .background(Capsule().fill(dot.text))
            }
            .buttonStyle(DotPressStyle())
        }
    }

    private func sectionTitle(_ text: String, sub: String? = nil) -> some View {
        VStack(alignment: .leading, spacing: 0) {
            DotSectionTitle(text: text)
            if let sub { Text(sub).font(.dot(14)).foregroundStyle(dot.text2) }
        }
    }

    private func open(_ item: NewArtistInfo.Item) {
        guard let link = item.link else { return }
        picked = NewPick(title: item.title, artist: item.artist, artistId: nil, art: item.art, link: link, source: .apple)
    }

    // MARK: Sections

    private func latestRelease(_ item: NewArtistInfo.Item) -> some View {
        VStack(alignment: .leading, spacing: 10) {
            sectionTitle("Latest release")
            Button { open(item) } label: {
                HStack(spacing: 14) {
                    RemoteImage(url: item.art, radius: 16).frame(width: 110, height: 110)
                    VStack(alignment: .leading, spacing: 4) {
                        Text(item.date ?? "").font(.dot(13, bold: true)).foregroundStyle(dot.text2)
                        Text(item.title).font(.dot(19, bold: true)).foregroundStyle(dot.text).lineLimit(2)
                        Text(item.sub).font(.dot(14)).foregroundStyle(dot.text2).lineLimit(1)
                    }
                    Spacer(minLength: 0)
                }
                .padding(12)
                .background(DotRaised(radius: 24))
            }
            .buttonStyle(DotPressStyle())
        }
    }

    private func chartSection(_ charts: [NewArtistInfo.Chart]) -> some View {
        VStack(alignment: .leading, spacing: 10) {
            sectionTitle("On the charts today")
            ForEach(charts.prefix(8), id: \.key) { entry in
                Button {
                    if let link = URL(string: entry.link ?? "") {
                        picked = NewPick(title: entry.title, artist: entry.artist, artistId: nil, art: entry.artworkURL, link: link, source: .apple)
                    }
                } label: {
                    HStack(spacing: 12) {
                        RemoteImage(url: entry.artworkURL, radius: 10).frame(width: 46, height: 46)
                        VStack(alignment: .leading, spacing: 2) {
                            Text(entry.title).font(.dot(16, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                            Text(entry.artist ?? "").font(.dot(13)).foregroundStyle(dot.text2).lineLimit(1)
                        }
                        Spacer(minLength: 0)
                        VStack(alignment: .trailing, spacing: 0) {
                            Text("#\(entry.rank)").font(.dot(20, bold: true)).foregroundStyle(dot.text)
                            Text(NewSource.countryName(entry.region)).font(.dot(11)).foregroundStyle(dot.text2)
                        }
                        .padding(.trailing, 8)
                    }
                    .padding(6)
                    .background(DotRaised(radius: 16))
                }
                .buttonStyle(DotPressStyle())
            }
        }
    }

    private func songSection(_ songs: [NewArtistInfo.Item]) -> some View {
        VStack(alignment: .leading, spacing: 6) {
            sectionTitle("Top songs")
            ForEach(Array(songs.prefix(10).enumerated()), id: \.offset) { index, song in
                Button { open(song) } label: {
                    HStack(spacing: 12) {
                        Text("\(index + 1)").font(.dot(15, bold: true)).foregroundStyle(dot.text2).frame(width: 22)
                        RemoteImage(url: song.art, radius: 8).frame(width: 44, height: 44)
                        VStack(alignment: .leading, spacing: 2) {
                            Text(song.title).font(.dot(16, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                            Text(song.sub).font(.dot(13)).foregroundStyle(dot.text2).lineLimit(1)
                        }
                        Spacer(minLength: 0)
                    }
                    .padding(.vertical, 4)
                    .contentShape(Rectangle())
                }
                .buttonStyle(DotPressStyle())
            }
        }
    }

    /// A row of square covers: albums, singles and EPs, songs they appear on.
    private func shelf(_ title: String, _ items: [NewArtistInfo.Item]) -> some View {
        VStack(alignment: .leading, spacing: 10) {
            sectionTitle(title)
            ScrollView(.horizontal) {
                LazyHStack(alignment: .top, spacing: 12) {
                    ForEach(Array(items.enumerated()), id: \.offset) { _, item in
                        Button { open(item) } label: {
                            VStack(alignment: .leading, spacing: 6) {
                                RemoteImage(url: item.art, radius: 16).frame(width: 140, height: 140)
                                Text(item.title).font(.dot(15, bold: true)).foregroundStyle(dot.text).lineLimit(2)
                                Text(item.sub).font(.dot(13)).foregroundStyle(dot.text2).lineLimit(1)
                            }
                            .frame(width: 140, alignment: .leading)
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

    private func videoShelf(_ items: [NewArtistInfo.Item]) -> some View {
        VStack(alignment: .leading, spacing: 10) {
            sectionTitle("Music videos")
            ScrollView(.horizontal) {
                LazyHStack(alignment: .top, spacing: 12) {
                    ForEach(Array(items.enumerated()), id: \.offset) { _, item in
                        Button { open(item) } label: {
                            VStack(alignment: .leading, spacing: 6) {
                                ZStack {
                                    RemoteImage(url: item.art, radius: 16).frame(width: 240, height: 135)
                                    Image(systemName: "play.fill").font(.system(size: 18, weight: .bold)).foregroundStyle(.white)
                                        .frame(width: 44, height: 44).background(Circle().fill(.black.opacity(0.45)))
                                }
                                Text(item.title).font(.dot(15, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                                Text(item.sub).font(.dot(13)).foregroundStyle(dot.text2).lineLimit(1)
                            }
                            .frame(width: 240, alignment: .leading)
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

    /// The artists named beside them on their songs. Apple's public API has no "similar artists", so this is the
    /// nearest real thing: people they actually made music with.
    private func workedWith(_ names: [String]) -> some View {
        VStack(alignment: .leading, spacing: 10) {
            sectionTitle("Worked with", sub: "Artists on their songs")
            ScrollView(.horizontal) {
                LazyHStack(spacing: 8) {
                    ForEach(names, id: \.self) { name in
                        NavigationLink(value: NewArtistRoute(name: name, appleId: nil)) {
                            HStack(spacing: 8) {
                                Image(systemName: "person.fill").font(.system(size: 13, weight: .semibold))
                                Text(name).font(.dot(15, bold: true)).lineLimit(1)
                            }
                            .foregroundStyle(dot.text)
                            .padding(.horizontal, 14)
                            .frame(height: 40)
                            .background(DotRecessed(radius: 20))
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

    // MARK: Loading

    private func load() async {
        if let cached = Self.cache[route.name] { info = cached; return }
        var next = NewArtistInfo()
        do {
            let data = try await account.api("rest/v1/rpc/new_artist", body: ["p_name": route.name])
            let answer = try NewTab.decoder.decode(NewArtistInfo.Answer.self, from: data)
            next.charts = answer.charts
            next.appleId = route.appleId ?? answer.appleId
        } catch {
            Log.add(.net, "new: artist charts failed: \(error.localizedDescription)")
        }
        await next.loadCatalog(name: route.name, storefront: region.lowercased(), account: account)
        info = next
        Self.cache[route.name] = next
        Log.add(.net, "new: artist \(route.name) · \(next.charts.count) on charts, \(next.songs.count) songs, \(next.albums.count) albums, \(next.singles.count) singles, \(next.videos.count) videos, \(next.appearsOn.count) appears on")
    }
}

/// What the artist page shows. Charts come from our server; the rest from the iTunes Search API.
struct NewArtistInfo {
    var appleId: String?
    var charts: [Chart] = []
    var songs: [Item] = []
    var albums: [Item] = []
    var singles: [Item] = []
    var videos: [Item] = []
    var appearsOn: [Item] = []
    var workedWith: [String] = []
    var latest: Item?
    var genre: String?
    var link: URL?

    var heroArt: URL? {
        (latest?.art ?? albums.first?.art ?? charts.first?.artworkURL ?? songs.first?.art).map { url in
            URL(string: url.absoluteString.replacingOccurrences(of: "600x600bb", with: "1000x1000bb")) ?? url
        }
    }

    struct Answer: Decodable {
        let appleId: String?
        let charts: [Chart]
    }

    struct Chart: Decodable {
        let region: String
        let rank: Int
        let id: String
        let title: String
        let artist: String?
        let artwork: String?
        let link: String?
        var artworkURL: URL? { artwork.flatMap(URL.init(string:)) }
        var key: String { "\(region)-\(id)" }
    }

    struct Item {
        let title: String
        let sub: String
        let artist: String?
        let art: URL?
        let link: URL?
        var date: String? = nil
    }

    private struct Lookup: Decodable {
        let results: [Entry]
    }

    /// The same iTunes entries, read through our server (Edge Function artist-page), which keeps each artist for a
    /// day and shares it with every phone. limited: iTunes is refusing the server, so the phone asks iTunes itself.
    private struct ServerPage: Decodable {
        let id: String?
        let limited: Bool?
        let error: String?
        let songs: [Entry]?
        let albums: [Entry]?
        let videos: [Entry]?
        let appears: [Entry]?
        let cached: Bool?
    }

    private struct Entry: Decodable {
        let wrapperType: String?
        let kind: String?
        let artistId: Int?
        let artistName: String?
        let artistLinkUrl: String?
        let primaryGenreName: String?
        let trackName: String?
        let collectionId: Int?
        let collectionName: String?
        let releaseDate: String?
        let artworkUrl100: String?
        let trackViewUrl: String?
        let collectionViewUrl: String?
        let trackCount: Int?
    }

    private static func get(_ path: String, _ query: [String: String]) async -> [Entry] {
        guard var parts = URLComponents(string: "https://itunes.apple.com/\(path)") else { return [] }
        parts.queryItems = query.map { URLQueryItem(name: $0.key, value: $0.value) }
        guard let url = parts.url,
              let answer = try? await URLSession.shared.data(from: url),
              (answer.1 as? HTTPURLResponse)?.statusCode == 200,
              let lookup = try? JSONDecoder().decode(Lookup.self, from: answer.0) else {
            Log.add(.net, "new: iTunes \(path) gave nothing")
            return []
        }
        return lookup.results
    }

    private static func art(_ s: String?, size: String = "600x600bb") -> URL? {
        s.flatMap { URL(string: $0.replacingOccurrences(of: "100x100bb", with: size)) }
    }

    private static func year(_ s: String?) -> String? { s.map { String($0.prefix(4)) } }

    private static func day(_ s: String?) -> String? {
        guard let s, let date = ISO8601DateFormatter().date(from: s) else { return year(s) }
        return date.formatted(.dateTime.day().month(.abbreviated).year())
    }

    private static func clean(_ name: String) -> String {
        name.replacingOccurrences(of: " - Single", with: "").replacingOccurrences(of: " - EP", with: "")
    }

    /// Reads the artist's page from our server's shared copy, or from iTunes directly when the server can't.
    /// Only an exact name match opens a page: a near match would show someone else.
    mutating func loadCatalog(name: String, storefront: String, account: AccountStore) async {
        let timer = Log.timer()
        var body: [String: Any] = ["name": name, "sf": storefront]
        if let appleId { body["id"] = appleId }
        if let data = try? await account.api("functions/v1/artist-page", body: body),
           let page = try? JSONDecoder().decode(ServerPage.self, from: data), page.limited != true, page.error == nil {
            guard let id = page.id else {
                Log.add(.net, "new: no Apple Music artist named exactly \(name) in \(storefront)")
                return
            }
            appleId = id
            Log.add(.net, "new: artist page from server (\(page.cached == true ? "shared copy" : "fresh"), \(timer.ms) ms)")
            build(name: name, id: id, storefront: storefront, songs: page.songs ?? [], albums: page.albums ?? [],
                  videos: page.videos ?? [], appears: page.appears ?? [])
            return
        }
        Log.add(.net, "new: artist page server unavailable, asking iTunes from the phone")
        if appleId == nil {
            let found = await Self.get("search", ["term": name, "entity": "musicArtist", "country": storefront, "limit": "10"])
            appleId = found.first { $0.artistName?.caseInsensitiveCompare(name) == .orderedSame }?.artistId.map(String.init)
        }
        guard let id = appleId else { return }
        async let songsCall = Self.get("lookup", ["id": id, "entity": "song", "limit": "25", "country": storefront])
        async let albumsCall = Self.get("lookup", ["id": id, "entity": "album", "limit": "50", "country": storefront])
        async let videosCall = Self.get("lookup", ["id": id, "entity": "musicVideo", "limit": "10", "country": storefront])
        async let appearsCall = Self.get("search", ["term": name, "entity": "song", "attribute": "artistTerm", "limit": "50", "country": storefront])
        let (songs, albums, videos, appears) = await (songsCall, albumsCall, videosCall, appearsCall)
        build(name: name, id: id, storefront: storefront, songs: songs, albums: albums, videos: videos, appears: appears)
    }

    private mutating func build(name: String, id: String, storefront: String,
                                songs: [Entry], albums: [Entry], videos: [Entry], appears: [Entry]) {

        if let me = (songs + albums).first(where: { $0.wrapperType == "artist" }) {
            genre = me.primaryGenreName
            link = me.artistLinkUrl.flatMap(URL.init(string:))
        }
        if link == nil { link = URL(string: "https://music.apple.com/\(storefront)/artist/\(id)") }

        self.songs = songs.filter { $0.wrapperType == "track" && $0.kind == "song" }.compactMap { e in
            guard let title = e.trackName else { return nil }
            let sub = [e.collectionName.map(Self.clean), Self.year(e.releaseDate)].compactMap { $0 }.joined(separator: " · ")
            return Item(title: title, sub: sub, artist: e.artistName, art: Self.art(e.artworkUrl100),
                        link: e.trackViewUrl.flatMap(URL.init(string:)))
        }

        let releases = albums.filter { $0.wrapperType == "collection" }.sorted { ($0.releaseDate ?? "") > ($1.releaseDate ?? "") }
        func item(_ e: Entry, kind: String) -> Item? {
            guard let title = e.collectionName else { return nil }
            return Item(title: Self.clean(title), sub: [kind, Self.year(e.releaseDate)].compactMap { $0 }.joined(separator: " · "),
                        artist: e.artistName, art: Self.art(e.artworkUrl100),
                        link: e.collectionViewUrl.flatMap(URL.init(string:)), date: Self.day(e.releaseDate))
        }
        let isShort: (Entry) -> Bool = { e in
            let n = e.collectionName ?? ""
            return n.hasSuffix(" - Single") || n.hasSuffix(" - EP") || (e.trackCount ?? 0) <= 6
        }
        self.albums = releases.filter { !isShort($0) }.compactMap { item($0, kind: "Album") }
        self.singles = releases.filter(isShort).compactMap { e in
            item(e, kind: (e.collectionName ?? "").hasSuffix(" - EP") ? "EP" : "Single")
        }
        latest = releases.first.flatMap { e in item(e, kind: isShort(e) ? "Single" : "Album") }

        self.videos = videos.filter { $0.kind == "music-video" }.compactMap { e in
            guard let title = e.trackName else { return nil }
            return Item(title: title, sub: Self.year(e.releaseDate) ?? "", artist: e.artistName,
                        art: Self.art(e.artworkUrl100, size: "640x360bb"), link: e.trackViewUrl.flatMap(URL.init(string:)))
        }

        // songs by other artists that credit this one ("A feat. OSAD", "B, OSAD & C"), one per release
        let me = name.lowercased()
        var seen = Set<Int>()
        appearsOn = appears.filter { e in
            guard e.kind == "song", String(e.artistId ?? 0) != id, let credit = e.artistName,
                  NewSource.names(credit).contains(where: { $0.lowercased() == me }),
                  let album = e.collectionId, !seen.contains(album) else { return false }
            seen.insert(album)
            return true
        }
        .prefix(12)
        .compactMap { e in
            guard let title = e.trackName else { return nil }
            return Item(title: title, sub: e.artistName ?? "", artist: e.artistName, art: Self.art(e.artworkUrl100),
                        link: e.trackViewUrl.flatMap(URL.init(string:)))
        }

        // the people named on their songs and the songs they appear on
        var names: [String] = []
        let credits = songs.compactMap(\.artistName) + appears.compactMap(\.artistName)
            + songs.compactMap(\.trackName).compactMap(Self.featured)
        for credit in credits {
            for n in NewSource.names(credit) where n.lowercased() != me && !names.contains(where: { $0.lowercased() == n.lowercased() }) {
                names.append(n)
            }
        }
        workedWith = Array(names.prefix(12))
    }

    /// "Song (feat. A & B)" → "A & B"
    private static func featured(_ title: String) -> String? {
        guard let start = title.range(of: "(feat. ", options: .caseInsensitive) else { return nil }
        let rest = title[start.upperBound...]
        guard let end = rest.firstIndex(of: ")") else { return nil }
        return String(rest[..<end])
    }
}
