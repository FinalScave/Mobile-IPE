package com.rapid.util.android;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.os.Build;

import androidx.annotation.DrawableRes;
import androidx.core.app.NotificationCompat;

/**
 * 通知栏工具类
 */
public final class NotificationUtils {
    public static void notifySimple(
            Context context,
            String notificationId,
            String channelName,
            @DrawableRes int smallIcon,
            Bitmap largeIcon,
            String title,
            String content
    ) {
        String channelId = context.getPackageName();
        NotificationManager manager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    channelId, channelName, NotificationManager.IMPORTANCE_HIGH);
            channel.setShowBadge(true);
            manager.createNotificationChannel(channel);
        }
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, channelId)
                .setContentTitle(title)
                .setContentText(content)
                .setAutoCancel(true)
                .setCategory(NotificationCompat.CATEGORY_MESSAGE)
                .setVisibility(NotificationCompat.VISIBILITY_PRIVATE);
        if (smallIcon != 0) {
            builder.setSmallIcon(smallIcon);
        }
        if (largeIcon != null) {
            builder.setLargeIcon(largeIcon);
        }
        manager.notify(notificationId.hashCode(), builder.build());
    }
}
