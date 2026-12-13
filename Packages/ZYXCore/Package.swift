// swift-tools-version: 6.0
// ZYXCore: everything that is not on screen (music sources, queue rules, formatting).
// It has no UI, so it is tested with `swift test` on its own.
import PackageDescription

let package = Package(
    name: "ZYXCore",
    platforms: [.iOS(.v17), .macOS(.v14)],
    products: [
        .library(name: "ZYXCore", targets: ["ZYXCore"]),
    ],
    targets: [
        .target(name: "ZYXCore"),
        .testTarget(name: "ZYXCoreTests", dependencies: ["ZYXCore"]),
    ],
    swiftLanguageModes: [.v5]
)
