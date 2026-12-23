# 天氣地圖 WeatherMap — 期末專題計畫

| 項目 | 內容 |
|---|---|
| 課程 | 115 應用軟體實習 |
| 主題 | 天氣地圖（WeatherMap） |
| 組員 | 113360112 鄭世昕（組長 / Hugo）、113360133 鄧家齊 |
| 截止 | 2026-12-31 23:59 |
| 影片標題格式 | `第 N 組_天氣地圖`（N 待補） |
| 開發狀態 | **功能開發完成（2026-12-23）**，程式碼無遺留 TODO；剩文件、投影片、影片 |
| Package / applicationId | `tw.weathermap.app` ⚠ 綁定金鑰與 Firebase 後**不可再改** |

---

## 1. 題目與動機

> 市面上的天氣 App 都要你先「選一個既有城市」；我們讓你在**地圖上點任意一點**——登山口、海邊、某個沒有氣象站的鄉鎮——直接查該座標的即時天氣與 7 天預報，並可加入最愛離線查看、訂閱豪雨推播。

這個敘事同時回答了「為什麼非用 Google Map 不可」，避免技術被質疑是硬塞的。

**與其他 App 的差異（投影片比較表用）**

| | **WeatherMap（我們）** | 中央氣象署 W-生活氣象 | Windy | AccuWeather |
|---|---|---|---|---|
| 地圖任意點查詢 | O | X | O | X |
| 7 天預報 | O | O | O | O |
| 我的最愛（離線可看） | O | O | X | O |
| 天氣動畫 | O | X | X | O |
| 豪雨主動推播 | O | O | X | X |

---

## 2. 評分項目對照表（100 分）

| 評分項目 | 分數 | 我們的實作 | 程式碼 | 狀態 |
|---|---|---|---|---|
| 動機 | 5 | 第 1 節 | — | ✅ 文字已定，待放進投影片 |
| 小組分工 | 5 | 第 5 節＋第 8 節截圖 | — | ⚠️ 截圖待拍、**作者欄位問題待處理（見第 10 節）** |
| 流程圖 | 10 | 第 3.2 節資料流 | — | ❌ 待畫（要有開始→結束、判斷條件、迴圈） |
| 程式介紹 | 5 | 第 3.3 節檔案架構＋README | — | ⚠️ 架構已有，待補 function／library 條列與解釋 |
| 結果展示 | 5 | 實機截圖＋YouTube | — | ❌ 待錄影 |
| **外部 API** | **10** | OkHttp＋GSON 打 Open-Meteo | `net/WeatherApiClient.java:56` | ⚠️ 程式完成並實機驗證，**缺「程式碼片段＋詳細解釋」** |
| **課堂技術① AsyncTask** | **10** | 背景查詢、結果回主執行緒 | `net/FetchWeatherTask.java:45` | ⚠️ 同上，缺程式碼片段＋解釋 |
| **課堂技術② ListView** | **10** | BaseAdapter＋ViewHolder＋convertView 回收 | `adapter/ForecastAdapter.java:70` | ⚠️ 同上，缺程式碼片段＋解釋 |
| **課堂技術③ SQLite** | **10** | SQLiteOpenHelper＋ContentValues＋參數化 where | `db/FavoriteDbHelper.java:61` | ⚠️ 同上，缺程式碼片段＋解釋 |
| （備援）Google Map | — | SupportMapFragment＋getMapAsync＋點擊選點 | `MapActivity.java:135` | ✅ 程式完成（不列進投影片的三格） |
| **課外技術① Lottie** | **15** | 8 支 JSON 動畫依 WMO 代碼切換 | `util/WeatherAnimHelper.java:36` | ⚠️ 同上，缺程式碼片段＋解釋 |
| **課外技術② Firebase FCM** | **15** | topic 訂閱、前景／背景兩條通知路徑 | `fcm/AlertMessagingService.java:58` | ⚠️ 同上，缺程式碼片段＋解釋 |

