# 天氣地圖 WeatherMap

**115 應用軟體實習・期末專題**

| | |
|---|---|
| 組員 | 113360112 鄭世昕（組長）、113360133 鄧家齊 |
| GitHub | <https://github.com/Hugo-0529/APP_Final_project> |
| Demo 影片 | 待補（YouTube，標題格式「第 N 組_天氣地圖」） |
| 投影片 | 待補（同時上傳 YouTube 與 7333.italkutalk.com 的 Final Project / Upload） |
| Android | 純 Java、minSdk 24 / targetSdk 37、`tw.weathermap.app` |

## 一句話介紹

**在地圖上點任意一點，查該座標的即時天氣與 7 天預報。**

市面上的天氣 App 都要你先「選一個既有城市」；這個 App 讓你直接點登山口、海邊、
或任何沒有氣象站的鄉鎮——座標就是查詢的單位，不需要先知道地名。

## 功能

| 畫面 | 檔案 | 功能 |
|---|---|---|
| 主畫面 | `MapActivity` | Google Map 選點、反查地名、底部天氣卡（溫度／天氣／Lottie 動畫）、加入最愛、進入預報與最愛頁 |
| 7 天預報 | `ForecastActivity` |該座標未來 7 天的逐日預報，每列有天氣動畫、最高／最低溫 |
| 我的最愛 | `FavoriteActivity` | SQLite 存的地點清單；點擊看該地預報、長按 `AlertDialog` 確認後刪除 |
| 豪雨推播 | `AlertMessagingService` | 訂閱 FCM topic `heavy_rain_alert`，收到豪雨特報時跳通知，點通知回到地圖 |

## 評分項目 ↔ 程式碼對照

> 每一格都附上程式碼位置，方便助教直接跳到實作。

