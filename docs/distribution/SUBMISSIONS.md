# Store submission texts

Ready-to-paste texts for F-Droid, version 0.1.0 (`versionCode` 1, tag `v0.1.0`, commit `60bbb738cd852b64742e383ed9f8306e19a894c2`). The F-Droid merge request was sent from the owner's GitLab account as fdroid/fdroiddata!60564 on 2026-12-04. It was closed the same day because F-Droid requires more than 3 months of maintenance; resubmit from about 2027-01-23 with the then-current version and commit.

## Facts

- Source: https://github.com/solvaris-studio/anyweather (Apache-2.0)
- Release with the signed APK: https://github.com/solvaris-studio/anyweather/releases/tag/v0.1.0
- Package name: `io.github.drummingbird1.anyweather`
- Signing certificate SHA-256: `6a69eb5f35ff728a8990f897966fa2f7c937ee1bec84127327d880c4941422ea`
- Metadata, icon, feature graphic and screenshots: `fastlane/metadata/android/{en-US,he}`
- Dependencies: AndroidX, Compose Multiplatform, Ktor (OkHttp engine), kotlinx coroutines and serialization. Repositories: Google Maven and Maven Central only. No Google Play Services, Firebase, analytics, ads or crash reporting.
- Network services: Open-Meteo forecast, air quality and geocoding APIs (open-source server, data CC BY 4.0), and the Hebcal Shabbat API (CC BY 4.0). No account or API key.
- Permissions: `INTERNET`, `ACCESS_COARSE_LOCATION` (asked only when the user taps "Use my location").

## 1. F-Droid (merge request to fdroiddata)

Steps:
1. On GitLab, fork https://gitlab.com/fdroid/fdroiddata.
2. In the fork, create a branch named `io.github.drummingbird1.anyweather`.
3. Add the file `metadata/io.github.drummingbird1.anyweather.yml` with the content of `docs/fdroid/io.github.drummingbird1.anyweather.yml` from this repository.
4. Open a merge request to `fdroid/fdroiddata`, choose the "App inclusion" template, and fill it in with the text below.
5. Wait for the pipeline. If the build fails on their server, the log is in the merge request; bring it back here.

Merge request title:

```
New app: AnyWeather
```

Merge request description (keep the template's checklist and tick what applies):

```
AnyWeather is a free weather app in English and Hebrew. Besides the forecast
(now, 48 hours, 10 days), it gives plain daily advice: what to wear, whether
to take an umbrella, a comfortable hour for a walk or run, and whether laundry
will dry outside. Four weather models (ECMWF, ICON, GFS, UKMO) can be compared
in a chart and a table. Also air quality, dust and UV, Shabbat and holiday
times in Israel, and the last forecast kept offline.

* Source: https://github.com/solvaris-studio/anyweather (Apache-2.0)
* I am the developer.
* No proprietary dependencies: AndroidX, Compose Multiplatform, Ktor (OkHttp),
  kotlinx. Repositories: Google Maven and Maven Central only.
* Network: Open-Meteo APIs (open-source server, CC BY 4.0 data) and the
  Hebcal Shabbat API (CC BY 4.0). No tracking, no account, no API keys.
* Fastlane metadata (en-US, he) with icon, feature graphic and screenshots is
  in the repository.
* The build runs from the androidApp subdir with compileSdk 37 and
  targetSdk 36. The worker/ folder (a separate web service) is removed
  before the build.
* Updates: tags in the form v<versionName>.
```

Notes:
- F-Droid signs with its own key. The GitHub APK and the F-Droid APK cannot update each other. If wanted later, F-Droid can ship the developer-signed APK when its build is reproducible (`Binaries` and `AllowedAPKSigningKeys`); that is not requested now.
- `fdroid lint` and `fdroid build` were not run locally (the F-Droid server tools are not installed). The same Gradle build was run from `androidApp/` with no signing properties and produced `build/outputs/apk/release/androidApp-release-unsigned.apk`.

## 2. IzzyOnDroid

Not submitted (decided 2026-12-04): IzzyOnDroid moved to Codeberg and does not accept apps made with AI.
