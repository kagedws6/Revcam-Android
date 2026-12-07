package com.revcam.bench;

import android.app.Activity;
import android.os.Bundle;
import android.view.WindowManager;

/** Manual empty-camera screen; needs no overlay or camera permission. */
public final class CameraActivity extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        CameraPanel panel = new CameraPanel(this, this::finish);
        panel.setSource("MANUAL VIEW · DEMO ONLY · Park is not verified");
        setContentView(panel);
    }
}
