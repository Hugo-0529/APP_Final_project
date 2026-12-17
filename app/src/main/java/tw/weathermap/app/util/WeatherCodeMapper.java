package tw.weathermap.app.util;

/**
 * 【共用契約】WMO 天氣代碼 → 中文說明 + Lottie 動畫檔名。
 *
 * 代碼對照（Open-Meteo 文件）：
 *   0 晴朗 / 1-3 多雲 / 45,48 霧 / 51-57 毛毛雨 /
 *   61-67 雨 / 71-77 雪 / 80-82 陣雨 / 85-86 陣雪 / 95-99 雷雨
 *
 * ⚠ 簽章由 PR01 定案，不可更動。
 * TODO(PR04 / 鄧家齊)：補齊對照表。
 */
public final class WeatherCodeMapper {

    private WeatherCodeMapper() {
    }

    /** 回傳給使用者看的中文說明。 */
    public static String describe(int weatherCode) {
        // TODO(PR04)：尚未實作
        return "未知";
    }

    /** 回傳 res/raw 下的 Lottie 檔名（含副檔名）。 */
    public static String animationAsset(int weatherCode) {
        // TODO(PR04)：尚未實作
        return "sunny.json";
    }
}
