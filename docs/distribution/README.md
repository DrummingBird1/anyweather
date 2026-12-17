# Distribution packages

Status 2026-12-05: F-Droid closed fdroid/fdroiddata!60564 on 2026-12-04 (the app must be maintained for more than 3 months; first commit 2026-10-23, so resubmit from about 2027-01-23). The recipe built on their pipeline. Aptoide and Amazon are waiting for the owner's identity verification. IzzyOnDroid skipped. Samsung, Huawei and Xiaomi not started.

Artifacts for version 0.1.0 (`versionCode` 1) are built into `release/` (ignored by git). Rebuild with the commands in `docs/RELEASE.md`. Checksums are in `release/SHA256SUMS.txt`.

| File | Use |
|---|---|
| `release/anyweather-0.1.0.apk` | Signed release APK (minSdk 26, arm/x86 universal). For GitHub Releases, Amazon, Samsung, Xiaomi, Aptoide, Obtainium |
| `release/anyweather-web-0.1.0.zip` | Static web build for Cloudflare Pages or any static host |
| `docs/fdroid/io.github.drummingbird1.anyweather.yml` | F-Droid build recipe (F-Droid builds and signs itself) |
| `fastlane/metadata/android/{en-US,he}` | Texts and images read by F-Droid |
| `docs/store/graphics`, `docs/store/screenshots` | Icon 512, feature graphics 1024x500, 4 phone screenshots per language, 1080x1920 |

Common data for every form (identical across stores):
- Name: `AnyWeather: Forecast & Advice` (he: `AnyWeather: מזג אוויר`). Package: `io.github.drummingbird1.anyweather`. Category: Weather. Price: free.
- Short and full descriptions: `fastlane/metadata/android/*/short_description.txt` and `full_description.txt`. Longer variants and Hebrew in `docs/store/listing.json`.
- Content rating (suggested answers): no violence, no user-generated content, no purchases, no ads, no location sharing with other users. Expected: everyone / 3+.
- Data collected by the app itself: none, no account, no analytics. Approximate location is read only after the user asks, rounded to about 1 km, and sent to Open-Meteo and (in Israel) Hebcal to get a forecast. Search text goes to Open-Meteo. Nothing is stored on a server operated by the project. All traffic is HTTPS.
- Permissions: `ACCESS_COARSE_LOCATION`, `INTERNET`. Privacy policy: `webApp/src/wasmJsMain/resources/privacy.html` (he) and `privacy-en.html`, to be hosted with the web app at `https://<host>/privacy-en.html`.
- Source: https://github.com/solvaris-studio/anyweather (license Apache-2.0). The repository is public.
- Tested on a physical Android 17 phone on 2026-12-03. Not tested: Safari/iOS (no device), TalkBack, an API 26 device (see `docs/DEVICE-TESTS.md`).

## 1. Web (first)
0. Already live without Worker: https://anyweather.idan062.workers.dev (upload of `anyweather-web-0.1.0.zip` content, Cloudflare Workers static assets).
1. Deploy the Worker (optional for the first web release; without it the app shows "no official warnings"): see `worker/README.md`. `wrangler deploy --dry-run` was run successfully (7.8 KiB, no bindings).
2. Cloudflare Pages, direct upload: create a project, upload the contents of `anyweather-web-0.1.0.zip` (unzipped). Needs a Cloudflare account.
3. Verify: opens, works offline after the first visit, `/privacy.html` and `/privacy-en.html` load, install prompt appears on Android Chrome.
4. If the Worker is deployed, set its https URL in `webApp/src/wasmJsMain/resources/index.html` (`anyweather-warnings-url` meta tag) and the Gradle property `anyweatherWarningsUrl`, rebuild, upload again, and update the "Good to know" paragraph and the screenshots.

