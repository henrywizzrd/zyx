import SwiftUI
import ZYXCore

/// The image's outline with the notch cut from its bottom-left corner (notchPath in src/components/feed/LoopPost.tsx).
struct NotchShape: Shape {
    static let cutW: CGFloat = 206
    static let cutH: CGFloat = 54
    static let r: CGFloat = 22
    static let ro: CGFloat = 26
    var width: CGFloat = NotchShape.cutW
    var height: CGFloat = NotchShape.cutH

    func path(in rect: CGRect) -> Path {
        let w = rect.width, h = rect.height
        let (cw, ch, r, ro) = (width, height, Self.r, Self.ro)
        var p = Path()
        p.move(to: CGPoint(x: 0, y: ro))
        p.addArc(center: CGPoint(x: ro, y: ro), radius: ro, startAngle: .degrees(180), endAngle: .degrees(270), clockwise: false)
        p.addLine(to: CGPoint(x: w - ro, y: 0))
        p.addArc(center: CGPoint(x: w - ro, y: ro), radius: ro, startAngle: .degrees(270), endAngle: .degrees(0), clockwise: false)
        p.addLine(to: CGPoint(x: w, y: h - ro))
        p.addArc(center: CGPoint(x: w - ro, y: h - ro), radius: ro, startAngle: .degrees(0), endAngle: .degrees(90), clockwise: false)
        p.addLine(to: CGPoint(x: cw + r, y: h))
        p.addArc(center: CGPoint(x: cw + r, y: h - r), radius: r, startAngle: .degrees(90), endAngle: .degrees(180), clockwise: false)
        p.addLine(to: CGPoint(x: cw, y: h - ch + r))
        p.addArc(center: CGPoint(x: cw - r, y: h - ch + r), radius: r, startAngle: .degrees(0), endAngle: .degrees(270), clockwise: true)
        p.addLine(to: CGPoint(x: r, y: h - ch))
        p.addArc(center: CGPoint(x: r, y: h - ch - r), radius: r, startAngle: .degrees(90), endAngle: .degrees(180), clockwise: false)
        p.closeSubpath()
        return p
    }
}

/// A post in the Loop layout: the song's cover fills a tall rounded picture with the author and "♪ song — artist"
/// on top and "n liked" at the bottom right; a notch is cut from the bottom-left corner and holds like, comment,
/// repost and share, pressed into the card. Under the picture: name · time, the text, the first comments and the
/// comment field. A post without a cover is a plain card with the same parts.
struct LoopPost: View {
    let post: FeedPost
    let onLike: () -> Void
    let onRepost: () -> Void
    let onComments: () -> Void
    @Environment(PlayerEngine.self) private var engine
    @Environment(AccountStore.self) private var account
    @Environment(\.dot) private var dot
    @State private var comments: [(String, String)] = []
    /// The cover of the author's public copy of a playlist that lives on their phone.
    @State private var sharedCover: URL?
    /// A song on the post was tapped: open it in YouTube Music or the browser (18/12, Tyson: the native app does
    /// not play YouTube songs).
    @State private var picked: NewPick?

    /// The picture for whatever the post carries (useAttachCover in LoopPost.tsx): a song's cover, a web picture
    /// as is, or the public copy's cover for a playlist kept on the author's phone.
    private var cover: URL? {
        if let song = post.song {
            return song.thumbnail.map { ThumbURL.sized($0) } ?? StreamResolver.artworkCandidates(id: song.id).first
        }
        if let thumb = post.attachThumb { return ThumbURL.sized(thumb) }
        return sharedCover
    }

    private var hasPicture: Bool { cover != nil || post.card != nil }

    /// A share card (mock FeedShared, 18/12, Tyson): the card is the picture; like, comment and repost with their
    /// counts sit in the notch at the bottom left, ZYX at the bottom right.
    private func cardPicture(_ card: PostCard) -> some View {
        var get: (() -> Void)?
        if card.kind == .zyxsong {
            get = {
                if let shared = card.sharedEdits {
                    Log.add(.ui, "feed: Get lyrics & cover")
                    SongEdits.shared.incoming = shared
                }
            }
        }
        return PostCardView(card: card, notch: true, onGet: get)
            .clipShape(NotchShape())
            .overlay(alignment: .bottomLeading) {
                actions
                    .frame(width: NotchShape.cutW - 8, height: NotchShape.cutH - 8)
                    .background(DotRecessed(radius: 20))
            }
            .overlay(alignment: .topTrailing) {
                NavigationLink(value: ProfileRoute(id: post.userID, name: post.name)) { face(30) }
                    .buttonStyle(.plain)
                    .padding(12)
                    .accessibilityLabel(post.name)
            }
    }

