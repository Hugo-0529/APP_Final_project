# AGENTS.md

給任何在這個 repo 工作的 AI agent（以及接手的人）。

專案：**天氣地圖 WeatherMap** — 地圖上點任一位置查該座標天氣。
專案計畫、評分對照、分工與時程在 [PLAN.md](PLAN.md)，**動工前先讀**。

## 建置與驗證

```bash
export JAVA_HOME=/usr/lib/jvm/java-27   # 必須是有 bin/javac 的 JDK
./gradlew assembleDebug                 # 產出 app/build/outputs/apk/debug/app-debug.apk
```

`local.properties`（不進版控，每個人自己建）：

```properties
sdk.dir=<你的 Android SDK 路徑>
MAPS_API_KEY=<課程提供的金鑰，向組長索取>
```

`adb` 若報 `GLIBCXX not found`，用 `env -u LD_LIBRARY_PATH adb ...`。

## 檔案所有權

一個檔案只有一個人改。動別人的檔案前先問。

| 檔案 | 擁有者 |
|---|---|
| `MapActivity.java`、`net/*`、`fcm/*` | Hugo |
| `ForecastActivity.java`、`adapter/*`、`db/*`、`util/*`、`res/layout/activity_{forecast,favorite}.xml`、`res/layout/item_*.xml` | 鄧家齊 |

## 凍結清單（scaffold 合併後不可改）

- `AndroidManifest.xml`
- `app/build.gradle.kts`
- `settings.gradle.kts`

唯一例外：加入 Firebase 時需要改前兩個（見 `feature/fcm-alert`）。

## 契約不可改

`data/*.java` 的欄位名稱與下列簽章已定案，改了會讓另一個人的程式編不過：

```java
WeatherApiClient.fetch(double lat, double lon) throws IOException
FetchWeatherTask(double lat, double lon, FetchWeatherTask.Callback)
FavoriteDbHelper.add(String, double, double) / delete(long) / getAll() / exists(double, double)
ForecastAdapter.setData(List<DailyForecast>)
WeatherAnimHelper.play(LottieAnimationView, int)
```

## 工作流

- 分支用描述式命名，**不編號**；生命週期 ≤ 3 天，merge 完再開下一個
- 每個 PR 說明寫三段：`## 做了什麼` / `## 為什麼這樣做` / `## 對應評分格`
- 合併用 **merge commit**，不要 squash；合併後不刪分支
- 詳見 skill：`.agents/skills/android-team-pr-flow/`

## 硬規則

- **不要**把金鑰、`google-services.json` 寫進版控；文件一律用佔位符
- **不要**在無法編譯的狀態下 push 到共用分支
- 未 commit 的工作區**禁止** `git checkout -- <file>`（會無聲蓋掉實作）
- 改完 UI 或資料層，做實機驗證；流程見 `.agents/skills/android-device-verification/`

## 程式碼慣例

- 純 Java（不用 Kotlin），沿用課堂教的 `findViewById`
- 未實作的部分一律標 `TODO(分支名 / 誰)`，用 IDE 搜 `TODO` 就能看到自己的待辦
- 每個用到評分項目技術的類別，class javadoc 裡標明「對應哪個課堂/課外技術」，寫文件時直接複製
