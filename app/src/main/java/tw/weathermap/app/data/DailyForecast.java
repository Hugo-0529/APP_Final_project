package tw.weathermap.app.data;

/** 【共用契約】一天的預報，供 ForecastAdapter 直接綁定。 */
public class DailyForecast {

    /** 日期，例：2026-12-16 */
    public final String date;
    /** WMO 天氣代碼 */
    public final int weatherCode;
    /** 最高溫 (°C) */
    public final double tempMax;
    /** 最低溫 (°C) */
    public final double tempMin;

    public DailyForecast(String date, int weatherCode, double tempMax, double tempMin) {
        this.date = date;
        this.weatherCode = weatherCode;
        this.tempMax = tempMax;
        this.tempMin = tempMin;
    }
}
