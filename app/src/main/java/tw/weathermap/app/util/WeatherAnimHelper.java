package tw.weathermap.app.util;

import com.airbnb.lottie.LottieAnimationView;

/**
 * 【共用契約】依天氣代碼播放對應的 Lottie 動畫。
 *
 * ┌── 課外技術一：Lottie（15 分）──────────────────────────┐
 * │ 以 Bodymovin 匯出的 JSON 描述向量動畫，逐格用 Path 重繪，│
 * │ 檔案只有數 KB，不必為每個解析度準備 PNG 圖組。           │
 * └─────────────────────────────────────────────────────────┘
 *
 * ⚠ 簽章由 PR01 定案，不可更動。
 * TODO(PR04 / 鄧家齊)：setAnimation + playAnimation，並處理重複呼叫。
 */
public final class WeatherAnimHelper {

    private WeatherAnimHelper() {
    }

    public static void play(LottieAnimationView view, int weatherCode) {
        if (view == null) {
            return;
        }
        // TODO(PR04)：尚未實作
    }
}
