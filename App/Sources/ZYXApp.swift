import Observation
import SwiftUI

@main
struct ZYXApp: App {
    @State private var model = AppModel()

    var body: some Scene {
        WindowGroup {
            RootView()
                .zyx(model)
        }
    }
}

/// The app's long-lived objects, made once.
@MainActor
@Observable
final class AppModel {
    let store: LibraryStore
    let downloads: DownloadManager
    let engine: PlayerEngine
    let meter: FPSMeter
    let account: AccountStore

    init() {
        let store = LibraryStore()
        let downloads = DownloadManager(library: store)
        self.store = store
        self.downloads = downloads
        engine = PlayerEngine(library: store, downloads: downloads)
        meter = FPSMeter()
        account = AccountStore(library: store)
    }
}

struct RootView: View {
    @Environment(AppModel.self) private var model
    @Environment(\.scenePhase) private var phase

    var body: some View {
        AppShell()
            .onChange(of: phase) { _, newPhase in
                if newPhase != .active { model.store.saveNow() }
            }
    }
}

extension View {
    /// Hands the app's objects and the Dot palette to a view tree. Applied again on sheets and full-screen pages.
    func zyx(_ model: AppModel) -> some View {
        modifier(DotThemed())
            .environment(model)
            .environment(model.store)
            .environment(model.downloads)
            .environment(model.engine)
            .environment(model.meter)
            .environment(model.account)
    }
}

/// Sets the Dot palette from the current light or dark mode.
struct DotThemed: ViewModifier {
    @Environment(\.colorScheme) private var scheme

    func body(content: Content) -> some View {
        let palette = DotPalette.of(scheme)
        content
            .environment(\.dot, palette)
            .tint(palette.text)
    }
}
