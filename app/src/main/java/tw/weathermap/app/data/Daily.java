package tw.weathermap.app.data;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

/**
 * 【共用契約】逐日預報。
 *
 * Open-Meteo 以「欄式陣列」回傳（每個欄位一個陣列），
 * 這裡提供 toForecastList() 把它轉成 UI 好用的「列式」物件串。
 */
public class Daily {

    @SerializedName("time")
    public List<String> time;

    @SerializedName("weather_code")
    public List<Integer> weatherCode;

    @SerializedName("temperature_2m_max")
    public List<Double> tempMax;

    @SerializedName("temperature_2m_min")
    public List<Double> tempMin;

    /** 將欄式陣列轉成逐日物件；長度不一或缺欄位時回傳空清單，不會 NPE。 */
    public List<DailyForecast> toForecastList() {
        List<DailyForecast> result = new ArrayList<>();
        if (time == null || weatherCode == null || tempMax == null || tempMin == null) {
            return result;
        }
        int days = Math.min(Math.min(time.size(), weatherCode.size()),
                Math.min(tempMax.size(), tempMin.size()));
        for (int i = 0; i < days; i++) {
            result.add(new DailyForecast(
                    time.get(i),
                    weatherCode.get(i),
                    tempMax.get(i),
                    tempMin.get(i)
            ));
        }
        return result;
    }
}
