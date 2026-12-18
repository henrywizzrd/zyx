import SwiftUI
import UIKit
import CoreImage
import ZYXCore

/// A share card on a post (mocks ShareLyrics, ShareSong, FeedWeek, 18/12, Tyson): a lyrics card or a song card made
/// from the player, or someone's week from Most played. Kept in the post's `attach` (kind "lyrics", "songcard" or
/// "week"), with the song's cover as a small JPEG so friends see it without the file.
struct PostCard: Equatable {
    enum Kind: String { case lyrics, songcard, week, zyxsong }

    let kind: Kind
    let title: String
    let artist: String
    var lines: [String] = []
    /// The card's colour, "#RRGGBB" (taken from the cover).
    var tint: String = "#5E9390"
    /// The cover as base64 JPEG, about 200 px.
    var cover: String?
    // My week
    var label: String = ""
    var minutes: Int?
    var days: [Int] = []
    var top: [[String]] = []
    /// Lyrics file posts: the edits (SongEdits.Shared as JSON), for Get lyrics & cover.
    var shared: Data?

    var sharedEdits: SongEdits.Shared? { shared.flatMap { try? JSONDecoder().decode(SongEdits.Shared.self, from: $0) } }

    init(kind: Kind, title: String, artist: String) {
        self.kind = kind
        self.title = title
        self.artist = artist
    }

    init?(_ attach: [String: Any]) {
        guard let raw = attach["kind"] as? String, let kind = Kind(rawValue: raw) else { return nil }
        self.kind = kind
        title = attach["title"] as? String ?? ""
        artist = attach["subtitle"] as? String ?? ""
        lines = attach["lines"] as? [String] ?? []
        tint = attach["tint"] as? String ?? "#5E9390"
        cover = attach["cover"] as? String
        label = attach["label"] as? String ?? ""
        minutes = (attach["minutes"] as? NSNumber)?.intValue
        days = (attach["days"] as? [NSNumber])?.map(\.intValue) ?? []
        top = attach["top"] as? [[String]] ?? []
        if let edits = attach["edits"], JSONSerialization.isValidJSONObject(edits) {
            shared = try? JSONSerialization.data(withJSONObject: edits)
        }
    }

    var attach: [String: Any] {
        var out: [String: Any] = ["kind": kind.rawValue, "title": title, "subtitle": artist, "source": "card", "tint": tint]
        if !lines.isEmpty { out["lines"] = lines }
        if let cover { out["cover"] = cover }
        if kind == .week {
            out["label"] = label
            if let minutes { out["minutes"] = minutes }
            out["days"] = days
            out["top"] = top
        }
        if let shared, let edits = try? JSONSerialization.jsonObject(with: shared) { out["edits"] = edits }
        return out
    }

    var coverImage: UIImage? { cover.flatMap { Data(base64Encoded: $0) }.flatMap(UIImage.init(data:)) }

    static func color(_ hex: String) -> Color {
        guard hex.hasPrefix("#"), hex.count == 7, let value = UInt32(hex.dropFirst(), radix: 16) else { return Color(hex: 0x5E9390) }
        return Color(hex: value)
    }
}

/// The card itself. `notch`: room is left at the bottom for the notch with like, comment and repost.
struct PostCardView: View {
    let card: PostCard
    var notch = false
    /// Lyrics file posts: Get lyrics & cover.
    var onGet: (() -> Void)? = nil

    private let ink = Color(hex: 0x0E0E0E)

    var body: some View {
        Group {
            switch card.kind {
            case .lyrics: lyrics
            case .songcard: song
            case .week: week
            case .zyxsong: edits
            }
        }
        .padding(20)
        .padding(.bottom, notch ? NotchShape.cutH - 4 : 0)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(card.kind == .week ? Color(hex: 0x0E0E0E) : card.kind == .zyxsong ? Color(hex: 0xE6E6E2) : PostCard.color(card.tint))
        .overlay(alignment: .bottomTrailing) { logo.padding(18) }
        .clipShape(RoundedRectangle(cornerRadius: 26, style: .continuous))
    }

    private var logo: some View {
        HStack(alignment: .top, spacing: 1) {
            Text("ZYX").font(.dot(20, bold: true))
            Circle().fill(Color(hex: 0xC8382E)).frame(width: 5, height: 5)
        }
        .foregroundStyle(card.kind == .week ? .white : ink)
        .accessibilityHidden(true)
    }

