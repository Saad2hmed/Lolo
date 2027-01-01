package com.saad.mahamyoutube;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;

public class InactivityReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context ctx, Intent intent) {
        SharedPreferences prefs = ctx.getSharedPreferences("done", Context.MODE_PRIVATE);
        if (!prefs.getBoolean("inactivity_on", false)) return;
        long last = prefs.getLong("last_open_ms", System.currentTimeMillis());
        long due = last + 2L * 24 * 60 * 60 * 1000;
        boolean boot = intent != null
                && Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction());
        if (!boot && System.currentTimeMillis() >= due - 60000) {
            NotificationManager nm = (NotificationManager)
                    ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (Build.VERSION.SDK_INT >= 26) {
                nm.createNotificationChannel(new NotificationChannel(
                        "inactivity_alert", "تنبيه عدم الفتح",
                        NotificationManager.IMPORTANCE_DEFAULT));
            }
            Intent open = new Intent(ctx, MainActivity.class);
            open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            PendingIntent pi = PendingIntent.getActivity(ctx, 80, open,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            android.app.Notification.Builder b = Build.VERSION.SDK_INT >= 26
                    ? new android.app.Notification.Builder(ctx, "inactivity_alert")
                    : new android.app.Notification.Builder(ctx);
            b.setSmallIcon(android.R.drawable.ic_dialog_info)
                    .setContentTitle("وحشتنا يا بابا 🤎")
                    .setContentText("عدى يومين من غير ما تفتح التطبيق، فيديو واحد بس النهاردة؟")
                    .setContentIntent(pi).setAutoCancel(true);
            try { nm.notify(7002, b.build()); } catch (Exception ignored) {}
            // Remind again in 2 days if still not opened.
            due = System.currentTimeMillis() + 2L * 24 * 60 * 60 * 1000;
        }
        try {
            AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
            Intent i = new Intent(ctx, InactivityReceiver.class);
            PendingIntent pi = PendingIntent.getBroadcast(ctx, 79, i,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            long when = Math.max(due, System.currentTimeMillis() + 60000);
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, when, pi);
        } catch (Exception ignored) {}
    }
}
