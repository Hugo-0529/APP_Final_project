package tw.weathermap.app.net;

import android.os.AsyncTask;

import java.io.IOException;

import tw.weathermap.app.data.WeatherResponse;

/**
 * 【共用契約】把網路請求丟到背景執行緒，避免 ANR。
 *
 * ┌── 課堂技術一：AsyncTask（10 分）───────────────────────┐
 * │ 來自 Lab7。主執行緒負責 UI，耗時工作必須離開主執行緒。 │
 * │ doInBackground → 背景；onPostExecute → 回主執行緒更新 UI │
 * └─────────────────────────────────────────────────────────┘
 *
 * ⚠ 簽章由 PR01 定案，不可更動。
 * TODO(PR02 / Hugo)：補齊 doInBackground 的錯誤處理與 onPostExecute 的 callback 分派。
 */
@SuppressWarnings("deprecation") // AsyncTask 在 API 30 起標記 deprecated，但課堂以它教學
public class FetchWeatherTask extends AsyncTask<Void, Void, WeatherResponse> {

    /** 結果回呼，由呼叫端的 Activity 實作（通常是 MapActivity）。 */
    public interface Callback {
        void onWeatherLoaded(WeatherResponse response);

        void onWeatherError(String message);
    }

    private final double latitude;
    private final double longitude;
    private final Callback callback;
    private String errorMessage;

    public FetchWeatherTask(double latitude, double longitude, Callback callback) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.callback = callback;
    }

    @Override
    protected WeatherResponse doInBackground(Void... voids) {
        try {
            return WeatherApiClient.fetch(latitude, longitude);
        } catch (IOException e) {
            errorMessage = e.getMessage();
            return null;
        }
    }

    @Override
    protected void onPostExecute(WeatherResponse response) {
        if (callback == null) {
            return;
        }
        if (response == null) {
            callback.onWeatherError(errorMessage == null ? "未知錯誤" : errorMessage);
        } else {
            callback.onWeatherLoaded(response);
        }
    }
}
