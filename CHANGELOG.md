# Torchlight Launcher Changelog

## 1.16 (build 140) — 2026-07-28

Changes since the last full public release, 1.15 (build 92).

### Android 16 readiness

- Targets Android 16 (API level 36) and compiles against API level 36.
- Updated the Android build toolchain for API 36 compatibility.
- Advanced the release version code to 140.

### Home screen and widgets

- Added an optional widget page to the right of Home with support for multiple widgets.
- Added on-page widget selection, resizing, reordering, moving, and removal.
- Added persistent widget sizing, provider-recommended sizing, and support for half-page, full-page, and larger widget heights.
- Added a configurable dock and drawer grid with 3–8 apps per row; the default remains one row of five apps.
- Added adaptive icon, folder, label, and unread-badge sizing for denser six-, seven-, and eight-column layouts.

### App drawer and organization

- Work is now an additive section: adding an app to Work no longer removes it from All.
- Added custom panels, panel visibility controls, folder workflows, sorting controls, and clearer drawer organization settings.
- Fixed the zero-row drawer option so the resting drawer can be hidden completely.
- Hidden apps no longer appear in launcher search.
- Improved drawer row snapping, font-scale-safe tile sizing, horizontal panel navigation, vertical scrolling, edge-gesture handling, and partial-drawer behavior.

### Notifications

- Added configurable short- and long-swipe actions for Notification Hub cards.
- Added an adjustable swipe split from 20/80 through 80/20; the default is View/Reply for the first 35% and Clear for the remaining 65%.
- View opens quick reply when the notification supports inline replies.
- Added a unread notification splat to app icons.
- Refined the Classic pull-down Hub with more reliable opening and closing gestures, and better performance.
- Improved modern Hub page gestures and notification-card diagonal swipe recognition.

### Sound and profiles

- Fixed Ring/Vibrate/Silent state synchronization.
- Silent now uses a launcher-managed alert mute instead of Android's silent ringer mode, preventing devices that couple silent mode to Priority DnD from enabling Do Not Disturb.
- Ring and notification streams are restored when leaving launcher-managed Silent.

### Settings and onboarding

- Rebuilt setup, the feature tour, and Settings around clearer Classic and Modern launcher styles.
- Added Simple Settings for everyday controls and a complete Advanced Settings hierarchy.
- Added dedicated Home, Drawer, Appearance, Sound, Notification Hub, Keyboard, and System settings.
- Added configurable launcher sound profiles, device-layout guidance, setup status, and improved permission explanations.

### Performance and reliability

- Reduced drawer layout and render churn during animation.
- Tuned drawer, Hub, pager, and card motion for smoother settling.
- Improved gesture exclusion on gesture-navigation devices and foldables.
- Hardened app-icon rendering during rapid launcher re-entry.
- Added repeatable drawer macrobenchmark infrastructure.

### Google Play release notes

Android 16 support is here. Work apps now remain in All, Notification Hub swipes are customizable with a new 35/65 default, and unread apps show a five-spoke red splat. Also included: hidden-app search privacy, a true zero-row drawer, DnD-safe Silent mode, configurable 3–8 app dock rows, widget-page upgrades, smoother gestures, and a redesigned Settings experience.
