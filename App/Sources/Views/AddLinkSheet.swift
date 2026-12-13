import SwiftUI
import ZYXCore

/// Add a song by YouTube or YouTube Music link until search arrives (M5).
struct AddLinkSheet: View {
    @Environment(PlayerEngine.self) private var engine
    @Environment(\.dot) private var dot
    @Environment(\.dismiss) private var dismiss
    @State private var link = ""
    @State private var invalid = false

    var body: some View {
        VStack(alignment: .leading, spacing: 16) {
            Text("Add a song").font(.dot(26, bold: true)).foregroundStyle(dot.text)
            HStack(spacing: 10) {
                TextField("YouTube or YouTube Music link", text: $link)
                    .font(.dot(17))
                    .foregroundStyle(dot.text)
                    .textInputAutocapitalization(.never)
                    .autocorrectionDisabled()
                    .submitLabel(.go)
                    .onSubmit { add(playNow: true) }
                    .padding(.horizontal, 14)
                    .frame(height: 48)
                    .background(DotRecessed(radius: 14))
                // Pasting through PasteButton does not show iOS's "allow paste" prompt.
                PasteButton(payloadType: String.self) { strings in
                    if let first = strings.first { link = first }
                }
                .labelStyle(.iconOnly)
                .buttonBorderShape(.circle)
                .tint(dot.text)
            }
            if invalid {
                Text("That doesn't look like a YouTube video link").font(.dot(15)).foregroundStyle(dot.red)
            }
            HStack(spacing: 12) {
                DotPillButton(title: "Play now", symbol: "play.fill") { add(playNow: true) }
                DotPillButton(title: "Play next", symbol: "text.insert") { add(playNow: false) }
            }
            .disabled(link.trimmingCharacters(in: .whitespaces).isEmpty)
            Spacer(minLength: 0)
        }
        .padding(24)
        .background(dot.bg.ignoresSafeArea())
    }

    private func add(playNow: Bool) {
        if engine.add(link: link, playNow: playNow) {
            dismiss()
        } else {
            invalid = true
        }
    }
}
