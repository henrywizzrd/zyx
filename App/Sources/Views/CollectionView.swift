import SwiftUI
import UIKit
import ZYXCore

/// My Collection (src/screens/MyCollectionScreen.tsx on lab): a globe that fills the screen, covered in 112 cards of
/// four sizes (CollectionLayout). The flat surface wraps both ways and a Metal shader bends it like the near side of
/// a ball, so dragging never reaches an edge. "+" adds to the next empty place, a tap on an empty card adds into
/// that place, a tap on a card shows it with Play / Move / Remove. Edit: tap a card, then where it goes (two cards
/// swap). Private, kept on this phone.
struct CollectionView: View {
    @Environment(PlayerEngine.self) private var engine
    @Environment(LibraryStore.self) private var store
    @Environment(AppModel.self) private var model
    @Environment(\.dismiss) private var dismiss
    @State private var texture: UIImage?
    @State private var cam = CGPoint(x: CollectionLayout.width / 2, y: CollectionLayout.height / 2)
    @State private var dragStart: CGPoint?
    @State private var glide: Task<Void, Never>?
    @State private var picking: Int?          // place being filled (-1: next free one)
    @State private var detail: Int?
    @State private var editing = false
    @State private var picked: Int?
    @State private var openPlaylist: UUID?

    private static let room = Color(hex: 0x07060B)
    private static let ink = Color(hex: 0xF2F2EE)
    private static let pad: CGFloat = 160

    var body: some View {
        GeometryReader { geo in
            let size = geo.size
            let radius = max(size.width, size.height) * 0.64
            ZStack(alignment: .top) {
                Self.room.ignoresSafeArea()
                globe(size: size, radius: radius)
                    .ignoresSafeArea()
                LinearGradient(stops: [.init(color: Self.room, location: 0.35), .init(color: Self.room.opacity(0), location: 1)],
                               startPoint: .top, endPoint: .bottom)
                    .frame(height: geo.safeAreaInsets.top + 150)
                    .ignoresSafeArea(edges: .top)
                    .allowsHitTesting(false)
                header
                if editing {
                    Text(picked == nil ? "Tap a card to move it" : "Now tap where it goes")
                        .font(.dot(15)).foregroundStyle(Self.ink.opacity(0.8)).padding(.top, 70)
                }
            }
        }
        .toolbar(.hidden, for: .navigationBar)
        .task(id: textureKey) { texture = await Self.drawTexture(slots: store.library.collection, store: store) }
        .sheet(item: Binding(get: { picking.map(Pick.init) }, set: { picking = $0?.slot })) { pick in
            CollectionPicker(slot: pick.slot == -1 ? nil : pick.slot).zyx(model).presentationDetents([.medium, .large])
        }
        .sheet(item: Binding(get: { detail.map(Pick.init) }, set: { detail = $0?.slot })) { pick in
            CardDetail(slot: pick.slot, onPlay: { play(pick.slot) }, onMove: { detail = nil; editing = true; picked = pick.slot })
                .zyx(model).presentationDetents([.height(430)])
        }
        .navigationDestination(item: $openPlaylist) { PlaylistView(id: $0) }
    }

    private struct Pick: Identifiable { let slot: Int; var id: Int { slot } }

    // MARK: Globe

    private func globe(size: CGSize, radius: CGFloat) -> some View {
        let big = CGSize(width: size.width + Self.pad * 2, height: size.height + Self.pad * 2)
        return Canvas { ctx, canvasSize in
            guard let texture else { return }
            let image = ctx.resolve(Image(uiImage: texture))
            let w = CollectionLayout.width, h = CollectionLayout.height
            let origin = CGPoint(x: canvasSize.width / 2 - cam.x, y: canvasSize.height / 2 - cam.y)
            for ix in -1...1 {
                for iy in -1...1 {
                    let rect = CGRect(x: origin.x + CGFloat(ix) * w, y: origin.y + CGFloat(iy) * h, width: w, height: h)
                    if rect.intersects(CGRect(origin: .zero, size: canvasSize)) { ctx.draw(image, in: rect) }
                }
            }
            if let picked, editing, let spot = screenPoint(of: picked, center: CGPoint(x: canvasSize.width / 2, y: canvasSize.height / 2), radius: radius) {
                ctx.fill(Path(ellipseIn: CGRect(x: spot.x - 7, y: spot.y - 7, width: 14, height: 14)), with: .color(.red))
            }
        }
        .frame(width: big.width, height: big.height)
        .distortionEffect(ShaderLibrary.globeBulge(.float2(big), .float(radius)), maxSampleOffset: CGSize(width: Self.pad, height: Self.pad))
        .frame(width: size.width, height: size.height)
        .clipped()
        .contentShape(Rectangle())
        .gesture(
            DragGesture(minimumDistance: 4)
                .onChanged { g in
                    glide?.cancel()
                    let start = dragStart ?? cam
                    if dragStart == nil { dragStart = cam }
                    cam = CGPoint(x: start.x - g.translation.width, y: start.y - g.translation.height)
                }
                .onEnded { g in
                    dragStart = nil
                    let v = CGPoint(x: g.predictedEndTranslation.width - g.translation.width, y: g.predictedEndTranslation.height - g.translation.height)
                    startGlide(CGPoint(x: -v.x, y: -v.y))
                }
        )
        .simultaneousGesture(SpatialTapGesture().onEnded { tap in
            if let place = place(at: tap.location, size: size, radius: radius) { tapped(place) }
        })
    }

