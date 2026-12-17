package tw.weathermap.app.data;

/** 【共用契約】「我的最愛城市」的一筆資料，對應 SQLite 一列。 */
public class Favorite {

    public final long id;
    public final String name;
    public final double latitude;
    public final double longitude;

    public Favorite(long id, String name, double latitude, double longitude) {
        this.id = id;
        this.name = name;
        this.latitude = latitude;
        this.longitude = longitude;
    }
}
