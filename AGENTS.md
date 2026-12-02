# anyweather

כללי המדף נמצאים ב-`E:\AI\AGENTS.md` (ב-Claude הם נטענים דרך `E:\AI\CLAUDE.md`). הקובץ הזה מוסיף רק מה שמיוחד לפרויקט, ו**גובר** על כללי המדף כשיש סתירה.

<!-- BEGIN core-rules v1 (generated from the shared core-rules.md; do not edit by hand) -->
## Core rules (apply to every agent)

- Read this file first. If `HANDOFF.local.md` exists next to it, read it too (local only, not in git).
- Never push, force-push or create remotes unless the owner explicitly asks. Work on a branch named `agent/<tool>-<topic>`; merge to `main` only through a pull request.
- Never commit or print secrets (`.env`, keys, tokens). Keep personal paths, emails and private repo names out of tracked files.
- Package managers: JavaScript uses `pnpm`, Python uses `uv`. Do not switch without being asked.
- Dev servers listen on `127.0.0.1` only, unless the owner asks otherwise.
- Do not delete or overwrite user data. Move it to an archive folder or ask first, and do a dry run before bulk changes.
- Make the smallest change that solves the task. Run this project's own check and test commands (see Run and Test in this file) and say what you ran and what you could not verify.
- If you have no access to the repository (a chat-only agent), return a unified diff or complete files, and list what the owner should verify.
<!-- END core-rules -->

## תיאור

AnyWeather: אפליקציית מזג אוויר חינמית בעברית לאנדרואיד ולווב. התוכנית המאושרת: `docs/PLAN.md`.

## סוג הפרויקט

Kotlin Multiplatform + Compose Multiplatform, ‏Gradle Kotlin DSL. הגרסאות ב־`gradle/libs.versions.toml`. ‏`compileSdk` 37, ‏`targetSdk` 36, ‏`minSdk` 26.

## הרצה ובדיקות

נדרשים JDK 21 ו־Android SDK (נתיב ב־`local.properties`, לא בגיט).

```bash
./gradlew :shared:testAndroidHostTest :androidApp:assembleDebug :androidApp:lintDebug :webApp:wasmJsBrowserDistribution
```

- ווב: להריץ את תצורת `web` מ־`.claude/launch.json` (שרת סטטי על `127.0.0.1:8765`) אחרי `wasmJsBrowserDistribution`.
- אנדרואיד: להתקין על אמולטור עם `adb -s <serial>`. ייתכן שמחובר גם טלפון אמיתי, ולא מתקינים עליו בלי בקשה.

## מבנה

- `shared/`: ‏`domain/` (לוגיקה), ‏`data/` (ספקים ו־cache), ‏`ui/` (מסכים ושמיים), גופנים ובדיקות.
- `androidApp/`: מעטפת אנדרואיד.
- `webApp/`: מעטפת ווב (wasmJs).
- `worker/`: שירות התיווך לאזהרות השמ"ט (JavaScript בלי תלויות). בדיקות: `node --test` בתוך התיקייה.
- `docs/`: תוכנית, ממצאי שלבים ורישיונות. ‏`ASSETS.md`: רישום נכסים.

## מצב ופתוח

- שלבים 0, ‏2, ‏3 ו־4 בוצעו (`docs/STAGE0.md`, ‏`docs/STAGE2-3.md`, ‏`docs/STAGE4.md`). משלב 5 בוצע החלק המקומי (`docs/STAGE5.md`). בשלב 1 נבחר כיוון עיצוב א (שמיים חיים).
- ה־Worker לא נפרס. פריסה ל־Cloudflare דורשת אישור וחשבון של הבעלים (`worker/README.md`).
- אנגלית נוספה (`docs/ENGLISH.md`).
- חומרי Play, חתימה ובניית `.aab`: ‏`docs/store/README.md`.
- הבא: ההשקה. הכל הוכן ב־`docs/distribution/README.md` ו־`docs/HANDOFF-LAUNCH.md` (ענף `agent/claude-launch-prep`). נשאר רק מה שדורש חשבונות ואישורי הבעלים.
- `applicationId`: ‏`io.github.drummingbird1.anyweather` (נבחר ב־2026-11-28). חבילת הקוד נשארת `app.anyweather`.
- פתוח: אישור הלוגו, נוסח עדכני של תנאי השמ"ט, בדיקות בטלפון אמיתי וב־Safari.

## כללים לפרויקט

- אין טקסט למשתמש בתוך הקוד. כל טקסט נכנס ל־`i18n/Texts.kt` ולשתי השפות.
- בקשות רשת נתפסות כ־`Throwable` (ביטול coroutine נזרק הלאה): בווב Ktor זורק `Error`, ושגיאה שלא נתפסה מקפיאה את האפליקציה.
- אין מפתחות API באפליקציה. אם יתווסף מפתח, הוא לא נכנס לקובץ במעקב.
- כל נכס חדש נרשם ב־`ASSETS.md` עם מקור ורישיון.
- בלי פרסומות ומנויים בלי החלטה: תנאי Open-Meteo החינמיים מתירים שימוש לא מסחרי בלבד.

## מצב הריפו

- ריפו פרטי ב-GitHub (DrummingBird1/anyweather). נוצר ב-2026-10-23 מהקבצים שהיו בתיקייה.
- סודות ו-`.env` נשארים מקומיים ולא נכנסים לגיט.
- קבצים בינאריים גדולים (ארכיונים, וידאו, אודיו, קובצי הרצה) לא נכנסו לגיט. אם הם חלק מהפרויקט, להחליט על LFS או אחסון חיצוני.
- לא דוחפים ולא יוצרים remote בלי אישור מפורש.
