package tw.weathermap.app.net;

import android.os.AsyncTask;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.net.UnknownHostException;

import tw.weathermap.app.data.WeatherResponse;

/**
 * 【共用契約】把網路請求丟到背景執行緒，避免 ANR。
 *
 * ┌── 課堂技術一：AsyncTask（10 分）───────────────────────┐
 * │ 來自 Lab7。主執行緒負責 UI，耗時工作必須離開主執行緒。 │
 * │ doInBackground → 背景；onPostExecute → 回主執行緒更新 UI │
 * └─────────────────────────────────────────────────────────┘
 *
 * ⚠ 簽章已定案，不可更動。
 * 呼叫端在重新查詢或 onDestroy 時要 cancel(true)：取消後 onPostExecute 不會執行，
 * 舊結果就不會蓋掉新結果，也不會更新已銷毀的畫面。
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
        } catch (UnknownHostException e) {
            errorMessage = "無法連線，請檢查網路";
            return null;
        } catch (InterruptedIOException e) {
            // OkHttp 逾時（SocketTimeoutException 是它的子類別）；被 cancel 時也會到這裡
            errorMessage = "連線逾時，請再試一次";
            return null;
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
