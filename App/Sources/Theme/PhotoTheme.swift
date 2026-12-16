import CoreImage
import SwiftUI
import UIKit

// MARK: Photo theme store

/// The background photo the user picked in Theme (Glass › Background › Photo), and a blurred copy made once when it
/// is picked.
/// The blurred copy is what "baked" glass cards show, so scrolling only moves a picture and never blurs anything.
@MainActor
@Observable
final class PhotoTheme {
    static let shared = PhotoTheme()

    private(set) var photo: UIImage?
    private(set) var blurred: UIImage?
    private(set) var working = false

    private static var folder: URL {
        let url = FileManager.default.urls(for: .applicationSupportDirectory, in: .userDomainMask)[0]
            .appendingPathComponent("PhotoTheme", isDirectory: true)
        try? FileManager.default.createDirectory(at: url, withIntermediateDirectories: true)
        return url
    }
    private static var photoURL: URL { folder.appendingPathComponent("photo.jpg") }
    private static var blurURL: URL { folder.appendingPathComponent("photo-blur.jpg") }

    private init() {
        photo = UIImage(contentsOfFile: Self.photoURL.path)
        blurred = UIImage(contentsOfFile: Self.blurURL.path)
    }

    /// Keeps the picked image (at most 1800 px on the long side) and makes the blurred copy off the main thread.
    func set(_ data: Data) async {
        working = true
        defer { working = false }
        let made = await Task.detached(priority: .userInitiated) { () -> (Data, Data)? in
            guard let source = UIImage(data: data) else { return nil }
            let photo = Self.downscale(source, longSide: 1800)
            guard let blur = Self.blur(photo, radius: 22),
                  let p = photo.jpegData(compressionQuality: 0.9),
                  let b = blur.jpegData(compressionQuality: 0.85) else { return nil }
            return (p, b)
        }.value
        guard let made else {
            Log.add(.error, "theme photo could not be read")
            return
        }
        let (p, b) = made
        try? p.write(to: Self.photoURL, options: .atomic)
        try? b.write(to: Self.blurURL, options: .atomic)
        photo = UIImage(data: p)
        blurred = UIImage(data: b)
        Log.add(.ui, "theme photo set · \(p.count / 1024) KB, blurred copy \(b.count / 1024) KB")
    }

    nonisolated private static func downscale(_ image: UIImage, longSide: CGFloat) -> UIImage {
        let size = image.size
        let scale = min(1, longSide / max(size.width, size.height))
        let target = CGSize(width: (size.width * scale).rounded(), height: (size.height * scale).rounded())
        let format = UIGraphicsImageRendererFormat()
        format.scale = 1
        format.opaque = true
        return UIGraphicsImageRenderer(size: target, format: format).image { _ in
            image.draw(in: CGRect(origin: .zero, size: target))
        }
    }

    /// Blurred at half size (a wide blur hides the lost detail) and scaled back, so it lines up with the photo.
    nonisolated private static func blur(_ image: UIImage, radius: Double) -> UIImage? {
        let small = downscale(image, longSide: max(image.size.width, image.size.height) / 2)
        guard let input = CIImage(image: small) else { return nil }
        let blurred = input.clampedToExtent()
            .applyingFilter("CIGaussianBlur", parameters: [kCIInputRadiusKey: radius])
            .applyingFilter("CIColorControls", parameters: [kCIInputSaturationKey: 1.25])
            .cropped(to: input.extent)
        let context = CIContext(options: [.useSoftwareRenderer: false])
        guard let cg = context.createCGImage(blurred, from: input.extent) else { return nil }
        return downscale(UIImage(cgImage: cg), longSide: max(image.size.width, image.size.height))
    }
}
