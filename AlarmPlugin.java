package com.example.taskreminder;
import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.util.Base64;
import com.getcapacitor.*;
import com.getcapacitor.annotation.CapacitorPlugin;
import java.io.*;

@CapacitorPlugin(name="TaskAlarm")
public class AlarmPlugin extends Plugin {
  @PluginMethod public void schedule(PluginCall call){ Alarms.add(getContext(),call.getData()); Alarms.sync(getContext()); call.resolve(); }
  @PluginMethod public void cancel(PluginCall call){ Alarms.remove(getContext(),call.getInt("id",0)); Alarms.sync(getContext()); call.resolve(); }
  @PluginMethod public void sync(PluginCall call){ Alarms.sync(getContext()); call.resolve(); }
  @PluginMethod public void fire(PluginCall call){ Alarms.fire(getContext(),call.getData()); call.resolve(); }
  @PluginMethod public void saveAudio(PluginCall call){
    try{
      File f=new File(getContext().getFilesDir(),"snd_"+System.currentTimeMillis()+"."+call.getString("ext","webm"));
      FileOutputStream o=new FileOutputStream(f);
      o.write(Base64.decode(call.getString("data"),Base64.DEFAULT)); o.close();
      JSObject r=new JSObject(); r.put("path",f.getAbsolutePath()); call.resolve(r);
    }catch(Exception e){ call.reject(e.getMessage()); }
  }
  @PluginMethod public void batteryExempt(PluginCall call){
    open(new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,Uri.parse("package:"+getContext().getPackageName())));
    call.resolve();
  }
  @PluginMethod public void openSetting(PluginCall call){
    String t=call.getString("type","app"), p="package:"+getContext().getPackageName();
    Intent i;
    if(t.equals("overlay")) i=new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse(p));
    else if(t.equals("fullscreen")&&Build.VERSION.SDK_INT>=34) i=new Intent("android.settings.MANAGE_APP_USE_FULL_SCREEN_INTENT",Uri.parse(p));
    else i=new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse(p));
    open(i); call.resolve();
  }
  @PluginMethod public void status(PluginCall call){
    Context c=getContext(); JSObject r=new JSObject();
    PowerManager pm=(PowerManager)c.getSystemService(Context.POWER_SERVICE);
    AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
    NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
    r.put("battery",pm.isIgnoringBatteryOptimizations(c.getPackageName()));
    r.put("overlay",Settings.canDrawOverlays(c));
    r.put("fullscreen",Build.VERSION.SDK_INT<34||nm.canUseFullScreenIntent());
    r.put("exact",Build.VERSION.SDK_INT<31||am.canScheduleExactAlarms());
    AlarmManager.AlarmClockInfo n=am.getNextAlarmClock();
    r.put("next",n==null?0:n.getTriggerTime());
    r.put("device",Build.MANUFACTURER+" "+Build.MODEL);
    r.put("sdk",Build.VERSION.SDK_INT);
    r.put("log",Alarms.sp(c).getString("log",""));
    call.resolve(r);
  }
  void open(Intent i){ try{ i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); getContext().startActivity(i); }catch(Exception e){} }
}
