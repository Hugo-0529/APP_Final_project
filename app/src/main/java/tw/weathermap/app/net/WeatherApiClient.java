package tw.weathermap.app.net;

import java.io.IOException;

import tw.weathermap.app.data.WeatherResponse;

/**
 * 【共用契約】Open-Meteo 天氣 API 用戶端。
 *
 * ┌── 外部 API 技術（10 分）────────────────────────────────┐
 * │ 基礎來自 Lab12：OkHttp 發 HTTP GET、GSON 把 JSON 轉物件。 │
 * │ Open-Meteo 免金鑰、免費，回傳純 JSON。                    │
 * └──────────────────────────────────────────────────────────┘
 *
 * ⚠ 簽章由 PR01 定案，不可更動。任何人呼叫都必須處理 IOException。
 * TODO(PR02 / Hugo)：用 OkHttp 抓下列 URL，再以 GSON 解析成 WeatherResponse。
 *
 * https://api.open-meteo.com/v1/forecast?latitude={lat}&longitude={lon}
 *   &current=temperature_2m,weather_code
 *   &daily=weather_code,temperature_2m_max,temperature_2m_min
 *   &timezone=auto&forecast_days=7
 */
public final class WeatherApiClient {

    private WeatherApiClient() {
    }

    /**
     * 取得指定座標的天氣。
     *
     * @param latitude  緯度
     * @param longitude 經度
     * @return 解析完成的物件
     * @throws IOException 網路失敗或伺服器回傳非 2xx
     */
    public static WeatherResponse fetch(double latitude, double longitude) throws IOException {
        // TODO(PR02 / Hugo)：尚未實作。故意丟出例外，讓「忘了接」的呼叫端立刻炸出來，
        //                    而不是安靜地拿到 null 在 UI 顯示空白。
        throw new IOException("WeatherApiClient 尚未實作（PR02 由 Hugo 補上 OkHttp + GSON）");
    }
}