    /// Let go with speed: the globe keeps turning and slows down.
    private func startGlide(_ distance: CGPoint) {
        glide?.cancel()
        let target = CGPoint(x: cam.x + distance.x * 0.8, y: cam.y + distance.y * 0.8)
        let from = cam
        glide = Task { @MainActor in
            let steps = 36
            for i in 1...steps {
                try? await Task.sleep(for: .milliseconds(16))
                if Task.isCancelled { return }
                let t = Double(i) / Double(steps)
                let e = 1 - pow(1 - t, 3)
                cam = CGPoint(x: from.x + (target.x - from.x) * e, y: from.y + (target.y - from.y) * e)
            }
        }
    }

    /// Screen point (in the globe view) → place, through the same bulge as the shader.
    private func place(at point: CGPoint, size: CGSize, radius: CGFloat) -> Int? {
        let p = CGPoint(x: point.x - size.width / 2, y: point.y - size.height / 2)
        let r = hypot(p.x, p.y)
        var q = cam
        if r > 0.001, r < radius {
            let d = radius * asin(r / radius)
            q = CGPoint(x: cam.x + p.x / r * d, y: cam.y + p.y / r * d)
        }
        return CollectionLayout.place(atX: q.x, y: q.y)
    }

    /// Where a place's centre shows on the canvas (for the red dot of the card being moved).
    private func screenPoint(of index: Int, center: CGPoint, radius: CGFloat) -> CGPoint? {
        let p = CollectionLayout.places[index]
        let w = CollectionLayout.width, h = CollectionLayout.height
        var dx = p.cx - cam.x, dy = p.cy - cam.y
        dx -= (dx / w).rounded() * w
        dy -= (dy / h).rounded() * h
        let d = hypot(dx, dy)
        guard d > 0.001 else { return center }
        guard d < radius * .pi / 2 else { return nil }
        let r = radius * sin(d / radius)
        return CGPoint(x: center.x + dx / d * r, y: center.y + dy / d * r)
    }

    private func tapped(_ place: Int) {
        let key = store.library.collection[place]
        if editing {
            if let from = picked {
                store.update { $0.swapInCollection(from, place) }
                picked = nil
            } else if key != nil {
                picked = place
            }
            return
        }
        if key == nil { picking = place } else { detail = place }
    }

    private func play(_ place: Int) {
        guard let key = store.library.collection[place] else { return }
        detail = nil
        if key.hasPrefix("song:") {
            let songs = store.library.collection.compactMap { $0 }.filter { $0.hasPrefix("song:") }.map { String($0.dropFirst(5)) }
            engine.play(songs, start: songs.firstIndex(of: String(key.dropFirst(5))) ?? 0)
        } else if let id = UUID(uuidString: String(key.dropFirst(5))) {
            openPlaylist = id
        }
    }

    // MARK: Header

    private var header: some View {
        let used = store.library.collection.compactMap { $0 }.count
        return HStack(spacing: 10) {
            round("chevron.left", label: "Back", filled: false) { dismiss() }
            VStack(alignment: .leading, spacing: 0) {
                Text("My Collection").font(.dot(28, bold: true)).foregroundStyle(Self.ink).lineLimit(1)
                Text("\(used) of \(Library.collectionCapacity)").font(.dot(16)).foregroundStyle(Color(hex: 0x8C8C87))
            }
            Spacer(minLength: 0)
            Button {
                editing.toggle()
                picked = nil
            } label: {
                Text(editing ? "Done" : "Edit").font(.dot(18, bold: true))
                    .foregroundStyle(editing ? Color(hex: 0x0A0A0A) : Self.ink)
                    .padding(.horizontal, 18)
                    .frame(height: 46)
                    .background {
                        if editing {
                            Capsule().fill(Self.ink)
                        } else {
                            Capsule().fill(Color(hex: 0x030303)
                                .shadow(.inner(color: .black, radius: 3, x: 0, y: 2))
                                .shadow(.inner(color: .white.opacity(0.07), radius: 0, x: 0, y: -1)))
                        }
                    }
            }
            .buttonStyle(DotPressStyle())
            round("plus", label: "Add to My Collection", filled: true) { picking = -1 }
        }
        .padding(.horizontal, 16)
        .padding(.top, 8)
    }

