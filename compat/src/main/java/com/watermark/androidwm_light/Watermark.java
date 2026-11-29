package com.watermark.androidwm_light;

import android.graphics.Bitmap;
import android.widget.ImageView;

public class Watermark {
    private final Bitmap output;

    Watermark(Bitmap output) { this.output = output; }

    public Bitmap getOutputImage() { return output; }

    public void setToImageView(ImageView target) {
        if (target != null && output != null) target.setImageBitmap(output);
    }
}
