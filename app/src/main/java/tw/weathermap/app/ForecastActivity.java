package tw.weathermap.app;

import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import tw.weathermap.app.adapter.ForecastAdapter;
import tw.weathermap.app.data.DailyForecast;

/**
 * 7 天預報清單。
 *
 * 資料來源：
 *  - 現階段（feature/forecast-list）：先用 demoData() 產生展示資料，
 *    讓 ListView / Adapter 的行為可以在沒有網路的情況下驗證。
 *  - 之後（Hugo 的 feature/weather-api 合併後）：改用
 *    new FetchWeatherTask(lat, lon, callback) 抓 Open-Meteo，
 *    onWeatherLoaded 裡呼叫 adapter.setData(response.daily.toForecastList())。
 */
public class ForecastActivity extends AppCompatActivity {

    public static final String EXTRA_LAT = "extra_lat";
    public static final String EXTRA_LON = "extra_lon";
    public static final String EXTRA_NAME = "extra_name";

    private ForecastAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forecast);

        double lat = getIntent().getDoubleExtra(EXTRA_LAT, 25.0478);
        double lon = getIntent().getDoubleExtra(EXTRA_LON, 121.5170);
        String name = getIntent().getStringExtra(EXTRA_NAME);

        TextView tvTitle = findViewById(R.id.tv_forecast_title);
        tvTitle.setText(name == null ? "7 天預報" : name + " · 7 天預報");

        ListView listView = findViewById(R.id.list_forecast);
        adapter = new ForecastAdapter(this);
        listView.setAdapter(adapter);

        adapter.setData(demoData());

        // TODO(feature/weather-api 合併後)：
        //   new FetchWeatherTask(lat, lon, new FetchWeatherTask.Callback() {
        //       @Override public void onWeatherLoaded(WeatherResponse r) {
        //           adapter.setData(r.daily.toForecastList());
        //       }
        //       @Override public void onWeatherError(String msg) {
        //           Toast.makeText(ForecastActivity.this, msg, Toast.LENGTH_LONG).show();
        //       }
        //   }).execute();
        //   （lat / lon 目前未使用，留給上面的真實查詢）
    }

    /** 展示資料：從今天起 7 天，日期遞增、天氣代碼與溫度刻意取多樣值。 */
    private List<DailyForecast> demoData() {
        List<DailyForecast> data = new ArrayList<>();
        int[] codes = {0, 2, 3, 61, 80, 95, 1};
        double[] max = {24, 22, 20, 18, 19, 17, 23};
        double[] min = {16, 15, 14, 13, 14, 12, 15};

        SimpleDateFormat fmt = new SimpleDateFormat("MM/dd (E)", Locale.TAIWAN);
        Calendar cal = Calendar.getInstance();
        for (int i = 0; i < codes.length; i++) {
            String date = (i == 0 ? "今天 · " : "") + fmt.format(cal.getTime());
            data.add(new DailyForecast(date, codes[i], max[i], min[i]));
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }
        return data;
    }
}
