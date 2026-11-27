# anyweather

AnyWeather היא אפליקציית מזג אוויר בעברית לאנדרואיד ולווב, בפיתוח. כרגע יש בריפו שלד Kotlin Multiplatform ומסך אב־טיפוס לחיפוש יישובים. תחזית עדיין לא מוצגת.

- התוכנית: [docs/PLAN.md](docs/PLAN.md)
- ממצאי שלב 0: [docs/STAGE0.md](docs/STAGE0.md)
- נכסים ורישיונות: [ASSETS.md](ASSETS.md)

## בנייה

נדרשים JDK 21 ו־Android SDK עם פלטפורמה 37.

```bash
./gradlew :shared:testAndroidHostTest :androidApp:assembleDebug :webApp:wasmJsBrowserDistribution
```

תוצר הווב: `webApp/build/dist/wasmJs/productionExecutable`.

## רישיון

טרם נקבע. הריפו פרטי.
