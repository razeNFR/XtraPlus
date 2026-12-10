# XtraPlus 1.4.18

### New Features
- **On-Demand Unlisted VOD Recovery (TV & Mobile)**:
  - Open any channel's **Videos** tab and select **Recover VODs** (native header pill on Android TV, action button on the sort bar on Mobile) to list only unlisted/hidden broadcasts (VODs already published on the channel are automatically filtered out) via `vodvod.top` and play them directly in XtraPlus's video player.
  - Runs strictly on user demand with bounded parallel CDN checks and instant cancellation when closing or pressing Back, keeping idle CPU/RAM overhead at zero.
  - Recovered VODs support quality switching, your saved Default VOD quality setting, playback speed, and local resume position.
- **Mobile 9:16 Picture-in-Picture in Vertical Fullscreen Mode**:
  - When **Vertical fullscreen** mode is active on mobile, entering Picture-in-Picture (via Home swipe, auto-enter on Android 12+, or PiP controls) now automatically retains a vertical **9:16** aspect ratio instead of cropping back to 16:9, and cleanly restores the overlaid chat when returning to the app.

### Fixes & Improvements
- **Smoother Live Video Previews on Android TV Home**:
  - Fixed stuttering live previews on the Home screen on lighter Android TV boxes (such as Mi Box 3 / Mali-450 GPUs), where previews lagged on Home despite playing smoothly in Following.
  - Removed Compose offscreen FBO clipping over the Home `TextureView` (replaced with native hardware `ViewOutlineProvider` rounded top corners), isolated the scrolling card title marquee onto its own graphics layer so 60fps text marquee ticks never invalidate the video layer, and guarded `setVideoTextureView` against redundant re-attachment on recomposition.
- **Live Buffer Safety Guard for Custom Auto-Catch-Up Speeds (TV & Mobile)**:
  - When custom live playback speeds (e.g. `0.97` / `1.03`) are configured under *Settings → Player → Buffer*, XtraPlus now caps automatic catch-up acceleration to `1.0x` whenever actual buffered duration drops below your configured **Buffer for playback** threshold (`2000 ms` by default, minimum `1000 ms`), preventing Media3 from draining the live buffer to `0s` and triggering micro-rebuffers.
  - Default and Stability presets remain completely unchanged (`1.0x` fixed speed), and the live min/max speed descriptions in Buffer settings now clearly state that leaving them empty keeps fixed `1.0x` playback with no automatic catch-up.

### Install
- **Direct APK**: Download the 1.4.18 APK below and install it over the previous version — your settings and account are kept.
- **Android TV / Fire TV (Downloader app)**: Enter code **`8750269`** (or `aftv.news/8750269`) to always download the latest release automatically.
