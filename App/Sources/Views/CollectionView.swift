import SceneKit
import SwiftUI
import UIKit
import ZYXCore

/// My Collection: a globe close up, covered in cards for favourite songs and playlists. Private, kept on this phone.
/// Drag to turn it. Tap an empty card to fill that place, tap a song to play it, a playlist to open it;
/// press and hold a card for Play / Remove. "+" fills the next empty place.
struct CollectionView: View {
    @Environment(PlayerEngine.self) private var engine
    @Environment(LibraryStore.self) private var store
    @Environment(AppModel.self) private var model
    @Environment(\.dot) private var dot
    @State private var texture: UIImage?
    @State private var picking: Int?          // slot being filled (-1: next free one)
    @State private var selected: Int?
    @State private var openPlaylist: UUID?

    private static let columns = 24
    private static let rows = 6

    var body: some View {
        ZStack(alignment: .top) {
            dot.bg.ignoresSafeArea()
            GlobeView(texture: texture) { slot in tapped(slot) } onHold: { slot in
                if store.library.collection[slot] != nil { selected = slot }
            }
            .ignoresSafeArea()
            HStack {
                DotHeader(title: "My Collection", showsBack: true)
                DotRoundButton(symbol: "plus", label: "Add") { picking = -1 }
                    .padding(.top, 8)
            }
            .padding(.horizontal, 20)
            if store.library.collectionIsFull {
                Text("My Collection has reached its limit").font(.dot(15)).foregroundStyle(dot.red).padding(.top, 70)
            }
        }
        .toolbar(.hidden, for: .navigationBar)
        .task(id: textureKey) { texture = await Self.drawTexture(slots: store.library.collection, store: store, dark: dot.dark) }
        .sheet(item: Binding(get: { picking.map(Pick.init) }, set: { picking = $0?.slot })) { pick in
            CollectionPicker(slot: pick.slot == -1 ? nil : pick.slot).zyx(model).presentationDetents([.medium, .large])
        }
        .confirmationDialog("Card", isPresented: Binding(get: { selected != nil }, set: { if !$0 { selected = nil } })) {
            if let slot = selected, let key = store.library.collection[slot] {
                Button("Play") { play(key) }
                Button("Remove from My Collection", role: .destructive) { store.update { $0.removeFromCollection(at: slot) } }
            }
        }
        .navigationDestination(item: $openPlaylist) { PlaylistView(id: $0) }
    }

    private struct Pick: Identifiable { let slot: Int; var id: Int { slot } }

    /// Redraw when the cards or their titles change.
    private var textureKey: String {
        store.library.collection.map { key in
            guard let key else { return "-" }
            return key + (key.hasPrefix("song:") ? (store.song(String(key.dropFirst(5))).title ?? "") : "")
        }.joined(separator: "|") + (dot.dark ? "d" : "l")
    }

    private func tapped(_ slot: Int) {
        guard let key = store.library.collection[slot] else { picking = slot; return }
        if key.hasPrefix("list:"), let id = UUID(uuidString: String(key.dropFirst(5))) {
            openPlaylist = id
        } else {
            play(key)
        }
    }

    private func play(_ key: String) {
        if key.hasPrefix("song:") {
            let songs = store.library.collection.compactMap { $0 }.filter { $0.hasPrefix("song:") }.map { String($0.dropFirst(5)) }
            engine.play(songs, start: songs.firstIndex(of: String(key.dropFirst(5))) ?? 0)
        } else if let id = UUID(uuidString: String(key.dropFirst(5))), let list = store.library.playlist(id) {
            engine.play(list.songIDs)
        }
    }

    // MARK: Texture

