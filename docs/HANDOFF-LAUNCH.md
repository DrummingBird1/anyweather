# Launch state and what is left for the owner (updated 2026-12-13)

## Done
- PR #1 and PR #2 merged into `main`. Repository is public (Apache-2.0). Tag `v0.1.0` and a GitHub release with the signed APK exist (the release APK was built earlier than `release/anyweather-0.1.0.apk`; both are signed with the same key, SHA-256 `6a69eb5f...1422ea`).
- Web app live (static assets, Cloudflare Workers hosting, no Worker for warnings): https://anyweather.idan062.workers.dev. The app shows "no official warnings".
- Release assets, per-store guide (`docs/distribution/README.md`), licenses, legal notes, device test log.

## Left for the owner
1. **Privacy policy**: done, operator Solvaris, contact via GitHub Issues. Replace with an email address if you prefer.
2. **Logo**: approved on 2026-12-03 (revised version: deeper sky, sun with a glow, cloud with a soft shadow). Applied to the Android icon, web icons, store icon and feature graphics.
3. **IMS warnings**: the terms were checked on 2026-12-03 and allow the relay. Deploy the Worker (`worker/README.md`; dry-run passed), set its URL in `index.html` and `anyweatherWarningsUrl`, rebuild, redeploy, and update the store texts.
4. **Domain** (optional): the web app is on a `workers.dev` address. A custom domain needs a zone in Cloudflare.
5. **F-Droid**: submitted on 2026-12-04 as fdroid/fdroiddata!60564; the pipeline passed, including the build, but a maintainer closed it the same day: apps must be maintained for more than 3 months. Resubmit from about 2027-01-23. IzzyOnDroid: skipped (it does not accept apps made with AI).
6. **Other stores** (Amazon, Samsung, Huawei, Xiaomi, Aptoide): first the Android developer verification with Google (`docs/distribution/README.md`). Amazon also asks for account identity verification. Aptoide has a draft and waits for the verification and the ownership details.
7. **Signing key**: decided on 2026-12-03: one key for every store, the existing project key (certificate SHA-256 `6a69eb5f...1422ea`). Google Play is not planned for now; if it is added later, choose Play App Signing with this same key as the app signing key, so installs from other stores stay updatable. F-Droid signs with its own key unless it publishes a reproducible build with the developer signature. Keep a backup of the keystore outside the computer: without it no store can get updates.
8. **Real phone test**: done on 2026-12-03 (Android 17), all checks passed. Hebrew keyboard search, TalkBack labels and installing the web app on the phone passed the same day. Left: TalkBack by listening (`docs/DEVICE-TESTS.md`).
