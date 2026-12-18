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
    var reposts: Int
    var reposted: Bool
    let reposterName: String?
    let avatarURL: URL?
    let song: MusicItem?
    let attachTitle: String?
    let attachSubtitle: String?
    /// "song", "playlist", "album" or "artist"; nil when the post carries nothing.
    let attachKind: String?
    let attachID: String?
    /// "yt", "local" (a playlist on the author's phone), "liked" or "shared".
    let attachSource: String?
    /// The attachment's picture when it is a web address (a path on the author's phone is no use here).
    let attachThumb: URL?
    let attachOwner: String?
    /// The reader follows the author (post_rows `following`), for the Following tab.
    let following: Bool
    /// A share card (a song or lyrics card from the player, or someone's week), drawn instead of a cover.
    let card: PostCard?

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
        reposts = (row["reposts"] as? NSNumber)?.intValue ?? 0
        reposted = row["reposted"] as? Bool ?? false
        reposterName = row["reposter_id"] is String ? (row["reposter_name"] as? String ?? "ZYX") : nil
        avatarURL = (row["avatar_url"] as? String).flatMap(URL.init(string:))
        let attach = row["attach"] as? [String: Any]
        attachTitle = attach?["title"] as? String
        attachSubtitle = attach?["subtitle"] as? String
        attachKind = attach?["kind"] as? String
        attachID = attach?["id"] as? String
        attachSource = attach?["source"] as? String
        attachOwner = attach?["ownerId"] as? String
        if let thumb = attach?["thumb"] as? String, thumb.lowercased().hasPrefix("http") { attachThumb = URL(string: thumb) } else { attachThumb = nil }
        following = row["following"] as? Bool ?? false
        card = attach.flatMap(PostCard.init)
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

/// Feed: everyone's posts, newest first, in the main app's Loop layout (src/components/feed/LoopPost.tsx).
/// Signed in, you can like, comment, repost and post the song you are playing.
/// `userID`: one person's posts; `reposts`: the posts they reposted.
struct FeedView: View {
    var userID: String? = nil
    var reposts = false
    var showsComposer = true
    @Environment(AccountStore.self) private var account
    @Environment(PlayerEngine.self) private var engine
    @Environment(LibraryStore.self) private var store
    @Environment(\.dot) private var dot
    @State private var posts: [FeedPost]?
    @State private var error: String?
    @State private var draft = ""
    @State private var openComments: FeedPost?
    @Environment(AppModel.self) private var model
    /// Following / Everyone above the feed (mock FeedFollowing / FeedEveryone, 18/12, Tyson).
    @AppStorage("feed.tab") private var tab = "following"

    var body: some View {
        LazyVStack(alignment: .leading, spacing: 18) {
            if userID == nil {
                tabs
                if account.isSignedIn {
                    if tab == "following" { FollowingRow() } else { ListeningNowRow() }
                }
            }
            if showsComposer, account.isSignedIn { composer }
            if let posts = shown {
                if posts.isEmpty {
                    Text(userID == nil && tab == "following" ? "Nothing from people you follow yet. Everyone shows all posts."
                                                             : "No posts yet.")
                        .font(.dot(16)).foregroundStyle(dot.text2)
                }
                ForEach(posts) { post in
                    LoopPost(post: post,
                             onLike: { Task { await toggleLike(post) } },
                             onRepost: { Task { await toggleRepost(post) } },
                             onComments: { openComments = post })
                }
            } else if let error {
                Text(error).font(.dot(15)).foregroundStyle(dot.red)
            } else {
                ProgressView().frame(maxWidth: .infinity).padding(.top, 20)
            }
        }
        .task(id: (account.session?.userID ?? "") + (userID ?? "") + (reposts ? "r" : "")) { await load() }
        .sheet(item: $openComments) { post in CommentsSheet(post: post).zyx(model).presentationDetents([.medium, .large]) }
    }

    /// Following: posts by people you follow and your own; Everyone: all of them.
    private var shown: [FeedPost]? {
        guard let posts else { return nil }
        guard userID == nil, tab == "following" else { return posts }
        let me = account.session?.userID
        return posts.filter { $0.following || $0.userID == me }
    }

