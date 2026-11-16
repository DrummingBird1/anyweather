# anyweather

אפליקציית Android לתחזית מזג אוויר, כתובה ב-Kotlin עם Jetpack Compose (Material 3). חבילת האפליקציה היא `com.example.weatherapp` ושם הפרויקט ב-Gradle הוא `WeatherApp`. בקוד מוגדר ממשק Retrofit מול OpenWeatherMap (`data/2.5/weather`), אבל עדיין אין חיבור שמשתמש בו. הפרויקט הוא שלד שלא הושלם ולא הוכרז כעובד.

## דרישות

- Android Studio (מקור: `AGENTS.md`); הגרסה המדויקת לא נקבעה בקבצים.
- JDK 17 (`compileOptions` ו-`jvmTarget` ב-`app/build.gradle.kts`).
- Android Gradle Plugin 8.5.0, Kotlin 2.0.20, `compileSdk` ו-`targetSdk` 34, `minSdk` 21.
- מפתח OpenWeatherMap משלך (ראו "הגדרות").

## התקנה והרצה

1. ב-Android Studio: Open על תיקיית הפרויקט.
2. להריץ על אמולטור או מכשיר.

אין `gradlew` ואין wrapper בריפו (`gradle/wrapper` ריקה), ולכן אי אפשר לבנות משורת פקודה בלי Gradle מותקן. לא אומת שהפרויקט נבנה (ראו "ידוע ולא מאומת").

## הגדרות

ב-`app/build.gradle.kts` יש placeholder למפתח (`YOUR_API_KEY`) דרך `buildConfigField`. מפתח אמיתי לא נכנס לקבצים שבמעקב גיט.

## בדיקות

אין בדיקות אוטומטיות. תלויות JUnit, Espresso ו-Compose מוצהרות ב-`app/build.gradle.kts`, אבל אין קבצי בדיקה בריפו.

## מבנה התיקיות

- `app/` - מודול האפליקציה: `build.gradle.kts` ו-`src/main/` (`AndroidManifest.xml`, `java/com/example/weatherapp/`: `MainActivity.kt`, `data/WeatherService.kt`, `ui/Theme.kt`).
- `gradle/` - תיקיית `wrapper` ריקה.
- `build.gradle.kts`, `settings.gradle.kts` - הגדרות Gradle בשורש.
- קובצי `*.metadata.json` - מטא-דאטה לצד קבצי מקור, לא חלק מהבנייה (מקורם לא אומת).

## סטטוס

- ענף: `main`. commit אחרון: 2026-11-15 (תיעוד). 3 commits בסך הכול, הראשון ב-2026-10-23 (ייבוא).
- מצב לפי `AGENTS.md`: "paused (draft)".

## ידוע ולא מאומת

- ממצאים מקריאת הקבצים (לא מבנייה): `MainActivity.kt` מייבא `MainScreen` שאינו מוגדר בשום מקום; אין `app/src/main/res` והמניפסט מפנה ל-`@string/app_name`, `@mipmap/ic_launcher` ו-`@style/Theme.WeatherApp`; ב-`build.gradle.kts` שבשורש יש `task clean(type: Delete)` (תחביר Groovy בקובץ `.kts`); `WeatherService` משתמש ב-`BuildConfig` בלי import ובלי `buildFeatures.buildConfig`; לא נמצא בלוק `repositories` באף קובץ Gradle.

## Unknown

- האם הפרויקט מתקמפל ורץ.
- רישיון (לא נמצא קובץ רישיון).
- גרסת Android Studio ו-Gradle הנדרשות.
- אם משלימים את השלד או בונים מחדש (החלטה פתוחה של הבעלים).
