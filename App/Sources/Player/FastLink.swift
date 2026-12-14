import Foundation
import JavaScriptCore
import ZYXCore

/// Gets a stream address straight from YouTube's `/player` API, the way ZYX Lab does (youtubei.js), instead of
/// YouTubeKit's full routine for every song.
///
/// What made YouTubeKit 0.4.12 slow per song (its YouTube.swift / Extraction.swift): it downloads the watch page,
/// asks three clients and waits for all of them, and for each answer builds a new JavaScript context, loads a
/// JavaScript parser into it and parses YouTube's whole player (about 2.5 MB) again to solve the signatures.
///
/// Here that work is done once per player version (YouTube ships a new player every few days):
///  - session: the current player's id (one small request, re-checked every 4 hours), its code prepared once with
///    the same solver YouTubeKit ships (yt-dlp's ejs: yt_ejs_helper.js + meriyah + astring, read from YouTubeKit's
///    resource bundle) and saved in Caches/yt-player, then kept loaded in one JavaScript context;
///  - per song: one `/player` request to the client that worked last time, two function calls to solve the
///    signature and `n` of the ONE chosen format, and a 2-byte request to check the address answers.
/// If anything here fails, StreamResolver falls back to YouTubeKit, as before.
actor FastLink {
    static let shared = FastLink()

    /// Where the time went for one song, in milliseconds (shown in Settings > Test tools).
    struct Trace: Sendable {
        var client = ""
        var itag = 0
        var session = 0
        var player = 0
        var solve = 0
        var probe = 0

        var text: String {
            "\(client) · itag \(itag) · session \(session) ms · player \(player) ms · solve \(solve) ms · check \(probe) ms"
        }
    }

    enum Failure: LocalizedError {
        case noPlayer(String)
        case noSolver(String)
        case noLink(String)

        var errorDescription: String? {
            switch self {
            case .noPlayer(let why): "No YouTube player (\(why))"
            case .noSolver(let why): "Signature solver failed (\(why))"
            case .noLink(let why): "No client gave a working link (\(why))"
            }
        }
    }

    private enum Keys {
        static let player = "fast.playerID"
        static let checked = "fast.playerChecked"
        static let client = "fast.client"
        static let sts = "fast.sts."
    }

    private static let recheckAfter: TimeInterval = 4 * 3600
    private static let perClient: TimeInterval = 7      // as in the Lab (CLIENT_TIMEOUT)
    private static let total: TimeInterval = 20

    private var context: JSContext?
    private var playerID: String?
    private var signatureTimestamp: Int?
    private var checkedAt: Date?
    private var visitorData: String?
    private var preparing: Task<Void, Error>?
    private var solvedN: [String: String] = [:]
    /// When building the session last failed: it is not tried again for 10 minutes (preparing a player takes
    /// seconds; a broken one must not slow every song down before YouTubeKit takes over).
    private var failedAt: Date?

    // MARK: Per song

    func resolve(id: String) async throws -> (StreamResolver.Resolved, Trace) {
        var trace = Trace()
        let started = Date()
        try await ensureSession()
        trace.session = Self.ms(since: started)

        var notes: [String] = []
        for client in YTPlayerLink.order(lastGood: UserDefaults.standard.string(forKey: Keys.client)) {
            if Date().timeIntervalSince(started) > Self.total { break }
            try Task.checkCancellation()
            let asked = Date()
            let answer: YTPlayerLink.Answer
            do {
                answer = try await ask(client, id: id)
            } catch {
                trace.player += Self.ms(since: asked)
                notes.append("\(client.key): \(error.localizedDescription)")
                continue
            }
            trace.player += Self.ms(since: asked)
            if visitorData == nil, let fresh = answer.visitorData, !fresh.isEmpty { visitorData = fresh }
            guard answer.isPlayable, answer.videoID == id else {
                notes.append("\(client.key): \(answer.reason ?? answer.status ?? "no answer")")
                continue
            }
            // addresses of an answer with ads before the song answer 403 until the ads could have played, and asking
            // earlier can make them fail for good: leave this answer alone
            guard !answer.hasPrerollAds else {
                notes.append("\(client.key): ads first")
                continue
            }
            // a long song, or one whose audio-only stream did not start, takes the one-file MP4 or nothing from here
            let oneFileOnly = StreamResolver.isSlowToStart(id) || YTPlayerLink.isLong(answer.formats)
            let formats = oneFileOnly ? YTPlayerLink.oneFile(answer.formats)
                                      : YTPlayerLink.candidates(answer.formats, muxedFirst: false)
            if formats.isEmpty { notes.append("\(client.key): \(oneFileOnly ? "no one-file MP4 (long song)" : "no AAC format")") }
            for format in formats {
                let solving = Date()
                let signature: String?
                let n: String?
                do {
                    signature = try format.cipher.map { try solve("sig", $0) }
                    n = try format.n.map { try solveN($0) }
                } catch {
                    // the prepared player is no good: drop it so the next song builds it again
                    dropSession(deletePrepared: true)
                    throw error
                }
                trace.solve += Self.ms(since: solving)
                guard let url = YTPlayerLink.finalURL(format, signature: signature, n: n) else {
                    notes.append("\(client.key)/\(format.itag): no address")
                    continue
                }
                let probing = Date()
                let alive = await probe(url)
                trace.probe += Self.ms(since: probing)
                guard alive else {
                    notes.append("\(client.key)/\(format.itag): address refused")
                    continue
                }
                UserDefaults.standard.set(client.key, forKey: Keys.client)
                trace.client = client.key
                trace.itag = format.itag
                let resolved = StreamResolver.Resolved(
                    url: url, viaServer: false,
                    duration: StreamURL.duration(of: url), expires: StreamURL.expiry(of: url), fast: true)
                return (resolved, trace)
            }
        }
        // every client failed: the saved player may be out of date, check it again for the next song
        checkedAt = nil
        UserDefaults.standard.set(0, forKey: Keys.checked)
        Log.add(.error, "\(id): fast link, every client failed: \(notes.joined(separator: "; "))")
        throw Failure.noLink(notes.joined(separator: "; "))
    }

    /// Gets the session ready at launch, so the first song does not wait for it.
    func warmUp() async {
        try? await ensureSession()
    }

    // MARK: Session

    private func ensureSession() async throws {
        if context != nil, let checkedAt, Date().timeIntervalSince(checkedAt) < Self.recheckAfter { return }
        if let failedAt, Date().timeIntervalSince(failedAt) < 600 { throw Failure.noSolver("failed a moment ago, waiting") }
        if let preparing {
            try await preparing.value
            return
        }
        let task = Task { try await self.buildSession() }
        preparing = task
        defer { preparing = nil }
        do {
            try await task.value
            failedAt = nil
        } catch {
            failedAt = Date()
            throw error
        }
    }

    private func buildSession() async throws {
        let timer = Log.timer()
        defer { Log.add(.music, "fast session: player \(playerID ?? "none") sts \(signatureTimestamp.map(String.init) ?? "?") ready=\(context != nil) in \(timer.ms) ms") }
        let defaults = UserDefaults.standard
        var id = defaults.string(forKey: Keys.player)
        let age = Date().timeIntervalSince1970 - defaults.double(forKey: Keys.checked)
        if id == nil || age < 0 || age > Self.recheckAfter {
            if let fresh = await currentPlayerID() {
                id = fresh
                defaults.set(fresh, forKey: Keys.player)
                defaults.set(Date().timeIntervalSince1970, forKey: Keys.checked)
            }
            // no answer (offline, blocked): carry on with the player saved before, if there is one
        }
        guard let id else { throw Failure.noPlayer("iframe_api gave no player id") }
        if id == playerID, context != nil {
            checkedAt = Date()
            return
        }

        var prepared = Self.readPrepared(id)
        var timestamp = defaults.object(forKey: Keys.sts + id) as? Int
        if prepared == nil {
            guard let url = YTPlayerLink.playerURL(id: id) else { throw Failure.noPlayer("bad player id") }
            var request = URLRequest(url: url)
            request.timeoutInterval = 20
            let (data, response) = try await URLSession.shared.data(for: request)
            guard (response as? HTTPURLResponse)?.statusCode == 200, let js = String(data: data, encoding: .utf8), js.count > 100_000 else {
                throw Failure.noPlayer("player code not downloaded")
            }
            timestamp = YTPlayerLink.signatureTimestamp(fromPlayerJS: js)
            Log.add(.music, "fast session: player \(id) downloaded (\(js.count / 1024) KB) at \(timer.ms) ms, preparing…")
            let code = try Self.prepare(js)
            Log.add(.music, "fast session: prepared (\(code.count / 1024) KB) at \(timer.ms) ms")
            Self.writePrepared(code, id: id)
            prepared = code
        }
        guard let prepared else { throw Failure.noPlayer("no prepared player") }
        if timestamp == nil { timestamp = YTPlayerLink.signatureTimestamp(fromPlayerJS: prepared) }
        if let timestamp { defaults.set(timestamp, forKey: Keys.sts + id) }

        do {
            context = try Self.load(prepared)
        } catch {
            Self.deletePrepared(id)
            throw error
        }
        playerID = id
        signatureTimestamp = timestamp
        solvedN = [:]
        checkedAt = Date()
    }

    private func dropSession(deletePrepared: Bool) {
        if deletePrepared, let playerID {
            Self.deletePrepared(playerID)
            failedAt = Date()
        }
        context = nil
        playerID = nil
        checkedAt = nil
        solvedN = [:]
        UserDefaults.standard.set(0, forKey: Keys.checked)
    }

    /// Which player YouTube serves now (a ~1 KB script names it).
    private func currentPlayerID() async -> String? {
        guard let url = URL(string: "https://www.youtube.com/iframe_api") else { return nil }
        var request = URLRequest(url: url)
        request.timeoutInterval = 6
        request.cachePolicy = .reloadIgnoringLocalCacheData
        guard let result = try? await URLSession.shared.data(for: request),
              let text = String(data: result.0, encoding: .utf8) else { return nil }
        return YTPlayerLink.playerID(fromIframeAPI: text)
    }

    // MARK: Network

    private func ask(_ client: YTPlayerLink.Client, id: String) async throws -> YTPlayerLink.Answer {
        guard let url = YTPlayerLink.requestURL(client: client) else { throw Failure.noLink("bad request address") }
        var request = URLRequest(url: url)
        request.httpMethod = "POST"
        request.timeoutInterval = Self.perClient
        request.httpBody = YTPlayerLink.requestBody(videoID: id, client: client, signatureTimestamp: signatureTimestamp, visitorData: visitorData)
        for (name, value) in YTPlayerLink.requestHeaders(client: client, visitorData: visitorData) {
            request.setValue(value, forHTTPHeaderField: name)
        }
        let (data, _) = try await URLSession.shared.data(for: request)
        guard let answer = YTPlayerLink.parse(data) else { throw Failure.noLink("answer not understood") }
        return answer
    }

    /// Does the address answer? Asks for its first 2 bytes (as the Lab does); a dead one is skipped in a few seconds
    /// instead of leaving the player waiting.
    private func probe(_ url: URL) async -> Bool {
        var request = URLRequest(url: url)
        request.timeoutInterval = 4
        request.setValue("bytes=0-1", forHTTPHeaderField: "Range")
        request.cachePolicy = .reloadIgnoringLocalCacheData
        guard let result = try? await URLSession.shared.data(for: request),
              let status = (result.1 as? HTTPURLResponse)?.statusCode else { return false }
        return status == 200 || status == 206
    }

    // MARK: Solving

    private func solveN(_ value: String) throws -> String {
        if let known = solvedN[value] { return known }
        let solved = try solve("n", value)
        if solvedN.count > 200 { solvedN.removeAll() }
        solvedN[value] = solved
        return solved
    }

    private func solve(_ kind: String, _ input: String) throws -> String {
        guard let context, let function = context.objectForKeyedSubscript("zyxSolvers")?.objectForKeyedSubscript(kind),
              !function.isNull, !function.isUndefined else {
            throw Failure.noSolver("no \(kind) function")
        }
        let result = function.call(withArguments: [input])
        if let exception = context.exception {
            context.exception = nil
            throw Failure.noSolver("\(kind): \(exception.toString() ?? "exception")")
        }
        guard let result, result.isString, let text = result.toString(), !text.isEmpty else {
            throw Failure.noSolver("\(kind) gave nothing")
        }
        return text
    }

    /// The same small stand-ins for a browser that YouTubeKit gives the solver (SignatureSolver.swift).
    private static let shims = #"""
        globalThis.XMLHttpRequest = { prototype: {} };
        globalThis.URL = class URL {
            constructor(url) {
                this.href = url;
                const match = url.match(/^(https?:)\/\/([^/:]+)(:(\d+))?(\/[^?#]*)?(\?[^#]*)?(#.*)?$/);
                this.protocol = match ? match[1] : '';
                this.hostname = match ? match[2] : '';
                this.port = match && match[4] ? match[4] : '';
                this.pathname = match && match[5] ? match[5] : '/';
                this.search = match && match[6] ? match[6] : '';
                this.hash = match && match[7] ? match[7] : '';
            }
        };
        globalThis.navigator = {
            userAgent: 'Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36'
        };
        const window = Object.assign(Object.create(null), globalThis);
        window.location = new URL("https://www.youtube.com/watch?v=youtubekit-wins");
        const document = {};
        let self = globalThis;
        """#

    /// Parses YouTube's player once and returns the solver's prepared form of it (its `preprocessed_player`).
    /// This is the slow step (a JavaScript parser reading ~2.5 MB without a JIT): once per player version.
    private static func prepare(_ playerJS: String) throws -> String {
        guard let context = JSContext() else { throw Failure.noSolver("no JavaScript context") }
        context.evaluateScript(shims)
        for (name, ext) in [("meriyah", "umd.js"), ("astring", "umd.js")] {
            guard let source = resource(name, ext) else { throw Failure.noSolver("\(name) not found in YouTubeKit's bundle") }
            context.evaluateScript(source)
        }
        context.evaluateScript(#"""
            function require(name) {
                const module = { meriyah: globalThis.meriyah, astring: globalThis.astring }[name];
                if (!module) { throw new Error(`Missing library: ${name}`); }
                return module;
            }
            if (typeof globalThis.structuredClone !== "function") {
                globalThis.structuredClone = (value) => JSON.parse(JSON.stringify(value));
            }
            """#)
        guard let helper = resource("yt_ejs_helper", "js") else { throw Failure.noSolver("solver not found in YouTubeKit's bundle") }
        context.evaluateScript(helper)
        context.exception = nil
        context.setObject(playerJS, forKeyedSubscript: "zyxPlayer" as NSString)
        let result = context.evaluateScript(
            "jsc.default({ type: 'player', player: zyxPlayer, requests: [], output_preprocessed: true }).preprocessed_player")
        if let exception = context.exception {
            throw Failure.noSolver("prepare: \(exception.toString() ?? "exception")")
        }
        guard let result, result.isString, let code = result.toString(), code.count > 1000 else {
            throw Failure.noSolver("prepare gave nothing")
        }
        return code
    }

    /// Runs the prepared player once and keeps its two functions (`zyxSolvers.sig`, `zyxSolvers.n`) for every song
    /// (the solver's own getFromPrepared does exactly this, but again for every request).
    private static func load(_ prepared: String) throws -> JSContext {
        guard let context = JSContext() else { throw Failure.noSolver("no JavaScript context") }
        context.evaluateScript(shims)
        context.exception = nil
        context.setObject(prepared, forKeyedSubscript: "zyxPrepared" as NSString)
        context.evaluateScript("var zyxSolvers = { n: null, sig: null }; Function('_result', zyxPrepared)(zyxSolvers); zyxPrepared = null;")
        if let exception = context.exception {
            throw Failure.noSolver("load: \(exception.toString() ?? "exception")")
        }
        let ready = context.evaluateScript("typeof zyxSolvers.n === 'function' && typeof zyxSolvers.sig === 'function'")
        guard ready?.toBool() == true else { throw Failure.noSolver("player gave no solver functions") }
        return context
    }

    /// A file of the solver, from the resource bundle YouTubeKit ships inside the app.
    private static func resource(_ name: String, _ ext: String) -> String? {
        var bundles: [Bundle] = []
        if let url = Bundle.main.url(forResource: "YouTubeKit_YouTubeKit", withExtension: "bundle"), let bundle = Bundle(url: url) {
            bundles.append(bundle)
        }
        let nested = (Bundle.main.urls(forResourcesWithExtension: "bundle", subdirectory: nil) ?? [])
            + (Bundle.main.urls(forResourcesWithExtension: "bundle", subdirectory: "Frameworks") ?? [])
        bundles += nested.compactMap { Bundle(url: $0) }
        bundles += Bundle.allBundles + Bundle.allFrameworks
        for bundle in bundles {
            if let url = bundle.url(forResource: name, withExtension: ext), let text = try? String(contentsOf: url, encoding: .utf8) {
                return text
            }
        }
        return nil
    }

    // MARK: Disk

    private static var folder: URL {
        FileManager.default.urls(for: .cachesDirectory, in: .userDomainMask)[0].appendingPathComponent("yt-player", isDirectory: true)
    }

    private static func file(_ id: String) -> URL { folder.appendingPathComponent("\(id).prepared.js") }

    private static func readPrepared(_ id: String) -> String? {
        guard let text = try? String(contentsOf: file(id), encoding: .utf8), text.count > 1000 else { return nil }
        return text
    }

    /// Keeps the prepared code of this player only (older players are never asked for again).
    private static func writePrepared(_ code: String, id: String) {
        let manager = FileManager.default
        try? manager.createDirectory(at: folder, withIntermediateDirectories: true)
        for old in (try? manager.contentsOfDirectory(at: folder, includingPropertiesForKeys: nil)) ?? [] {
            try? manager.removeItem(at: old)
        }
        try? code.write(to: file(id), atomically: true, encoding: .utf8)
    }

    private static func deletePrepared(_ id: String) {
        try? FileManager.default.removeItem(at: file(id))
    }

    private static func ms(since date: Date) -> Int {
        Int((Date().timeIntervalSince(date) * 1000).rounded())
    }
}
