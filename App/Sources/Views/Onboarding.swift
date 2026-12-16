import SwiftUI
import ZYXCore

/// First run, as in the main app's flow (no Alex here): Welcome → Language → Account → Country → Age group → Occupation.
/// Welcome and Language stay in English. Language and country are required; age and occupation can be skipped.
/// The answers go to the account (set_about) when signed in, and are kept on the phone either way.
struct OnboardingFlow: View {
    let onDone: () -> Void
    @Environment(AccountStore.self) private var account
    @Environment(\.dot) private var dot
    @State private var step = 0
    @AppStorage("about.language") private var language = ""
    @AppStorage("about.country") private var country = ""
    @AppStorage("about.age") private var age = ""
    @AppStorage("about.job") private var job = ""

    var body: some View {
        ZStack {
            ThemeBackground().ignoresSafeArea()
            switch step {
            case 0: welcome
            case 1: choice(title: "Pick your language", options: [("en", "English"), ("vi", "Tiếng Việt")], value: $language, required: true)
            case 2: AccountStep { step += 1 }
            case 3: CountryStep(country: $country, onBack: { step -= 1 }) { step += 1 }
            case 4: choice(title: "How old are you?", options: [("u18", "Under 18"), ("18_24", "18–24"), ("25_34", "25–34"), ("35p", "35+")], value: $age, required: false)
            default: choice(title: "What do you do?", options: [("student", "Student"), ("working", "Working"), ("between", "Between jobs"), ("na", "Prefer not to say")], value: $job, required: false, last: true)
            }
        }
        .animation(.easeOut(duration: 0.25), value: step)
    }

    private var welcome: some View {
        VStack(spacing: 0) {
            Spacer()
            VStack(alignment: .leading, spacing: 10) {
                HStack(alignment: .top, spacing: 6) {
                    Text("ZYX").font(.dot(64, bold: true)).foregroundStyle(dot.text)
                        .padding(.horizontal, 14)
                        .background(DotRaised(radius: 16))
                    Circle().fill(dot.red).frame(width: 12, height: 12)
                }
                Text("YOUR MUSIC").font(.dot(44, bold: true)).foregroundStyle(dot.text)
                Text("YOUR WAY").font(.dot(44, bold: true)).foregroundStyle(dot.text2)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            Spacer()
            bigButton("Get started") { step = 1 }
        }
        .padding(28)
        .transition(.opacity)
    }

    private func choice(title: String, options: [(String, String)], value: Binding<String>, required: Bool, last: Bool = false) -> some View {
        VStack(alignment: .leading, spacing: 14) {
            topBar(skip: required ? nil : { value.wrappedValue = ""; advance(last) })
            Text(title).font(.dot(34, bold: true)).foregroundStyle(dot.text).padding(.bottom, 8)
            ForEach(options.indices, id: \.self) { index in
                let option = options[index]
                Button { value.wrappedValue = option.0 } label: {
                    HStack {
                        Text(option.1).font(.dot(20, bold: true)).foregroundStyle(dot.text)
                        Spacer()
                        if value.wrappedValue == option.0 { Circle().fill(dot.red).frame(width: 9, height: 9) }
                    }
                    .padding(.horizontal, 18)
                    .frame(height: 60)
                    .background { value.wrappedValue == option.0 ? AnyView(DotRecessed(radius: 18)) : AnyView(DotRaised(radius: 18)) }
                }
                .buttonStyle(DotPressStyle())
            }
            Spacer()
            bigButton(last ? "Start listening" : "Continue") { advance(last) }
                .disabled(required && value.wrappedValue.isEmpty)
                .opacity(required && value.wrappedValue.isEmpty ? 0.4 : 1)
        }
        .padding(24)
        .transition(.opacity)
    }

    private func topBar(skip: (() -> Void)?) -> some View {
        HStack {
            DotRoundButton(symbol: "chevron.left", label: "Back") { step -= 1 }
            Spacer()
            HStack(spacing: 5) {
                ForEach(1...5, id: \.self) { i in
                    Capsule().fill(i <= step ? dot.text : dot.dn).frame(width: 18, height: 4)
                }
            }
            Spacer()
            if let skip {
                Button("Skip", action: skip).font(.dot(16, bold: true)).foregroundStyle(dot.text2).frame(width: 44, height: 44)
            } else {
                Color.clear.frame(width: 44, height: 44)
            }
        }
    }

    private func advance(_ last: Bool) {
        guard last else { step += 1; return }
        Task {
            await account.saveAbout(country: country, age: age.isEmpty ? nil : age, job: job.isEmpty ? nil : job, language: language)
        }
        onDone()
    }

    private func bigButton(_ title: String, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Text(title)
                .font(.dot(22, bold: true))
                .foregroundStyle(dot.bg)
                .frame(maxWidth: .infinity, minHeight: 60)
                .background(dot.text, in: RoundedRectangle(cornerRadius: 20, style: .continuous))
        }
        .buttonStyle(DotPressStyle())
    }
}

/// Sign in, make an account, or go on as a guest.
private struct AccountStep: View {
    let onNext: () -> Void
    @Environment(AccountStore.self) private var account
    @Environment(\.dot) private var dot
    @State private var mode = 0     // 0 sign in, 1 sign up, 2 code
    @State private var username = ""
    @State private var email = ""
    @State private var password = ""
    @State private var code = ""
    @State private var problem: String?

