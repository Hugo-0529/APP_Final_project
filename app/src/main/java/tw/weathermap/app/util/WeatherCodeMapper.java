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
 * 兩個方法刻意用同一組 if 條件排列，改代碼範圍時兩邊一起看就不會漏。
 * 動畫檔本身放在 assets/，來源見 assets/ANIMATIONS.txt。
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

    /**
     * 回傳 assets 下的 Lottie 檔名（含副檔名）。
     *
     * 同一「視覺家族」共用一支動畫，App 只需要打包 8 支檔（共約 110 KB）：
     * 毛毛雨與雨分開，是因為使用者分得出「滴」與「下」；陣雨／陣雪則併回雨／雪，
     * 因為那只是持續時間的差別，圖示上表達不出來。
     */
    public static String animationAsset(int weatherCode) {
        if (weatherCode == 0) return "sunny.json";
        if (weatherCode == 1 || weatherCode == 2) return "partly_cloudy.json";
        if (weatherCode == 3) return "overcast.json";
        if (weatherCode == 45 || weatherCode == 48) return "fog.json";
        if (weatherCode >= 51 && weatherCode <= 57) return "drizzle.json";
        if (weatherCode >= 61 && weatherCode <= 67) return "rain.json";
        if (weatherCode >= 71 && weatherCode <= 77) return "snow.json";
        if (weatherCode >= 80 && weatherCode <= 82) return "rain.json";
        if (weatherCode == 85 || weatherCode == 86) return "snow.json";
        if (weatherCode >= 95) return "thunder.json";
        return "sunny.json";   // 未知代碼：至少不要留空畫面
    }
}
