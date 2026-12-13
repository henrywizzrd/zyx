import SwiftUI
import ZYXCore

/// A post in the community feed (post_rows), as the main app shows it.
struct FeedPost: Identifiable, Equatable {
    let id: String
    let userID: String
    let body: String
    let createdAt: Date
    let name: String
    let tag: String?
    let avatarColor: String?
    var likes: Int
    let comments: Int
    var liked: Bool
    let song: MusicItem?
    let attachTitle: String?
    let attachSubtitle: String?

    init?(_ row: [String: Any]) {
        guard let id = row["id"] as? String, let user = row["user_id"] as? String else { return nil }
        self.id = id
        userID = user
        body = row["body"] as? String ?? ""
        createdAt = Community.date(row["created_at"] as? String)
        name = row["display_name"] as? String ?? "ZYX user"
        tag = row["tag"] as? String
        avatarColor = row["avatar_color"] as? String
        likes = (row["likes"] as? NSNumber)?.intValue ?? 0
        comments = (row["comments"] as? NSNumber)?.intValue ?? 0
        liked = row["liked"] as? Bool ?? false
        let attach = row["attach"] as? [String: Any]
        attachTitle = attach?["title"] as? String
        attachSubtitle = attach?["subtitle"] as? String
        if let track = attach?["track"] as? [String: Any], let vid = track["id"] as? String, YouTubeLink.isID(vid) {
            song = MusicItem(kind: .song, id: vid, title: track["title"] as? String ?? attachTitle ?? "", artist: track["artist"] as? String,
                             duration: (track["duration"] as? NSNumber)?.doubleValue,
                             thumbnail: (track["thumb"] as? String).flatMap(URL.init(string:)))
        } else {
            song = nil
        }
    }
}

enum Community {
    static func date(_ text: String?) -> Date {
        guard let text else { return Date() }
        let withFraction = ISO8601DateFormatter()
        withFraction.formatOptions = [.withInternetDateTime, .withFractionalSeconds]
        return withFraction.date(from: text) ?? ISO8601DateFormatter().date(from: text) ?? Date()
    }

    static func color(_ hex: String?) -> Color {
        guard let hex, hex.hasPrefix("#"), let value = UInt32(hex.dropFirst(), radix: 16), hex.count == 7 else { return .gray }
        return Color(hex: value)
    }
}

/// Feed: everyone's posts, newest first. Signed in, you can like, comment and post the song you are playing.
struct FeedView: View {
    var userID: String? = nil
    @Environment(AccountStore.self) private var account
    @Environment(PlayerEngine.self) private var engine
    @Environment(LibraryStore.self) private var store
    @Environment(\.dot) private var dot
    @State private var posts: [FeedPost]?
    @State private var error: String?
    @State private var draft = ""
    @State private var openComments: FeedPost?
    @Environment(AppModel.self) private var model

    var body: some View {
        VStack(alignment: .leading, spacing: 16) {
            if userID == nil, account.isSignedIn { composer }
            if let posts {
                if posts.isEmpty { Text("No posts yet.").font(.dot(16)).foregroundStyle(dot.text2) }
                ForEach(posts) { post in postCard(post) }
            } else if let error {
                Text(error).font(.dot(15)).foregroundStyle(dot.red)
            } else {
                ProgressView().frame(maxWidth: .infinity).padding(.top, 20)
            }
        }
        .task(id: account.session?.userID) { await load() }
        .sheet(item: $openComments) { post in CommentsSheet(post: post).zyx(model).presentationDetents([.medium, .large]) }
    }

    private var composer: some View {
        VStack(alignment: .leading, spacing: 10) {
            TextField("What are you listening to?", text: $draft, axis: .vertical)
                .font(.dot(17))
                .lineLimit(1...4)
                .padding(12)
                .background(DotRecessed(radius: 14))
            HStack {
                if let current = engine.current {
                    Text("Attaches: \(store.song(current).title ?? "this song")").font(.dot(13)).foregroundStyle(dot.text2).lineLimit(1)
                }
                Spacer()
                DotPillButton(title: "Post", symbol: "paperplane") { Task { await post() } }
                    .disabled(draft.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty && engine.current == nil)
            }
        }
        .padding(14)
        .background(DotRaised(radius: 18))
    }

