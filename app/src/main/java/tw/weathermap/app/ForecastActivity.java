package tw.weathermap.app;

import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import tw.weathermap.app.adapter.ForecastAdapter;

/**
 * 7 天預報清單。
 *
 * PR01 只負責：版面與 Adapter 接線（尚未有資料，清單為空）。
 * TODO(PR04 / 鄧家齊)：
 *   1. 從 Intent 取得經緯度
 *   2. 呼叫 WeatherApiClient.fetch() 取得每日預報
 *   3. adapter.setData(response.daily.toForecastList())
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

        // TODO(PR04)：取得 (lat, lon) 的真實預報後呼叫 adapter.setData(...)
    }
}
