import SwiftUI
import UIKit
import ZYXCore

/// My Collection (lab: src/screens/MyCollectionScreen.tsx + components/collection/Globe.tsx), rebuilt for the native app
/// in the Dot look: a globe that fills the screen, covered in 112 cards for favourite songs and playlists.
///  - drag to turn it (it keeps turning and slows down; left alone it drifts), pinch to zoom
///  - "+" opens the Library sheet, which stays open: tap a playlist to pick from its songs, hold a playlist to put the
///    whole playlist on the globe as one card. A free card right where you are looking rises, fades to a veil, turns
///    into the picked song and sinks back; tapping a tick takes the song out again
///  - tap an empty card to add into that exact place; tap a filled card to see it large with Play / Move / Remove
///  - hold a playlist card to see its songs
///  - Edit: tap a card, then tap where it goes (two cards swap)
/// Private, kept on this phone (Library.collection). Always dark, whatever the theme: it is a room of its own.
struct CollectionView: View {
    @Environment(PlayerEngine.self) private var engine
    @Environment(LibraryStore.self) private var store
    @Environment(\.dismiss) private var dismiss
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var motion = GlobeMotion()
    @State private var texture = GlobeTexture()
    @State private var editing = false
    @State private var picked: Int?           // Edit: the card being moved
    @State private var target: Int?           // the empty place a tap chose to fill
    @State private var libraryOpen = false
    @State private var detail: Int?
    @State private var listShown: String?     // a list card's key, its songs shown
    @State private var full = false
    @State private var openPlaylist: UUID?
    @State private var openLiked = false
    @State private var built = false

    static let likedKey = "list:liked"
    private let dot = DotPalette.of(.dark)

    var body: some View {
        GeometryReader { geo in
            let insets = geo.safeAreaInsets
            let size = CGSize(width: geo.size.width + insets.leading + insets.trailing, height: geo.size.height + insets.top + insets.bottom)
            ZStack(alignment: .top) {
                dot.bg
                GlobeSurface(motion: motion, texture: texture, size: size, picked: editing ? picked : target,
                             ringRed: editing, still: reduceMotion, onTap: { tapped($0) }, onHold: { held($0) })
                // a fade at the top so the header and the hint stay readable over the cards
                LinearGradient(colors: [dot.bg.opacity(0.92), dot.bg.opacity(0)], startPoint: .top, endPoint: .bottom)
                    .frame(height: insets.top + 150)
                    .allowsHitTesting(false)
                VStack(spacing: 10) {
                    header
                    if editing {
                        Text(picked == nil ? "Tap a card, then tap where it goes" : "Now tap where it goes")
                            .font(.dot(15)).foregroundStyle(dot.text)
                            .padding(.horizontal, 14).frame(height: 34)
                            .background(Capsule().fill(dot.dn.opacity(0.85)))
                            .transition(.opacity)
                            .allowsHitTesting(false)
                    }
                }
                .padding(.top, insets.top + 8)

                if libraryOpen {
                    CollectionLibrarySheet(forPlace: target != nil, height: size.height * 0.74, bottomInset: insets.bottom,
                                           onClose: { closeLibrary() }, onAdd: { add($0) })
                        .frame(maxHeight: .infinity, alignment: .bottom)
                        .transition(.move(edge: .bottom))
                        .zIndex(2)
                }
                if let place = detail, let key = store.library.collection[place] {
                    CollectionCardPopup(card: card(for: key), isList: key.hasPrefix("list:"),
                                        onPlay: { play(key) },
                                        onMove: { detail = nil; editing = true; picked = place },
                                        onRemove: {
                                            store.update { $0.removeFromCollection(at: place) }
                                            UIImpactFeedbackGenerator(style: .medium).impactOccurred()
                                            detail = nil
                                        },
                                        onClose: { detail = nil })
                        .transition(.opacity)
                        .zIndex(3)
                }
                if let key = listShown {
                    CollectionListPopup(card: card(for: key), songs: songs(of: key), maxHeight: size.height * 0.68,
                                        onPlay: { ids, index in
                                            listShown = nil
                                            engine.play(ids, start: index)
                                        },
                                        onClose: { listShown = nil })
                        .transition(.opacity)
                        .zIndex(3)
                }
            }
            .frame(width: size.width, height: size.height)
            .ignoresSafeArea()
        }
        .environment(\.dot, dot)
        .environment(\.colorScheme, .dark)
        .preferredColorScheme(.dark)
        .toolbar(.hidden, for: .navigationBar)
        .animation(.easeOut(duration: 0.18), value: detail)
        .animation(.easeOut(duration: 0.18), value: listShown)
        .animation(.easeOut(duration: 0.2), value: editing)
        .animation(.spring(duration: 0.36, bounce: 0), value: libraryOpen)
        .task(id: cards) {
            // the first build waits for the page to finish sliding in
            if !built {
                built = true
                try? await Task.sleep(for: .milliseconds(380))
            }
            texture.sync(cards)
        }
        .onAppear {
            Log.add(.ui, "collection opened: \(store.library.collection.compactMap { $0 }.count)/\(Library.collectionCapacity) cards")
            texture.onCover = { [motion] place in motion.coverArrived(place) }
            texture.onPicture = { [motion] in motion.pictureTaken() }
        }
        .onDisappear { texture.stop() }
        .alert("My Collection is full", isPresented: $full) {
            Button("OK", role: .cancel) {}
            Button("Edit") { closeLibrary(); editing = true }
        } message: {
            Text("It holds \(Library.collectionCapacity) cards. Remove one to add another.")
        }
        .navigationDestination(item: $openPlaylist) { PlaylistView(id: $0) }
        .navigationDestination(isPresented: $openLiked) { SongListView(kind: .liked) }
    }