> **評量表說明 PDF 明確要求每一格都要「附上程式碼片段與詳細解釋」。**
> 也就是說 **70 分**的技術格（10＋10＋10＋10＋15＋15），程式只完成一半，另一半是文件。見第 11 節。
> （其餘 30 分＝動機 5＋分工 5＋流程圖 10＋程式介紹 5＋結果展示 5，合計 100。）

> **課堂技術做 4 個、投影片只寫 3 個。** 多出來的那一個是備援：若 Google Map 金鑰失效，仍能穩拿 30 分。
> 每人只需對自己負責的格子負責口試。

---

## 3. 系統架構

### 3.1 三個畫面

| 畫面 | 內容 |
|---|---|
| `MapActivity`（主） | 地圖、點擊選點、底部天氣卡（溫度／狀況／Lottie）、「7 天預報」「加入最愛」 |
| `ForecastActivity` | 7 天預報清單 |
| `FavoriteActivity` | 我的最愛城市清單（長按刪除） |

### 3.2 資料流（流程圖骨架）

```
開始
 └─ MapActivity 顯示地圖
     └─ 使用者點擊地圖  ──> LatLng
         └─ Geocoder 反查地名（失敗則顯示經緯度）
             └─ FetchWeatherTask (AsyncTask) 進入背景執行緒
                 └─ WeatherApiClient.fetch(lat, lon)
                     ├─ OkHttp 發出 HTTP GET（Open-Meteo）
                     ├─ GSON 解析 JSON → WeatherResponse
                     └─ 成功？
                         ├─ 是 → onPostExecute 回主執行緒
                         │       ├─ 更新溫度／天氣文字
                         │       └─ WeatherAnimHelper 依 weatherCode 播放 Lottie
                         └─ 否 → Toast 顯示錯誤，結束
                     └─ 使用者按「加入最愛」→ FavoriteDbHelper.add() → SQLite
                         └─ FavoriteActivity 讀 getAll() 顯示清單
結束
```

### 3.3 檔案架構與所有權

> **規則：一個檔案只有一個人能改。** 這是兩人能平行開發而不衝突的唯一辦法。

```
app/src/main/java/tw/weathermap/app/
├── MapActivity.java               Hugo   地圖選點 + 天氣卡
├── net/WeatherApiClient.java      Hugo   OkHttp + GSON       → 外部 API 10 分
├── net/ReverseGeocodeTask.java    Hugo   Geocoder 反查地名
├── net/FetchWeatherTask.java      Hugo   AsyncTask           → 課堂 10 分
├── fcm/AlertMessagingService.java Hugo   FCM 推播            → 課外 15 分
├── ForecastActivity.java          鄧     7 天預報頁
├── adapter/ForecastAdapter.java   鄧     BaseAdapter         → 課堂 10 分
├── FavoriteActivity.java          鄧     最愛清單頁（點擊看預報／長按 AlertDialog 刪除）
├── adapter/FavoriteAdapter.java  鄧     最愛清單 Adapter
├── db/FavoriteDbHelper.java       鄧     SQLite CRUD         → 課堂 10 分
├── util/WeatherCodeMapper.java    鄧     WMO code 對照
├── util/WeatherAnimHelper.java    鄧     Lottie 播放         → 課外 15 分
└── data/*.java                   【契約】任何人都不可改欄位名稱
```

**Java 檔 17 個、Layout 5 個**（規範要求「至少組員人數個」= 2，安全）。
程式碼中已無遺留 `TODO`／`FIXME`（2026-12-23 以 grep 確認）。

---

## 4. 共用契約（scaffold 分支合併後定案，不可修改）

改動這些簽章會讓另一個人的程式編不過。要改，先在群組講。

