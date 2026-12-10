# XtraPlus 1.4.19

### Fixes & Improvements
- **Fixed VOD & DVR Chat Freezing After 1–2 Minutes (Mobile & Android TV)**:
  - Fixed an issue where replay chat on standard VODs and Live DVR rewinds would stop updating after 1 to 2 minutes until hiding and reopening the chat.
  - Replay chat now keeps loading subsequent message batches reliably and automatically recovers in the background without clearing existing messages or showing duplicates.
- **Smoother Live Previews on Android TV Home**:
  - Fixed choppy or low-framerate live video previews on the Home screen (especially on lighter Android TV boxes like Mi Box and when preview zoom is enabled), bringing the same smooth playback as in the Following tab while keeping the exact same visual look.
- **Smoother Playback During Swap Ad Breaks**:
  - When custom live catch-up speeds are enabled in *Settings → Player → Buffer*, playback now stays at a steady `1.0x` speed during classic Swap ad breaks (matching Swap+) instead of speeding up unnecessarily, and smoothly resumes catching up once the ad ends. Default and Stability presets are unchanged.

### Install
- **Direct APK**: Download the 1.4.19 APK below and install it over the previous version — your settings and account are kept.
- **Android TV / Fire TV (Downloader app)**: Enter code **`8750269`** (or `aftv.news/8750269`) to always download the latest release automatically.
