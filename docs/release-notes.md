# XtraPlus 1.4.20

### Ad-Blocker Improvements (Classic Swap & Swap+)
- **Stronger Ad Blocking & More Backup Players**:
  - Expanded both **Classic Swap** and **Swap+** with additional anonymous backup players (including `frontpage`, anonymous `site`, `ios`, `ps5`, `channel_home_live`, `dashboard`, and `mobile_web`) plus dual Android Mobile and Android TV fallback support.
  - **Classic Swap** keeps your full stream quality untouched outside ads (1440p / HEVC / AV1) and now checks backup streams in the background before switching, avoiding wasted switches onto streams that still carry ads.
- **Faster Recovery & Smarter Session Memory**:
  - Backup streams are checked faster during pre-rolls and ad breaks: the top choice is always tested alone first, then remaining candidates are checked in quick pairs of two while keeping your preferred priority intact.
  - Remembers the last working backup source during your session so the next ad break switches much faster — without ever banning other players, and automatically returning to direct Twitch streams as soon as they are ad-free again.
- **Automatic Proxy Safety Net (Last Resort)**:
  - If every direct backup player still has ads during a break, both **Classic Swap** and **Swap+** now automatically fall back to built-in ad-free HLS proxies as a last resort — even if you haven't enabled proxy mode in settings.
  - Outside of ad breaks, playback stays 100% direct from Twitch, and **Swap+** keeps seamless transitions without cuts even when the fallback proxy kicks in.
- **Cleaner Account & Session Isolation**:
  - All backup ad-blocker checks and live previews now run strictly anonymously and isolated from your Twitch account cookies, integrity tokens, and main stream session.
  - Main live stream requests now align more closely with XtraPlus Desktop for cleaner stream startup.

### Install
- **Direct APK**: Download the 1.4.20 APK below and install it over the previous version — your settings and account are kept.
- **Android TV / Fire TV (Downloader app)**: Enter code **`8750269`** (or `aftv.news/8750269`) to always download the latest release automatically.
