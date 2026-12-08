package com.revcam.bench;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.hardware.usb.*;
import android.os.*;
import android.net.Uri;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import com.revcam.protocol.*;
import java.util.*;

public final class MainActivity extends Activity {
    private static final String PERMISSION="com.revcam.bench.USB_PERMISSION";
    private final Handler ui=new Handler(Looper.getMainLooper());
    private UsbManager usb;
    private Spinner devices;
    private TextView reverse,status,details,mode;
    private Button demoToggle;
    private List<UsbDevice> candidates=new ArrayList<>();
    private MonitorService service;
    private boolean bound,demo,demoReverse,visible;
    private String pendingDevice;
    private StateTracker demoTracker=new StateTracker();
    private long demoSeq,demoStarted;

    private final ServiceConnection binding=new ServiceConnection(){
        public void onServiceConnected(ComponentName name,IBinder binder){service=((MonitorService.LocalBinder)binder).service();}
        public void onServiceDisconnected(ComponentName name){service=null;}
    };
    private final BroadcastReceiver permissionResult=new BroadcastReceiver(){
        @Override public void onReceive(Context context,Intent intent){
            if(!PERMISSION.equals(intent.getAction()) || pendingDevice==null)return;
            UsbDevice device=intent.getParcelableExtra(UsbManager.EXTRA_DEVICE);
            if(device==null || !pendingDevice.equals(device.getDeviceName()))return;
            pendingDevice=null;
            if(intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED,false) && usb.hasPermission(device)){
                if(visible)start(device);
                else status.setText("Permission granted. Return and tap Connect to start the session.");
            }
            else status.setText("USB permission denied. Tap Connect to try again.");
        }
    };
    @Override public void onCreate(Bundle state){
        super.onCreate(state);usb=(UsbManager)getSystemService(USB_SERVICE);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);
        LinearLayout layout=new LinearLayout(this);layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(24),dp(24),dp(24),dp(24));layout.setBackgroundColor(Color.rgb(15,23,36));
        layout.setOnApplyWindowInsetsListener((view,insets)->{
            view.setPadding(dp(24)+insets.getSystemWindowInsetLeft(),dp(24)+insets.getSystemWindowInsetTop(),
                    dp(24)+insets.getSystemWindowInsetRight(),dp(24)+insets.getSystemWindowInsetBottom());
            return insets;
        });
        scroll.addView(layout);setContentView(scroll);
        text(layout,"Revcam Bench",30);
        text(layout,"Camera-screen demo and USB trigger monitor · no live video yet",16);
        button(layout,"Open camera screen",v->startActivity(new Intent(this,CameraActivity.class)));
        button(layout,"Allow camera overlay",v->startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:"+getPackageName()))));
        button(layout,"Start overlay demo (5 minutes)",v->{
            if(!Settings.canDrawOverlays(this)){
                status.setText("Tap Allow camera overlay, enable Revcam Bench, then return and start the demo.");return;
            }
            stopDemo();
            startForegroundService(new Intent(this,OverlayDemoService.class).setAction(OverlayDemoService.START));
            status.setText("Overlay demo started. Open your headunit app; use the floating Reverse ON button.");
        });
        button(layout,"Stop overlay demo",v->stopService(new Intent(this,OverlayDemoService.class)));
        mode=text(layout,"NO ACTIVE SESSION",18);
        reverse=text(layout,"REVERSE: UNKNOWN",34);
        reverse.setPadding(0,dp(28),0,dp(20));
        status=text(layout,"Connect the Pico or ESP32-S3 through the tablet’s USB hub.",18);
        details=text(layout,"Waiting for a valid controller snapshot.",15);
        devices=new Spinner(this);layout.addView(devices);
        button(layout,"Refresh USB devices",v->refresh());
        button(layout,"Connect selected controller",v->connect());
        button(layout,"Stop session",v->{stopDemo();pendingDevice=null;if(service!=null)service.stopSession();status.setText("Session stopped.");});
        button(layout,"Run demo — no USB required",v->{
            pendingDevice=null;if(service!=null)service.stopSession();
            demo=true;demoReverse=false;demoSeq=0;demoStarted=SystemClock.elapsedRealtime();demoTracker.clear();
            demoToggle.setVisibility(View.VISIBLE);
        });
        demoToggle=button(layout,"Toggle simulated reverse",v->demoReverse=!demoReverse);
        demoToggle.setVisibility(View.GONE);
        text(layout,"BENCH USE: connect test switches between GPIO4–9 and GND only. Vehicle voltage requires the protected input circuit. Demo states are simulated.",15);
        text(layout,"Pico (Revcam firmware) and native ESP32-S3 CDC controllers. No camera, microphone, location or internet permissions are requested.",14);
        if(Build.VERSION.SDK_INT>=33)button(layout,"Allow session notification (optional)",v->{
            if(checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)
                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},3);
        });
        registerUsbResultReceiver();
        refresh();
    }
    @android.annotation.SuppressLint("UnspecifiedRegisterReceiverFlag")
    private void registerUsbResultReceiver(){
        IntentFilter filter=new IntentFilter(PERMISSION);
        if(Build.VERSION.SDK_INT>=33)registerReceiver(permissionResult,filter,Context.RECEIVER_NOT_EXPORTED);
        // Pre-33 has no NOT_EXPORTED flag. A signature permission restricts the
        // legacy receiver to our own PendingIntent sender; newer systems use the flag above.
        else registerReceiver(permissionResult,filter,"com.revcam.bench.INTERNAL_USB_RESULT",null);
    }
    @Override protected void onStart(){
        super.onStart();visible=true;bound=bindService(new Intent(this,MonitorService.class),binding,BIND_AUTO_CREATE);ui.post(render);
    }
    @Override protected void onStop(){
        visible=false;stopDemo();ui.removeCallbacks(render);
        if(bound){unbindService(binding);bound=false;service=null;}
        super.onStop();
    }
    @Override protected void onDestroy(){unregisterReceiver(permissionResult);super.onDestroy();}
    private void stopDemo(){demo=false;demoTracker.clear();demoToggle.setVisibility(View.GONE);}
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private TextView text(LinearLayout parent,String value,int size){
        TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(Color.rgb(227,235,246));
        t.setPadding(0,dp(6),0,dp(6));parent.addView(t);return t;
    }
    private Button button(LinearLayout parent,String label,View.OnClickListener action){
        Button b=new Button(this);b.setText(label);b.setAllCaps(false);b.setOnClickListener(action);parent.addView(b);return b;
    }
    private void refresh(){
        candidates=UsbCdcTransport.candidates(usb);
        List<String> labels=new ArrayList<>();
        for(UsbDevice d:candidates)labels.add(String.format(Locale.US,"%s %04X:%04X · %s",
                ControllerUsbIdentity.name(d.getVendorId(),d.getProductId()),d.getVendorId(),d.getProductId(),d.getDeviceName()));
        if(labels.isEmpty())labels.add("No supported USB controller found");
        ArrayAdapter<String> adapter=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,labels);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);devices.setAdapter(adapter);
    }
    private void connect(){
        stopDemo();
        if(candidates.isEmpty()){refresh();status.setText("No controller found. Flash the bench firmware, check the data cable, and refresh.");return;}
        UsbDevice device=candidates.get(Math.max(0,devices.getSelectedItemPosition()));
        if(!usb.getDeviceList().containsKey(device.getDeviceName())){refresh();return;}
        if(usb.hasPermission(device)){start(device);return;}
        if(pendingDevice!=null)return;
        pendingDevice=device.getDeviceName();
        Intent intent=new Intent(PERMISSION).setPackage(getPackageName());
        int flags=PendingIntent.FLAG_UPDATE_CURRENT;
        if(Build.VERSION.SDK_INT>=31)flags|=PendingIntent.FLAG_MUTABLE; // Android fills in USB result extras.
        PendingIntent permission=PendingIntent.getBroadcast(this,device.getDeviceId(),intent,flags);
        usb.requestPermission(device,permission);
    }
    private void start(UsbDevice device){
        Intent intent=new Intent(this,MonitorService.class).setAction(MonitorService.START).putExtra("device",device.getDeviceName());
        startForegroundService(intent);
    }
    private final Runnable render=new Runnable(){public void run(){
        long now=SystemClock.elapsedRealtime();
        if(demo){
            try{
                String packet="{\"v\":0,\"type\":\"state\",\"device\":\"revcam-controller\",\"boot_id\":\"de00000000000001\",\"seq\":"+(demoSeq++)+
                        ",\"uptime_ms\":"+(now-demoStarted)+",\"reverse\":"+demoReverse+
                        ",\"accessory\":true,\"aux1\":false,\"aux2\":false,\"button1\":false,\"button2\":false}";
                demoTracker.accept(StateMessage.parse(packet),now);
                mode.setText("DEMO — SIMULATED INPUTS");status.setText("Demo runs while this screen is visible; no USB controller is being read.");
                show(demoTracker.current(now),0,(int)demoSeq,0,0);
            }catch(Exception e){status.setText("Demo message error");}
        }else if(service!=null){
            MonitorService.Snapshot s=service.snapshot();mode.setText(s.running?"USB CONTROLLER SESSION":"NO ACTIVE SESSION");
            // Retain actionable local messages when no service session is active.
            if(s.running)status.setText(s.transportStatus);
            show(s.message,s.age,s.accepted,s.rejected,s.buttonEdges);
        }else{mode.setText("NO ACTIVE SESSION");show(null,-1,0,0,0);}
        ui.postDelayed(this,250);
    }};
    private void show(StateMessage m,long age,int ok,int bad,int edges){
        reverse.setText(m==null?"REVERSE: UNKNOWN":m.reverse?"REVERSE: ACTIVE":"REVERSE: INACTIVE");
        reverse.setTextColor(m==null?Color.rgb(255,190,94):m.reverse?Color.rgb(110,231,183):Color.rgb(227,235,246));
        String counters="Accepted: "+ok+"   Rejected lines: "+bad+"   Button edges: "+edges;
        if(m==null)details.setText((age<0?"No valid state received.":"STALE — last valid state "+age+" ms ago.")+"\n"+counters);
        else details.setText("Accessory: "+m.accessory+"   Aux 1: "+m.aux1+"   Aux 2: "+m.aux2+
                "\nButton 1: "+m.button1+"   Button 2: "+m.button2+
                "\nBoot: "+m.bootId+"   Sequence: "+m.seq+"   Age: "+age+" ms\n"+counters);
    }
}
