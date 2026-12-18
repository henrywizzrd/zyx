import Foundation
import Observation
import Security
import ZYXCore

/// Signs in to the main app's ZYX account (Supabase) and restores the library backup from it, one way:
/// this app reads the backup and never writes it, so it cannot overwrite what the main app saved.
/// Uses Supabase's REST API directly (three calls), so no extra library is needed.
@MainActor
@Observable
final class AccountStore {
    struct Session: Codable {
        var accessToken: String
        var refreshToken: String
        var expiresAt: Date
        var userID: String
        var email: String
        var username: String?
    }

    private(set) var session: Session?
    private(set) var busy = false
    private(set) var message: String?

    @ObservationIgnored private let library: LibraryStore

    // Public by design: the URL and publishable key ship inside the main app too. Access is guarded by the
    // database's row-level security. Never put a secret or service_role key here.
    private static let base = URL(string: "https://ykekybcmliysyvqfyytx.supabase.co")!
    private static let publishableKey = "sb_publishable_WsvPSq1B93IpX_wMdnXKyA_ZiQ2vkqT"
    private static let keychainAccount = "supabase-session"

    init(library: LibraryStore) {
        self.library = library
        session = Keychain.read(Self.keychainAccount).flatMap { try? JSONDecoder().decode(Session.self, from: $0) }
    }

    var isSignedIn: Bool { session != nil }

    // MARK: Sign in and out

    /// `identifier` is a username or an email, like the main app's sign-in field.
    func signIn(identifier: String, password: String) async {
        let id = identifier.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !id.isEmpty, !password.isEmpty else { return }
        busy = true
        message = nil
        defer { busy = false }
        do {
            var email = id.lowercased()
            if !id.contains("@") {
                // Same as the main app: the server checks the password and returns the account's email.
                let found: String? = try await rpc("login_email", ["p_username": id.lowercased(), "p_password": password], token: nil)
                guard let found, !found.isEmpty else { message = "Wrong username or password"; return }
                email = found
            }
            // Signed in as soon as the password is accepted; the username and the library restore follow in the
            // background, so the sign-in sheet closes right away (build 15 took about 10 s).
            var new = try await passwordGrant(email: email, password: password)
            if !id.contains("@") { new.username = id.lowercased() }
            save(new)
            message = nil
            let token = new.accessToken
            let emptyLibrary = library.library.songs.isEmpty && library.library.playlists.isEmpty
            Task { [weak self] in
                guard let self else { return }
                if let name: String = try? await self.rpc("my_username", [:], token: token), var current = self.session {
                    current.username = name
                    self.save(current)
                }
                if emptyLibrary { await self.restore() }
            }
        } catch let error as AuthFailure {
            message = error.localizedDescription
        } catch {
            message = "Couldn't sign in: \(Self.describe(error))"
        }
    }

    /// The real reason, so a failed sign-in can be diagnosed from a screenshot.
    private static func describe(_ error: Error) -> String {
        if let url = error as? URLError {
            return "network error \(url.code.rawValue) (\(url.localizedDescription)) at \(url.failingURL?.host ?? "?")"
        }
        if let decoding = error as? DecodingError {
            return "unreadable answer (\(decoding))"
        }
        let ns = error as NSError
        return "\(ns.domain) \(ns.code): \(ns.localizedDescription)"
    }

    enum SignUpResult: Equatable {
        case done
        case needsCode(email: String)
        case failed(String)
    }