    private var tabs: some View {
        HStack(spacing: 6) {
            ForEach([("following", "Following"), ("everyone", "Everyone")], id: \.0) { key, label in
                let on = tab == key
                Button {
                    UISelectionFeedbackGenerator().selectionChanged()
                    withAnimation(.easeOut(duration: 0.18)) { tab = key }
                } label: {
                    Text(label).font(.dot(15, bold: true)).foregroundStyle(on ? dot.bg : dot.text2)
                        .padding(.horizontal, 16).frame(height: 38)
                        .background { if on { Capsule().fill(dot.text) } }
                        .contentShape(Capsule())
                }
                .buttonStyle(DotPressStyle())
                .accessibilityAddTraits(on ? .isSelected : [])
            }
            Spacer()
        }
    }

    private var composer: some View {
        VStack(alignment: .leading, spacing: 10) {
            HStack(spacing: 10) {
                Circle().fill(dot.text2.opacity(0.5)).frame(width: 40, height: 40)
                    .overlay(Text(String((account.session?.username ?? "Z").prefix(1)).uppercased()).font(.dot(18, bold: true)).foregroundStyle(.white))
                Text("What's new?").font(.dot(20, bold: true)).foregroundStyle(dot.text)
            }
            TextField("Share what you're listening to", text: $draft, axis: .vertical)
                .font(.dot(17))
                .lineLimit(1...4)
                .padding(12)
                .background(DotRecessed(radius: 18))
            HStack(spacing: 8) {
                if let current = engine.current {
                    HStack(spacing: 6) {
                        Image(systemName: "music.note").font(.system(size: 13, weight: .semibold))
                        Text(OfflineStore.shared.song(current)?.title ?? store.song(current).title ?? "This song").font(.dot(15)).lineLimit(1)
                    }
                    .foregroundStyle(dot.text)
                    .padding(.horizontal, 12)
                    .frame(height: 36)
                    .background(DotRecessed(radius: 18))
                }
                Spacer()
                Button { Task { await post() } } label: {
                    Text("Post").font(.dot(18, bold: true)).foregroundStyle(dot.text)
                        .padding(.horizontal, 18).frame(height: 40).background(DotRaised(radius: 20))
                }
                .buttonStyle(DotPressStyle())
                .disabled(draft.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty && engine.current == nil)
            }
        }
        .padding(12)
        .background(DotRaised(radius: 28))
    }

    private func toggleRepost(_ post: FeedPost) async {
        guard let me = account.session?.userID, let i = posts?.firstIndex(where: { $0.id == post.id }) else { return }
        posts?[i].reposted.toggle()
        posts?[i].reposts += post.reposted ? -1 : 1
        if post.reposted {
            _ = try? await account.api("rest/v1/reposts?post_id=eq.\(post.id)&user_id=eq.\(me)", method: "DELETE")
        } else {
            _ = try? await account.api("rest/v1/reposts", body: ["post_id": post.id])
        }
    }

    private func load() async {
        do {
            var params: [String: Any] = ["p_limit": 30]
            if let userID { params["p_user"] = userID }
            if reposts { params["p_mode"] = "reposts" }
            let data = try await account.api("rest/v1/rpc/post_rows", body: params)
            posts = (JSONWalk.parse(data) as? [[String: Any]] ?? []).compactMap(FeedPost.init)
        } catch {
            self.error = "Couldn't load the feed: \(error.localizedDescription)"
        }
    }

