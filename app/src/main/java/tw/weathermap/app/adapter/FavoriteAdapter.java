package tw.weathermap.app.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import tw.weathermap.app.R;
import tw.weathermap.app.data.Favorite;

/**
 * 「我的最愛城市」清單的 Adapter。
 *
 * 與 ForecastAdapter 相同的 convertView 回收 + ViewHolder 模式，
 * 資料來源換成 SQLite（FavoriteDbHelper.getAll()）。
 */
public class FavoriteAdapter extends BaseAdapter {

    private final LayoutInflater inflater;
    private final List<Favorite> items = new ArrayList<>();

    public FavoriteAdapter(Context context) {
        this.inflater = LayoutInflater.from(context);
    }

    public void setData(List<Favorite> data) {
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
    public Favorite getItem(int position) {
        return items.get(position);
    }

    @Override
    public long getItemId(int position) {
        return items.get(position).id;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_favorite, parent, false);
            holder = new ViewHolder();
            holder.tvName = convertView.findViewById(R.id.tv_fav_name);
            holder.tvCoord = convertView.findViewById(R.id.tv_fav_coord);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Favorite fav = getItem(position);
        holder.tvName.setText(fav.name);
        holder.tvCoord.setText(String.format("%.4f, %.4f", fav.latitude, fav.longitude));
        return convertView;
    }

    private static class ViewHolder {
        TextView tvName;
        TextView tvCoord;
    }
}