    var body: some View {
        VStack(alignment: .leading, spacing: 14) {
            Text(mode == 2 ? "Check your mail" : mode == 1 ? "Make an account" : "Sign in")
                .font(.dot(34, bold: true)).foregroundStyle(dot.text)
            if account.isSignedIn {
                Text("Signed in as \(account.session?.username.map { "@\($0)" } ?? account.session?.email ?? "")")
                    .font(.dot(18)).foregroundStyle(dot.text)
            } else if mode == 2 {
                Text("We sent a 6-digit code to \(email).").font(.dot(16)).foregroundStyle(dot.text2)
                field("Code", text: $code).keyboardType(.numberPad)
            } else {
                if mode == 1 { field("Username", text: $username) }
                field(mode == 1 ? "Email" : "Username or email", text: mode == 1 ? $email : $username)
                SecureField("Password", text: $password)
                    .font(.dot(18)).padding(.horizontal, 14).frame(height: 52).background(DotRecessed(radius: 14))
                Button(mode == 1 ? "I already have an account" : "Make a new account") { mode = mode == 1 ? 0 : 1; problem = nil }
                    .font(.dot(16, bold: true)).foregroundStyle(dot.text2)
            }
            if let problem = problem ?? account.message, !account.isSignedIn {
                Text(problem).font(.dot(15)).foregroundStyle(dot.red)
            }
            Spacer()
            if account.isSignedIn {
                primary("Continue", action: onNext)
            } else {
                primary(account.busy ? "Please wait…" : (mode == 2 ? "Confirm" : mode == 1 ? "Sign up" : "Sign in")) { submit() }
                    .disabled(account.busy)
                Button("Continue as guest", action: onNext)
                    .font(.dot(17, bold: true)).foregroundStyle(dot.text2).frame(maxWidth: .infinity, minHeight: 44)
            }
        }
        .padding(24)
    }

    private func field(_ title: String, text: Binding<String>) -> some View {
        TextField(title, text: text)
            .font(.dot(18))
            .textInputAutocapitalization(.never)
            .autocorrectionDisabled()
            .padding(.horizontal, 14)
            .frame(height: 52)
            .background(DotRecessed(radius: 14))
    }

    private func primary(_ title: String, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Text(title).font(.dot(22, bold: true)).foregroundStyle(dot.bg)
                .frame(maxWidth: .infinity, minHeight: 60)
                .background(dot.text, in: RoundedRectangle(cornerRadius: 20, style: .continuous))
        }
        .buttonStyle(DotPressStyle())
    }

    private func submit() {
        problem = nil
        Task {
            switch mode {
            case 0:
                await account.signIn(identifier: username, password: password)
                if account.isSignedIn { onNext() }
            case 1:
                switch await account.signUp(username: username, email: email, password: password) {
                case .done: onNext()
                case .needsCode(let mail): email = mail; mode = 2
                case .failed(let text): problem = text
                }
            default:
                if let error = await account.confirm(email: email, code: code, username: username) { problem = error } else { onNext() }
            }
        }
    }
}

/// Country, searchable, from every region iOS knows; starts on the phone's region.
private struct CountryStep: View {
    @Binding var country: String
    let onBack: () -> Void
    let onNext: () -> Void
    @Environment(\.dot) private var dot
    @State private var query = ""

    private struct Region: Identifiable {
        let code: String
        let name: String
        var id: String { code }
    }

    private var regions: [Region] {
        Locale.Region.isoRegions
            .filter { $0.identifier.count == 2 && $0.identifier.allSatisfy(\.isLetter) }
            .compactMap { r in Locale.current.localizedString(forRegionCode: r.identifier).map { Region(code: r.identifier, name: $0) } }
            .sorted { $0.name < $1.name }
    }

    var body: some View {
        VStack(alignment: .leading, spacing: 14) {
            HStack {
                DotRoundButton(symbol: "chevron.left", label: "Back", action: onBack)
                Spacer()
            }
            Text("Where are you?").font(.dot(34, bold: true)).foregroundStyle(dot.text)
            TextField("Search countries", text: $query)
                .font(.dot(18)).padding(.horizontal, 14).frame(height: 50).background(DotRecessed(radius: 14))
            ScrollView {
                LazyVStack(spacing: 0) {
                    ForEach(regions.filter { query.isEmpty || $0.name.localizedCaseInsensitiveContains(query) }) { region in
                        Button { country = region.code } label: {
                            HStack {
                                Text(region.name).font(.dot(18)).foregroundStyle(dot.text)
                                Spacer()
                                if country == region.code { Circle().fill(dot.red).frame(width: 8, height: 8) }
                            }
                            .frame(height: 48)
                            .contentShape(Rectangle())
                        }
                        .buttonStyle(.plain)
                    }
                }
            }
            Button(action: onNext) {
                Text("Continue").font(.dot(22, bold: true)).foregroundStyle(dot.bg)
                    .frame(maxWidth: .infinity, minHeight: 60)
                    .background(dot.text, in: RoundedRectangle(cornerRadius: 20, style: .continuous))
            }
            .buttonStyle(DotPressStyle())
            .disabled(country.isEmpty)
            .opacity(country.isEmpty ? 0.4 : 1)
        }
        .padding(24)
        .onAppear {
            if country.isEmpty, let region = Locale.current.region?.identifier { country = region }
        }
    }
}