| 評分格 | 分數 | 技術 | 程式碼 |
|---|---|---|---|
| 外部 API | 10 | OkHttp 發 HTTP GET＋GSON 解析，打 Open-Meteo（免金鑰） | [`WeatherApiClient.fetch()`](app/src/main/java/tw/weathermap/app/net/WeatherApiClient.java#L56) |
| 課堂技術一 | 10 | **AsyncTask**（Lab7）：`doInBackground` 丟背景、`onPostExecute` 回主執行緒 | [`FetchWeatherTask`](app/src/main/java/tw/weathermap/app/net/FetchWeatherTask.java#L45) |
| 課堂技術二 | 10 | **ListView＋BaseAdapter＋ViewHolder**（Lab6）：`convertView` 回收再利用 | [`ForecastAdapter.getView()`](app/src/main/java/tw/weathermap/app/adapter/ForecastAdapter.java#L70) |
| 課堂技術三 | 10 | **SQLite**（Lab11）：`SQLiteOpenHelper`、`ContentValues`、參數化 where | [`FavoriteDbHelper`](app/src/main/java/tw/weathermap/app/db/FavoriteDbHelper.java#L61) |
| 課堂技術（備援） | — | **Google Map**（Lab10）：`SupportMapFragment`＋`getMapAsync`＋`OnMapClickListener` | [`MapActivity.onMapReady()`](app/src/main/java/tw/weathermap/app/MapActivity.java#L135) |
| 課外技術一 | 15 | **Lottie**：Bodymovin JSON 向量動畫，依 WMO 天氣代碼切換，共用於地圖頁與預報清單 | [`WeatherAnimHelper.play()`](app/src/main/java/tw/weathermap/app/util/WeatherAnimHelper.java#L36)、[`WeatherCodeMapper.animationAsset()`](app/src/main/java/tw/weathermap/app/util/WeatherCodeMapper.java#L48) |
| 課外技術二 | 15 | **Firebase Cloud Messaging**：topic 訂閱、前景／背景兩條通知路徑、Android 13 執行時權限 | [`AlertMessagingService`](app/src/main/java/tw/weathermap/app/fcm/AlertMessagingService.java#L58) |
| 其他課堂技術 | — | Activity 跳轉與 `Intent` 傳參、`Toast`、`AlertDialog`、`Geocoder` 反查地名、edge-to-edge insets 處理 | 見各 Activity |

課堂技術實作 4 個（AsyncTask／ListView／SQLite／Google Map），投影片列 3 個，
多出來的 Google Map 當備援。

## 建置與執行

```bash
# 1. 專案根目錄建立 local.properties（不進版控）
cat > local.properties <<'EOF'
sdk.dir=<你的 Android SDK 路徑>
MAPS_API_KEY=<課程提供的 Google Maps 金鑰>
EOF

# 2. 建置
./gradlew assembleDebug
# 產出 app/build/outputs/apk/debug/app-debug.apk
```

- 也可以直接用 Android Studio 開啟，等 Gradle Sync 後按 Run。
- **推播是選配**：把 Firebase Console 下載的 `google-services.json` 放進 `app/` 才會啟用
  （同樣不進版控）。沒有這個檔案一樣可以編譯執行，只是推播停用。
- 測試推播：Firebase Console → Messaging → 對 topic **`heavy_rain_alert`** 發送。
- 金鑰與 `google-services.json` 都列在 `.gitignore`，repo 是 public，不會外洩。

## 專案結構

```
app/src/main/java/tw/weathermap/app/
├── MapActivity.java                 主畫面：地圖選點＋天氣卡              （鄭世昕）
├── ForecastActivity.java            7 天預報頁                            （鄧家齊）
├── FavoriteActivity.java            我的最愛頁                            （鄧家齊）
├── net/
│   ├── WeatherApiClient.java        OkHttp＋GSON 打 Open-Meteo            （鄭世昕）
│   ├── FetchWeatherTask.java        AsyncTask 背景查詢                    （鄭世昕）
│   └── ReverseGeocodeTask.java      Geocoder 反查地名                    （鄭世昕）
├── fcm/
│   └── AlertMessagingService.java   FCM 收訊與通知                        （鄭世昕）
├── adapter/
│   ├── ForecastAdapter.java         預報 ListView Adapter                （鄧家齊）
│   └── FavoriteAdapter.java         最愛 ListView Adapter                （鄧家齊）
├── db/
│   └── FavoriteDbHelper.java        SQLite CRUD                          （鄧家齊）
├── util/
│   ├── WeatherCodeMapper.java       WMO 天氣代碼→中文／動畫檔名            （鄧家齊）
│   └── WeatherAnimHelper.java       Lottie 播放與切換                    （鄧家齊）
└── data/                            【共用契約】回應用 POJO，欄位名不可更動
    ├── WeatherResponse.java  Current.java  Daily.java
    └── DailyForecast.java    Favorite.java
```

共 **17 個 Java 檔、5 個 Layout**（規範要求「至少組員人數個」，本組 2 人）。

資料流：`點擊地圖 → LatLng → FetchWeatherTask（背景）→ WeatherApiClient → GSON →
WeatherResponse → 主執行緒更新天氣卡與 Lottie`；預報頁與最愛頁走同一份 `WeatherResponse`。

## 分工與 Git 流程

- 分支以功能命名、不編號；每個功能一個 branch、一個 PR。
- **合併一律用 merge commit，不用 squash**，merge 後不刪分支——分支圖就是分工證據。
- 組長（鄭世昕）在 GitHub 上審查並合併到 `main`。

| Branch | 負責 | 內容 |
|---|---|---|
| `feature/scaffold` | 鄧家齊 | Gradle、Manifest、資料契約、模組簽章 |
| `feature/map-screen` | 鄭世昕 | 地圖選點、天氣卡 |
| `feature/weather-api` | 鄭世昕 | OkHttp＋GSON、AsyncTask |
| `feature/fcm-alert` | 鄭世昕 | FCM topic 推播 |
| `feature/forecast-list` | 鄧家齊 | ListView＋ViewHolder、WMO 對照 |
| `feature/favorites-sqlite` | 鄧家齊 | SQLite CRUD、最愛頁、長按刪除 |
| `feature/lottie-anim` | 鄧家齊 | 八支天氣動畫、動畫切換邏輯 |
| `fix/forecast-ui` | 鄧家齊 | 預報列 icon、返回按鈕、預報改用真實資料 |

詳細的設計決策、契約凍結清單、時程與待補事項見 **[PLAN.md](PLAN.md)**。

## 第三方素材與授權

| 素材 | 来源 | 授權 |
|---|---|---|
| 天氣動畫（8 支 JSON） | [Meteocons](https://github.com/basmilius/meteocons) by Bas Milius | MIT（見 `app/src/main/assets/ANIMATIONS.txt`）|
| 天氣資料 | [Open-Meteo](https://open-meteo.com/) | 免費、免金鑰 |
| 地圖 | Google Maps SDK | 課程提供之金鑰，經 `local.properties` 注入 |
| 動畫播放 | [Lottie Android](https://github.com/airbnb/lottie-android) | Apache-2.0 |
| 推播 | Firebase Cloud Messaging | Google |

## 尚待補充

- [ ] Demo 影片（YouTube，標題「第 N 組_天氣地圖」，需包含投影片報告與程式 demo）
- [ ] 投影片第一頁放上 GitHub 連結與 YouTube 連結
- [ ] 組別號碼 N
- [ ] App 圖示（目前是 Android 預設圖示）
