<h1 align="center">Gboard Ultra Patches</h1>

<p align="center">
  Production-grade Morphe patch bundle (<code>.mpp</code>) engineered for Gboard <code>18.5.4.993608717-release-arm64-v8a</code> — combining upgraded upstream fixes, multi-backend Frosted Glass, anti-split Clipboard Engine, and unified power-user modules.
</p>

<p align="center">
  <a href="https://github.com/Xrishna/Gboard-Ultra-Patches/releases/latest"><img alt="Latest release" src="https://img.shields.io/github/v/release/Xrishna/Gboard-Ultra-Patches?display_name=tag&label=Release&style=for-the-badge"></a>
  <a href="https://github.com/Xrishna/Gboard-Ultra-Patches/actions/workflows/release.yml"><img alt="Build & Release" src="https://img.shields.io/github/actions/workflow/status/Xrishna/Gboard-Ultra-Patches/release.yml?branch=main&label=CI%20Build&style=for-the-badge"></a>
  <a href="https://morphe.software/add-source?github=Xrishna/Gboard-Ultra-Patches"><img alt="Add to Morphe" src="https://img.shields.io/badge/Morphe-Add%20Source-00A8FF?style=for-the-badge"></a>
  <a href="https://github.com/Xrishna/Gboard-Ultra-Patches"><img alt="GitHub stars" src="https://img.shields.io/github/stars/Xrishna/Gboard-Ultra-Patches?style=social"></a>
</p>

---

## Overview

**Gboard Ultra Patches** targets **`com.google.android.inputmethod.latin` (`18.5.4.993608717-release-arm64-v8a`)** for patching via **Morphe Manager**.

