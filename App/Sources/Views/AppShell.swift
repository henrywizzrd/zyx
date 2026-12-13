import SwiftUI
import ZYXCore

enum AppTab: Hashable {
    case home, library
}

/// Pages, the floating dock and the mini player above it.
struct AppShell: View {
    @Environment(PlayerEngine.self) private var engine
    @Environment(AppModel.self) private var model
    @Environment(\.dot) private var dot
    @State private var tab: AppTab = .home
    @State private var showPlayer = false
    @State private var showAdd = false

    var body: some View {
        ZStack(alignment: .bottom) {
            dot.bg.ignoresSafeArea()

            ZStack {
                NavigationStack { HomeView() }
                    .opacity(tab == .home ? 1 : 0)
                    .allowsHitTesting(tab == .home)
                NavigationStack { LibraryView() }
                    .opacity(tab == .library ? 1 : 0)
                    .allowsHitTesting(tab == .library)
            }

            VStack(spacing: 10) {
                if engine.current != nil {
                    MiniPlayer { showPlayer = true }
                        .transition(.move(edge: .bottom).combined(with: .opacity))
                }
                Dock(tab: $tab) { showAdd = true }
            }
            .padding(.horizontal, 14)
            .padding(.bottom, 6)
            .animation(.easeOut(duration: 0.25), value: engine.current != nil)
        }
        .overlay(alignment: .topTrailing) {
            FPSBadge().padding(.trailing, 16).padding(.top, 2)
        }
        .fullScreenCover(isPresented: $showPlayer) {
            PlayerView().zyx(model)
        }
        .sheet(isPresented: $showAdd) {
            AddLinkSheet()
                .zyx(model)
                .presentationDetents([.height(300)])
        }
    }
}

/// The floating dock: Home, Library and Add. The chosen tab is pressed into the dock (no red dot on the dock).
struct Dock: View {
    @Binding var tab: AppTab
    let onAdd: () -> Void
    @Environment(\.dot) private var dot

    var body: some View {
        HStack(spacing: 6) {
            item("house.fill", "Home", selected: tab == .home) { tab = .home }
            item("square.stack.fill", "Library", selected: tab == .library) { tab = .library }
            item("plus", "Add", selected: false, action: onAdd)
        }
        .padding(6)
        .frame(height: 66)
        .floating(33)
    }

    private func item(_ symbol: String, _ label: String, selected: Bool, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            VStack(spacing: 2) {
                Image(systemName: symbol).font(.system(size: 18, weight: .semibold))
                Text(label).font(.dot(13, bold: true))
            }
            .foregroundStyle(selected ? dot.text : dot.text2)
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .background { if selected { DotRecessed(radius: 27) } }
            .contentShape(Rectangle())
        }
        .buttonStyle(DotPressStyle())
        .accessibilityLabel(label)
        .accessibilityAddTraits(selected ? .isSelected : [])
    }
}

/// The mini player pill above the dock. The cover's left side follows the pill's curve, its right side keeps
/// small corners, and it runs a third wider than tall (as in the main app).
struct MiniPlayer: View {
    let onOpen: () -> Void
    @Environment(PlayerEngine.self) private var engine
    @Environment(LibraryStore.self) private var store
    @Environment(\.dot) private var dot

    var body: some View {
        let id = engine.current ?? ""
        HStack(spacing: 10) {
            Button(action: onOpen) {
                HStack(spacing: 10) {
                    CoverImage(id: id, radius: 0)
                        .frame(width: 52, height: 39)
                        .clipShape(UnevenRoundedRectangle(topLeadingRadius: 20, bottomLeadingRadius: 20,
                                                          bottomTrailingRadius: 8, topTrailingRadius: 8,
                                                          style: .continuous))
                    VStack(alignment: .leading, spacing: 1) {
                        Text(store.song(id).title ?? "Loading…")
                            .font(.dot(16, bold: true))
                            .foregroundStyle(dot.text)
                            .lineLimit(1)
                        if engine.isLoading {
                            Text("Loading…").font(.dot(13)).foregroundStyle(dot.text2)
                        } else if engine.error != nil {
                            Text("Couldn't play").font(.dot(13)).foregroundStyle(dot.red)
                        }
                    }
                    Spacer(minLength: 0)
                }
                .contentShape(Rectangle())
            }
            .buttonStyle(.plain)
            .accessibilityLabel("Open player")

            Button { engine.togglePlay() } label: {
                Image(systemName: engine.isPlaying ? "pause.fill" : "play.fill")
                    .font(.system(size: 20))
                    .foregroundStyle(dot.text)
                    .frame(width: 44, height: 44)
            }
            .buttonStyle(DotPressStyle())
            .accessibilityLabel(engine.isPlaying ? "Pause" : "Play")

            Button { engine.next() } label: {
                Image(systemName: "forward.fill")
                    .font(.system(size: 18))
                    .foregroundStyle(engine.queue.hasNext ? dot.text : dot.text2.opacity(0.5))
                    .frame(width: 44, height: 44)
            }
            .buttonStyle(DotPressStyle())
            .disabled(!engine.queue.hasNext)
            .accessibilityLabel("Next")
        }
        .padding(.leading, 6)
        .padding(.trailing, 6)
        .frame(height: 52)
        .floating(26)
    }
}
