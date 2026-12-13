import SwiftUI
import ZYXCore

/// The image's outline with the notch cut from its bottom-left corner (notchPath in src/components/feed/LoopPost.tsx).
struct NotchShape: Shape {
    static let cutW: CGFloat = 176
    static let cutH: CGFloat = 52
    static let r: CGFloat = 22
    static let ro: CGFloat = 26

    func path(in rect: CGRect) -> Path {
        let w = rect.width, h = rect.height
        let (cw, ch, r, ro) = (Self.cutW, Self.cutH, Self.r, Self.ro)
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

    private var cover: URL? {
        guard let song = post.song else { return nil }
        return song.thumbnail.map { ThumbURL.sized($0) } ?? StreamResolver.artworkCandidates(id: song.id).first
    }

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            if let by = post.reposterName {
                Label("\(by) reposted", systemImage: "arrow.2.squarepath")
                    .font(.dot(15)).foregroundStyle(dot.text2)
                    .padding(.horizontal, 6).padding(.bottom, 8)
            }
            if post.song != nil {
                picture
            } else {
                HStack(spacing: 10) { face(36); nameLine }
                    .padding(.horizontal, 6)
                actions.padding(.top, 10).frame(maxWidth: 200)
            }
            if post.song != nil {
                VStack(alignment: .leading, spacing: 2) {
                    nameLine
                }
                .padding(.horizontal, 6)
                .padding(.top, 10)
            }
            if !post.body.isEmpty {
                Text(post.body).font(.dot(17)).foregroundStyle(dot.text).padding(.horizontal, 6).padding(.top, 2)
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
        .task(id: post.id) { await loadComments() }
    }

    private var picture: some View {
        ZStack(alignment: .topLeading) {
            Button { if let song = post.song { engine.play(items: [song]) } } label: {
                RemoteImage(url: cover, radius: 0)
                    .overlay(LinearGradient(stops: [.init(color: .black.opacity(0.45), location: 0), .init(color: .clear, location: 0.35),
                                                    .init(color: .black.opacity(0.25), location: 1)], startPoint: .top, endPoint: .bottom))
            }
            .buttonStyle(.plain)
            .accessibilityLabel("Play \(post.song?.title ?? "")")

            NavigationLink(value: ProfileRoute(id: post.userID, name: post.name)) {
                HStack(spacing: 9) {
                    face(32).padding(4).background(Circle().fill(dot.text))
                    VStack(alignment: .leading, spacing: 0) {
                        Text(post.name).font(.dot(18, bold: true)).foregroundStyle(.white).lineLimit(1)
                        Text("♪ \(post.song?.title ?? "")\(post.song?.artist.map { " — " + $0 } ?? "")")
                            .font(.dot(15)).foregroundStyle(.white.opacity(0.9)).lineLimit(1)
                    }
                }
            }
            .buttonStyle(.plain)
            .padding(12)

            if post.likes > 0 {
                HStack(spacing: 5) {
                    Image(systemName: "heart.fill").font(.system(size: 12))
                    Text("\(post.likes) liked").font(.dot(16, bold: true))
                }
                .foregroundStyle(.white)
                .padding(14)
                .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .bottomTrailing)
            }
        }
        .frame(height: 254)
        .clipShape(NotchShape())
        .overlay(alignment: .bottomLeading) {
            actions
                .frame(width: NotchShape.cutW - 8, height: NotchShape.cutH - 8)
                .background(DotRecessed(radius: 20))
        }
    }

    private var actions: some View {
        HStack(spacing: 0) {
            action(post.liked ? "heart.fill" : "heart", "Like", tint: post.liked ? dot.red : dot.text, enabled: account.isSignedIn, onLike)
            action("bubble.left", "Comment", tint: dot.text, enabled: true, onComments)
            action("arrow.2.squarepath", "Repost", tint: post.reposted ? dot.red : dot.text, enabled: account.isSignedIn, onRepost)
            if let song = post.song, let url = URL(string: "https://music.youtube.com/watch?v=\(song.id)") {
                ShareLink(item: url) {
                    Image(systemName: "paperplane").font(.system(size: 19, weight: .semibold)).foregroundStyle(dot.text)
                        .frame(maxWidth: .infinity, minHeight: 40)
                }
                .accessibilityLabel("Share")
            }
        }
    }

    private func action(_ symbol: String, _ label: String, tint: Color, enabled: Bool, _ run: @escaping () -> Void) -> some View {
        Button(action: run) {
            Image(systemName: symbol).font(.system(size: 19, weight: .semibold)).foregroundStyle(tint)
                .frame(maxWidth: .infinity, minHeight: 40)
        }
        .buttonStyle(DotPressStyle())
        .disabled(!enabled)
        .accessibilityLabel(label)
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

    private func loadComments() async {
        guard post.comments > 0, comments.isEmpty,
              let data = try? await account.api("rest/v1/rpc/comment_rows", body: ["p_post": post.id]),
              let rows = JSONWalk.parse(data) as? [[String: Any]] else { return }
        comments = rows.prefix(2).map { ($0["display_name"] as? String ?? "ZYX user", $0["body"] as? String ?? "") }
    }
}
