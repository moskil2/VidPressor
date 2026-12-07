# Changelog

## 0.1.5
- The start screen no longer shows how much storage you have saved. The matching switch in
  Settings was removed.

## 0.1.4
- Smaller app: the APK is 16.4 MB instead of 25.5 MB. The full Material icon library is no longer
  bundled (the 12 icons the app needs are included directly) and an unused font was removed.
- History: "Clear history" is now a button in the bottom right corner of the history screen.

## 0.1.3
- History opens on its own full screen. Each file shows a thumbnail, its name with extension and
  the size before and after (for example 100 MB → 10 MB, -90%).
- Tap a file to show or hide its details: where the compressed file was saved, date, compression
  time, codec, quality, resolution and frame rate before and after, bitrate, audio and video
  length. The values are recorded when the compression finishes.
- Larger History button on the start screen, in the same colours as the "+" button.

## 0.1.2
- Queue: a thumbnail of each video next to its check box.
- New VidPressor wordmark in the top bar: the letters of "Pressor" get narrower, as if the word
  were being compressed.
- Sun / moon button next to the menu button switches between light and dark mode.
- Language list: country flags and more compact rows.
- History: the last 100 compressions with name, size before and after, codec, quality and
  resolution. Kept only on the phone; "Clear history" removes it.

## 0.1.1
- The language button shows the flag of the current language's country.

## 0.1.0
- Language button next to the settings gear: choose from 20 languages. New: Dutch, French, Hindi,
  Indonesian, Italian, Polish, Thai, Turkish, Ukrainian and Vietnamese. Without a choice the app
  follows the phone's language.
- Light mode (Settings, Appearance), kept after closing the app.
- Arabic: the VidPressor name is always written left to right and the arrows are mirrored.
- Queue texts that were still in English are now translated in all the existing languages.

## 0.0.9
- Removed the "What's new" window.
- Removed the links to the original author's GitHub and donation page from the app. The bug
  report button now opens the VidPressor support form.
- Open source licenses: the full MIT License text of the original Compressor app is shown at the
  top.

## 0.0.8
- New 3D app icon (orange stone).

## 0.0.7
- Fixed: the settings pages (for example Presets) could not be scrolled to the bottom.

## 0.0.6
- New orange app icon, also for the install screen and the notification.
- One dark look for the whole app with the Inter font.
- Start screen: large "+" button to pick videos.
- Settings: no title and no search, same look as the side menu.

## 0.0.5
- New name: VidPressor (package `app.spotrobotics.vidpressor`).
- Side menu (hamburger, top left): version, build, contact, website, privacy policy, terms,
  copyright, device and codec information, open source licenses.
- Settings stay behind the gear (top right) with new icons.

## 0.0.4
- Queue: select files with check boxes ("All" selects every file), fold and unfold each file.
- Quality preset, size preset and "Start all" for all selected files at once. Files that would
  get larger than the original are skipped.

## 0.0.3
- Each file in the queue shows the estimated new size and has quick High / Medium / Low and
  target size buttons. Tap the file name to open all settings.

## 0.0.2
- Fixed: on Android 15 and newer the app closed after choosing the quality.

## 0.0.1
- Compression queue: pick several videos at once (or share them from the gallery), set each one
  up and compress them one after another, also in the background with a progress notification.
- Finished files are saved automatically; a file larger than the original is saved only on
  request.
