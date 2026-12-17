---
name: android-team-pr-flow
description: 在小組 Android 專題的 repo 裡要開分支、切功能、寫 commit、發 PR、或是要修一個已經擋住所有人的 bug 時載入。內容是「兩人以上、時間有限、要被評分」情境下的 git 協作規範，包含契約先行、檔案所有權、PR 格式與 hotfix 判斷。
---

# 小組專案的 Git 與 PR 規範

適用於「2–4 人、有死線、程式碼要給人看（評分或 demo）」的 Android 專題。

## 鐵則：契約先行（stub-first）

多人同時開工最容易死在「等對方的程式」。做法：

1. **先由一個人**在 `feature/scaffold` 之類的基礎分支裡，把所有跨模組的**簽章**寫好、內文留 `TODO` 空實作。
2. 這批簽章合併進 main 之後，**任何人都不得再改簽章**（改欄位名、改參數、改回傳型別）。要改先在群組講。
3. 空實作的處理原則：
   - 回傳集合的方法 → 回空集合（UI 不會炸）
   - 回傳物件的方法 → 拋受檢例外（例如 `throws IOException`），讓「忘了接」立刻現形，而不是安靜回 `null` 讓畫面空白
   - 有預設值的屬性 → 給中性值（`getCount()` 回 0）

驗收標準：**兩邊第一天都能各自 compile 成功**，不必等對方。

## 檔案所有權：一個檔案只有一個人能改

- 分工要按**檔案**切，不是按「功能」抽象地切。
- 跨邊界呼叫靠上面的契約解決，不靠同時改同一個檔案。
- 例外只有一個：scaffold 分支建立檔案時可以一次寫完，之後所有權轉移。

## 三個「合併後凍結」的檔案

合併第一天就要把它們一次寫到定位，之後誰都不准動：

- `AndroidManifest.xml`（權限、component、meta-data 一次宣告完）
- `app/build.gradle.kts`（所有依賴一次加完，包含還沒用到的）
- `settings.gradle.kts`

理由：這三個是所有人唯一的共同檔案，也是 merge conflict 的唯一來源。

## 分支命名：描述式，不編號

- ✓ `feature/forecast-list`、`fix/lottie-asset-path`、`docs/agent-conventions`
- ✗ `feature/01-scaffold`、`feature/02-map`（連號暗示存在一份編號總表，看起來像照表操課）

若團隊真的有 issue tracker（Jira / Linear），才把票號放進名字：`feature/PROJ-123-forecast-list`。

**分支生命週期 ≤ 3 天**，merge 完再開下一個。不要一次把所有分支都開出來——那等於一次製造 N 個衝突來源。

## Commit 訊息

- 一行摘要用 `<type>: <做了什麼>`，type 用 `feat` / `fix` / `docs` / `chore` / `refactor`
- body 寫**為什麼**，不是寫「改了什麼」（改了什麼 diff 自己會說）
- 一個 commit 只做一件事；不要把機器產生的檔案跟功能改動混在一起

機器產生的檔案不要進版控，例如 Gradle 的 `gradle/gradle-daemon-jvm.properties`（釘住 toolchain 與供應 URL，會逼別人下載 JDK）——加進 `.gitignore`。

## PR 說明固定三段

```
## 做了什麼
## 為什麼這樣做
## 對應評分格（或對應需求）
```

第三段很重要：繳交或 demo 時，這三段直接變成文件素材，不用回頭翻 commit。

## 合併方式

- **用 "Create a merge commit"**，不要 Squash and merge。squash 會把分支壓成直線，分支圖上看不到 `feature/*`，等於白開分支。
- 合併由組長按，留下 `Merged pull request #N` 紀錄。
- **合併後先不要刪分支**，等專案結束再刪——分支列表本身就是協作證據。

## Hotfix：什麼時候要另開分支

判斷標準：**這個 bug 會不會擋住別人開工？**

- 會（例如 app 一啟動就 crash、build 壞掉）→ 從 main 開 `fix/<問題>`，獨立 PR，請大家先合這支，別人的 feature PR 之後再進。
- 不會 → 併進自己當前的 feature 分支就好，不要為了儀式感多開 PR。

## 絕對不要

- 把金鑰、token、`google-services.json` commit 進版控；文件裡一律用 `<向組長索取>` 之類的佔位符
- 對共用分支 `--force`（唯一例外：清掉誤入的機密，且已取得明確授權，優先用 `--force-with-lease`）
- 在別人的分支上 rebase 後強推