    private func postCard(_ post: FeedPost) -> some View {
        VStack(alignment: .leading, spacing: 10) {
            NavigationLink(value: ProfileRoute(id: post.userID, name: post.name)) {
                HStack(spacing: 10) {
                    Circle().fill(Community.color(post.avatarColor)).frame(width: 36, height: 36)
                        .overlay(Text(String(post.name.prefix(1)).uppercased()).font(.dot(16, bold: true)).foregroundStyle(.white))
                    VStack(alignment: .leading, spacing: 1) {
                        Text(post.name + (post.tag.map { " #\($0)" } ?? "")).font(.dot(16, bold: true)).foregroundStyle(dot.text)
                        Text(post.createdAt.formatted(.relative(presentation: .named))).font(.dot(13)).foregroundStyle(dot.text2)
                    }
                }
            }
            .buttonStyle(.plain)
            if !post.body.isEmpty {
                Text(post.body).font(.dot(17)).foregroundStyle(dot.text)
            }
            if let song = post.song {
                Button { engine.play(items: [song]) } label: {
                    HStack(spacing: 10) {
                        RemoteImage(url: song.thumbnail ?? StreamResolver.artworkCandidates(id: song.id).last, radius: 8).frame(width: 48, height: 48)
                        VStack(alignment: .leading, spacing: 2) {
                            Text(song.title).font(.dot(16, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                            Text(song.artist ?? "").font(.dot(13)).foregroundStyle(dot.text2).lineLimit(1)
                        }
                        Spacer()
                        Image(systemName: "play.fill").foregroundStyle(dot.text)
                    }
                    .padding(8)
                    .background(DotRecessed(radius: 12))
                }
                .buttonStyle(.plain)
            } else if let title = post.attachTitle {
                Text("\(title) · \(post.attachSubtitle ?? "")").font(.dot(14)).foregroundStyle(dot.text2)
            }
            HStack(spacing: 18) {
                Button { Task { await toggleLike(post) } } label: {
                    Label("\(post.likes)", systemImage: post.liked ? "heart.fill" : "heart")
                }
                .disabled(!account.isSignedIn)
                Button { openComments = post } label: { Label("\(post.comments)", systemImage: "bubble.left") }
            }
            .font(.dot(15))
            .foregroundStyle(dot.text2)
            .buttonStyle(.plain)
        }
        .padding(14)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(DotRaised(radius: 18))
    }

    private func load() async {
        do {
            var params: [String: Any] = ["p_limit": 30]
            if let userID { params["p_user"] = userID }
            let data = try await account.api("rest/v1/rpc/post_rows", body: params)
            posts = (JSONWalk.parse(data) as? [[String: Any]] ?? []).compactMap(FeedPost.init)
        } catch {
            self.error = "Couldn't load the feed: \(error.localizedDescription)"
        }
    }

    private func toggleLike(_ post: FeedPost) async {
        guard let me = account.session?.userID, let i = posts?.firstIndex(of: post) else { return }
        posts?[i].liked.toggle()
        posts?[i].likes += post.liked ? -1 : 1
        if post.liked {
            _ = try? await account.api("rest/v1/post_likes?post_id=eq.\(post.id)&user_id=eq.\(me)", method: "DELETE")
        } else {
            _ = try? await account.api("rest/v1/post_likes", body: ["post_id": post.id])
        }
    }

    private func post() async {
        var body: [String: Any] = ["body": draft.trimmingCharacters(in: .whitespacesAndNewlines)]
        if let id = engine.current {
            let song = store.song(id)
            body["attach"] = ["kind": "song", "id": id, "title": song.title ?? "", "subtitle": song.artist ?? "", "thumb": song.thumb ?? "",
                              "source": "yt", "track": ["id": id, "title": song.title ?? "", "artist": song.artist ?? "",
                                                        "duration": song.duration ?? 0, "thumb": song.thumb ?? ""]]
        }
        do {
            try await account.api("rest/v1/posts", body: body)
            draft = ""
            await load()
        } catch {
            self.error = "Couldn't post: \(error.localizedDescription)"
        }
    }
}

struct CommentsSheet: View {
    let post: FeedPost
    @Environment(AccountStore.self) private var account
    @Environment(\.dot) private var dot
    @State private var rows: [[String: Any]] = []
    @State private var text = ""

    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text("Comments").font(.dot(24, bold: true)).foregroundStyle(dot.text).padding(.top, 20)
            ScrollView {
                VStack(alignment: .leading, spacing: 12) {
                    if rows.isEmpty { Text("No comments yet.").font(.dot(15)).foregroundStyle(dot.text2) }
                    ForEach(rows.indices, id: \.self) { i in
                        VStack(alignment: .leading, spacing: 2) {
                            Text(rows[i]["display_name"] as? String ?? "ZYX user").font(.dot(15, bold: true)).foregroundStyle(dot.text)
                            Text(rows[i]["body"] as? String ?? "").font(.dot(16)).foregroundStyle(dot.text)
                        }
                    }
                }
                .frame(maxWidth: .infinity, alignment: .leading)
            }
            if account.isSignedIn {
                HStack {
                    TextField("Add a comment", text: $text).font(.dot(17)).padding(.horizontal, 12).frame(height: 46).background(DotRecessed(radius: 14))
                    DotRoundButton(symbol: "paperplane", label: "Send") { Task { await send() } }
                }
            }
        }
        .padding(.horizontal, 20)
        .padding(.bottom, 16)
        .background(dot.bg.ignoresSafeArea())
        .task { await load() }
    }

