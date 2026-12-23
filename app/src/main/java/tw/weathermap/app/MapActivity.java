package tw.weathermap.app;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.airbnb.lottie.LottieAnimationView;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import tw.weathermap.app.data.WeatherResponse;
import tw.weathermap.app.db.FavoriteDbHelper;
import tw.weathermap.app.fcm.AlertMessagingService;
import tw.weathermap.app.net.FetchWeatherTask;
import tw.weathermap.app.net.ReverseGeocodeTask;
import tw.weathermap.app.util.WeatherAnimHelper;
import tw.weathermap.app.util.WeatherCodeMapper;

/**
 * 主畫面：地圖選點 + 即時天氣。
 *
 * ┌── 課堂技術：Google Map（10 分）────────────────────────┐
 * │ 來自 Lab10。SupportMapFragment 把地圖當成畫面元件嵌入， │
 * │ getMapAsync 非同步取得 GoogleMap 物件後才能操作它。     │
 * └─────────────────────────────────────────────────────────┘
 *
 * 流程：點擊地圖 → 放標記 → 同時反查地名（ReverseGeocodeTask）與
 * 查天氣（FetchWeatherTask）→ 回主執行緒更新底部天氣卡。
 */
@SuppressWarnings("deprecation") // AsyncTask，理由見 FetchWeatherTask
public class MapActivity extends AppCompatActivity implements FetchWeatherTask.Callback {

    /** 預設位置：台北車站 */
    private static final double DEFAULT_LAT = 25.0478;
    private static final double DEFAULT_LON = 121.5170;
    private static final float DEFAULT_ZOOM = 12f;

    private static final String STATE_SELECTED = "state_selected";

    private GoogleMap googleMap;
    private TextView tvPlace;
    private TextView tvTemperature;
    private TextView tvCondition;
    private LottieAnimationView animWeather;
    private Button btnForecast;
    private Button btnFavorite;

    private FavoriteDbHelper dbHelper;
    private FetchWeatherTask weatherTask;
    private ReverseGeocodeTask geocodeTask;

    /** 目前選取的座標；還沒點過地圖時為 null。 */
    private LatLng selected;
    /** 選取點的地名；反查完成前為 null。 */
    private String placeName;

    private final ActivityResultLauncher<String> notificationPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                // 拒絕也不影響其他功能，不必再打擾使用者
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        dbHelper = new FavoriteDbHelper(this);

        tvPlace = findViewById(R.id.tv_place);
        tvTemperature = findViewById(R.id.tv_temperature);
        tvCondition = findViewById(R.id.tv_condition);
        animWeather = findViewById(R.id.anim_weather);
        btnForecast = findViewById(R.id.btn_forecast);
        btnFavorite = findViewById(R.id.btn_favorite);
        Button btnFavoriteList = findViewById(R.id.btn_favorite_list);

        btnForecast.setOnClickListener(v -> openForecast());
        btnFavorite.setOnClickListener(v -> addFavorite());
        btnFavoriteList.setOnClickListener(v ->
                startActivity(new Intent(this, FavoriteActivity.class)));

        if (savedInstanceState != null) {
            selected = savedInstanceState.getParcelable(STATE_SELECTED);
        }

        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) {
            boolean firstLaunch = savedInstanceState == null;
            mapFragment.getMapAsync(map -> onMapReady(map, firstLaunch));
        }

        AlertMessagingService.subscribe(this);
        if (savedInstanceState == null) {
            requestNotificationPermission();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 從最愛清單刪除後返回，按鈕狀態要跟著更新
        updateFavoriteButton();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putParcelable(STATE_SELECTED, selected);
    }

    @Override
    protected void onDestroy() {
        cancelTasks();
        dbHelper.close();
        super.onDestroy();
    }

    private void onMapReady(GoogleMap map, boolean firstLaunch) {
        googleMap = map;
        // 地圖下緣讓出天氣卡的高度，Google 標誌與鏡頭中心才不會被蓋住
        View card = findViewById(R.id.card_weather);
        card.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) ->
                map.setPadding(0, 0, 0, v.getHeight()));
        map.setPadding(0, 0, 0, card.getHeight());

        // 旋轉螢幕後 MapFragment 會自己還原鏡頭，只有首次開啟才移到預設位置
        if (firstLaunch) {
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(
                    new LatLng(DEFAULT_LAT, DEFAULT_LON), DEFAULT_ZOOM));
        }
        map.setOnMapClickListener(this::selectLocation);
        if (selected != null) {
            selectLocation(selected);
        }
    }

    /** 選取一個座標：放標記，並重新查詢地名與天氣。 */
    private void selectLocation(LatLng latLng) {
        cancelTasks();   // 連續點擊時丟棄前一次查詢，避免舊結果蓋掉新結果
        selected = latLng;
        placeName = null;

        googleMap.clear();
        googleMap.addMarker(new MarkerOptions().position(latLng));

        tvPlace.setText(ReverseGeocodeTask.formatCoordinates(latLng.latitude, latLng.longitude));
        tvTemperature.setText(R.string.temperature_empty);
        tvCondition.setText(R.string.loading);
        btnForecast.setEnabled(true);
        updateFavoriteButton();

        // execute() 是排隊執行；地名改用執行緒池，才不會拖慢天氣查詢
        geocodeTask = new ReverseGeocodeTask(
                this, latLng.latitude, latLng.longitude, this::onPlaceResolved);
        geocodeTask.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
        weatherTask = new FetchWeatherTask(latLng.latitude, latLng.longitude, this);
        weatherTask.execute();
    }

    private void onPlaceResolved(String name) {
        placeName = name;
        tvPlace.setText(name);
        updateFavoriteButton();
    }

    @Override
    public void onWeatherLoaded(WeatherResponse response) {
        tvTemperature.setText(getString(R.string.temperature_format, response.current.temperature));
        tvCondition.setText(WeatherCodeMapper.describe(response.current.weatherCode));
        WeatherAnimHelper.play(animWeather, response.current.weatherCode);
    }

    @Override
    public void onWeatherError(String message) {
        tvCondition.setText(R.string.load_failed);
        Toast.makeText(this, getString(R.string.weather_error, message), Toast.LENGTH_LONG).show();
    }

    private void openForecast() {
        Intent intent = new Intent(this, ForecastActivity.class);
        intent.putExtra(ForecastActivity.EXTRA_NAME, tvPlace.getText().toString());
        intent.putExtra(ForecastActivity.EXTRA_LAT, selected.latitude);
        intent.putExtra(ForecastActivity.EXTRA_LON, selected.longitude);
        startActivity(intent);
    }

    private void addFavorite() {
        long id = dbHelper.add(placeName, selected.latitude, selected.longitude);
        Toast.makeText(this,
                id == -1 ? getString(R.string.favorite_add_failed)
                        : getString(R.string.favorite_added, placeName),
                Toast.LENGTH_SHORT).show();
        updateFavoriteButton();
    }

    /** 選了點、地名已確定、且尚未收藏時才能按「加入最愛」。 */
    private void updateFavoriteButton() {
        boolean added = selected != null
                && dbHelper.exists(selected.latitude, selected.longitude);
        btnFavorite.setText(added ? R.string.btn_favorite_added : R.string.btn_favorite);
        btnFavorite.setEnabled(!added && placeName != null);
    }

    private void cancelTasks() {
        if (weatherTask != null) weatherTask.cancel(true);
        if (geocodeTask != null) geocodeTask.cancel(true);
    }

    /** Android 13+ 要使用者同意才能顯示通知；推播未啟用時不詢問。 */
    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && AlertMessagingService.isAvailable(this)
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }
}
