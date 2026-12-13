import Foundation

public enum StreamURL {
    /// The real song length that YouTube puts in its stream address (`dur=270.465`).
    /// AVPlayer can't be trusted for this: on YouTube's audio-only m4a it reported twice the real length.
    public static func duration(of url: URL) -> Double? {
        guard let value = URLComponents(url: url, resolvingAgainstBaseURL: false)?
                .queryItems?.first(where: { $0.name == "dur" })?.value,
              let seconds = Double(value), seconds.isFinite, seconds > 0 else { return nil }
        return seconds
    }

    /// When YouTube stops accepting the address (`expire=` is a Unix time), if it says.
    public static func expiry(of url: URL) -> Date? {
        guard let value = URLComponents(url: url, resolvingAgainstBaseURL: false)?
                .queryItems?.first(where: { $0.name == "expire" })?.value,
              let seconds = TimeInterval(value) else { return nil }
        return Date(timeIntervalSince1970: seconds)
    }
}

extension StreamURL {
    /// File size in bytes that YouTube puts in its stream address (`clen=`), used to download in ranges.
    public static func contentLength(of url: URL) -> Int? {
        guard let value = URLComponents(url: url, resolvingAgainstBaseURL: false)?
                .queryItems?.first(where: { $0.name == "clen" })?.value,
              let bytes = Int(value), bytes > 0 else { return nil }
        return bytes
    }
}

public enum ThumbURL {
    /// YouTube Music art comes small ("…=w120-h120-l90-rj"); the same address serves any size, so ask for `size`.
    public static func sized(_ url: URL, _ size: Int = 544) -> URL {
        let s = url.absoluteString
        guard s.contains("googleusercontent.com") || s.contains("ggpht.com") else { return url }
        let resized = s.replacingOccurrences(of: #"=w\d+-h\d+"#, with: "=w\(size)-h\(size)", options: .regularExpression)
        return URL(string: resized) ?? url
    }
}
