package tw.weathermap.app.util;

import com.airbnb.lottie.LottieAnimationView;
import com.airbnb.lottie.LottieDrawable;

import tw.weathermap.app.R;

/**
 * 【共用契約】依天氣代碼播放對應的 Lottie 動畫。
 *
 * ┌── 課外技術一：Lottie（15 分）──────────────────────────┐
 * │ 以 Bodymovin 匯出的 JSON 描述向量動畫，逐格用 Path 重繪，│
 * │ 檔案只有數 KB，不必為每個解析度準備 PNG 圖組。           │
 * │                                                        │
 * │ 課堂（Lab7 動畫）教的是 ObjectAnimator／ValueAnimator：  │
 * │ 程式在每個 frame 算出一個數值再套到 View 的屬性上。      │
 * │ Lottie 把「算數值」的工作交給 JSON 裡的關鍵影格：        │
 * │ LottieAnimationView 只是照著 JSON 重畫 Path，            │
 * │ 所以同一支動畫在 mdpi 與 xxxhdpi 都是清楚的水準。        │
 * └─────────────────────────────────────────────────────────┘
 *
 * ⚠ 簽章由 PR01 定案，不可更動。
 */
public final class WeatherAnimHelper {

    private WeatherAnimHelper() {
    }

    /**
     * 把 view 換成 weatherCode 對應的動畫並開始播放。
     *
     * 重複呼叫（例如連續點同一片區域，天氣都一樣）時只確認動畫還在跑，
     * 不會重新 setAnimation 把它拉回第 0 格——否則使用者每點一次地圖，
     * 天氣圖示就從頭抖一下，看起來像重新載入。
     */
    public static void play(LottieAnimationView view, int weatherCode) {
        if (view == null) {
            return;
        }

        String asset = WeatherCodeMapper.animationAsset(weatherCode);
        if (asset.equals(view.getTag(R.id.tag_anim_asset))) {
            if (!view.isAnimating()) {
                view.playAnimation();
            }
            return;
        }
        view.setTag(R.id.tag_anim_asset, asset);

        // setAnimation 是「換一份 composition」，舊的動畫要先停掉，
        // 不然解析完成前還會繼續播上一種天氣，切換時看起來像殘影。
        view.cancelAnimation();
        view.setRepeatCount(LottieDrawable.INFINITE);   // 天氣圖示是背景動畫，一直循環
        view.setAnimation(asset);                       // 從 assets/ 讀，非同步解析
        view.playAnimation();                           // 解析完成前呼叫也有效，會自動接上
    }
}