```java
// net/WeatherApiClient.java
public static WeatherResponse fetch(double latitude, double longitude) throws IOException;

// net/FetchWeatherTask.java
public FetchWeatherTask(double lat, double lon, FetchWeatherTask.Callback callback);
public interface Callback {
    void onWeatherLoaded(WeatherResponse response);
    void onWeatherError(String message);
}

// db/FavoriteDbHelper.java
public long add(String name, double latitude, double longitude);
public void delete(long id);
public List<Favorite> getAll();
public boolean exists(double latitude, double longitude);

// adapter/ForecastAdapter.java
public ForecastAdapter(Context context);
public void setData(List<DailyForecast> data);

// util/WeatherAnimHelper.java
public static void play(LottieAnimationView view, int weatherCode);

// util/WeatherCodeMapper.java
public static String describe(int weatherCode);
public static String animationAsset(int weatherCode);
```

**資料物件**

- `WeatherResponse` { latitude, longitude, timezone, current, daily }
- `Current` { time, temperature, weatherCode }
- `Daily` { time[], weatherCode[], tempMax[], tempMin[] } + `toForecastList()`
- `DailyForecast` { date, weatherCode, tempMax, tempMin }
- `Favorite` { id, name, latitude, longitude }

**API URL（已實測可用，免金鑰）**

```
https://api.open-meteo.com/v1/forecast?latitude={lat}&longitude={lon}
  &current=temperature_2m,weather_code
  &daily=weather_code,temperature_2m_max,temperature_2m_min
  &timezone=auto&forecast_days=7
```

---

## 5. Git 協作規範

### 5.1 分支與 PR 一覽（實際）

分支以**功能**命名，不編號（沒有 issue tracker 就不該有流水號）。

| Branch | 擁有者 | 內容 | 對應評分格 | 狀態 |
|---|---|---|---|---|
| `feature/scaffold` | 鄧 | Gradle、Manifest、契約 POJO、模組簽章 | 地基 | ✅ PR #2 merged |
| `fix/lottie-asset-path` | 鄧 | 動畫改放 `assets/`，修啟動閃退 | Lottie 前置修復 | ✅ PR #4 merged |
| `feature/forecast-list` | 鄧 | ForecastActivity、ForecastAdapter、item layout | ListView | ✅ PR #3 merged |
| `feature/favorites-sqlite` | 鄧 | CRUD、最愛頁、長按 AlertDialog 刪除 | SQLite | ✅ PR #5 merged |
| `docs/agent-conventions` | 鄧 | AGENTS.md、兩個可重用 skill | 協作規範 | ✅ PR #6 merged |
| `feature/lottie-anim` | 鄧 | 8 支動畫、動畫切換邏輯 | Lottie | ✅ PR #11 merged |
| `fix/forecast-ui` | 鄧 | 預報列 icon、返回按鈕、預報改用真實 API | ListView／AsyncTask 收尾 | 🟡 PR #12 open |
| `feature/map-screen` | Hugo | MapActivity、地圖選點、天氣卡 | GoogleMap | ✅ PR #7 merged |
| `feature/weather-api` | Hugo | OkHttp＋GSON、AsyncTask | 外部 API、AsyncTask | ✅ PR #8 merged |
| `feature/fcm-alert` | Hugo | FCM topic 推播 | Firebase | ✅ PR #9 merged |
| `claude/loving-goldberg-nwywbm` | Hugo | 與上三者內容重複的一次合併 | — | ✅ PR #10 merged（⚠️ 見第 10 節） |

### 5.2 三條硬規則

1. **用「Create a merge commit」，不要用 Squash and merge。**
   Squash 會把分支壓成直線，分支圖上看不到 `feature/*`，等於白開分支。
2. **`feature/scaffold` 合併後，`AndroidManifest.xml`、`build.gradle.kts`、`settings.gradle.kts` 誰都不准再改。**
   金鑰、權限、依賴一次到位。唯一例外：`feature/fcm-alert` 加入 Firebase 時需要動這兩個檔（先把 `google-services.json` 準備好）。
3. **branch 生命週期 ≤ 3 天**，merge 完再開下一個。不要一次把分支全開出來。

