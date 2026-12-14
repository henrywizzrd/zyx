import Observation
import SwiftUI
import UIKit
import ZYXCore

/// The flat picture of My Collection's surface (lab: src/components/collection/globeTexture.ts): every place drawn as a
/// card (cover, title, artist; a playlist says "Playlist" where a song has its artist; an empty place is a grey card
/// with a plus). The globe's shader bends this one picture, which is why each card curves with the surface.
/// Kept as one bitmap at 2x; only the cards that changed are drawn again, a batch at a time, and a new picture is
/// handed out at most every 0.3 s (covers arrive in bursts).
@MainActor
@Observable
final class GlobeTexture {
    /// What a place shows.
    struct Card: Equatable {
        let key: String
        let title: String
        let sub: String
        let coverSong: String?
        let art: URL?
    }

    /// The current picture, for the shader.
    private(set) var image: Image?

    /// This place's cover is in (or there is none to wait for).
    @ObservationIgnored var onCover: (@MainActor (Int) -> Void)?
    /// A new picture was handed out.
    @ObservationIgnored var onPicture: (@MainActor () -> Void)?

    @ObservationIgnored private let context: CGContext?
    @ObservationIgnored private var drawn: [Card??]
    @ObservationIgnored private var cards: [Card?] = []
    @ObservationIgnored private var queue: [Int] = []
    @ObservationIgnored private var pumping = false
    @ObservationIgnored private var snapshot: Task<Void, Never>?
    @ObservationIgnored private var alive = true

    static let scale: CGFloat = 2
    private static let room = UIColor(white: 0.043, alpha: 1)

    init() {
        let w = Int(CollectionLayout.width * Self.scale), h = Int(CollectionLayout.height * Self.scale)
        context = CGContext(data: nil, width: w, height: h, bitsPerComponent: 8, bytesPerRow: 0,
                            space: CGColorSpaceCreateDeviceRGB(), bitmapInfo: CGImageAlphaInfo.premultipliedLast.rawValue)
        drawn = Array(repeating: nil, count: CollectionLayout.places.count)
        if let context {
            // UIKit's way round: y grows downwards, in points
            context.translateBy(x: 0, y: CGFloat(h))
            context.scaleBy(x: Self.scale, y: -Self.scale)
            context.setFillColor(Self.room.cgColor)
            context.fill(CGRect(x: 0, y: 0, width: CollectionLayout.width, height: CollectionLayout.height))
        }
    }

    func stop() {
        alive = false
        snapshot?.cancel()
        onCover = nil
        onPicture = nil
    }

    /// Brings the picture in line with the collection: only the places whose content changed are drawn again. Many
    /// at once (the first build draws every card) are spread over several turns of the main thread.
    func sync(_ cards: [Card?]) {
        self.cards = cards
        for i in CollectionLayout.places.indices {
            let card = i < cards.count ? cards[i] : nil
            if drawn[i] != .some(card), !queue.contains(i) { queue.append(i) }
        }
        if queue.count <= 6 {
            pump(6)
        } else if !pumping {
            pumping = true
            Task { @MainActor [weak self] in
                let timer = Log.timer()
                var count = 0
                while let self, self.alive, !self.queue.isEmpty {
                    count += self.queue.count > 14 ? 14 : self.queue.count
                    self.pump(14)
                    await Task.yield()
                }
                self?.pumping = false
                Log.add(.ui, "collection: drew \(count) cards in \(timer.ms) ms")
            }
        }
    }

    private func pump(_ limit: Int) {
        var n = 0
        while !queue.isEmpty, n < limit {
            let i = queue.removeFirst()
            let card = i < cards.count ? cards[i] : nil
            if drawn[i] == .some(card) { continue }
            drawn[i] = .some(card)
            // a card whose cover is on its way is drawn plain grey with its title; cover, colour and title then come in
            // together (lab 10/12: a letter on an unrelated colour flashed first). A card that only changed its text
            // keeps its cover if the cache still has it.
            let ready = card?.coverSong.flatMap { ImageCache.peek(song: $0) }
            draw(i, card, cover: ready, waiting: card?.coverSong != nil && ready == nil)
            if let card, card.coverSong != nil, ready == nil { loadCover(i, card) } else { onCover?(i) }
            n += 1
        }
        if n > 0, queue.isEmpty { changed() }
    }

