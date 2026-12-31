# Reweath

Native Android weather, radar and severe-weather information in an iOS-inspired Liquid Glass interface.

[日本語](README.ja.md) · [Android CI](https://github.com/keiphotojapan-gif/Reweath/actions) · [Issues](https://github.com/keiphotojapan-gif/Reweath/issues)

**Maintainer:** [keiphotojapan-gif](https://github.com/keiphotojapan-gif)  
**Status:** Development / modular monolith foundation. Production release, device testing and live API validation are pending.

## Features

- Current conditions, hourly and 7-day forecasts, saved cities and location search.
- Regional radar, precipitation nowcasting, wind, satellite imagery, typhoons, air quality and severe-weather alerts.
- On-device weather summaries and clothing suggestions, with a local fallback.
- Widgets, Android background updates and Wear OS synchronization contract.
- Jetpack Compose, iOS-inspired design tokens and AndroidLiquidGlass rendering on supported devices; Haze fallback.

These features are inherited or integrated in source; runtime behavior is subject to build and regression validation.

## Architecture

One APK per distribution flavor, with 13 Gradle modules.

| Layer | Modules |
| --- | --- |
| Application | app |
| Core | model, network, storage, design-system, liquid-glass, atmosphere |
| Weather | forecast, radar, alerts, spatial, intelligence |
| Device integration | wear-sync |

See [modular architecture](docs/MODULAR_ARCHITECTURE.ja.md). Kotlin, Jetpack Compose, Room, OkHttp, WorkManager; Android API 24+, compile/target API 36.

## Weather data

Japan: JMA and Open-Meteo. US: NWS and IEM. Europe: MeteoAlarm. Global: Open-Meteo, RainViewer, WMO and GDACS. The code also uses GSI, Photon, Soramame, Open-Meteo spatial datasets and Google Maps. See [data sources](docs/DATA_SOURCES.md) and [third-party notices](THIRD_PARTY_NOTICES.md). API availability, usage limits and commercial terms require separate verification.

## Build

JDK 17 and Android SDK 36 are required. Set your SDK path locally if necessary. For map functionality set `MAPS_API_KEY` in `local.properties` or the environment, restricted to `jp.keiphoto.weather` and the signing certificate SHA-1. Do not commit keys.

```bash
git clone https://github.com/keiphotojapan-gif/Reweath.git
cd Reweath
python3 tools/verify_architecture.py
./gradlew :app:testPlayDebugUnitTest :app:testGithubDebugUnitTest
./gradlew :app:lintPlayDebug :app:assemblePlayDebug :app:assembleGithubDebug
```

See [build documentation](docs/BUILD.md). Debug APKs are available from successful [CI runs](https://github.com/keiphotojapan-gif/Reweath/actions); no verified production release is claimed.

## Ownership and license

Copyright © 2026 keiphotojapan-gif — Reweath original contributions and modifications, licensed under Apache-2.0. Reweath incorporates third-party code from Expressive Weather, AndroidLiquidGlass and design tokens from iOS Design System under their respective licenses. Their original copyright and license notices remain applicable.

[LICENSE](LICENSE) · [NOTICE](NOTICE) · [Third-party notices](THIRD_PARTY_NOTICES.md) · [Privacy policy](PRIVACY_POLICY.md) · [Security](SECURITY.md)

Reweath is an unofficial app. For emergency decisions, follow official weather and local authority information.
