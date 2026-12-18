import SwiftUI

/// Home › Song before any music (mock board H-A v2, 18/12, Tyson): a link to today's chart on New, the Offline
/// music card with Import music from Files, and How it works in four steps, each with a small drawing of the real
/// button so it is easy to find.
struct HomeWelcome: View {
    /// Opens New (today's chart).
    let openNew: () -> Void
    @Environment(UIState.self) private var ui
    @Environment(\.dot) private var dot
    @AppStorage("about.country") private var country = ""
    @AppStorage("library.offline") private var offline = false

    var body: some View {
        VStack(alignment: .leading, spacing: 14) {
            chartLink
            importCard
            steps
        }
    }

    private var chartLink: some View {
        Button(action: openNew) {
            HStack(spacing: 12) {
                Image(systemName: "chart.line.uptrend.xyaxis").font(.system(size: 15, weight: .semibold)).foregroundStyle(dot.text)
                    .frame(width: 40, height: 40).background(DotRaised(radius: 20))
                VStack(alignment: .leading, spacing: 2) {
                    Text("See what's on top today").font(.dot(16, bold: true)).foregroundStyle(dot.text)
                    Text("New › today's chart in \(NewSource.countryName(NewSource.region(country)))")
                        .font(.dot(13)).foregroundStyle(dot.text2).lineLimit(1)
                }
                Spacer(minLength: 0)
                Image(systemName: "chevron.right").font(.system(size: 14, weight: .bold)).foregroundStyle(dot.text)
            }
            .padding(.horizontal, 12)
            .padding(.vertical, 10)
            .background(DotRecessed(radius: 20))
            .contentShape(Rectangle())
        }
        .buttonStyle(DotPressStyle())
    }

    private var importCard: some View {
        VStack(alignment: .leading, spacing: 12) {
            Image(systemName: "folder")
                .font(.system(size: 28, weight: .semibold))
                .overlay(Image(systemName: "music.note").font(.system(size: 11, weight: .bold)).offset(y: 2))
                .foregroundStyle(.white)
                .frame(width: 60, height: 60)
                .background(RoundedRectangle(cornerRadius: 20, style: .continuous).fill(Color(white: 0.14)))
            Text("Your music, on this iPhone").font(.dot(26, bold: true)).foregroundStyle(.white)
            Text("Songs you keep as files play here without internet, with your own covers and lyrics.")
                .font(.dot(15)).foregroundStyle(.white.opacity(0.7))
            Button(action: startImport) {
                HStack(spacing: 8) {
                    Image(systemName: "folder.badge.plus").font(.system(size: 16, weight: .semibold))
                    Text("Import music from Files").font(.dot(17, bold: true))
                }
                .foregroundStyle(Color(white: 0.06))
                .frame(maxWidth: .infinity).frame(height: 52)
                .background(Capsule().fill(Color(white: 0.98)))
            }
            .buttonStyle(DotPressStyle())
        }
        .padding(.horizontal, 18)
        .padding(.vertical, 20)
        .background(RoundedRectangle(cornerRadius: 28, style: .continuous).fill(Color(white: 0.055)))
    }

    private var steps: some View {
        VStack(alignment: .leading, spacing: 18) {
            Text("How it works").font(.dot(19, bold: true)).foregroundStyle(dot.text)
            step(1, "Keep your songs as audio files", "Save them in the Files app on this iPhone.") { formats }
            step(2, "Open Library", "Your music shows here, with its playlists.") { dockPicture }
            step(3, "Add your songs", "Tap + and choose the files. Pick as many as you like.") { addPicture }
            step(4, "Group your songs", "Hold a song and drag it onto a playlist. Drop it on another song to start a new playlist.") { dragPicture }
        }
        .padding(16)
        .background(DotRaised(radius: 24))
    }

    private func step<P: View>(_ n: Int, _ title: String, _ sub: String, @ViewBuilder picture: () -> P) -> some View {
        HStack(alignment: .top, spacing: 12) {
            Text("\(n)").font(.dot(14, bold: true)).foregroundStyle(dot.bg)
                .frame(width: 30, height: 30).background(Circle().fill(dot.text))
            VStack(alignment: .leading, spacing: 3) {
                Text(title).font(.dot(17, bold: true)).foregroundStyle(dot.text)
                Text(sub).font(.dot(14)).foregroundStyle(dot.text2).fixedSize(horizontal: false, vertical: true)
                picture().padding(.top, 6)
            }
        }
        .accessibilityElement(children: .combine)
    }

    // MARK: Small drawings of the real buttons

