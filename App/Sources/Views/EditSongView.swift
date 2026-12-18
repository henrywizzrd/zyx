import PhotosUI
import SwiftUI
import UniformTypeIdentifiers
import ZYXCore

/// Edit song (18/12, Tyson; mock boards 31–38): cover, name, artist, album and lyrics of a song imported from Files.
/// Nothing changes until Save. Saved on the phone and in the account; Share these edits sends a `.zyxsong` file
/// with the cover and lyrics (never the music) that a friend opens on the same song.
struct EditSongView: View {
    let id: String
    @Environment(LibraryStore.self) private var library
    @Environment(AccountStore.self) private var account
    @Environment(\.dot) private var dot
    @Environment(\.dismiss) private var dismiss
    @State private var title = ""
    @State private var artist = ""
    @State private var album = ""
    @State private var lyrics: SongEdits.EditLyrics?
    @State private var cover: SongEdits.CoverChange = .keep
    @State private var preview: UIImage?
    @State private var photo: PhotosPickerItem?
    @State private var choosingPhoto = false
    @State private var sharing: SharedFile?
    @State private var restoring = false
    @State private var loaded = false

    private var song: OfflineStore.Song? { OfflineStore.shared.song(id) }

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 16) {
                    coverBlock.frame(maxWidth: .infinity)
                    field("Name", text: $title, prompt: "Song name")
                    field("Artist", text: $artist, prompt: "Unknown artist",
                          hint: "Separate several with a comma: each gets its own page")
                    field("Album", text: $album, prompt: "None")
                    lyricsRow
                    shareRow
                    footer
                }
                .padding(.horizontal, 20)
                .padding(.top, 8)
                .padding(.bottom, 40)
            }
            .scrollIndicators(.hidden)
            .scrollDismissesKeyboard(.interactively)
            .background(dot.bg.ignoresSafeArea())
            .safeAreaInset(edge: .top) { topBar }
            .toolbar(.hidden, for: .navigationBar)
            .navigationDestination(for: String.self) { _ in
                LyricsEditorView(id: id, lyrics: $lyrics)
            }
        }
        .onAppear(perform: fill)
        .photosPicker(isPresented: $choosingPhoto, selection: $photo, matching: .images)
        .onChange(of: photo) { _, item in Task { await usePhoto(item) } }
        .confirmationDialog("Restore from the file?", isPresented: $restoring, titleVisibility: .visible) {
            Button("Restore", role: .destructive) {
                SongEdits.shared.restore(id, library: library, account: account)
                dismiss()
            }
        } message: {
            Text("Name, artist and cover go back to what the file says. Album and lyrics are removed.")
        }
        .sheet(item: $sharing) { file in ShareSheet(items: [file.url]).presentationDetents([.medium, .large]) }
    }

    // MARK: Pieces

    private var topBar: some View {
        HStack {
            Button("Cancel") { dismiss() }
                .font(.dot(16, bold: true)).foregroundStyle(dot.text)
                .padding(.horizontal, 16).frame(height: 44).background(DotRaised(radius: 22))
                .buttonStyle(DotPressStyle())
            Spacer()
            Text("Edit song").font(.dot(20, bold: true)).foregroundStyle(dot.text)
            Spacer()
            Button("Save", action: save)
                .font(.dot(16, bold: true)).foregroundStyle(dot.bg)
                .padding(.horizontal, 18).frame(height: 44).background(Capsule().fill(dot.text))
                .buttonStyle(DotPressStyle())
                .disabled(title.trimmingCharacters(in: .whitespaces).isEmpty)
        }
        .padding(.horizontal, 20)
        .padding(.vertical, 8)
        .background(dot.bg)
    }

    private var coverBlock: some View {
        ZStack(alignment: .bottomTrailing) {
            Group {
                if let preview {
                    Image(uiImage: preview).resizable().scaledToFill()
                } else if cover == .keep, song?.hasCover == true {
                    CoverImage(id: id, radius: 0, large: true)
                } else {
                    Rectangle().fill(dot.dn)
                        .overlay(Image(systemName: "music.note").font(.system(size: 44, weight: .semibold)).foregroundStyle(dot.text2))
                }
            }
            .frame(width: 210, height: 210)
            .clipShape(RoundedRectangle(cornerRadius: 26, style: .continuous))
            Menu {
                Button { choosingPhoto = true } label: { Label("Choose from Photos", systemImage: "photo") }
                if OfflineStore.shared.hasOriginalCover(id) {
                    Button {
                        cover = .fromFile
                        preview = UIImage(contentsOfFile: OfflineStore.originalCoverURL(id).path)
                    } label: { Label("Use the cover in the file", systemImage: "music.note") }
                }
                if preview != nil || (cover == .keep && song?.hasCover == true) {
                    Button(role: .destructive) {
                        cover = .none
                        preview = nil
                    } label: { Label("Remove cover", systemImage: "trash") }
                }
            } label: {
                HStack(spacing: 6) {
                    Image(systemName: "camera").font(.system(size: 14, weight: .semibold))
                    Text("Change").font(.dot(15, bold: true))
                }
                .foregroundStyle(dot.bg)
                .padding(.horizontal, 14)
                .frame(height: 44)
                .background(Capsule().fill(dot.text))
            }
            .offset(x: 10, y: 10)
            .accessibilityLabel("Change cover")
        }
        .padding(.bottom, 10)
    }

    private func field(_ label: String, text: Binding<String>, prompt: String, hint: String? = nil) -> some View {
        VStack(alignment: .leading, spacing: 6) {
            Text(label).font(.dot(14)).foregroundStyle(dot.text2).padding(.horizontal, 4)
            TextField(label, text: text, prompt: Text(prompt).foregroundStyle(dot.text2))
                .font(.dot(18))
                .foregroundStyle(dot.text)
                .padding(.horizontal, 14)
                .frame(height: 50)
                .background(DotRecessed(radius: 16))
            if let hint { Text(hint).font(.dot(13)).foregroundStyle(dot.text2).padding(.horizontal, 4) }
        }
    }

    private var lyricsSummary: String {
        guard let lyrics, !lyrics.isEmpty else { return "None yet" }
        if lyrics.timed { return lyrics.lines.count == 1 ? "1 line · timed" : "\(lyrics.lines.count) lines · timed" }
        let count = lyrics.text.split(whereSeparator: \.isNewline).count
        return count == 1 ? "1 line · text" : "\(count) lines · text"
    }

    private var lyricsRow: some View {
        NavigationLink(value: "lyrics") {
            HStack(spacing: 12) {
                Image(systemName: "text.bubble").font(.system(size: 18, weight: .semibold)).foregroundStyle(dot.text)
                    .frame(width: 42, height: 42).background(DotRecessed(radius: 21))
                VStack(alignment: .leading, spacing: 2) {
                    Text("Lyrics").font(.dot(18, bold: true)).foregroundStyle(dot.text)
                    Text(lyricsSummary).font(.dot(14)).foregroundStyle(dot.text2)
                }
                Spacer(minLength: 0)
                Text(lyrics?.isEmpty == false ? "Edit" : "Add").font(.dot(15, bold: true)).foregroundStyle(dot.text)
                    .padding(.horizontal, 14).frame(height: 36).background(DotRecessed(radius: 18))
            }
            .padding(12)
            .background(DotRaised(radius: 20))
        }
        .buttonStyle(DotPressStyle())
    }

    private var shareRow: some View {
        Button {
            sharing = SongEdits.shared.exportFile(id).map { SharedFile(url: $0) }
        } label: {
            HStack(spacing: 12) {
                Image(systemName: "square.and.arrow.up").font(.system(size: 18, weight: .semibold)).foregroundStyle(dot.text)
                    .frame(width: 42, height: 42).background(DotRecessed(radius: 21))
                VStack(alignment: .leading, spacing: 2) {
                    Text("Share these edits").font(.dot(18, bold: true)).foregroundStyle(dot.text)
                    Text("A small file with the cover and lyrics, not the song").font(.dot(14)).foregroundStyle(dot.text2)
                }
                Spacer(minLength: 0)
            }
            .padding(12)
            .background(DotRaised(radius: 20))
        }
        .buttonStyle(DotPressStyle())
    }

    private var footer: some View {
        VStack(spacing: 10) {
            HStack(spacing: 6) {
                Image(systemName: account.isSignedIn ? "checkmark.icloud" : "icloud.slash").font(.system(size: 14, weight: .semibold))
                Text(account.isSignedIn ? "Saved to your account, on every phone" : "Sign in to keep edits on every phone")
                    .font(.dot(14))
            }
            .foregroundStyle(account.isSignedIn ? Color(hex: 0x2F7D4B) : dot.text2)
            Button { restoring = true } label: {
                Text("Restore from the file").font(.dot(14)).underline().foregroundStyle(dot.text2)
            }
        }
        .frame(maxWidth: .infinity)
        .padding(.top, 6)
    }

    // MARK: Actions

    private func fill() {
        guard !loaded, let song else { return }
        loaded = true
        title = song.title
        artist = song.artist == "Unknown artist" ? "" : song.artist
        album = SongEdits.shared.edit(id)?.album ?? ""
        lyrics = SongEdits.shared.edit(id)?.lyrics
    }

    private func save() {
        SongEdits.shared.save(id, title: title, artist: artist, album: album, lyrics: lyrics, cover: cover,
                              library: library, account: account)
        dismiss()
    }

    /// The picked photo, cut to its middle square and kept at 1000 px.
    private func usePhoto(_ item: PhotosPickerItem?) async {
        guard let item, let data = try? await item.loadTransferable(type: Data.self), let image = UIImage(data: data) else { return }
        let side = min(image.size.width, image.size.height)
        let target: CGFloat = min(1000, side)
        let format = UIGraphicsImageRendererFormat()
        format.scale = 1
        let square = UIGraphicsImageRenderer(size: CGSize(width: target, height: target), format: format).image { _ in
            let k = target / side
            let w = image.size.width * k
            let h = image.size.height * k
            image.draw(in: CGRect(x: (target - w) / 2, y: (target - h) / 2, width: w, height: h))
        }
        guard let jpeg = square.jpegData(compressionQuality: 0.85) else { return }
        preview = square
        cover = .picture(jpeg)
        photo = nil
        Log.add(.ui, "edit song: cover picked from Photos (\(jpeg.count / 1024) KB)")
    }
}