    private func round(_ symbol: String, label: String, filled: Bool, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Image(systemName: symbol)
                .font(.system(size: 19, weight: .semibold))
                .foregroundStyle(filled ? Color(hex: 0x0A0A0A) : Self.ink)
                .frame(width: 46, height: 46)
                .background(Circle().fill(filled ? Self.ink : Color(hex: 0x1A1A1A))
                    .shadow(color: .black.opacity(0.6), radius: 7, x: 0, y: 6))
        }
        .buttonStyle(DotPressStyle())
        .accessibilityLabel(label)
    }

    // MARK: Texture

    /// Redraw when the cards or their titles change.
    private var textureKey: String {
        store.library.collection.map { key in
            guard let key else { return "-" }
            return key + (key.hasPrefix("song:") ? (store.song(String(key.dropFirst(5))).title ?? "") : "")
        }.joined(separator: "|")
    }

    /// The flat surface: every place drawn as a card (cover, title, artist; a playlist card has a "Playlist" tag;
    /// an empty place is a grey card with a plus), like globeTexture.ts.
    static func drawTexture(slots: [String?], store: LibraryStore) async -> UIImage {
        var covers: [Int: UIImage] = [:]
        for (i, key) in slots.enumerated() {
            guard let key else { continue }
            let songID: String? = key.hasPrefix("song:") ? String(key.dropFirst(5))
                : UUID(uuidString: String(key.dropFirst(5))).flatMap { store.library.playlist($0)?.songIDs.first }
            if let songID {
                covers[i] = await ImageCache.shared.image(for: songID, art: store.song(songID).thumb.flatMap(URL.init(string:)))
            }
        }
        let size = CGSize(width: CollectionLayout.width, height: CollectionLayout.height)
        let format = UIGraphicsImageRendererFormat()
        format.scale = 2
        return UIGraphicsImageRenderer(size: size, format: format).image { ctx in
            UIColor(red: 0.043, green: 0.035, blue: 0.067, alpha: 1).setFill()
            ctx.fill(CGRect(origin: .zero, size: size))
            for (i, place) in CollectionLayout.places.enumerated() {
                let key = slots.indices.contains(i) ? slots[i] : nil
                // a card that runs over the bottom edge is drawn again at the top, so the wrap is seamless
                let offsets: [CGFloat] = place.y + place.h > size.height ? [0, -size.height] : [0]
                for oy in offsets {
                    ctx.cgContext.saveGState()
                    ctx.cgContext.clip(to: CGRect(x: place.x, y: place.y + oy, width: place.w, height: place.h))
                    card(ctx.cgContext, place: place, oy: oy, key: key, cover: covers[i], store: store)
                    ctx.cgContext.restoreGState()
                }
            }
        }
    }

    private static func card(_ c: CGContext, place: CollectionLayout.Place, oy: CGFloat, key: String?, cover: UIImage?, store: LibraryStore) {
        let gap = CollectionLayout.gap
        let x = place.x + gap / 2, y = place.y + oy + gap / 2
        let w = place.w - gap, h = place.h - gap
        let pad = w * 0.07
        let cw = w - pad * 2
        let r = w * 0.11
        let body = UIBezierPath(roundedRect: CGRect(x: x, y: y, width: w, height: h), cornerRadius: r)
        let (top, bottom): (UIColor, UIColor) = {
            guard key != nil, let cover else { return (UIColor(red: 0.231, green: 0.224, blue: 0.267, alpha: 1), UIColor(red: 0.133, green: 0.125, blue: 0.161, alpha: 1)) }
            let avg = averageColor(cover)
            return (avg.withBrightness(0.42), avg.withBrightness(0.16))
        }()
        c.saveGState()
        body.addClip()
        let grad = CGGradient(colorsSpace: CGColorSpaceCreateDeviceRGB(), colors: [top.cgColor, bottom.cgColor] as CFArray, locations: [0, 1])!
        c.drawLinearGradient(grad, start: CGPoint(x: 0, y: y), end: CGPoint(x: 0, y: y + h), options: [])
        c.restoreGState()
        UIColor.white.withAlphaComponent(0.16).setStroke()
        body.lineWidth = 1
        body.stroke()

        guard let key else {
            let plus = NSAttributedString(string: "+", attributes: [.font: UIFont.systemFont(ofSize: w * 0.3, weight: .light),
                                                                      .foregroundColor: UIColor.white.withAlphaComponent(0.35)])
            let s = plus.size()
            plus.draw(at: CGPoint(x: x + w / 2 - s.width / 2, y: y + h / 2 - s.height / 2))
            return
        }
        let art = CGRect(x: x + pad, y: y + pad, width: cw, height: cw)
        c.saveGState()
        UIBezierPath(roundedRect: art, cornerRadius: r * 0.7).addClip()
        if let cover { cover.draw(in: aspectFill(cover.size, in: art)) } else {
            UIColor.white.withAlphaComponent(0.08).setFill()
            c.fill(art)
        }
        c.restoreGState()

        let isList = key.hasPrefix("list:")
        let title: String
        let sub: String
        if isList {
            let list = UUID(uuidString: String(key.dropFirst(5))).flatMap { store.library.playlist($0) }
            title = list?.name ?? "Playlist"
            sub = "\(list?.songIDs.count ?? 0) songs"
        } else {
            let song = store.song(String(key.dropFirst(5)))
            title = song.title ?? ""
            sub = song.artist ?? ""
        }
        let fs = max(7, w * 0.1)
        let textTop = art.maxY + pad * 0.6
        guard textTop + fs < y + h else { return }
        let style = NSMutableParagraphStyle()
        style.lineBreakMode = .byTruncatingTail
        NSAttributedString(string: title, attributes: [.font: UIFont(name: "ZyxDot-Bold", size: fs * 1.2) ?? .boldSystemFont(ofSize: fs),
                                                       .foregroundColor: UIColor.white, .paragraphStyle: style])
            .draw(with: CGRect(x: art.minX, y: textTop, width: cw, height: fs * 1.4), options: [.usesLineFragmentOrigin, .truncatesLastVisibleLine], context: nil)
        NSAttributedString(string: sub, attributes: [.font: UIFont(name: "ZyxDot-Regular", size: fs) ?? .systemFont(ofSize: fs * 0.85),
                                                     .foregroundColor: UIColor.white.withAlphaComponent(0.7), .paragraphStyle: style])
            .draw(with: CGRect(x: art.minX, y: textTop + fs * 1.3, width: cw, height: fs * 1.3), options: [.usesLineFragmentOrigin, .truncatesLastVisibleLine], context: nil)
        if isList {
            let tag = NSAttributedString(string: " Playlist ", attributes: [.font: UIFont(name: "ZyxDot-Bold", size: fs * 0.9) ?? .boldSystemFont(ofSize: fs * 0.8),
                                                                             .foregroundColor: UIColor.white, .backgroundColor: UIColor.black.withAlphaComponent(0.55)])
            tag.draw(at: CGPoint(x: art.minX + 4, y: art.minY + 4))
        }
    }

    private static func averageColor(_ image: UIImage) -> UIColor {
        guard let cg = image.cgImage else { return .darkGray }
        var pixel = [UInt8](repeating: 0, count: 4)
        let context = CGContext(data: &pixel, width: 1, height: 1, bitsPerComponent: 8, bytesPerRow: 4,
                                space: CGColorSpaceCreateDeviceRGB(), bitmapInfo: CGImageAlphaInfo.premultipliedLast.rawValue)
        context?.interpolationQuality = .medium
        context?.draw(cg, in: CGRect(x: 0, y: 0, width: 1, height: 1))
        return UIColor(red: CGFloat(pixel[0]) / 255, green: CGFloat(pixel[1]) / 255, blue: CGFloat(pixel[2]) / 255, alpha: 1)
    }

    private static func aspectFill(_ size: CGSize, in rect: CGRect) -> CGRect {
        let scale = max(rect.width / max(size.width, 1), rect.height / max(size.height, 1))
        let w = size.width * scale, h = size.height * scale
        return CGRect(x: rect.midX - w / 2, y: rect.midY - h / 2, width: w, height: h)
    }
}

