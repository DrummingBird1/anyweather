# Device test log

## Build and emulator (2026-12-02)

| Check | Result |
|---|---|
| Unit tests, lintDebug, assembleRelease, web distribution | Passed (JDK 21) |
| Release APK signature (apksigner) | Valid, owner's upload key |
| Release APK on emulator API 36.1: install, launch, place search, live forecast for Tel Aviv, no crash in logcat | Passed |
| Permissions in the APK | Only INTERNET and ACCESS_COARSE_LOCATION |
| Native libraries | arm64-v8a, armeabi-v7a, x86, x86_64 (universal APK) |
| `wrangler deploy --dry-run` for the Worker | Passed (7.8 KiB, no bindings) |
| Earlier (STAGE5): browser mobile view, offline PWA in Edge, reduced motion, location providers on emulator | Passed |

## Physical phone (2026-12-03)

Samsung Galaxy SM-S936B, Android 17 (API 37), Hebrew system language. Release APK `anyweather-0.1.0.apk` (checksum matched `SHA256SUMS.txt`), driven over wireless adb. No crash for the whole run; the crash log has no AnyWeather entries.

| Check | Result |
|---|---|
| Install and first launch | Passed. Opens on "Where should we check the weather?" |
| Location denied | Passed. Shows the "no location, search manually" message, no crash |
| "Use my location" with approximate location | Passed. Forecast after about 13 seconds |
| Search "Haifa", pick it | Passed. Haifa is first, named in Hebrew, and is added to saved places |
| Now, 48 hours, 10 days, model comparison (4 models, chart, 24-hour table) | Passed |
| Daily advice, air quality, Shabbat card (times and parasha) | Passed |
| Hebrew and English | Passed. Layout flips direction; no Hebrew left on the English screens |
| System font scale 2.0 | Passed. Text wraps; nothing cut off; horizontal hour row scrolls |
| System light mode | Passed. The app keeps its sky colors (by design); text stays readable |
| Landscape | Passed. Selected place kept, no crash |
| System animations off | Passed. Sky stops moving; settings show "Motion is off because of your device settings" |
| No network (app blocked with the OEM firewall chain, since airplane mode drops wireless adb) | Passed. "No connection to the forecast source. Showing the last saved forecast." |
| Web app in Chrome on the phone: load, search Haifa, forecast | Passed |
| `/privacy.html` and `/privacy-en.html` on the live web app | Passed (307 to `/privacy` and `/privacy-en`, then 200) |
| Search with the Hebrew keyboard (Samsung Keyboard, Hebrew layout): typed "אילת" | Passed. Eilat, Southern District, Israel is the result |
| TalkBack on: accessibility tree of the home screen | Passed. Top buttons have text labels (place and update time, Cities, Refresh); weather icons have descriptions ("גשם", "מעונן"); TalkBack focuses the first button |
| Web app: install from Chrome (menu, "Install") | Passed. Installed as a WebAPK; opens standalone from the launcher, no address bar |
| Web app opened from the home screen with no network (Chrome blocked with the OEM firewall chain, then force-stopped) | Passed. Opens with the last saved forecast; Refresh shows "No connection to the forecast source. Showing the last saved forecast." |

Minor notes (not blocking):
- The current condition at the top said rain while the "now" cell of the hourly row showed cloud without rain.
- adb-injected swipes do not reach TalkBack as gestures, so moving item by item and hearing the speech was not checked.
- Chrome's install banner closed without installing on the first tap; installing from the menu worked.
- After the web app was opened offline, the header still said "updated now" for the saved forecast (it had been saved a minute earlier).

## Not tested (no device or tool available)
API 26 device, a full TalkBack pass by ear, Safari and iOS, service-worker update from an older version, Huawei and other non-Google devices, Lighthouse, F-Droid server build (`fdroid build`), Shabbat times on screen for `Asia/Hebron`.

## Left for a manual pass on a phone (about 3 minutes)
1. With TalkBack on, swipe through the home screen by hand and listen: each button says what it does, and temperatures are read with a unit.
