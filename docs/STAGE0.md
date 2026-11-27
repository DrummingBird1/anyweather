# שלב 0: ממצאים (2026-11-27)

## מקורות נתונים (נבדקו בקריאות אמיתיות)
- Geocoding עם `language=he`: עובד לחיפוש בעברית ובאנגלית (חיפה, מודיעין, פתח תקווה). בחלק מהתוצאות בחו"ל השם נשאר באנגלית. הכיסוי של יישובים קטנים לא נבדק.
- Marine: `wave_height`, ‏`wave_period`, ‏`sea_surface_temperature` מחזירים ערכים מול חוף תל אביב.
- Forecast עם מודלים נפרדים: `ecmwf_ifs025`, ‏`gfs_seamless`, ‏`icon_seamless`, ‏`ukmo_seamless`, ‏`gem_seamless`, ‏`jma_seamless`, ‏`meteofrance_seamless`. כל שדה חוזר עם סיומת שם המודל.
- Air Quality: ‏`pm2_5`, ‏`pm10`, ‏`dust`, ‏`uv_index`, ‏`european_aqi`.
- השמ"ט, תחת `https://ims.gov.il/sites/default/files/ims_data/`:
  - `xml_files/isr_cities.xml` (קידוד ISO-8859-8, כ־31KB)
  - `xml_files/isr_cities_1week_6hr_forecast.xml` (UTF-8, כ־4.2MB)
  - `rss/alert/rssAlert_general_country_he.xml`
  - בתשובות אין `Access-Control-Allow-Origin`, ולכן הווב צריך את ה־Worker.
  - קובץ ה־4.2MB גדול לפענוח ב־Worker עם 10ms CPU. בשלב 4 צריך לעבד אותו בטלפון, לפצל, או להכין מראש.
  - תנאי השימוש שנקראו הם הקובץ מ־2023. את הנוסח העדכני עוד צריך לאמת.

## שער הווב: ממשיכים עם Compose Multiplatform
| בדיקה | תוצאה |
|---|---|
| עברית | בלי גופן ארוז מוצגים ריבועים ריקים. עם Rubik ו־Assistant תקין |
| RTL וטקסט מעורב | תקין בתצוגה ובהקלדה |
| הקלדה וחיפוש | תקין בתצוגת מחשב ובתצוגת 375×812 |
| נגישות | יש עץ DOM עם `textbox` ו־`button`. לא נבדק עם קורא מסך |
| גודל | wasm ו־JS: כ־4.65MB ב־gzip או 3.59MB ב־brotli, ועוד כ־0.46MB גופנים |

**לא נבדק:** טלפון אמיתי, Safari ב־iOS, מקלדת נייד, זמן טעינה ברשת איטית.

**בעיה לא משוחזרת:** בהקלדה הראשונה בתצוגת מחשב הצילום הראה תוכן מוזז וחתוך. בשני ניסיונות נוספים, אחד מהם עם אותו טקסט, זה לא קרה.

**להמשך:** מסך טעינה ב־`index.html`, ‏cache של PWA, ובדיקה במכשירים אמיתיים לפני ההשקה. אם הבדיקות האלה ייכשלו, חוזרים לשער.

## אנדרואיד
אמולטור API 36.1: בניית debug, ובניית release עם R8 (חתומה זמנית במפתח debug לבדיקה בלבד). עברית וחיפוש עובדים, בלי קריסות. API 26 לא נבדק.

## lint (חמש אזהרות, בלי שגיאות)
`OldTargetApi` (‏36 לפי התוכנית), ‏`MissingApplicationIcon` (שלב 1), ‏`DataExtractionRules`, ‏`NotShrinkingResources`, ‏`ObsoleteLintCustomCheck`.

## סטייה מהתוכנית
`compileSdk` הוא 37, כי התלויות העדכניות דורשות זאת. ‏`targetSdk` נשאר 36.