    private func loadCover(_ i: Int, _ card: Card) {
        guard let song = card.coverSong else { return }
        Task { @MainActor [weak self] in
            let cover = await ImageCache.shared.image(for: song, art: card.art)
            guard let self, self.alive, self.drawn[i] == .some(card) else { return }   // gone, or the place shows something else now
            self.draw(i, card, cover: cover, waiting: false)
            self.onCover?(i)
            self.changed()
        }
    }

    /// One new picture per burst of changes.
    private func changed() {
        guard snapshot == nil else { return }
        snapshot = Task { @MainActor [weak self] in
            try? await Task.sleep(for: .milliseconds(300))
            guard let self, self.alive else { return }
            self.snapshot = nil
            if let cg = self.context?.makeImage() {
                self.image = Image(uiImage: UIImage(cgImage: cg, scale: Self.scale, orientation: .up))
                self.onPicture?()
            }
        }
    }

    // MARK: Drawing

    /// One card, drawn at its place (and once more across the seam when it crosses the bottom edge).
    private func draw(_ i: Int, _ card: Card?, cover: UIImage?, waiting: Bool) {
        guard let context else { return }
        let p = CollectionLayout.places[i]
        let offsets: [CGFloat] = p.y + p.h > CollectionLayout.height ? [0, -CollectionLayout.height] : [0]
        UIGraphicsPushContext(context)
        defer { UIGraphicsPopContext() }
        let soft = cover.map(Self.softened)
        for oy in offsets {
            context.saveGState()
            context.clip(to: CGRect(x: p.x, y: p.y + oy, width: p.w, height: p.h))
            Self.paint(context, p, oy, card, cover, soft, waiting)
            context.restoreGState()
        }
    }

    /// The cover shrunk to a few pixels: drawn large it is a smooth blur of its colours (the card's background).
    private static func softened(_ cover: UIImage) -> UIImage {
        let format = UIGraphicsImageRendererFormat()
        format.scale = 1
        format.opaque = true
        return UIGraphicsImageRenderer(size: CGSize(width: 6, height: 6), format: format).image { _ in
            cover.draw(in: CGRect(x: 0, y: 0, width: 6, height: 6))
        }
    }

