package com.watermark.androidwm_light.bean;

import android.graphics.Color;

/** Text watermark settings (subset of androidwm-light used by the app). */
public class WatermarkText {
    public final String text;
    public double positionX = 0, positionY = 0, rotation = 0, textSize = 20;
    public int textColor = Color.BLACK, textAlpha = 50, textFont = 0;

    public WatermarkText(String text) { this.text = text; }

    public WatermarkText setPositionX(double v) { positionX = v; return this; }
    public WatermarkText setPositionY(double v) { positionY = v; return this; }
    public WatermarkText setRotation(double v) { rotation = v; return this; }
    public WatermarkText setTextSize(double v) { textSize = v; return this; }
    public WatermarkText setTextColor(int v) { textColor = v; return this; }
    /** 0..255 */
    public WatermarkText setTextAlpha(int v) { textAlpha = v; return this; }
    /** Font resource id (R.font.*), 0 = default. */
    public WatermarkText setTextFont(int v) { textFont = v; return this; }
}
