import SwiftUI
import UIKit

/// Opens the log page from any navigation stack that has musicDestinations().
enum LogRoute: Hashable { case log }

/// Settings > App log: the app's own log, newest first, to copy and send. Filter by area; Copy puts the whole log
/// (with the phone and build on top) on the clipboard.
struct LogView: View {
    @Environment(\.dot) private var dot
    @State private var area: Log.Area?
    @State private var copied = false
    private let feed = LogFeed.shared

    var body: some View {
        let _ = feed.version
        let all = Log.snapshot()
        let lines = Array(all.filter { area == nil || $0.area == area }.suffix(600).reversed())
        ScrollView {
            LazyVStack(alignment: .leading, spacing: 10, pinnedViews: []) {
                DotHeader(title: "App log", showsBack: true)
                Text("\(all.count) lines kept (newest first, 600 shown). Copy sends everything, with your phone and build on top.")
                    .font(.dot(14)).foregroundStyle(dot.text2).fixedSize(horizontal: false, vertical: true)
                HStack(spacing: 10) {
                    DotPillButton(title: copied ? "Copied" : "Copy log", symbol: copied ? "checkmark" : "doc.on.doc") {
                        UIPasteboard.general.string = Log.export()
                        copied = true
                        UINotificationFeedbackGenerator().notificationOccurred(.success)
                    }
                    DotPillButton(title: "Clear", symbol: "trash") { Log.clear(); copied = false }
                }
                ScrollView(.horizontal) {
                    HStack(spacing: 6) {
                        chip("all", on: area == nil) { area = nil }
                        ForEach(Log.Area.allCases, id: \.self) { a in
                            chip(a.rawValue, on: area == a) { area = a }
                        }
                    }
                    .padding(4)
                }
                .scrollIndicators(.hidden)
                .background(DotRecessed(radius: 22))
                ForEach(lines) { line in
                    Text(line.shown)
                        .font(.system(size: 11, design: .monospaced))
                        .foregroundStyle(line.area == .error || line.area == .hitch ? dot.red : dot.text)
                        .frame(maxWidth: .infinity, alignment: .leading)
                        .textSelection(.enabled)
                }
            }
            .padding(.horizontal, 16)
            .padding(.bottom, 40)
        }
        .scrollIndicators(.hidden)
        .background(dot.bg)
        .toolbar(.hidden, for: .navigationBar)
    }

    private func chip(_ title: String, on: Bool, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Text(title).font(.dot(15, bold: on)).foregroundStyle(on ? dot.text : dot.text2)
                .padding(.horizontal, 12).frame(height: 34)
                .background { if on { DotRaised(radius: 17) } }
        }
        .buttonStyle(DotPressStyle())
    }
}
