package com.watermark.androidwm_light;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.widget.ImageView;

import androidx.core.content.res.ResourcesCompat;

import com.watermark.androidwm_light.bean.WatermarkText;

/** Draws a (optionally tiled) rotated text watermark onto an image. */
public class WatermarkBuilder {
    private final Context context;
    private final Bitmap background;
    private WatermarkText text;
    private boolean tile;

    private WatermarkBuilder(Context c, Bitmap bg) { context = c; background = bg; }

    public static WatermarkBuilder create(Context c, Bitmap bitmap) { return new WatermarkBuilder(c, bitmap); }

    public static WatermarkBuilder create(Context c, ImageView view) { return new WatermarkBuilder(c, fromImageView(view)); }

    public WatermarkBuilder loadWatermarkText(WatermarkText t) { text = t; return this; }
    public WatermarkBuilder setTileMode(boolean t) { tile = t; return this; }

    public Watermark getWatermark() { return new Watermark(render()); }

    private Bitmap render() {
        if (background == null) return null;
        Bitmap out = background.copy(Bitmap.Config.ARGB_8888, true);
        if (text == null || text.text == null || text.text.isEmpty()) return out;
        Canvas canvas = new Canvas(out);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(text.textColor);
        p.setAlpha(Math.max(0, Math.min(255, text.textAlpha)));
        Typeface tf = null;
        if (text.textFont != 0) {
            try { tf = ResourcesCompat.getFont(context, text.textFont); } catch (Exception ignored) { }
        }
        if (tf != null) p.setTypeface(tf);
        // textSize scales with image width (textSize 20 is about 5% of the width).
        p.setTextSize((float) (text.textSize * out.getWidth() / 400.0));
        Rect b = new Rect();
        p.getTextBounds(text.text, 0, text.text.length(), b);
        int w = out.getWidth(), h = out.getHeight();
        canvas.save();
        canvas.rotate((float) text.rotation, w / 2f, h / 2f);
        if (tile) {
            float stepX = b.width() * 1.6f + 1, stepY = b.height() * 4f + 1;
            float diag = (float) Math.hypot(w, h);
            for (float y = -diag; y < diag * 1.5f; y += stepY) {
                for (float x = -diag; x < diag * 1.5f; x += stepX) {
                    canvas.drawText(text.text, x, y, p);
                }
            }
        } else {
            canvas.drawText(text.text, (float) (w * Math.min(text.positionX, 1)), (float) (h * Math.min(text.positionY, 1)), p);
        }
        canvas.restore();
        return out;
    }

    private static Bitmap fromImageView(ImageView v) {
        if (v == null) return null;
        Drawable d = v.getDrawable();
        if (d instanceof BitmapDrawable && ((BitmapDrawable) d).getBitmap() != null) return ((BitmapDrawable) d).getBitmap();
        if (d == null || d.getIntrinsicWidth() <= 0) return null;
        Bitmap bmp = Bitmap.createBitmap(d.getIntrinsicWidth(), d.getIntrinsicHeight(), Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        c.drawColor(Color.TRANSPARENT);
        d.setBounds(0, 0, c.getWidth(), c.getHeight());
        d.draw(c);
        return bmp;
    }
}
