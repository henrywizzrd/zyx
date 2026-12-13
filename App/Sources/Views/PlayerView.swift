import SwiftUI
import ZYXCore

struct QueueSheet: View {
    @Environment(PlayerEngine.self) private var engine
    @Environment(\.dot) private var dot

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
                Text("Queue").font(.dot(26, bold: true)).foregroundStyle(dot.text).padding(.top, 20)
                LazyVStack(spacing: 0) {
                    ForEach(Array(engine.queue.ids.enumerated()), id: \.offset) { index, id in
                        SongRow(id: id) { engine.play(at: index) }
                            .opacity(index < (engine.queue.index ?? 0) ? 0.45 : 1)
                    }
                }
            }
            .padding(.horizontal, 20)
            .padding(.bottom, 30)
        }
        .background(dot.bg.ignoresSafeArea())
    }
}
