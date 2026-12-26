"""Serves the test sound the way YouTube's music server does: a request without a last byte, or for too much at once, gets 403."""
import os, re, sys
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer

DATA = open(sys.argv[1], "rb").read()


class Handler(BaseHTTPRequestHandler):
    protocol_version = "HTTP/1.1"

    def do_GET(self):
        m = re.fullmatch(r"bytes=(\d+)-(\d+)", self.headers.get("Range", ""))
        first, last = (int(m[1]), min(int(m[2]), len(DATA) - 1)) if m else (0, -1)
        if not m or last - first >= 2_000_000 or first >= len(DATA):
            self.send_response(403 if first < len(DATA) else 416)
            self.send_header("Content-Length", "0")
            self.end_headers()
            return
        body = DATA[first : last + 1]
        self.send_response(206)
        self.send_header("Content-Type", "audio/mp4")
        self.send_header("Content-Range", f"bytes {first}-{last}/{len(DATA)}")
        self.send_header("Content-Length", str(len(body)))
        self.end_headers()
        self.wfile.write(body)


ThreadingHTTPServer(("", 8123), Handler).serve_forever()