    private var attachLine: String {
        "♪ \(post.attachTitle ?? post.song?.title ?? "")\((post.attachSubtitle ?? post.song?.artist).flatMap { $0.isEmpty ? nil : " — " + $0 } ?? "")"
    }

    /// Where a tap on the picture leads when the post carries something other than a song.
    private var attachRoute: MusicRoute? {
        guard post.attachSource == "yt", let id = post.attachID, !id.isEmpty else { return nil }
        switch post.attachKind {
        case "artist": return .artist(id: id, name: post.attachTitle ?? "")
        case "album": return .album(id: id, title: post.attachTitle ?? "")
        case "playlist": return .playlist(id: id, title: post.attachTitle ?? "")
        default: return nil
        }
    }

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            if let by = post.reposterName {
                Label("\(by) reposted", systemImage: "arrow.2.squarepath")
                    .font(.dot(15)).foregroundStyle(dot.text2)
                    .padding(.horizontal, 6).padding(.bottom, 8)
            }
            if let card = post.card {
                cardPicture(card)
            } else if cover != nil {
                picture
            } else {
                NavigationLink(value: ProfileRoute(id: post.userID, name: post.name)) {
                    HStack(spacing: 10) { face(36); nameLine }
                }
                .buttonStyle(.plain)
                .padding(.horizontal, 6)
            }
            if hasPicture {
                VStack(alignment: .leading, spacing: 2) {
                    nameLine
                }
                .padding(.horizontal, 6)
                .padding(.top, 10)
            }
            if !post.body.isEmpty {
                Text(post.body).font(.dot(17)).foregroundStyle(dot.text).padding(.horizontal, 6).padding(.top, 2)
            }
            if !hasPicture {
                if post.attachKind != nil {
                    Text(attachLine).font(.dot(15)).foregroundStyle(dot.text2).lineLimit(1)
                        .padding(.horizontal, 12).frame(maxWidth: .infinity, minHeight: 40, alignment: .leading)
                        .background(DotRecessed(radius: 20))
                        .padding(.top, 8)
                }
                actions.frame(maxWidth: 250).padding(.top, 8)
            }
            if !comments.isEmpty {
                VStack(alignment: .leading, spacing: 3) {
                    ForEach(comments.indices, id: \.self) { i in
                        (Text(comments[i].0 + " ").font(.dot(16, bold: true)) + Text(comments[i].1).font(.dot(16)))
                            .foregroundStyle(dot.text).lineLimit(2)
                    }
                    if post.comments > comments.count {
                        Button("View all \(post.comments) comments", action: onComments).font(.dot(15)).foregroundStyle(dot.text2)
                    }
                }
                .padding(.horizontal, 6)
                .padding(.top, 8)
            }
            Button(action: onComments) {
                Text("Add a comment…").font(.dot(17)).foregroundStyle(dot.text2)
                    .padding(.horizontal, 16).frame(maxWidth: .infinity, minHeight: 42, alignment: .leading)
                    .background(DotRecessed(radius: 21))
            }
            .buttonStyle(.plain)
            .padding(.top, 10)
        }
        .padding(10)
        .background(DotRaised(radius: 36))
        .task(id: post.id) {
            await loadSharedCover()
            await loadComments()
        }
        .sheet(item: $picked) { pick in
            NewOpenSheet(pick: pick).presentationDetents([.height(400)])
        }
    }

    private func open(_ song: MusicItem) {
        guard let link = URL(string: "https://music.youtube.com/watch?v=\(song.id)") else { return }
        Log.add(.ui, "feed: song on a post tapped")
        picked = NewPick(title: song.title, artist: song.artist, artistId: nil, art: song.thumbnail, link: link, source: .youtube)
    }

    private var picture: some View {
        ZStack(alignment: .topLeading) {
            if let song = post.song {
                Button { open(song) } label: { coverArt }
                    .buttonStyle(.plain)
                    .accessibilityLabel("Open \(song.title)")
            } else if let route = attachRoute {
                NavigationLink(value: route) { coverArt }
                    .buttonStyle(.plain)
                    .accessibilityLabel(post.attachTitle ?? "")
            } else {
                coverArt
            }

            NavigationLink(value: ProfileRoute(id: post.userID, name: post.name)) {
                HStack(spacing: 9) {
                    face(32).padding(4).background(Circle().fill(dot.text))
                    VStack(alignment: .leading, spacing: 0) {
                        Text(post.name).font(.dot(18, bold: true)).foregroundStyle(.white).lineLimit(1)
                        Text(attachLine)
                            .font(.dot(15)).foregroundStyle(.white.opacity(0.9)).lineLimit(1)
                    }
                }
            }
            .buttonStyle(.plain)
            .padding(12)

        }
        .frame(height: 254)
        .clipShape(NotchShape())
        .overlay(alignment: .bottomLeading) {
            actions
                .frame(width: NotchShape.cutW - 8, height: NotchShape.cutH - 8)
                .background(DotRecessed(radius: 20))
        }
    }

    private var coverArt: some View {
        RemoteImage(url: cover, radius: 0)
            .id(cover)
            .overlay(LinearGradient(stops: [.init(color: .black.opacity(0.45), location: 0), .init(color: .clear, location: 0.35),
                                            .init(color: .black.opacity(0.25), location: 1)], startPoint: .top, endPoint: .bottom))
    }

    private var actions: some View {
        HStack(spacing: 0) {
            // the counts sit next to their buttons, inside the notch (18/12, Tyson)
            action(post.liked ? "heart.fill" : "heart", "Like", count: post.likes, tint: post.liked ? dot.red : dot.text,
                   enabled: account.isSignedIn, onLike)
            action("bubble.left", "Comment", count: post.comments, tint: dot.text, enabled: true, onComments)
            action("arrow.2.squarepath", "Repost", count: post.reposts, tint: post.reposted ? dot.red : dot.text,
                   enabled: account.isSignedIn, onRepost)
        }
    }

    private func action(_ symbol: String, _ label: String, count: Int, tint: Color, enabled: Bool,
                        _ run: @escaping () -> Void) -> some View {
        Button(action: run) {
            HStack(spacing: 4) {
                Image(systemName: symbol).font(.system(size: 17, weight: .semibold)).foregroundStyle(tint)
                if count > 0 {
                    Text("\(count)").font(.dot(14, bold: true)).foregroundStyle(dot.text).monospacedDigit()
                }
            }
            .frame(maxWidth: .infinity, minHeight: 40)
            .contentShape(Rectangle())
        }
        .buttonStyle(DotPressStyle())
        .disabled(!enabled)
        .accessibilityLabel(count > 0 ? "\(label), \(count)" : label)
    }

    private var nameLine: some View {
        (Text(post.name).font(.dot(17, bold: true)).foregroundStyle(dot.text)
         + Text(" · " + post.createdAt.formatted(.relative(presentation: .named))).font(.dot(15)).foregroundStyle(dot.text2))
            .lineLimit(1)
    }

    private func face(_ size: CGFloat) -> some View {
        Circle().fill(Community.color(post.avatarColor))
            .overlay {
                if let url = post.avatarURL {
                    RemoteImage(url: url, radius: size / 2)
                } else {
                    Text(String(post.name.prefix(1)).uppercased()).font(.dot(size * 0.45, bold: true)).foregroundStyle(.white)
                }
            }
            .frame(width: size, height: size)
            .clipShape(Circle())
    }

    /// A playlist on the author's phone has a picture path that only works there; its public copy on the server
    /// has a cover, or failing that the first song's picture (sharedPlaylistCover in src/data/community.ts).
    private func loadSharedCover() async {
        guard post.song == nil, post.attachThumb == nil, sharedCover == nil, post.attachSource == "local",
              let owner = post.attachOwner, let local = post.attachID,
              let id = local.addingPercentEncoding(withAllowedCharacters: .alphanumerics),
              let data = try? await account.api("rest/v1/shared_playlists?select=cover_url,first:tracks-%3E0-%3E%3Ethumb&user_id=eq.\(owner)&local_id=eq.\(id)&limit=1", method: "GET"),
              let row = (JSONWalk.parse(data) as? [[String: Any]])?.first else { return }
        let text = [row["cover_url"] as? String, row["first"] as? String].compactMap { $0 }.first { $0.lowercased().hasPrefix("http") }
        if let text, let url = URL(string: text) { sharedCover = ThumbURL.sized(url) }
    }

    private func loadComments() async {
        guard post.comments > 0, comments.isEmpty,
              let data = try? await account.api("rest/v1/rpc/comment_rows", body: ["p_post": post.id]),
              let rows = JSONWalk.parse(data) as? [[String: Any]] else { return }
        comments = rows.prefix(2).map { ($0["display_name"] as? String ?? "ZYX user", $0["body"] as? String ?? "") }
    }
}
