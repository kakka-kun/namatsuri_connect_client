# Namatsuri Visual Client (`namatsuri_visual_client`)

Minecraft **1.21.1** / NeoForge **21.1.267** 向けの**クライアント側専用（オプショナル）**ビジュアル演出 MOD です。  
サーバー側 MOD（`namatsuri_discord`）から送信されるオプショナルパケット（`namatsuri_visual:trigger` / `namatsuri_visual:hud_state`）を受信し、シネマティックな HUD・演出・サイバー風メニュー UI を描画します。

> **オプショナル動作について**  
> ネットワークチャネルはオプショナルとして登録されているため、本 MOD を導入していないクライアントでもサーバーへ接続でき、逆にサーバー側が未対応の環境でも接続エラーを起こしません。

---

## 主な機能

1. **イベント開始シネマティックバナー (`START_EVENT`)**
   - `/start` 実行時などに、タイトル・サブタイトル付きのシネマティックバナーを表示し、クライアント側の効果音とパーティクル（エンドロッド／花火）を再生します。
2. **カスタムイベント HUD カード (`hud_state`)**
   - イベント開催中のステータスバッジ、オンライン人数、経過時間、カスタム情報行を画面上にオーバーレイ表示します。
   - 表示位置・背景不透明度・表示スケールを設定ファイルから変更できます。
3. **ウェルカムトースト演出 (`WELCOME` / `FIRST_WELCOME`)**
   - サーバー入室時・初参加時に、トースト通知と効果音・パーティクル演出を表示します。
4. **テレポートフラッシュ演出 (`TELEPORT_FLASH`)**
   - ランダムテレポート等の際に画面フラッシュ演出、効果音、ポータルパーティクルを再生します。
5. **プライベートチェスト ホバー表示 (`pchest_hover`)**
   - 対象チェストの所有者情報に応じたホバーオーバーレイを表示します。
6. **サイバーチェスト UI 装飾（Mixin）**
   - `参加モード` / `モード選択` 画面を黄色（`#FFD700`）、`交流会`・`全機能`・`TOML設定`・`ボス戦設定`・`ボス報酬`・`プリセット`・`スタート地点`・各種設定セクション画面を水色（`#00E5FF`）のネオン枠付きサイバー風パネルで描画します。
   - メニュー表示時はプレイヤーインベントリ領域を非表示にし、ホバー中のスロットを強調表示します。

---

## ビルド方法

Java 21（JDK 21）がインストールされていれば、Gradle 本体を事前にインストールしていなくても Gradle Wrapper でビルドできます。

Windows (PowerShell):
```powershell
.\gradlew.bat build
```

macOS / Linux:
```bash
./gradlew build
```

ビルドが成功すると、`build/libs/namatsuri_visual_client-2.4.0.jar`（バージョンに応じた JAR）が生成されます。  
この JAR ファイルを Minecraft 1.21.1 / NeoForge (`21.1.267`) クライアントの `mods/` フォルダに配置してください。

---

## 設定ファイル (`config/namatsuri_visual_client-client.toml`)

クライアントを一度起動すると `config/namatsuri_visual_client-client.toml` が生成されます。

```toml
# クライアント側ビジュアル演出設定
[visual]
    # すべてのクライアント側ビジュアル演出を有効にするか
    masterEnabled = true
    # /start 時のシネマティックバナー演出を有効にするか
    enableStartBanner = true
    # イベント開催中のカスタムHUDカードを表示するか
    enableEventHud = true
    # 入室時のウェルカムトースト演出を表示するか
    enableWelcomeToast = true
    # ランダムTP時の画面フラッシュ演出を有効にするか
    enableTeleportFlash = true
    # 演出時のクライアント側パーティクル・効果音を有効にするか
    enableParticlesAndSounds = true
    # カスタムHUDカードの表示位置 (MIDDLE_RIGHT, MIDDLE_LEFT, TOP_RIGHT, TOP_LEFT, TOP_CENTER)
    hudPosition = "MIDDLE_RIGHT"
    # カスタムHUDカードの背景不透明度 (0.2〜1.0)
    hudOpacity = 0.78
    # カスタムHUD・演出UIの表示スケール（小さめ推奨: 0.75）
    hudScale = 0.75
```

### 主な設定項目

| キー | 既定値 | 説明 |
| --- | --- | --- |
| `masterEnabled` | `true` | すべてのクライアント側ビジュアル演出の有効／無効 |
| `enableStartBanner` | `true` | イベント開始時のシネマティックバナー表示 |
| `enableEventHud` | `true` | イベント開催中のカスタム HUD カード表示 |
| `enableWelcomeToast` | `true` | 入室時のウェルカムトースト表示 |
| `enableTeleportFlash` | `true` | ランダム TP 時の画面フラッシュ演出 |
| `enableParticlesAndSounds` | `true` | 演出時のパーティクル・効果音の再生 |
| `hudPosition` | `"MIDDLE_RIGHT"` | HUD カードの位置（`MIDDLE_RIGHT`, `MIDDLE_LEFT`, `TOP_RIGHT`, `TOP_LEFT`, `TOP_CENTER`） |
| `hudOpacity` | `0.78` | HUD カードの背景不透明度（`0.2`〜`1.0`） |
| `hudScale` | `0.75` | HUD・演出 UI の表示スケール（`0.5`〜`1.2`） |

---

## ライセンス

MIT
