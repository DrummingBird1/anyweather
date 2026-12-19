# anyweather

This file holds only what is specific to this project. If the workspace this repository sits in has its own agent rules, they apply too, and this file wins when they conflict.

<!-- BEGIN core-rules v2 (generated from the shared core-rules.md; do not edit by hand) -->

## Core rules (apply to every agent)

- Read this file first. If `HANDOFF.local.md` or `NOTES.local.md` exist next to it, read them too (local only, not in git).
- Never push, force-push or create remotes unless the owner explicitly asks. Work on a branch named `agent/<tool>-<topic>`; merge to `main` only through a pull request.
- Never commit or print secrets (`.env`, keys, tokens). Keep personal paths, emails and private repo names out of tracked files.
- Package managers: JavaScript uses the one the repo's lockfile shows (`npm` for `package-lock.json`, otherwise `pnpm`), Python uses `uv`. Do not switch without being asked.
- Dev servers listen on `127.0.0.1` only, unless the owner asks otherwise.
- Do not delete or overwrite user data. Move it to an archive folder or ask first, and do a dry run before bulk changes.
- Make the smallest change that solves the task. Run this project's own check and test commands (see Run and Test in this file) and say what you ran and what you could not verify.
- If you have no access to the repository (a chat-only agent), return a unified diff or complete files, and list what the owner should verify.

<!-- END core-rules -->

## Description

AnyWeather: a free weather app in Hebrew and English for Android and the web. The approved plan: `docs/PLAN.md`.

## Project type

Kotlin Multiplatform + Compose Multiplatform, Gradle Kotlin DSL. Versions live in `gradle/libs.versions.toml`. `compileSdk` 37, `targetSdk` 36, `minSdk` 26.

## Run and Test

Requires JDK 21 and the Android SDK (its path goes in `local.properties`, which is not in git).

```bash
./gradlew :shared:testAndroidHostTest :androidApp:assembleDebug :androidApp:lintDebug :webApp:wasmJsBrowserDistribution
```

- Web: after `wasmJsBrowserDistribution`, run the `web` configuration from `.claude/launch.json` (a static server on `127.0.0.1:8765`).
- Android: install on an emulator with `adb -s <serial>`. A real phone may also be connected; do not install on it unless asked.
- Start the emulator and adb from outside the project folder (or stop them when done): a process whose working directory is inside the folder keeps it locked.

## Layout

- `shared/`: `domain/` (logic), `data/` (providers and cache), `ui/` (screens and skies), fonts and tests.
- `androidApp/`: the Android shell.
- `webApp/`: the web shell (wasmJs).
- `worker/`: the relay service for Israel Meteorological Service (IMS) warnings (JavaScript, no dependencies). Tests: `node --test` inside the folder.
- `docs/`: plan, stage findings and licenses. `ASSETS.md`: the asset register.

## Status and open items

- Stages 0, 2, 3 and 4 are done (`docs/STAGE0.md`, `docs/STAGE2-3.md`, `docs/STAGE4.md`). The local part of stage 5 is done (`docs/STAGE5.md`). In stage 1, design direction A (live skies) was chosen.
- English was added (`docs/ENGLISH.md`).
- The web app is live on Cloudflare. The IMS warnings Worker is not deployed yet; deploying it needs the owner's account and approval (`worker/README.md`).
- Play materials, signing and building the `.aab`: `docs/store/README.md`. Launch preparation: `docs/distribution/README.md` and `docs/HANDOFF-LAUNCH.md`. What is left needs the owner's accounts and approvals.
- `applicationId`: `io.github.drummingbird1.anyweather` (chosen 2026-11-28). The code package stays `app.anyweather`.
- Open: TalkBack and tests in Safari. The logo was approved on 2026-12-03, and one signing key is used for every store. The IMS terms were checked on 2026-12-03 and allow the warnings relay; a real phone test passed the same day (`docs/DEVICE-TESTS.md`).

## Project rules

- No user-facing text in code. Every string goes into `i18n/Texts.kt`, in both languages.
- Network requests catch `Throwable` (coroutine cancellation is rethrown): on the web Ktor throws `Error`, and an uncaught error freezes the app.
- No API keys in the app. If a key is ever added, it does not go into a tracked file.
- Every new asset is recorded in `ASSETS.md` with its source and license.
- No ads or subscriptions without a decision: the free Open-Meteo terms allow non-commercial use only.

## Repository

- Public on GitHub (`solvaris-studio/anyweather`), licensed under Apache-2.0 (`LICENSE`). Everything tracked is visible to everyone.
- Secrets and `.env` stay local and never go into git.
- Large binaries (archives, video, audio, executables) are not committed. If one is part of the project, decide on LFS or external storage first.
- Do not push or create remotes without explicit approval.