    private var art: some View {
        Group {
            if let image = card.coverImage {
                Image(uiImage: image).resizable().scaledToFill()
            } else {
                Rectangle().fill(.black.opacity(0.12)).overlay(Image(systemName: "music.note").foregroundStyle(ink.opacity(0.5)))
            }
        }
    }

    private var header: some View {
        HStack(spacing: 12) {
            art.frame(width: 46, height: 46).clipShape(RoundedRectangle(cornerRadius: 8, style: .continuous))
            VStack(alignment: .leading, spacing: 1) {
                Text(card.title).font(.dot(16, bold: true)).lineLimit(1)
                Text(card.artist).font(.dot(14, bold: true)).opacity(0.75).lineLimit(1)
            }
        }
        .foregroundStyle(ink)
    }

    private var lyrics: some View {
        VStack(alignment: .leading, spacing: 22) {
            header
            Text(card.lines.joined(separator: "\n"))
                .font(.dot(26, bold: true)).foregroundStyle(ink)
                .lineSpacing(2)
                .fixedSize(horizontal: false, vertical: true)
                .padding(.bottom, notch ? 6 : 34)
        }
    }

    private var song: some View {
        VStack(alignment: .leading, spacing: 14) {
            art.aspectRatio(1, contentMode: .fit).clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
            VStack(alignment: .leading, spacing: 2) {
                Text(card.title).font(.dot(23, bold: true)).lineLimit(2)
                Text(card.artist).font(.dot(16, bold: true)).opacity(0.75).lineLimit(1)
            }
            .foregroundStyle(ink)
            .padding(.bottom, notch ? 4 : 30)
        }
    }

    /// "Made lyrics for a song" (mock FeedGet): the song, what comes with it, the first lines, Get lyrics & cover.
    private var edits: some View {
        let shared = card.sharedEdits
        let lyrics = shared?.lyrics
        let first = lyrics.map { l in
            (l.timed && !l.lines.isEmpty ? l.lines.sorted { $0.start < $1.start }.map(\.text) : l.text.components(separatedBy: .newlines))
                .filter { !$0.trimmingCharacters(in: .whitespaces).isEmpty && $0 != SongEdits.musicMark }
        } ?? []
        var parts: [String] = []
        if let lyrics { parts.append(lyrics.timed ? "Timed lyrics · \(lyrics.lines.count) lines" : "Lyrics") }
        if shared?.cover != nil { parts.append("cover") }
        return VStack(alignment: .leading, spacing: 12) {
            HStack(spacing: 12) {
                art.frame(width: 76, height: 76).clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
                VStack(alignment: .leading, spacing: 3) {
                    Text(card.title).font(.dot(17, bold: true)).lineLimit(2)
                    Text([card.artist, shared?.duration.map { Core.clock($0) }].compactMap { $0 }.joined(separator: " · "))
                        .font(.dot(12)).opacity(0.7).lineLimit(1)
                    if !parts.isEmpty {
                        Text(parts.joined(separator: ", ")).font(.dot(11, bold: true))
                            .padding(.horizontal, 8).padding(.vertical, 2)
                            .background(Capsule().fill(ink.opacity(0.08)))
                    }
                }
            }
            if !first.isEmpty {
                Text(first.prefix(2).joined(separator: "\n")).font(.dot(13)).opacity(0.7).lineLimit(2)
            }
            if let onGet {
                Button(action: onGet) {
                    HStack(spacing: 8) {
                        Image(systemName: "doc.badge.plus").font(.system(size: 15, weight: .semibold))
                        Text("Get lyrics & cover").font(.dot(15, bold: true))
                    }
                    .foregroundStyle(.white)
                    .frame(maxWidth: .infinity).frame(height: 46)
                    .background(Capsule().fill(ink))
                }
                .buttonStyle(DotPressStyle())
            }
        }
        .foregroundStyle(ink)
        .padding(.bottom, notch ? 6 : 30)
    }

