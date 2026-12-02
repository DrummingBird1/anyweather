# What is left for the owner

Everything below needs your account, approval or judgement. Nothing was pushed, deployed, submitted or installed on a real phone.

1. **Review and merge** branch `agent/claude-launch-prep` (and the open PR #1 for `agent/claude-foundation`). Push is yours to do.
2. **Logo**: approve `docs/store/graphics/icon-512.png` (logo A). If you change it, replace the files listed in `ASSETS.md`.
3. **Privacy policy**: fill in the operator name, a contact address and an effective date in `privacy.html` and `privacy-en.html` (both say "Draft" at the top; remove that line).
4. **APK signing key**: the release APK is signed with the existing upload key (`~/keys/anyweather-upload.jks`), which was created for Google Play. For sideloaded and alternative-store builds, decide whether to use it or create a separate key (`docs/store/README.md` has the `keytool` command). Changing it later breaks updates for installed users.
5. **Web**: Cloudflare account, Pages upload of `release/anyweather-web-0.1.0.zip`. Optionally deploy the Worker first (`worker/README.md`), after checking the current IMS terms.
6. **F-Droid / IzzyOnDroid**: make the repository public, tag `v0.1.0`, push, then follow `docs/distribution/README.md`.
7. **Other stores**: open the developer accounts (Amazon, Samsung, Huawei, Xiaomi, Aptoide) and upload using the same document.
8. **Phone test**: run the 15-minute list in `docs/DEVICE-TESTS.md` on a real phone.
9. Google Play stays optional for later (`docs/store/README.md`).