    /// New account, like the main app: username 3–20 of a-z 0-9 _ . ; password at least 6. A 6-digit code is
    /// mailed when the project asks to confirm the email.
    func signUp(username: String, email: String, password: String) async -> SignUpResult {
        let name = username.trimmingCharacters(in: .whitespaces).lowercased()
        let mail = email.trimmingCharacters(in: .whitespaces).lowercased()
        guard name.range(of: #"^[a-z0-9_.]{3,20}$"#, options: .regularExpression) != nil else {
            return .failed("Username: 3–20 letters a–z, digits, _ or .")
        }
        guard mail.range(of: #"^[^\s@]+@[^\s@]+\.[^\s@]+$"#, options: .regularExpression) != nil else { return .failed("That email doesn't look right") }
        guard password.count >= 6 else { return .failed("Password needs at least 6 characters") }
        busy = true
        defer { busy = false }
        do {
            let taken: Bool? = try await rpc("username_exists", ["p_username": name], token: nil)
            if taken == true { return .failed("That username is taken") }
            var request = request("auth/v1/signup", token: nil)
            request.httpBody = try JSONSerialization.data(withJSONObject: ["email": mail, "password": password, "data": ["username": name]])
            let (data, response) = try await URLSession.shared.data(for: request)
            let code = (response as? HTTPURLResponse)?.statusCode ?? 0
            let text = String(decoding: data, as: UTF8.self).lowercased()
            if !(200...299).contains(code) {
                if text.contains("already") { return .failed("That email already has an account") }
                if text.contains("database error") { return .failed("That username was just taken") }
                return .failed("Server error \(code)")
            }
            let object = JSONWalk.parse(data) as? [String: Any]
            if let identities = JSONWalk.dig(object, "identities") as? [Any], identities.isEmpty {
                return .failed("That email already has an account")
            }
            if let token = try? JSONDecoder().decode(TokenResponse.self, from: data) {
                save(Session(accessToken: token.access_token, refreshToken: token.refresh_token,
                             expiresAt: Date().addingTimeInterval(token.expires_in), userID: token.user.id,
                             email: token.user.email ?? mail, username: name))
                return .done
            }
            return .needsCode(email: mail)
        } catch {
            return .failed("Couldn't sign up: \(Self.describe(error))")
        }
    }

    /// The 6-digit code from the confirmation mail.
    func confirm(email: String, code: String, username: String?) async -> String? {
        busy = true
        defer { busy = false }
        do {
            var request = request("auth/v1/verify", token: nil)
            request.httpBody = try JSONSerialization.data(withJSONObject: ["type": "signup", "email": email, "token": code])
            let (data, response) = try await URLSession.shared.data(for: request)
            guard ((response as? HTTPURLResponse)?.statusCode ?? 0) < 300,
                  let token = try? JSONDecoder().decode(TokenResponse.self, from: data) else { return "Wrong or expired code" }
            save(Session(accessToken: token.access_token, refreshToken: token.refresh_token,
                         expiresAt: Date().addingTimeInterval(token.expires_in), userID: token.user.id,
                         email: token.user.email ?? email, username: username))
            return nil
        } catch {
            return "Couldn't confirm: \(Self.describe(error))"
        }
    }

    /// Onboarding answers (country, age group, occupation, language), as the main app saves them.
    func saveAbout(country: String, age: String?, job: String?, language: String) async {
        guard session != nil, let token = try? await validToken() else { return }
        var request = request("rest/v1/rpc/set_about", token: token)
        let body: [String: Any] = ["p_country": country, "p_age_group": age ?? NSNull(), "p_occupation": job ?? NSNull(), "p_language": language]
        request.httpBody = try? JSONSerialization.data(withJSONObject: body)
        _ = try? await URLSession.shared.data(for: request)
    }

    /// A PostgREST call as the signed-in user (or as a guest when not signed in). Returns the raw answer.
    @discardableResult
    func api(_ path: String, method: String = "POST", body: Any? = nil, prefer: String? = nil) async throws -> Data {
        let token = session == nil ? nil : try await validToken()
        var request = request(path, token: token)
        request.httpMethod = method
        if let body { request.httpBody = try JSONSerialization.data(withJSONObject: body) }
        if method != "GET" && !path.contains("/rpc/") { request.setValue(prefer ?? "return=minimal", forHTTPHeaderField: "Prefer") }
        let timer = Log.timer()
        let name = path.split(separator: "?").first.map(String.init) ?? path
        do {
            let (data, response) = try await URLSession.shared.data(for: request)
            try check(response, data)
            if timer.ms > 1500 { Log.add(.net, "supabase \(method) \(name): slow, \(timer.ms) ms") }
            return data
        } catch {
            if !Task.isCancelled { Log.add(.net, "supabase \(method) \(name): failed after \(timer.ms) ms: \(error.localizedDescription)") }
            throw error
        }
    }

    /// The signed-in account's id (its folder in Storage), nil when signed out.
    var userID: String? { session?.userID }

    /// Puts a file in Supabase Storage as the signed-in user, replacing one already there ("bucket/folder/name").
    func putFile(_ path: String, data: Data, type: String) async throws {
        let token = try await validToken()
        var request = request("storage/v1/object/\(path)", token: token)
        request.setValue(type, forHTTPHeaderField: "Content-Type")
        request.setValue("true", forHTTPHeaderField: "x-upsert")
        request.httpBody = data
        let (answer, response) = try await URLSession.shared.data(for: request)
        try check(response, answer)
    }

    /// A private file from Supabase Storage, read as the signed-in user.
    func getFile(_ path: String) async throws -> Data {
        let token = try await validToken()
        var request = request("storage/v1/object/authenticated/\(path)", token: token)
        request.httpMethod = "GET"
        let (data, response) = try await URLSession.shared.data(for: request)
        try check(response, data)
        return data
    }

    func deleteFile(_ path: String) async throws {
        let token = try await validToken()
        var request = request("storage/v1/object/\(path)", token: token)
        request.httpMethod = "DELETE"
        let (data, response) = try await URLSession.shared.data(for: request)
        try check(response, data)
    }

    func signOut() {
        session = nil
        Keychain.delete(Self.keychainAccount)
        message = nil
    }

    // MARK: Restore

    /// Adds the account's library backup (playlists, liked songs, plays) to this phone. Removes nothing.
    func restore() async {
        guard session != nil else { return }
        busy = true
        defer { busy = false }
        do {
            let token = try await validToken()
            let userID = session?.userID ?? ""
            var request = request("rest/v1/library_backups?select=data,updated_at&user_id=eq.\(userID)&limit=1", token: token)
            request.httpMethod = "GET"
            let (data, response) = try await URLSession.shared.data(for: request)
            try check(response, data)
            guard let rows = JSONWalk.parse(data) as? [[String: Any]], let row = rows.first,
                  let dump = BackupDump.parse(row["data"]) else {
                message = "This account has no library backup yet. Open the main ZYX app once while signed in."
                return
            }
            var summary = RestoreSummary()
            library.update { summary = $0.merge(dump) }
            message = "Restored \(summary.playlists) playlists, \(summary.liked) liked songs and \(summary.plays) plays."
        } catch let error as AuthFailure {
            message = error.localizedDescription
        } catch {
            message = "Couldn't restore: \(Self.describe(error))"
        }
    }

    // MARK: Supabase REST

    enum AuthFailure: LocalizedError {
        case wrongPassword
        case notConfirmed
        case expired
        case server(String)

        var errorDescription: String? {
            switch self {
            case .wrongPassword: return "Wrong username or password"
            case .notConfirmed: return "This account's email isn't confirmed yet. Confirm it in the main ZYX app first."
            case .expired: return "You were signed out. Sign in again."
            case .server(let text): return text
            }
        }
    }

    private struct TokenResponse: Decodable {
        let access_token: String
        let refresh_token: String
        let expires_in: Double
        let user: User
        struct User: Decodable {
            let id: String
            let email: String?
        }
    }

    private func passwordGrant(email: String, password: String) async throws -> Session {
        var request = request("auth/v1/token?grant_type=password", token: nil)
        request.httpBody = try JSONSerialization.data(withJSONObject: ["email": email, "password": password])
        let (data, response) = try await URLSession.shared.data(for: request)
        if let http = response as? HTTPURLResponse, http.statusCode == 400 {
            let text = String(decoding: data, as: UTF8.self)
            throw text.contains("not_confirmed") || text.lowercased().contains("not confirmed") ? AuthFailure.notConfirmed : AuthFailure.wrongPassword
        }
        try check(response, data)
        let token = try JSONDecoder().decode(TokenResponse.self, from: data)
        return Session(accessToken: token.access_token, refreshToken: token.refresh_token,
                       expiresAt: Date().addingTimeInterval(token.expires_in), userID: token.user.id,
                       email: token.user.email ?? email, username: nil)
    }

    /// The access token, refreshed first if it has less than a minute left.
    private func validToken() async throws -> String {
        guard var current = session else { throw AuthFailure.expired }
        if current.expiresAt > Date().addingTimeInterval(60) { return current.accessToken }
        var request = request("auth/v1/token?grant_type=refresh_token", token: nil)
        request.httpBody = try JSONSerialization.data(withJSONObject: ["refresh_token": current.refreshToken])
        let (data, response) = try await URLSession.shared.data(for: request)
        if let http = response as? HTTPURLResponse, (400...401).contains(http.statusCode) {
            signOut()
            throw AuthFailure.expired
        }
        try check(response, data)
        let token = try JSONDecoder().decode(TokenResponse.self, from: data)
        current.accessToken = token.access_token
        current.refreshToken = token.refresh_token
        current.expiresAt = Date().addingTimeInterval(token.expires_in)
        save(current)
        return current.accessToken
    }

    private func rpc<T: Decodable>(_ name: String, _ params: [String: String], token: String?) async throws -> T? {
        var request = request("rest/v1/rpc/\(name)", token: token)
        request.httpBody = try JSONSerialization.data(withJSONObject: params)
        let (data, response) = try await URLSession.shared.data(for: request)
        try check(response, data)
        if data.isEmpty || String(decoding: data, as: UTF8.self) == "null" { return nil }
        return try JSONDecoder().decode(T.self, from: data)
    }

    private func request(_ path: String, token: String?) -> URLRequest {
        var request = URLRequest(url: URL(string: path, relativeTo: Self.base)!)
        request.httpMethod = "POST"
        request.timeoutInterval = 20
        request.setValue("application/json", forHTTPHeaderField: "Content-Type")
        request.setValue(Self.publishableKey, forHTTPHeaderField: "apikey")
        if let token { request.setValue("Bearer \(token)", forHTTPHeaderField: "Authorization") }
        return request
    }

    private func check(_ response: URLResponse, _ data: Data) throws {
        let code = (response as? HTTPURLResponse)?.statusCode ?? 0
        guard (200...299).contains(code) else {
            let text = String(decoding: data.prefix(300), as: UTF8.self)
            throw AuthFailure.server("Server error \(code): \(text)")
        }
    }

    private func save(_ new: Session) {
        session = new
        if let data = try? JSONEncoder().encode(new) { Keychain.write(data, account: Self.keychainAccount) }
    }
}

/// The session lives in the Keychain, readable only on this phone after first unlock.
enum Keychain {
    private static let service = "com.henrywizzrd.zyx.ios"

    static func read(_ account: String) -> Data? {
        let query: [String: Any] = [kSecClass as String: kSecClassGenericPassword, kSecAttrService as String: service,
                                    kSecAttrAccount as String: account, kSecReturnData as String: true,
                                    kSecMatchLimit as String: kSecMatchLimitOne]
        var result: AnyObject?
        guard SecItemCopyMatching(query as CFDictionary, &result) == errSecSuccess else { return nil }
        return result as? Data
    }

    static func write(_ data: Data, account: String) {
        delete(account)
        let item: [String: Any] = [kSecClass as String: kSecClassGenericPassword, kSecAttrService as String: service,
                                   kSecAttrAccount as String: account, kSecValueData as String: data,
                                   kSecAttrAccessible as String: kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly]
        SecItemAdd(item as CFDictionary, nil)
    }

    static func delete(_ account: String) {
        let query: [String: Any] = [kSecClass as String: kSecClassGenericPassword, kSecAttrService as String: service,
                                    kSecAttrAccount as String: account]
        SecItemDelete(query as CFDictionary)
    }
}
