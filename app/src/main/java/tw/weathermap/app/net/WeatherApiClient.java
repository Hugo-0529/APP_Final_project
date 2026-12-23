package tw.weathermap.app.net;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import tw.weathermap.app.data.WeatherResponse;

/**
 * 【共用契約】Open-Meteo 天氣 API 用戶端。
 *
 * ┌── 外部 API 技術（10 分）────────────────────────────────┐
 * │ 基礎來自 Lab12：OkHttp 發 HTTP GET、GSON 把 JSON 轉物件。 │
 * │ Open-Meteo 免金鑰、免費，回傳純 JSON。                    │
 * └──────────────────────────────────────────────────────────┘
 *
 * ⚠ 簽章已定案，不可更動。任何人呼叫都必須處理 IOException，
 *   而且只能在背景執行緒呼叫（一般透過 FetchWeatherTask）。
 *
 * https://api.open-meteo.com/v1/forecast?latitude={lat}&longitude={lon}
 *   &current=temperature_2m,weather_code
 *   &daily=weather_code,temperature_2m_max,temperature_2m_min
 *   &timezone=auto&forecast_days=7
 */
public final class WeatherApiClient {

    private static final String BASE_URL = "https://api.open-meteo.com/v1/forecast";

    /** 共用同一個 client，才能重複使用連線池與執行緒。 */
    private static final OkHttpClient CLIENT = new OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build();

    private static final Gson GSON = new Gson();

    private WeatherApiClient() {
    }

    /**
     * 取得指定座標的天氣。
     *
     * @param latitude  緯度
     * @param longitude 經度
     * @return 解析完成的物件，current 與 daily 保證不為 null
     * @throws IOException 網路失敗、伺服器回傳非 2xx，或內容無法解析
     */
    public static WeatherResponse fetch(double latitude, double longitude) throws IOException {
        Request request = new Request.Builder()
                .url(buildUrl(latitude, longitude))
                .build();

        // try-with-resources：Response 不關閉會洩漏連線
        try (Response response = CLIENT.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("天氣伺服器回應錯誤（HTTP " + response.code() + "）");
            }
            ResponseBody body = response.body();
            return parse(body == null ? "" : body.string());
        }
    }

    static HttpUrl buildUrl(double latitude, double longitude) {
        return HttpUrl.get(BASE_URL).newBuilder()
                .addQueryParameter("latitude", formatCoordinate(latitude))
                .addQueryParameter("longitude", formatCoordinate(longitude))
                .addQueryParameter("current", "temperature_2m,weather_code")
                .addQueryParameter("daily", "weather_code,temperature_2m_max,temperature_2m_min")
                .addQueryParameter("timezone", "auto")
                .addQueryParameter("forecast_days", "7")
                .build();
    }

    static WeatherResponse parse(String json) throws IOException {
        WeatherResponse result;
        try {
            result = GSON.fromJson(json, WeatherResponse.class);
        } catch (JsonParseException e) {
            // GSON 拋的是 RuntimeException，轉成 IOException 讓呼叫端統一處理
            throw new IOException("天氣資料格式錯誤", e);
        }
        if (result == null || result.current == null || result.daily == null) {
            throw new IOException("天氣資料不完整");
        }
        return result;
    }

    /** 固定用 Locale.US 與小數格式，避免逗號小數點或科學記號（1.0E-4）混進網址。 */
    private static String formatCoordinate(double value) {
        return String.format(Locale.US, "%.4f", value);
    }
}
