# Reweath

iOS風の洗練されたUIとLiquid Glass、地域別気象予報・高精細レーダー・防災情報を統合するAndroidネイティブアプリ。

[English](README.md) · [Android CI](https://github.com/keiphotojapan-gif/Reweath/actions) · [Issues](https://github.com/keiphotojapan-gif/Reweath/issues)

**開発・管理:** [keiphotojapan-gif](https://github.com/keiphotojapan-gif)  
**開発状況:** モジュラーモノリス基盤を導入済み。正式リリース、実機・API疎通検証は未完了。

## 主な機能

- 現在の天気、時間別・7日間予報、地点検索・登録
- 地域別雨雲レーダー、降水ナウキャスト、風、衛星、台風、AQI、防災警報
- オンデバイスAIによる天気要約・服装提案とローカルフォールバック
- ウィジェット、バックグラウンド更新、Wear OS同期契約
- Jetpack Compose、iOS風デザイントークン、AndroidLiquidGlassによる屈折描画（非対応環境はHaze）
- Atmosphere Engine：多層の雲・霧テクスチャ、風向・風速による移動、端末の傾きによる奥行き（気象のイメージ描画であり実際の衛星画像ではない）

上記はソースに保持・統合した機能であり、動作はビルド・回帰テストで検証する。

## モジュラーモノリス

配布flavorごとに単一APK。13のGradleモジュールに分離。

| 層 | モジュール |
| --- | --- |
| Application | app |
| Core | model / network / storage / design-system / liquid-glass / atmosphere |
| Weather | forecast / radar / alerts / spatial / intelligence |
| 端末連携 | wear-sync |

Kotlin、Jetpack Compose、Room、OkHttp、WorkManager。Android 7.0以降、compile/target SDK 36。[アーキテクチャ詳細](docs/MODULAR_ARCHITECTURE.ja.md)

## 気象データ

日本：気象庁・Open-Meteo。米国：NWS・IEM。欧州：MeteoAlarm。全球：Open-Meteo・RainViewer・WMO・GDACS。国土地理院、Photon、そらまめ君、Open-Meteo空間データ、Google Mapsも利用するコードを保持。

[データ提供元](docs/ja/DATA_SOURCES.md) · [出典・利用条件](THIRD_PARTY_NOTICES.md)。APIの疎通、最新利用条件、商用利用可否は個別に確認する。

## ビルド

JDK 17 / Android SDK 36を準備。必要に応じてSDKパスを設定し、地図利用時は `MAPS_API_KEY` を環境変数または `local.properties` に設定する。キーは `jp.keiphoto.weather` と署名証明書SHA-1で制限し、Gitにコミットしない。

```bash
git clone https://github.com/keiphotojapan-gif/Reweath.git
cd Reweath
python3 tools/verify_architecture.py
./gradlew :app:testPlayDebugUnitTest :app:testGithubDebugUnitTest
./gradlew :app:lintPlayDebug :app:assemblePlayDebug :app:assembleGithubDebug
```

[ビルド詳細](docs/ja/BUILD.md) · [Actions / APK成果物](https://github.com/keiphotojapan-gif/Reweath/actions)。正式配布版の動作は未確認。

## 著作権・ライセンス

Copyright © 2026 keiphotojapan-gif（Reweath独自の開発・改変部分）。既存のApache License 2.0を維持する。

Expressive Weather、AndroidLiquidGlass、iOS Design Systemなど由来のコード・素材・データには各権利者のライセンス・著作権表示が引き続き適用される。

[LICENSE](LICENSE) · [NOTICE](NOTICE) · [第三者ライセンス](THIRD_PARTY_NOTICES.md) · [プライバシー](PRIVACY_POLICY.md) · [セキュリティ](SECURITY.md)

本アプリは非公式であり、災害時は必ず公的機関の最新情報を確認してください。
