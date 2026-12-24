# PickInFolder

[English](README.md)

特定のアプリで、フォルダをたどって画像を選べるようにする Xposed/LSPosed（Vector）モジュールです。最近の Android では、すべてのフォルダの写真が混ざって並ぶ写真選択画面が開くことが増え、以前はファイル選択画面が開いていたアプリでも切り替わっていることがあります。PickInFolder は、これを以前と同じシステムのファイル選択画面に戻します。

## フックしている内容

スコープに登録したアプリが選択画面を開くときに、以下の要求を書き換えます。

| アプリからの要求 | モジュール有効時 |
|---|---|
| `PICK_IMAGES`（写真選択画面） | `OPEN_DOCUMENT`（ファイル選択画面） |
| 画像・動画の `GET_CONTENT` | `OPEN_DOCUMENT`（ファイル選択画面） |
| 上記を開くためのアプリ選択メニュー | ファイル選択画面 |
| 同じメニューで、カメラなど他の項目があるもの | メニューは残し、その中の画像選択がファイル選択画面になる |
| PDF など画像・動画以外の `GET_CONTENT` | 変更なし |

選択の前後の動作も調整しています。

- 前回選んだフォルダから始まります。フォルダはアプリごとに記憶します。
- ファイル選択画面では、写真選択画面の枚数上限が効きません。アプリの上限より多く選んだ場合は、先頭から上限までの分だけを渡し、その旨を表示します。

アプリが独自に作った写真一覧は変わりません。

## 必要なもの

- Android 11 以降。
- root 化済みの端末、かつ Xposed 互換のフレームワーク（LSPosed、または Vector などのフォーク）。
- レガシー形式の Xposed モジュール（`xposed_init`、`IXposedHookLoadPackage`）のサポート。LSPosed/Vector はどちらも直接対応しています。

Android 15（HyperOS、LSPosed 2.2.3）と Android 16（カスタム ROM、Vector 2.2）で動作を確認しています。

## インストール方法

1. [Releases](https://github.com/JunMuraKami/PickInFolder/releases) から APK をダウンロードするか、自分でビルドしてください（下記「ビルド方法」参照）。
2. インストールします: `adb install PickInFolder-1.2.0.apk`
3. LSPosed/Vector の管理アプリを開き、モジュール一覧から **PickInFolder** を見つけて有効化してください。
4. モジュールのスコープ画面で、写真選択画面を置き換えたいアプリを追加してください。本モジュールは**デフォルトでスコープが空**の状態で配布されています。ここでアプリを追加するまでは何もフックされません。システムフレームワークを追加しても効果はありません。
5. 対象アプリを強制終了し、次回起動時からフックが有効になるようにしてください。

対象アプリの追加・削除に再ビルドは不要です。スコープの管理はすべて管理アプリの UI から行います。

> **強制終了しても写真選択画面が開く場合は**、一度再起動してから試してください。それでも変わらない場合は、アプリが独自の写真一覧を使っている可能性が高く、本モジュールでは置き換えられません。

## ビルド方法

必要なもの:
- JDK 17
- Gradle 8.7
- `platforms/android-34` を含む Android SDK

```powershell
# デバッグビルド
gradle :module:assembleDebug

# 自分の鍵で署名するリリースビルド
gradle :module:assembleRelease "-PsigningFile=<keystore.properties のパス>"
```

`keystore.properties` には `storeFile`、`storePassword`、`keyAlias` を書きます。鍵自体のパスワードは、キーストアと同じものにしてください。

## プロジェクト構成

```
module/src/main/java/org/pickinfolder/Hook.java   モジュール本体のロジック
module/src/main/assets/xposed_init                フレームワークに読み込ませるクラス名
module/src/main/res/values/, values-ja/           モジュールの説明文（英語・日本語）
testapp/                                          各方式の選択画面を開いて結果をログに出す確認用アプリ
xposed-stubs/                                     Xposed API のスタブ（コンパイル時のみ使用）
```

## 免責事項

本モジュールは、フック対象のアプリがファイルを選ばせる方法を変更します。自分が所有する端末で、動作を変更する権限がある対象アプリに対してのみ使用してください。銀行アプリやゲームなど、改造を検出するアプリをフックすると、動作しなくなったり、利用規約に違反したりする可能性があります。

## ライセンス

MIT — [LICENSE](LICENSE) を参照してください。