## 2. F-Droid
Prerequisites (met): public repository, tag `v0.1.0` pushed.
Ready-to-paste merge request text and steps: `SUBMISSIONS.md`.
1. Fork https://gitlab.com/fdroid/fdroiddata, copy `docs/fdroid/io.github.drummingbird1.anyweather.yml` to `metadata/io.github.drummingbird1.anyweather.yml`.
2. Run `fdroid lint` and `fdroid build -v -l io.github.drummingbird1.anyweather` if the F-Droid server tools are installed (not run here: not installed).
3. Open a merge request titled "New app: AnyWeather". Mention: Apache-2.0, no tracking, no non-free network services beyond public weather APIs (Open-Meteo, Hebcal, GeoNames) which are anti-features-free but may be considered "NonFreeNet" by reviewers; be ready to add `AntiFeatures: NonFreeNet` if they ask.
4. Submitted as fdroid/fdroiddata!60564. A maintainer closed it on 2026-12-04: F-Droid includes only apps maintained for more than 3 months. Resubmit from about 2027-01-23 (first commit 2026-10-23), with a new merge request from the same fork branch, updated to the latest release tag and commit. The recipe keeps `compileSdk` 37: the Compose libraries require it, and the build server installs the platform itself. It removes `worker/` before the scan (that folder has a `package.json` without a lock file).
F-Droid signs with its own key. An APK signed with the project key (GitHub, other stores) cannot be updated over an F-Droid install and vice versa. Say this in the release notes.

## 3. IzzyOnDroid (skipped)
Decided on 2026-12-04 not to submit. IzzyOnDroid moved from GitLab to Codeberg, and its inclusion policy rejects apps made with AI. F-Droid covers the same audience.

## 4. GitHub Releases and Obtainium
Create release `v0.1.0`, attach `anyweather-0.1.0.apk` and `SHA256SUMS.txt`, use the text of `CHANGELOG.md`. Obtainium: add `https://github.com/solvaris-studio/anyweather` as a source. Certificate SHA-256 of the APK: `6a69eb5f35ff728a8990f897966fa2f7c937ee1bec84127327d880c4941422ea`.

## Android developer verification (Google, needed for every store outside Play)
Google requires every app installed on a certified Android device to be registered by a verified developer, wherever it comes from. Enforcement started on 2026-09-30 in Brazil, Indonesia, Singapore and Thailand for installs from a first set of stores (among them Galaxy Store and Xiaomi GetApps, which Aptoide also distributes to), and Google says it will extend to all apps on certified devices in 2027. Unregistered apps cannot be installed or updated through the normal flow there; ADB installs are not affected.
The owner does this directly with Google, once: create an account in the Android Developer Console, verify identity (official documents; an organization also needs a D-U-N-S number, which can take up to 30 business days), then register the package `io.github.drummingbird1.anyweather` with the signing certificate SHA-256 `6a69eb5f35ff728a8990f897966fa2f7c937ee1bec84127327d880c4941422ea`. Builds signed with the same key are then covered. Source: Aptoide's guide, https://docs.connect.aptoide.com/docs/android-developer-verification.

## 5. Amazon Appstore
Console: developer.amazon.com (free account). Status 2026-12-04: the owner's account exists; the console asks for account identity verification before an app can be submitted. No app has been created there yet. Upload `anyweather-0.1.0.apk`, 512x512 icon (`docs/store/graphics/icon-512.png`), screenshots (4 phone shots per language), the descriptions above. Declare: no ads, no in-app purchases, location permission with the purpose "approximate location for the forecast". Devices without Google services are supported: the app does not use Google Play Services (location uses the platform LocationManager).

## 6. Samsung Galaxy Store
Seller Portal: seller.samsungapps.com (seller registration). Upload the APK and graphics, set price free, privacy policy URL.

## 7. Huawei AppGallery
AppGallery Connect (developer verification required). The app has no GMS or HMS dependencies. Location uses the platform LocationManager; test on a Huawei device or an HMS emulator before submitting (not tested here).

## 8. Xiaomi GetApps and Aptoide
Xiaomi: developer account at global-developers (verification). Aptoide: the Aptoide Connect developer account. Both take the APK, icon, screenshots and descriptions above.
Aptoide status 2026-12-04: a draft for `io.github.drummingbird1.anyweather` exists in Aptoide Connect (no APK, no texts yet). The submission form first asks to confirm Android developer verification (above), then to request ownership of the package name: application title, privacy policy URL, support email, company legal name, website, and a social network URL.

## Checklist before pressing "submit" on any store
- [x] Logo approved on 2026-12-03 (`docs/store/graphics/icon-512.png`).

- [x] IMS terms of use checked on 2026-12-03: they allow the warnings relay, with source credit, a disclaimer and a statement that IMS is not a party to the publication.
- [x] One signing key for every store: the project key (decided 2026-12-03, see `docs/HANDOFF-LAUNCH.md`).
