import SwiftUI
import ZYXCore

/// Search before typing (src/components/search/SearchDiscover.tsx + SearchRail.tsx on lab): a rail of vertical tabs
/// (For you, Hot, Recent) beside a big card for your top artist's mix, More for you (the radio of your last song),
/// Hot this week (your country's chart as a bento) and Played lately. Each list has its own vertical label.
struct SearchDiscover: View {
    @Binding var recent: [String]
    @Binding var query: String
    let proxy: ScrollViewProxy
    @Environment(PlayerEngine.self) private var engine
    @Environment(LibraryStore.self) private var store
    @Environment(\.dot) private var dot
    @State private var tab = 0
    @State private var forYou: [MusicItem] = []

    var body: some View {
        let lib = store.library
        let tops = lib.topArtists(days: 30, limit: 4)
        let lately = Array(lib.history.prefix(4)).map(\.id)
        let chart = HomeData.cachedTrending?.songs.map(\.item) ?? []
        HStack(alignment: .top, spacing: 12) {
            VStack(spacing: 6) {
                rail("For you", 0, target: "forYou")
                rail("Hot", 1, target: "hot")
                rail("Recent", 2, target: "recent")
            }
            VStack(alignment: .leading, spacing: 22) {
                if !tops.isEmpty {
                    TabView {
                        ForEach(Array(tops.enumerated()), id: \.offset) { _, a in hero(a.artist, seed: a.seed) }
                    }
                    .tabViewStyle(.page(indexDisplayMode: .always))
                    .frame(height: 350)
                    .id("forYou")
                }
                if !forYou.isEmpty {
                    block("More for you") {
                        ForEach(Array(forYou.prefix(4).enumerated()), id: \.offset) { index, item in
                            MusicRow(item: item) { engine.play(items: forYou, start: index) }
                        }
                    }
                    .id(tops.isEmpty ? "forYou" : "more")
                }
                if chart.count >= 3 {
                    hot(chart).id("hot")
                }
                if !lately.isEmpty {
                    block("Played lately") {
                        ForEach(Array(lately.enumerated()), id: \.offset) { index, id in
                            SongRow(id: id) { engine.play(lately, start: index) }
                        }
                    }
                    .id("recent")
                }
                if !recent.isEmpty {
                    VStack(alignment: .leading, spacing: 0) {
                        HStack {
                            Text("Recent searches").font(.dot(18, bold: true)).foregroundStyle(dot.text)
                            Spacer()
                            Button("Clear") { recent = []; UserDefaults.standard.removeObject(forKey: "recentSearches") }
                                .font(.dot(15)).foregroundStyle(dot.text2)
                        }
                        .frame(height: 40)
                        ForEach(recent, id: \.self) { term in
                            Button { query = term } label: {
                                HStack {
                                    Image(systemName: "clock").foregroundStyle(dot.text2)
                                    Text(term).font(.dot(17)).foregroundStyle(dot.text)
                                    Spacer()
                                }
                                .frame(height: 42)
                                .contentShape(Rectangle())
                            }
                            .buttonStyle(.plain)
                        }
                    }
                    .padding(.horizontal, 14)
                    .background(DotRecessed(radius: 20))
                }
                NavigationLink(value: MusicRoute.genres) {
                    HStack {
                        Image(systemName: "square.grid.2x2.fill")
                        Text("Moods & genres").font(.dot(18, bold: true))
                        Spacer()
                        Image(systemName: "chevron.right")
                    }
                    .foregroundStyle(dot.text)
                    .padding(16)
                    .background(DotRaised(radius: 22))
                }
                .buttonStyle(DotPressStyle())
            }
        }
        .task(id: lately.first) { await loadForYou(seed: lately.first ?? tops.first?.seed) }
        .onAppear { engine.ensureTitles(lately) }
    }

    private func rail(_ title: String, _ i: Int, target: String) -> some View {
        Button {
            tab = i
            withAnimation(.easeOut(duration: 0.3)) { proxy.scrollTo(target, anchor: .top) }
        } label: {
            Text(title)
                .font(.dot(18, bold: tab == i))
                .foregroundStyle(tab == i ? dot.text : dot.text2)
                .fixedSize()
                .rotationEffect(.degrees(-90))
                .frame(width: 44, height: tab == i ? 120 : 100)
                .background { if tab == i { DotRecessed(radius: 22) } }
                .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .accessibilityLabel(title)
    }

    private func hero(_ artist: String, seed: String) -> some View {
        ZStack(alignment: .bottomLeading) {
            CoverImage(id: seed, radius: 26)
            LinearGradient(colors: [.clear, .black.opacity(0.6)], startPoint: .center, endPoint: .bottom)
                .clipShape(RoundedRectangle(cornerRadius: 26, style: .continuous))
            VStack(alignment: .leading, spacing: 4) {
                Text("Because you play \(artist)").font(.dot(15)).foregroundStyle(.white.opacity(0.85))
                Text(store.song(seed).title ?? "\(artist) Mix").font(.dot(28, bold: true)).foregroundStyle(.white).lineLimit(2)
                DotPillButton(title: "Play", symbol: "play.fill") { engine.startMix(seed: seed) }
                    .padding(.top, 6)
            }
            .padding(16)
        }
        .padding(.bottom, 28)
    }

    private func block<Content: View>(_ label: String, @ViewBuilder content: () -> Content) -> some View {
        HStack(spacing: 10) {
            Text(label)
                .font(.dot(17, bold: true))
                .foregroundStyle(dot.text)
                .fixedSize()
                .rotationEffect(.degrees(-90))
                .frame(width: 38)
                .frame(maxHeight: .infinity)
                .background(DotRecessed(radius: 19))
            VStack(spacing: 0) { content() }
                .padding(.leading, 10)
                .padding(.trailing, 4)
                .padding(.vertical, 4)
                .background(DotRaised(radius: 22))
        }
        .fixedSize(horizontal: false, vertical: true)
    }

    private func hot(_ chart: [MusicItem]) -> some View {
        HStack(spacing: 10) {
            card(chart, 0, big: true)
            VStack(spacing: 10) {
                card(chart, 1, big: false)
                card(chart, 2, big: false)
            }
        }
        .frame(height: 250)
    }

    private func card(_ chart: [MusicItem], _ i: Int, big: Bool) -> some View {
        Button { engine.play(items: chart, start: i) } label: {
            PictureCard(url: chart[i].thumbnail ?? StreamResolver.artworkCandidates(id: chart[i].id).first,
                        title: chart[i].title, sub: chart[i].artist ?? "", rank: big ? "Hot this week · #1" : "#\(i + 1)", big: big,
                        playing: engine.current == chart[i].id)
        }
        .buttonStyle(DotPressStyle())
    }

    private func loadForYou(seed: String?) async {
        guard let seed, let items = try? await MusicAPI.radio(videoID: seed) else { return }
        forYou = Array(items.prefix(12))
    }
}
