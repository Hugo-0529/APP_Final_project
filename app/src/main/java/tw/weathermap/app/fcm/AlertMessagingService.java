package tw.weathermap.app.fcm;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.google.firebase.FirebaseApp;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import tw.weathermap.app.MapActivity;
import tw.weathermap.app.R;

/**
 * 接收豪雨警報推播並顯示通知。
 *
 * ┌── 課外技術二：Firebase Cloud Messaging（15 分）─────────┐
 * │ 裝置訂閱 topic，伺服器只要對 topic 發一則訊息，           │
 * │ FCM 就會送到所有訂閱者，不必自己保存每台裝置的 token。    │
 * └───────────────────────────────────────────────────────────┘
 *
 * 訊息的兩條路徑：
 *  - App 在前景：onMessageReceived 收到，由我們自己發通知
 *  - App 在背景：notification 訊息由系統直接顯示
 *    （頻道與圖示取自 AndroidManifest 的 default_notification_*）；
 *    純 data 訊息仍會進 onMessageReceived
 *
 * 測試：Firebase Console → Messaging → 對主題 heavy_rain_alert 發送。
 */
public class AlertMessagingService extends FirebaseMessagingService {

    private static final String TAG = "AlertMessaging";

    /** 豪雨警報的 FCM topic。 */
    public static final String TOPIC = "heavy_rain_alert";

    /** 通知頻道 id，必須與 AndroidManifest 的 default_notification_channel_id 相同。 */
    public static final String CHANNEL_ID = "heavy_rain_alert";

    /** 沒有 google-services.json 的建置不會初始化 Firebase，此時推播停用、其他功能照常。 */
    public static boolean isAvailable(Context context) {
        return !FirebaseApp.getApps(context).isEmpty();
    }

    /** 建立通知頻道並訂閱豪雨 topic；可重複呼叫。 */
    public static void subscribe(Context context) {
        if (!isAvailable(context)) {
            Log.w(TAG, "缺少 google-services.json，推播功能停用");
            return;
        }
        createChannel(context);
        FirebaseMessaging.getInstance().subscribeToTopic(TOPIC)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Log.i(TAG, "已訂閱 " + TOPIC);
                    } else {
                        Log.w(TAG, "訂閱失敗", task.getException());
                    }
                });
    }

    /** token 更換後重新訂閱，確保新 token 仍收得到 topic 訊息。 */
    @Override
    public void onNewToken(@NonNull String token) {
        subscribe(this);
    }

    @Override
    public void onMessageReceived(@NonNull RemoteMessage message) {
        // data 訊息用 title / body 兩個 key；有 notification 區塊時以它為準
        String title = message.getData().get("title");
        String body = message.getData().get("body");
        RemoteMessage.Notification notification = message.getNotification();
        if (notification != null) {
            if (notification.getTitle() != null) title = notification.getTitle();
            if (notification.getBody() != null) body = notification.getBody();
        }
        if (title == null && body == null) {
            return;
        }
        showNotification(title == null ? getString(R.string.alert_channel_name) : title, body);
    }

    private void showNotification(String title, String body) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return;   // 使用者沒有授權通知
        }
        createChannel(this);

        Intent intent = new Intent(this, MapActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_rain_alert)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        // 用時間當 id，連續多則警報才不會互相覆蓋
        NotificationManagerCompat.from(this).notify((int) System.currentTimeMillis(), builder.build());
    }

    /** Android 8+ 的通知一定要屬於某個頻道；重複建立同 id 頻道不會有副作用。 */
    private static void createChannel(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }
        NotificationChannel channel = new NotificationChannel(CHANNEL_ID,
                context.getString(R.string.alert_channel_name),
                NotificationManager.IMPORTANCE_HIGH);
        channel.setDescription(context.getString(R.string.alert_channel_description));
        context.getSystemService(NotificationManager.class).createNotificationChannel(channel);
    }
}
