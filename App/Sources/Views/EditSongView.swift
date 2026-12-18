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
    @State private var postNote: String?
    @State private var posting = false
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
                    postRow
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

    /// Post these edits on ZYX (mock FeedGet): friends with the song tap Get lyrics & cover.
    private var postRow: some View {
        Button {
            guard account.isSignedIn else { postNote = "Sign in to post on ZYX"; return }
            guard let card = OfflineShare.editsCard(id) else { postNote = "Save your edits first"; return }
            posting = true
            Task {
                let ok = await OfflineShare.post(card, text: "", account: account)
                posting = false
                postNote = ok ? "Posted on ZYX" : "Couldn't post. Try again."
            }
        } label: {
            HStack(spacing: 12) {
                Image(systemName: "text.bubble").font(.system(size: 18, weight: .semibold)).foregroundStyle(dot.text)
                    .frame(width: 42, height: 42).background(DotRecessed(radius: 21))
                VStack(alignment: .leading, spacing: 2) {
                    Text("Post these edits on ZYX").font(.dot(18, bold: true)).foregroundStyle(dot.text)
                    Text(postNote ?? "Friends with this song get your cover and lyrics").font(.dot(14)).foregroundStyle(dot.text2)
                }
                Spacer(minLength: 0)
                if posting { ProgressView() }
            }
            .padding(12)
            .background(DotRaised(radius: 20))
        }
        .buttonStyle(DotPressStyle())
        .disabled(posting)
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
    @State private var step = Step.start
    @State private var query = ""
    @State private var take = SongEdits.Take()

    /// Mock boards FeedGet, FeedGetPick, FeedGetApply (18/12, Tyson): the likeliest song first, any other song
    /// through a search, then what to take and a warning when the two songs differ in length.
    private enum Step: Equatable {
        case start
        case pick
        case confirm(String)
    }

    var body: some View {
        VStack(alignment: .leading, spacing: 14) {
            switch step {
            case .start: start
            case .pick: pick
            case .confirm(let id): confirm(id)
            }
        }
        .padding(20)
        .frame(maxHeight: .infinity, alignment: .top)
        .background(dot.bg.ignoresSafeArea())
        .animation(.easeOut(duration: 0.2), value: step)
        .onAppear { if SongEdits.shared.likely(shared) == nil { step = .pick } }
    }

    // MARK: Start: the likeliest song

    @ViewBuilder private var start: some View {
        Text("Use these edits").font(.dot(22, bold: true)).foregroundStyle(dot.text)
        sharedCard
        if let likely = SongEdits.shared.likely(shared) {
            Text("Looks like this on your iPhone").font(.dot(13, bold: true)).foregroundStyle(dot.text2)
            songRow(likely.song, tag: likely.sameFile ? "Same file" : "Same name")
                .padding(6)
                .background(DotRaised(radius: 22))
            Button { open(likely.song.id) } label: {
                Text("Use for \(likely.song.title)").font(.dot(16, bold: true)).foregroundStyle(dot.bg).lineLimit(1)
                    .padding(.horizontal, 16)
                    .frame(maxWidth: .infinity).frame(height: 52).background(Capsule().fill(dot.text))
            }
            .buttonStyle(DotPressStyle())
        }
        Button { step = .pick } label: {
            HStack(spacing: 8) {
                Image(systemName: "magnifyingglass")
                Text("Use for another song…")
            }
            .font(.dot(16, bold: true)).foregroundStyle(dot.text)
            .frame(maxWidth: .infinity).frame(height: 52).background(DotRaised(radius: 26))
        }
        .buttonStyle(DotPressStyle())
        Button("Not now") { close() }
            .font(.dot(15, bold: true)).foregroundStyle(dot.text)
            .frame(maxWidth: .infinity, minHeight: 44)
    }

    // MARK: Pick: every song, likeliest first, with search

    @ViewBuilder private var pick: some View {
        HStack {
            Button(SongEdits.shared.likely(shared) == nil ? "Cancel" : "Back") {
                if SongEdits.shared.likely(shared) == nil { close() } else { step = .start }
            }
            .font(.dot(16, bold: true)).foregroundStyle(dot.text).frame(minHeight: 44)
            Spacer()
            Text("Use for…").font(.dot(18, bold: true)).foregroundStyle(dot.text)
            Spacer()
            Color.clear.frame(width: 50, height: 1)
        }
        if SongEdits.shared.likely(shared) == nil {
            Text("Nothing on this iPhone looks like \(shared.title). Pick the song these edits are for.")
                .font(.dot(14)).foregroundStyle(dot.text2)
        }
        HStack(spacing: 10) {
            Image(systemName: "magnifyingglass").foregroundStyle(dot.text)
            TextField("Search your songs", text: $query).font(.dot(16)).foregroundStyle(dot.text)
                .textInputAutocapitalization(.never).autocorrectionDisabled()
        }
        .padding(.horizontal, 14).frame(height: 46).background(DotRecessed(radius: 23))
        Text("Best match first · theirs is \(shared.duration.map { Core.clock($0) } ?? "–")")
            .font(.dot(12, bold: true)).foregroundStyle(dot.text2).padding(.horizontal, 4)
        ScrollView {
            LazyVStack(spacing: 2) {
                ForEach(candidates) { song in
                    Button { open(song.id) } label: { songRow(song, tag: tag(for: song)) }
                        .buttonStyle(DotPressStyle())
                }
            }
            .padding(6)
            .background(DotRaised(radius: 22))
        }
        .scrollIndicators(.hidden)
    }

    private var candidates: [OfflineStore.Song] {
        let all = SongEdits.shared.closest(shared)
        let text = query.trimmingCharacters(in: .whitespaces)
        guard !text.isEmpty else { return all }
        return all.filter { $0.title.localizedStandardContains(text) || $0.artist.localizedStandardContains(text) }
    }

    private func tag(for song: OfflineStore.Song) -> String? {
        if song.key == shared.key { return "Same file" }
        if SongEdits.plainName(song.title) == SongEdits.plainName(shared.title) { return "Same name" }
        return nil
    }

    // MARK: Confirm: what to take

    @ViewBuilder private func confirm(_ id: String) -> some View {
        if let song = OfflineStore.shared.song(id) {
            let gap = (song.duration ?? 0) - (shared.duration ?? 0)
            let timed = shared.lyrics?.timed == true && !(shared.lyrics?.lines.isEmpty ?? true)
            Text("Apply these edits to \u{201C}\(song.title)\u{201D}?").font(.dot(21, bold: true)).foregroundStyle(dot.text)
            HStack(spacing: 10) {
                side(theirs: true, song: nil)
                Image(systemName: "arrow.right").font(.system(size: 14, weight: .bold)).foregroundStyle(dot.text2)
                side(theirs: false, song: song)
            }
            VStack(spacing: 0) {
                if let lyrics = shared.lyrics {
                    check("Lyrics", lyrics.timed ? "Timed, \(lyrics.lines.count) lines" : "Text", on: $take.lyrics)
                }
                if timed, take.lyrics {
                    check("Lyrics as text only", "The lines don't follow the song", on: $take.asText)
                }
                if shared.cover != nil { check("Cover", song.hasCover ? "Replaces yours" : "Your song has none", on: $take.cover) }
                check("Name and artist", "Becomes \u{201C}\(shared.title) · \(shared.artist)\u{201D}", on: $take.names)
            }
            .padding(.horizontal, 10).padding(.vertical, 4)
            .background(DotRaised(radius: 20))
            if timed, take.lyrics, !take.asText, abs(gap) >= 1 { lengthNote(gap) }
            Button { applyTo(id) } label: {
                Text("Apply").font(.dot(16, bold: true)).foregroundStyle(dot.bg)
                    .frame(maxWidth: .infinity).frame(height: 52).background(Capsule().fill(dot.text))
            }
            .buttonStyle(DotPressStyle())
            .disabled(!take.lyrics && !take.cover && !take.names)
            .opacity(!take.lyrics && !take.cover && !take.names ? 0.4 : 1)
            Button("Cancel") { step = SongEdits.shared.likely(shared) == nil ? .pick : .start }
                .font(.dot(15, bold: true)).foregroundStyle(dot.text)
                .frame(maxWidth: .infinity, minHeight: 44)
        }
    }

    private func lengthNote(_ gap: Double) -> some View {
        let seconds = Int(abs(gap).rounded())
        let way = gap < 0 ? "shorter" : "longer"
        let far = abs(gap) > 10
        return Text(far
                    ? "Your song is \(seconds) seconds \(way). The timed lines won't line up; turn on Lyrics as text only, or nudge them in Edit song › Lyrics after."
                    : "Your song is \(seconds) second\(seconds == 1 ? "" : "s") \(way). The lines may come a little early or late. You can nudge them all at once in Edit song › Lyrics.")
            .font(.dot(13)).foregroundStyle(Color(hex: 0x3A2A10))
            .padding(12)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(RoundedRectangle(cornerRadius: 16, style: .continuous).fill(Color(hex: 0xF6E7D2)))
    }

    private func side(theirs: Bool, song: OfflineStore.Song?) -> some View {
        HStack(spacing: 8) {
            Group {
                if theirs { sharedCover } else if let song { OfflineCover(song: song) }
            }
            .frame(width: 36, height: 36).clipShape(RoundedRectangle(cornerRadius: 8, style: .continuous))
            VStack(alignment: .leading, spacing: 0) {
                Text(theirs ? "Theirs" : "Yours").font(.dot(12, bold: true)).foregroundStyle(dot.text)
                Text((theirs ? shared.duration : song?.duration).map { Core.clock($0) } ?? "–").font(.dot(11)).foregroundStyle(dot.text2)
            }
            Spacer(minLength: 0)
        }
        .padding(8)
        .frame(maxWidth: .infinity)
        .background { if theirs { DotRecessed(radius: 16) } else { DotRaised(radius: 16) } }
    }

    private func check(_ title: String, _ sub: String, on: Binding<Bool>) -> some View {
        Button { on.wrappedValue.toggle() } label: {
            HStack(spacing: 12) {
                Image(systemName: on.wrappedValue ? "checkmark.square.fill" : "square")
                    .font(.system(size: 22)).foregroundStyle(on.wrappedValue ? dot.text : dot.text2)
                VStack(alignment: .leading, spacing: 1) {
                    Text(title).font(.dot(15, bold: true)).foregroundStyle(dot.text)
                    Text(sub).font(.dot(12)).foregroundStyle(dot.text2).lineLimit(2)
                }
                Spacer(minLength: 0)
            }
            .padding(.vertical, 8)
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .accessibilityAddTraits(on.wrappedValue ? .isSelected : [])
    }

    // MARK: Pieces

    private var sharedCard: some View {
        HStack(spacing: 12) {
            sharedCover.frame(width: 56, height: 56).clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))
            VStack(alignment: .leading, spacing: 2) {
                Text(shared.title).font(.dot(16, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                Text(contents).font(.dot(12)).foregroundStyle(dot.text2).lineLimit(2)
            }
            Spacer(minLength: 0)
        }
        .padding(10)
        .background(DotRecessed(radius: 20))
    }

    private var contents: String {
        var parts = [shared.artist]
        if let d = shared.duration { parts.append(Core.clock(d)) }
        if let l = shared.lyrics { parts.append(l.timed ? "timed lyrics" : "lyrics") }
        if shared.cover != nil { parts.append("cover") }
        return parts.joined(separator: " · ")
    }

    @ViewBuilder private var sharedCover: some View {
        if let b64 = shared.cover, let data = Data(base64Encoded: b64), let image = UIImage(data: data) {
            Image(uiImage: image).resizable().scaledToFill()
        } else {
            Rectangle().fill(dot.dn).overlay(Image(systemName: "music.note").foregroundStyle(dot.text2))
        }
    }

    private func songRow(_ song: OfflineStore.Song, tag: String?) -> some View {
        HStack(spacing: 12) {
            OfflineCover(song: song).frame(width: 46, height: 46).clipShape(RoundedRectangle(cornerRadius: 10, style: .continuous))
            VStack(alignment: .leading, spacing: 2) {
                HStack(spacing: 6) {
                    Text(song.title).font(.dot(15, bold: true)).foregroundStyle(dot.text).lineLimit(1)
                    if let tag {
                        Text(tag).font(.dot(10, bold: true)).foregroundStyle(dot.bg)
                            .padding(.horizontal, 7).padding(.vertical, 2).background(Capsule().fill(dot.text))
                    }
                }
                Text("\(song.artist) · \(song.duration.map { Core.clock($0) } ?? "–")").font(.dot(12)).foregroundStyle(dot.text2).lineLimit(1)
            }
            Spacer(minLength: 0)
        }
        .padding(8)
        .contentShape(Rectangle())
    }

    // MARK: Actions

    private func open(_ id: String) {
        guard let song = OfflineStore.shared.song(id) else { return }
        var fresh = SongEdits.Take()
        fresh.lyrics = shared.lyrics != nil
        fresh.cover = shared.cover != nil
        // far apart in length: timed lines would not fit, so text is offered first
        fresh.asText = abs((song.duration ?? 0) - (shared.duration ?? 0)) > 10
        take = fresh
        step = .confirm(id)
    }

    private func applyTo(_ id: String) {
        SongEdits.shared.apply(shared, to: id, take: take, library: library, account: account)
        dismiss()
    }

    private func close() {
        SongEdits.shared.incoming = nil
        dismiss()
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
