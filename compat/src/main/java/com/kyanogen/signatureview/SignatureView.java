package com.kyanogen.signatureview;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import com.overload.compat.R;

/** Finger-drawing view with the same public API the app uses. */
public class SignatureView extends View {

    private Bitmap bitmap;
    private Canvas bitmapCanvas;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private final Path path = new Path();
    private float lastX, lastY;
    private boolean enableSignature = true;
    private boolean empty = true;

    public SignatureView(Context c) { this(c, null); }

    public SignatureView(Context c, AttributeSet attrs) {
        super(c, attrs);
        int color = Color.BLACK;
        float size = 5 * getResources().getDisplayMetrics().density;
        if (attrs != null) {
            TypedArray a = c.obtainStyledAttributes(attrs, R.styleable.SignatureView);
            color = a.getColor(R.styleable.SignatureView_penColor, color);
            size = a.getDimension(R.styleable.SignatureView_penSize, size);
            enableSignature = a.getBoolean(R.styleable.SignatureView_enableSignature, true);
            a.recycle();
        }
        paint.setColor(color);
        paint.setStrokeWidth(size);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStrokeCap(Paint.Cap.ROUND);
    }

    public void setPenSize(float size) { paint.setStrokeWidth(Math.max(1f, size)); }
    public float getPenSize() { return paint.getStrokeWidth(); }
    public void setPenColor(int color) { paint.setColor(color); }
    public int getPenColor() { return paint.getColor(); }
    public void setEnableSignature(boolean enable) { enableSignature = enable; }
    public boolean isBitmapEmpty() { return empty; }

    public void clearCanvas() {
        if (bitmap != null) bitmap.eraseColor(Color.TRANSPARENT);
        path.reset();
        empty = true;
        invalidate();
    }

    public Bitmap getSignatureBitmap() {
        if (bitmap == null) return null;
        return bitmap.copy(Bitmap.Config.ARGB_8888, false);
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        if (w <= 0 || h <= 0) return;
        Bitmap nb = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas nc = new Canvas(nb);
        if (bitmap != null) nc.drawBitmap(bitmap, 0, 0, null);
        bitmap = nb;
        bitmapCanvas = nc;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (bitmap != null) canvas.drawBitmap(bitmap, 0, 0, null);
        canvas.drawPath(path, paint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (!enableSignature || bitmapCanvas == null) return false;
        float x = e.getX(), y = e.getY();
        switch (e.getAction()) {
            case MotionEvent.ACTION_DOWN:
                getParent().requestDisallowInterceptTouchEvent(true);
                path.reset();
                path.moveTo(x, y);
                lastX = x; lastY = y;
                break;
            case MotionEvent.ACTION_MOVE:
                path.quadTo(lastX, lastY, (x + lastX) / 2, (y + lastY) / 2);
                lastX = x; lastY = y;
                empty = false;
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                path.lineTo(x, y);
                bitmapCanvas.drawPath(path, paint);
                if (lastX != x || lastY != y) empty = false;
                else { bitmapCanvas.drawPoint(x, y, paint); empty = false; }
                path.reset();
                break;
            default:
                return false;
        }
        invalidate();
        return true;
    }
}
