import SwiftUI
import ZYXCore

/// Who is around (18/12, Tyson): a green dot on people you follow who opened ZYX in the last 5 minutes, and
/// Listening now on Everyone for people who chose to show it. Kept in the `presence` table through
/// touch_presence; read with following_online and listening_now. Only a song's name, artist and a small cover go
/// up, never the file.
@MainActor
enum Presence {
    static let shareKey = "feed.shareListening"

    static var sharesListening: Bool { UserDefaults.standard.bool(forKey: shareKey) }

    /// Seen now; with the song playing when the person shares it ("" clears it).
    static func touch(account: AccountStore, song: String?) async {
        guard account.isSignedIn else { return }
        var body: [String: Any] = ["p_share": sharesListening]
        if sharesListening {
            if let id = song, OfflineStore.isLocal(id), let s = OfflineStore.shared.song(id) {
                body["p_title"] = s.title
                body["p_artist"] = s.artist == "Unknown artist" ? "" : s.artist
                if let cover = OfflineShare.smallCover(OfflineShare.coverImage(id), side: 140) { body["p_cover"] = cover }
            } else {
                body["p_title"] = ""
            }
        } else {
            body["p_title"] = ""
        }
        _ = try? await account.api("rest/v1/rpc/touch_presence", body: body)
    }
}

/// Keeps the person's presence fresh while the app is open: on opening, every 2 minutes, and when the song changes.
struct PresenceDriver: View {
    @Environment(AccountStore.self) private var account
    @Environment(PlayerEngine.self) private var engine
    @Environment(\.scenePhase) private var phase
    @AppStorage(Presence.shareKey) private var share = false

    var body: some View {
        Color.clear
            .task(id: "\(phase == .active)-\(account.session?.userID ?? "")") {
                guard phase == .active else { return }
                while !Task.isCancelled {
                    await Presence.touch(account: account, song: engine.current)
                    try? await Task.sleep(for: .seconds(120))
                }
            }
            .onChange(of: engine.current) { _, id in Task { await Presence.touch(account: account, song: id) } }
            .onChange(of: share) { _, _ in Task { await Presence.touch(account: account, song: engine.current) } }
            .allowsHitTesting(false)
            .accessibilityHidden(true)
    }
}

struct OnlinePerson: Identifiable, Equatable {
    let id: String
    let name: String
    let avatar: URL?
    let color: String?
    let online: Bool
}

struct ListeningPerson: Identifiable, Equatable {
    let id: String
    let name: String
    let avatar: URL?
    let color: String?
    let title: String
    let artist: String?
    let cover: String?
    let since: Date?

    var coverImage: UIImage? { cover.flatMap { Data(base64Encoded: $0) }.flatMap(UIImage.init(data:)) }
}

/// A round face: the picture, or the first letter on the person's colour.
struct PersonFace: View {
    let name: String
    let avatar: URL?
    let color: String?
    let size: CGFloat

    var body: some View {
        Circle().fill(Community.color(color))
            .overlay {
                if let avatar {
                    RemoteImage(url: avatar, radius: size / 2)
                } else {
                    Text(String(name.prefix(1)).uppercased()).font(.dot(size * 0.42, bold: true)).foregroundStyle(.white)
                }
            }
            .frame(width: size, height: size)
            .clipShape(Circle())
    }
}

/// Following: the people you follow, a green dot on the ones online (mock FeedFollowing, as on Discord).
struct FollowingRow: View {
    @Environment(AccountStore.self) private var account
    @Environment(\.dot) private var dot
    @State private var people: [OnlinePerson] = []

    var body: some View {
        VStack(spacing: 0) {
            if !people.isEmpty {
                ScrollView(.horizontal) {
                    LazyHStack(alignment: .top, spacing: 10) {
                        ForEach(people) { person in
                            NavigationLink(value: ProfileRoute(id: person.id, name: person.name)) { cell(person) }
                                .buttonStyle(DotPressStyle())
                        }
                    }
                    .padding(.horizontal, 18)
                }
                .scrollIndicators(.hidden)
                .padding(.horizontal, -18)
            }
        }
        .task(id: account.session?.userID) {
            while !Task.isCancelled {
                await load()
                try? await Task.sleep(for: .seconds(60))
            }
        }
    }

