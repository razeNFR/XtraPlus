# XtraPlus 1.4.18

### New Features
- **Redesigned Compact & Movable Stats for Nerds Overlay (TV & Mobile)**:
  - Compact 6-line dark glass card featuring a **real-time measured FPS counter**, real **live catch-up speed** (`1.03x auto` / `0.97x auto` / `1.0x`, plus `[guard]` / `[guard Swap+]` when the buffer safety floor kicks in), **`HW` / `SW` decoder badge**, measured bitrate, clean rebuffer counter (excluding internal Swap/quality transitions), network library, and a lightweight **30-second live Buffer vs Latency sparkline** (with a dashed line at your *Buffer for playback* threshold and a subtle `Swap+ ≥3s` indicator when Swap+ boosts the floor). Zero computation when closed.
  - **Persistent ON/OFF toggle**: the HUD Stats button now clearly shows an active ON indicator (accent tint + green dot + `ON` / `OFF` tooltip) and keeps the overlay enabled across channel switches, stream reopenings, and restarts until turned off.
  - **Edge-to-Edge Long-Press Free Move**: long-press the Stats button in the player HUD to move the Stats card anywhere on screen all the way to the screen edges (D-pad arrows + OK to save on Android TV, finger drag + tap pill to save on Mobile) with saved position persistence.
- **In-Chat Prediction Display Limit & Quick Dismiss (TV & Mobile)**:
  - New 3-mode **Predictions (in chat)** setting (*Off* / *On (30s)* / *On (full voting)* — defaults to full voting, unchanged by default) in *Settings → Chat* and inside the TV player's *Chat layout* panel so long 20-minute predictions no longer block the chat when set to 30s.
  - Added a **Hide banner** button inside the TV player's *Polls & Predictions* panel to manually dismiss the current prediction banner both when chat is open and when chat is hidden (until the next prediction starts).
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
- **Live Buffer Safety Guard & Numeric Keyboards in Buffer Settings (TV & Mobile)**:
  - When custom live playback speeds (e.g. `0.97` / `1.03`) are configured under *Settings → Player → Buffer*, XtraPlus now caps automatic catch-up acceleration to `1.0x` whenever actual buffered duration drops below your configured **Buffer for playback** threshold (`2000 ms` by default, minimum `1000 ms`, automatically raised to `3000 ms` while Swap+ is active to preserve midroll headroom), and prevents Media3's internal live target offset from drifting above your configured target.
  - Default and Stability presets remain completely unchanged (`1.0x` fixed speed), and live min/max speed descriptions clearly state that empty = fixed `1.0x` with no automatic catch-up.
  - All Buffer settings fields now open a dedicated **numeric keyboard** (digits only for millisecond fields, digits + decimal point `.` with automatic comma conversion for live speeds), and Android TV edit dialogs now display each field's description hint.

### Install
- **Direct APK**: Download the 1.4.18 APK below and install it over the previous version — your settings and account are kept.
- **Android TV / Fire TV (Downloader app)**: Enter code **`8750269`** (or `aftv.news/8750269`) to always download the latest release automatically.