    /// The globe's picture: a grid of cards, each with its cover, title and artist over its cover's own colour.
    static func drawTexture(slots: [String?], store: LibraryStore, dark: Bool) async -> UIImage {
        var covers: [Int: UIImage] = [:]
        for (i, key) in slots.enumerated() {
            guard let key else { continue }
            if key.hasPrefix("song:") {
                let id = String(key.dropFirst(5))
                covers[i] = await ImageCache.shared.image(for: id, art: store.song(id).thumb.flatMap(URL.init(string:)))
            } else if let uuid = UUID(uuidString: String(key.dropFirst(5))), let first = store.library.playlist(uuid)?.songIDs.first {
                covers[i] = await ImageCache.shared.image(for: first, art: store.song(first).thumb.flatMap(URL.init(string:)))
            }
        }
        let labels: [Int: (String, String)] = Dictionary(uniqueKeysWithValues: slots.enumerated().compactMap { i, key in
            guard let key else { return nil }
            if key.hasPrefix("song:") {
                let song = store.song(String(key.dropFirst(5)))
                return (i, (song.title ?? "", song.artist ?? ""))
            }
            let list = UUID(uuidString: String(key.dropFirst(5))).flatMap { store.library.playlist($0) }
            return (i, (list?.name ?? "Playlist", "Playlist · \(list?.songIDs.count ?? 0) songs"))
        })
        let size = CGSize(width: 4096, height: 2048)
        let bg = dark ? UIColor(white: 0.04, alpha: 1) : UIColor(red: 0.93, green: 0.93, blue: 0.92, alpha: 1)
        let ink = dark ? UIColor(white: 0.95, alpha: 1) : UIColor(white: 0.07, alpha: 1)
        return UIGraphicsImageRenderer(size: size).image { ctx in
            bg.setFill()
            ctx.fill(CGRect(origin: .zero, size: size))
            let cellW = size.width / CGFloat(columns)
            let top = size.height * 0.2          // keep cards away from the poles, where they would squash
            let cellH = (size.height * 0.6) / CGFloat(rows)
            for slot in 0..<min(slots.count, columns * rows) {
                let col = slot % columns, row = slot / columns
                let rect = CGRect(x: CGFloat(col) * cellW + 8, y: top + CGFloat(row) * cellH + 8, width: cellW - 16, height: cellH - 16)
                let path = UIBezierPath(roundedRect: rect, cornerRadius: 18)
                if let cover = covers[slot] {
                    averageColor(cover).setFill()
                    path.fill()
                    let art = CGRect(x: rect.minX + 10, y: rect.minY + 10, width: rect.width - 20, height: rect.height * 0.62)
                    ctx.cgContext.saveGState()
                    UIBezierPath(roundedRect: art, cornerRadius: 12).addClip()
                    cover.draw(in: aspectFill(cover.size, in: art))
                    ctx.cgContext.restoreGState()
                    if let label = labels[slot] {
                        let title = NSAttributedString(string: label.0, attributes: [.font: UIFont(name: "ZyxDot-Bold", size: 26) ?? .boldSystemFont(ofSize: 24), .foregroundColor: UIColor.white])
                        let sub = NSAttributedString(string: label.1, attributes: [.font: UIFont(name: "ZyxDot-Regular", size: 20) ?? .systemFont(ofSize: 18), .foregroundColor: UIColor.white.withAlphaComponent(0.75)])
                        title.draw(with: CGRect(x: art.minX, y: art.maxY + 8, width: art.width, height: 30), options: [.usesLineFragmentOrigin, .truncatesLastVisibleLine], context: nil)
                        sub.draw(with: CGRect(x: art.minX, y: art.maxY + 38, width: art.width, height: 24), options: [.usesLineFragmentOrigin, .truncatesLastVisibleLine], context: nil)
                    }
                } else {
                    ink.withAlphaComponent(0.06).setFill()
                    path.fill()
                    ink.withAlphaComponent(0.25).setStroke()
                    path.lineWidth = 2
                    path.stroke()
                    let plus = NSAttributedString(string: "+", attributes: [.font: UIFont.systemFont(ofSize: 40, weight: .light), .foregroundColor: ink.withAlphaComponent(0.3)])
                    let s = plus.size()
                    plus.draw(at: CGPoint(x: rect.midX - s.width / 2, y: rect.midY - s.height / 2))
                }
            }
        }
    }

    /// Which slot a point on the globe's picture (0…1, 0…1) falls on.
    static func slot(at uv: CGPoint) -> Int? {
        let y = (uv.y - 0.2) / 0.6
        guard y >= 0, y < 1, uv.x >= 0, uv.x < 1 else { return nil }
        return Int(y * CGFloat(rows)) * columns + Int(uv.x * CGFloat(columns))
    }

    private static func averageColor(_ image: UIImage) -> UIColor {
        guard let cg = image.cgImage else { return .darkGray }
        var pixel = [UInt8](repeating: 0, count: 4)
        let context = CGContext(data: &pixel, width: 1, height: 1, bitsPerComponent: 8, bytesPerRow: 4,
                                space: CGColorSpaceCreateDeviceRGB(), bitmapInfo: CGImageAlphaInfo.premultipliedLast.rawValue)
        context?.interpolationQuality = .medium
        context?.draw(cg, in: CGRect(x: 0, y: 0, width: 1, height: 1))
        // A bit darker so the white title reads on it.
        return UIColor(red: CGFloat(pixel[0]) / 255 * 0.7, green: CGFloat(pixel[1]) / 255 * 0.7, blue: CGFloat(pixel[2]) / 255 * 0.7, alpha: 1)
    }