### 5.3 PR 說明格式

```
## 做了什麼
## 為什麼這樣做
## 對應評分格
```

繳交時這三段直接變成投影片「程式介紹」的素材。

---

## 6. 環境設定

### 6.1 每個人要自己做的兩件事

1. 在專案根目錄建立 `local.properties`（**不會進版控**）：

```properties
sdk.dir=<你的 Android SDK 路徑>
MAPS_API_KEY=<課程提供的金鑰，向組長索取>
```

2. 用 Android Studio 開啟專案，等 Gradle Sync 完，按 Run。

### 6.2 本機環境注意事項

- **`JAVA_HOME` 不能用 `/usr/lib/jvm/java-25-openjdk`**（那是 JRE-only，沒有 javac），要用有 `bin/javac` 的 JDK，例如 `/usr/lib/jvm/java-27`。
- Gradle 9.6.0 + AGP 9.4.1 + `compileSdk 37`。
- 命令列建置：`./gradlew assembleDebug`，產出 `app/build/outputs/apk/debug/app-debug.apk`。

### 6.3 金鑰不進版控的理由

`MAPS_API_KEY` 由 `local.properties` 經 `manifestPlaceholders` 注入。repo 是 public，把金鑰寫進 `AndroidManifest.xml` 等於公開給全世界（可能被盜用導致額度耗盡）。`google-services.json` 同樣列入 `.gitignore`。

---

## 7. 時程（實際進度與剩餘）

**功能開發已於 12/23 完成，提前於原計畫。** 以下是實際走過的，以及剩下要做的。

| 日期 | 實際完成 |
|---|---|
| 12/16–17 | 環境、Maps 金鑰驗證、`feature/scaffold`（契約凍結）、`forecast-list`、`favorites-sqlite`、`docs/agent-conventions` |
| 12/18–22 | Lottie 路徑修復、八支動畫與切換邏輯（`feature/lottie-anim`） |
| 12/23 | Hugo 三個模組合併（`map-screen`／`weather-api`／`fcm-alert`）；FCM 實機收推播成功；`fix/forecast-ui`（預報 icon、返回按鈕、真實資料） |

**剩下 8 天（12/23 → 12/31），全部是文件與影片，不再寫功能：**

| 日期 | 要產出 | 對應分數 |
|---|---|---|
| 12/24 | 六個技術格的「程式碼片段＋詳細解釋」文件（`docs/tech-notes.md`） | 70 分的另一半 |
| 12/25 | 流程圖（含判斷與迴圈）＋系統架構圖 | 流程圖 10＋程式介紹 5 |
| 12/26 | App 功能比較表（至少 3 個 App，逐格查證）＋分工頁（姓名學號＋分支圖＋commit 截圖） | 動機 5＋分工 5 |
| 12/27–28 | 投影片定稿（第一頁放 GitHub＋YouTube 連結） | 含上述全部 |
| 12/29 | 錄影：投影片報告＋程式 demo，標題「第 N 組_天氣地圖」 | 結果展示 5 |
| 12/30 | 上傳 YouTube、投影片上傳 **7333.italkutalk.com → Final Project / Upload**、repo 最後檢查 | 繳交 |
| 12/31 | buffer，23:59 死線 | |

## 8. 繳交截圖清單（分工 5 分）

| 截圖 | 來源 |
|---|---|
| 分支圖 | `git log --graph --all --oneline --decorate` |
| PR 列表 | GitHub → Pull requests → Closed（12 個 PR，11 個 `Merged`） |
| Branches 頁 | GitHub → Branches（每個分支標 `Merged`） |
| commit 分工 | `git shortlog -sn --all`（⚠️ 目前會出現第三個作者名 `Claude`，見第 10 節） |

> **merge 後先不要按 Delete branch**，等繳交完再刪，否則 Branches 頁會空掉。

---

## 9. 交辦事項（需要 Hugo 的 repo admin 權限）