    private func cell(_ person: OnlinePerson) -> some View {
        VStack(spacing: 4) {
            PersonFace(name: person.name, avatar: person.avatar, color: person.color, size: 60)
                .overlay(alignment: .bottomTrailing) {
                    if person.online {
                        Circle().fill(Color(hex: 0x2FB45A)).frame(width: 18, height: 18)
                            .overlay(Circle().stroke(dot.bg, lineWidth: 3))
                            .offset(x: 1, y: 1)
                    }
                }
            Text(person.name).font(.dot(12, bold: person.online)).foregroundStyle(person.online ? dot.text : dot.text2)
                .lineLimit(1).frame(width: 68)
        }
        .accessibilityElement(children: .ignore)
        .accessibilityLabel("\(person.name)\(person.online ? ", online" : "")")
    }

    private func load() async {
        guard account.isSignedIn, let data = try? await account.api("rest/v1/rpc/following_online", body: [:]),
              let rows = JSONWalk.parse(data) as? [[String: Any]] else { return }
        people = rows.compactMap { row in
            guard let id = row["user_id"] as? String else { return nil }
            return OnlinePerson(id: id, name: row["display_name"] as? String ?? "ZYX user",
                                avatar: (row["avatar_url"] as? String).flatMap(URL.init(string:)),
                                color: row["avatar_color"] as? String, online: row["online"] as? Bool ?? false)
        }
    }
}

/// Everyone: Listening now, from the screen's left margin to its right edge (mock FeedEveryone).
struct ListeningNowRow: View {
    @Environment(AccountStore.self) private var account
    @Environment(\.dot) private var dot
    @AppStorage(Presence.shareKey) private var share = false
    @State private var people: [ListeningPerson] = []
    @State private var open: ListeningPerson?

    var body: some View {
        VStack(alignment: .leading, spacing: 10) {
            HStack {
                Text("Listening now").font(.dot(18, bold: true)).foregroundStyle(dot.text)
                Spacer()
                Toggle(isOn: $share) { Text("Show mine").font(.dot(13)).foregroundStyle(dot.text2) }
                    .toggleStyle(.switch).tint(dot.text).fixedSize()
            }
            .padding(.horizontal, 4)
            if people.isEmpty {
                Text(share ? "No one else is sharing what they listen to right now." : "No one is sharing what they listen to right now. Turn on Show mine to share yours: only the name, artist and cover, never the file.")
                    .font(.dot(13)).foregroundStyle(dot.text2)
                    .padding(14).frame(maxWidth: .infinity, alignment: .leading)
                    .background(DotRecessed(radius: 18))
            } else {
                ScrollView(.horizontal) {
                    LazyHStack(alignment: .top, spacing: 10) {
                        ForEach(people) { person in
                            Button { open = person } label: { card(person) }.buttonStyle(DotPressStyle())
                        }
                    }
                    .padding(.leading, 18)
                }
                .scrollIndicators(.hidden)
                .padding(.horizontal, -18)
            }
        }
        .task(id: account.session?.userID) {
            while !Task.isCancelled {
                await load()
                try? await Task.sleep(for: .seconds(45))
            }
        }
        .sheet(item: $open) { person in ListeningSheet(person: person).presentationDetents([.height(560)]) }
    }