private extension UIColor {
    func withBrightness(_ b: CGFloat) -> UIColor {
        var h: CGFloat = 0, s: CGFloat = 0, v: CGFloat = 0, a: CGFloat = 0
        getHue(&h, saturation: &s, brightness: &v, alpha: &a)
        return UIColor(hue: h, saturation: min(0.6, max(0.3, s)), brightness: b, alpha: 1)
    }
}

/// A card shown large: cover, title, Play (or Open for a playlist), Move, Remove.
struct CardDetail: View {
    let slot: Int
    let onPlay: () -> Void
    let onMove: () -> Void
    @Environment(LibraryStore.self) private var store
    @Environment(\.dismiss) private var dismiss
    @Environment(\.dot) private var dot

    var body: some View {
        let key = store.library.collection[slot] ?? ""
        let isList = key.hasPrefix("list:")
        let list = isList ? UUID(uuidString: String(key.dropFirst(5))).flatMap { store.library.playlist($0) } : nil
        let songID = isList ? list?.songIDs.first : String(key.dropFirst(5))
        VStack(alignment: .leading, spacing: 10) {
            Group {
                if let songID { CoverImage(id: songID, radius: 20) } else { DotRecessed(radius: 20) }
            }
            .frame(width: 180, height: 180)
            .frame(maxWidth: .infinity)
            .padding(.top, 24)
            Text(isList ? (list?.name ?? "Playlist") : (store.song(songID ?? "").title ?? ""))
                .font(.dot(24, bold: true)).foregroundStyle(dot.text).lineLimit(2)
            Text(isList ? "Playlist · \(list?.songIDs.count ?? 0) songs" : (store.song(songID ?? "").artist ?? ""))
                .font(.dot(16)).foregroundStyle(dot.text2)
            HStack(spacing: 10) {
                DotPillButton(title: isList ? "Open" : "Play", symbol: isList ? "arrow.right" : "play.fill", action: onPlay)
                DotPillButton(title: "Move", symbol: "arrow.up.and.down.and.arrow.left.and.right", action: onMove)
                DotPillButton(title: "Remove", symbol: "trash") {
                    store.update { $0.removeFromCollection(at: slot) }
                    dismiss()
                }
            }
            Spacer(minLength: 0)
        }
        .padding(.horizontal, 20)
        .background(dot.bg.ignoresSafeArea())
    }
}

