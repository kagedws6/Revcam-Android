package com.revcam.bench;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

/** Shared landscape-friendly empty-camera screen. Never represents a live feed. */
final class CameraPanel extends LinearLayout {
    static final int BACKGROUND = Color.rgb(12, 19, 29);
    static final int TEXT = Color.rgb(231, 239, 249);
    static final int AMBER = Color.rgb(255, 193, 92);
    final LinearLayout controls;
    private final TextView source;

    CameraPanel(Context context, Runnable close) {
        super(context); setOrientation(VERTICAL); setBackgroundColor(BACKGROUND);
        setClickable(true);
        int pad = dp(context, 20); setPadding(pad, pad, pad, pad);
        setOnApplyWindowInsetsListener((v, insets) -> {
            v.setPadding(pad + insets.getSystemWindowInsetLeft(), pad + insets.getSystemWindowInsetTop(),
                    pad + insets.getSystemWindowInsetRight(), pad + insets.getSystemWindowInsetBottom());
            return insets;
        });
        LinearLayout header = new LinearLayout(context); header.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = label(context, "Rear camera", 26, TEXT);
        title.setTypeface(null, Typeface.BOLD);
        header.addView(title, new LinearLayout.LayoutParams(0, -2, 1));
        header.addView(button(context, "Close view", close)); addView(header);
        source = label(context, "MANUAL VIEW · DEMO ONLY", 16, AMBER); addView(source);

        LinearLayout empty = new LinearLayout(context); empty.setOrientation(VERTICAL);
        empty.setGravity(Gravity.CENTER); empty.setPadding(pad, pad, pad, pad);
        TextView unavailable = label(context, "Camera unavailable", 32, AMBER);
        unavailable.setGravity(Gravity.CENTER); unavailable.setTypeface(null, Typeface.BOLD);
        empty.addView(unavailable);
        TextView detail = label(context, "No live image\nThis demo tests the camera screen. It does not display video.", 18, TEXT);
        detail.setGravity(Gravity.CENTER); empty.addView(detail);
        addView(empty, new LinearLayout.LayoutParams(-1, 0, 1));
        TextView warning = label(context, "DEMO ONLY  ·  No camera feed", 16, AMBER);
        warning.setGravity(Gravity.CENTER); addView(warning);
        HorizontalScrollView scroll = new HorizontalScrollView(context);
        controls = new LinearLayout(context); controls.setGravity(Gravity.CENTER_VERTICAL);
        scroll.addView(controls); addView(scroll, new LinearLayout.LayoutParams(-1, -2));
    }
    void setSource(String value) { source.setText(value); }
    static int dp(Context c, int value) { return Math.round(value * c.getResources().getDisplayMetrics().density); }
    static TextView label(Context c, String text, int size, int color) {
        TextView v = new TextView(c); v.setText(text); v.setTextSize(size); v.setTextColor(color);
        int padding = dp(c, 6); v.setPadding(padding, padding, padding, padding); return v;
    }
    static Button button(Context c, String title, Runnable action) {
        Button b = new Button(c); b.setText(title); b.setAllCaps(false); b.setOnClickListener(v -> action.run());
        b.setMinHeight(dp(c, 48)); return b;
    }
}