    private static func paint(_ c: CGContext, _ p: CollectionLayout.Place, _ oy: CGFloat, _ card: Card?, _ cover: UIImage?, _ soft: UIImage?, _ waiting: Bool) {
        let gap = CollectionLayout.gap
        let x = p.x + gap / 2, y = p.y + oy + gap / 2
        let w = p.w - gap, h = p.h - gap
        let pad = w * 0.07
        let cw = w - pad * 2
        let r = w * 0.11
        room.setFill()
        c.fill(CGRect(x: p.x, y: p.y + oy, width: p.w, height: p.h))
        let bodyRect = CGRect(x: x, y: y, width: w, height: h)
        let body = UIBezierPath(roundedRect: bodyRect, cornerRadius: r)

        c.saveGState()
        body.addClip()
        if let soft {
            // the card takes its colour from its own cover, blown up and blurred behind everything, darker towards the
            // bottom so the title stays readable
            let side = max(w, h) * 1.5
            c.interpolationQuality = .high
            soft.draw(in: CGRect(x: bodyRect.midX - side / 2, y: bodyRect.midY - side / 2, width: side, height: side))
            gradient(c, bodyRect, UIColor(white: 0, alpha: 0.22), UIColor(white: 0, alpha: 0.58))
        } else if card != nil, !waiting {
            gradient(c, bodyRect, UIColor(white: 0.20, alpha: 1), UIColor(white: 0.09, alpha: 1))
        } else {
            gradient(c, bodyRect, UIColor(white: 0.15, alpha: 1), UIColor(white: 0.08, alpha: 1))
        }
        c.restoreGState()
        UIColor(white: 1, alpha: card == nil ? 0.09 : 0.16).setStroke()
        body.lineWidth = 1
        body.stroke()

        let box = CGRect(x: x + pad, y: y + pad, width: cw, height: cw)
        let boxShape = UIBezierPath(roundedRect: box, cornerRadius: r * 0.7)
        let textTop = box.maxY
        let space = h - pad * 2 - cw   // height left under the cover

        guard let card else {
            // an empty place: a well with a plus made of dots, and two faint lines where a title would be
            UIColor(white: 1, alpha: 0.05).setFill()
            boxShape.fill()
            UIColor(white: 1, alpha: 0.34).setFill()
            let step = cw * 0.075, dot = cw * 0.024
            for k in -2...2 {
                for (dx, dy) in k == 0 ? [(0.0, 0.0)] : [(Double(k), 0.0), (0.0, Double(k))] {
                    c.fillEllipse(in: CGRect(x: box.midX + dx * step - dot, y: box.midY + dy * step - dot, width: dot * 2, height: dot * 2))
                }
            }
            UIColor(white: 1, alpha: 0.12).setFill()
            UIBezierPath(roundedRect: CGRect(x: box.minX, y: textTop + space * 0.3, width: cw * 0.62, height: w * 0.055), cornerRadius: w * 0.03).fill()
            UIColor(white: 1, alpha: 0.07).setFill()
            UIBezierPath(roundedRect: CGRect(x: box.minX, y: textTop + space * 0.3 + w * 0.1, width: cw * 0.38, height: w * 0.045), cornerRadius: w * 0.025).fill()
            return
        }

        c.saveGState()
        boxShape.addClip()
        if let cover {
            let scale = max(box.width / max(cover.size.width, 1), box.height / max(cover.size.height, 1))
            let iw = cover.size.width * scale, ih = cover.size.height * scale
            c.interpolationQuality = .high
            cover.draw(in: CGRect(x: box.midX - iw / 2, y: box.midY - ih / 2, width: iw, height: ih))
        } else {
            UIColor(white: 1, alpha: 0.07).setFill()
            c.fill(box)
            if !waiting {
                // no cover exists: the first letter
                let first = String(card.title.trimmingCharacters(in: .whitespaces).prefix(1)).uppercased()
                let letter = NSAttributedString(string: first.isEmpty ? "♪" : first,
                                                attributes: [.font: font(cw * 0.5, bold: true), .foregroundColor: UIColor(white: 1, alpha: 0.9)])
                let s = letter.size()
                letter.draw(at: CGPoint(x: box.midX - s.width / 2, y: box.midY - s.height / 2))
            }
        }
        c.restoreGState()

        let titleSize = w * 0.105, subSize = w * 0.085
        let titleFont = font(titleSize, bold: true), subFont = font(subSize, bold: false)
        let block = titleFont.lineHeight + subFont.lineHeight
        let ty = textTop + max(0, (space - block) / 2)
        line(card.title, CGRect(x: box.minX, y: ty, width: cw, height: titleFont.lineHeight), titleFont, UIColor.white)
        line(card.sub, CGRect(x: box.minX, y: ty + titleFont.lineHeight, width: cw, height: subFont.lineHeight), subFont, UIColor(white: 1, alpha: 0.6))
    }

    private static func font(_ size: CGFloat, bold: Bool) -> UIFont {
        UIFont(name: bold ? "ZyxDot-Bold" : "ZyxDot-Regular", size: size) ?? .systemFont(ofSize: size * 0.85, weight: bold ? .bold : .medium)
    }

    private static func line(_ text: String, _ rect: CGRect, _ font: UIFont, _ color: UIColor) {
        let style = NSMutableParagraphStyle()
        style.lineBreakMode = .byTruncatingTail
        NSAttributedString(string: text, attributes: [.font: font, .foregroundColor: color, .paragraphStyle: style])
            .draw(with: rect, options: [.usesLineFragmentOrigin, .truncatesLastVisibleLine], context: nil)
    }

    private static func gradient(_ c: CGContext, _ rect: CGRect, _ top: UIColor, _ bottom: UIColor) {
        guard let g = CGGradient(colorsSpace: CGColorSpaceCreateDeviceRGB(), colors: [top.cgColor, bottom.cgColor] as CFArray, locations: [0, 1]) else { return }
        c.drawLinearGradient(g, start: CGPoint(x: 0, y: rect.minY), end: CGPoint(x: 0, y: rect.maxY), options: [])
    }
}
