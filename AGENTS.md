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

אפליקציית Android לתחזית מזג אוויר (חבילה `com.example.weatherapp`, שם הפרויקט ב-Gradle `WeatherApp`). `WeatherService` מוגדר מול OpenWeatherMap (`data/2.5/weather`), אבל אין עדיין חיבור שמשתמש בו: זה שלד שלא הושלם.

## סוג הפרויקט

Android, Kotlin, Jetpack Compose (Material 3), Gradle Kotlin DSL (AGP 8.5.0, Kotlin 2.0.20, compileSdk/targetSdk 34, minSdk 21). תלויות מוצהרות: Retrofit + Moshi, Coil, WorkManager, Accompanist.

## הרצה ובדיקות

- הרצה: Android Studio (Open על התיקייה) על אמולטור או מכשיר. אין `gradlew` ואין wrapper בריפו (`gradle/wrapper` ריק), ולכן בלי Gradle מותקן אי אפשר לבנות משורת פקודה. לא אומת.
- כנראה לא מתקמפל כמו שהוא (מקריאת הקבצים, לא אומת בבנייה): `MainActivity.kt` מייבא `MainScreen` שאינו מוגדר בשום מקום; אין `app/src/main/res` ואילו המניפסט מפנה ל-`@string/app_name`, `@mipmap/ic_launcher` ו-`@style/Theme.WeatherApp`; ב-`build.gradle.kts` שבשורש יש `task clean(type: Delete)` (תחביר Groovy בקובץ `.kts`); `WeatherService` משתמש ב-`BuildConfig` בלי import ובלי ש-`buildFeatures.buildConfig` מופעל.
- בדיקות: הוגדרו תלויות JUnit, Espresso ו-Compose, אבל אין אף קובץ בדיקה. לא אומת.

## מבנה

- `app/src/main/java/com/example/weatherapp/`: `MainActivity.kt`, `data/WeatherService.kt` (ממשק Retrofit ומודלי Moshi), `ui/Theme.kt` (רק `WeatherAppTheme`).
- `app/build.gradle.kts`, `build.gradle.kts`, `settings.gradle.kts`. קובצי `*.metadata.json` לצד קבצי המקור הם מטא-דאטה של כלי היצירה ולא חלק מהבנייה (מקורם לא אומת).

## מצב ופתוח (נכון ל-2026-11-15)

- commit ייבוא יחיד; הצ'אט האחרון (2026-10-25) לא ערך ולא בנה דבר. סטטוס "paused (draft)".
- פתוח: להחליט אם משלימים את השלד (מסך ראשי, `res`, חיבור Retrofit, בקשת מיקום) או בונים מחדש. עד אז לא מכריזים שהאפליקציה עובדת.

## כללים לפרויקט

- ב-`app/build.gradle.kts` יש placeholder למפתח OpenWeatherMap (`YOUR_API_KEY`). מפתח אמיתי לא נכנס לשום קובץ במעקב: רק `.env` או קובץ מקומי מוחרג מגיט.
- לא מוסיפים wrapper ולא משדרגים AGP או Kotlin בלי החלטה.

## מצב הריפו

- ריפו פרטי ב-GitHub (DrummingBird1/anyweather). נוצר ב-2026-10-23 מהקבצים שהיו בתיקייה.
- סודות ו-`.env` נשארים מקומיים ולא נכנסים לגיט.
- קבצים בינאריים גדולים (ארכיונים, וידאו, אודיו, קובצי הרצה) לא נכנסו לגיט. אם הם חלק מהפרויקט, להחליט על LFS או אחסון חיצוני.
- לא דוחפים ולא יוצרים remote בלי אישור מפורש.
