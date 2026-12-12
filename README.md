<p align="center">
  <img src="assets/logo.png" width="120" alt="VidPressor icon" />
</p>

<h1 align="center">VidPressor</h1>

VidPressor is a free video compressor for Android that works fully offline and has no limits. It
makes video files smaller, so they fit in a message, an e-mail or your phone's storage. No ads, no
account, no tracking.

**[Get it on Google Play](https://play.google.com/store/apps/details?id=app.spotrobotics.vidpressor)**

## Features

- Compress a video to a chosen quality (High, Medium, Low) or a target size, for example 25 MB for e-mail
- Quality presets (High, Medium, Low) you can edit to your liking
- Target size presets, for example 25 MB for e-mail, and your own sizes
- Video settings: codec, resolution and framerate
- Audio settings: bitrate, volume, or remove the audio track
- File name builder: put the original name, date, resolution, preset and more in the new file name
- Save automatically to Photos (Movies/VidPressor) or to a folder you choose, or share right away
- Option: compress several videos in one queue, also in the background
- Thumbnails of the videos in the queue
- History of the last 100 compressions: size before and after, where the file was saved,
  compression time and settings, kept only on the phone
- Light and dark mode, switched with one tap
- Device and codec information, with workarounds for devices with known encoder issues
- Available in 20 languages: English, Arabic, Chinese (Simplified and Traditional), Dutch, French,
  German, Hindi, Indonesian, Italian, Japanese, Korean, Polish, Portuguese (Brazil), Russian,
  Spanish, Thai, Turkish, Ukrainian and Vietnamese

## Screenshots

| Start | Queue | File settings |
|---|---|---|
| <img src="screenshots/main.jpg" width="200" alt="Start screen" /> | <img src="screenshots/queue.jpg" width="200" alt="Queue" /> | <img src="screenshots/file-settings.jpg" width="200" alt="File settings" /> |

| Compressing | Menu | Settings |
|---|---|---|
| <img src="screenshots/compressing.jpg" width="200" alt="Compressing" /> | <img src="screenshots/menu.jpg" width="200" alt="Menu" /> | <img src="screenshots/settings.jpg" width="200" alt="Settings" /> |

| History | History details |
|---|---|
| <img src="screenshots/history.jpg" width="200" alt="Compression history" /> | <img src="screenshots/history-details.jpg" width="200" alt="Details of one file in the history" /> |

## Download

Get it on Google Play: https://play.google.com/store/apps/details?id=app.spotrobotics.vidpressor

## Privacy

VidPressor has no internet permission. It only opens the videos you pick, and the compressed
files and settings stay on your device. Nothing is collected or sent anywhere.

## Requirements

Android 7.0 or higher.

## Changes

See the [changelog at the bottom of this page](#changelog) or [CHANGELOG.md](CHANGELOG.md).

## Based on Compressor

VidPressor is based on [Compressor](https://github.com/JoshAtticus/Compressor) by JoshAtticus,
licensed under the MIT License (see [LICENSE-MIT](LICENSE-MIT)). VidPressor adds the compression
queue, a new look and its own name and icon, and removes everything that needs the internet.

## Disclaimer

VidPressor is provided "as is", without any warranty. The author accepts no liability for any
damage resulting from the use of the app - you use it at your own risk. You are responsible for
having the right to process the videos you compress.

## License

© 2026 Tomasz Pieczara. VidPressor is free software, licensed under the
[GNU General Public License v3.0](LICENSE). The original Compressor code keeps its MIT License
notice ([LICENSE-MIT](LICENSE-MIT)).

## Contact

Bugs, ideas and questions: [Issues](../../issues) or the form at
[spotrobotics.app/support](https://spotrobotics.app/support/).

## Changelog

### 0.1.5
- The start screen no longer shows how much storage you have saved. The matching switch in
  Settings was removed.

### 0.1.4
- Smaller app: the APK is 16.4 MB instead of 25.5 MB. The full Material icon library is no longer
  bundled (the 12 icons the app needs are included directly) and an unused font was removed.
- History: "Clear history" is now a button in the bottom right corner of the history screen.

### 0.1.3
- History opens on its own full screen. Each file shows a thumbnail, its name with extension and
  the size before and after (for example 100 MB → 10 MB, -90%).
- Tap a file to show or hide its details: where the compressed file was saved, date, compression
  time, codec, quality, resolution and frame rate before and after, bitrate, audio and video
  length. The values are recorded when the compression finishes.
- Larger History button on the start screen, in the same colours as the "+" button.

### 0.1.2
- Queue: a thumbnail of each video next to its check box.
- New VidPressor wordmark in the top bar: the letters of "Pressor" get narrower, as if the word
  were being compressed.
- Sun / moon button next to the menu button switches between light and dark mode.
- Language list: country flags and more compact rows.
- History: the last 100 compressions with name, size before and after, codec, quality and
  resolution. Kept only on the phone; "Clear history" removes it.

### 0.1.1
- The language button shows the flag of the current language's country.

### 0.1.0
- Language button next to the settings gear: choose from 20 languages. New: Dutch, French, Hindi,
  Indonesian, Italian, Polish, Thai, Turkish, Ukrainian and Vietnamese. Without a choice the app
  follows the phone's language.
- Light mode (Settings, Appearance), kept after closing the app.
- Arabic: the VidPressor name is always written left to right and the arrows are mirrored.
- Queue texts that were still in English are now translated in all the existing languages.

### 0.0.9
- Removed the "What's new" window.
- Removed the links to the original author's GitHub and donation page from the app. The bug
  report button now opens the VidPressor support form.
- Open source licenses: the full MIT License text of the original Compressor app is shown at the
  top.

### 0.0.8
- New 3D app icon (orange stone).

### 0.0.7
- Fixed: the settings pages (for example Presets) could not be scrolled to the bottom.

### 0.0.6
- New orange app icon, also for the install screen and the notification.
- One dark look for the whole app with the Inter font.
- Start screen: large "+" button to pick videos.
- Settings: no title and no search, same look as the side menu.

### 0.0.5
- New name: VidPressor (package `app.spotrobotics.vidpressor`).
- Side menu (hamburger, top left): version, build, contact, website, privacy policy, terms,
  copyright, device and codec information, open source licenses.
- Settings stay behind the gear (top right) with new icons.

### 0.0.4
- Queue: select files with check boxes ("All" selects every file), fold and unfold each file.
- Quality preset, size preset and "Start all" for all selected files at once. Files that would
  get larger than the original are skipped.

### 0.0.3
- Each file in the queue shows the estimated new size and has quick High / Medium / Low and
  target size buttons. Tap the file name to open all settings.

### 0.0.2
- Fixed: on Android 15 and newer the app closed after choosing the quality.

### 0.0.1
- Compression queue: pick several videos at once (or share them from the gallery), set each one
  up and compress them one after another, also in the background with a progress notification.
- Finished files are saved automatically; a file larger than the original is saved only on
  request.
