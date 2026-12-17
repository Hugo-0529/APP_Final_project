package tw.weathermap.app.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

import tw.weathermap.app.data.Favorite;

/**
 * 【共用契約】「我的最愛城市」的 SQLite 存取。
 *
 * ┌── 課堂技術三：SQLite（10 分）──────────────────────────┐
 * │ 來自 Lab11。SQLiteOpenHelper 負責建庫建表與版本升級，    │
 * │ CRUD 用 insert/query/delete，不必自己寫 SQL 字串拼接。   │
 * └─────────────────────────────────────────────────────────┘
 *
 * ⚠ 簽章由 PR01 定案，不可更動。
 * TODO(PR03 / 鄧家齊)：實作 add / delete / getAll / exists。
 */
public class FavoriteDbHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "weathermap.db";
    public static final int DB_VERSION = 1;

    public static final String TABLE = "favorite";
    public static final String COL_ID = "_id";
    public static final String COL_NAME = "name";
    public static final String COL_LAT = "latitude";
    public static final String COL_LON = "longitude";

    public FavoriteDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_NAME + " TEXT NOT NULL, "
                + COL_LAT + " REAL NOT NULL, "
                + COL_LON + " REAL NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    /**
     * 新增一筆最愛。
     *
     * @return 新增的列 id；失敗回 -1
     */
    public long add(String name, double latitude, double longitude) {
        // TODO(PR03)：尚未實作
        return -1L;
    }

    /** 刪除一筆最愛。 */
    public void delete(long id) {
        // TODO(PR03)：尚未實作
    }

    /** 取得全部最愛，依新增時間新到舊。 */
    public List<Favorite> getAll() {
        // TODO(PR03)：尚未實作。先回空清單，讓骨架能安全顯示。
        return new ArrayList<>();
    }

    /** 判斷該座標是否已加入最愛（誤差 0.0001 度內視為同一點）。 */
    public boolean exists(double latitude, double longitude) {
        // TODO(PR03)：尚未實作
        return false;
    }
}
