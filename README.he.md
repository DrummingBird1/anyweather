# anyweather

[English](README.md)

AnyWeather היא אפליקציית מזג אוויר בעברית ובאנגלית לאנדרואיד ולווב, בפיתוח. גרסה 0.1.0 זמינה ב־[GitHub Releases](https://github.com/solvaris-studio/anyweather/releases). מוצגות תחזית, המלצות ליום, השוואה בין ארבעה מודלים, איכות אוויר וזמני שבת. אזהרות השמ"ט נבנו ופועלות מול שירות תיווך מקומי; עד שהוא ייפרס, גרסה להפצה לא מציגה אזהרות.

- התוכנית: [docs/PLAN.md](docs/PLAN.md)
- ממצאים: [שלב 0](docs/STAGE0.md), [שלבים 2 ו־3](docs/STAGE2-3.md), [שלב 4](docs/STAGE4.md), [שלב 5](docs/STAGE5.md), [אנגלית](docs/ENGLISH.md)
- נכסים ורישיונות: [ASSETS.md](ASSETS.md)

## בנייה

נדרשים JDK 21 ו־Android SDK עם פלטפורמה 37.

```bash
./gradlew :shared:testAndroidHostTest :androidApp:assembleDebug :webApp:wasmJsBrowserDistribution
```

תוצר הווב: `webApp/build/dist/wasmJs/productionExecutable`.

## רישיון

הקוד תחת [Apache License 2.0](LICENSE). זכויות היוצרים רשומות על Solvaris. רישיונות הגופנים נפרדים, ב־[ASSETS.md](ASSETS.md).

נוצר על ידי Solvaris · [עוד משחקים, תוספים וכלים](https://solvaris-website.pages.dev/he/)
