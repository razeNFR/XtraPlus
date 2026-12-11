# XtraPlus 1.4.20

### Ad-Blocker & Network Improvements (Mobile & Android TV)
- **OkHttp by Default (Mobile & Android TV)**:
  - Switched the default network library to **OkHttp** for both new and existing installations (matching XtraPlus Desktop for noticeably fewer pre-roll ads compared to Cronet / HttpEngine). You can still switch back manually anytime in *Settings → Advanced → Network library*.
- **Stronger Ad Blocking & More Backup Players (Classic Swap & Swap+)**:
  - Expanded both **Classic Swap** and **Swap+** with additional anonymous backup players (including `frontpage`, anonymous `site`, `ios`, `ps5`, `channel_home_live`, `dashboard`, and `mobile_web`) plus dual Android Mobile and Android TV fallback support.
  - **Classic Swap** keeps your full stream quality untouched outside ads (1440p / HEVC / AV1) and checks backup streams in the background before switching, avoiding wasted switches onto streams that still carry ads.
- **Faster Recovery & Smarter Session Memory**:
  - Backup streams are checked faster during pre-rolls and ad breaks: the top choice is always tested alone first, then remaining candidates are checked in quick pairs of two while keeping your preferred priority intact.
  - Remembers the last working backup source during your session so the next ad break switches much faster — without ever banning other players, and automatically returning to direct Twitch streams as soon as they are ad-free again.
- **Automatic Proxy Safety Net (Last Resort)**:
  - If every direct backup player still has ads during a break, both **Classic Swap** and **Swap+** now automatically fall back to built-in ad-free HLS proxies as a last resort — even if you haven't enabled proxy mode in settings.
  - Outside of ad breaks, playback stays 100% direct from Twitch, and **Swap+** keeps seamless transitions without cuts even when the fallback proxy kicks in.
- **Faster, Ad-Free Live Previews on Android TV**:
  - Live Home and PiP previews now check your connected OkHttp stream first, open the verified preview quality directly without a double lookup, and fall back to quick pair probing of anonymous backup players when needed — eliminating slow or ad-filled previews.
- **Cleaner Account & Session Isolation**:
  - All backup ad-blocker checks now run strictly anonymously and isolated from your Twitch account cookies, integrity tokens, and main stream session.
  - Main live stream requests align more closely with XtraPlus Desktop for cleaner stream startup.

### Install
- **Direct APK**: Download the 1.4.20 APK below and install it over the previous version — your settings and account are kept.
- **Android TV / Fire TV (Downloader app)**: Enter code **`8750269`** (or `aftv.news/8750269`) to always download the latest release automatically.
