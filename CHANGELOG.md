# Changelog

All notable changes to this project will be documented in this file.

## [2026.08.20] - 2026-08-20

### Added

- **Complete UI/UX Overhaul**: Redesigned the entire application adhering to Material Design 3 Expressive standards with clean sentence-casing, polished typography, and high-contrast tonal surfaces.
- **Pure OLED Black Theme & Accent Presets**: Added pure black OLED mode alongside Light, Dark, and Dynamic Color (Material You), with 5 curated accent palettes (Indigo, Ocean Blue, Emerald Green, Sunset Orange, Crimson Red).
- **Segmented Format & Quality Selector**: Added `FormatPillGroup` with tabbed Video vs. Audio-only switching and interactive resolution pills displaying approximate file sizes.
- **Smart Clipboard Detection**: Contextual chip on the Home screen detecting valid media URLs from clipboard for one-tap auto-pasting and analysis.
- **Modular Playlist Inspector**: Dedicated `PlaylistCard` with in-playlist track search, custom track range filtering, select-all toggle, and batch queueing.
- **Downloads Queue Management**: Segmented filter pills with live counters (All, Active, Completed, Failed), swipe-to-delete with undo snackbar, and smooth spring-animated progress bars with live transfer speed and ETA readouts.
- **Download Details Bottom Sheet**: Modal inspection sheet with full media metadata, copyable file path, direct video playback intent launcher, and system share sheet integration.
- **Modular Settings Architecture**: Grouped elevated cards for Appearance, Downloads & Storage, Media Codecs & Formats, Account Logins, Cookies, and System Engine updates.
- **Interactive Filename Template Builder**: Dialog with clickable variable tags (`%(title)s`, `%(uploader)s`, `%(upload_date)s`, `%(id)s`, `%(ext)s`) for custom output naming.
- **Active Downloads Navigation Badge**: Dynamic counter badge on the bottom navigation bar tracking active background downloads.
- **ABI Split APKs**: Enabled split APK generation by target architectures (`arm64-v8a` and `x86_64`) to reduce package download sizes.
- **Comprehensive Login Cookies**: Merges root and subdomain-scoped cookies in WebView to fix login state validation for private media fetches.

## [2026.07.16] - 2026-07-16

### Added

- **Material 3 Settings Rework**: Grouped configuration parameters inside elevated card layouts, added inline animated selection dropdowns, and cleaned up accounting widgets.
- **Storage Access Framework (SAF) Support**: Custom download destination configuration, allowing direct write access to external folders (like SD cards) with fallback media folder handling.
- **Concurrent Downloads Scheduler**: Parallel downloader queue executing downloads in concurrent coroutines up to a user-configured limit.
- **Actionable Progress Notifications**: Aggregate progress bar notifications featuring quick actions (`PLAY` completed files, `SHARE` documents, `RETRY` failed tasks).
- **Secure YouTube Login**: Firefox Desktop User-Agent routing split inside the login WebView to bypass Google's "disallowed_useragent" blocker.
- **TikTok Login Redirect Fix**: Mobile Safari User-Agent configuration to force mobile-optimized pages, coupled with custom URI scheme overrides (`tiktok://`, `intent://`) to prevent WebView context freezes.
- **Subtitle Language Customization**: Expandable dialog setting to choose specific subtitle tracks (e.g. English, French, Spanish) or define custom codes.
- **Download Speed Limit Throttling**: Support for limiting active task speeds (Unlimited, 100 KB/s, 500 KB/s, 1 MB/s, 2 MB/s, 5 MB/s).
- **GitHub Actions Workflows**: Automatic build verification on branch pushes (`build.yml`) and automated signing + assets distribution on version tag pushes (`release.yml`).
- **Tag-based Versioning**: Automated project versionCode (number of tags + 1) and versionName (latest tag name).