    // MARK: What each place shows

    private var cards: [GlobeTexture.Card?] {
        store.library.collection.map { key in key.map { card(for: $0) } }
    }

    /// "song:<video id>", "list:<playlist UUID>" or "list:liked".
    private func card(for key: String) -> GlobeTexture.Card {
        if key.hasPrefix("song:") {
            let song = store.song(String(key.dropFirst(5)))
            return GlobeTexture.Card(key: key, title: song.title ?? "", sub: song.artist ?? "", coverSong: song.id,
                                     art: song.thumb.flatMap { URL(string: $0) })
        }
        let ids = songs(of: key)
        var title = "Playlist"
        if key == Self.likedKey {
            title = "Liked Songs"
        } else if let id = UUID(uuidString: String(key.dropFirst(5))), let list = store.library.playlist(id) {
            title = list.name
        }
        let cover = ids.first
        let art = cover.flatMap { store.song($0).thumb }.flatMap { URL(string: $0) }
        return GlobeTexture.Card(key: key, title: title, sub: "Playlist", coverSong: cover, art: art)
    }

    private func songs(of key: String) -> [String] {
        if key == Self.likedKey { return store.liked.map(\.id) }
        guard let id = UUID(uuidString: String(key.dropFirst(5))) else { return [] }
        return store.library.playlist(id)?.songIDs ?? []
    }

    // MARK: Header

