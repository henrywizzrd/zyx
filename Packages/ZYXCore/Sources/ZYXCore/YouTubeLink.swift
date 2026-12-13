import Foundation

/// Reads a YouTube video ID out of whatever the user pasted: a bare ID or a youtube.com, music.youtube.com,
/// m.youtube.com or youtu.be link (watch, shorts, embed, live).
public enum YouTubeLink {
    public static func videoID(from text: String) -> String? {
        let s = text.trimmingCharacters(in: .whitespacesAndNewlines)
        if isID(s) { return s }
        guard let comps = URLComponents(string: s.contains("://") ? s : "https://" + s),
              let host = comps.host?.lowercased() else { return nil }
        let path = comps.path.split(separator: "/").map(String.init)

        if host == "youtu.be" || host == "www.youtu.be" {
            guard let first = path.first, isID(first) else { return nil }
            return first
        }
        guard host == "youtube.com" || host.hasSuffix(".youtube.com") else { return nil }
        if let v = comps.queryItems?.first(where: { $0.name == "v" })?.value, isID(v) { return v }
        if path.count >= 2, ["shorts", "embed", "live", "v"].contains(path[0]), isID(path[1]) { return path[1] }
        return nil
    }

    /// YouTube video IDs are 11 characters of A-Z, a-z, 0-9, "-" and "_".
    public static func isID(_ s: String) -> Bool {
        s.count == 11 && s.unicodeScalars.allSatisfy { c in
            ("a"..."z").contains(c) || ("A"..."Z").contains(c) || ("0"..."9").contains(c) || c == "-" || c == "_"
        }
    }
}
