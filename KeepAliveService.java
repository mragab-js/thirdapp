package com.example.taskreminder;
import android.app.*;
import android.content.*;
import android.content.pm.ServiceInfo;
import android.os.*;
import androidx.core.app.NotificationCompat;

public class KeepAliveService extends Service {
  @Override public IBinder onBind(Intent i){ return null; }
  @Override public int onStartCommand(Intent i,int f,int sid){
    NotificationManager nm=(NotificationManager)getSystemService(NOTIFICATION_SERVICE);
    if(Build.VERSION.SDK_INT>=26) nm.createNotificationChannel(new NotificationChannel("keep","حالة التذكيرات",NotificationManager.IMPORTANCE_MIN));
    int ic=getResources().getIdentifier("ic_stat","drawable",getPackageName());
    Notification n=new NotificationCompat.Builder(this,"keep").setSmallIcon(ic!=0?ic:android.R.drawable.ic_lock_idle_alarm)
      .setContentTitle("التذكيرات مفعّلة").setPriority(NotificationCompat.PRIORITY_MIN).setOngoing(true).build();
    try{
      if(Build.VERSION.SDK_INT>=34) startForeground(8,n,ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE); else startForeground(8,n);
    }catch(Exception e){ Alarms.log(this,"keep: "+e); stopSelf(); }
    return START_STICKY;
  }
}
