# 天氣地圖 WeatherMap — 期末專題計畫

| 項目 | 內容 |
|---|---|
| 課程 | 115 應用軟體實習 |
| 主題 | 天氣地圖（WeatherMap） |
| 組員 | 113360112 鄭世昕（組長 / Hugo）、113360133 鄧家齊 |
| 截止 | 2026-12-31 23:59 |
| 影片標題格式 | `第 N 組_天氣地圖`（N 待補） |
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

| 評分項目 | 分數 | 我們的實作 | 負責 |
|---|---|---|---|
| 動機 | 5 | 第 1 節 | 鄧 |
| 小組分工 | 5 | 第 5 節 + 第 8 節截圖 | 共同 |
| 流程圖 | 10 | 第 3.2 節資料流 → draw.io | 共同 |
| 程式介紹 | 5 | 第 3.3 節檔案架構 | 共同 |
| 結果展示 | 5 | 截圖 + YouTube | 共同 |
| **外部 API 技術** | **10** | `net/WeatherApiClient`（OkHttp + GSON 打 Open-Meteo） | Hugo |
| **課堂技術 ① AsyncTask** | **10** | `net/FetchWeatherTask`（Lab7） | Hugo |
| **課堂技術 ② ListView** | **10** | `adapter/ForecastAdapter`（Lab6） | 鄧 |
| **課堂技術 ③ SQLite** | **10** | `db/FavoriteDbHelper`（Lab11） | 鄧 |
| （備援）課堂技術 ④ Google Map | 10 | `MapActivity`（Lab10） | Hugo |
| **課外技術 ① Lottie** | **15** | `util/WeatherAnimHelper` + `assets/*.json` | 鄧 |
| **課外技術 ② Firebase FCM** | **15** | `fcm/AlertMessagingService` | Hugo |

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

**Java 檔 12 個**（規範要求 ≥ 組員人數 = 2，安全）。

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

### 5.1 四個 PR

分支以**功能**命名，不編號（沒有 issue tracker 就不該有流水號）。

| Branch | 擁有者 | 內容 | 對應評分格 |
|---|---|---|---|
| `feature/scaffold` | 鄧（Hugo 審查合併） | Gradle、Manifest、契約 POJO、空殼類別、Maps 金鑰 | 地基 |
| `feature/map-screen` | Hugo | MapActivity、地圖選點、天氣卡 | GoogleMap |
| `feature/weather-api` | Hugo | WeatherApiClient（OkHttp + GSON）、FetchWeatherTask | 外部 API、AsyncTask |
| `feature/fcm-alert` | Hugo | AlertMessagingService、topic 訂閱 | Firebase |
| `feature/forecast-list` | 鄧 | ForecastActivity、ForecastAdapter、item layout | ListView |
| `feature/favorites-sqlite` | 鄧 | FavoriteDbHelper CRUD、FavoriteActivity、FavoriteAdapter（長按 AlertDialog 刪除） | SQLite |
| `feature/lottie-anim` | 鄧 | WeatherCodeMapper、WeatherAnimHelper、`assets/*.json` | Lottie |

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

## 7. 15 天時程（12/16 → 12/31）

| 日期 | Hugo | 鄧家齊 | 里程碑 |
|---|---|---|---|
| 12/16–17 | 建專案環境、驗證 Maps 金鑰、建 Firebase 專案 | `feature/scaffold` | **契約凍結** |
| 12/18–19 | `map-screen`：地圖選點 | `forecast-list`：ListView 版面（假資料） | |
| 12/20–21 | `weather-api`：OkHttp + AsyncTask | `forecast-list` 完成、`favorites-sqlite`：CRUD | |
| 12/22 | 合併 `map-screen`、`weather-api` | 合併 `forecast-list` | **主線可跑（點地圖→顯示天氣）** |
| 12/23–25 | `fcm-alert`：FCM + topic 訂閱 | `lottie-anim`：動畫 + 最愛頁 | |
| 12/26 | 合併 `fcm-alert` | 合併 `favorites-sqlite`、`lottie-anim` | **功能凍結** |
| 12/27–28 | 寫 API／AsyncTask／Maps／FCM 說明 | 寫 ListView／SQLite／Lottie 說明 | 技術格 60 分文件 |
| 12/29 | 流程圖 + 架構圖 | 比較表 + 動機 + 分工截圖 + 投影片 | 文件 30 分 |
| 12/30 | 錄影（投影片報告 + demo） | demo 腳本、畫面截圖 | |
| 12/31 | 上傳 YouTube、填 7333、Repo 檢查 | buffer | **23:59 死線** |

---

## 8. 繳交截圖清單（分工 5 分）

| 截圖 | 來源 |
|---|---|
| 分支圖 | `git log --graph --all --oneline --decorate` |
| PR 列表 | GitHub → Pull requests → Closed（7 個 `Merged`） |
| Branches 頁 | GitHub → Branches（每個分支標 `Merged`） |
| commit 分工 | `git shortlog -sn --all` |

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

## 10. 待補清單

- [x] `google-services.json`（放 `app/`，已 gitignore；沒拿到檔案的組員仍可編譯，只是推播停用）
- [x] Lottie 動畫：八支（`sunny` / `partly_cloudy` / `overcast` / `fog` / `drizzle` / `rain` / `snow` / `thunder`），
      來源 Meteocons（MIT），授權與對照見 `app/src/main/assets/ANIMATIONS.txt`
- [ ] App 圖示（`res/mipmap-*`，目前用 Android 預設圖示）
- [ ] 組別號碼 N（影片標題要用）
