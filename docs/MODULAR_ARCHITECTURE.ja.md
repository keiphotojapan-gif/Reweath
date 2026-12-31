# Reweath — モジュラーモノリス（Phase 1.1）

Phase 1 の Android ソースを基に、1つの APK に複数の Android ライブラリを組み込む構成に移行した。サーバーの追加、アプリ ID の変更、既存の気象提供元の変更は行わない。Play / GitHub の distribution flavor、minSdk 24、targetSdk 36、JDK 17 を維持する。

## モジュールの所有範囲

| Gradle module | 責務 |
|---|---|
| `:app` | Application、Activity、画面遷移、既存画面、通知、WorkManager、ウィジェット、Android OS 連携、flavor、署名 |
| `:core:model` | 気象・警報の共有データ型、シリアライズ、多言語、表示設定の値型、地域判定・天文計算 |
| `:core:network` | OkHttp 共通クライアント、応答制限、レーダー URL 検証 |
| `:core:storage` | Room、DAO、Entity、DB migration と schema |
| `:core:liquid-glass` | AndroidLiquidGlass 由来の描画ソース |
| `:core:design-system` | iOS風テーマ、配色、タイポグラフィ、ガラスカード、触覚フィードバック |
| `:core:atmosphere` | 気象条件に応じた雲・霧のプロシージャルテクスチャと視覚的な移動・奥行き（Modelにのみ依存） |
| `:weather:forecast` | 気象庁・Open-Meteo、天気統合、キャッシュ利用、都市検索、降雨予測、設定の既存窓口 |
| `:weather:radar` | JMA、RainViewer、IEM、台風、タイムライン、タイルキャッシュと先読み、レーダー通信 |
| `:weather:alerts` | JMA 警報・市町村、NWS、GDACS、MeteoAlarm、WMO |
| `:weather:spatial` | Open-Meteo S3、風・AQI、そらまめ君、OM デコーダー |
| `:weather:intelligence` | オンデバイス AI・フォールバック要約 |
| `:wear-sync` | 既存の Wear OS 同期契約（Watch APK 本体は未収録） |

依存関係は `modular-architecture.json` に記述する。`:app` が各モジュールを組み合わせる composition root となる。ライブラリから `:app` を参照しない。Forecast は Alerts / Radar / Storage を必要とし、Alerts は Radar の地点サンプリングを使う。Design System は Model と Liquid Glass にのみ依存する。Gradle に実体のあるライブラリとして分離しているが、旧来の公開 Kotlin パッケージ名はバイナリ名・Room schema・Android component 名との互換性のために保持した。

## 循環依存を取り除く仕組み

- `LiveAlertPreferenceEffects`：Forecast の通知有効化時、Android Application が既存の降水・キキクル通知抑制を解除する。Forecast は通知マネージャーの実装を知らない。
- `HapticSettingsSource`：Design System は設定のバージョンと触覚設定の値だけを受け取る。アプリ側で従来の WeatherRepository に接続する。
- `WeatherWarningType`：警報の値型を共通モデルに移し、色の表示処理を Design System に残す。
- Room の schema と KSP は Storage に移した。DB のファイル名、schema version、migration と共有設定のキーは維持する。
- JMA 市町村 asset は Alerts に移し、Android の asset merge を通して従来の名前で参照する。

## 開発・検証

```bash
python3 tools/verify_architecture.py
./gradlew :app:testPlayDebugUnitTest :app:testGithubDebugUnitTest
./gradlew :weather:forecast:testDebugUnitTest :weather:alerts:testDebugUnitTest :weather:radar:testDebugUnitTest :weather:spatial:testDebugUnitTest :weather:intelligence:testDebugUnitTest
./gradlew :app:lintPlayDebug :app:assemblePlayDebug :app:assembleGithubDebug
```

GitHub Actions に全ライブラリの単体テストと依存チェックを追加。Google Maps の利用には従来どおり `MAPS_API_KEY` が必要。

`MODULAR_VERIFICATION.json` は今回の静的検査結果。Kotlin parser の構文検査はコンパイルや型解決ではない。Gradle の配布サーバーの DNS エラーと Android SDK が利用できない環境のため、Gradle ビルド・テスト実行・実機動作・API 疎通は未検証。既存テストの `@Test` 件数と main Kotlin 内の URL 出現文字列を維持したことは、動作が同一であることの証明ではない。

## 次の分割候補

この段階では画面のナビゲーション、通知、ウィジェット、バックグラウンド処理、OS/配布 flavor 依存コードは安全のため `:app` に残した。次段階では CI のビルド成功を条件として、`:feature:home`、`:feature:radar`、`:feature:locations`、`:feature:settings`、`:runtime:notifications`、`:runtime:widgets` を、共有リソースとナビゲーション契約を整理して段階的に分離する。純粋な Kotlin モデルと Compose 用アダプターの分離、WeatherRepository の設定/予報/地点への責務分解も将来課題。API の最新規約、予報精度、欠測時の処理改善は別タスクとして扱う。
