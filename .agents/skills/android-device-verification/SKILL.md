---
name: android-device-verification
description: 要把 Android 改動裝到實機驗證、emulator 跑不動、adb 指令莫名失敗、或遇到改用 apk 後閃退／畫面被狀態列遮住／清單點不到時載入。內容是 Linux 上 adb 實機驗證的完整流程、環境地雷，以及會造成「編譯成功但執行期爆炸」的常見陷阱。
---

# Android 實機驗證

## 環境地雷（先檢查，再開始）

**adb / poppler 等系統指令會失敗**：若 shell 的 `LD_LIBRARY_PATH` 指向某個打包環境（例如桌面 app 內建的 `libstdc++`），系統 binary 會報
`GLIBCXX_3.4.32 not found`。解法是每個指令都清掉它：

```bash
adb() { env -u LD_LIBRARY_PATH "$HOME/Android/Sdk/platform-tools/adb" "$@"; }
```

**Gradle 的 `JAVA_HOME`**：確認該路徑有 `bin/javac`。JRE-only 的路徑（例如某些 distro 的 `java-25-openjdk`）會讓 build 死在
`Toolchain installation ... does not provide [JAVA_COMPILER]`。先 `for d in /usr/lib/jvm/*; do [ -x "$d/bin/javac" ] && echo $d; done`。

**這台機器跑不動 emulator**：直接用實機（`adb devices` 應看到 `device` 而不是 `offline`）。

## 驗證流程

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb logcat -c                     # 清掉舊 log
adb shell am start -n <pkg>/.<Activity>
sleep 3
adb shell pidof <pkg> || echo "!! 已死"
adb logcat -d -b crash            # 只看 crash buffer，比翻全量 logcat 快
```

### 讀畫面上的東西：uiautomator

比截圖可靠，能拿到文字與座標：

```bash
adb shell uiautomator dump /sdcard/d.xml >/dev/null && adb shell cat /sdcard/d.xml
```

- 節點有 `text`、`resource-id`、`bounds="[left,top][right,bottom]"`。
- 只在「畫面上真的有畫出來」的節點才節點齊全；`ListView` 的子項**有時不會出現在 dump 裡**（元件自行繪製或 adapter 為空）。看到清單空的不代表畫面空白，先確認 adapter 有沒有資料。
- 要點擊某個節點：取 bounds 中心，但 **clamp 到狀態列以下**（見下面 insets）。

### 沒有節點時的輔助判斷：截圖像素分析

畫面是不是真的有渲染，看顏色分佈最快（純色 = 空白/黑屏）：

```bash
adb exec-out screencap -p > /tmp/shot.png
python3 -c "
from PIL import Image; import collections
im = Image.open('/tmp/shot.png').convert('RGB'); px = list(im.getdata())
print('顏色數', len(set(px)))
print('最常見色佔比', collections.Counter(px).most_common(1)[0][1]/len(px))"
```

地圖類畫面：上半部顏色數上萬 = 有渲染；只有 1–2 色 = 空白（金鑰被拒或尚未載入）。
特定元素（動畫、標記）可用顏色範圍計數，例如橙色像素數 > 0 代表動畫在跑。

### 查 app 的 SQLite

```bash
adb shell run-as <pkg> ls -la databases/
adb shell run-as <pkg> cat databases/<name>.db > /tmp/db.db
python3 -c "
import sqlite3; con=sqlite3.connect('/tmp/db.db')
print(con.execute('select * from <table>').fetchall())"
```

比在 UI 上猜資料狀態可靠，也能驗證刪除/新增是否真的持久化。

## 安全規則（血淚）

**工作區有未 commit 的實作時，禁止 `git checkout -- <file>`。**
`git checkout --` 是「從 index/HEAD 還原」，會把未 commit 的整個實作蓋回舊版，而且**不會有任何警告**。今天就是這樣弄丟過一個完整 Activity 實作。

正確順序：

1. 先把真實改動 **commit**
2. 才套臨時驗證改動（測試用種子資料、暫時開放元件）
3. 驗證
4. `git checkout --` 還原臨時改動（這安全，因為真實改動已經在 commit 裡）
5. 重建乾淨版並重新安裝，讓手機上的 apk 與 repo 一致

臨時改動一律標記：

```java
// FIXME TEMP 驗證用，測完還原
```

## 會讓「編譯成功但一開就閃退」的陷阱

| 症狀 | 原因 | 修法 |
|---|---|---|
| `IllegalStateException: Unable to parse composition` + `FileNotFoundException: xxx.json` | Lottie 的 `app:lottie_fileName` 對應 `setAnimation(String)`，讀 **`assets/`** 不是 `res/raw/`；解析失敗的預設行為是拋例外 | 檔案放 `app/src/main/assets/` |
| 只有某個頁面會閃退 | 該頁面 inflate 到某個 view 失敗（Lottie、自訂 view） | `adb logcat -d -b crash` 看 `Caused by` 的最後一行 |
| 地圖一片空白但沒 crash | Maps 金鑰被 package name / SHA1 限制，或裝置沒有 GMS | 先看 logcat 有無 authorization failure |

## 會讓「畫面看得到但點不到」的陷阱

**Edge-to-edge**：Android 15+ 對 `targetSdk 35+` 強制 edge-to-edge，未處理 insets 的 root layout 會把內容畫進狀態列底下。

- 徵兆：`uiautomator` 顯示第一項 `bounds` 從 `y=0` 或個位數起跳；點擊該區域沒有任何反應（事件被系統 status bar 吃掉），甚至會拉下通知面板。
- 修法：在該畫面的 root layout 加 `android:fitsSystemWindows="true"`。
- 驗證：修完第一項的 `bounds` 起點應大於狀態列高度（常見 130–170px），點擊中心點要 clamp 到 `y >= 200`。

**長按**：`adb shell input swipe X Y X Y <毫秒>`，同一座標即長按。**1200ms 在部分機器不觸發，用 2000ms**。長按後 dump 應看到 dialog 的標題與按鈕文字。

## 內部頁面無法用 adb 啟動

`android:exported="false"` 的 Activity，`adb shell am start` 會失敗：

```
SecurityException: Permission Denial: ... not exported from uid
```

這是**正常的安全設計**，不是 bug。要驗證這種頁面：

- 臨時把 `exported` 改 `true`，驗證完還原（照上面的安全順序做）；或
- 等 app 內的入口按鈕接好，再用 `input tap` 走正常流程。

## 收尾

驗證完把手機狀態復原，避免影響使用者：

```bash
adb shell svc power stayon false
adb shell input keyevent KEYCODE_HOME
```
