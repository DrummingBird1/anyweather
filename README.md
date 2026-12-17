# AnyWeather

[עברית](README.he.md)

A free weather app in Hebrew and English for Android and the web, still in development. Version 0.1.0 is on [GitHub Releases](https://github.com/solvaris-studio/anyweather/releases).

It shows the forecast, daily advice, a comparison of four weather models, air quality and Shabbat times. Official Israel Meteorological Service (IMS) warnings are built and work against a local relay service; until that service is deployed, distributed builds show no warnings.

- What comes next: [ROADMAP.md](ROADMAP.md). Changes: [CHANGELOG.md](CHANGELOG.md)
- Plan and findings (in Hebrew): [plan](docs/PLAN.md), [stage 0](docs/STAGE0.md), [stages 2-3](docs/STAGE2-3.md), [stage 4](docs/STAGE4.md), [stage 5](docs/STAGE5.md), [English version](docs/ENGLISH.md)
- Assets and their licenses: [ASSETS.md](ASSETS.md)

## Build

Requires JDK 21 and the Android SDK with platform 37.

```bash
./gradlew :shared:testAndroidHostTest :androidApp:assembleDebug :webApp:wasmJsBrowserDistribution
```

The web build is written to `webApp/build/dist/wasmJs/productionExecutable`.

## License

The code is under the [Apache License 2.0](LICENSE). Copyright is held by Solvaris. The fonts have their own licenses, listed in [ASSETS.md](ASSETS.md).

Made by Solvaris · [More games, extensions and tools](https://solvaris-website.pages.dev)
