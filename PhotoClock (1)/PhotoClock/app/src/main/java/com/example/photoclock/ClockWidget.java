package com.example.photoclock;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.widget.RemoteViews;
import java.io.File;

public class ClockWidget extends AppWidgetProvider {
    static File photo(Context c) {
        return new File(c.getFilesDir(), "photo.jpg");
    }

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget);
        Bitmap b = BitmapFactory.decodeFile(photo(c).getPath());
        if (b != null) v.setImageViewBitmap(R.id.photo, b);
        // Tap the widget to change the photo
        v.setOnClickPendingIntent(R.id.root, PendingIntent.getActivity(c, 0,
                new Intent(c, PickActivity.class), PendingIntent.FLAG_IMMUTABLE));
        for (int id : ids) m.updateAppWidget(id, v);
    }
}
