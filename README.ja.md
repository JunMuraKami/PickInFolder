# PickInFolder

[English](README.md) | **日本語**

選んだアプリの写真選択画面を、フォルダをたどって選ぶ画面に置き換えるLSPosedモジュールです。

## 背景

Androidの写真選択画面は、すべてのフォルダの写真を新しい順にまとめて表示します。画像をフォルダで整理していても、目的の1枚を探すには、関係のない写真の中をスクロールすることになります。

どの選択画面を開くかはアプリ側が決めていて、Androidの設定には、これを切り替える項目が見当たりません。以前はファイル選択が開いていた昔ながらの方法（`GET_CONTENT`）でも、画像では写真選択画面が開く端末があります。

PickInFolderは、このどちらもシステムのファイル選択に置き換えるので、目的のフォルダを直接開いて選べます。

## 必要なもの

- Android 11以降
- rootと、LSPosedまたは互換の環境（Vectorなど）

Android 15（HyperOS、LSPosed 2.2.3）とAndroid 16（カスタムROM、Vector 2.2）で動作を確認しています。

## 使い方

1. [Releases](https://github.com/JunMuraKami/PickInFolder/releases)のAPKを入れて、LSPosedで**PickInFolder**を有効にします。
2. 使いたいアプリにチェックを入れます。システムフレームワークを選んでも効きません。
3. そのアプリを強制停止して、開き直します。

## 動作

- `PICK_IMAGES`と、画像・動画の`GET_CONTENT`で、代わりにシステムのファイル選択（`OPEN_DOCUMENT`）を開きます。
- 前回選んだフォルダから始まります。フォルダはアプリごとに記憶します。
- アプリの上限より多く選ぶと、先頭から上限までの分だけを渡し、その旨を表示します。

## 制限

- アプリが独自に作った写真一覧は変わりません。
- 銀行やゲームなど、改造を検出するアプリでは使わないでください。

## ビルド

JDK 17、Gradle 8.7、Android SDK（platform 34）が必要です。

```
gradle :module:assembleDebug
```

`testapp`は、各方式の選択画面を開いて結果をログに出す確認用アプリです。
`xposed-stubs`は、コンパイルにだけ使うXposed APIの宣言で、APKには入りません。

## ライセンス

[MIT](LICENSE)