    private var formats: some View {
        let kinds = ["MP3", "M4A", "AAC", "WAV", "FLAC", "AIFF", "ALAC"]
        return LazyVGrid(columns: [GridItem(.adaptive(minimum: 52), spacing: 4)], alignment: .leading, spacing: 4) {
            ForEach(kinds, id: \.self) { kind in
                Text(kind).font(.dot(12, bold: true)).foregroundStyle(dot.text)
                    .padding(.horizontal, 8).padding(.vertical, 3)
                    .background(DotRecessed(radius: 8))
            }
        }
    }

    private func well<C: View>(@ViewBuilder _ content: () -> C) -> some View {
        content()
            .padding(8)
            .background(DotRecessed(radius: 14))
    }

    private var dockPicture: some View {
        well {
            HStack(spacing: 2) {
                tab("house.fill", "Home", on: false)
                tab("square.stack.fill", "Library", on: true)
                tab("dot.radiowaves.left.and.right", "Live", on: false)
            }
            .padding(3)
            .background(DotRaised(radius: 20))
        }
    }

    private func tab(_ symbol: String, _ label: String, on: Bool) -> some View {
        VStack(spacing: 1) {
            Image(systemName: symbol).font(.system(size: 12, weight: .semibold))
            Text(label).font(.dot(9, bold: on))
        }
        .foregroundStyle(on ? dot.text : dot.text2)
        .frame(width: 56, height: 34)
        .background { if on { DotRecessed(radius: 17) } }
    }

    private var addPicture: some View {
        well {
            HStack(spacing: 8) {
                Image(systemName: "plus").font(.system(size: 13, weight: .bold)).foregroundStyle(dot.text)
                    .frame(width: 30, height: 30).background(DotRaised(radius: 15))
                Image(systemName: "arrow.right").font(.system(size: 11, weight: .bold)).foregroundStyle(dot.text2)
                HStack(spacing: 5) {
                    Image(systemName: "doc.badge.plus").font(.system(size: 12, weight: .semibold))
                    Text("Import music from Files").font(.dot(12, bold: true))
                }
                .foregroundStyle(dot.text)
                .padding(.horizontal, 10).frame(height: 30)
                .background(DotRaised(radius: 15))
            }
        }
    }

    /// A song lifted over a playlist, as on the Offline music page.
    private var dragPicture: some View {
        ZStack(alignment: .topLeading) {
            card(title: "Playlist", sub: "0 songs", art: AnyView(Image(systemName: "music.note.list")
                .font(.system(size: 20, weight: .semibold)).foregroundStyle(dot.text2)
                .frame(maxWidth: .infinity, maxHeight: .infinity).background(dot.dn)))
                .overlay(RoundedRectangle(cornerRadius: 12, style: .continuous).stroke(dot.text, lineWidth: 2.5))
            card(title: "Track 1", sub: "Artist", art: AnyView(swatch))
                .opacity(0.35)
                .offset(x: 140)
            card(title: "Track 1", sub: "Artist", art: AnyView(swatch))
                .shadow(color: .black.opacity(0.22), radius: 10, y: 8)
                .rotationEffect(.degrees(-3))
                .offset(x: 70, y: -6)
            Image(systemName: "hand.point.up.left.fill").font(.system(size: 20)).foregroundStyle(dot.text)
                .offset(x: 128, y: 56)
            Text("Drop into Playlist").font(.dot(11, bold: true)).foregroundStyle(dot.bg)
                .padding(.horizontal, 12).frame(height: 24).background(Capsule().fill(dot.text))
                .frame(maxWidth: .infinity)
                .offset(y: 114)
        }
        .frame(width: 236, height: 140, alignment: .topLeading)
        .padding(10)
        .background(DotRecessed(radius: 14))
        .accessibilityHidden(true)
    }

    private var swatch: some View {
        Color(red: 0.89, green: 0.83, blue: 0.77)
            .overlay(Image(systemName: "music.note").font(.system(size: 22, weight: .semibold)).foregroundStyle(.black.opacity(0.35)))
    }

    private func card(title: String, sub: String, art: AnyView) -> some View {
        VStack(alignment: .leading, spacing: 2) {
            art.frame(width: 86, height: 70).clipShape(RoundedRectangle(cornerRadius: 9, style: .continuous))
            Text(title).font(.dot(11, bold: true)).foregroundStyle(dot.text).padding(.top, 2)
            Text(sub).font(.dot(9)).foregroundStyle(dot.text2)
        }
        .padding(5)
        .frame(width: 96, alignment: .leading)
        .background(RoundedRectangle(cornerRadius: 12, style: .continuous).fill(dot.up))
    }

    // MARK: Actions

    /// Library, with Offline music on, and the Files picker straight away.
    private func startImport() {
        offline = true
        OfflineStore.shared.askImport = true
        ui.tab = .library
        Log.add(.ui, "home: Import music from Files (no music yet)")
    }
}
