package com.example.photoclock;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.os.Bundle;
import android.widget.Toast;
import java.io.FileOutputStream;
import java.io.OutputStream;

public class PickActivity extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (state != null) return;
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("image/*");
        startActivityForResult(i, 1);
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        if (result != RESULT_OK || data == null) { finish(); return; }
        try {
            Bitmap b = ImageDecoder.decodeBitmap(
                    ImageDecoder.createSource(getContentResolver(), data.getData()),
                    (decoder, info, source) -> {
                        decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
                        int w = info.getSize().getWidth(), h = info.getSize().getHeight();
                        // Widgets have a strict image memory limit, so shrink
                        float s = Math.min(1f, 800f / Math.max(w, h));
                        decoder.setTargetSize(Math.max(1, (int) (w * s)), Math.max(1, (int) (h * s)));
                    });
            try (OutputStream out = new FileOutputStream(ClockWidget.photo(this))) {
                b.compress(Bitmap.CompressFormat.JPEG, 90, out);
            }
            AppWidgetManager m = AppWidgetManager.getInstance(this);
            new ClockWidget().onUpdate(this, m,
                    m.getAppWidgetIds(new ComponentName(this, ClockWidget.class)));
            int id = getIntent().getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, 0);
            setResult(RESULT_OK, new Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id));
            Toast.makeText(this, "Photo set", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Could not load that photo", Toast.LENGTH_LONG).show();
        }
        finish();
    }
}