    private var week: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text(card.label).font(.dot(13)).foregroundStyle(.white.opacity(0.6))
            if let minutes = card.minutes {
                Text(OfflineShare.time(minutes)).font(.dot(36, bold: true)).foregroundStyle(.white)
            }
            if card.days.count == 7 {
                let most = max(card.days.max() ?? 1, 1)
                HStack(alignment: .bottom, spacing: 5) {
                    ForEach(Array(card.days.enumerated()), id: \.offset) { k, value in
                        RoundedRectangle(cornerRadius: 5, style: .continuous)
                            .fill(.white.opacity(k == 6 ? 1 : 0.28))
                            .frame(height: max(6, CGFloat(value) / CGFloat(most) * 56))
                            .frame(maxWidth: .infinity)
                    }
                }
                .frame(height: 58, alignment: .bottom)
            }
            if !card.top.isEmpty {
                VStack(alignment: .leading, spacing: 8) {
                    ForEach(Array(card.top.prefix(3).enumerated()), id: \.offset) { k, row in
                        HStack(spacing: 10) {
                            Text("\(k + 1)").font(.dot(15, bold: true)).foregroundStyle(k == 0 ? Color(hex: 0xFF7A6E) : .white)
                                .frame(width: 18)
                            Text(row.first ?? "").font(.dot(14, bold: true)).foregroundStyle(.white).lineLimit(1)
                            Spacer(minLength: 0)
                            if row.count > 2 { Text("\(row[2]) plays").font(.dot(12)).foregroundStyle(.white.opacity(0.7)) }
                        }
                    }
                }
            }
            Color.clear.frame(height: notch ? 0 : 26)
        }
    }
}

// MARK: Making a card

@MainActor
enum OfflineShare {
    static func time(_ minutes: Int) -> String {
        minutes >= 60 ? "\(minutes / 60) h \(minutes % 60) min" : "\(minutes) min"
    }

    /// The cover's average colour, made soft enough for dark words on it.
    static func tint(for image: UIImage?) -> String {
        guard let image, let input = CIImage(image: image) else { return "#5E9390" }
        let filter = CIFilter(name: "CIAreaAverage", parameters: [kCIInputImageKey: input, kCIInputExtentKey: CIVector(cgRect: input.extent)])
        guard let output = filter?.outputImage else { return "#5E9390" }
        var px = [UInt8](repeating: 0, count: 4)
        CIContext(options: [.workingColorSpace: NSNull()]).render(output, toBitmap: &px, rowBytes: 4,
                                                                 bounds: CGRect(x: 0, y: 0, width: 1, height: 1), format: .RGBA8, colorSpace: nil)
        var h: CGFloat = 0, s: CGFloat = 0, b: CGFloat = 0, a: CGFloat = 0
        UIColor(red: CGFloat(px[0]) / 255, green: CGFloat(px[1]) / 255, blue: CGFloat(px[2]) / 255, alpha: 1)
            .getHue(&h, saturation: &s, brightness: &b, alpha: &a)
        let soft = UIColor(hue: h, saturation: min(max(s, 0.18), 0.45), brightness: min(max(b, 0.62), 0.78), alpha: 1)
        var r: CGFloat = 0, g: CGFloat = 0, bl: CGFloat = 0
        soft.getRed(&r, green: &g, blue: &bl, alpha: &a)
        return String(format: "#%02X%02X%02X", Int(r * 255), Int(g * 255), Int(bl * 255))
    }

    /// A small JPEG of the cover for the post (about 200 px).
    static func smallCover(_ image: UIImage?, side: CGFloat = 200) -> String? {
        guard let image else { return nil }
        let small = UIGraphicsImageRenderer(size: CGSize(width: side, height: side)).image { _ in
            let scale = max(side / image.size.width, side / image.size.height)
            let size = CGSize(width: image.size.width * scale, height: image.size.height * scale)
            image.draw(in: CGRect(x: (side - size.width) / 2, y: (side - size.height) / 2, width: size.width, height: size.height))
        }
        return small.jpegData(compressionQuality: 0.7)?.base64EncodedString()
    }

    static func coverImage(_ id: String) -> UIImage? {
        guard OfflineStore.shared.song(id)?.hasCover == true else { return nil }
        return UIImage(contentsOfFile: OfflineStore.coverURL(id).path)
    }

    /// The song's lines, in order (timed lines by time, text by line), music marks and empty lines left out.
    @MainActor static func lines(_ id: String) -> [String] {
        guard let lyrics = SongEdits.shared.edit(id)?.lyrics, !lyrics.isEmpty else { return [] }
        let raw = lyrics.timed && !lyrics.lines.isEmpty
            ? lyrics.lines.sorted { $0.start < $1.start }.map(\.text)
            : lyrics.text.components(separatedBy: .newlines)
        return raw.map { $0.trimmingCharacters(in: .whitespaces) }.filter { !$0.isEmpty && $0 != SongEdits.musicMark }
    }

