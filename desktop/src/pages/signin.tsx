import { useState, type FormEvent } from "react";
import { cleanError } from "../data";
import { Icon } from "../icons";
import { RedDot } from "../ui";

export function SignIn({ onSubmit, onSkip }: { onSubmit: (id: string, pw: string) => Promise<void>; onSkip: () => void }) {
  const [id, setId] = useState("");
  const [pw, setPw] = useState("");
  const [show, setShow] = useState(false);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const submit = async (e: FormEvent) => {
    e.preventDefault();
    if (!id.trim() || !pw) return setError("Enter your username or email and your password");
    setBusy(true);
    setError("");
    try {
      await onSubmit(id.trim(), pw);
    } catch (err) {
      setError(cleanError(err));
    } finally {
      setBusy(false);
    }
  };
  const field = (icon: string, child: React.ReactNode, end?: React.ReactNode) => (
    <label className="down" style={{ height: 52, borderRadius: 26, display: "flex", alignItems: "center", gap: 12, padding: "0 18px", color: "var(--dim)" }}>
      <Icon name={icon} size={18} />{child}{end}
    </label>
  );
  return (
    <div style={{ position: "absolute", inset: 0, display: "grid", gridTemplateColumns: "minmax(0,1fr) minmax(0,1fr)", gap: 16, padding: 16 }} data-tauri-drag-region>
      <div className="panel up dotgrid" style={{ display: "flex", flexDirection: "column", alignItems: "center", justifyContent: "center", gap: 26 }} data-tauri-drag-region>
        <div style={{ position: "absolute", inset: 0, background: "radial-gradient(70% 60% at 50% 45%, transparent 0%, #19191a 85%)", pointerEvents: "none" }} />
        <div style={{ position: "relative", transform: "rotate(-4deg)", background: "#f2f2ef", color: "#0b0b0b", borderRadius: 18, padding: "10px 26px 12px", boxShadow: "0 10px 30px rgba(0,0,0,0.6), inset 0 -3px 0 rgba(0,0,0,0.2)", fontSize: 72, fontWeight: 700, letterSpacing: -2, display: "flex", alignItems: "flex-start", gap: 4 }}>
          ZYX<span style={{ marginTop: 14 }}><RedDot size={14} /></span>
        </div>
        <div style={{ position: "relative", fontSize: 34, fontWeight: 700, letterSpacing: 2, textAlign: "center", lineHeight: 1.25 }}>YOUR MUSIC<br />YOUR WAY</div>
      </div>
      <form onSubmit={submit} style={{ display: "flex", flexDirection: "column", justifyContent: "center", alignItems: "center" }}>
        <div style={{ width: 420, display: "flex", flexDirection: "column", gap: 14 }}>
          <div>
            <div style={{ fontSize: 40, fontWeight: 700 }}>Sign in</div>
            <div className="dim" style={{ fontSize: 15, marginTop: 6 }}>Use your ZYX account, the same one as on your phone.</div>
          </div>
          {field("user", <input className="field" autoFocus placeholder="Username or email" autoComplete="username" value={id} onChange={(e) => setId(e.target.value)} />)}
          {field("lock", <input className="field" type={show ? "text" : "password"} placeholder="Password" autoComplete="current-password" value={pw} onChange={(e) => setPw(e.target.value)} />,
            <button type="button" aria-label={show ? "Hide password" : "Show password"} onClick={() => setShow(!show)} className="dim" style={{ fontSize: 12, fontWeight: 700 }}>{show ? "Hide" : "Show"}</button>)}
          {error && <div style={{ fontSize: 13, color: "#F09A8C" }}>{error}</div>}
          <button type="submit" disabled={busy} className="white press" style={{ height: 54, borderRadius: 27, fontSize: 17, fontWeight: 700, marginTop: 6 }}>{busy ? "Signing in" : "Sign in"}</button>
          <button type="button" onClick={onSkip} className="dim" style={{ fontSize: 14, fontWeight: 700, height: 36 }}>Not now, use ZYX without an account</button>
          <div className="down dim" style={{ borderRadius: 16, padding: "12px 16px", fontSize: 12, lineHeight: 1.45 }}>Your password goes only to the ZYX server. This PC keeps a sign-in token, never the password.</div>
        </div>
      </form>
    </div>
  );
}
