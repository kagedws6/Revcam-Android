package com.revcam.bench;

import android.app.*;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.PixelFormat;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import com.revcam.protocol.CameraPresentation;
import static com.revcam.protocol.CameraPresentation.Reverse.*;

/** Explicitly user-started, five-minute simulator. Never consumes real USB input. */
public final class OverlayDemoService extends Service {
    static final String START = "com.revcam.bench.OVERLAY_START";
    static final String STOP = "com.revcam.bench.OVERLAY_STOP";
    private static final String TOGGLE = "com.revcam.bench.OVERLAY_TOGGLE";
    private static final String CHANNEL = "overlay-demo";
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final CameraPresentation state = new CameraPresentation();
    private WindowManager windows;
    private View window;
    private boolean running;
    private long expires;

    @Override public IBinder onBind(Intent intent) { return null; }
    @Override public void onCreate() {
        super.onCreate(); windows = getSystemService(WindowManager.class);
        getSystemService(NotificationManager.class).createNotificationChannel(
                new NotificationChannel(CHANNEL, "Camera screen demo", NotificationManager.IMPORTANCE_LOW));
    }
    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent == null ? null : intent.getAction();
        if (STOP.equals(action)) { end(); return START_NOT_STICKY; }
        if (TOGGLE.equals(action) && running) { toggle(); return START_NOT_STICKY; }
        if (!START.equals(action) || !Settings.canDrawOverlays(this)) { end(); return START_NOT_STICKY; }
        // Called only from the visible activity's Start button, not from boot/background events.
        try {
            Notification notification = notification();
            if (Build.VERSION.SDK_INT >= 34)
                startForeground(2, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
            else startForeground(2, notification);
            running = true; expires = SystemClock.elapsedRealtime() + 5 * 60_000;
            state.closeView(); state.updateReverse(INACTIVE);
            show(); handler.removeCallbacks(watchdog); handler.post(watchdog);
        } catch (RuntimeException failure) {
            android.util.Log.e("RevcamOverlay", "Could not start camera-screen demo", failure); end();
        }
        return START_NOT_STICKY;
    }
    private Notification notification() {
        PendingIntent open = PendingIntent.getActivity(this, 20, new Intent(this, MainActivity.class),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        PendingIntent stop = PendingIntent.getService(this, 21, new Intent(this, OverlayDemoService.class).setAction(STOP),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        PendingIntent toggle = PendingIntent.getService(this, 22, new Intent(this, OverlayDemoService.class).setAction(TOGGLE),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        return new Notification.Builder(this, CHANNEL).setSmallIcon(R.drawable.ic_controller)
                .setContentTitle("Revcam camera-screen DEMO")
                .setContentText("Simulated reverse only · stops after 5 minutes")
                .setContentIntent(open).setOngoing(true)
                .addAction(new Notification.Action.Builder(null, "Toggle simulated reverse", toggle).build())
                .addAction(new Notification.Action.Builder(null, "Stop demo", stop).build()).build();
    }
    private void toggle() {
        state.updateReverse(state.reverse() == ACTIVE ? INACTIVE : ACTIVE); showSafely();
    }
    private void showSafely() {
        try { show(); }
        catch (RuntimeException failure) {
            android.util.Log.e("RevcamOverlay", "Could not update camera-screen demo", failure); end();
        }
    }
    private void show() {
        removeWindow();
        boolean full = state.isVisible();
        if (full) {
            CameraPanel panel = new CameraPanel(this, () -> { state.closeView(); showSafely(); });
            panel.setSource("DEMO · " + (state.isManual() ? "MANUAL VIEW" : "SIMULATED REVERSE")
                    + " · Trigger: " + state.reverse());
            panel.controls.addView(CameraPanel.button(this, "Simulate reverse " + (state.reverse() == ACTIVE ? "OFF" : "ON"), this::toggle));
            panel.controls.addView(CameraPanel.button(this, "Lose trigger", () -> { state.updateReverse(UNKNOWN); showSafely(); }));
            panel.controls.addView(CameraPanel.button(this, "Stop demo", this::end));
            window = panel;
        } else {
            LinearLayout chip = new LinearLayout(this); chip.setOrientation(LinearLayout.VERTICAL);
            chip.setBackgroundColor(CameraPanel.BACKGROUND); chip.setElevation(CameraPanel.dp(this, 8));
            int pad = CameraPanel.dp(this, 8); chip.setPadding(pad, pad, pad, pad);
            chip.addView(CameraPanel.label(this, "DEMO · Reverse " + state.reverse(), 15, CameraPanel.AMBER));
            LinearLayout buttons = new LinearLayout(this);
            buttons.addView(CameraPanel.button(this, "Reverse " + (state.reverse() == ACTIVE ? "OFF" : "ON"), this::toggle));
            buttons.addView(CameraPanel.button(this, "Manual view", () -> { state.openManual(); showSafely(); }));
            buttons.addView(CameraPanel.button(this, "Stop", this::end)); chip.addView(buttons);
            window = chip;
        }
        int flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
        if (full) flags |= WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON;
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                full ? -1 : -2, full ? -1 : -2, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                flags, PixelFormat.OPAQUE);
        params.gravity = full ? Gravity.CENTER : Gravity.BOTTOM | Gravity.START;
        if (!full) { params.x = CameraPanel.dp(this, 16); params.y = CameraPanel.dp(this, 28); }
        windows.addView(window, params);
    }
    private final Runnable watchdog = new Runnable() { @Override public void run() {
        if (!running) return;
        if (SystemClock.elapsedRealtime() >= expires || !Settings.canDrawOverlays(OverlayDemoService.this)
                || getSystemService(KeyguardManager.class).isKeyguardLocked()) { end(); return; }
        handler.postDelayed(this, 500);
    }};
    private void removeWindow() {
        if (window != null) {
            if (window.isAttachedToWindow()) windows.removeViewImmediate(window);
            window = null;
        }
    }
    private void end() {
        running = false; handler.removeCallbacksAndMessages(null); removeWindow();
        stopForeground(STOP_FOREGROUND_REMOVE); stopSelf();
    }
    @Override public void onDestroy() { end(); super.onDestroy(); }
}