    private func load() async {
        if let data = try? await account.api("rest/v1/rpc/comment_rows", body: ["p_post": post.id]) {
            rows = JSONWalk.parse(data) as? [[String: Any]] ?? []
        }
    }

    private func send() async {
        let body = text.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !body.isEmpty else { return }
        _ = try? await account.api("rest/v1/post_comments", body: ["post_id": post.id, "body": String(body.prefix(500))])
        text = ""
        await load()
    }
}

struct ProfileRoute: Hashable {
    let id: String
    let name: String
}

/// Someone's profile: name, follower numbers, follow button, their posts.
struct ProfileView: View {
    let route: ProfileRoute
    @Environment(AccountStore.self) private var account
    @Environment(\.dot) private var dot
    @State private var card: [String: Any]?
    @State private var following = false

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                DotHeader(title: card?["display_name"] as? String ?? route.name, showsBack: true)
                if let card {
                    Text("\((card["followers"] as? NSNumber)?.intValue ?? 0) followers · \((card["following"] as? NSNumber)?.intValue ?? 0) following · \((card["posts"] as? NSNumber)?.intValue ?? 0) posts")
                        .font(.dot(15)).foregroundStyle(dot.text2)
                    if account.isSignedIn, account.session?.userID != route.id {
                        DotPillButton(title: following ? "Following" : "Follow", symbol: following ? "checkmark" : "plus") { Task { await toggleFollow() } }
                    }
                }
                FeedView(userID: route.id)
            }
            .padding(.horizontal, 20)
            .padding(.bottom, dockClearance)
        }
        .scrollIndicators(.hidden)
        .background(dot.bg)
        .toolbar(.hidden, for: .navigationBar)
        .task {
            if let data = try? await account.api("rest/v1/rpc/profile_card", body: ["p_user": route.id]),
               let row = (JSONWalk.parse(data) as? [[String: Any]])?.first {
                card = row
                following = row["is_following"] as? Bool ?? false
            }
        }
    }

    private func toggleFollow() async {
        guard let me = account.session?.userID else { return }
        following.toggle()
        if following {
            _ = try? await account.api("rest/v1/follows", body: ["followee": route.id])
        } else {
            _ = try? await account.api("rest/v1/follows?follower=eq.\(me)&followee=eq.\(route.id)", method: "DELETE")
        }
    }
}

/// Your notifications (someone followed you, reposted or commented, someone you follow went live). Read-only here.
struct NotificationsView: View {
    @Environment(AccountStore.self) private var account
    @Environment(\.dot) private var dot
    @State private var rows: [[String: Any]]?
    @State private var names: [String: String] = [:]

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
                DotHeader(title: "Notifications", showsBack: true)
                if !account.isSignedIn {
                    Text("Sign in to see your notifications.").font(.dot(16)).foregroundStyle(dot.text2)
                } else if let rows {
                    if rows.isEmpty { Text("Nothing new.").font(.dot(16)).foregroundStyle(dot.text2) }
                    ForEach(rows.indices, id: \.self) { i in
                        let row = rows[i]
                        let actor = row["actor_id"] as? String ?? ""
                        HStack(spacing: 10) {
                            if row["read_at"] is NSNull { Circle().fill(dot.red).frame(width: 7, height: 7) }
                            VStack(alignment: .leading, spacing: 2) {
                                Text("\(names[actor] ?? "Someone") \(phrase(row["kind"] as? String))").font(.dot(16)).foregroundStyle(dot.text)
                                Text(Community.date(row["created_at"] as? String).formatted(.relative(presentation: .named)))
                                    .font(.dot(13)).foregroundStyle(dot.text2)
                            }
                            Spacer()
                        }
                        .padding(12)
                        .background(DotRaised(radius: 14))
                    }
                } else {
                    ProgressView().frame(maxWidth: .infinity)
                }
            }
            .padding(.horizontal, 20)
            .padding(.bottom, dockClearance)
        }
        .background(dot.bg)
        .toolbar(.hidden, for: .navigationBar)
        .task { await load() }
    }

    private func phrase(_ kind: String?) -> String {
        switch kind {
        case "follow": return "followed you"
        case "repost": return "reposted your post"
        case "comment": return "commented on your post"
        case "live": return "went live"
        default: return ""
        }
    }

    private func load() async {
        guard account.isSignedIn,
              let data = try? await account.api("rest/v1/notifications?select=*&order=created_at.desc&limit=60", method: "GET") else { rows = []; return }
        let list = JSONWalk.parse(data) as? [[String: Any]] ?? []
        rows = list
        for actor in Set(list.compactMap { $0["actor_id"] as? String }) {
            if let card = try? await account.api("rest/v1/rpc/profile_card", body: ["p_user": actor]),
               let row = (JSONWalk.parse(card) as? [[String: Any]])?.first {
                names[actor] = row["display_name"] as? String
            }
        }
    }
}
