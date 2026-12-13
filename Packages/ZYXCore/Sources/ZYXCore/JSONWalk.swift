import Foundation

/// Small helpers for reading YouTube's large, loosely shaped JSON without a full model for every layout.
/// Values are what JSONSerialization returns: dictionaries, arrays, strings, numbers.
public enum JSONWalk {
    public typealias Object = [String: Any]

    public static func parse(_ data: Data) -> Any? {
        try? JSONSerialization.jsonObject(with: data)
    }

    /// Follows keys (String) and array positions (Int). Nil as soon as one step is missing.
    public static func dig(_ value: Any?, _ path: Any...) -> Any? {
        dig(value, path: path)
    }

    public static func dig(_ value: Any?, path: [Any]) -> Any? {
        var current = value
        for step in path {
            if let key = step as? String {
                current = (current as? Object)?[key]
            } else if let index = step as? Int, let array = current as? [Any], array.indices.contains(index) {
                current = array[index]
            } else {
                return nil
            }
            if current == nil { return nil }
        }
        return current
    }

    /// Every dictionary stored under `key`, anywhere below `value`, in document order.
    public static func findAll(_ key: String, in value: Any?) -> [Object] {
        var found: [Object] = []
        walk(value) { k, v in
            if k == key, let object = v as? Object { found.append(object) }
        }
        return found
    }

    /// The first value stored under `key`, anywhere below `value`.
    public static func first(_ key: String, in value: Any?) -> Any? {
        var result: Any?
        walk(value) { k, v in
            if result == nil, k == key { result = v }
        }
        return result
    }

    private static func walk(_ value: Any?, _ visit: (String, Any) -> Void) {
        if let object = value as? Object {
            for (k, v) in object.sorted(by: { $0.key < $1.key }) {
                visit(k, v)
                walk(v, visit)
            }
        } else if let array = value as? [Any] {
            for v in array { walk(v, visit) }
        }
    }

    /// Text from `{ "runs": [{ "text": … }] }` or `{ "simpleText": … }`.
    public static func text(_ value: Any?) -> String? {
        guard let object = value as? Object else { return nil }
        if let simple = object["simpleText"] as? String { return simple }
        if let runs = object["runs"] as? [Object] {
            let joined = runs.compactMap { $0["text"] as? String }.joined()
            return joined.isEmpty ? nil : joined
        }
        return nil
    }

    /// The widest thumbnail found anywhere below `value`.
    public static func bestThumbnail(_ value: Any?) -> URL? {
        let lists = findAllArrays("thumbnails", in: value)
        let all = lists.flatMap { $0 }.compactMap { $0 as? Object }
        let best = all.max { (($0["width"] as? Int) ?? 0) < (($1["width"] as? Int) ?? 0) }
        guard var url = best?["url"] as? String else { return nil }
        if url.hasPrefix("//") { url = "https:" + url }
        return URL(string: url)
    }

    private static func findAllArrays(_ key: String, in value: Any?) -> [[Any]] {
        var found: [[Any]] = []
        walk(value) { k, v in
            if k == key, let array = v as? [Any] { found.append(array) }
        }
        return found
    }
}
