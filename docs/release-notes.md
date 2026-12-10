# XtraPlus 1.4.19

### Fixes & Improvements
- **Steady `1.0x` Playback During Classic Swap Ad Breaks**:
  - When custom live catch-up speeds (e.g. `0.97` / `1.03`) are configured in *Settings → Player → Buffer*, the secondary backup player used during classic Swap ad breaks now stays locked at a steady `1.0x` speed (matching Swap+), avoiding unnecessary acceleration, clock-skew speed shifts, or extra buffering on temporary backup streams.
  - Automatic buffer-driven catch-up resumes smoothly on the main player as soon as the ad break ends. Default and Stability presets remain completely unchanged.

### Install
- **Direct APK**: Download the 1.4.19 APK below and install it over the previous version — your settings and account are kept.
- **Android TV / Fire TV (Downloader app)**: Enter code **`8750269`** (or `aftv.news/8750269`) to always download the latest release automatically.
