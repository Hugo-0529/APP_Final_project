package tw.weathermap.app.data;

import com.google.gson.annotations.SerializedName;

/** 【共用契約】目前的即時天氣。 */
public class Current {

    /** ISO8601 時間字串，例：2026-12-16T19:15 */
    @SerializedName("time")
    public String time;

    /** 氣溫 (°C) */
    @SerializedName("temperature_2m")
    public double temperature;

    /** WMO 天氣代碼，交給 WeatherCodeMapper 轉中文與動畫 */
    @SerializedName("weather_code")
    public int weatherCode;
}
