import SwiftUI
import ZYXCore

/// Lyrics for the song playing. Timed lyrics follow the song; tap a line to jump there.
struct LyricsSheet: View {
    @Environment(PlayerEngine.self) private var engine
    @Environment(LibraryStore.self) private var store
    @Environment(\.dot) private var dot
    @State private var lyrics: Lyrics?
    @State private var loaded = false

    var body: some View {
        let id = engine.current ?? ""
        ScrollViewReader { proxy in
            ScrollView {
                VStack(alignment: .leading, spacing: 14) {
                    Text(store.song(id).title ?? "Lyrics")
                        .font(.dot(22, bold: true))
                        .foregroundStyle(dot.text2)
                        .padding(.top, 24)
                    if let lyrics {
                        let current = lyrics.currentIndex(at: engine.position)
                        ForEach(Array(lyrics.lines.enumerated()), id: \.offset) { index, line in
                            Text(line.text.isEmpty ? " " : line.text)
                                .font(.dot(26, bold: true))
                                .foregroundStyle(lyrics.isSynced && index != current ? dot.text2.opacity(0.55) : dot.text)
                                .frame(maxWidth: .infinity, alignment: .leading)
                                .contentShape(Rectangle())
                                .onTapGesture { if let t = line.time { engine.seek(to: t) } }
                                .id(index)
                        }
                        Text("Lyrics: \(lyrics.source)").font(.dot(14)).foregroundStyle(dot.text2).padding(.top, 12)
                    } else if loaded {
                        Text("No lyrics found for this song.").font(.dot(18)).foregroundStyle(dot.text2)
                    } else {
                        ProgressView().frame(maxWidth: .infinity).padding(.top, 40)
                    }
                }
                .padding(.horizontal, 24)
                .padding(.bottom, 60)
            }
            .onChange(of: lyrics?.currentIndex(at: engine.position)) { _, index in
                guard let index else { return }
                withAnimation(.easeOut(duration: 0.3)) { proxy.scrollTo(index, anchor: .center) }
            }
        }
        .background(dot.bg.ignoresSafeArea())
        .task(id: id) {
            lyrics = nil
            loaded = false
            let song = store.song(id)
            // Wait for the real length of what is playing (up to 4 s): LRCLIB picks its version by length.
            var waited = 0
            while engine.duration <= 0, waited < 40, !Task.isCancelled {
                try? await Task.sleep(for: .milliseconds(100))
                waited += 1
            }
            lyrics = await LyricsService.find(id: id, title: song.title, artist: song.artist, duration: engine.duration)
            loaded = true
        }
    }
}

/// Account section of Library: sign in with the main app's account, restore its library backup.
struct AccountSection: View {
    @Environment(AccountStore.self) private var account
    @Environment(\.dot) private var dot
    @State private var showSignIn = false
    @Environment(AppModel.self) private var model

    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            DotSectionTitle(text: "Account")
            if let session = account.session {
                Text(session.username.map { "@\($0)" } ?? session.email)
                    .font(.dot(18, bold: true)).foregroundStyle(dot.text)
                Text("Restore adds your playlists, liked songs and plays from the main ZYX app. It never changes the main app's backup.")
                    .font(.dot(14)).foregroundStyle(dot.text2)
                HStack(spacing: 12) {
                    DotPillButton(title: account.busy ? "Restoring…" : "Restore library", symbol: "arrow.down.circle") {
                        Task { await account.restore() }
                    }
                    .disabled(account.busy)
                    DotPillButton(title: "Sign out") { account.signOut() }
                }
            } else {
                Text("Sign in with your ZYX account to bring your library here. New accounts are made in the main app.")
                    .font(.dot(14)).foregroundStyle(dot.text2)
                DotPillButton(title: "Sign in", symbol: "person.crop.circle") { showSignIn = true }
            }
            if let message = account.message {
                Text(message).font(.dot(14)).foregroundStyle(dot.text)
            }
        }
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(DotRaised(radius: 20))
        .sheet(isPresented: $showSignIn) {
            SignInSheet().zyx(model).presentationDetents([.medium])
        }
    }
}

struct SignInSheet: View {
    @Environment(AccountStore.self) private var account
    @Environment(\.dot) private var dot
    @Environment(\.dismiss) private var dismiss
    @State private var identifier = ""
    @State private var password = ""

    var body: some View {
        VStack(alignment: .leading, spacing: 14) {
            Text("Sign in").font(.dot(28, bold: true)).foregroundStyle(dot.text)
            TextField("Username or email", text: $identifier)
                .font(.dot(18))
                .textContentType(.username)
                .textInputAutocapitalization(.never)
                .autocorrectionDisabled()
                .padding(.horizontal, 14)
                .frame(height: 50)
                .background(DotRecessed(radius: 14))
            SecureField("Password", text: $password)
                .font(.dot(18))
                .textContentType(.password)
                .padding(.horizontal, 14)
                .frame(height: 50)
                .background(DotRecessed(radius: 14))
                .onSubmit(signIn)
            if let message = account.message {
                Text(message).font(.dot(15)).foregroundStyle(dot.red)
            }
            DotPillButton(title: account.busy ? "Signing in…" : "Sign in", symbol: "arrow.right") { signIn() }
                .disabled(account.busy || identifier.isEmpty || password.isEmpty)
            Spacer(minLength: 0)
        }
        .foregroundStyle(dot.text)
        .padding(24)
        .background(dot.bg.ignoresSafeArea())
    }

    private func signIn() {
        Task {
            await account.signIn(identifier: identifier, password: password)
            if account.isSignedIn { dismiss() }
        }
    }
}