    private func card(_ person: ListeningPerson) -> some View {
        VStack(alignment: .leading, spacing: 0) {
            art(person)
                .frame(width: 124, height: 124)
                .clipped()
                .overlay(alignment: .bottomLeading) {
                    PersonFace(name: person.name, avatar: person.avatar, color: person.color, size: 30)
                        .overlay(Circle().stroke(.white, lineWidth: 2)).padding(8)
                }
                .overlay(alignment: .topTrailing) {
                    Image(systemName: "chart.bar.fill").font(.system(size: 10)).foregroundStyle(.white)
                        .frame(width: 22, height: 22).background(Circle().fill(Color(hex: 0x0E0E0E))).padding(8)
                }
            VStack(alignment: .leading, spacing: 1) {
                Text(person.title).font(.dot(13, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                Text("\(person.name) · \(ago(person.since))").font(.dot(11)).foregroundStyle(dot.text2).lineLimit(1)
            }
            .padding(.horizontal, 10).padding(.vertical, 8)
        }
        .frame(width: 124)
        .background(DotRaised(radius: 20))
        .clipShape(RoundedRectangle(cornerRadius: 20, style: .continuous))
    }

    @ViewBuilder private func art(_ person: ListeningPerson) -> some View {
        if let image = person.coverImage {
            Image(uiImage: image).resizable().scaledToFill()
        } else {
            Rectangle().fill(dot.dn).overlay(Image(systemName: "music.note").font(.system(size: 28)).foregroundStyle(dot.text2))
        }
    }

    private func ago(_ date: Date?) -> String {
        guard let date else { return "now" }
        let minutes = Int(Date().timeIntervalSince(date) / 60)
        return minutes < 2 ? "now" : "\(minutes) min"
    }

    private func load() async {
        guard account.isSignedIn, let data = try? await account.api("rest/v1/rpc/listening_now", body: [:]),
              let rows = JSONWalk.parse(data) as? [[String: Any]] else { return }
        people = rows.compactMap { row in
            guard let id = row["user_id"] as? String, let title = row["song_title"] as? String else { return nil }
            return ListeningPerson(id: id, name: row["display_name"] as? String ?? "ZYX user",
                                   avatar: (row["avatar_url"] as? String).flatMap(URL.init(string:)),
                                   color: row["avatar_color"] as? String, title: title,
                                   artist: row["song_artist"] as? String, cover: row["song_cover"] as? String,
                                   since: Community.date(row["song_at"] as? String))
        }
    }
}

/// Tap a Listening now card (mock ListenKnown / ListenUnknown): the cover they put on the song, its name and
/// artist (Unknown artist when the file has none), and ways to find it elsewhere.
struct ListeningSheet: View {
    let person: ListeningPerson
    @Environment(\.dot) private var dot
    @Environment(\.openURL) private var openURL
    @Environment(\.dismiss) private var dismiss

    private var artist: String? { person.artist.flatMap { $0.isEmpty ? nil : $0 } }
    private var query: String { [person.title, artist].compactMap { $0 }.joined(separator: " ") }

    var body: some View {
        VStack(spacing: 14) {
            HStack(spacing: 10) {
                PersonFace(name: person.name, avatar: person.avatar, color: person.color, size: 40)
                VStack(alignment: .leading, spacing: 1) {
                    Text(person.name).font(.dot(16, bold: true)).foregroundStyle(dot.text)
                    Text("listening now").font(.dot(12)).foregroundStyle(dot.text2)
                }
                Spacer()
            }
            VStack(spacing: 10) {
                Group {
                    if let image = person.coverImage {
                        Image(uiImage: image).resizable().scaledToFill()
                    } else {
                        Rectangle().fill(dot.dn).overlay(Image(systemName: "music.note").font(.system(size: 40)).foregroundStyle(dot.text2))
                    }
                }
                .frame(width: 180, height: 180)
                .clipShape(RoundedRectangle(cornerRadius: 24, style: .continuous))
                .shadow(color: .black.opacity(0.18), radius: 12, y: 8)
                Text(person.title).font(.dot(22, bold: true)).foregroundStyle(dot.text).multilineTextAlignment(.center)
                Text(artist ?? "Unknown artist").font(.dot(15, bold: true)).foregroundStyle(artist == nil ? dot.text2 : dot.text)
            }
            .padding(16)
            .frame(maxWidth: .infinity)
            .background(DotRaised(radius: 26))
            find("Find in YouTube Music", symbol: "play.fill", url: "https://music.youtube.com/search?q=")
            find("Find in Apple Music", symbol: "magnifyingglass", url: "https://music.apple.com/search?term=")
            Text("Only the name, artist and cover are shared, never the file").font(.dot(12)).foregroundStyle(dot.text2)
        }
        .padding(20)
        .frame(maxHeight: .infinity, alignment: .top)
        .background(dot.bg.ignoresSafeArea())
    }

    private func find(_ title: String, symbol: String, url: String) -> some View {
        Button {
            let q = query.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed) ?? ""
            if let link = URL(string: url + q) {
                Log.add(.ui, "feed: \(title)")
                openURL(link)
                dismiss()
            }
        } label: {
            HStack(spacing: 12) {
                Image(systemName: symbol).font(.system(size: 15, weight: .semibold)).foregroundStyle(dot.text)
                    .frame(width: 40, height: 40).background(DotRecessed(radius: 20))
                VStack(alignment: .leading, spacing: 1) {
                    Text(title).font(.dot(16, bold: true)).foregroundStyle(dot.text)
                    Text("Searches \u{201C}\(query)\u{201D}").font(.dot(12)).foregroundStyle(dot.text2).lineLimit(1)
                }
                Spacer(minLength: 0)
                Image(systemName: "chevron.right").font(.system(size: 13, weight: .bold)).foregroundStyle(dot.text)
            }
            .padding(12)
            .background(DotRaised(radius: 20))
        }
        .buttonStyle(DotPressStyle())
    }
}
