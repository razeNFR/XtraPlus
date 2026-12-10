# XtraPlus 1.4.18

### Live Stream & Ad-Blocker Improvements
- **Isolated Clean HTTP Client for Live Streams**:
  - Live `PlaybackAccessToken` GraphQL requests, Usher v2 master playlists, and live `.m3u8` media playlist refreshes (when using the default OkHttp stack) now use a dedicated isolated `OkHttpClient` (`CookieJar.NO_COOKIES`, `User-Agent: okhttp/4.12.0`, without `Origin`, `Referer`, `X-Device-Id`, or `Client-Integrity` headers).
  - Completely bypassed if *Client-Integrity* is manually enabled, and leaves `Cronet` / `HttpEngine`, custom proxies, stream proxies, VODs, Chat, Drops, Channel Points, Polls, and Predictions untouched.
- **Removed Random `X-Device-Id` Injection on Live Stream Tokens**:
  - Live stream playback access tokens no longer send a fresh random `X-Device-Id` header on every request, reducing unnecessary pre-roll / mid-roll ad triggers on stream startup.
- **Android Stream Client-ID Alignment (Anonymous Requests Only)**:
  - Strictly anonymous `platform=android` stream/backup/shadow requests (`autoplay`, etc.) now use the official Android mobile Client-ID (`kd1unb4b3q4t58fwlpcbzcbnm76a8fp`), while authenticated account requests keep `C.GQL_CLIENT_ID2` intact (zero HTTP 401 token mismatch risk).
- **Stream Startup & Fallback Hardening**:
  - Classic **Swap** (`web/popout`, full `av1/h265/h264` 1440p/4K support preserved) now falls back cleanly to `web/site` on token error, `forbidden`, or HTTP 403 — matching **Swap+** (`web/embed` + `avc1`).
  - Normalized channel logins to lowercase across `PlaybackAccessToken` and Usher v2 URLs, and aligned the Usher random `p` parameter to `100000..9999999`.

### Install
- **Direct APK**: Download the 1.4.18 APK below and install it over the previous version — your settings and account are kept.
- **Android TV / Fire TV (Downloader app)**: Enter code **`8750269`** (or `aftv.news/8750269`) to always download the latest release automatically.
