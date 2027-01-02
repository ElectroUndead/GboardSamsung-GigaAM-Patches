<div align="center">

<img src="patches/src/main/resources/gboard/appicon/ic_gboardsamsung_dark.png" width="96" height="96" alt="Gboard ASR" />

# Gboard ASR

**Offline & Cloud ASR (GigaAM, TinyASR, ElevenLabs, Deepgram, Groq) + Offline TTS (RuVoice/Silero v5, Piper) + Offline YDIC Dictionary + All GboardSamsung Patches**

**English** · [Русский](README.ru.md)

<p>
  <a href="https://github.com/ElectroUndead/Gboard-ASR/releases/latest"><img src="https://img.shields.io/github/v/release/ElectroUndead/Gboard-ASR?style=flat-square&label=release&color=00ACC1" alt="Latest release" /></a>
  <a href="https://boosty.to/electroundead"><img src="https://img.shields.io/badge/Support-Boosty-F15F2C?style=flat-square" alt="Boosty" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/github/license/ElectroUndead/Gboard-ASR?style=flat-square&color=green" alt="GPL-3.0" /></a>
</p>

<p>
  <a href="https://morphe.software/add-source?github=ElectroUndead/Gboard-ASR&amp;name=Gboard%20ASR"><img src="https://img.shields.io/badge/ADD%20TO%20MORPHE-1--TAP%20INSTALL-1a73e8?style=for-the-badge&amp;logo=android&amp;logoColor=white" alt="Add to Morphe — 1-Tap Install" /></a>
</p>

</div>

---

**Gboard ASR** is a Morphe patch bundle for Gboard (`18.8.3`, `arm64-v8a`) that adds fast offline and cloud speech recognition (ASR), built-in offline text-to-speech (TTS), an external offline YDIC dictionary, and the full set of `GboardSamsung` patches in the style of Samsung One UI and Keys Cafe. No root required.

## Screenshots

<p align="center">
  <img src="docs/screenshots/dictation-panel.png" width="200" alt="Dictation panel" />
  <img src="docs/screenshots/gesture-swipe-send.png" width="200" alt="Swipe left from Done to send message" />
  <img src="docs/screenshots/dictation-one-hand.png" width="200" alt="One-handed Liquid Glass dictation panel" />
  <img src="docs/screenshots/panel-gesture-zone.png" width="200" alt="Custom draggable gesture zone" />
</p>
<p align="center">
  <img src="docs/screenshots/panel-gestures.png" width="200" alt="Dictation panel Gestures tab" />
  <img src="docs/screenshots/voice-settings.png" width="200" alt="Gboard ASR settings" />
  <img src="docs/screenshots/tinyasr-packs.png" width="200" alt="TinyASR languages and packs" />
  <img src="docs/screenshots/voice-modules.png" width="200" alt="Keyboard controls and add-ons" />
</p>
<p align="center">
  <img src="docs/screenshots/tts-studio.png" width="200" alt="TTS Voice Studio" />
  <img src="docs/screenshots/tts-voices.png" width="200" alt="Offline TTS voices (RuVoice & Piper)" />
  <img src="docs/screenshots/patches-settings.png" width="200" alt="GboardSamsung Patches" />
  <img src="docs/screenshots/themes-glass.png" width="200" alt="Glass, Themes & Look" />
</p>

## Installation via Morphe Manager

Tap the button below to add **Gboard ASR** to **Morphe Manager** in one tap (toggle **Pre-release patches** on inside the source card for the `dev` beta channel):

<p>
  <a href="https://morphe.software/add-source?github=ElectroUndead/Gboard-ASR&amp;name=Gboard%20ASR"><img src="https://img.shields.io/badge/ADD%20TO%20MORPHE-1--TAP%20INSTALL-1a73e8?style=for-the-badge&amp;logo=android&amp;logoColor=white" alt="Add to Morphe — 1-Tap Install" /></a>
</p>

Or add this patch source manually in **Morphe Manager** to patch your own Gboard APK:

```text
https://raw.githubusercontent.com/ElectroUndead/Gboard-ASR/main/patches-bundle.json
```

