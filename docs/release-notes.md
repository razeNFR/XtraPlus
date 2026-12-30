# XtraPlus 1.4.30

### New Features & Improvements (Mobile)
- **Compact Chat-Only Mode (Portrait)**:
  - Switching to **Chat only** in portrait mode now collapses the empty 16:9 video area into a slim top bar (channel info, minimize, quality selector, and settings), giving almost the entire screen to chat.
  - Switching back to a video quality or rotating to landscape automatically restores the normal player size.

### Bug Fixes (TV & Mobile)
- **Live Chat in Chat-Only Mode**: Fixed live chat stalling or failing to display new messages while in **Chat only** mode (caused by automatic chat sync waiting on the stopped video player), and ensured opening a stream directly in Chat only or switching back to video works cleanly.
- **More Reliable Keep-Screen-Awake During Playback (TV)**: Reported normal playback speed (`1x`) to the TV media session on live streams (matching Multi-Stream), enabled ExoPlayer's playback wake lock (`WAKE_LOCK`), and fixed MediaPlayer on TV so it properly keeps the screen awake while playing.

### Install
- **Direct APK**: Download the 1.4.30 APK below and install it over the previous version — your settings and account are kept.
- **Android TV / Fire TV (Downloader app)**: Enter code **`8750269`** (or `aftv.news/8750269`) to always download the latest release automatically.