This repository builds upon the foundation of [`jasonwu1994/Gboard-patches`](https://github.com/jasonwu1994/Gboard-patches) and [`morpheapp/morphe-patches-template`](https://github.com/morpheapp/morphe-patches-template) under GPL-3.0 + `NOTICE` §7c, adding upstream bug fixes verified directly against Gboard `18.5.4` DEX bytecode and a multi-phase roadmap.

> **Strict Exclusions:** This project intentionally **excludes** all *Bangla / Bengali* (`Rambler Bangla`) patches and all *Google Rambler voice-typing* patches (`Rambler voice typing`, `Rambler App Context`, `Rambler Stop After Silence`, etc.).

---

## Quick Install (Morphe Manager)

1. Install **Morphe Manager** on your Android device.
2. Add this repository as a patch source:
   - **One-tap link:** [Add source in Morphe](https://morphe.software/add-source?github=Xrishna/Gboard-Ultra-Patches)
   - **Manual URL:** `https://github.com/Xrishna/Gboard-Ultra-Patches`
3. Obtain the exact target APK:
   - Package: `com.google.android.inputmethod.latin`
   - Version: `18.5.4.993608717-release-arm64-v8a`
4. Select desired patches in Morphe Manager and patch.

---

## What Changed in `v5.0.0` (Phase 1 Fixes & Foundation)

| Component | Upgrade / Fix | Details |
| --- | --- | --- |
| **Clipboard Engine** | Entity Auto-Split Guard (`Lfqx;->c`) | New **Disable entity auto-split** toggle (default ON) keeps URLs, addresses, and phone numbers in a single raw clip instead of fragmenting them. |
| **Clipboard Proactive Bar (`#158`)** | Proactive Paste Chip Preservation (`Lfpi;->d`) + Int-Max Clamp | Fixes 32-bit `Long.intValue()` negative overflow crash in `Lfqx;->b()` when custom char limit > `Integer.MAX_VALUE`, and preserves proactive paste chips across transient `reason == 7` bar resets. |
| **Frosted Glass (`#68`, `#153`)** | Multi-Backend Pipeline (`Auto` / `Drawable` / `RenderNode` / `Window` / `Translucent`) | Prioritizes Xiaomi/HyperOS `mRenderNode.setMiBackgroundBlurPath` on MIUI/HyperOS, falls back through `Window` `FLAG_BLUR_BEHIND`, and retains translucent glass instead of disabling styling when hardware blur is blocked. |
| **Frosted Glass Header (`#157`)** | Translucent Suggestion Chips & Pills | Targets `.bg-chip-item-suggestion*`, `.suggestion-chip-color-*`, `.candidates`, `.tab.in-keyboard-header-area`, and `ProactiveSuggestionsHolderView` chips while preserving `.keytop.for-candidate-key*` stock behavior. |
| **Editor Select-All (`#146`)** | Async WebView / Compose Fallback | Falls back to `InputConnection.getExtractedText()` + `setSelection(0, len)` when `performContextMenuAction(selectAll)` does not synchronously update `getSelectedText(0)`. |
| **Long-Press Editing (`#143`)** | 3rd Placement Mode (`Chord Only`) | Adds **Alternate modifier only (keep stock accents)** alongside **First** and **Last**, keeping every key's stock diacritic/symbol popup untouched while routing `A/Z/X/C/V/Y` shortcuts via Globe-drag/modifier chord. |
| **Clean Exclusions** | Rambler & Bangla Removed | Removed all Rambler voice typing patches, DEX selectors, settings entries, and localization keys. |

---

## Included Patches

### Project-Built Features

- **Clipboard Enhancements**: Retention TTL, max clip count, preview line cap, expiry countdown & creation timestamps, `[1]` order index, custom grid columns, 1,000-char card render cap, sensitive content reveal toggle, Select All (+ Exclude Pinned) in edit mode, Disable entity auto-split, and Preserve proactive paste chip.
- **Web Clipboard**: Phone-hosted LAN portal with 4-digit pairing gate, bidirectional text & image sync, fullscreen lightbox, and Quick Settings Tile.
- **Frosted Glass**: Android 12+ multi-backend blur & transparency engine (`Auto`, `BackgroundBlurDrawable`, `OEM RenderNode`, `Window Blur Behind`, `Translucent Glass Only`), independent key & suggestion-chip transparency, and seamless navigation bar blending.
- **Long-Press Editing Shortcuts**: Select all, Undo, Copy, Cut, Paste, Redo on letter keys (**First** / **Last** / **Alternate modifier only**) + Globe-drag chord gesture + auto Select All fallback.
- **Toolbar Editing Buttons**: Select All, Copy, Cut, Paste, Forward Delete, Paste Plain Text, Home, End, Tab, Left/Right/Up/Down cursor buttons.
- **FTP Server**: Built-in phone LAN FTP server with resume support, configurable ports, read-only toggle, custom root directory, and Quick Settings Tile.
- **Custom Theme & Rboard Sync**: Import custom ZIP themes or sync official Rboard packs.
- **Swipeable Custom Top Row**: 10 customizable text and QuickJS JavaScript slots with `input`, `httpRequest`/`httpGet`/`httpPost`, and runtime limits.
- **Dictionaries & Predictions**: Version selector & load observation for HMM, Delight, NWP, Key Correction, Mozc, Grammar, Lang-id, and SAFT.
- **Incognito Mode Toggle**, **Floating Web Search**, **Custom Symbols**, **Simple Calculator**, **Swipe Down to Dismiss**, **Shift + Backspace Forward Delete**, **G Logo on Spacebar**, **Rounded Keyboard Panel**, **Latin Globe Key Ignore Interval**, **Emojis, Stickers & GIFs Tab Order**, **Backup & Restore** (settings + Gboard personal data ZIP + raw PB/XML flag store).
- **Taiwan-Focused Workflows**: **Zhuyin Slide Input**, **Zhuyin Quick Traditional/Simplified Toggle**, **Zhuyin Bottom Row Key Sizes**.

### Gboard Feature Unlocks

- **AI Writing Tools**, **Advanced Voice Typing** (standard + dictation payload detector + Traditional Chinese auto-punctuation; Rambler intentionally excluded), **Keypress Vibration Intensity Control**, **OCR / Scan Text**, **English QWERTY Up-Flick Uppercase**, **Inline Autofill Suggestions**, **Grammar Checker**, **Smart Compose / Inline Suggestions**, **Key Shape Selection**, **Use Bluetooth Microphone**, **Change Emoji Size**, **Cursor Trackpad Mode**, **Split Keyboard**, **Accessibility Layout**, **Quick Insert**, **Close Proactive Suggestions**, **Clipboard Custom Character Limit**, **Access Points Menu Style**, **Top Toolbar Item Count**, **Settings Homepage Override**, **Developer Options & Flag Editor**, **Package Rename**.

---

## Development Roadmap

- **Phase 1 (`v5.0.0`)** ✅ — Project bootstrap, `18.5.4` bindings, Rambler/Bangla exclusions, Clipboard Auto-Split & Proactive Paste fixes, Frosted Glass multi-backend + suggestion chip opacity, async Select-All fallback, 3-mode Long-Press Quick Actions, Automated CI/CD `.mpp` releases.
- **Phase 2 (`v5.1.0`)** 🚧 — Unified Non-Rambler / Non-Bangla Morphe patches (AMOLED Black theme, Monospace Code mode, Voice & Translate bypasses, Dual-Spacebar cursor swipe, Haptic curves, Telemetry killer, Tenor/Giphy GIF unlocker, Auto-Emoji).
- **Phase 3 (`v5.2.0`)** 🚧 — MiXplorer-style Super Clipboard overhaul (Pinned above Recent, platform vector icons + disk-cached favicons, regex/substring search bar, MiXplorer sort menu, smart filter chips + tracking-param stripper, drag-to-reorder, batch merge/export).
- **Phase 4 (`v5.3.0`)** 🚧 — Dedicated Telegram / HushGram Hub tab (V10 pure-code `.7z` Copy-Codec + 42 MB splitter, metadata preservation, balanced album chunker, 3-pass Bot uploader, Zero-Ban IG extractor + Intent bridge, X unroller & `t.me/iv`, Foreground Service queue dashboard, verified auto-delete).
- **Phase 5 (`v5.4.0`)** 🚧 — Biometric Clipboard Vault & OTP expiry, One-Tap Text Transforms, Dynamic Snippets, Developer Top Row, Inline Unit/Base/Currency Calculator, QR Scanner/Generator, WebSocket+Tailscale Web Clipboard, Local Webhook/Intent Action Key.
- **Phase 6** 🚧 — Conflict Matrix enforcement, Morphe `Patcher` bytecode integration tests, and full release verification.

---

## Automated GitHub Actions Build & Release

Every push to `main`, release tag `v*`, or manual dispatch runs [`.github/workflows/release.yml`](.github/workflows/release.yml):

1. Runs extension unit tests (`:extensions:extension:test`, `:extensions:calculator:test`), builds the Morphe `.mpp` bundle (`:patches:buildAndroid`), executes patcher contract & bytecode tests (`:patches:test`), and regenerates `patches-list.json` (`:patches:generatePatchesList`).
2. Extracts categorized release notes (`Added`, `Changed`, `Fixed`, `Removed`, `Enhancements`, `Upgraded Features`) from [`CHANGELOG.md`](CHANGELOG.md), syncs `patches-bundle.json`, appends SHA-256 checksums, and publishes `patches-<version>.mpp`, `patches-list.json`, and `patches-bundle.json` directly to **GitHub Releases**.

---

## License & Attribution

Released under the [GNU General Public License v3.0](LICENSE) with [NOTICE](NOTICE) (§7c compliance).
- Upstream foundation: [`jasonwu1994/Gboard-patches`](https://github.com/jasonwu1994/Gboard-patches)
- Morphe patcher template: [`morpheapp/morphe-patches-template`](https://github.com/morpheapp/morphe-patches-template)
