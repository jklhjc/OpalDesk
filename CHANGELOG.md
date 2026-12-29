# Changelog

All notable changes to **OpalDesk** will be documented in this file.

> **Provenance**: OpalDesk (`v0.0.1+`) is an independent project forked and evolved from [duppjuzo/ExtBridge](https://github.com/duppjuzo/ExtBridge) (`v3.5.3`, MIT License). To avoid version-line pollution or signing conflicts with upstream ExtBridge, OpalDesk uses an independent package ID (`io.github.lengsukq.opaldesk`), independent runtime namespace, independent signing identity, and an independent version line starting at `v0.0.1`.

---

## [Unreleased]

- **Identity restored:** the build ships under the official application id and label again (`io.github.lengsukq.opaldesk`, `OpalDesk`), including the manifest task affinities, the bridge Binder/socket/provider names, the IME id and the daemon bootstrap package. A coexist build can no longer be installed side by side with the official one; the coexist identity has to come back as a separate build variant if it is needed again.
- **Version:** coexist line reset to 1.0.47 (versionCode 10047).

## [1.0.63] - 2026-12-29

- **Chained launches (fix):** the foreign task is now resolved from the top package and identity-checked (`taskIdentityMatches`) before anything is moved. Previously the host-package lookup returned the host's own task while the top package was already another app, so a host task could be adopted by mistake and both windows ended up showing each other's app.
- **Chained launches:** `OPALDESK_FOREIGN_TASK_SEEN` now prints `foreignTid` and `verified`; an unverified candidate is logged and left alone.
- **Recents:** the exclusion lookup accepts any `*exclude*recent*` `(int, boolean)` entry point and logs which method accepted it; the startup probe also lists `exclude` methods.

## [1.0.62] - 2026-12-29

- **Chained launches:** the Recents sweep now enumerates every task on a non-host display (`listTasksOutsideHostDisplay`), so tasks whose window already closed, and tasks a chained-launch app starts on a VirtualDisplay without owning a window, are hidden too.
- **Chained launches:** `OPALDESK_RECENTS_SWEEP swept=N` summarizes each sweep that actually cleared something.

## [1.0.61] - 2026-12-29

- **Chained launches:** the Recents sweep now covers every task on a managed display, not only the task the window owns, so sub-tasks an adopted app starts on the same VirtualDisplay are hidden too.
- **Chained launches:** after a task is cleared the daemon asks the platform to republish its Recents list (`notifyRecentsChanged`), which covers OEM launchers that cache their own copy.

## [1.0.60] - 2026-12-29

- **Chained launches:** the adopted task is now also removed from the host Recents list. An in-app launch never carried `FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS`, and reparenting alone cannot hide an existing task, so the daemon clears the Recents entry per task (`setTaskExcludeFromRecents`) right after the reparent, and re-checks it whenever a window's task changes. Honours the existing `opaldesk_exclude_recents` global switch.
- **Diagnostics:** `OPALDESK_RECENTS_API_PROBE` at daemon start lists the recents-related platform entry points; `OPALDESK_RECENTS_EXCLUDE`, `..._UNAVAILABLE` report per-task results.

## [1.0.59] - 2026-12-29

- **Chained launches:** an in-app launch (e.g. a link opened from WeChat) no longer stays inside the launching app's VirtualDisplay. The daemon now detects the foreign top task on a managed display, keeps the host window bound to its own task, and reparents the chained task into its own managed window (`moveRootTaskToDisplay`); a same-package window is reused when one is already rendering.
- **Observability:** new `OPALDESK_FOREIGN_TASK_SEEN` / `OPALDESK_FOREIGN_ADOPT_MOVE` / `OPALDESK_FOREIGN_ADOPT_WINDOW` / `OPALDESK_FOREIGN_ADOPT_ATTACH` / `OPALDESK_FOREIGN_ADOPT_SKIP` logs. Rendering, input and orientation paths are untouched.

## [1.0.57] - 2026-12-28

- **Portrait lock:** the fullscreen landscape app now gets a VirtualDisplay at the phone's native landscape resolution (primary panel real metrics) instead of the desktop canvas transposed, so shrinking the work area no longer lowers the app resolution.
- **Portrait lock:** the turned app layer fits the canvas as a whole instead of forcing a 1:1 fill, keeping the native pixel count without cropping.

## [1.0.58] - 2026-12-29

- **Keyboard follows the turned layer:** while the focused window is a self-turning fullscreen app, its VirtualDisplay keeps IME policy `LOCAL`, so the soft keyboard is rendered inside that landscape screen and turns together with the picture instead of standing upright on the phone display; the host-side keyboard is not summoned for those windows.

## [1.0.57] - 2026-12-29

- **Rotated fullscreen VD:** the app's display takes the phone's real landscape resolution (primary display metrics, transposed) instead of the canvas transposed, so a work area that differs from the panel can never quietly lower the app's pixel count; the canvas transposed spec stays as fallback.
- **Portrait lock:** the grip direction now needs 500 ms of stability before it is committed (was 300 ms).

## [1.0.56] - 2026-12-28

- **Portrait lock:** the grip direction that turns a fullscreen app layer now needs a settled reading — hysteresis around the boundary (enter landscape past ~60 degrees, leave below ~25, the middle band holds) plus a 300 ms stable window — so a wobbling hand no longer flips the picture.

## [1.0.55] - 2026-12-28

- **Portrait lock:** the fullscreen app layer follows the grip again (left landscape and right landscape turn opposite ways); the manual 90/180/270 selector is gone.

## [1.0.55] - 2026-12-28

- **Portrait lock:** the app layer now follows the grip again — left and right landscape turn opposite ways by the device orientation listener already in place — and the manual 90/180/270 picker is gone.

## [1.0.54] - 2026-12-28

- **Portrait lock:** the quarter turn applied to a fullscreen landscape app is now selectable (90 / 180 / 270, default 90) right under the portrait lock switch, so the picture can face the right way for either grip.

## [1.0.53] - 2026-12-28

- **Fix:** the rotated fullscreen app now turns the TextureView itself (fixed quarter turn) instead of the Compose layer, so ViewGroup touch inversion keeps taps and drags pixel-accurate while the picture still fills the portrait canvas without stretching.

## [1.0.52] - 2026-12-28

- **Portrait desktop lock:** with "桌面竖屏锁" on, the desktop display now stays portrait for good. A fullscreen app that asks for landscape no longer turns the host display.
- **Daemon:** new `rotateFullscreenApp` preference, pushed with the display prefs and persisted; `CompositorLayoutManager.expandedSpecLocked()` gains a "rotate the app only" branch that hands out a transposed buffer (canvas height x width); window JSON carries a `rotatedFullscreen` flag.
- **Helper:** `CompositorWindow` parses the flag; `CompositorWindowNode` lays such a fullscreen window out at its own pixel size and turns only that layer (quarter turn following the physical grip), so it fills the portrait canvas without stretching or cropping; `DesktopActivity` no longer rotates the host Activity on app requests and instead syncs the switch to the daemon.
- **Tests:** new `RotatedFullscreenOrientationTest` covers the 2400x1080 transposed buffer, the restore on leaving the app, and the unchanged 16:9 fit when the switch is off.

## [1.0.46] - 2026-12-26

- **Compositor:** a maximized window now covers the whole canvas instead of the work area, so an auto-hidden dock no longer leaves a ring of desktop around the app; a parked dock keeps its own strip.
- **Window chrome:** caption buttons gain edge-safe padding while maximized, keeping the traffic lights and the overflow menu clear of the display corner radius.
- **Fullscreen:** returning to the desktop from the fullscreen pill now only minimizes, so reopening the app from the dock restores fullscreen instead of a window.
- **Dock:** the auto-hidden dock is revealed by its handle only; the rest of the bottom edge no longer summons it.
- **Recents:** apps launched from the workspace carry `FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS` and stay out of the host Recents list (global toggle `opaldesk_exclude_recents`).

## [1.0.45] - 2026-12-24

- **Desktop:** choose portrait, landscape or system orientation; optionally retain each workspace profile's Dock placement and status bar visibility, and independently scale classic and minimalist window chrome including the DeX Settings window.
- **Display and input:** add 3:2 canvas preset, refine dual-display arrangement and wired pointer binding, correct external touch wake handling and recover interrupted display/task transitions.
- **Casting:** improve authenticated reconnect diagnostics and recent Windows device routing; add an off-by-default Labs option to try retaining a Cast connection on lock (Android 13+, subject to system permission). Apps may remain locked; unlock the phone before continuing. Mirroring follows the lock screen; screen-off is not locking.
- **Receivers:** refine remote file browsing, APK installation, settings and pairing across Android, macOS and Windows; update Android receiver and Windows/Web visual design.
- **Plugins:** existing stable catalog remains unchanged. CarPlay, ICCOA CarLink and AirPlay remain experimental; Input Lab remains beta-only.

See [v1.0.45 release notes](scripts/v1.0.45-notes.md).

## [1.0.44] - 2026-12-19

- **Desktop:** preserve the selected mode when reopening a retained workspace and keep enlarged Stage previews sharp.
- **Casting:** add isolated single-app views on Android receivers and compatible wired displays, plus phone Cast controls for third-party projection sessions.
- **Input:** add per-app right-click mapping exclusions, preserve original window ownership for physical mouse cancellation, and prevent stale clipboard paste in the IME fallback.
- **Windows:** stop redundant titlebar retries on an unchanged native outer frame; add bounded casting audio diagnostics across host and receiver.
- **Experimental:** Input Lab remains beta-only. CarPlay, ICCOA CarLink and AirPlay remain experimental; independent plugin packages are unchanged.

See [v1.0.44 release notes](scripts/v1.0.44-notes.md).

## [1.0.43] - 2026-12-17

- **Desktop:** add per-slot appearance setup, minimal window controls, Stage preview density and input refinements, and optional Android Home integration.
- **Settings:** add selective import/export, consolidate experimental settings and support ordered fallback for signed language resources.
- **Cast:** provide native macOS and Windows controls, receiver-driven DPI, custom frame-rate targets, workspace shortcuts, and improved standalone resize, transport recovery and Android diagnostics.
- **Plugins:** update Moonlight and IPv6. CarPlay, ICCOA Carlink and AirPlay remain experimental. HiCar is not included.

See [v1.0.43 release notes](scripts/v1.0.43-notes.md). Update both ends and reactivate the daemon.

## [1.0.42] - 2026-12-16

- **Desktop:** select a mode before local, cast or external startup, customize menu bar and Dock icons, and retry Save and Exit after a matching desktop reconnects.
- **Multitasking:** add adaptive Stage gestures, custom preview grids, two resizable primary panes and drag-to-close. Fix a crash when dragging the split divider.
- **Casting:** allow docking and hiding the toolbar, retain fullscreen exits and stop reconnecting after a requested DeX exit. Separate casting and companion status in the macOS and Windows dashboards.
- **Notifications and input:** retry disconnected notification listeners, link reply notifications to feedback details and fix mouse button mapping sequences.
- **Plugins:** separate stable and beta catalogs. Update the host before installing the Moonlight plugin for Host API 4.

See [v1.0.42 release notes](scripts/v1.0.42-notes.md). Update both ends and reactivate the daemon.

## [1.0.41] - 2026-12-15

- **Workspace:** introduce an independent multitasking desktop, slot-aware entry, mode-specific workspace snapshots, guarded restoration and preview management across the three desktop modes.
- **Window stability:** retain parked task groups, preserve app toolbars during handoff, reconcile display and task ownership, and isolate desktop chrome scaling from application density.
- **Activation and power:** serialize activation, verify dropped shell credentials and improve physical/simulated blackout safety.
- **Notifications:** distinguish permission from listener connectivity, add bounded reconnect attempts, recovery actions and lifecycle diagnostics.
- **Clients and maintenance:** align Android OpalCast UI and diagnostics, guard legacy toolbar APIs, improve client catalog subscriptions, cancel blocked update downloads and strengthen architecture checks.

See [v1.0.41 release notes](scripts/v1.0.41-notes.md). Update both ends and reactivate the daemon. Hardware-specific notification, display and blackout behavior requires real-device verification.

## [1.0.40] - 2026-12-13

- **Display profiles:** save desktop scale, supersampling, blackout preferences, audio bitrate and trackpad sensitivity per slot; restore them on slot selection and device matching, with migration of legacy settings.
- **OpalCast Android:** refine the receiver home and use a themed vector-icon toolbar with accessible labels and grouped controls.
- **Projection and plugins:** introduce independently versioned official CarPlay and ICCOA plugins, improve vehicle discovery and USB projection handling, and improve Moonlight discovery and plugin download routes.
- **Desktop stability:** bound external display launch retries, preserve failed orientation and task-inset cleanup records, add primary-display configuration diagnostics, and reduce passive preview capture during group switching.
- **Screen control:** fix idle simulated blackout and wake handling; improve input-device discovery, remove timed automatic wake, and keep a dismissible fallback when physical wake cannot be verified.
- **Settings and guidance:** expose local settings from the remote trackpad, improve activation FAQ, update community links and download experience.

See [v1.0.40 release notes](scripts/v1.0.40-notes.md). Update both ends and reactivate the daemon. Physical blackout, vehicle projection and device-specific display behavior still require real-device validation.

## [1.0.39] - 2026-12-12

- **Desktop and windows:** add pinned per-app render resolutions, per-window performance HUD, instance layout persistence and safer session restoration; stabilize Dock ordering and recognize native Pogo-Pin touchpads.
- **Interconnect:** consolidate companion sessions, device-scoped clipboard and file operations, persistent/resumable transfer tasks and background connections; improve cancellation and ownership across Android, macOS, Windows and Web.
- **Streaming:** retry Moonlight LAN discovery, bound video bursts, propagate codec choices and handle HELLO failures.
- **Windows:** bundle verified ADB, support portable ZIP packaging, and improve native bridge trust and session routing.
- **Trust:** bind native credentials to verified certificate identity rather than address; preserve trust on address changes; require fresh consent in pure Web sessions.
- **Activation and input:** unify UID-aware bootstrap and validate runtime storage, preserve IME composition and avoid redundant restarts.
- **Diagnostics:** capture casting usage scenarios, share diagnostics and link Android receiver feedback.
- **Plugins:** pin the official trust anchor and verify packaged hosts.

See [v1.0.39 release notes](scripts/v1.0.39-notes.md). Platform artifacts are published independently; hardware-specific behavior still requires device validation.

## [1.0.38]

- Preserve native Android motion and key events, separate remote protocol input from physical peripherals, and share guarded direct input routing between OpalCast and Moonlight.
- Improve window geometry restoration, task group transitions, external display ownership and USB transport; improve wireless listener recovery and notification reconnection.
- Improve connected-display wake and recovery, protect task migration, and allow hiding/restoring the desktop DeX Settings shortcut.
- Add opt-in AV1 beta: Android hardware encoding, Android/macOS/WebCodecs decoding, capability negotiation, sequence-header recovery, bounded codec fallback and performance diagnostics. Keep HEVC/H.264 as the default; live AV1 hardware streaming remains subject to device validation.
- Reduce Android release APK size with R8 and retain mapping files for crash diagnosis.
- Update Bridge IPC to v4 and OpalCast protocol to v2. Update both ends and reactivate the daemon after installation.
- Publish verified platform artifacts independently; failures on one platform do not block publication of the others.

See [v1.0.38 release notes](scripts/v1.0.38-notes.md). Hardware-specific input behavior remains subject to real-device validation.

## [1.0.37]

- **Official plugins:** independent signed Moonlight and IPv6 code packages, plugin center, declarative settings registration, versioned configuration and pre-release verification of public artifacts.
- **Device management:** multi-device background connections and device-scoped tools; Android verifies full certificate identities before merging connection routes and supports recovery through known alternate routes.
- **File transfers:** reserve macOS download destinations, require explicit replacement consent, use atomic no-clobber publication, and preserve Android resumable partial files after transport stalls. Android downloads time out after 120 seconds without progress rather than a fixed total duration.
- **Desktop experience:** adjustable motion speed, floating-window close shrink and glass transparency, unified close/restore preview policy, region screenshots, display information and Dock tally widgets.
- **OpalCast updates:** platform-specific stable release selection and verified downloads; bounded streaming and lifecycle cancellation on Android/macOS. Web excludes native updater commands.
- **Interaction:** preserve remote input ownership, isolate decoder generations, reuse stable-ID Android notification/transfer adapters and guard clipboard routing across Activity recreation.
- **Feedback fixes:** correct air-mouse horizontal direction and trackpad tap displacement detection; harden macOS audio startup and playback callback ownership; add bounded keyboard/mouse routing and Moonlight audio diagnostics. Device-specific reports remain subject to hardware validation.

Validation: Android and macOS Release builds and 1,380 automated tests passed (6 skipped); Android tablet installation and startup checked. Production plugin publication, native Windows build and independent multi-host hardware regression are pending.

See [plugin registration](plugins/REGISTRATION.md), [plugin publication](plugins/README.md) and [cross-client acceptance](docs/OPALCAST_UI_OPTIMIZATION_PLAN.md).

---

## [1.0.36]

Experimental Moonlight LAN streaming, native Opus and audio pacing improvements, optional external-display edge navigation, and OpalCast workspace refinements. See [v1.0.36 release notes](scripts/v1.0.36-notes.md).

## [1.0.35]

Native peripheral routing (Beta), trackpad and external input improvements, desktop setting consolidation, casting audio quality and simulated screen-off, task group fixes and optional local MCP automation. See [v1.0.35 release notes](scripts/v1.0.35-notes.md).

---

## [1.0.34] - 2026-12-06

- **Adaptive app display:** unified automatic layout, independent percentage-based app scaling, remembered display settings, and improved managed-task status-bar inset handling.
- **Desktop personalization:** configurable menu bar and Dock layouts, video wallpapers, theme schemes, native widget previews and resizing.
- **Workspace tools:** permission-scoped file shelf, file search, portable task-group templates, and linked tiled-window resizing.
- **Window and input stability:** adaptive resource scheduling, verified resize and restore, touch sequence ownership, and safer engine cleanup.
- **Cross-device connectivity:** direct IPv6 pairing, optional DDNS, and OpalCast branding across receiver platforms.

Some apps require reopening to switch between compact and expanded layouts. Device-specific display and input behavior remains subject to validation.

See the [bilingual release notes](scripts/v1.0.34-notes.md) for details.

---

## [1.0.33] - 2026-12-05

- **Stage workspace:** independent task groups, responsive rail, layout memory, split-vacancy assistance, app catalog drag and drop, and profile-slot restoration.
- **Desktop experience:** theme schemes, settings search, large rounded controls, refined window/Dock/overview motion and precision pointer controls.
- **Stability:** instance ownership checks, launch confirmation, layout and overlay policies, deferred restore, daemon storage migration, and display/input synchronization.
- **Companion clients:** Windows/macOS bootstrap compatibility, OpalCast geometry mapping, and Web input improvements.

See the [bilingual release notes](scripts/v1.0.33-notes.md) for full details and compatibility limitations.

---

## [1.0.32] - 2026-12-05

### Update reminders & stability
- Show an optional startup update reminder with a seven-day snooze and the existing verified APK download flow.
- Read actual virtual-display trust flags, guard stale Surface geometry and clean up definitively rejected fresh launches without force-stopping unrelated apps.
- Add a targeted stdin APK install fallback for system-server file-read denial and verify silent wireless activation against Binder readiness.
- Preserve Web/Windows mute across automatic HEVC fallback, release held input before disconnect, and report actual audio session ownership.
- Improve title-bar touch handling and wallpaper/audio diagnostics; add targeted regression tests. OEM-specific reports still require real-device validation.
- Publish Android host and Windows builds; Web Cast updated through GitHub Pages. Unchanged Android receiver and macOS clients remain at v1.0.31.

---

## [1.0.31] - 2026-12-03

### Stability & Optional Compatibility
- Isolate native display-power calls to protect the core daemon from OEM JNI failures.
- Improve remote session launch failure handling and standalone task placement checks.
- Preserve legacy speaker routing and add optional headset-friendly audio, pen/finger and wired-display compatibility modes.
- Improve external-display lifecycle, input focus, coordinate and scroll handling, and audio recovery journals.
- Add regression tests and preserve existing configuration defaults. OEM device validation is pending.

---

## [1.0.30] - 2026-12-02

### Desktop Workspace & Window Management
- **Desktop Menu Bar & Control Center**: Added a full desktop menu bar with app, window, and workspace actions, restored desktop entry points, and expanded Mission Control with Liquid Glass styling and reusable task layouts.
- **Window Layout & Profile Controls**: Added persisted task layout presets, richer profile configuration, per-slot display resolution policies, and controls for custom resolution, DPI, and top-bar workspace spacing.
- **Safer Workspace Geometry**: Reserved the configurable top bar and Dock areas when placing, snapping, maximizing, and restoring windows, including saved window bounds.

### External Display & Cross-Platform Polish
- **Wired Display Stability**: Improved external display fallback and lifecycle handling, with more reliable session restoration and desktop state recovery.
- **macOS Display Controls**: Refined display presets, window chrome, hover toolbar behavior, and display window sizing across fullscreen and session transitions.
- **Web Cast Toolbar & Decoder Recovery**: Improved fullscreen state reconciliation, touch toolbar reveal and dismissal, IME refocusing, and video decoder fallback handling.

---

## [1.0.29] - 2026-12-01

### IME, Stylus & Input Routing
- **Unified IME Display Policy (`ImeDisplayPolicyResolver`)**: Centralized `DisplayImePolicy` and fallback host soft-keyboard probe decisions across local DeX, wired external displays, physical keyboards, locked system IMEs (such as WeType/Gboard), and remote cast sessions.
- **Physical Keyboard Disconnect Debounce**: Added a 3-second debounce in `ExternalMouseRouter` before reacting to transient physical keyboard disconnects and refined local Display 0 mouse unpin resync.
- **Stylus, Eraser & Contact Geometry Normalization**: Added `MotionEventSanitizer` and `WindowStylusInputPolicy` to sanitize forwarded motion flags (`FLAG_CANCELED` for palm rejection), scale contact axes per display, preserve concurrent `SOURCE_TOUCHSCREEN | SOURCE_STYLUS`, and throttle `HOVER_MOVE` (16 ms) without dropping `HOVER_ENTER`/`HOVER_EXIT`.

### Desktop Experience & Cross-Platform Fullscreen
- **Drag-to-Trash Shortcut & Window Gestures**: Added a drop-to-trash zone in `DockShortcutDragHost` and `SpotlightDropFeedback` supporting unpinning from Dock, closing running windows from Dock icons, removing desktop app shortcuts, and hiding the User Guide icon, alongside refined grid placement persistence.
- **macOS & Windows Native Fullscreen Fill**: Added native macOS fullscreen toggle (`⌃⌘F`) with adaptive DeX canvas resizing on `OpalDeskMac`, and Windows Tauri v2 native fullscreen toggle (`F11` via `set_current_window_fullscreen` / `get_current_window_fullscreen`).

### Video Decoding & Encoder Compatibility
- **HEVC Main-Tier & Level Capping (`:bridge`)**: Capped H.264 High/Main at Level 5.2 and HEVC Main strictly at Main-Tier (Level 5.1) with dynamic `resolveEncoderLevelForStream` selection so 1080p/2K hardware encoders remain compatible with Windows D3D11/DXVA decoders.
- **WebCodecs Recovery & HEVC Auto-Fallback (`site/cast` + Windows)**: Added multi-tier `OpalVideoDecoder` recovery (`hw-avcc-ll` to `auto-annexb-ll`), inline keyframe SPS/PPS updates, and automatic HEVC-to-H.264 downgrade when hardware HEVC decoding fails.

---

## [1.0.28] - 2026-12-01

### Cross-Platform Input, IME & Keyboard Fixes
- **Android Local DeX & Cast Sender**: Kept physical keyboards OS-managed (no system-level `addUniqueIdAssociation` lock-in), removed `DISPLAY_IME_POLICY_HIDE` overrides, routed remote `KeyEvent`s via virtual `IInputManager` first (eliminating `/dev/uhid` churn and 120ms reader stalls), fixed `OpalDeskImeService` Mirror/Standalone yielding (`hostScreenOff` & active standalone packages) and `HIDE_OR_FINISH` emission, and synthesized clean key/button/touch releases on disconnect and DeX↔Mirror switches.
- **Android PeerCast & OpalCast Receiver**: Fixed hardware-IME focus latch, `RemoteAppPickerModal` key leaks, local daemon focus mutation, floating-window IME modality/dismissal, and ASCII commit splitting; fixed `SYS_DISCONNECT` flush ordering and moved Surface/Codec/AudioTrack teardown off the UI main thread.
- **macOS Client (`OpalDeskMac`)**: Replaced negative key-drop sets with positive pressed-key tracking and `releaseAllActiveInputs()` on focus loss/disconnect/repeat; fixed `flagsChanged` CJK modifier stickiness, `CapsLock` toggle pulses, left/right modifier disambiguation, `performKeyEquivalent`/`⌘⇧T`/popout shortcut routing, dead-key fallback, and `ClipboardSyncManager` reconnect sequence reset & echo suppression.
- **Windows / Web Client (`site/cast` + Tauri v2)**: Fixed CJK `KEY_UP` swallowing, focus-loss stuck inputs and `#imeBridge` composition deadlocks, desktop shortcut routing (`Ctrl+Alt+T/B/M/H` replacing `Alt+Shift`), simultaneous multi-touch sequencing, AltGr/`Ctrl+V` handling, and added native Win32 background text & PNG clipboard sync.

### Crash-Safe Recovery, Concurrency, Security & Cleanup
- **Android Daemon (`:bridge`)**: Added write-ahead crash recovery journals for host screen blackout, orientation compat, audio/external display overrides, and `--root-enhance` global settings; cleaned stale CDM virtual-camera associations and feed files on startup; resolved the `RemoteMediaDevicesCoordinator` ↔ `AudioStreamCapturer` AB-BA deadlock; serialized session connect/disconnect lifecycles; bounded Wi-Fi TLS `soTimeout` (`30s`/`60s` sender, `20s` receiver); offloaded clipboard I/O to a serial executor; hot-resized profile switches off engine lock; and removed retired Yuyan IME leftovers.
- **macOS Client**: Added crash-recovery journals and startup cleanup for orphaned Finder WebDAV mounts and centralized `adb forward` tunnels; removed forbidden MIUI `10021`/`SYSTEM_ALERT_WINDOW` bootstrap leftovers; scoped `MPRemoteCommandCenter` strictly to active remote media; removed blocking `writerQueue.sync` calls and moved RS-FEC/AES-GCM/CoreAudio DSP out of unfair locks; pruned retired DeX/Freeform/Dock dead code.
- **Windows Client**: Replaced `cmd /C start` with direct Win32 `ShellExecuteW` + canonicalized root & executable-extension guards; fixed standalone popout initialization order, hidden `call-hud` zombie exit and focus stealing, and added single-instance `opaldesk://` deep-link forwarding; streamed screen recordings via raw binary Tauri IPC (eliminating WebView2 OOM); hardened `adb forward`, `TlsBridgeRegistry`, PowerShell timeouts, atomic `.opalpart` downloads, and removed MIUI `10021`/`SYSTEM_ALERT_WINDOW` leftovers.

---

## [1.0.27] - 2026-11-30

### Desktop Experience & Window Management
- Refined lightweight desktop animations, window header controls and the independent DeX Settings window.
- Unified per-app DPI and top-crop controls, with live crop preview, staged DPI changes and smoother dismissal.
- Added bidirectional shortcut drag-and-drop between the desktop and Dock, plus long-press drag from Global Search. Supports duplicate removal, invalid-drop cancellation and Dock capacity protection.
- Restored widget and shortcut movement and resizing in adaptive phone/tablet layouts, with collision-aware placement and persistent grid preferences.
- Enabled long-press dragging for the built-in DeX Settings and User Guide shortcuts, keeping both protected from Dock transfers and available even when the Dock is hidden.
- Restored ordinary shortcut taps alongside long-press dragging and resolved window titles using real application labels.
- Added independent USB-C/DP wired-display rotation (0°, 90°, 180°, 270°), defaulting to 0°; support depends on the device's display implementation.
- Fixed root-to-shell process identity initialization by re-executing after the verified privilege drop, with kernel UID and AttributionSource validation to prevent ContentProvider UID mismatches.
- Improved overlay dismissal, Dock hover feedback, asynchronous icon loading, focused-window selection and Control Center state synchronization.

### Widgets & Notifications
- Refined all 12 desktop and six Dock widget types with responsive size classes and persistent display options.
- Added per-widget weather cities and temperature units, improved weather request ordering and refresh handling, and moved city selection to a separate picker.
- Added task deadlines with a future-only date/time picker and overdue indicators, configurable focus/rest durations, app-group and quick-tile ordering, note styling and calendar settings.
- Added real application icons to notification banners and the Notification Center; improved unavailable telemetry handling.

### Android Stability
- Improved window density/profile transitions and added regression coverage for widget layout, future-time validation, overlay dismissal and bidirectional shortcut transfers.
- Android host APK and daemon JAR release only; desktop clients and standalone OpalCast receiver remain unchanged.

---

## [1.0.26] - 2026-11-30

### New Features & UX Enhancements
- **Unified Global Search & App Launcher**: Merged the App Drawer directly into Global Search (`OpalSpotlightOverlay` + `UnifiedAppLauncherPanel`), removed the redundant Dock App Drawer button, and added a dedicated Notification Center bell button with unread badge on the Dock.
- **Dock-Anchored Notification Center**: Anchored `DesktopNotificationCenterPopover` to the active Dock edge (matching Control Center) instead of a fixed top-right corner.
- **Per-App Window Bounds Memory & Simplified Profiles**: Removed the manual Auto/Desktop/Portrait/Tablet profile switcher in favor of automatic per-app last window size/bounds memory (`Profile.AUTO`).
- **Streamlined Settings, Menus & Unified Modal Portal**: Simplified verbose descriptions and redundant entries across DeX Settings, Control Center, Desktop Right-Click Menu, and Global Search, and introduced `OpalModalPortal` to isolate modal stacking and back-button handling.
- **Customizable Dock Auto-Hide Delay & Widget Polish**: Added a 2–10s customizable auto-hide delay (`DockAppearancePolicy` / `DockCustomizationPrefs`), prevented premature auto-hide while scrolling bottom-bar widgets (`PointerEventPass.Initial`), and refined desktop grid shortcuts, hub carousel, and media/clock widget rendering.

### Bug Fixes & Stability
- **Fullscreen 2nd-Level Page Letterbox Fix (Android 14–17)**: Added `AppOrientationCompatHelper` using rootless AOSP `platform_compat` (`OVERRIDE_ANY_ORIENTATION_TO_USER`, `OVERRIDE_ENABLE_COMPAT_IGNORE_REQUESTED_ORIENTATION`, disabling `OVERRIDE_UNDEFINED_ORIENTATION_TO_PORTRAIT`, and `UNIVERSAL_RESIZABLE_BY_DEFAULT` on API 36+) so portrait-locked 2nd-level pages (e.g. PiliPlus video detail, WeChat, Pinduoduo) fill the full landscape VirtualDisplay without black pillarbox bars, with clean reset on daemon shutdown.
- **Stylus Companion Filter & Handwriting Palm-Rejection Fix**: Normalized injected pointer `size` in `MouseRoutingPolicy` / `PerDisplayInputRouter` (never reporting `1.0f` full-palm area, fixing dropped taps in handwriting apps like StarNote), excluded stylus companion HID mouse sub-devices (`Xiaomi Focus Pen Pro Mouse`, `S Pen`, `M-Pencil`) from `addUniqueIdAssociationByDescriptor` to stop `InputReader` churn, and debounced input topology resyncs (150ms).
- **External Display Dismiss & Permission-Denial Caching Fix**: Added `ExternalAutoLaunchTracker` (`ExternalDisplayPolicy.kt`) with launch generation tokens so exiting an external desktop never triggers async re-projection, and cached `launchDisplayId` permission-denied displays in `AndroidActivityLauncher`.
- **Media Session Auto-Recovery**: Updated `OpalMediaSessionMonitor` to re-attach and refresh active media sessions whenever Notification Listener access is granted, even if the OEM OS temporarily unbound `OpalNotificationListenerService`.
- **Quick Split-Screen Top-Bar Gap & Yuyan IME Z-Order Fix**: Aligned `:bridge` `DisplayGeometryUtil.TOP_BAR_HEIGHT_DP` to `0` to eliminate the leftover 28dp top gap in quick split-screen, and raised `OpalCompositorImeOverlay` (`zIndex(10_065f)`) above the Global Search scrim.
- **Root-Drop Supplementary Groups & OpalCast Audio/UDP Hardening**: Preserved standard shell supplementary groups (`AID_INET 3003`) on root drop (`OpalDeskDaemon` / `start_opaldesk.sh`), raised remote AAC-LC bitrate to `256 kbps`, and split/hardened `OpalCastUdpReceiver` video/audio frame buckets (2MB socket buffer, reused AES `Cipher`).

---

## [1.0.25] - 2026-11-29

### New Features & UX Enhancements
- **4-Edge Dock Positioning & Swipeable 2-Slot Dock Widgets**: Added Top/Bottom/Left/Right Dock placement, swipeable infinite-loop 2-slot Dock widgets (Perf & Power Monitor, Time & Status Pill, Battery & Fast Charge, Mini Media Controls, Time & Weather Pill, Net Speed & Refresh) configurable in the Widget Store, single Gaussian feathered soft glass desktop icon shadows, and removed the redundant Dock Back button.
- **Redesigned Exposé Overview & VSync Smooth Mouse Wheel Scrolling**: Redesigned the Liquid Glass Mission Control Exposé window switcher (`ExposeWindowSwitcher`) and added `SmoothScrollEngine` (`Choreographer` VSync exponential ease-out for mechanical mouse wheels with direct zero-latency pass-through for precision trackpads and deduplicated `hoverPrime` events).
- **Resize & Fullscreen DPI Stability**: Added `DisplayGeometryUtil.stabilizeResizeBufferSpec` across `CompositorLayoutManager` resize, maximize, fullscreen, and orientation switches to eliminate sudden 2× DPI jumps and unnecessary app density reconfigurations.

### Streaming, Input & Stability Fixes
- **OpalCast Video Stream Resilience & Anti-Corruption**: Split UDP video and audio sequence counters (`videoFrameSeqCounter` / `audioFrameSeqCounter`), expanded FEC shard limits (`MAX_DATA_SHARDS = 192`, `MAX_PARITY_SHARDS = 32`), enforced sticky TCP GOP delivery when a frame falls back off UDP, gated broken P-frame chains on UDP frame gaps and out-of-order timestamps (`lastQueuedVideoTsUs`) with automatic IDR refresh, tightened encoder GOP interval to 3s with limited color range, and removed Qualcomm `picture-order=1` / `32767` operating-rate overrides that caused macroblock corruption on tablet/car SoCs.
- **OpalCast Audio Fidelity & Jitter Resilience**: Doubled remote AAC-LC bitrate to `256 kbps` and doubled `AudioRecord` capture buffers (`AudioStreamCapturer`); added independent UDP audio sequence tracking (`lastDeliveredAudioSeq`), expanded jitter-resilient receiver `AudioTrack` ring buffers (~120ms / ≥2× `minBufferSize`) and audio frame queues (capacity 12, prefill 2, idle pause 320ms), and switched `AudioTrack` to standard media playback mode so tablets and car head-units keep native EQ/Dolby DSP without FastMixer resampling distortion.
- **Local DeX IME & Android 16 Gesture Navigation Fix**: Dispatched local DeX physical keys to the Yuyan IME companion plugin over Binder (`unpin onPause`, enforced `HIDE` policy) and preserved `Display.DEFAULT_DISPLAY` top focus when launching virtual cast `OpalDesk-Remote` so system swipe-up Recents gestures stay intact on Android 16.

---

## [1.0.24] - 2026-11-28

### New Features & UX Enhancements
- **Built-in DeX Settings App & Dock Floating Orb Mode**: Added a full responsive DeX Settings window (single-pane phone / dual-pane tablet & PC) with instant search, Dock size/style/glass customization, Floating Orb mode with edge snapping, hidden-dock space reclamation, and auto-dismissing popovers.
- **Liquid-Glass Desktop Widgets & Widget Store**: Added customizable desktop widgets (Clock + Hitokoto, Weather, System Monitor, Calendar, Quick Tiles, Media, Infinite-Loop Hub Carousel) with backdrop blur and per-slot sync.
- **Global Persisted Window Header Button Swap (All Slots)**: Added a global `AppPrefs` setting (`Swap Window Header Buttons`) accessible in both DeX Settings → Windows & Multitasking and Console Settings, swapping the left 3 traffic-light buttons with the right 5 utility buttons (mirroring Close to the outer top-right corner) across all 5 slots and fullscreen control bars.
- **Host-Side Key/Mouse Bindings, Built-in FAQ & Wireless Streaming Turbo (P0–P3)**: Added customizable key/mouse binding editor, in-app FAQ troubleshooting center, open cast bitrate selector, force phone speaker playback, portrait 4-column desktop grid, fullscreen traffic-light controls, and form-factor profile icons.

### Unified Input, Power/Thermal & Stability Fixes
- **Unified DeX Local-First IME Architecture**: Standardized soft-keyboard and hardware-keyboard routing across local DeX, external monitors, wireless casting, and `OpalCast` / macOS / Windows receivers; eliminated `FLAG_NOT_FOCUSABLE` vs `NativeImeBridgeView.showIme()` focus race and `imeDisplayId <= 0` drops.
- **Android 16 `input_timeout_no_focus` ANR Crash Fix**: Enforced `isForegroundActivityWindow = true` for `DesktopActivity` and direct-extended `ExternalDesktopActivity` so foreground Activity windows never set `FLAG_NOT_FOCUSABLE`, eliminating 5-second `Input dispatching timed out (Application does not have a focused window)` crashes.
- **Power & Thermal Optimizations**: Released LTPO/VRR adaptive downclocking in Auto FPS mode (`preferredDisplayModeId = 0`, `FRAME_RATE_COMPATIBILITY_DEFAULT`), added 45-second idle `VirtualDisplay` auto-release for minimized windows with snapshot preservation, slowed daemon background task reconciliation from 2s to 10s, throttled `ACTION_HOVER_MOVE` IPC to 60Hz (16ms), and gated 5 continuous 120Hz `rememberInfiniteTransition` widget loops & high-frequency timers.
- **Cross-Device Reliability**: Fixed vivo backlight wake restore, excluded external touchscreens from wake-monitor false triggers, prevented local search-box key-up focus theft, and fixed SwiftPM lowercased `zh-hans.lproj` localization lookup on macOS.

---

## [0.0.1] - 2026-11-22

### Brand Independence & Coexistence Isolation
- Rebranded the entire multi-platform stack to **OpalDesk**:
  - Android package ID & namespace migrated to `io.github.lengsukq.opaldesk` (`versionCode = 1`, `versionName = "0.0.1"`).
  - Daemon entry point renamed to `io.github.lengsukq.opaldesk.daemon.OpalDeskDaemon` (`opaldesk.jar`), with isolated Binder descriptor, ContentProvider authority, Intent actions, `SharedPreferences`, and `/data/local/tmp/opaldesk.*` runtime paths — enabling side-by-side coexistence with upstream `ExtBridge`.
  - macOS native Swift 6 client rebranded to `OpalDesk.app` (`io.github.lengsukq.opaldesk.mac`), using `OpalCast` wire protocol (`OPD1`), `_opaldesk._tcp` Bonjour discovery, `opaldesk_stream` USB abstract socket, and `~/Library/Application Support/OpalDesk/` trust storage.
- Redesigned cross-platform **OpalDesk** visual identity:
  - Generated new Liquid Glass / opalescent multi-pane desktop app icons across macOS (`AppIcon.icns`) and Android (`mipmap-{hdpi,xhdpi,xxhdpi,xxxhdpi}` + `mipmap-anydpi-v26` Adaptive Icon + monochrome notification vector `ic_stat_opaldesk.xml`).
- Rewrote `README.md`, `docs/USER_GUIDE.md`, `LICENSE`, and `THIRD_PARTY_NOTICES.md` with clear attribution to `duppjuzo/ExtBridge`.

### Core Platform Capabilities (Initial OpalDesk Baseline)
- **On-Device LocalDeX Mode**: Zero-copy `SurfaceView` standalone desktop directly on the Android display (`LocalDexActivity` + `LocalDexController`), supporting touch, stylus, mouse, keyboard, custom DPI, and app-icon shortcut launch.
- **Liquid Glass × Desktop Window Engine & Workbench Rail**: Rewritten Android desktop shell featuring real-time freeform window dragging/resizing, multi-slot tiling layouts, floating taskbar, quick settings, widget board, and left/top Workbench app rail with live `TaskSnapshot` previews.
- **Native macOS Client (`OpalDesk.app`)**: Pure Swift 6 / SwiftUI remote display canvas with VideoToolbox hardware decode, AudioToolbox AAC-LC playback, TLS 1.3 TOFU + 6-digit PIN pairing, USB & Wi-Fi transport, UHID/System input backends, bidirectional text/PNG clipboard sync, and file transfer.
- **Physical Type-C / HDMI Display & Enhanced Mirror Mode**: Full support for external physical monitors, 21:9 ultrawide EDID auto-fit, 4-way rotation, one-tap main-screen blackout, and customizable mirror info sidebar with AppWidgets.

### Reliability & UX Fixes (Ported from Upstream `v3.5.4`–`v3.5.5` & Extended to macOS)
- **3-Tier Wireless ADB Delivery & Toybox Compatibility**:
  - Upgraded wireless activation to **Tier 1 `adb push` → Tier 2 `adb shell cat >` stdin stream → Tier 3 multi-user/multi-split `pm path` fallback**.
  - Removed all Toybox-incompatible `unzip -tq` calls across Android `DaemonBootstrapScripts`, `start_opaldesk.sh`, and macOS `AdbDaemonBootstrapper.swift` (replaced with `PK` magic + SHA-256 + `--verify-helper`).
  - Added pure-JVM deterministic ZIP header normalization (clearing `d8` streaming `0x0008` bit) in `:bridge:dexBridgeJar` and `androidResources { noCompress += "jar" }` in `:helper`.
- **Shizuku / Sui 4th Activation Channel**:
  - Added `ShizukuBootstrap.kt` (`dev.rikka.shizuku:13.1.5`) alongside Wireless Debugging, Root, and PC ADB in a 4-tab `ActivationSheet`, with stdin jar staging, Sui root privilege drop, and optional auto-activation on launch.
- **Miuix 0.9.4 Overlay Input Cursor Fix**:
  - Added cursor-safe `OpalTextField` (backed by local `TextFieldValue` state and stale-echo deduplication) and replaced all 11 `TextField` instances across sheets, dialogs, search bars, and remote IME dock to eliminate the 1-frame cursor-jump-to-start bug.
