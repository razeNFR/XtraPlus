# XtraPlus 1.4.17

### New Features
- **Mobile Fullscreen Portrait Mode (Shorts / TikTok Style)**:
  - Watch vertical/portrait streams (or any stream in portrait) full-screen on your phone with chat overlaid cleanly at the bottom over a dark gradient scrim, while keeping all player controls above the chat.
  - Off by default — enable the **Vertical fullscreen** button in *Settings → Player → Player buttons* and/or **Auto fullscreen for vertical streams** in *Settings → Player*.
- **Separate Default VOD Quality (TV & Mobile)**:
  - Set an independent default resolution for VODs & Clips in *Settings → Player → Default VOD quality* (defaults to *Same as live*, unchanged by default) without overwriting your saved live stream quality — ideal for watching sped-up VODs at 720p on lighter boxes.
- **TV Preview Quality Option (`160p` / `360p`)**:
  - Choose between *360p (Standard)* and *160p (Lightweight)* for Home live previews under *Settings → XtraPlus → Previews → Preview quality*.

### Multi-Stream & Android TV Fixes
- **Multi-Stream Decoder Compatibility Mode (Amlogic / Ugoos / Single-Decoder Boxes)**:
  - Fixes random freezes where all multi-stream video tiles stop on a static frame while chats keep working on boxes that struggle with multiple hardware decoders (such as Ugoos AM9 Pro).
  - Off by default (zero change for Nvidia Shield and other devices). **To enable it**: open *Settings → XtraPlus → Multi-stream quality → Decoder compatibility mode*, or toggle it directly inside the Multi-stream *Settings* panel (`Streams` tab) for an immediate reload.
  - When enabled, forces H.264 and decodes secondary streams in software (capped at `480p30` for 2–3 streams / `360p30` for 4+ streams) while keeping the primary stream hardware-decoded.
- **Favorites Live Row Fix on TV Home**:
  - Favorited channels now always appear in the *Favorites* row on Home when live, even if they are beyond the first 30 followed channels, not followed, or in Guest mode.
- **Global Android TV Background Audio Stop Fix**:
  - Added a lightweight event-driven lifecycle guard so pressing Home on Android TV with *Keep sound on leave = Never* always stops stream audio immediately — even when leaving from Settings/Login or with Android's *Don't keep activities* developer option enabled.
- **Smoother Android TV Home D-Pad Navigation**:
  - Stopped synchronous preview frame bitmaps (`getBitmap`) from blocking the main thread on every D-pad focus change (now captured only when actually opening a stream), cached repeated card shapes & gradient brushes, marked Home Compose models `@Stable`, and added `contentType` to all Home `LazyRow`s.
- **Fire TV / Fire OS 7 WebView Login Software Fallback**:
  - When a WebView renderer crash occurs on Fire OS 7 / Fire TV Stick 4K Max, XtraPlus now automatically retries once inside a fresh software-rendered WebView (`LAYER_TYPE_SOFTWARE`) loading the lighter mobile Twitch login page with full D-pad remote support before falling back to activation code login. Never triggers on devices without WebView crashes.
- **Clearer Predictions Terms Message (TV & Mobile)**:
  - If Twitch rejects a channel points wager with `MUST_ACCEPT_TOS`, XtraPlus now explains clearly that Twitch requires accepting Predictions Terms once on `twitch.tv`.

### Install
- **Direct APK**: Download the 1.4.17 APK below and install it over the previous version — your settings and account are kept.
- **Android TV / Fire TV (Downloader app)**: Enter code **`8750269`** (or `aftv.news/8750269`) to always download the latest release automatically.
