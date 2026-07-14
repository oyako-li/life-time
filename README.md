# 2045 Countdown — Wear OS ウォッチフェイス

現在の日付・時刻をメインに表示し、`2045/12/21 24:00`（JST）までの残り時間を併記する
Wear OS ウォッチフェイスです。
**Watch Face Format (WFF)** による宣言的定義（Kotlin/Java コードなし）で実装しています。

- 目標時刻: `2045/12/21 24:00 JST` = `2045-12-22 00:00:00 JST` = `2045-12-21T15:00:00Z`
- エポック(ms): `2397481200000`
- 表示: **アナログ長針・短針＋時刻目盛り**（中央）、**デジタル現在時刻 HH:MM ＋日付・曜日**（上）、
  **目標までの残り** `h:mm:ss`（総時間:分:秒・小・下）、外周を回る秒ドット、純黒背景（AMOLED 省電力）

## 対応端末

- **Wear OS 4 以降**（Pixel Watch 全世代、Galaxy Watch4 以降など）。
- WFF は `minSdk 33`（Wear OS 4）以上が必要です。本プロジェクトは Format **バージョン 1** を使用しています。

## ビルド

### A. Android Studio（推奨）
1. Android Studio（Hedgehog 以降）で `wear-countdown-watchface/` フォルダを開く
2. 初回はメニューから Gradle Wrapper が生成されます（または後述の CLI で `gradle wrapper` 実行）
3. `Build > Build Bundle(s) / APK(s) > Build APK(s)` で APK を生成

### B. コマンドライン
Gradle Wrapper のバイナリ（`gradlew` / `gradle-wrapper.jar`）はリポジトリに含めていません。
ローカルに Gradle 8.7+ を入れて一度だけ wrapper を生成してください。

```bash
cd wear-countdown-watchface
gradle wrapper            # gradlew と gradle-wrapper.jar を生成
./gradlew :watchface:assembleDebug
# 生成物: watchface/build/outputs/apk/debug/watchface-debug.apk
```

## Pixel Watch へインストール（ADB サイドロード）

Pixel Watch には汎用ブラウザが無いため、ウォッチフェイスは **APK をサイドロード**します。

1. 時計側: `設定 > システム > 端末情報 > ビルド番号` を 7 回タップして開発者向けオプションを有効化
2. `設定 > 開発者向けオプション` で **ADB デバッグ** と **Wi-Fi 経由でデバッグ** をオン
3. PC から接続してインストール:

```bash
adb connect <時計のIP>:<ポート>     # 画面に表示される値
adb install -r watchface/build/outputs/apk/debug/watchface-debug.apk
```

4. 時計のウォッチフェイス選択（文字盤を長押し）に **「2045 Countdown」** が現れるので選択

> Play ストアで配布する場合は署名済み **AAB**（`./gradlew :watchface:bundleRelease`）が別途必要です。

## 実装メモ

- 定義本体: [`watchface/src/main/res/raw/watchface.xml`](watchface/src/main/res/raw/watchface.xml)
- メタデータ宣言: [`watchface/src/main/res/xml/watch_face_info.xml`](watchface/src/main/res/xml/watch_face_info.xml)
  （`<Preview>` は**必須**。これと `res/drawable/preview.png` が無いと WFF ランタイムが
  「could not be parsed」でパースに失敗し、ウォッチフェイス選択に一切現れません）
- プレビュー画像: `watchface/src/main/res/drawable/preview.png`（450×450）
- アナログ針は `PartDraw` を `Transform target="angle"` で回転（画像アセット不要）:
  - 短針（時）= `([HOUR_0_23] % 12) * 30 + [MINUTE] * 0.5`（度）
  - 長針（分）= `[MINUTE] * 6 + [SECOND] * 0.1`（度）
  - 秒ドット = `[SECOND] * 6`（度）で 1 分一周
  - 目盛りは 12 個の静的 `PartDraw`（`angle` を 0〜330 で固定）
- 現在時刻・日付（デジタル）はデータソースから直接取得:
  - 時刻 = `[HOUR_0_23]:[MINUTE]`（`%02d:%02d`）／日付 = `[YEAR].[MONTH].[DAY]` ＋曜日 `[DAY_OF_WEEK_S]`
- 残りは `[UTC_TIMESTAMP]`（ms）と目標エポックの差から `h:mm:ss` で算出（負値は `clamp(..,0,..)` でガード）:
  - 総時間 = `floor(diff / 3600000)` / 分 = `floor(diff / 60000) % 60` / 秒 = `floor(diff / 1000) % 60`
- 目標時刻は **JST の瞬間**（UTC 固定値）としてハードコードしています。別タイムゾーンの端末では、
  その瞬間（＝JST の 2045/12/22 00:00）に 0 へ到達します。

## カスタマイズ

- 目標時刻を変える: `watchface.xml` 内の `2397481200000`（4 箇所）と表示ラベル `2045.12.21` を差し替え
  （新しいエポック ms は `Date.UTC(年, 月-1, 日, 時, 分, 0)` などで算出）
- 配色: `#ff4dd0e1`（シアン）/ `#ff7b5cff`（紫）/ 文字色などを変更
- キャンバスは 450×450 の円形前提。座標を調整する場合は中心 (225,225) を基準に

## 動作確認

Wear OS エミュレータ（API 36 / `Wear_OS_Square`）で APK ビルド・インストール・
実描画・カウントダウン動作までを確認済みです。`SYNC_TO_DEVICE` フォント指定・`%02d` 書式・
秒ドット回転（`[SECOND] * 6`）はいずれも正常に動作します。

- ウォッチフェイスが選択に現れない／`logcat` に
  `[DeclarativeWatchFaceResolver] ... could not be parsed - Resource ID #0x0` が出る場合は、
  `res/xml/watch_face_info.xml` と `res/drawable/preview.png`（上記「実装メモ」参照）が
  揃っているか確認してください。この 2 ファイルは WFF の必須要件です。
- CLI ビルドには JDK 17 以上が必要です（`JAVA_HOME` を JDK 11 に向けていると
  「Gradle requires JVM 17 or later」で失敗します）。
