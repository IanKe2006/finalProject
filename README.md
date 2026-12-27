# 祈願模擬器 (GachaSim)

Kotlin + Jetpack Compose (Material 3) 的抽卡模擬器範例，非官方、與任何遊戲公司無關。

## 開啟方式
1. 用 Android Studio（建議 Koala 2024.1.1 以上，JDK 17）選擇 **Open** 並選這個資料夾
2. 等待 Gradle Sync 完成
3. 按 Run 即可（minSdk 24）

## 功能
- 角色活動祈願（UP 池，50/50 + 大保底）與常駐祈願
- 五星 0.6%、第 74 抽起軟保底、第 90 抽硬保底
- 四星 5.1%、第 10 抽保底
- 橫向版面：上方祈願池切換、中間祈願池展示、下方保底資訊與祈願按鈕
- 單抽 / 十連：流星動畫 → 全螢幕逐張揭曉（點擊下一張、可跳過）→ 十連總覽卡片列、抽卡紀錄與統計、進度自動存檔

## 自訂內容
- 所有物品名稱在 `data/BannerData.kt`（目前是佔位名稱）
- 機率參數在 `data/GachaEngine.kt` 的 `companion object`

## 抽卡圖片
圖片放在 `app/src/main/res/drawable-nodpi/`（已去背、縮到最長邊 640px）：

| 星級 | 名稱 | 檔案 |
|---|---|---|
| ★3 | 雪 | three_snow.png |
| ★4 | 天珠丸 | four_tianzhu.png |
| ★5 | 小保底守門員 | five_guard.png |
| ★5 | 禽 | five_bird.png |
| ★5 | 迪克 | five_dick.png |

新增圖片：放進 drawable-nodpi → 在 `ui/ItemImages.kt` 登記 → 在 `data/BannerData.kt` 加 Item。