    private static func aspectFill(_ size: CGSize, in rect: CGRect) -> CGRect {
        let scale = max(rect.width / max(size.width, 1), rect.height / max(size.height, 1))
        let w = size.width * scale, h = size.height * scale
        return CGRect(x: rect.midX - w / 2, y: rect.midY - h / 2, width: w, height: h)
    }
}

/// The globe in SceneKit: a sphere wearing the cards texture, seen close so it fills the screen. Drag turns it,
/// with a soft glide after letting go.
struct GlobeView: UIViewRepresentable {
    let texture: UIImage?
    let onTap: (Int) -> Void
    let onHold: (Int) -> Void

    func makeCoordinator() -> Coordinator { Coordinator() }

    func makeUIView(context: Context) -> SCNView {
        let view = SCNView()
        view.backgroundColor = .clear
        view.antialiasingMode = .multisampling4X
        view.preferredFramesPerSecond = 120
        let scene = SCNScene()
        let sphere = SCNSphere(radius: 1)
        sphere.segmentCount = 96
        let material = SCNMaterial()
        material.lightingModel = .constant
        material.isDoubleSided = false
        sphere.firstMaterial = material
        let node = SCNNode(geometry: sphere)
        scene.rootNode.addChildNode(node)
        let camera = SCNNode()
        camera.camera = SCNCamera()
        camera.camera?.fieldOfView = 60
        camera.position = SCNVector3(0, 0, 2.05)
        scene.rootNode.addChildNode(camera)
        view.scene = scene
        view.pointOfView = camera
        context.coordinator.node = node
        context.coordinator.view = view
        view.addGestureRecognizer(UIPanGestureRecognizer(target: context.coordinator, action: #selector(Coordinator.pan(_:))))
        view.addGestureRecognizer(UITapGestureRecognizer(target: context.coordinator, action: #selector(Coordinator.tap(_:))))
        view.addGestureRecognizer(UILongPressGestureRecognizer(target: context.coordinator, action: #selector(Coordinator.hold(_:))))
        return view
    }

    func updateUIView(_ view: SCNView, context: Context) {
        context.coordinator.onTap = onTap
        context.coordinator.onHold = onHold
        if let texture, context.coordinator.texture !== texture {
            context.coordinator.texture = texture
            context.coordinator.node?.geometry?.firstMaterial?.diffuse.contents = texture
        }
    }

    final class Coordinator: NSObject {
        weak var node: SCNNode?
        weak var view: SCNView?
        var texture: UIImage?
        var onTap: (Int) -> Void = { _ in }
        var onHold: (Int) -> Void = { _ in }
        private var yaw: Float = 0
        private var pitch: Float = 0

        @objc func pan(_ g: UIPanGestureRecognizer) {
            guard let view = g.view else { return }
            let t = g.translation(in: view)
            g.setTranslation(.zero, in: view)
            yaw += Float(t.x) * 0.005
            pitch = max(-0.5, min(0.5, pitch + Float(t.y) * 0.005))
            apply(animated: false)
            if g.state == .ended {
                let v = g.velocity(in: view)
                yaw += Float(v.x) * 0.0008
                pitch = max(-0.5, min(0.5, pitch + Float(v.y) * 0.0008))
                apply(animated: true)
            }
        }

        private func apply(animated: Bool) {
            SCNTransaction.begin()
            SCNTransaction.animationDuration = animated ? 0.6 : 0
            SCNTransaction.animationTimingFunction = CAMediaTimingFunction(controlPoints: 0.23, 1, 0.32, 1)
            node?.eulerAngles = SCNVector3(pitch, yaw, 0)
            SCNTransaction.commit()
        }

        private func slot(at point: CGPoint) -> Int? {
            guard let view, let hit = view.hitTest(point, options: nil).first else { return nil }
            let uv = hit.textureCoordinates(withMappingChannel: 0)
            return CollectionView.slot(at: uv)
        }

        @objc func tap(_ g: UITapGestureRecognizer) {
            if let s = slot(at: g.location(in: g.view)) { onTap(s) }
        }

        @objc func hold(_ g: UILongPressGestureRecognizer) {
            guard g.state == .began, let s = slot(at: g.location(in: g.view)) else { return }
            UIImpactFeedbackGenerator(style: .light).impactOccurred()
            onHold(s)
        }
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
        let songs = (lib.liked.map(\.id) + lib.history.map(\.id)).reduce(into: [String]()) { if !$0.contains($1) { $0.append($1) } }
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
