# Releasing

Requires JDK 21, the Android SDK, and (for signing) the four `anyweatherKeystore*` properties in `~/.gradle/gradle.properties` (never in the repository).

```bash
./gradlew :shared:testAndroidHostTest :androidApp:lintDebug :androidApp:assembleRelease :webApp:wasmJsBrowserDistribution
(cd worker && node --test)
```

1. Bump `versionCode` and `versionName` in `androidApp/build.gradle.kts`, `CurrentVersion`/`CurrentVersionCode` and the `Builds` entry in `docs/fdroid/*.yml`, add `fastlane/metadata/android/*/changelogs/<versionCode>.txt`, update `CHANGELOG.md`.
2. Build as above. APK: `androidApp/build/outputs/apk/release/androidApp-release.apk`; web: `webApp/build/dist/wasmJs/productionExecutable`.
3. Verify the signature: `apksigner verify --print-certs <apk>`.
4. Copy artifacts to `release/` and write `SHA256SUMS.txt`.
5. Tag `v<versionName>` (only with the owner's approval; pushing is the owner's decision).
6. Follow `docs/distribution/README.md`.
