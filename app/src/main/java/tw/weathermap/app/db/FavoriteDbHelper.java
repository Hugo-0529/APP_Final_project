package tw.weathermap.app.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

import tw.weathermap.app.data.Favorite;

/**
 * 「我的最愛城市」的 SQLite 存取。
 *
 * ┌── 課堂技術三：SQLite（10 分）────────────────────────────┐
 * │ 來自 Lab11。SQLiteOpenHelper 負責建庫建表與版本升級：      │
 * │  - onCreate：第一次建立資料庫時執行（建表）                │
 * │  - onUpgrade：DB_VERSION 改變時執行（遷移）                │
 * │ CRUD 不手拼 SQL 字串，用 insert / query / delete +         │
 * │ ContentValues 與 where 參數，避免 SQL injection。          │
 * │ 資料放在 app 私有目錄，不用權限，離線可用。                 │
 * └────────────────────────────────────────────────────────────┘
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
     * @return 新增的列 id；失敗回 -1（insert 的回傳值）
     */
    public long add(String name, double latitude, double longitude) {
        ContentValues values = new ContentValues();
        values.put(COL_NAME, name);
        values.put(COL_LAT, latitude);
        values.put(COL_LON, longitude);
        return getWritableDatabase().insert(TABLE, null, values);
    }

    /** 刪除一筆最愛（長按清單項目時呼叫）。 */
    public void delete(long id) {
        getWritableDatabase().delete(
                TABLE, COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    /** 取得全部最愛，新的在最上面。 */
    public List<Favorite> getAll() {
        List<Favorite> result = new ArrayList<>();
        Cursor cursor = getReadableDatabase().query(
                TABLE,                       // table
                null,                         // 所有欄位
                null, null,                   // 不篩選
                null, null,                   // 不分組
                COL_ID + " DESC");            // 新到舊
        try {
            int iId = cursor.getColumnIndexOrThrow(COL_ID);
            int iName = cursor.getColumnIndexOrThrow(COL_NAME);
            int iLat = cursor.getColumnIndexOrThrow(COL_LAT);
            int iLon = cursor.getColumnIndexOrThrow(COL_LON);
            while (cursor.moveToNext()) {
                result.add(new Favorite(
                        cursor.getLong(iId),
                        cursor.getString(iName),
                        cursor.getDouble(iLat),
                        cursor.getDouble(iLon)));
            }
            return result;
        } finally {
            cursor.close();   // Cursor 一定要關，否則洩漏
        }
    }

    /**
     * 判斷該座標是否已在最愛。
     * 經緯度用浮點數比較會有精度問題，改用 BETWEEN 取一個
     * ±0.0001 度（約 11 公尺）的範圍，避免同一個點重複加入。
     */
    public boolean exists(double latitude, double longitude) {
        final double EPSILON = 0.0001;
        String where = COL_LAT + " BETWEEN ? AND ? AND "
                + COL_LON + " BETWEEN ? AND ?";
        String[] args = {
                String.valueOf(latitude - EPSILON), String.valueOf(latitude + EPSILON),
                String.valueOf(longitude - EPSILON), String.valueOf(longitude + EPSILON),
        };
        Cursor cursor = getReadableDatabase().query(
                TABLE, new String[]{"COUNT(*)"},
                where, args, null, null, null);
        try {
            cursor.moveToFirst();
            return cursor.getInt(0) > 0;
        } finally {
            cursor.close();
        }
    }
}