    /// A song's saved edits as a post: the same as a .zyxsong file, with the cover made small.
    @MainActor static func editsCard(_ id: String) -> PostCard? {
        guard let song = OfflineStore.shared.song(id), let edit = SongEdits.shared.edit(id) else { return nil }
        let small = smallCover(coverImage(id), side: 400)
        let shared = SongEdits.Shared(key: song.key ?? OfflineStore.makeKey(song.title, song.duration), title: song.title,
                                      artist: song.artist, album: edit.album, duration: song.duration, lyrics: edit.lyrics, cover: small)
        var card = PostCard(kind: .zyxsong, title: song.title, artist: song.artist)
        card.cover = smallCover(coverImage(id))
        card.shared = try? JSONEncoder().encode(shared)
        return card
    }

    @MainActor static func render(_ card: PostCard) -> UIImage? {
        let renderer = ImageRenderer(content: PostCardView(card: card).frame(width: 360))
        renderer.scale = 3
        return renderer.uiImage
    }

    /// Posts the card on ZYX.
    @MainActor static func post(_ card: PostCard, text: String, account: AccountStore) async -> Bool {
        let body: [String: Any] = ["body": String(text.trimmingCharacters(in: .whitespacesAndNewlines).prefix(500)), "attach": card.attach]
        do {
            try await account.api("rest/v1/posts", body: body)
            Log.add(.ui, "feed: \(card.kind.rawValue) card posted")
            return true
        } catch {
            Log.add(.error, "feed: card could not be posted: \(error.localizedDescription)")
            return false
        }
    }
}

// MARK: The share sheet from the player

/// Share from the player (mocks ShareLyrics, ShareSong, ShareLines): a song card or a lyrics card in the cover's
/// colour, Choose lines, then Post on ZYX or Share… (the system sheet: Stories, Messages, Save Image…).
struct ShareCardSheet: View {
    let songID: String
    @Environment(AccountStore.self) private var account
    @Environment(\.dismiss) private var dismiss
    @State private var showLyrics = false
    @State private var picked: ClosedRange<Int>?
    @State private var choosing = false
    @State private var posting = false
    @State private var caption = ""
    @State private var note: String?
    @State private var tint = "#5E9390"
    @State private var cover: UIImage?
    /// The cover made small once, for the post.
    @State private var smallCover: String?

    private var song: OfflineStore.Song? { OfflineStore.shared.song(songID) }
    private var allLines: [String] { OfflineShare.lines(songID) }

    private var card: PostCard {
        var c = PostCard(kind: showLyrics ? .lyrics : .songcard, title: song?.title ?? "", artist: song?.artist ?? "")
        c.tint = tint
        c.cover = smallCover
        if showLyrics {
            let lines = allLines
            let range = picked ?? 0...min(1, max(lines.count - 1, 0))
            c.lines = lines.isEmpty ? [] : Array(lines[range.clamped(to: 0...(lines.count - 1))])
        }
        return c
    }

    var body: some View {
        VStack(spacing: 16) {
            Capsule().fill(.white.opacity(0.3)).frame(width: 40, height: 5).padding(.top, 10)
            ScrollView {
                VStack(spacing: 16) {
                    PostCardView(card: card).frame(width: 300).padding(.top, 14)
                    switcher
                    if showLyrics {
                        if allLines.isEmpty {
                            Text("This song has no lyrics yet. Add them in Edit song.")
                                .font(.dot(14)).foregroundStyle(.white.opacity(0.7)).multilineTextAlignment(.center)
                        } else {
                            Button { choosing = true } label: {
                                Label("Choose lines", systemImage: "pencil")
                                    .font(.dot(15, bold: true)).foregroundStyle(.white)
                                    .padding(.horizontal, 18).frame(height: 44)
                                    .background(Capsule().fill(.white.opacity(0.12)))
                            }
                        }
                    }
                    TextField("", text: $caption, prompt: Text("Say something (optional)").foregroundColor(.white.opacity(0.45)),
                              axis: .vertical)
                        .font(.dot(15)).foregroundStyle(.white).lineLimit(1...3)
                        .padding(14)
                        .background(RoundedRectangle(cornerRadius: 18, style: .continuous).fill(.white.opacity(0.08)))
                        .padding(.horizontal, 20)
                    if let note { Text(note).font(.dot(13)).foregroundStyle(.white.opacity(0.75)) }
                }
            }
            Divider().overlay(.white.opacity(0.12))
            targets.padding(.bottom, 8)
        }
        .frame(maxWidth: .infinity)
        .background(Color(hex: 0x2A2A29).ignoresSafeArea())
        .preferredColorScheme(.dark)
        .sheet(isPresented: $choosing) {
            ChooseLinesView(lines: allLines, tint: PostCard.color(tint), picked: $picked)
        }
        .onAppear {
            cover = OfflineShare.coverImage(songID)
            tint = OfflineShare.tint(for: cover)
            smallCover = OfflineShare.smallCover(cover)
            Log.add(.ui, "share card: opened")
        }
    }

