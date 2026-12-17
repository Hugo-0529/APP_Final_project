# 應用軟體實習 期末專題 — 天氣地圖 WeatherMap

在地圖上點任意一點，查該座標的即時天氣與 7 天預報。

> 完整的設計、分工、時程與評分對照請看 **[PLAN.md](PLAN.md)**。
> 給 AI agent 的工作規範見 **[AGENTS.md](AGENTS.md)**，可重用的流程在 `.agents/skills/`。

## 組員

| 學號 | 姓名 | 負責 |
|---|---|---|
| 113360112 | 鄭世昕（組長） | 地圖、外部 API、AsyncTask、Firebase FCM |
| 113360133 | 鄧家齊 | ListView、SQLite、Lottie、UI 資源 |

## 使用到的技術

| 類別 | 技術 |
|---|---|
| 外部 API | [Open-Meteo](https://open-meteo.com/)（免金鑰）+ OkHttp + GSON |
| 課堂技術 | AsyncTask、ListView、SQLite、Google Map |
| 課外技術 | Lottie（向量動畫）、Firebase Cloud Messaging（推播） |

## 快速開始

1. 在專案根目錄建立 `local.properties`（此檔不進版控）：

   ```properties
   sdk.dir=<你的 Android SDK 路徑>
   MAPS_API_KEY=<課程提供的金鑰，向組長索取>
   ```

2. 用 Android Studio 開啟專案，等 Gradle Sync 完成。

3. 按 Run，或命令列建置：

   ```bash
   ./gradlew assembleDebug
   ```

   產出：`app/build/outputs/apk/debug/app-debug.apk`

## 目前進度

- [x] 專案骨架、Gradle 設定、資料契約（POJO）
- [ ] 地圖選點 + 天氣查詢（`feature/02-map-and-weather`）
- [ ] 7 天預報清單（`feature/03-forecast-list`）
- [ ] 我的最愛（SQLite）+ Lottie 動畫（`feature/04-favorites-lottie`）
- [ ] Firebase 推播

各類別尚未實作的部分以 `TODO(PRxx)` 標記，用 IDE 搜尋 `TODO` 即可看到自己負責的項目。
