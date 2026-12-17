package tw.weathermap.app.adapter;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;

import java.util.ArrayList;
import java.util.List;

import tw.weathermap.app.data.DailyForecast;

/**
 * 【共用契約】7 天預報清單的 Adapter。
 *
 * ┌── 課堂技術二：ListView（10 分）────────────────────────┐
 * │ 來自 Lab6。ListView 是容器、Data 是資料、Adapter 負責轉換│
 * │ 重點是 convertView 回收與 ViewHolder 模式。             │
 * └─────────────────────────────────────────────────────────┘
 *
 * ⚠ 簽章由 PR01 定案，不可更動。
 * TODO(PR04 / 鄧家齊)：實作 getView 與 ViewHolder，inflate item_forecast.xml。
 */
public class ForecastAdapter extends BaseAdapter {

    private final Context context;
    private final List<DailyForecast> items = new ArrayList<>();

    public ForecastAdapter(Context context) {
        this.context = context;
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
        // TODO(PR04)：目前固定回 0，讓骨架能安全顯示空清單而不會當掉。
        return 0;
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
        // TODO(PR04)：inflate R.layout.item_forecast、設定日期／天氣／溫度，
        //             並示範 convertView 回收 + ViewHolder。
        throw new UnsupportedOperationException("ForecastAdapter.getView 尚未實作（PR04）");
    }
}