    private var switcher: some View {
        HStack(spacing: 2) {
            side("Song", on: !showLyrics) { showLyrics = false }
            side("Lyrics", on: showLyrics) { showLyrics = true }
        }
        .padding(4)
        .background(Capsule().fill(.white.opacity(0.12)))
    }

    private func side(_ title: String, on: Bool, action: @escaping () -> Void) -> some View {
        Button {
            withAnimation(.easeOut(duration: 0.18)) { action() }
        } label: {
            Text(title).font(.dot(15, bold: true)).foregroundStyle(on ? Color(hex: 0x0E0E0E) : .white)
                .padding(.horizontal, 18).frame(height: 38)
                .background { if on { Capsule().fill(.white) } }
        }
        .accessibilityAddTraits(on ? .isSelected : [])
    }

    private var targets: some View {
        HStack(alignment: .top, spacing: 18) {
            target("Post on ZYX", symbol: "text.bubble.fill", light: true) {
                guard account.isSignedIn else { note = "Sign in to post on ZYX"; return }
                guard !(showLyrics && card.lines.isEmpty) else { note = "Pick some lines first"; return }
                posting = true
                Task {
                    let ok = await OfflineShare.post(card, text: caption, account: account)
                    posting = false
                    if ok { dismiss() } else { note = "Couldn't post. Try again." }
                }
            }
            .disabled(posting)
            if let image = OfflineShare.render(card) {
                ShareLink(item: Image(uiImage: image), preview: SharePreview(card.title, image: Image(uiImage: image))) {
                    targetLabel("Share…", symbol: "square.and.arrow.up", light: false)
                }
            }
        }
        .padding(.horizontal, 20)
    }

    private func target(_ title: String, symbol: String, light: Bool, action: @escaping () -> Void) -> some View {
        Button(action: action) { targetLabel(title, symbol: symbol, light: light) }
    }

    private func targetLabel(_ title: String, symbol: String, light: Bool) -> some View {
        VStack(spacing: 6) {
            Image(systemName: symbol).font(.system(size: 22, weight: .semibold))
                .foregroundStyle(light ? Color(hex: 0x0E0E0E) : .white)
                .frame(width: 58, height: 58)
                .background(Circle().fill(light ? .white : .white.opacity(0.14)))
            Text(title).font(.dot(12)).foregroundStyle(.white)
        }
    }
}

/// Choose lines (mock ShareLines): tap up to four lines in a row, on the card's colour.
struct ChooseLinesView: View {
    let lines: [String]
    let tint: Color
    @Binding var picked: ClosedRange<Int>?
    @Environment(\.dismiss) private var dismiss

