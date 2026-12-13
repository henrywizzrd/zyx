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
            var new = try await passwordGrant(email: email, password: password)
            new.username = try? await rpc("my_username", [:], token: new.accessToken)
            save(new)
            message = nil
            if library.library.songs.isEmpty && library.library.playlists.isEmpty {
                await restore()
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