/// A file to hand to the share sheet.
struct SharedFile: Identifiable {
    let url: URL
    var id: String { url.absoluteString }
}

/// The system share sheet.
struct ShareSheet: UIViewControllerRepresentable {
    let items: [Any]

    func makeUIViewController(context: Context) -> UIActivityViewController {
        UIActivityViewController(activityItems: items, applicationActivities: nil)
    }

    func updateUIViewController(_ controller: UIActivityViewController, context: Context) {}
}

/// Someone opened a `.zyxsong` file (mock boards 37 and 38): the same song when this phone has it, else the closest
/// ones to pick from. Adds the cover and lyrics; the music is never in the file.
struct SharedEditsSheet: View {
    let shared: SongEdits.Shared
    @Environment(LibraryStore.self) private var library
    @Environment(AccountStore.self) private var account
    @Environment(\.dot) private var dot
    @Environment(\.dismiss) private var dismiss
    @State private var chosen: String?
    @State private var picking = false

    var body: some View {
        let match = SongEdits.shared.match(shared)
        VStack(alignment: .leading, spacing: 14) {
            Text(match == nil || picking ? "Pick the song" : "Add these edits?").font(.dot(22, bold: true)).foregroundStyle(dot.text)
            HStack(spacing: 14) {
                sharedCover.frame(width: 72, height: 72).clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
                VStack(alignment: .leading, spacing: 2) {
                    Text(shared.title).font(.dot(18, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                    Text(contents).font(.dot(13)).foregroundStyle(dot.text2).lineLimit(2)
                }
                Spacer(minLength: 0)
            }
            .padding(12)
            .background(DotRaised(radius: 20))
            if let match, !picking {
                Text("Goes on this song in your Offline music").font(.dot(13)).foregroundStyle(dot.text2)
                songRow(match, on: true)
                Button("Not this one? Choose another song") { picking = true }
                    .font(.dot(14)).underline().foregroundStyle(dot.text2)
            } else {
                Text(match == nil ? "This phone doesn't have \(shared.title) in Offline music. Pick the song these edits are for, or add the song first."
                                  : "Pick the song these edits are for.")
                    .font(.dot(15)).foregroundStyle(dot.text2)
                ScrollView {
                    VStack(spacing: 8) {
                        ForEach(SongEdits.shared.closest(shared).prefix(30)) { song in
                            Button { chosen = song.id } label: { songRow(song, on: chosen == song.id) }
                                .buttonStyle(DotPressStyle())
                        }
                    }
                }
            }
            Spacer(minLength: 0)
            HStack(spacing: 10) {
                Button("Cancel") {
                    SongEdits.shared.incoming = nil
                    dismiss()
                }
                .font(.dot(16, bold: true)).foregroundStyle(dot.text)
                .frame(maxWidth: .infinity).frame(height: 52).background(DotRaised(radius: 26))
                Button("Add cover and lyrics") {
                    let target = picking || match == nil ? chosen : (chosen ?? match?.id)
                    guard let target else { return }
                    SongEdits.shared.apply(shared, to: target, library: library, account: account)
                    dismiss()
                }
                .font(.dot(16, bold: true)).foregroundStyle(dot.bg)
                .frame(maxWidth: .infinity).frame(height: 52).background(Capsule().fill(dot.text))
                .opacity(canAdd(match) ? 1 : 0.4)
                .disabled(!canAdd(match))
            }
            .buttonStyle(DotPressStyle())
        }
        .padding(20)
        .background(dot.bg.ignoresSafeArea())
    }

    private func canAdd(_ match: OfflineStore.Song?) -> Bool {
        (match != nil && !picking) || chosen != nil
    }

    private var contents: String {
        var parts = [shared.artist]
        if shared.cover != nil { parts.append("cover") }
        if let l = shared.lyrics { parts.append(l.timed ? "timed lyrics" : "lyrics") }
        return parts.joined(separator: " · ")
    }

    @ViewBuilder private var sharedCover: some View {
        if let b64 = shared.cover, let data = Data(base64Encoded: b64), let image = UIImage(data: data) {
            Image(uiImage: image).resizable().scaledToFill()
        } else {
            Rectangle().fill(dot.dn).overlay(Image(systemName: "music.note").foregroundStyle(dot.text2))
        }
    }

    private func songRow(_ song: OfflineStore.Song, on: Bool) -> some View {
        HStack(spacing: 12) {
            OfflineCover(song: song).frame(width: 46, height: 46).clipShape(RoundedRectangle(cornerRadius: 10, style: .continuous))
            VStack(alignment: .leading, spacing: 2) {
                Text(song.title).font(.dot(16, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                Text(song.duration.map { Core.clock($0) } ?? song.artist).font(.dot(13)).foregroundStyle(dot.text2).lineLimit(1)
            }
            Spacer(minLength: 0)
            if on {
                Image(systemName: "checkmark.circle.fill").font(.system(size: 24)).foregroundStyle(Color(hex: 0x2F7D4B))
            }
        }
        .padding(8)
        .background(DotRecessed(radius: 16))
    }
}

/// Opens Edit song and a friend's shared edits over the whole app, and takes the account's edits once at launch.
struct SongEditHost: View {
    @Environment(AppModel.self) private var model
    @Environment(AccountStore.self) private var account
    @Environment(LibraryStore.self) private var library

    private struct Target: Identifiable { let id: String }

    var body: some View {
        let edits = SongEdits.shared
        Color.clear
            .fullScreenCover(item: Binding(get: { edits.editing.map { Target(id: $0) } }, set: { edits.editing = $0?.id })) { target in
                EditSongView(id: target.id).zyx(model)
            }
            .sheet(item: Binding(get: { edits.incoming }, set: { edits.incoming = $0 })) { shared in
                SharedEditsSheet(shared: shared).zyx(model).presentationDetents([.large])
            }
            .task { await edits.pull(account: account, library: library) }
    }
}
