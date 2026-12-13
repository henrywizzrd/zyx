import Foundation
import Observation
import ZYXCore

/// Keeps the Library in a JSON file in Application Support and saves shortly after each change.
@MainActor
@Observable
final class LibraryStore {
    private(set) var library: Library

    @ObservationIgnored private var saveTask: Task<Void, Never>?

    nonisolated static var folder: URL {
        FileManager.default.urls(for: .applicationSupportDirectory, in: .userDomainMask)[0]
    }

    nonisolated private static var fileURL: URL { folder.appendingPathComponent("library.json") }

    init() {
        if let data = try? Data(contentsOf: Self.fileURL),
           let saved = try? JSONDecoder().decode(Library.self, from: data) {
            library = saved
        } else {
            library = Library()
        }
    }

    func song(_ id: String) -> Song { library.song(id) }

    @discardableResult
    func update<T>(_ change: (inout Library) -> T) -> T {
        let before = library
        let result = change(&library)
        if library != before { scheduleSave() }
        return result
    }

    /// Writes right away (the app is going to the background).
    func saveNow() {
        saveTask?.cancel()
        Self.write(library)
    }

    private func scheduleSave() {
        saveTask?.cancel()
        saveTask = Task { [weak self] in
            try? await Task.sleep(for: .milliseconds(500))
            guard let self, !Task.isCancelled else { return }
            Self.write(self.library)
        }
    }

    nonisolated private static func write(_ library: Library) {
        do {
            try FileManager.default.createDirectory(at: folder, withIntermediateDirectories: true)
            let data = try JSONEncoder().encode(library)
            try data.write(to: fileURL, options: .atomic)
        } catch {
            print("Library save failed: \(error)")
        }
    }
}
