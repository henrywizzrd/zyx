import Foundation
import Observation
import ZYXCore

/// Saves songs (audio and cover) to the phone so they play offline.
@MainActor
@Observable
final class DownloadManager {
    /// Songs being downloaded and how far along (0...1).
    private(set) var progress: [String: Double] = [:]
    private(set) var failed: [String: String] = [:]

    @ObservationIgnored private let library: LibraryStore
    @ObservationIgnored private var tasks: [String: Task<Void, Never>] = [:]
    /// Read when a download starts, so it follows the "Server fallback" switch.
    @ObservationIgnored var allowServer: @MainActor () -> Bool = { true }

    private static let chunk = 1_048_576   // YouTube serves big files slowly unless asked in ranges

    init(library: LibraryStore) {
        self.library = library
    }

    nonisolated static var folder: URL { LibraryStore.folder.appendingPathComponent("Downloads", isDirectory: true) }
    nonisolated static func audioURL(_ id: String) -> URL { folder.appendingPathComponent("\(id).m4a") }
    /// Songs imported from Files (Offline music) keep their cover in the Offline folder.
    nonisolated static func coverURL(_ id: String) -> URL {
        OfflineStore.isLocal(id) ? OfflineStore.coverURL(id) : folder.appendingPathComponent("\(id).jpg")
    }

    /// The song's file on the phone: a download, or a song imported from Files (Offline music), which the player
    /// then plays as it plays a download.
    func localAudio(_ id: String) -> URL? {
        if OfflineStore.isLocal(id) { return OfflineStore.audioURL(id) }
        let url = Self.audioURL(id)
        return FileManager.default.fileExists(atPath: url.path) ? url : nil
    }

    func isDownloading(_ id: String) -> Bool { progress[id] != nil }

    func download(_ id: String) {
        guard progress[id] == nil, localAudio(id) == nil else { return }
        progress[id] = 0
        failed[id] = nil
        let serverAllowed = self.allowServer()
        tasks[id] = Task { [weak self] in
            do {
                try Self.prepareFolder()
                let resolved = try await StreamResolver.resolve(id: id, allowServer: serverAllowed)
                try await Self.fetch(resolved.url, to: Self.audioURL(id)) { fraction in
                    self?.progress[id] = fraction
                }
                await Self.saveCover(id)
                guard let self else { return }
                self.library.update {
                    $0.setDownloaded(id, at: Date())
                    if let seconds = resolved.duration { $0.setDuration(seconds, for: id) }
                }
                self.progress[id] = nil
            } catch {
                guard let self else { return }
                self.progress[id] = nil
                if !(error is CancellationError) { self.failed[id] = error.localizedDescription }
            }
            self?.tasks[id] = nil
        }
    }

    func cancel(_ id: String) {
        tasks[id]?.cancel()
    }

    func remove(_ id: String) {
        try? FileManager.default.removeItem(at: Self.audioURL(id))
        try? FileManager.default.removeItem(at: Self.coverURL(id))
        library.update { $0.setDownloaded(id, at: nil) }
    }

    /// Bytes used by downloads.
    func usedBytes() -> Int64 {
        let files = (try? FileManager.default.contentsOfDirectory(at: Self.folder, includingPropertiesForKeys: [.fileSizeKey])) ?? []
        return files.reduce(0) { $0 + Int64((try? $1.resourceValues(forKeys: [.fileSizeKey]).fileSize) ?? 0) }
    }

    // MARK: Files

    enum Failure: LocalizedError {
        case http(Int)
        var errorDescription: String? {
            switch self { case .http(let code): return "Download failed (HTTP \(code))" }
        }
    }

    private static func prepareFolder() throws {
        var url = folder
        try FileManager.default.createDirectory(at: url, withIntermediateDirectories: true)
        var values = URLResourceValues()
        values.isExcludedFromBackup = true   // can be downloaded again; keeps iCloud backups small
        try? url.setResourceValues(values)
    }

    /// Downloads in 1 MB ranges when the size is known (it is on YouTube's addresses), else in one go.
    private static func fetch(_ source: URL, to destination: URL, progress: @escaping @MainActor (Double) -> Void) async throws {
        let part = destination.appendingPathExtension("part")
        try? FileManager.default.removeItem(at: part)

        if let total = StreamURL.contentLength(of: source) {
            FileManager.default.createFile(atPath: part.path, contents: nil)
            let handle = try FileHandle(forWritingTo: part)
            defer { try? handle.close() }
            var offset = 0
            while offset < total {
                try Task.checkCancellation()
                var request = URLRequest(url: source)
                request.setValue("bytes=\(offset)-\(min(offset + chunk, total) - 1)", forHTTPHeaderField: "Range")
                let (data, response) = try await URLSession.shared.data(for: request)
                let code = (response as? HTTPURLResponse)?.statusCode ?? 0
                guard (200...299).contains(code), !data.isEmpty else { throw Failure.http(code) }
                try handle.write(contentsOf: data)
                offset += data.count
                progress(Double(offset) / Double(total))
            }
        } else {
            let (temp, response) = try await URLSession.shared.download(from: source)
            let code = (response as? HTTPURLResponse)?.statusCode ?? 0
            guard (200...299).contains(code) else { throw Failure.http(code) }
            try FileManager.default.moveItem(at: temp, to: part)
        }
        try? FileManager.default.removeItem(at: destination)
        try FileManager.default.moveItem(at: part, to: destination)
    }

    private static func saveCover(_ id: String) async {
        for url in StreamResolver.artworkCandidates(id: id) {
            guard let result = try? await URLSession.shared.data(from: url),
                  (result.1 as? HTTPURLResponse)?.statusCode == 200 else { continue }
            try? result.0.write(to: coverURL(id), options: .atomic)
            return
        }
    }
}
