package com.example.taskreminder;
import android.app.*;
import android.content.*;
import android.content.pm.ServiceInfo;
import android.media.*;
import android.os.*;
import androidx.core.app.NotificationCompat;
import org.json.JSONObject;

public class AlarmService extends Service {
  MediaPlayer mp; Vibrator vib; PowerManager.WakeLock wl;
  @Override public IBinder onBind(Intent i){ return null; }

  @Override public int onStartCommand(Intent i,int f,int sid){
    if(i==null||"STOP".equals(i.getAction())){ stopSelf(); return START_NOT_STICKY; }
    String s=i.getStringExtra("task"); JSONObject t;
    try{ t=new JSONObject(s); }catch(Exception e){ stopSelf(); return START_NOT_STICKY; }
    NotificationManager nm=(NotificationManager)getSystemService(NOTIFICATION_SERVICE);
    if(Build.VERSION.SDK_INT>=26){
      NotificationChannel ch=new NotificationChannel("alarm","التنبيهات",NotificationManager.IMPORTANCE_HIGH);
      ch.setSound(null,null); ch.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
      nm.createNotificationChannel(ch);
    }
    PendingIntent fsi=PendingIntent.getActivity(this,1,new Intent(this,AlarmActivity.class).putExtra("task",s).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
    PendingIntent stop=PendingIntent.getService(this,2,new Intent(this,AlarmService.class).setAction("STOP"),PendingIntent.FLAG_IMMUTABLE);
    Notification n=new NotificationCompat.Builder(this,"alarm").setSmallIcon(ic("drawable","ic_stat",android.R.drawable.ic_lock_idle_alarm)).setLargeIcon(large())
      .setContentTitle(t.optString("title")).setContentText("حان موعد المهمة")
      .setCategory(NotificationCompat.CATEGORY_ALARM).setPriority(NotificationCompat.PRIORITY_MAX)
      .setFullScreenIntent(fsi,true).setContentIntent(fsi).addAction(0,"إيقاف",stop).setOngoing(true).build();
    try{
      Alarms.log(this,"بدأت خدمة الصوت");
      if(Build.VERSION.SDK_INT>=29) startForeground(7,n,ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK); else startForeground(7,n);
    }catch(Exception e){ Alarms.log(this,"startForeground فشل: "+e); }

    if(android.provider.Settings.canDrawOverlays(this)) try{ startActivity(new Intent(this,AlarmActivity.class).putExtra("task",s).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); }catch(Exception e){}
    wl=((PowerManager)getSystemService(POWER_SERVICE)).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"app:alarm");
    wl.acquire(3*60*1000L);
    play(t.optString("sound"));
    vib=(Vibrator)getSystemService(VIBRATOR_SERVICE);
    if(vib!=null) vib.vibrate(new long[]{0,600,400},0);
    new Handler(Looper.getMainLooper()).postDelayed(this::stopSelf,120000);
    return START_NOT_STICKY;
  }

  int ic(String type,String name,int def){ int r=getResources().getIdentifier(name,type,getPackageName()); return r!=0?r:def; }
  android.graphics.Bitmap large(){ try{ return android.graphics.BitmapFactory.decodeResource(getResources(),ic("mipmap","ic_launcher",0)); }catch(Exception e){ return null; } }

  void play(String path){
    try{
      if(mp!=null) mp.release();
      mp=new MediaPlayer();
      mp.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build());
      if(!path.isEmpty()) mp.setDataSource(path);
      else mp.setDataSource(this,RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM));
      mp.setLooping(true); mp.prepare(); mp.start();
    }catch(Exception e){
      if(!path.isEmpty()) play("");
    }
  }

  @Override public void onDestroy(){
    if(mp!=null){ try{ mp.stop(); }catch(Exception e){} mp.release(); mp=null; }
    if(vib!=null) vib.cancel();
    if(wl!=null&&wl.isHeld()) wl.release();
    super.onDestroy();
  }
}
