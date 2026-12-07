package com.revcam.bench;

import android.app.*;
import android.content.*;
import android.content.pm.ServiceInfo;
import android.hardware.usb.*;
import android.os.*;
import com.revcam.protocol.*;
import java.util.List;

/** A user-started connected-device session. No boot receiver or camera permission. */
public final class MonitorService extends Service {
    static final String START="com.revcam.bench.START", STOP="com.revcam.bench.STOP";
    private static final String CHANNEL="controller";
    private final Handler main=new Handler(Looper.getMainLooper());
    private final LocalBinder binder=new LocalBinder();
    private final StateTracker tracker=new StateTracker();
    private UsbManager manager;
    private volatile int generation;
    private UsbCdcTransport transport;
    private boolean desired, opening;
    private int vendor,product,failures,rejected,accepted;
    private long nextRetry,openedAt;
    private String deviceName="",status="No USB session";
    public final class LocalBinder extends Binder { MonitorService service(){return MonitorService.this;} }
    public static final class Snapshot {
        final boolean running; final String transportStatus; final StateMessage message;
        final long age; final int accepted,rejected,buttonEdges;
        Snapshot(boolean running,String status,StateMessage m,long age,int ok,int bad,int edges){
            this.running=running;transportStatus=status;message=m;this.age=age;
            accepted=ok;rejected=bad;buttonEdges=edges;
        }
    }
    Snapshot snapshot() {
        long now=SystemClock.elapsedRealtime();
        return new Snapshot(desired,status,tracker.current(now),tracker.ageMs(now),accepted,rejected,tracker.buttonEdges());
    }
    @Override public IBinder onBind(Intent intent){return binder;}
    @Override public void onCreate(){
        super.onCreate();manager=(UsbManager)getSystemService(USB_SERVICE);
        NotificationManager notifications=getSystemService(NotificationManager.class);
        notifications.createNotificationChannel(new NotificationChannel(CHANNEL,"Controller session",NotificationManager.IMPORTANCE_LOW));
        main.post(tick);
    }
    @Override public int onStartCommand(Intent intent,int flags,int startId){
        if(intent==null || STOP.equals(intent.getAction())) { stopSession();return START_NOT_STICKY; }
        if(!START.equals(intent.getAction()))return START_NOT_STICKY;
        UsbDevice device=manager.getDeviceList().get(intent.getStringExtra("device"));
        if(device==null || !UsbCdcTransport.supports(device) || !manager.hasPermission(device)){
            status="Select a controller and grant USB permission";stopSelf();return START_NOT_STICKY;
        }
        Intent open=new Intent(this,MainActivity.class);
        PendingIntent content=PendingIntent.getActivity(this,0,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        PendingIntent stop=PendingIntent.getService(this,1,new Intent(this,MonitorService.class).setAction(STOP),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        Notification notification=new Notification.Builder(this,CHANNEL)
                .setSmallIcon(android.R.drawable.stat_sys_data_usb).setContentTitle("Revcam controller session")
                .setContentText("USB trigger monitor active — camera video not implemented")
                .setContentIntent(content).addAction(new Notification.Action.Builder(null,"Stop",stop).build())
                .setOngoing(true).build();
        try {
            if(Build.VERSION.SDK_INT>=29) startForeground(1,notification,ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE);
            else startForeground(1,notification);
        } catch(RuntimeException e) {
            status="Cannot start USB session: "+e.getClass().getSimpleName();stopSelf();return START_NOT_STICKY;
        }
        desired=true;vendor=device.getVendorId();product=device.getProductId();failures=0;
        begin(device);return START_NOT_STICKY;
    }
    private void begin(UsbDevice device){
        closeTransport();tracker.clear();accepted=0;rejected=0;
        opening=true;deviceName=device.getDeviceName();status="Opening USB controller";
        int token=++generation;
        new Thread(()->{
            UsbCdcTransport local=null;
            try {
                local=new UsbCdcTransport(manager,device);
                final UsbCdcTransport ready=local;
                main.post(()->{
                    if(token!=generation || !desired){ready.close();return;}
                    transport=ready;opening=false;openedAt=SystemClock.elapsedRealtime();
                    status="USB open — waiting for controller firmware";
                });
                LineDecoder decoder=new LineDecoder(new LineDecoder.Sink(){
                    public void onMessage(StateMessage m){
                        main.post(()->{
                            if(token!=generation || !desired)return;
                            if(tracker.accept(m,SystemClock.elapsedRealtime())){
                                accepted++;failures=0;status="USB connected";
                            }
                        });
                    }
                    public void onRejectedLine(){main.post(()->{if(token==generation)rejected++;});}
                });
                byte[] buffer=new byte[512];
                while(token==generation){int count=local.read(buffer);if(count>0)decoder.accept(buffer,count);}
            }catch(Exception e){
                String reason=e.getMessage()==null?e.getClass().getSimpleName():e.getMessage();
                main.post(()->{if(token==generation && desired)fault(reason);});
            }finally{if(local!=null)local.close();}
        },"revcam-usb").start();
    }
    private void closeTransport(){
        generation++;opening=false;
        if(transport!=null){transport.close();transport=null;}
    }
    private void fault(String reason){
        closeTransport();tracker.clear();status="Unavailable: "+reason;
        failures=Math.min(failures+1,5);
        nextRetry=SystemClock.elapsedRealtime()+Math.min(5000,250L<<(failures-1));
    }
    private final Runnable tick=new Runnable(){public void run(){
        long now=SystemClock.elapsedRealtime();
        if(desired && transport!=null){
            if(!manager.getDeviceList().containsKey(deviceName))fault("controller detached");
            else if(now-openedAt>5000 && (tracker.ageMs(now)<0 || tracker.ageMs(now)>5000))
                fault("no advancing valid controller messages");
        }
        if(desired && transport==null && !opening && now>=nextRetry){
            List<UsbDevice> candidates=UsbCdcTransport.candidates(manager);
            candidates.removeIf(d->d.getVendorId()!=vendor || d.getProductId()!=product);
            if(candidates.size()==1 && manager.hasPermission(candidates.get(0)))begin(candidates.get(0));
            else {
                status=candidates.size()>1?"Multiple matching controllers — stop and select one":
                        candidates.size()==1?"USB permission required — return to app and connect":"Waiting for controller reconnect";
                nextRetry=now+1000;
            }
        }
        main.postDelayed(this,100);
    }};
    void stopSession(){
        desired=false;closeTransport();tracker.clear();status="USB session stopped";
        stopForeground(STOP_FOREGROUND_REMOVE);stopSelf();
    }
    @Override public void onDestroy(){desired=false;closeTransport();main.removeCallbacksAndMessages(null);super.onDestroy();}
}