鄧的帳號（Tamako-yaki）只有 push 權限，以下三件事**只能由組長做**：

- [ ] Settings → Branches → 對 `main` 開保護：Require a pull request before merging

> **關於 Master 的命名（已決定不採用）**
> 規範原文寫「合併在 Master 分支」，本專案沿用 GitHub 預設的 `main`，兩者是同一概念。
> 投影片的分工頁會加一句「本專案主分支名為 `main`（GitHub 預設命名）」，避免評審對字面產生疑問。
> 若日後仍想改成 `master`，必須在還沒有任何功能分支合併之前做；一旦開始合併，改名會造成所有 PR 與組員的本地 clone 失效。
- [x] 在 Firebase Console 建立專案（package `tw.weathermap.app`，專案 `java-app-final-project-28e2e`），
      `google-services.json` 放在 `app/`（已 gitignore，不進版控）

---

## 10. 待補清單與風險

### 10.1 一定要補的（影響繳交）

- [ ] **組別號碼 N**（影片標題「第 N 組_天氣地圖」要用）
- [ ] **Demo 影片**：YouTube，標題格式 `組別_題目`，內容須同時包含**投影片報告與程式 demo**
- [ ] **投影片第一頁**放 GitHub 連結＋YouTube 連結（規範第 7 點）
- [ ] **投影片上傳 7333.italkutalk.com → Final Project / Upload**（規範第 2 點，容易漏）
- [ ] 六個技術格的「程式碼片段＋詳細解釋」（見第 11 節）
- [ ] 流程圖（需有開始→結束、判斷條件、迴圈）＋系統架構圖
- [ ] App 功能比較表：至少 3 個其他 App，**逐格查證後再定稿**（第 1 節的表是初稿，
      尤其 Windy 的「我的最愛」與 AccuWeather 的「天氣動畫」這兩格沒有查證）

### 10.2 分工頁的作者欄位問題（需要 Hugo 決定）

`git shortlog -sn --all` 目前長這樣：

```
    23  Tamako-yaki
     8  Hugo
     4  Claude
```

Hugo 的三個模組（`map-screen`、`weather-api`、`fcm-alert`）是用 AI 輔助工具寫的，
那 4 個 commit 的作者欄位是 `Claude <noreply@anthropic.com>`，另外 PR #10
（`claude/loving-goldberg-nwywbm`）還把同樣的功能再合併了一次。

分支圖與 commit 截圖是分工 5 分的證據，出現第三個作者名容易被誤讀成「有第三位成員」
或「程式不是自己寫的」。兩條路，二擇一：

1. **改寫作者欄位**：把那 4 個 commit 的 author 改成 Hugo 的 GitHub 帳號
   （`git rebase`＋`--author`，合併到 `main` 的部分需要 force push，要全組停手配合）。
2. **保留歷史、在投影片分工頁加註**：例如「部分模組以 AI 輔助工具生成，
   經負責組員逐行審閱、修改並以實機驗證」，並且**口試時 Hugo 一定要能說明
   自己那三個模組的每一行**——規範第 5 點要求的就是「對自己負責的部分要能回答提問」。

> 這件事只影響「證據怎麼看起來」，不影響程式本身；但建議 12/26 前決定，別留到錄影當天。

### 10.3 已完成

- [x] `google-services.json`（放 `app/`，已 gitignore；沒拿到檔案的組員仍可編譯，只是推播停用）
- [x] Firebase 專案建立（`java-app-final-project-28e2e`），FCM 實機收推播成功
- [x] Lottie 動畫八支（Meteocons，MIT），授權見 `app/src/main/assets/ANIMATIONS.txt`
- [x] 預報頁改用真實 API 資料（不再有寫死的展示資料）
- [x] 預報列天氣 icon、兩個子頁面返回按鈕
- [x] 程式碼無遺留 TODO／FIXME
- [x] App 啟動圖示：定位圖釘＋太陽，自適應圖示（`mipmap-anydpi-v26/`）＋五種密度 PNG，
      產生腳本 `tools/generate_launcher_icons.py`

