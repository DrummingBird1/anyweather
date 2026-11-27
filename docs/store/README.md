# חומרים ל־Google Play (טיוטה, 2026-11-28)

לא הועלה דבר ל־Play.

## קבצים
| מה | איפה |
|---|---|
| אייקון 512×512 | `graphics/icon-512.png` (ריבוע מלא; Play מעגל את הפינות) |
| תמונת נושא 1024×500 | `graphics/feature-he.png`, ‏`graphics/feature-en.png` |
| צילומי טלפון 1080×1920 | `screenshots/`, ארבעה בכל שפה |
| שם, תיאור קצר ותיאור מלא | `listing.json` (עברית ואנגלית) |

הדרישות נבדקו מול [Add preview assets](https://support.google.com/googleplay/android-developer/answer/9866151?hl=en): אייקון PNG ‏32 ביט עד 1024KB, תמונת נושא בלי שקיפות, תיאור קצר עד 80 תווים, ו־2 עד 8 צילומי טלפון. מגבלות השם (30) והתיאור המלא (4000) לא הופיעו בתוצאות הבדיקה; לאמת ב־Play Console.

הצילומים נלקחו מבניית release באמולטור, עם נתונים חיים לירושלים בלילה. כדאי לשקול צילום יום לפני ההגשה, כי הרקע משתנה לפי השעה.

**אזהרות:** הצילומים והתיאור מתאימים לגרסה בלי אזהרות רשמיות. אחרי פריסת ה־Worker צריך לעדכן את פסקת "חשוב לדעת", את הצילומים, ואת מדיניות הפרטיות במקומות שצריך, ולהוסיף ייחוס לשמ"ט.

## בניית App Bundle חתום

מפתח ההעלאה נוצר פעם אחת על ידי הבעלים, ונשמר מחוץ לריפו ומחוץ לכונן E:. ‏`keytool` מבקש את הסיסמה בעצמו:

```powershell
keytool -genkeypair -v -keystore "$HOME\keys\anyweather-upload.jks" -alias anyweather-upload -keyalg RSA -keysize 4096 -validity 10000
```

(התיקייה `keys` צריכה להתקיים. ‏`keytool` נמצא בתיקיית `bin` של JDK 21.)

לגבות את הקובץ ואת הסיסמה במקום מאובטח. את ארבעת הערכים מוסיפים לקובץ האישי `~/.gradle/gradle.properties` (לא לקובץ שבריפו):

```properties
anyweatherKeystore=C:/path/to/anyweather-upload.jks
anyweatherKeystorePassword=...
anyweatherKeyAlias=anyweather-upload
anyweatherKeyPassword=...
```

אפשר גם במשתני סביבה בשם `ORG_GRADLE_PROJECT_<שם>`. בנייה:

```bash
./gradlew :androidApp:bundleRelease
```

התוצאה: `androidApp/build/outputs/bundle/release/androidApp-release.aab`. בלי הערכים ה־bundle **לא חתום**. כשרק חלקם מוגדרים, הבנייה נכשלת. אפשר לבדוק את החתימה עם `jarsigner -verify <file>`.

`applicationId`: ‏`io.github.drummingbird1.anyweather`. אי אפשר לשנות אותו אחרי ההעלאה הראשונה. בכל העלאה נוספת להגדיל `versionCode`.

## טופס Data safety: טיוטה לבדיקה
זו הצעה לפי התנהגות הקוד, ולא ייעוץ משפטי. ההגדרות: [Data safety](https://support.google.com/googleplay/android-developer/answer/10787469?hl=en).

| שאלה | הצעה | על מה זה מבוסס |
|---|---|---|
| האם נאספים או משותפים נתונים | כן | נתונים יוצאים מהמכשיר |
| מיקום מקורב | נאסף, אופציונלי, לצורך תפקוד האפליקציה | אחרי "להשתמש במיקום שלי", קואורדינטות מעוגלות נשלחות ל־Open-Meteo ובישראל ל־Hebcal |
| היסטוריית חיפוש באפליקציה | לשקול "נאסף", אופציונלי, לצורך תפקוד | טקסט החיפוש נשלח ל־Open-Meteo |
| שיתוף עם צד שלישי | להכריע לפני ההגשה. בלי בדיקה נוספת, להצהיר "משותף" | Open-Meteo ו־Hebcal לא פועלים לפי הוראות המפעיל, ולכן לא ברור שהם "ספקי שירות". ייתכן שחל חריג אחר, ולא בדקתי |
| עיבוד ארעי (ephemeral) | לא לסמן | אין שליטה או אימות לגבי שמירת יומנים אצל הספקים |
| הצפנה בהעברה | כן | כל הכתובות ב־https, ובניית release לא מתירה http |
| בקשת מחיקה | אין חשבון. הנתונים השמורים נמצאים במכשיר | |

אחרי פריסת ה־Worker: בקשת האזהרות לא כוללת מיקום או מזהה, אבל Cloudflare רואה את כתובת ה־IP.

## עוד בטופסי Play
- פרסומות: אין. גישה לאפליקציה: בלי התחברות.
- דירוג תוכן וקהל יעד: שאלונים שהבעלים ממלא.
- קטגוריה מוצעת: Weather.
- כתובת מדיניות פרטיות: נדרשת כתובת ציבורית. הטיוטות ב־`webApp/src/wasmJsMain/resources/privacy*.html`.
- מייל תמיכה: להשתמש בכתובת ייעודית, כי היא מוצגת בחנות.
