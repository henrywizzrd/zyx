## ZYX v1.4.1

A fix release for v1.4.0. Install it over v1.4.0; your library stays.

### Fixed
- **A new song no longer starts where the last one was.** On Android, tapping a song while another was playing could start the new one at the old one's second, or jump past its end and skip it.
- **Android: notifications can be allowed.** The app now asks for the permission with the first song. Before, "Allow notifications" in the phone's settings switched itself back off, and some phones showed no playback controls.
- When YouTube refuses song after song on a network, the app stops and says so instead of running through the whole queue.
- "Couldn't play" now tells you when the cause is the network giving no link.
- Albums that opened with "No songs" now open through their playlist.
- Songs played from an album page now show the artist's name.
- Downloaded songs keep their cover when the phone is offline.
- Opening a downloaded playlist no longer stalls, and long playlist pages slide in smoothly.

## ZYX v1.4.0

This version is a new install: it adds new native parts, so v1.3.0 cannot update to it from inside the app. Download and install it over the old one; your library stays.

### New
- **Two lighter styles: Dot and Material.** Dot is black and white with a pixel typeface, raised cards and pressed-in controls. Material takes its colours from the button colour you pick. Both use plain backgrounds with no blur, so they run much smoother than glass. Each has its own light and dark mode.
- **A redesigned app.** Home, Library, Feed, Search, Settings, the playlist and artist pages, the account panel and Notifications were all rebuilt: fewer cards and tags, plain covers, clearer type.
- **My Collection.** Your music as cards on a globe you can spin. Add songs and playlists, and it is saved with your account.
- **Your Museum.** A calendar of what you listened to, with each day's cover.
- **Alex.** A mascot on Home who looks around, reacts, and suggests playlists for the hour and for your country. A listening streak comes with him.
- **Live, redesigned.** A room with the cover and its progress line, chat, lyrics and queue in three panes, and a new page to open a room with its own cover.
- **Friend code.** Your code is zyx/yourname: share it, or type a friend's code to find them. You can also scan a friend's QR code, and change your username in Edit profile.
- **Opening screen.** The app opens on the ZX AL icon and fades into Home.
- **New app icons.** The default icon is now ZX AL in Teal, with light, dark and tinted looks. Wordmark icons come in two shapes and six colours, plus a first partner icon, Rainy glass by z4nex.
- **Sideways mode.** Home, Library, Search, Settings, playlists, artists, the Museum, Live and the account panel have their own two-column layouts when the phone is turned.
- **Notifications.** Follows, reposts, comments and live rooms in one page.
- **A new first-run flow.** Welcome, language, and sign in with a username or email.
- **Trending for your country,** read from each country's weekly chart, with a global chart as fallback.
- **Photo and video backgrounds** can be picked from the camera, Photos or Files.

### Better
- Audio mode is now a set of tiles: an 8D switch, the sleep timer and a stepped speed slider. A chip shows where the sound is going and opens the phone's own output picker.
- Search opens on a discover page (For you, Hot, Recent). When you tap the field, recent searches and trending songs sit side by side.
- Feed posts show the cover with the actions cut into its corner. Double tap a cover to like it.
- Autoplay skips things that are not music, and a top search result plays on its own so Autoplay can recommend what comes next.
- Popups, sheets and menus use a light frost instead of heavy glass, and pages scroll smoother.
- One motion language across the app: shared curves and springs, popups that enter without bounce.
- Glass has a solid fallback for Reduce Transparency and clearer edges for Increase Contrast.

### Fixed
- Google sign-in no longer loops back to the sign-in screen.
- Forgot password finds the account again.
- My Collection comes back after a reinstall.
- A song could keep playing with nothing controlling it after the app restarted into an update.
- Tab and Song / Feed switches no longer rebuild Home.
- Albums that failed to open now open through their playlist.
