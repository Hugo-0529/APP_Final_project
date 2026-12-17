package tw.weathermap.app;

import android.os.Bundle;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * 我的最愛城市（SQLite 讀出）。
 *
 * PR01 只負責：版面與空的 Adapter。
 * TODO(PR03 / 鄧家齊)：
 *   1. new FavoriteDbHelper(this).getAll()
 *   2. 綁進清單
 *   3. 長按跳出 Dialog 詢問是否刪除 → delete(id)
 *   4. 點擊 → 帶經緯度跳回 MapActivity 或 ForecastActivity
 */
public class FavoriteActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorite);

        ListView listView = findViewById(R.id.list_favorite);
        // TODO(PR03)：建立 FavoriteAdapter 並接上 FavoriteDbHelper.getAll()
        listView.setAdapter(null);
    }
}