/// Pick what goes on the globe: liked songs, recent plays, or a whole playlist. Stays open to add several.
struct CollectionPicker: View {
    let slot: Int?
    @Environment(LibraryStore.self) private var store
    @Environment(\.dot) private var dot
    @Environment(\.dismiss) private var dismiss

    var body: some View {
        let lib = store.library
        var seenSongs = Set<String>()
        let songs = (store.liked.map(\.id) + store.history.map(\.id)).filter { seenSongs.insert($0).inserted }
        ScrollView {
            VStack(alignment: .leading, spacing: 10) {
                Text("Add to My Collection").font(.dot(24, bold: true)).foregroundStyle(dot.text).padding(.top, 20)
                if !lib.playlists.isEmpty {
                    DotSectionTitle(text: "Playlists")
                    ForEach(lib.playlists) { list in
                        row(key: "list:\(list.id.uuidString)", title: list.name, subtitle: "\(list.songIDs.count) songs", cover: list.songIDs.first)
                    }
                }
                DotSectionTitle(text: "Songs")
                if songs.isEmpty { Text("Like or play some songs first.").font(.dot(15)).foregroundStyle(dot.text2) }
                ForEach(songs, id: \.self) { id in
                    row(key: "song:\(id)", title: store.song(id).title ?? id, subtitle: store.song(id).artist ?? "", cover: id)
                }
            }
            .padding(.horizontal, 20)
            .padding(.bottom, 30)
        }
        .background(dot.bg.ignoresSafeArea())
    }

    private func row(key: String, title: String, subtitle: String, cover: String?) -> some View {
        let added = store.library.collection.contains(key)
        return Button {
            guard !added else { return }
            let ok = store.update { $0.addToCollection(key, at: slot) }
            if slot != nil, ok { dismiss() }
        } label: {
            HStack(spacing: 12) {
                if let cover { CoverImage(id: cover, radius: 8).frame(width: 48, height: 48) }
                VStack(alignment: .leading, spacing: 2) {
                    Text(title).font(.dot(17, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                    Text(subtitle).font(.dot(14)).foregroundStyle(dot.text2).lineLimit(1)
                }
                Spacer()
                Image(systemName: added ? "checkmark.circle.fill" : "plus.circle")
                    .font(.system(size: 22)).foregroundStyle(added ? dot.red : dot.text2)
            }
            .frame(height: 60)
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
    }
}
