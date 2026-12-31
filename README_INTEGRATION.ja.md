# Reweath — Phase 1 / 3ソース統合履歴

このプロジェクトは、ユーザー提供の Expressive Weather、AndroidLiquidGlass (KMP)、iOS Design System の3つを統合したAndroid用の開発スナップショットです。完成品・ビルド済みAPKではありません。当時の開発スナップショットです。現在の名称とビルド状態は [README.ja.md](README.ja.md) を参照してください。

## 構成
- Expressive Weatherの気象API・観測・レーダー・警報・データ取得層67ファイルはバイト単位で元のまま。既存の画面遷移、通知、ウィジェット、キャッシュ等も基盤として残しています。
- BackdropのcommonMainとandroidMainからAndroid用30 Kotlinファイルを移植。expect/actualとcontext parameterをAndroid単一ターゲット用に変換し、追加のKMPターゲットとKyant Shapes依存を外しました。角丸のレンズ処理はCompose標準のCornerBasedShapeで行います。元ソースのComposeバージョンとの差があるため、実コンパイルでの調整が必要になる場合があります。
- ホーム画面の気象背景とスマートフォンのフローティングツールバーの背後のカード群を別レイヤーとして取得。`FrostedGlass.kt`にある共通効果を、Android 13以降の対応した角丸カード・検索ポップアップ・ツールバーに対してBackdropの屈折・ぼかし・彩度・ハイライトへ切り替えます。Android 7〜12、背景レイヤー未登録画面や非対応形状では既存Hazeを使用します。設定でフロストを無効化できる挙動は維持。
- iOS Design SystemのWeather配色、タイポグラフィスケール、角丸などをComposeへ移植。雨・晴れた夜の背景は参照配色を使い、晴天昼や雪などでは元の空色・演出を保持。Flutterを組み込まず、SF Proやその他フォントファイルを同梱せずAndroid標準フォントを使用します。現段階はデザイン基盤とホームUIへの導入であり、全画面をiOS風に作り直したわけではありません。
- プロジェクト名 Weather、仮applicationId `jp.keiphoto.weather`。元のKotlin namespaceは互換性のため保持。元アプリと並べてインストールできる設計を意図していますが、実機確認は未実施です。
- 上流のリリースworkflowは自動実行対象から外し、既定の上流向けバグレポートと寄付表示を無効化。出典やデータ提供元の表示は残しています。上流リンクやアプリ内の法的文書は公開前に新プロジェクト用に見直してください。

## 使用API
`docs/API_ENDPOINTS_SOURCE_AUDIT.txt` は提供されたExpressive Weatherのソースから抽出したURLと該当行です。`docs/DATA_SOURCES.md` と `THIRD_PARTY_NOTICES.md` も参照してください。既存のOpen-Meteo、JMA、RainViewer、NWS、IEM、MeteoAlarm、WMO、GDACS、Photon、GSI、そらまめ君、Open-Meteo S3、Google Maps等のコードを残しています。Gemini Nanoは端末内実装です。

**APIの利用条件・疎通は未確認です。キー不要と無料・商用利用可・無制限を同一視しないでください。** 元データ処理に存在する欠測時の固定値補完や固定観測局マスターは今回未変更です。防災用途では公式情報を確認し、公開前に欠測表示・出典・更新時刻などを改善してください。

## ビルド
1. ZIPを展開し、Weather-Phase1フォルダをAndroid Studioで開くかGitHubにアップロードします。
2. 元のGradle WrapperおよびGradleバージョンカタログに準拠するJDK・Android SDK 36・依存ライブラリを用意します。
3. 地図用 `MAPS_API_KEY` を環境変数または `local.properties` に設定します。リポジトリにはキーをコミットせず、仮applicationId・署名証明書SHA-1でキーを制限します。
4. `./gradlew testPlayDebugUnitTest testGithubDebugUnitTest lintPlayDebug assemblePlayDebug assembleGithubDebug --stacktrace` を実行します。GitHub ActionsのAndroid CIはテスト・Lint・デバッグAPKの生成とアップロードを行う設定です。

## 検証結果
- 既存データ層67ファイルのバイト一致: PASS
- 新規・変更Kotlinファイル43個のKotlin PSI構文チェック: PASS (型検査・Androidコンパイルではない)
- Gradle起動: BLOCKED (services.gradle.orgのDNS解決失敗、ローカルAndroid SDKなし)
- ビルド、APK作成、既存テスト・追加テスト、Lint、API疎通、実機描画、性能計測: 未実施
- GitHubへのアップロード・Push: 未実施

## 次に行うこと
- Gradle依存解決、両flavorのコンパイル、47既存テストファイルと追加のSDKフォールバックテストを実行。
- 実機でAPI 24〜32のHazeフォールバック、API 33〜36の屈折、検索/登録地点、画面回転、キーボード、通知、レーダーを回帰確認。
- 詳細画面・設定・レーダーのUI刷新、全体の安全領域と視認性の検証、出典・欠測・更新日時の管理、規約確認を進める。

## ライセンス
元プロジェクトのApache 2.0、およびBackdropのApache 2.0、iOS Design SystemのMITライセンスを保持。`LICENSE`、`third_party/`、`THIRD_PARTY_NOTICES.md`を参照してください。現在の `README.md` と `README.ja.md` は Reweath のプロジェクト資料です。アプリ内のフォント資産は今回同梱していません。
