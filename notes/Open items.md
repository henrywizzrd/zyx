# Open items

- When v1.4.1 is released, and whether Lab's newer work (Wrap, SoundCloud import, glass) goes into it.
- Supabase organization over the free quota (egress, logs, storage) with a grace period to 2027-01-13; database 433 of 500 MB. Upgrade or trim is the owner's call.
- Cause of the 2026-12-19 Supabase outage is unknown.
- What happens to people who installed the old ZYX Beta app.
- Glass for all on iOS: check Search, Live and Settings on the phone after `84f9961`; measure fps with every tab kept live; test whether hidden tabs can be frozen again without losing the glass.
- Library redesign from the approved mock: not built yet. Where the old Profile tab's posts go is undecided (Posts chip dropped for now).
- Concert hall: add a "Classic" level with the old plain hall sound, or not.
- Donation row 8 ("Bao dung"): is that the sender's name.
- Santa and the reindeer: on hold, not in the app.
- To check on a phone: the first speed change after `b6a03951`; Frame player (a pull that starts on a button must not press it, the sung line centred, smoothness on Android, turning the phone with the lyrics open); the theme shelf (swipe, snapping on Android, the pause when a style is put on); the Fireplace door on a real Android phone.
- Whether to log what the app was doing at each JS stall (about 60% of the stalled time has no known cause).
- Supabase stopped taking connections on 2026-12-23 at 00:53 (every request failed; even a size query took 15 s just before). A restart from the dashboard at 01:39 brought it back. Cause not known; the second time after 2026-12-19.
- An Android client that is in no branch of this repo writes a `native` part into `library_backups` (10 accounts). Ask the owner whose it is.
- Rotation and song change still redraw a lot; next targets for lag. A log from a real Android phone is wanted.
- Haze on a real phone: blur strength on iOS, cost of the live dock blur on Android 12+. No photo or video background in it yet.
- Android: compare a log from the owner's S21 FE before and after the two-step opening. Next if it helps: the same for tab switches.
- Side-by-side slide: read the `open page` and tab-change lines of a log from the owner's iPhone after `71cb170d`; not measured on a phone yet.