    var body: some View {
        VStack(alignment: .leading, spacing: 10) {
            HStack {
                Button("Cancel") { dismiss() }.font(.dot(16, bold: true))
                Spacer()
                Text("Choose lines").font(.dot(18, bold: true))
                Spacer()
                Button("Done") { dismiss() }
                    .font(.dot(15, bold: true)).foregroundStyle(.white)
                    .padding(.horizontal, 16).frame(height: 38).background(Capsule().fill(Color(hex: 0x0E0E0E)))
            }
            .foregroundStyle(Color(hex: 0x0E0E0E))
            Text("Tap up to 4 lines in a row · \(picked?.count ?? 0) picked")
                .font(.dot(13, bold: true)).foregroundStyle(Color(hex: 0x0E0E0E).opacity(0.6))
            ScrollView {
                VStack(alignment: .leading, spacing: 4) {
                    ForEach(Array(lines.enumerated()), id: \.offset) { k, line in
                        let on = picked?.contains(k) == true
                        Button { tap(k) } label: {
                            Text(line).font(.dot(20, bold: true)).multilineTextAlignment(.leading)
                                .foregroundStyle(on ? Color(hex: 0x0E0E0E) : Color(hex: 0x0E0E0E).opacity(0.5))
                                .padding(.horizontal, 14).padding(.vertical, 10)
                                .frame(maxWidth: .infinity, alignment: .leading)
                                .background { if on { RoundedRectangle(cornerRadius: 14, style: .continuous).fill(.white) } }
                        }
                        .accessibilityAddTraits(on ? .isSelected : [])
                    }
                }
            }
        }
        .padding(20)
        .background(tint.ignoresSafeArea())
        .preferredColorScheme(.light)
    }

    /// Next to the picked lines (and under four): add it; anywhere else: start again from it.
    private func tap(_ k: Int) {
        UISelectionFeedbackGenerator().selectionChanged()
        guard let range = picked else { picked = k...k; return }
        if k == range.upperBound + 1, range.count < 4 {
            picked = range.lowerBound...k
        } else if k == range.lowerBound - 1, range.count < 4 {
            picked = k...range.upperBound
        } else {
            picked = k...k
        }
    }
}

// MARK: Share my week

/// Share my week (mock FeedWeek): minutes this week, a bar for each day, the top three; post it on ZYX.
struct ShareWeekSheet: View {
    @Environment(AccountStore.self) private var account
    @Environment(\.dot) private var dot
    @Environment(\.dismiss) private var dismiss
    @State private var showTime = true
    @State private var showTop = true
    @State private var caption = ""
    @State private var posting = false
    @State private var note: String?

    private var card: PostCard {
        let stats = OfflineStats.shared
        var c = PostCard(kind: .week, title: "My week", artist: "")
        let f = DateFormatter()
        f.setLocalizedDateFormatFromTemplate("MMM d")
        c.label = "My week · \(f.string(from: OfflineStats.start(of: .week))) – \(f.string(from: Date()))"
        c.minutes = showTime ? stats.minutes(.week) : nil
        c.days = stats.lastSevenDays().map(\.minutes)
        if showTop {
            c.top = stats.top(.week, limit: 3).compactMap { item in
                OfflineStore.shared.song(item.id).map { [$0.title, $0.artist, "\(item.count)"] }
            }
        }
        return c
    }

    var body: some View {
        VStack(alignment: .leading, spacing: 14) {
            HStack {
                Button("Cancel") { dismiss() }.font(.dot(16, bold: true)).foregroundStyle(dot.text)
                Spacer()
                Text("Share my week").font(.dot(18, bold: true)).foregroundStyle(dot.text)
                Spacer()
                Button {
                    guard account.isSignedIn else { note = "Sign in to post on ZYX"; return }
                    posting = true
                    Task {
                        let ok = await OfflineShare.post(card, text: caption, account: account)
                        posting = false
                        if ok { dismiss() } else { note = "Couldn't post. Try again." }
                    }
                } label: {
                    Text("Post").font(.dot(15, bold: true)).foregroundStyle(dot.bg)
                        .padding(.horizontal, 16).frame(height: 38).background(Capsule().fill(dot.text))
                }
                .disabled(posting)
            }
            ScrollView {
                VStack(alignment: .leading, spacing: 14) {
                    PostCardView(card: card)
                    VStack(spacing: 0) {
                        Toggle("Show listening time", isOn: $showTime).font(.dot(15)).padding(.vertical, 6)
                        Toggle("Show top 3 songs", isOn: $showTop).font(.dot(15)).padding(.vertical, 6)
                    }
                    .tint(dot.text)
                    .padding(.horizontal, 14).padding(.vertical, 6)
                    .background(DotRaised(radius: 20))
                    TextField("Say something (optional)", text: $caption, axis: .vertical)
                        .font(.dot(15)).lineLimit(1...3)
                        .padding(14).background(DotRaised(radius: 20))
                    if let note { Text(note).font(.dot(13)).foregroundStyle(dot.text2) }
                }
            }
        }
        .padding(20)
        .background(dot.bg.ignoresSafeArea())
    }
}
