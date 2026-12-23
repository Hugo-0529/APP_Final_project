package tw.weathermap.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import tw.weathermap.app.adapter.FavoriteAdapter;
import tw.weathermap.app.data.Favorite;
import tw.weathermap.app.db.FavoriteDbHelper;

/**
 * 我的最愛城市（SQLite 讀出）。
 *
 * ┌── 課堂技術：Toast / Dialog（Lab5）──────────────────────┐
 * │ 長按項目跳 AlertDialog 確認後才刪除，避免誤觸。           │
 * └──────────────────────────────────────────────────────────┘
 *
 * 互動設計：
 *  - 點擊：帶經緯度開 ForecastActivity 看該城市 7 天預報
 *  - 長按：AlertDialog 確認後呼叫 FavoriteDbHelper.delete()
 */
public class FavoriteActivity extends AppCompatActivity {

    private FavoriteDbHelper dbHelper;
    private FavoriteAdapter adapter;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorite);

        dbHelper = new FavoriteDbHelper(this);
        tvEmpty = findViewById(R.id.tv_empty);

        // 頁面自己提供返回入口，不依賴系統的 back 手勢
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        ListView listView = findViewById(R.id.list_favorite);
        adapter = new FavoriteAdapter(this);
        listView.setAdapter(adapter);

        // 點擊 → 看該城市的 7 天預報
        listView.setOnItemClickListener((AdapterView<?> parent, View view, int position, long id) -> {
            Favorite fav = adapter.getItem(position);
            Intent intent = new Intent(this, ForecastActivity.class);
            intent.putExtra(ForecastActivity.EXTRA_NAME, fav.name);
            intent.putExtra(ForecastActivity.EXTRA_LAT, fav.latitude);
            intent.putExtra(ForecastActivity.EXTRA_LON, fav.longitude);
            startActivity(intent);
        });

        // 長按 → AlertDialog 確認後刪除
        listView.setOnItemLongClickListener((AdapterView<?> parent, View view, int position, long id) -> {
            Favorite fav = adapter.getItem(position);
            new AlertDialog.Builder(this)
                    .setTitle(getString(R.string.delete_confirm, fav.name))
                    .setPositiveButton(R.string.delete, (dialog, which) -> {
                        dbHelper.delete(fav.id);
                        reload();
                    })
                    .setNegativeButton(R.string.cancel, null)
                    .show();
            return true;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 從預報頁返回時重新讀資料庫，保持清單同步
        reload();
    }

    /** 從 SQLite 重新讀取，並依資料有無切換空狀態提示。 */
    private void reload() {
        adapter.setData(dbHelper.getAll());
        boolean empty = adapter.getCount() == 0;
        tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
    }
}
