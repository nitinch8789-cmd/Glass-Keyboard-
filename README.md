# Glass Keyboard

An early Android Input Method Editor (IME) prototype with an iOS-inspired frosted-glass theme, English QWERTY keys and a basic direct Devanagari Hindi layout.

## Prototype features
- Android IME service and setup activity
- English QWERTY text entry
- Basic direct Devanagari key entry
- Translucent glass-style key surfaces
- No INTERNET permission and no network/analytics code
- GitHub Actions workflow for building a debug APK

## Known limitations
This is a starter prototype, not a finished Gboard replacement. Hindi phonetic transliteration, predictive suggestions, autocorrect, swipe typing, emoji search, clipboard history, number/symbol pages, shift/caps behavior and full accessibility polish are not implemented. The Hindi layout is preliminary and requires redesign and testing before daily use.

## Build
Requires JDK 17, Android SDK Platform 35 and Gradle 8.9+.

```bash
gradle assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`

A GitHub Actions workflow is included at `.github/workflows/android.yml`. It builds a debug APK on pushes to `main` and uploads it as the `Glass-Keyboard-debug` artifact.

## Install and enable
1. Install the APK on your Android device.
2. Open Glass Keyboard.
3. Tap **Enable Glass Keyboard** and enable it in Android input settings.
4. Return and tap **Choose Glass Keyboard**.
5. Select Glass Keyboard in the input method picker.

Android shows a standard system warning when enabling any third-party keyboard. Review the source and permissions before enabling it.

## Privacy
The app manifest does not request the INTERNET permission. This prototype contains no network or analytics code. Typed text is sensitive; do not add telemetry or upload input content.

## License
Apache License 2.0. If code or language assets from another keyboard project are integrated later, preserve that project's license and notices.


## Build status
The repository workflow builds a debug APK on each push to `main`. Open the Actions tab to inspect the latest run and download the artifact after it succeeds.


Latest UI refresh: translucent dark glass keys, three-row QWERTY layout, Hindi toggle, shift, backspace, globe and space row. The updated APK is produced by the Android APK workflow.

Keyboard layout sizing now uses density-independent dp units to prevent the compressed keyboard shown in the Pixel screenshot.

UI refinement: compact 44dp key rows, 48dp bottom row, 34dp toolbar, softer dark glass gradients, rounded 14dp keys and reduced spacing.

Visual polish: frosted translucent keys, brighter pressed-state feedback, special-key contrast and refined toolbar chips.

Latest visual pass: premium key typography, more defined frosted glass gradients, rounded toolbar chips and improved key corner radii.

Premium visual pass: refined midnight glass palette, subtle blue accent divider, clearer special-key tint, rounded surfaces and improved typography.

New feature: dedicated numeric and symbols page toggled from ?123 / ABC.
