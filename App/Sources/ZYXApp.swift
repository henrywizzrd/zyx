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
    let updates = UpdateChecker()
    let ui = UIState()

    init() {
        Log.add(.app, "launch · memory \(Log.memoryMB()) MB")
        HitchWatch.shared.start()
        ImageCache.useDiskCache()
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
    @State private var showSplash = true
    @AppStorage("onboardingDone") private var onboardingDone = false

    var body: some View {
        ZStack {
            if onboardingDone {
                AppShell()
            } else {
                OnboardingFlow { onboardingDone = true }
            }
            if showSplash {
                // zIndex: a view leaving a ZStack drops under its neighbours unless it is told to stay on top, so the
                // fade never showed (the splash just vanished). It also grows a little as it clears, like a lens
                // pulling back, and the app comes into focus under it.
                SplashView()
                    .transition(.asymmetric(insertion: .identity, removal: .opacity.combined(with: .scale(scale: 1.06))))
                    .zIndex(1)
            }
        }
        .task {
            try? await Task.sleep(for: .milliseconds(500))
            HitchWatch.shared.measure("launch screen fades", for: 0.5)
            withAnimation(.easeInOut(duration: 0.45)) { showSplash = false }
        }
        .task { await model.updates.check() }
        .onReceive(NotificationCenter.default.publisher(for: UIApplication.didReceiveMemoryWarningNotification)) { _ in
            Log.add(.error, "memory warning · \(Log.memoryMB()) MB used")
        }
        .onChange(of: phase) { old, newPhase in
            Log.add(.app, "scene \(old) → \(newPhase) · memory \(Log.memoryMB()) MB")
            HitchWatch.shared.setActive(newPhase == .active)
            if newPhase != .active { model.store.saveNow() }
            if newPhase == .active { Task { await model.updates.check() } }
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
            .environment(model.updates)
            .environment(model.ui)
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
