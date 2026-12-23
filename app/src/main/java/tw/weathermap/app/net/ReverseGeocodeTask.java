package tw.weathermap.app.net;

import android.content.Context;
import android.location.Address;
import android.location.Geocoder;
import android.os.AsyncTask;

import java.io.IOException;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * 經緯度 → 地名（Geocoder 反查）。
 *
 * 對應課堂技術：AsyncTask（Lab7）。Geocoder 會連網且會阻塞，
 * 不能在主執行緒呼叫，否則地圖會卡住甚至 ANR。
 * 查不到或沒有網路時，回傳格式化後的經緯度，因此一定有名稱可顯示。
 */
@SuppressWarnings("deprecation") // 同 FetchWeatherTask，沿用課堂教的 AsyncTask
public class ReverseGeocodeTask extends AsyncTask<Void, Void, String> {

    public interface Callback {
        void onPlaceResolved(String placeName);
    }

    private final Context appContext;
    private final double latitude;
    private final double longitude;
    private final Callback callback;

    public ReverseGeocodeTask(Context context, double latitude, double longitude, Callback callback) {
        this.appContext = context.getApplicationContext();
        this.latitude = latitude;
        this.longitude = longitude;
        this.callback = callback;
    }

    /** 地名查不到時的替代文字，例：25.0478, 121.5170 */
    public static String formatCoordinates(double latitude, double longitude) {
        return String.format(Locale.US, "%.4f, %.4f", latitude, longitude);
    }

    @Override
    protected String doInBackground(Void... voids) {
        String fallback = formatCoordinates(latitude, longitude);
        if (!Geocoder.isPresent()) {
            return fallback;
        }
        try {
            List<Address> addresses = new Geocoder(appContext, Locale.TAIWAN)
                    .getFromLocation(latitude, longitude, 1);
            if (addresses == null || addresses.isEmpty()) {
                return fallback;
            }
            String name = toPlaceName(addresses.get(0));
            return name.isEmpty() ? fallback : name;
        } catch (IOException | IllegalArgumentException e) {
            return fallback;
        }
    }

    @Override
    protected void onPostExecute(String placeName) {
        callback.onPlaceResolved(placeName);
    }

    /** 由大到小組出「縣市 + 鄉鎮區」；各國填的欄位不同，所以跳過空值與重複值。 */
    private static String toPlaceName(Address address) {
        Set<String> parts = new LinkedHashSet<>();
        parts.add(address.getAdminArea());
        parts.add(address.getSubAdminArea());
        parts.add(address.getLocality());
        parts.add(address.getSubLocality());

        StringBuilder name = new StringBuilder();
        for (String part : parts) {
            if (part == null || part.isEmpty()) {
                continue;
            }
            if (name.length() > 0) {
                name.append(' ');
            }
            name.append(part);
        }
        if (name.length() == 0 && address.getCountryName() != null) {
            name.append(address.getCountryName());
        }
        return name.toString();
    }
}
