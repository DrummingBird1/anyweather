# Device test log (2026-12-02)

| Check | Result |
|---|---|
| Unit tests, lintDebug, assembleRelease, web distribution | Passed (JDK 21) |
| Release APK signature (apksigner) | Valid, owner's upload key |
| Release APK on emulator API 36.1: install, launch, place search, live forecast for Tel Aviv, no crash in logcat | Passed |
| Permissions in the APK | Only INTERNET and ACCESS_COARSE_LOCATION |
| Native libraries | arm64-v8a, armeabi-v7a, x86, x86_64 (universal APK) |
| `wrangler deploy --dry-run` for the Worker | Passed (7.8 KiB, no bindings) |
| Earlier (STAGE5): browser mobile view, offline PWA in Edge, reduced motion, location providers on emulator | Passed |

## Not tested (no device or tool available)
Physical Android phone, API 26 device, TalkBack, Safari and iOS, PWA install on a phone, service-worker update from an older version, Huawei and other non-Google devices, Lighthouse, F-Droid server build (`fdroid build`), Shabbat times on screen for `Asia/Hebron`.

## Suggested manual pass on a real phone (about 15 minutes)
1. Install the APK. Open it, tap "Use my location", allow approximate location, check the forecast matches your place.
2. Switch Hebrew and English; check the layout is right-to-left in Hebrew.
3. Turn airplane mode on and reopen: the last forecast shows.
4. Turn on TalkBack and move through the home screen.
5. Open the web version in Chrome, install it, open it offline.
