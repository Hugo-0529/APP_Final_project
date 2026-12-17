package tw.weathermap.app;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.airbnb.lottie.LottieAnimationView;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;

/**
 * 主畫面：地圖選點 + 即時天氣。
 *
 * ┌── 課堂技術：Google Map（10 分）────────────────────────┐
 * │ 來自 Lab10。SupportMapFragment 把地圖當成畫面元件嵌入， │
 * │ getMapAsync 非同步取得 GoogleMap 物件後才能操作它。     │
 * └─────────────────────────────────────────────────────────┘
 *
 * PR01 只負責：把地圖成功顯示出來（用來驗證 Maps 金鑰可用）。
 * TODO(PR02 / Hugo)：
 *   1. googleMap.setOnMapClickListener 取得點擊的 LatLng
 *   2. 用 Geocoder 反查地名
 *   3. new FetchWeatherTask(lat, lon, this) 取得天氣
 *   4. 更新溫度／天氣文字，並呼叫 WeatherAnimHelper.play(...)
 *   5. 「加入最愛」按鈕呼叫 FavoriteDbHelper.add(...)
 */
public class MapActivity extends AppCompatActivity {

    /** 預設位置：台北車站 */
    private static final double DEFAULT_LAT = 25.0478;
    private static final double DEFAULT_LON = 121.5170;
    private static final float DEFAULT_ZOOM = 12f;

    private GoogleMap googleMap;
    private TextView tvPlace;
    private TextView tvTemperature;
    private TextView tvCondition;
    private LottieAnimationView animWeather;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        tvPlace = findViewById(R.id.tv_place);
        tvTemperature = findViewById(R.id.tv_temperature);
        tvCondition = findViewById(R.id.tv_condition);
        animWeather = findViewById(R.id.anim_weather);

        Button btnForecast = findViewById(R.id.btn_forecast);
        Button btnFavorite = findViewById(R.id.btn_favorite);

        btnForecast.setOnClickListener(v ->
                Toast.makeText(this, "TODO(PR02)：帶經緯度開啟 ForecastActivity", Toast.LENGTH_SHORT).show());

        btnFavorite.setOnClickListener(v ->
                Toast.makeText(this, "TODO(PR02)：呼叫 FavoriteDbHelper.add()", Toast.LENGTH_SHORT).show());

        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this::onMapReady);
        }
    }

    private void onMapReady(GoogleMap map) {
        this.googleMap = map;
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(
                new LatLng(DEFAULT_LAT, DEFAULT_LON), DEFAULT_ZOOM));
        // TODO(PR02)：map.setOnMapClickListener(...)
    }
}
