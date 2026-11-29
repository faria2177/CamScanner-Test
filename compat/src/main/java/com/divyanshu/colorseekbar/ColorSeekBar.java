package com.divyanshu.colorseekbar;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import com.overload.compat.R;

/** Horizontal gradient bar; dragging picks a colour from the seed colours. */
public class ColorSeekBar extends View {

    public interface OnColorChangeListener {
        void onColorChangeListener(int color);
    }

    private int[] colors = {Color.BLACK, Color.RED, Color.YELLOW, Color.GREEN, Color.CYAN, Color.BLUE, Color.MAGENTA, Color.WHITE};
    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumbStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF bar = new RectF();
    private float thumbX = -1f;
    private int currentColor = Color.BLACK;
    private OnColorChangeListener listener;
    private final float density;

    public ColorSeekBar(Context c) { this(c, null); }

    public ColorSeekBar(Context c, AttributeSet attrs) {
        super(c, attrs);
        density = getResources().getDisplayMetrics().density;
        if (attrs != null) {
            TypedArray a = c.obtainStyledAttributes(attrs, R.styleable.ColorSeekBar);
            int res = a.getResourceId(R.styleable.ColorSeekBar_colorSeeds, 0);
            a.recycle();
            if (res != 0) {
                TypedArray arr = getResources().obtainTypedArray(res);
                int[] seeds = new int[arr.length()];
                for (int i = 0; i < seeds.length; i++) seeds[i] = arr.getColor(i, Color.BLACK);
                arr.recycle();
                if (seeds.length >= 2) colors = seeds;
            }
        }
        currentColor = colors[0];
        thumbStroke.setStyle(Paint.Style.STROKE);
        thumbStroke.setStrokeWidth(2 * density);
        thumbStroke.setColor(Color.GRAY);
    }

    public void setOnColorChangeListener(OnColorChangeListener l) { listener = l; }

    public int getColor() { return currentColor; }

    @Override
    protected void onMeasure(int w, int h) {
        int desired = (int) (28 * density) + getPaddingTop() + getPaddingBottom();
        setMeasuredDimension(MeasureSpec.getSize(w), resolveSize(desired, h));
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        float r = 10 * density;
        float cy = getPaddingTop() + (h - getPaddingTop() - getPaddingBottom()) / 2f;
        bar.set(getPaddingLeft() + r, cy - 3 * density, w - getPaddingRight() - r, cy + 3 * density);
        barPaint.setShader(new LinearGradient(bar.left, 0, bar.right, 0, colors, null, Shader.TileMode.CLAMP));
        if (thumbX < 0) thumbX = bar.left;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        canvas.drawRoundRect(bar, bar.height() / 2, bar.height() / 2, barPaint);
        thumbPaint.setColor(currentColor);
        float r = 9 * density;
        canvas.drawCircle(thumbX, bar.centerY(), r, thumbPaint);
        canvas.drawCircle(thumbX, bar.centerY(), r, thumbStroke);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (bar.width() <= 0) return false;
        getParent().requestDisallowInterceptTouchEvent(true);
        thumbX = Math.max(bar.left, Math.min(bar.right, e.getX()));
        currentColor = colorAt((thumbX - bar.left) / bar.width());
        if (listener != null) listener.onColorChangeListener(currentColor);
        invalidate();
        return true;
    }

    private int colorAt(float p) {
        if (p <= 0) return colors[0];
        if (p >= 1) return colors[colors.length - 1];
        float pos = p * (colors.length - 1);
        int i = (int) pos;
        float f = pos - i;
        int a = colors[i], b = colors[i + 1];
        return Color.argb(
                Math.round(Color.alpha(a) + (Color.alpha(b) - Color.alpha(a)) * f),
                Math.round(Color.red(a) + (Color.red(b) - Color.red(a)) * f),
                Math.round(Color.green(a) + (Color.green(b) - Color.green(a)) * f),
                Math.round(Color.blue(a) + (Color.blue(b) - Color.blue(a)) * f));
    }
}
