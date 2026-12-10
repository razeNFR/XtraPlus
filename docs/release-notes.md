# XtraPlus 1.4.18

### New Features
- **On-Demand Unlisted VOD Recovery (TV & Mobile)**:
  - Open any channel's **Videos** tab and select **Recover VODs** (native header pill on Android TV, action button on the sort bar on Mobile) to list recent broadcasts tracked via `vodvod.top` and recover unlisted VODs directly in XtraPlus's video player.
  - Runs strictly on user demand with bounded parallel CDN checks and instant cancellation when closing or pressing Back, keeping idle CPU/RAM overhead at zero.
  - Recovered VODs support quality switching, your saved Default VOD quality setting, playback speed, and local resume position.
- **Mobile 9:16 Picture-in-Picture in Vertical Fullscreen Mode**:
  - When **Vertical fullscreen** mode is active on mobile, entering Picture-in-Picture (via Home swipe, auto-enter on Android 12+, or PiP controls) now automatically retains a vertical **9:16** aspect ratio instead of cropping back to 16:9, and cleanly restores the overlaid chat when returning to the app.

### Android TV Fixes
- **Smoother Live Video Previews on Android TV Home**:
  - Fixed stuttering live previews on the Home screen on lighter Android TV boxes (such as Mi Box 3 / Mali-450 GPUs), where previews lagged on Home despite playing smoothly in Following.
  - Removed Compose offscreen FBO clipping over the Home `TextureView` (replaced with native hardware `ViewOutlineProvider` rounded top corners), isolated the scrolling card title marquee onto its own graphics layer so 60fps text marquee ticks never invalidate the video layer, and guarded `setVideoTextureView` against redundant re-attachment on recomposition.

### Install
- **Direct APK**: Download the 1.4.18 APK below and install it over the previous version — your settings and account are kept.
- **Android TV / Fire TV (Downloader app)**: Enter code **`8750269`** (or `aftv.news/8750269`) to always download the latest release automatically.