    private func toggleLike(_ post: FeedPost) async {
        guard let me = account.session?.userID, let i = posts?.firstIndex(where: { $0.id == post.id }) else { return }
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
        if let id = engine.current, OfflineStore.isLocal(id), let song = OfflineStore.shared.song(id) {
            // a song from Files: its name only (no link, the file stays on this phone)
            body["attach"] = ["kind": "song", "id": id, "title": song.title, "subtitle": song.artist, "source": "file"]
        } else if let id = engine.current {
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
        .themePage()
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

/// Someone's profile, opened from their name or picture on a post. The same card as your own profile in Library:
/// their cover, round picture, Name #tag, followers and following in the notch; then Follow and their posts.
struct ProfileView: View {
    let route: ProfileRoute
    @Environment(AccountStore.self) private var account
    @Environment(\.dot) private var dot
    @Environment(\.dismiss) private var dismiss
    @State private var card: [String: Any]?
    @State private var profile: [String: Any]?
    @State private var following = false

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 14) {
                hero
                HStack(spacing: 10) {
                    Text("\((card?["posts"] as? NSNumber)?.intValue ?? 0) posts").font(.dot(17, bold: true)).foregroundStyle(dot.text)
                    Spacer(minLength: 0)
                    if account.isSignedIn, account.session?.userID != route.id {
                        DotPillButton(title: following ? "Following" : "Follow", symbol: following ? "checkmark" : "plus") { Task { await toggleFollow() } }
                    }
                }
                .padding(.horizontal, 6)
                FeedView(userID: route.id, showsComposer: false)
            }
            .padding(.horizontal, 14)
            .padding(.top, 8)
            .padding(.bottom, dockClearance)
        }
        .scrollIndicators(.hidden)
        .themePage()
        .toolbar(.hidden, for: .navigationBar)
        .task {
            if let data = try? await account.api("rest/v1/rpc/profile_card", body: ["p_user": route.id]),
               let row = (JSONWalk.parse(data) as? [[String: Any]])?.first {
                card = row
                following = row["is_following"] as? Bool ?? false
            }
            if let data = try? await account.api("rest/v1/profiles?select=display_name,tag,avatar_url,cover_url&id=eq.\(route.id)", method: "GET"),
               let row = (JSONWalk.parse(data) as? [[String: Any]])?.first {
                profile = row
            }
        }
    }

    private var hero: some View {
        let name = (profile?["display_name"] as? String) ?? (card?["display_name"] as? String) ?? route.name
        let tag = profile?["tag"] as? String
        let cover = (profile?["cover_url"] as? String).flatMap(URL.init(string:))
        let avatar = (profile?["avatar_url"] as? String).flatMap(URL.init(string:))
        return ZStack(alignment: .bottomTrailing) {
            ZStack {
                if let cover {
                    RemoteImage(url: cover, radius: 0)
                } else {
                    Color(white: 0.13)
                }
                LinearGradient(colors: [.black.opacity(0.05), .black.opacity(0.6)], startPoint: .top, endPoint: .bottom)
                VStack(spacing: 6) {
                    Spacer(minLength: 0)
                    Circle().fill(dot.text2)
                        .overlay {
                            if let avatar {
                                RemoteImage(url: avatar, radius: 48)
                            } else {
                                Text(String(name.prefix(1)).uppercased()).font(.dot(40, bold: true)).foregroundStyle(.white)
                            }
                        }
                        .clipShape(Circle())
                        .frame(width: 96, height: 96)
                        .padding(3)
                        .background(Circle().fill(.white.opacity(0.9)))
                    (Text(name).font(.dot(34, bold: true)).foregroundColor(.white)
                     + Text(tag.map { " #" + $0 } ?? "").font(.dot(20)).foregroundColor(.white.opacity(0.6)))
                        .lineLimit(1)
                }
                .padding(.horizontal, 16)
                .padding(.bottom, ProfileNotch.cut + 14)
            }
            .frame(height: 320)
            .clipShape(ProfileNotch())
            .overlay(alignment: .topLeading) {
                DotRoundButton(symbol: "chevron.left", label: "Back") { dismiss() }.padding(12)
            }

            HStack(spacing: 6) {
                stat("followers")
                stat("following")
            }
            .frame(width: ProfileNotch.cutW - 8, height: ProfileNotch.cut - 8)
        }
    }

    private func stat(_ key: String) -> some View {
        VStack(spacing: 0) {
            Text((card?[key] as? NSNumber).map { "\($0.intValue)" } ?? "–").font(.dot(20, bold: true)).foregroundStyle(dot.text)
            Text(key).font(.dot(14)).foregroundStyle(dot.text2)
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background(DotRecessed(radius: 22))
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
        .themePage()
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
