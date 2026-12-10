# XtraPlus 1.4.19

### New Features
- **New "Low latency (Auto catch-up)" Buffer Preset (Mobile & Android TV)**:
  - Added a ready-to-use **Low latency (Auto catch-up)** preset in *Settings → Player → Buffer* (right below *Default*) that automatically configures `0.97x`–`1.03x` live catch-up speeds with safe buffer guards (`2.0s` standard, `3.0s` with Swap+) so you stay closer to live without manual tuning.
  - *Default* and *Stability* presets remain completely unchanged (`1.0x` fixed speed).

### Fixes & Improvements
- **Fixed VOD & DVR Chat Freezing After 1–2 Minutes (Mobile & Android TV)**:
  - Fixed an issue where replay chat on standard VODs and Live DVR rewinds would stop updating after 1 to 2 minutes until hiding and reopening the chat.
  - Replay chat now keeps loading subsequent message batches reliably and automatically recovers in the background without clearing existing messages or showing duplicates.
- **Smoother Live Previews on Android TV Home**:
  - Fixed choppy or low-framerate live video previews on the Home screen (especially on lighter Android TV boxes like Mi Box and when preview zoom is enabled), bringing the same smooth playback as in the Following tab while keeping the exact same visual look.
- **Smarter Live Speed Control, Safer Startup Buffer & Steady `1.0x` During Swap Ad Breaks**:
  - When a custom live minimum speed (e.g. `0.97`) is active in *Settings → Player → Buffer* (including via the new *Low latency* preset), playback gently slows down using your configured speed if the buffer drops too low (below `1.4s`, or `2.4s` on Swap+) to rebuild your safety buffer back to `2.0s` (`3.0s` on Swap+) before buffering occurs — with a wide calm zone at `1.0x` so speed never oscillates.
  - Auto catch-up now tracks the lowest real buffer level over the last 3 seconds instead of reacting to brief segment spikes, fixing false speed-ups and buffer drain on Swap+ and standard-latency streams.
  - Streams now start with a safer `1.5s` default startup buffer (up from `0.6s`) to avoid starting too close to empty while keeping channel switching fast (custom buffer values are untouched).
  - During classic Swap ad breaks, playback now stays at a steady `1.0x` speed (matching Swap+) instead of speeding up unnecessarily, and smoothly resumes once the ad ends.

### Install
- **Direct APK**: Download the 1.4.19 APK below and install it over the previous version — your settings and account are kept.
- **Android TV / Fire TV (Downloader app)**: Enter code **`8750269`** (or `aftv.news/8750269`) to always download the latest release automatically.
