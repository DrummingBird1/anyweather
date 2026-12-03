# Launch state and what is left for the owner (2026-12-02)

## Done
- PR #1 and PR #2 merged into `main`. Repository is public (Apache-2.0). Tag `v0.1.0` and a GitHub release with the signed APK exist (the release APK was built earlier than `release/anyweather-0.1.0.apk`; both are signed with the same key, SHA-256 `6a69eb5f...1422ea`).
- Web app live (static assets, Cloudflare Workers hosting, no Worker for warnings): https://anyweather.idan062.workers.dev. The app shows "no official warnings".
- Release assets, per-store guide (`docs/distribution/README.md`), licenses, legal notes, device test log.

## Left for the owner
1. **Privacy policy**: done, operator Solvaris, contact via GitHub Issues. Replace with an email address if you prefer.
2. **Logo**: approve `docs/store/graphics/icon-512.png`.
3. **IMS warnings**: check the current IMS terms of use, then deploy the Worker (`worker/README.md`; dry-run passed), set its URL in `index.html` and `anyweatherWarningsUrl`, rebuild, redeploy, and update the store texts.
4. **Domain** (optional): the web app is on a `workers.dev` address. A custom domain needs a zone in Cloudflare.
5. **F-Droid and IzzyOnDroid**: submit merge request / issue as in `docs/distribution/README.md` (account on GitLab; F-Droid tools were not available to run `fdroid build` here).
6. **Other stores** (Amazon, Samsung, Huawei, Xiaomi, Aptoide): developer accounts and uploads (identity checks, sometimes fees, are yours).
7. **Signing key**: the APK uses the key created for Google Play. Decide whether to keep it for other stores.
8. **Real phone test**: done on 2026-12-03 (Android 17), all checks passed. Left: TalkBack, Hebrew keyboard search and installing the web app on a phone (`docs/DEVICE-TESTS.md`).