    private var header: some View {
        let used = store.library.collection.compactMap { $0 }.count
        return HStack(spacing: 8) {
            DotRoundButton(symbol: "chevron.left", label: "Back", size: 44) { dismiss() }
            VStack(alignment: .leading, spacing: -2) {
                Text("My Collection").font(.dot(28, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                Text("\(used) of \(Library.collectionCapacity)").font(.dot(16)).foregroundStyle(dot.text2)
            }
            .padding(.leading, 4)
            .allowsHitTesting(false)
            Spacer(minLength: 0)
            Button {
                editing.toggle()
                picked = nil
                target = nil
            } label: {
                Text(editing ? "Done" : "Edit").font(.dot(18, bold: true))
                    .foregroundStyle(editing ? dot.bg : dot.text)
                    .padding(.horizontal, 18).frame(height: 44)
                    .background { if editing { Capsule().fill(dot.text) } else { DotRecessed(radius: 22) } }
            }
            .buttonStyle(DotPressStyle())
            Button {
                target = nil
                libraryOpen = true
            } label: {
                Image(systemName: "plus").font(.system(size: 20, weight: .semibold)).foregroundStyle(dot.bg)
                    .frame(width: 44, height: 44)
                    .background(Circle().fill(dot.text).shadow(color: .black.opacity(0.5), radius: 7, y: 6))
            }
            .buttonStyle(DotPressStyle())
            .accessibilityLabel("Add to My Collection")
        }
        .padding(.horizontal, 16)
    }

    // MARK: Actions

    private func closeLibrary() {
        libraryOpen = false
        target = nil
    }

    /// From the Library sheet: a song or list that is already on the globe is taken out; otherwise it goes into the
    /// place a tap chose, or the free place closest to what you are looking at (the strip above the sheet).
    private func add(_ key: String) {
        let slots = store.library.collection
        if let has = slots.firstIndex(of: key) {
            store.update { $0.removeFromCollection(at: has) }
            UISelectionFeedbackGenerator().selectionChanged()
            return
        }
        let free = slots.indices.filter { slots[$0] == nil }
        guard !free.isEmpty else { full = true; return }
        var place = free[0]
        if let target, slots[target] == nil {
            place = target
        } else if let near = motion.nearest(free, lift: libraryOpen ? Double(motion.viewSize.height) * 0.3 : 0) {
            place = near
        }
        let added: Bool = store.update { $0.addToCollection(key, at: place) }
        guard added else { return }
        target = nil
        UIImpactFeedbackGenerator(style: .light).impactOccurred()
        motion.raise(place)
    }

    private func tapped(_ place: Int) {
        let key = store.library.collection[place]
        if editing {
            guard let from = picked else {
                if key != nil {
                    UISelectionFeedbackGenerator().selectionChanged()
                    picked = place
                }
                return
            }
            if from != place {
                store.update { $0.swapInCollection(from, place) }
                UIImpactFeedbackGenerator(style: .light).impactOccurred()
                motion.pop(place)
            }
            picked = nil
            return
        }
        UISelectionFeedbackGenerator().selectionChanged()
        motion.face(place)
        if key == nil {
            target = place
            after(260) { libraryOpen = true }
        } else {
            after(320) { detail = place }
        }
    }

    /// Holding a playlist card: its songs open in the middle of the screen.
    private func held(_ place: Int) {
        guard !editing, let key = store.library.collection[place], key.hasPrefix("list:") else { return }
        UIImpactFeedbackGenerator(style: .medium).impactOccurred()
        motion.face(place)
        listShown = key
    }

    private func play(_ key: String) {
        detail = nil
        if key.hasPrefix("song:") {
            // the song, with the other songs of the collection queued around it
            let all = store.library.collection.compactMap { $0 }.filter { $0.hasPrefix("song:") }.map { String($0.dropFirst(5)) }
            engine.play(all, start: all.firstIndex(of: String(key.dropFirst(5))) ?? 0)
        } else if key == Self.likedKey {
            openLiked = true
        } else if let id = UUID(uuidString: String(key.dropFirst(5))) {
            openPlaylist = id
        }
    }

    private func after(_ milliseconds: Int, _ work: @escaping @MainActor () -> Void) {
        Task { @MainActor in
            try? await Task.sleep(for: .milliseconds(milliseconds))
            work()
        }
    }
}

// MARK: - The globe: motion

/// Where the globe is looking and how it moves. A plain object, not observed: the surface reads it once per frame, so
/// SwiftUI does not rebuild anything while the globe is dragged (the lab keeps these as shared values for the same reason).
@MainActor
final class GlobeMotion {
    private(set) var camX = CollectionLayout.width / 2
    private(set) var camY = CollectionLayout.height / 2
    private(set) var zoom = 1.0
    var viewSize = CGSize(width: 390, height: 844)
    var radius: Double { Double(max(viewSize.width, viewSize.height)) * 0.64 }

    private var vx = 14.0   // points per second; a slow drift when nobody touches the globe
    private var vy = 4.0
    private var touching = false
    private var idleAt: TimeInterval = 0
    private var now: TimeInterval = 0
    private var glide: Glide?

    private struct Glide {
        let fromX: Double, fromY: Double, toX: Double, toY: Double, start: TimeInterval
    }

    static let zoomMin = 0.85
    static let zoomMax = 1.9

    nonisolated private static func easeInOut(_ k: Double) -> Double {
        k < 0.5 ? 4 * k * k * k : 1 - pow(-2 * k + 2, 3) / 2
    }

    /// A value on its way to another: ease-out or ease-in-out cubic, with an optional delay and one step queued after.
    private struct Tween {
        var from = 0.0, to = 0.0, start = 0.0, duration = 0.0, inOut = false
        var thenTo: Double?
        var thenDuration = 0.0

        func value(_ t: TimeInterval) -> Double {
            guard duration > 0 else { return to }
            let k = min(1, max(0, (t - start) / duration))
            let e = inOut ? GlobeMotion.easeInOut(k) : 1 - pow(1 - k, 3)
            return from + (to - from) * e
        }

        mutating func go(to target: Double, in seconds: Double, inOut: Bool, at t: TimeInterval, delay: Double = 0) {
            from = value(t)
            to = target
            start = t + delay
            duration = seconds
            self.inOut = inOut
            thenTo = nil
        }

        /// Starts the queued step once this one is over.
        mutating func advance(_ t: TimeInterval) {
            guard let next = thenTo, t >= start + duration else { return }
            from = to
            to = next
            start += duration
            duration = thenDuration
            inOut = true
            thenTo = nil
        }
    }

    private struct Slot {
        var place = -1
        var lift = Tween()
        var veil = Tween()
    }

    /// Up to four cards can be mid-change at once (several songs picked in a row).
    private var slots = [Slot(), Slot(), Slot(), Slot()]
    private var nextSlot = 0

    private struct Pending {
        let at: TimeInterval
        var ready: Bool
    }

    /// Places just filled and still raised, waiting for their cover to be in the picture.
    private var pending: [Int: Pending] = [:]

    // MARK: Each frame

    /// Moves everything to `date`: inertia after a drag, then a slow drift once the globe has been left alone for a
    /// few seconds. `still`: Reduce Motion, no drift.
    func step(to date: Date, still: Bool) {
        let t = date.timeIntervalSinceReferenceDate
        let dt = min(0.05, max(0, t - now))
        now = t
        for i in slots.indices {
            slots[i].lift.advance(t)
            slots[i].veil.advance(t)
        }
        if let g = glide {
            let k = min(1, (t - g.start) / 0.9)
            let e = Self.easeInOut(k)
            camX = g.fromX + (g.toX - g.fromX) * e
            camY = g.fromY + (g.toY - g.fromY) * e
            if k >= 1 {
                glide = nil
                idleAt = t
            }
            return
        }
        guard !touching, dt > 0 else { return }
        let speed = (vx * vx + vy * vy).squareRoot()
        if speed > 16 {
            let k = pow(0.05, dt)   // loses 95% of its speed each second
            vx *= k
            vy *= k
        } else if t - idleAt > 5, !still {
            vx += (14 - vx) * min(1, dt * 2)
            vy += (4 - vy) * min(1, dt * 2)
        } else {
            let k = pow(0.02, dt)
            vx *= k
            vy *= k
        }
        camX += vx * dt
        camY += vy * dt
    }

    /// The numbers the shader needs for the cards that are mid-change: 4 × (centre x, centre y, half w, half h, lift, veil).
    func effects() -> [Float] {
        var out: [Float] = []
        out.reserveCapacity(24)
        for slot in slots {
            let r = Self.rect(of: slot.place)
            out.append(Float(r.x))
            out.append(Float(r.y))
            out.append(Float(r.hw))
            out.append(Float(r.hh))
            out.append(Float(slot.lift.value(now)))
            out.append(Float(slot.veil.value(now)))
        }
        return out
    }

    struct CardRect {
        var x = 0.0, y = 0.0, hw = 0.0, hh = 0.0
    }

    static func rect(of place: Int?) -> CardRect {
        guard let place, CollectionLayout.places.indices.contains(place) else { return CardRect() }
        let p = CollectionLayout.places[place]
        return CardRect(x: p.cx, y: p.cy, hw: (p.w - CollectionLayout.gap) / 2, hh: (p.h - CollectionLayout.gap) / 2)
    }

    var camWrapped: CGPoint {
        CGPoint(x: CollectionLayout.wrap(camX, CollectionLayout.width), y: CollectionLayout.wrap(camY, CollectionLayout.height))
    }

    // MARK: Touch

    func dragBegan() {
        glide = nil
        touching = true
        vx = 0
        vy = 0
    }

    func drag(dx: Double, dy: Double) {
        camX -= dx / zoom
        camY -= dy / zoom
    }

    func dragEnded(vx newVX: Double, vy newVY: Double) {
        vx = -newVX / zoom
        vy = -newVY / zoom
        touching = false
        idleAt = now
    }

    func stop() {
        glide = nil
        vx = 0
        vy = 0
        touching = false
        idleAt = now
    }

    func setZoom(_ value: Double) {
        zoom = min(Self.zoomMax, max(Self.zoomMin, value))
    }

    /// The place under a point of the view: the shader's bend, backwards.
    func place(at point: CGPoint) -> Int? {
        let x = (Double(point.x) - Double(viewSize.width) / 2) / zoom
        let y = (Double(point.y) - Double(viewSize.height) / 2) / zoom
        let r = (x * x + y * y).squareRoot()
        guard r < radius else { return nil }
        let k = r > 0.001 ? radius * asin(r / radius) / r : 0
        return CollectionLayout.place(atX: camX + x * k, y: camY + y * k)
    }

    // MARK: Moves asked by the screen

    private static func shortest(_ d: Double, _ size: Double) -> Double {
        d - (d / size).rounded() * size
    }

    /// Glides so that this place sits in the middle of the screen (0.9 s, ease in-out).
    func face(_ place: Int) {
        guard CollectionLayout.places.indices.contains(place) else { return }
        let p = CollectionLayout.places[place]
        vx = 0
        vy = 0
        glide = Glide(fromX: camX, fromY: camY,
                      toX: camX + Self.shortest(p.cx - camX, CollectionLayout.width),
                      toY: camY + Self.shortest(p.cy - camY, CollectionLayout.height), start: now)
    }

    /// The place, among `free`, closest to what the user is looking at (`lift` points above the middle of the screen).
    func nearest(_ free: [Int], lift: Double) -> Int? {
        let lookX = camX, lookY = camY - lift / zoom
        var best: Int?
        var bestDistance = Double.infinity
        for place in free where CollectionLayout.places.indices.contains(place) {
            let p = CollectionLayout.places[place]
            let dx = Self.shortest(p.cx - lookX, CollectionLayout.width), dy = Self.shortest(p.cy - lookY, CollectionLayout.height)
            let d = (dx * dx + dy * dy).squareRoot()
            if d < bestDistance {
                bestDistance = d
                best = place
            }
        }
        return best
    }

    private func slot(for place: Int, take: Bool) -> Int? {
        if let i = slots.firstIndex(where: { $0.place == place }) { return i }
        guard take else { return nil }
        let i = nextSlot
        nextSlot = (nextSlot + 1) % slots.count
        slots[i] = Slot(place: place)
        return i
    }

    /// A card being filled: it rises and fades to a veil, and waits there for its cover (2.2 s at most).
    func raise(_ place: Int) {
        guard let i = slot(for: place, take: true) else { return }
        slots[i].lift.go(to: 1, in: 0.32, inOut: false, at: now)
        slots[i].veil.go(to: 1, in: 0.32, inOut: false, at: now)
        let started = Date().timeIntervalSinceReferenceDate
        pending[place] = Pending(at: started, ready: false)
        Task { @MainActor [weak self] in
            try? await Task.sleep(for: .milliseconds(2200))
            guard let self, let p = self.pending[place], p.at == started else { return }
            self.pending[place] = nil
            self.settle(place)
        }
    }

    /// Its new content is in the picture: the veil clears and it sinks back.
    func settle(_ place: Int) {
        guard let i = slot(for: place, take: false) else { return }
        slots[i].veil.go(to: 0, in: 0.52, inOut: true, at: now)
        slots[i].lift.go(to: 0, in: 0.46, inOut: true, at: now, delay: 0.38)
    }

    /// A short rise and fall, for a card that just changed (a swap in Edit).
    func pop(_ place: Int) {
        guard let i = slot(for: place, take: true) else { return }
        slots[i].veil = Tween()
        slots[i].lift.go(to: 1, in: 0.2, inOut: false, at: now)
        slots[i].lift.thenTo = 0
        slots[i].lift.thenDuration = 0.42
    }

    func coverArrived(_ place: Int) {
        pending[place]?.ready = true
    }

    /// A new picture is on screen: cards whose new content is in it clear and sink back (never sooner than 0.46 s
    /// after they rose, so the rise is always seen).
    func pictureTaken() {
        let current = Date().timeIntervalSinceReferenceDate
        for (place, p) in pending where p.ready {
            pending[place] = nil
            let wait = max(0.08, 0.46 - (current - p.at))
            Task { @MainActor [weak self] in
                try? await Task.sleep(for: .milliseconds(Int(wait * 1000)))
                self?.settle(place)
            }
        }
    }
}

// MARK: - The globe: drawing and touches

/// Draws the globe every frame with the collectionGlobe shader and turns touches into moves:
/// drag = turn, pinch = zoom, a short tap = the card under the finger, holding still 0.42 s = hold.
private struct GlobeSurface: View {
    let motion: GlobeMotion
    let texture: GlobeTexture
    let size: CGSize
    let picked: Int?
    let ringRed: Bool
    let still: Bool
    let onTap: @MainActor (Int) -> Void
    let onHold: @MainActor (Int) -> Void

    @State private var touch: Touch?
    @State private var holdTask: Task<Void, Never>?
    @State private var zoomStart: Double?

    private struct Touch {
        let at: Date
        let start: CGPoint
        var last: CGSize = .zero
        var panning = false
        var held = false
        var pinched = false
    }

    var body: some View {
        TimelineView(.animation) { timeline in
            let _ = prepare(timeline.date)
            if let image = texture.image {
                let pick = GlobeMotion.rect(of: picked)
                let fx = motion.effects()
                Rectangle()
                    .fill(.black)
                    .colorEffect(ShaderLibrary.collectionGlobe(
                        .float2(size),
                        .float2(motion.camWrapped),
                        .float2(CGSize(width: CollectionLayout.width, height: CollectionLayout.height)),
                        .float(motion.radius),
                        .float(motion.zoom),
                        .float4(pick.x, pick.y, pick.hw, pick.hh),
                        .float4(1.0, ringRed ? 0.27 : 1.0, ringRed ? 0.23 : 1.0, picked == nil ? 0.0 : 1.0),
                        .float4(fx[0], fx[1], fx[2], fx[3]), .float4(fx[6], fx[7], fx[8], fx[9]),
                        .float4(fx[12], fx[13], fx[14], fx[15]), .float4(fx[18], fx[19], fx[20], fx[21]),
                        .float2(fx[4], fx[5]), .float2(fx[10], fx[11]), .float2(fx[16], fx[17]), .float2(fx[22], fx[23]),
                        .image(image)))
            } else {
                Color.clear
            }
        }
        .frame(width: size.width, height: size.height)
        .contentShape(Rectangle())
        .gesture(drag)
        .simultaneousGesture(pinch)
        .accessibilityLabel("Collection globe")
        .accessibilityHint("Drag to turn, pinch to zoom, tap a card to open it")
    }

    private func prepare(_ date: Date) {
        motion.viewSize = size
        motion.step(to: date, still: still)
    }

    private var drag: some Gesture {
        DragGesture(minimumDistance: 0, coordinateSpace: .local)
            .onChanged { g in
                if touch == nil {
                    let begun = Touch(at: Date(), start: g.startLocation)
                    touch = begun
                    holdTask?.cancel()
                    holdTask = Task { @MainActor in
                        try? await Task.sleep(for: .milliseconds(420))
                        guard !Task.isCancelled, var t = touch, !t.panning, !t.pinched else { return }
                        t.held = true
                        touch = t
                        if let place = motion.place(at: t.start) {
                            motion.stop()
                            onHold(place)
                        }
                    }
                }
                guard var t = touch, !t.pinched, !t.held else { return }
                let dx = Double(g.translation.width), dy = Double(g.translation.height)
                if !t.panning, (dx * dx + dy * dy).squareRoot() > 6 {
                    t.panning = true
                    t.last = g.translation
                    holdTask?.cancel()
                    motion.dragBegan()
                }
                if t.panning {
                    motion.drag(dx: dx - Double(t.last.width), dy: dy - Double(t.last.height))
                    t.last = g.translation
                }
                touch = t
            }
            .onEnded { g in
                holdTask?.cancel()
                let ended = touch
                touch = nil
                guard let t = ended else { return }
                if t.panning {
                    motion.dragEnded(vx: t.pinched ? 0 : Double(g.velocity.width), vy: t.pinched ? 0 : Double(g.velocity.height))
                } else if !t.held, !t.pinched, Date().timeIntervalSince(t.at) < 0.35, let place = motion.place(at: g.location) {
                    motion.stop()
                    onTap(place)
                }
            }
    }

    private var pinch: some Gesture {
        MagnifyGesture()
            .onChanged { g in
                if zoomStart == nil {
                    zoomStart = motion.zoom
                    holdTask?.cancel()
                    touch?.pinched = true
                }
                motion.setZoom((zoomStart ?? 1) * Double(g.magnification))
            }
            .onEnded { _ in zoomStart = nil }
    }
}

// MARK: - Library sheet

/// The Library as a sheet from the bottom, over the lower three quarters of the screen so the globe stays in view
/// above it. Rows: Liked Songs, your playlists, and Recently played. Tap a row to pick from its songs; hold a
/// playlist to put all of it on the globe as one card. Pull its top down, or tap the cross, to close it.
private struct CollectionLibrarySheet: View {
    let forPlace: Bool
    let height: CGFloat
    let bottomInset: CGFloat
    let onClose: () -> Void
    let onAdd: (String) -> Void
    @Environment(LibraryStore.self) private var store
    @Environment(\.dot) private var dot
    @State private var inside: Source?
    @State private var pull: CGFloat = 0

    private enum Source: Hashable {
        case liked, recent, playlist(UUID)
    }

    var body: some View {
        let slots = Set(store.library.collection.compactMap { $0 })
        VStack(spacing: 0) {
            top
            ScrollView {
                LazyVStack(spacing: 0) {
                    if let inside {
                        let ids = songs(inside)
                        if ids.isEmpty {
                            Text("No songs here yet").font(.dot(16)).foregroundStyle(dot.text2).padding(.top, 40)
                        }
                        ForEach(Array(ids.enumerated()), id: \.offset) { _, id in
                            songRow(id, on: slots.contains("song:" + id))
                        }
                    } else {
                        listRow(.liked, key: CollectionView.likedKey, name: "Liked Songs", count: store.likedCount,
                                cover: store.liked.first?.id, has: slots.contains(CollectionView.likedKey))
                        ForEach(store.library.playlists) { list in
                            listRow(.playlist(list.id), key: "list:" + list.id.uuidString, name: list.name, count: list.songIDs.count,
                                    cover: list.songIDs.first, has: slots.contains("list:" + list.id.uuidString))
                        }
                        if !store.history.isEmpty {
                            listRow(.recent, key: nil, name: "Recently played", count: store.history.count,
                                    cover: store.history.first?.id, has: false)
                        }
                    }
                }
                .padding(.horizontal, 16)
                .padding(.bottom, bottomInset + 16)
            }
            .scrollIndicators(.hidden)
            // A new list starts at its top. Going back from a long playlist that had been scrolled down left the
            // short list of playlists scrolled far past its end: an empty, dark sheet (15/12, Tyson).
            .id(inside)
        }
        .frame(height: height)
        .background(
            UnevenRoundedRectangle(topLeadingRadius: 30, topTrailingRadius: 30, style: .continuous)
                .fill(dot.up)
                .shadow(color: .black.opacity(0.6), radius: 24, y: -8)
        )
        .overlay(alignment: .top) {
            UnevenRoundedRectangle(topLeadingRadius: 30, topTrailingRadius: 30, style: .continuous)
                .strokeBorder(Color.white.opacity(0.08), lineWidth: 1)
                .allowsHitTesting(false)
        }
        .offset(y: pull)
    }

    private var top: some View {
        VStack(spacing: 0) {
            Capsule().fill(dot.text2.opacity(0.6)).frame(width: 36, height: 5).padding(.top, 8)
            HStack(spacing: 6) {
                if inside != nil {
                    Button { inside = nil } label: {
                        Image(systemName: "chevron.left").font(.system(size: 18, weight: .semibold)).foregroundStyle(dot.text)
                            .frame(width: 32, height: 36).contentShape(Rectangle())
                    }
                    .accessibilityLabel("Library")
                }
                Text(inside.map { title($0) } ?? "Library").font(.dot(26, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                Spacer(minLength: 0)
                DotRoundButton(symbol: "xmark", label: "Close", size: 36, iconSize: 14, action: onClose)
            }
            .padding(.horizontal, 16).padding(.top, 10).padding(.bottom, 4)
            Text(subtitle).font(.dot(15)).foregroundStyle(dot.text2)
                .frame(maxWidth: .infinity, alignment: .leading)
                .padding(.horizontal, 16).padding(.bottom, 8)
        }
        .contentShape(Rectangle())
        .gesture(DragGesture()
            .onChanged { g in pull = max(0, g.translation.height) }
            .onEnded { g in
                if g.translation.height > 110 || g.predictedEndTranslation.height > 320 { onClose() }
                withAnimation(.spring(duration: 0.3, bounce: 0)) { pull = 0 }
            })
    }

    private var subtitle: String {
        if let inside {
            let n = songs(inside).count
            return n == 1 ? "1 song · tap to add" : "\(n) songs · tap to add"
        }
        return forPlace ? "Pick what goes in that place" : "Tap a playlist to pick songs · hold to add it whole"
    }

    private func title(_ source: Source) -> String {
        switch source {
        case .liked: return "Liked Songs"
        case .recent: return "Recently played"
        case .playlist(let id): return store.library.playlist(id)?.name ?? "Playlist"
        }
    }

    private func songs(_ source: Source) -> [String] {
        switch source {
        case .liked: return store.liked.map(\.id)
        case .recent: return store.history.map(\.id)
        case .playlist(let id): return store.library.playlist(id)?.songIDs ?? []
        }
    }

    @ViewBuilder private func thumb(_ song: String?) -> some View {
        if let song {
            CoverImage(id: song, radius: 10).frame(width: 52, height: 52)
        } else {
            DotRecessed(radius: 10).frame(width: 52, height: 52)
                .overlay(Image(systemName: "music.note.list").font(.system(size: 16)).foregroundStyle(dot.text2))
        }
    }

    /// A playlist: tap opens its songs, holding 0.45 s puts the whole list on the globe (or takes it off).
    private func listRow(_ source: Source, key: String?, name: String, count: Int, cover: String?, has: Bool) -> some View {
        let kind = key == nil ? "Songs" : "Playlist"
        let line = "\(kind) · \(count == 1 ? "1 song" : "\(count) songs")" + (has ? " · in Collection" : "")
        return HStack(spacing: 12) {
            thumb(cover)
            VStack(alignment: .leading, spacing: 1) {
                Text(name).font(.dot(19, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                HStack(spacing: 5) {
                    if has { Circle().fill(dot.red).frame(width: 6, height: 6) }
                    Text(line).font(.dot(15)).foregroundStyle(dot.text2).lineLimit(1)
                }
            }
            Spacer(minLength: 0)
            Image(systemName: "chevron.right").font(.system(size: 14, weight: .semibold)).foregroundStyle(dot.text2)
        }
        .padding(.vertical, 8)
        .overlay(alignment: .bottom) { Rectangle().fill(Color.white.opacity(0.07)).frame(height: 0.5) }
        .contentShape(Rectangle())
        .onTapGesture { inside = source }
        .onLongPressGesture(minimumDuration: 0.45) {
            guard let key else { return }
            UIImpactFeedbackGenerator(style: .medium).impactOccurred()
            onAdd(key)
        }
        .accessibilityElement(children: .combine)
        .accessibilityAddTraits(.isButton)
        .accessibilityHint(key == nil ? "Opens its songs" : "Opens its songs. Hold to add the whole playlist")
    }

    /// A song: tap adds it (the plus becomes a tick); tapping the tick takes it out.
    private func songRow(_ id: String, on: Bool) -> some View {
        let song = store.song(id)
        return Button { onAdd("song:" + id) } label: {
            HStack(spacing: 12) {
                thumb(id)
                VStack(alignment: .leading, spacing: 1) {
                    Text(song.title ?? "…").font(.dot(19, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                    Text(song.artist ?? "").font(.dot(15)).foregroundStyle(dot.text2).lineLimit(1)
                }
                Spacer(minLength: 0)
                Image(systemName: on ? "checkmark" : "plus").font(.system(size: 15, weight: .bold))
                    .foregroundStyle(on ? dot.bg : dot.text)
                    .frame(width: 34, height: 34)
                    .background { if on { Circle().fill(dot.text) } else { DotRecessed(radius: 17) } }
            }
            .padding(.vertical, 8)
            .overlay(alignment: .bottom) { Rectangle().fill(Color.white.opacity(0.07)).frame(height: 0.5) }
            .contentShape(Rectangle())
        }
        .buttonStyle(DotPressStyle())
        .accessibilityLabel("\(song.title ?? "Song"), \(song.artist ?? "")")
        .accessibilityValue(on ? "In My Collection" : "")
    }
}

// MARK: - Popups

/// The dim, blurred room behind a popup; a tap on it closes the popup.
private struct PopupBackdrop: View {
    let onClose: () -> Void

    var body: some View {
        Rectangle().fill(.ultraThinMaterial)
            .overlay(Color(hex: 0x050505).opacity(0.5))
            .ignoresSafeArea()
            .onTapGesture { onClose() }
            .accessibilityLabel("Close")
            .accessibilityAddTraits(.isButton)
    }
}

/// A filled card, large: cover, title, what it is, then Play (Open for a playlist), Move, Remove.
private struct CollectionCardPopup: View {
    let card: GlobeTexture.Card
    let isList: Bool
    let onPlay: () -> Void
    let onMove: () -> Void
    let onRemove: () -> Void
    let onClose: () -> Void
    @Environment(\.dot) private var dot

    var body: some View {
        ZStack {
            PopupBackdrop(onClose: onClose)
            VStack(alignment: .leading, spacing: 0) {
                cover.frame(width: 220, height: 220)
                Text(card.title).font(.dot(26, bold: true)).foregroundStyle(dot.text).lineLimit(2).padding(.top, 14)
                Text(card.sub).font(.dot(17)).foregroundStyle(dot.text2).lineLimit(1)
                Button(action: onPlay) {
                    HStack(spacing: 7) {
                        Image(systemName: isList ? "arrow.up.right" : "play.fill").font(.system(size: 14, weight: .bold))
                        Text(isList ? "Open" : "Play").font(.dot(19, bold: true))
                    }
                    .foregroundStyle(dot.bg)
                    .frame(maxWidth: .infinity, minHeight: 46)
                    .background(Capsule().fill(dot.text))
                }
                .buttonStyle(DotPressStyle())
                .padding(.top, 16)
                HStack(spacing: 8) {
                    ghost("Move", action: onMove)
                    ghost("Remove", action: onRemove)
                }
                .padding(.top, 8)
            }
            .padding(16)
            .frame(width: 252)
            .background(DotRaised(radius: 42))
        }
    }

    @ViewBuilder private var cover: some View {
        if let song = card.coverSong {
            CoverImage(id: song, radius: 30)
        } else {
            DotRecessed(radius: 30).overlay(Image(systemName: "music.note.list").font(.system(size: 44)).foregroundStyle(dot.text2))
        }
    }

    private func ghost(_ title: String, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Text(title).font(.dot(18, bold: true)).foregroundStyle(dot.text)
                .frame(maxWidth: .infinity, minHeight: 44)
                .background(DotRecessed(radius: 22))
        }
        .buttonStyle(DotPressStyle())
    }
}

/// A playlist from the collection, opened by holding its card: cover, name and its songs; tapping a song plays it with
/// the rest of the list queued after it.
private struct CollectionListPopup: View {
    let card: GlobeTexture.Card
    let songs: [String]
    let maxHeight: CGFloat
    let onPlay: ([String], Int) -> Void
    let onClose: () -> Void
    @Environment(LibraryStore.self) private var store
    @Environment(PlayerEngine.self) private var engine
    @Environment(\.dot) private var dot

    var body: some View {
        ZStack {
            PopupBackdrop(onClose: onClose)
            VStack(spacing: 0) {
                head
                if songs.isEmpty {
                    Text("This playlist has no songs yet").font(.dot(16)).foregroundStyle(dot.text2).padding(.vertical, 28)
                } else {
                    ScrollView {
                        LazyVStack(spacing: 0) {
                            ForEach(Array(songs.enumerated()), id: \.offset) { index, id in row(id, index) }
                        }
                        .padding(.bottom, 8)
                    }
                    .scrollIndicators(.hidden)
                    .frame(maxHeight: min(CGFloat(songs.count) * 56 + 8, maxHeight - 110))
                }
            }
            .padding(.top, 16).padding(.horizontal, 10)
            .frame(maxWidth: 420)
            .background(DotRaised(radius: 32))
            .clipShape(RoundedRectangle(cornerRadius: 32, style: .continuous))
            .padding(.horizontal, 26)
            .onAppear { engine.ensureTitles(songs) }
        }
    }

    private var head: some View {
        HStack(spacing: 12) {
            Group {
                if let song = card.coverSong { CoverImage(id: song, radius: 14) } else { DotRecessed(radius: 14) }
            }
            .frame(width: 64, height: 64)
            VStack(alignment: .leading, spacing: 0) {
                Text(card.title).font(.dot(22, bold: true)).foregroundStyle(dot.text).lineLimit(2)
                Text(songs.count == 1 ? "1 song" : "\(songs.count) songs").font(.dot(15)).foregroundStyle(dot.text2)
            }
            Spacer(minLength: 0)
            Button { onPlay(songs, 0) } label: {
                Image(systemName: "play.fill").font(.system(size: 16)).foregroundStyle(dot.bg)
                    .frame(width: 46, height: 46).background(Circle().fill(dot.text))
            }
            .buttonStyle(DotPressStyle())
            .disabled(songs.isEmpty)
            .opacity(songs.isEmpty ? 0.4 : 1)
            .accessibilityLabel("Play")
        }
        .padding(.horizontal, 6).padding(.bottom, 12)
    }

    private func row(_ id: String, _ index: Int) -> some View {
        let song = store.song(id)
        return Button { onPlay(songs, index) } label: {
            HStack(spacing: 12) {
                CoverImage(id: id, radius: 8).frame(width: 44, height: 44)
                VStack(alignment: .leading, spacing: 0) {
                    HStack(spacing: 6) {
                        if engine.current == id { Circle().fill(dot.red).frame(width: 6, height: 6) }
                        Text(song.title ?? "…").font(.dot(18, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                    }
                    Text(song.artist ?? "").font(.dot(14)).foregroundStyle(dot.text2).lineLimit(1)
                }
                Spacer(minLength: 0)
            }
            .frame(height: 56)
            .padding(.horizontal, 6)
            .contentShape(Rectangle())
        }
        .buttonStyle(DotPressStyle())
    }
}
