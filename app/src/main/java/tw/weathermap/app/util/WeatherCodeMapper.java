package tw.weathermap.app.util;

/**
 * WMO 天氣代碼 → 中文說明 + Lottie 動畫檔名。
 *
 * 對照 Open-Meteo 文件（WMO weather interpretation codes）：
 *   0      晴朗
 *   1,2,3  晴時多雲 / 多雲 / 陰
 *   45,48  霧
 *   51-57  毛毛雨
 *   61-67  雨
 *   71-77  雪
 *   80-82  陣雨
 *   85,86  陣雪
 *   95-99  雷雨
 *
 * describe() 已實作；animationAsset() 之後由 feature/lottie-anim 分支補上。
 */
public final class WeatherCodeMapper {

    private WeatherCodeMapper() {
    }

    /** 回傳給使用者看的中文說明。 */
    public static String describe(int weatherCode) {
        if (weatherCode == 0) return "晴朗";
        if (weatherCode == 1) return "晴時多雲";
        if (weatherCode == 2) return "多雲";
        if (weatherCode == 3) return "陰";
        if (weatherCode == 45 || weatherCode == 48) return "霧";
        if (weatherCode >= 51 && weatherCode <= 57) return "毛毛雨";
        if (weatherCode >= 61 && weatherCode <= 67) return "雨";
        if (weatherCode >= 71 && weatherCode <= 77) return "雪";
        if (weatherCode >= 80 && weatherCode <= 82) return "陣雨";
        if (weatherCode == 85 || weatherCode == 86) return "陣雪";
        if (weatherCode >= 95) return "雷雨";
        return "未知";
    }

    /** 回傳 res/raw 下的 Lottie 檔名（含副檔名）。 */
    public static String animationAsset(int weatherCode) {
        // TODO(feature/lottie-anim)：依天氣代碼回傳 sunny / cloudy / rain 等動畫檔名
        return "sunny.json";
    }
}