Precompiled `.mpp` patch bundles are attached to every [GitHub Release](https://github.com/ElectroUndead/Gboard-ASR/releases). No APKs are hosted or linked in this repository.

| Patch Mode | Package Name | Behavior |
| :--- | :--- | :--- |
| **Clone (`Package Rename`)** | `gboardsamsung.com.google.android.inputmethod.latin` | Installs alongside stock Gboard as a separate keyboard (default with GboardSamsung patches). |
| **Standalone Clone (`Standalone Package Rename`)** | `gboardasr.com.google.android.inputmethod.latin` | Installs alongside stock Gboard without GboardSamsung patches. |
| **In-place (no rename patch)** | `com.google.android.inputmethod.latin` | Patches the original package name (requires uninstalling stock Gboard first). |

### Modular Gboard ASR Patches (Added on Top of GboardSamsung)

All Gboard ASR patches are independent and version-agnostic, so you can combine them with GboardSamsung patches or apply them directly onto stock Gboard:
- **`GigaAM-Dev & Cloud Voice`**: offline/cloud speech recognition (ASR) and built-in offline TTS (RuVoice/Silero v5 + Sherpa-ONNX Piper); includes the `offline_engines` option (`GigaAM + TinyASR`, `GigaAM only`, `TinyASR only`, or `Cloud only` with zero ASR `.so` overhead).
- **`Voice Spacebar Trigger`**: right-edge spacebar push-to-talk and option to hide the header microphone.
- **`External YDIC Dictionary`**: offline `.ydic` suggestion strip and autocorrect (works independently of Voice).
- **`Per-app keyboard language`**: automatically switches to your chosen keyboard language per app.
- **`iOS Emoji`**: Apple Color Emoji rendering across emoji picker, popups, keys, and suggestions (toggleable in settings).
- **`iOS Keyboard Sounds`**: built-in iOS sound pack (works both with Samsung Custom Key Sounds and standalone on stock Gboard).
- **`Disable telemetry & federated learning`** and **`Remove promotional banners`**: turns off Gboard usage telemetry / federated learning and hides in-keyboard promos.
- **`Standalone Package Rename`** (off by default): clones stock Gboard without GboardSamsung patches.

---

## Voice Input, Dictionary & Add-ons

Configured in **Gboard ASR Settings -> Gboard ASR Patches** (only installed modules are shown):

### Offline Speech Recognition (No Internet Needed)
Models are downloaded on demand inside keyboard settings so the APK stays lightweight:
- **GigaAM Multilingual v2 (GGUF, 21 languages + auto-detect, automatic punctuation & capitalization):**
  - `Q4_K_M` (~445 MB): best everyday choice for most phones (fast, lower RAM usage).
  - `Q8_0` (~795 MB): maximum accuracy for devices with 12+ GB RAM.
  - Languages: auto-detect, `ru`, `en`, `kk`, `ky`, `uz`, `be`, `tg`, `tk`, `az`, `hy`, `ka`, `ba`, `tt`, `de`, `fr`, `es`, `it`, `nl`, `pl`, `pt`, `ro`.
- **GigaAM-Dev & GigaAM-Dev 10K (GGUF):** Russian offline models via `transcribe.cpp`.
- **TinyASR (~32–36 MB):** ultra-light offline engine (`dkaraush/tinyasr@1aeee83`, v0.2.0 / TZF8) with live streaming, **43 language packs** (**38 official** `TelegramMessenger/TinyASR` packs selected by default, including standalone **English HQ** `en.tzf` with ~25% fewer errors + **5 author packs** grouped separately: `RU + IT v2` by `alesha-pro`, `RU + KK`, `RU + KK (digits)`, `RU + KY`, and `RU + UZ` by `ElectroUndead` with improved punctuation/capitalization), live search, region filters, and instant startup caching.
- **Shared folder `/sdcard/GigaAM`:** keep downloaded models across reinstalls and updates.

### Offline Text-to-Speech (TTS) & Screen Reader
Built-in offline speech synthesis with on-demand voice downloads and background playback:
- **RuVoice (Silero TTS v5, 48 kHz):** 5 natural Russian voices (`Xenia`, `Baya`, `Kseniya`, `Aidar`, `Eugene`) with n-gram stress and `ё` restoration on bundled ONNX Runtime.
- **Sherpa-ONNX (Piper VITS INT8):** 7 voice packs across Russian (`Irina`, `Dmitri`, `Ruslan`, `Denis`), Ukrainian (`uk_multi`, 3 voices), and English (`Lessac`, `Amy`).
- **System-wide integration:** selectable Android system TTS service, `Read aloud (Gboard)` / `Озвучить (Gboard)` context-menu action and Quick Settings tile, AudioFocus auto-stop, and toolbar tiles (**Read aloud**, **TTS Studio**, **Gboard Patches**) with an inline Material 3 quick menu.
- **Full-page & background playback:** `mediaPlayback` foreground service with wake lock and on-demand Accessibility screen reader (no background event logging; reads pages up to `150,000` chars / `8,000` nodes; `.m4a` export up to `25,000` chars).

### Cloud ASR Providers (Bring Your Own API Keys)
- **ElevenLabs Scribe v2**, **Deepgram Nova-3**, and **Groq Whisper v3 Turbo**.
- Built-in connection ping test to verify all configured API keys.
- One-tap fallback to stock Google voice typing anytime.

### Dictation Panel & Eyes-Free Modal Gestures

Tap the pencil icon (`✎`) or long-press the panel background to open the **4-tab inline editor** directly over the keyboard with live preview:

- **Customizable buttons (`Buttons`):** 2 rows (up to **6 buttons per row**) picked from **17 actions** (`Select`, `Copy`, `Paste`, `Clear`, `Clear all`, `Language`, `Engine`, `Field / Window`, `Newline`, `Send`, `Period / Comma`, `Delete word`, `One-hand`, `Cancel`, `Done`, `Settings`, `Read aloud`). Tap `Clear` / `Clear all` safely with a **5-second `Undo ↩`** banner.
- **Inline floating switchers:** tap the header **Engine** or **Language** pill to switch between `GigaAM`, `TinyASR`, `ElevenLabs`, `Deepgram`, `Groq`, and languages without shifting panel height; toggle `Stream` / `Tap Done` and `↑ Field` / `↓ Window` right in the top bar.
- **One-handed mode & live resizing (`Layout`):** dock left/right with a floating side rail (expand to full width, flip side, jump to size/layout), drag the **top handle** to resize height or the **inner-edge handle** to resize width (snaps to full width at `≥92%`), plus continuous width (`70–100%`), height (`75–135%`), and bottom-offset (`0–64 dp`) sliders, **4 recording indicators** (`Capsule`, `Bar`, `Aurora`, `Button`), and block toggles (`Top bar`, `Status`, `Wave`, `Timer`, `Tools row`, `Match kbd`).
- **Presets & themes (`Style`):** 4 starter presets (`Standard`, `Minimal`, `Editor`, `One-handed`), 3 surfaces (`Card`, `Liquid glass`, `Capsule`), 3 button label modes (`Auto`, `Text`, `Icons`), and 6 accents (`Theme accent`, `Red`, `Blue`, `Emerald`, `Violet`, `Amber`) with a theme-synced timer.

#### Eyes-Free Modal Gestures (`Gestures`)
Control dictation without looking at buttons — every slot, area mode, and behavior is customizable live in the inline editor:

<table>
  <thead>
    <tr>
      <th align="center" width="292">Demo</th>
      <th align="left" width="165">Gesture / Setting</th>
      <th align="left">Default / Details</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td rowspan="9" align="center" valign="middle" width="292">
        <img src="docs/screenshots/gestures-demo.webp" width="268" alt="Gboard ASR eyes-free dictation gestures demo" />
      </td>
      <td><code>← Swipe left</code></td>
      <td><strong>Done</strong> (finish &amp; insert)</td>
    </tr>
    <tr>
      <td><code>→ Swipe right</code></td>
      <td><strong>Delete word</strong></td>
    </tr>
    <tr>
      <td><code>↑ Swipe up</code></td>
      <td>Off</td>
    </tr>
    <tr>
      <td><code>↓ Swipe down</code></td>
      <td><strong>Cancel (close)</strong></td>
    </tr>
    <tr>
      <td><code>● Tap</code></td>
      <td><strong>Pause / Resume</strong></td>
    </tr>
    <tr>
      <td><code>◉ Long press</code></td>
      <td>Off</td>
    </tr>
    <tr>
      <td><strong>Area modes</strong></td>
      <td><strong><code>Center + from Done</code></strong> (waveform stage or horizontal swipe left from <code>Done</code>) · <strong><code>Custom zone</code></strong> (drag &amp; corner-resize rectangle, live <strong>Test gestures</strong>, visible or hidden border, pass-through taps outside or when <code>Tap</code> is <code>Off</code>)</td>
    </tr>
    <tr>
      <td><strong>15 actions</strong></td>
      <td><code>Done</code>, <code>Done + Send</code>, <code>Pause / Resume</code>, <code>Delete word</code>, <code>Undo clear</code>, <code>Clear dictation</code>, <code>Clear all</code>, <code>Cancel (close)</code>, <code>Copy</code>, <code>Paste</code>, <code>Newline</code>, <code>Switch language</code>, <code>Switch engine</code>, <code>Field / Window</code>, <code>Read aloud (TTS)</code>, or <code>Off</code></td>
    </tr>
    <tr>
      <td><strong>Safety &amp; feel</strong></td>
      <td>Live directional feedback pill · <strong>slide-back to cancel</strong> · <code>16 dp</code> edge-back guard · <code>28–40 dp</code> / <code>26%</code> threshold · <code>260 ms</code> cooldown · <code>220 ms</code> mount grace · 1-tap <strong>Reset gestures to default</strong></td>
    </tr>
  </tbody>
</table>

### Dictation Controls & Utilities
- **Two dictation modes:** **On "Done"** (recommended for `Multilingual v2` and cloud providers, with quick copy, edit, and provider switch) and live **Streaming** (`-> Field` direct typing without duplicates or `-> Window` preview), with a theme-synced modal timer.
- **Microphone Sensitivity (`High` / `Auto` / `Low`):** adaptive speech gate with silence-safe software gain for quiet microphones without hallucinating on background noise.
- **Right-edge spacebar push-to-talk:** hold the right side of the spacebar to dictate; release to insert text.
- **Quick-access GigaAM tile:** tap for full settings, long-press for a quick mode/provider switcher.
- Hide stock microphone icon in the top bar, auto-copy every recognized phrase to clipboard, browse dictation history, export/import all voice settings and API keys to JSON, and reset all mod settings in one tap (preserving downloaded models).
- Stock promotional banners and telemetry inside Gboard are removed.

### External Offline Dictionary (YDIC)
- Fast offline prefix and next-word suggestions plus spacebar autocorrect (tap Backspace to undo a correction) using `yandex_max_ru.ydic` (~52 MB).
- Optional toggle to hide stock Gboard suggestions while YDIC is active (keeps Gboard toolbar shortcuts intact).
- **Setup:** place `yandex_max_ru.ydic` into `/sdcard/GigaAM/` or `/sdcard/Download/` (auto-detected) or import it manually via **Gboard ASR Patches -> Add-ons & Dictionary -> Pick .ydic**.

---

## GboardSamsung Features (One UI & Keys Cafe)

Configured in **Gboard ASR Settings -> Patches**:

- **Keys Cafe Visual Effects & Sounds:** 8 keyboard background effects + 6 key color effects with custom HSV palettes (also works alongside Liquid Glass), built-in iOS keyboard sounds, custom `.zip` sound pack import, Delete hold sound/haptic repeat, and 6 smooth suggestion animations.
- **Samsung Spacebar Gestures & 2D Cursor:** 3 language-switch swipe modes, long-press 2D cursor in all directions with cursor control overlay (works cleanly inside Gboard Translate too), selected-text web search with browser picker, and toggleable `< Language >` chevrons.
- **Themes & Layout:** pure `#000000` AMOLED Black theme (including navigation bar) with Material You accents, Frosted Glass & Liquid Glass live blur with optional dense key grid, custom ZIP / Rboard theme import, key shape and panel corner radius controls, emoji size, split keyboard, top toolbar item count (3 to 8) with round chips, and swipe-down to dismiss.
- **Samsung-Style Clipboard:** keeps copied text as a single block instead of splitting links/phones/dates, 1-tap smooth clear with instant list refresh, floating Backspace in clipboard, and extended history limit.
- **Productivity Tools:** case-sensitive text shortcuts, WhatsApp Enter key (newline instead of send), 1-tap Autofill button (Bitwarden, Google, Samsung Pass), built-in calculator in the suggestion strip, long-press editing shortcuts, Incognito toggle, AI Writing Tools, grammar checker, Bluetooth mic support, full backup/restore, and 1-tap global patch reset.

---

## Building from Source

```powershell
# Build the unified Morphe patch bundle (.mpp)
.\gradlew.bat :patches:buildAndroid

# Run voice module unit tests
.\gradlew.bat :extensions:voice:test

# Patch, zipalign, and sign an APK locally
powershell -ExecutionPolicy Bypass -File .\scripts\build-apk.ps1
```

---

## Author & Support

Author of the GigaAM / Gboard ASR mod: **ElectroUndead**

- **GitHub Repository:** https://github.com/ElectroUndead/Gboard-ASR
- **GitHub Profile:** https://github.com/ElectroUndead
- **Boosty:** https://boosty.to/electroundead
- **4PDA Profile:** https://4pda.to/forum/index.php?showuser=1951052

## Credits & License

- Built on top of [vortexnode/GboardSamsung](https://github.com/vortexnode/GboardSamsung) and [jasonwu1994/Gboard-patches](https://github.com/jasonwu1994/Gboard-patches).
- Offline speech models powered by [GigaAM](https://huggingface.co/ai-babai/gigaam-multilingual-v2-gguf), `transcribe.cpp`, [TelegramMessenger/TinyASR](https://huggingface.co/TelegramMessenger/TinyASR), [dkaraush/tinyasr](https://github.com/dkaraush/tinyasr), [alesha-pro/TinyASR-RU-IT](https://huggingface.co/alesha-pro/TinyASR-RU-IT), and [ElectroUndead TinyASR](https://huggingface.co/ElectroUndead) packs (`ru-kk`, `ru-ky`, `ru-uz`).
- Offline TTS powered by **Silero TTS v5 (RuVoice)**, [k2-fsa/sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx) (Piper VITS INT8), and ONNX Runtime.
- Licensed under [GPL-3.0](LICENSE).
