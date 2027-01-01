package com.saad.mahamyoutube;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.RemoteViews;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

// v5.7 home-screen widget: today's next video + overall progress.
// Tap opens that video in the app at its saved position.
public class TodayWidgetProvider extends AppWidgetProvider {
    @Override public void onUpdate(Context ctx, AppWidgetManager mgr, int[] ids) {
        updateAll(ctx, mgr, ids);
    }

    static void updateAll(Context ctx, AppWidgetManager mgr, int[] ids) {
        SharedPreferences prefs = ctx.getSharedPreferences("done", Context.MODE_PRIVATE);
        int total = 0, done = 0;
        int nextPid = -1; String nextYid = null, nextTitle = null, nextPl = null;
        int contPid = -1; String contYid = null, contTitle = null, contPl = null;
        try {
            InputStream in = ctx.getAssets().open("data.json");
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192]; int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            in.close();
            JSONArray arr = new JSONArray(out.toString("UTF-8"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject p = arr.getJSONObject(i);
                JSONArray vs = p.getJSONArray("videos");
                for (int j = 0; j < vs.length(); j++) {
                    JSONObject v = vs.getJSONObject(j);
                    total++;
                    boolean d = prefs.getBoolean(
                            p.getInt("id") + "_" + v.getInt("position"),
                            v.optBoolean("done"));
                    if (d) done++;
                    else {
                        if (nextYid == null) {
                            nextPid = p.getInt("id");
                            nextYid = v.getString("ytVideoId");
                            nextTitle = v.getString("title");
                            nextPl = p.getString("title");
                        }
                        if (contYid == null
                                && prefs.getInt("pos_" + v.getString("ytVideoId"), 0) > 5000) {
                            contPid = p.getInt("id");
                            contYid = v.getString("ytVideoId");
                            contTitle = v.getString("title");
                            contPl = p.getString("title");
                        }
                    }
                }
            }
        } catch (Exception ignored) {}
        if (contYid != null) {
            nextPid = contPid; nextYid = contYid;
            nextTitle = contTitle; nextPl = contPl;
        }
        int pct = total == 0 ? 0 : done * 100 / total;
        for (int id : ids) {
            RemoteViews rv = new RemoteViews(ctx.getPackageName(), R.layout.widget_today);
            rv.setTextViewText(R.id.widget_title, "مهام يوتيوب · فيديو النهاردة");
            rv.setTextViewText(R.id.widget_video,
                    nextTitle == null ? "خلصت كل فيديوهاتك، برافو عليك"
                            : nextTitle + "\n" + nextPl);
            rv.setTextViewText(R.id.widget_progress,
                    "خلصت " + done + " من " + total + " · " + pct + "%");
            rv.setProgressBar(R.id.widget_bar, Math.max(total, 1), done, false);
            Intent open = new Intent(ctx, MainActivity.class);
            open.setAction("com.saad.mahamyoutube.OPEN_TODAY");
            open.putExtra("playlistId", nextPid);
            open.putExtra("ytId", nextYid);
            open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                    | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            PendingIntent pi = PendingIntent.getActivity(ctx, id, open,
                    PendingIntent.FLAG_UPDATE_CURRENT
                            | PendingIntent.FLAG_IMMUTABLE);
            rv.setOnClickPendingIntent(R.id.widget_root, pi);
            mgr.updateAppWidget(id, rv);
        }
    }
}
