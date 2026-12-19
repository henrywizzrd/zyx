# Rules

- Author every commit as `Nguyen Tyson <shyntisne@gmail.com>`. No co-author lines; no mention of AI tools.
- Everything committed (code comments, messages, notes) is in English.
- Before committing app code run `ls .env* out.png` (must print nothing). Never commit `.env*`, Expo tokens or `out.png`.
- Never commit Supabase secret or service-role keys, the database password, the Google client secret, mail passwords, signing keys or their passwords. Edge secrets (Resend, YouTube Data API key, the GitHub dispatch token) live only in Supabase.
- Supabase project `ykekybcmliysyvqfyytx`: every write goes through security-definer RPCs or service-role Edge Functions. Ask the owner before any server, database or Storage change; never touch the `lab-updates` bucket by hand.
- Diagnostic SQL over `device_logs` stays light and in small batches (it once overloaded the database).
- No new or upgraded library without the owner's approval.
- Push or build only when the owner says so.
- Never reproduce real song lyrics, artist photos or covers in mocks.
- No YouTube/Spotify/SoundCloud to file converter, nothing that saves YouTube audio as a file the user keeps, no bypass of YouTube's bot checks, no PO-token generation.
- `main` is untouched; v1.4.1 work goes to `v1.4.1` with no trigger tags.
- Never `[hotfix]`, `[release]`, `[stable]` or `[update]` without the owner's explicit permission.
- No bank account details as text anywhere in the donation UI (QR image only).
