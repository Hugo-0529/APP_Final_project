package tw.weathermap.app.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.airbnb.lottie.LottieAnimationView;

import java.util.ArrayList;
import java.util.List;

import tw.weathermap.app.R;
import tw.weathermap.app.data.DailyForecast;
import tw.weathermap.app.util.WeatherAnimHelper;
import tw.weathermap.app.util.WeatherCodeMapper;

/**
 * 7 天預報清單的 Adapter。
 *
 * ┌── 課堂技術二：ListView（10 分）────────────────────────────┐
 * │ 來自 Lab6。ListView 是容器、Adapter 負責把資料轉成清單。  │
 * │                                                            │
 * │ ListView 顯示的列數可能遠多於畫面上的列數，若每一列都重新  │
 * │ inflate 一個 View 會很浪費。Android 的做法是回收離開畫面  │
 * │ 的 convertView 再用（convertView != null 時直接重用），     │
 * │ 並用 ViewHolder 把列內的 View 存起來，避免每次            │
 * │ findViewById。                                             │
 * └────────────────────────────────────────────────────────────┘
 *
 * 每一列除了文字還有一個 Lottie 天氣圖示，同樣走 ViewHolder 快取；
 * 圖示由 WeatherAnimHelper 依 weatherCode 換動畫，Adapter 不自己判斷代碼。
 */
public class ForecastAdapter extends BaseAdapter {

    private final LayoutInflater inflater;
    private final List<DailyForecast> items = new ArrayList<>();

    public ForecastAdapter(Context context) {
        this.inflater = LayoutInflater.from(context);
    }

    /** 換掉整份資料並重畫。 */
    public void setData(List<DailyForecast> data) {
        items.clear();
        if (data != null) {
            items.addAll(data);
        }
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return items.size();
    }

    @Override
    public DailyForecast getItem(int position) {
        return items.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            // 第一次出現的列：inflate 版面，並把子 View 存進 tag
            convertView = inflater.inflate(R.layout.item_forecast, parent, false);
            holder = new ViewHolder();
            holder.animIcon = convertView.findViewById(R.id.anim_icon);
            holder.tvDate = convertView.findViewById(R.id.tv_date);
            holder.tvDesc = convertView.findViewById(R.id.tv_desc);
            holder.tvTemp = convertView.findViewById(R.id.tv_temp);
            convertView.setTag(holder);
        } else {
            // 回收再利用的列：直接拿 tag 裡的 ViewHolder，不重跑 findViewById
            holder = (ViewHolder) convertView.getTag();
        }

        DailyForecast day = getItem(position);
        holder.tvDate.setText(day.date);
        holder.tvDesc.setText(WeatherCodeMapper.describe(day.weatherCode));
        holder.tvTemp.setText(String.format("%.0f° / %.0f°", day.tempMax, day.tempMin));
        // 同一支動畫重複 bind 不會重播（WeatherAnimHelper 內部用 setTag 判斷），
        // 所以 convertView 被回收給另一列時也不會出現「舊列的圖示殘留」。
        WeatherAnimHelper.play(holder.animIcon, day.weatherCode);

        return convertView;
    }

    /** 列內 View 的快取，對應 item_forecast.xml 的四個欄位。 */
    private static class ViewHolder {
        LottieAnimationView animIcon;
        TextView tvDate;
        TextView tvDesc;
        TextView tvTemp;
    }
}
