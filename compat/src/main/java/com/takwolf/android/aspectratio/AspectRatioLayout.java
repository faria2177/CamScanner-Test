package com.takwolf.android.aspectratio;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.FrameLayout;

/** FrameLayout that keeps a width:height ratio, fitting inside the space it is given. */
public class AspectRatioLayout extends FrameLayout {
    private float ratioW = 0, ratioH = 0;

    public AspectRatioLayout(Context c) { super(c); }
    public AspectRatioLayout(Context c, AttributeSet a) { super(c, a); }
    public AspectRatioLayout(Context c, AttributeSet a, int s) { super(c, a, s); }

    public void setAspectRatio(float widthRatio, float heightRatio) {
        ratioW = widthRatio;
        ratioH = heightRatio;
        requestLayout();
    }

    @Override
    protected void onMeasure(int wSpec, int hSpec) {
        if (ratioW <= 0 || ratioH <= 0) { super.onMeasure(wSpec, hSpec); return; }
        int w = MeasureSpec.getSize(wSpec), h = MeasureSpec.getSize(hSpec);
        int wMode = MeasureSpec.getMode(wSpec), hMode = MeasureSpec.getMode(hSpec);
        float r = ratioW / ratioH;
        if (hMode == MeasureSpec.UNSPECIFIED || h == 0) h = Math.round(w / r);
        else if (wMode == MeasureSpec.UNSPECIFIED || w == 0) w = Math.round(h * r);
        else if (w / (float) h > r) w = Math.round(h * r);
        else h = Math.round(w / r);
        super.onMeasure(MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(h, MeasureSpec.EXACTLY));
    }
}