---

## 11. 文件交付清單（剩下要做的，逐項對應評分）

規範與評量表說明 PDF 重讀後整理。**程式部分已完成，以下全部是文件。**

| # | 交付物 | 評分 | 必備內容（原文要求） | 狀態 |
|---|---|---|---|---|
| 1 | `docs/tech-notes.md` 六個技術格說明 | 70 | 每格都要「**程式碼片段＋詳細解釋**」 | ❌ |
| 2 | 流程圖 | 10 | 從「開始」到「結束」，標示主要處理步驟、**判斷條件與迴圈** | ❌ |
| 3 | 系統架構圖＋檔案功能說明 | 5（程式介紹） | 整體架構、各檔案功能與模組分工、條列 function／library／演算法 | ⚠️ 架構已有（§3.3、README），待成圖與條列 |
| 4 | App 功能比較表 | 含在動機／功能介紹 | **至少三個**其他 App，Table 列出差異，說明參考哪個 App 為雛形與特色 | ⚠️ 初稿在第 1 節，待查證 |
| 5 | 投影片 | 含以上全部 | 主題、動機、別人功能介紹（≥3）、自己功能介紹、系統架構、流程圖、分工（**附分支圖**）、程式介紹、GitHub 連結、YouTube 連結；**第一頁放 GitHub＋YouTube** | ❌ |
| 6 | Demo 影片 | 5（結果展示） | 含投影片報告＋程式 demo；標題 `第 N 組_天氣地圖`；說明執行方式與實際成果 | ❌ |
| 7 | 分工證據截圖 | 5（小組分工） | 姓名＋學號＋負責內容、commit 分工截圖、每人不同 branch、組長在 GitHub 上有效 Merge | ⚠️ 待拍，先處理 §10.2 |
| 8 | 上傳 | 繳交 | GitHub public ✅；投影片上傳 **7333.italkutalk.com**；影片上傳 YouTube | ❌ |

### 11.1 六個技術格建議的說明骨架

每一格用同一個格式，寫起來最快，也最好對答案：

```
### 技術格名（分數）
- 課堂出處：Lab幾、課堂上怎麼教的
- 我們用在哪：檔案與方法（附連結）
- 程式碼片段：10–20 行關鍵代碼
- 為什麼這樣寫：與課堂範例的差異、踩過的坑、實機驗證結果
```

| 技術格 | 檔案 | 可以講的重點 |
|---|---|---|
| 外部 API 10 | `net/WeatherApiClient.java` | OkHttp 的 call／Response 關閉、GSON `@SerializedName` 對 JSON key、為何選免金鑰的 Open-Meteo、IOException 統一成一種錯誤給呼叫端 |
| AsyncTask 10 | `net/FetchWeatherTask.java` | `doInBackground`／`onPostExecute` 執行緒分界、`cancel(true)` 後不會更新 UI、Deprecated 但課堂指定使用 |
| ListView 10 | `adapter/ForecastAdapter.java` | `convertView` 回收、ViewHolder 避免重複 `findViewById`、`notifyDataSetChanged` |
| SQLite 10 | `db/FavoriteDbHelper.java` | `onCreate`/`onUpgrade`、`ContentValues` 避免 SQL 注入、參數化 `where`、用座標誤差判斷「同一個地點」 |
| Lottie 15 | `util/WeatherAnimHelper.java`＋`assets/` | 向量 JSON 逐格重繪 Path、8 支共 110 KB vs 每密度一組 PNG、`setTag` 避免重複播放、資產放在 `assets/` 而非 `res/raw/` 的坑 |
| Firebase 15 | `fcm/AlertMessagingService.java` | topic vs token、前景 `onMessageReceived`／背景系統通知兩條路徑、通知頻道、Android 13 執行時權限、`google-services.json` 不進版控的設計 |

