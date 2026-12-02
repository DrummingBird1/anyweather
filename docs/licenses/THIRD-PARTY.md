# Third-party components

| Component | Where | License |
|---|---|---|
| Kotlin standard library, kotlinx.coroutines, kotlinx.serialization | all targets | Apache-2.0 |
| Compose Multiplatform (runtime, foundation, UI, Material 3, resources) | all targets | Apache-2.0 |
| Ktor client (core, OkHttp engine on Android, JS engine on web) | all targets | Apache-2.0 |
| OkHttp, Okio | Android (via Ktor) | Apache-2.0 |
| AndroidX (activity, core, lifecycle, and transitive libraries) | Android | Apache-2.0 |
| Skiko and Skia | web (wasmJs) | Apache-2.0 (Skiko), BSD-3-Clause (Skia), `Skia-BSD-3.txt` |
| Rubik, Assistant fonts | all targets | OFL-1.1, `Rubik-OFL.txt`, `Assistant-OFL.txt` |

Data (not code): Open-Meteo (CC BY 4.0, non-commercial use on the free tier), CAMS via Open-Meteo, GeoNames, Hebcal (CC BY 4.0), Israel Meteorological Service warnings (when the Worker is deployed).

Apache-2.0 text: https://www.apache.org/licenses/LICENSE-2.0

To regenerate the transitive list for an audit, run `./gradlew :androidApp:dependencies --configuration releaseRuntimeClasspath` and `./gradlew :webApp:dependencies --configuration wasmJsRuntimeClasspath`.
