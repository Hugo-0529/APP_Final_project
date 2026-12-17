package tw.weathermap.app.data;

import com.google.gson.annotations.SerializedName;

/**
 * 【共用契約】Open-Meteo /v1/forecast 的回傳 JSON 對應物件。
 *
 * 由 PR01 定案。欄位名稱與 JSON key 綁定（透過 @SerializedName），
 * 任何人在任何 PR 都不可改名，否則 GSON 會解析出 null。
 */
public class WeatherResponse {

    @SerializedName("latitude")
    public double latitude;

    @SerializedName("longitude")
    public double longitude;

    @SerializedName("timezone")
    public String timezone;

    /** 當下天氣 */
    @SerializedName("current")
    public Current current;

    /** 逐日預報（7 天） */
    @SerializedName("daily")
    public Daily daily;
}
