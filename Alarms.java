package com.example.taskreminder;
import android.app.*;
import android.content.*;
import androidx.core.content.ContextCompat;
import org.json.*;

public class Alarms {
  static SharedPreferences sp(Context c){ return c.getSharedPreferences("alarms",0); }
  static JSONArray all(Context c){ try{ return new JSONArray(sp(c).getString("t","[]")); }catch(Exception e){ return new JSONArray(); } }
  static void store(Context c,JSONArray a){ sp(c).edit().putString("t",a.toString()).apply(); }
  static PendingIntent pi(Context c,int id,String d){
    Intent i=new Intent(c,AlarmReceiver.class).putExtra("task",d);
    return PendingIntent.getBroadcast(c,id,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  }
  static void set(Context c,JSONObject t){
    AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
    PendingIntent show=PendingIntent.getActivity(c,0,new Intent(c,MainActivity.class),PendingIntent.FLAG_IMMUTABLE);
    am.setAlarmClock(new AlarmManager.AlarmClockInfo(t.optLong("at"),show),pi(c,t.optInt("id"),t.toString()));
  }
  static void remove(Context c,int id){
    JSONArray a=all(c),n=new JSONArray();
    for(int i=0;i<a.length();i++){ JSONObject o=a.optJSONObject(i); if(o!=null&&o.optInt("id")!=id) n.put(o); }
    store(c,n);
    ((AlarmManager)c.getSystemService(Context.ALARM_SERVICE)).cancel(pi(c,id,""));
  }
  static void add(Context c,JSONObject t){ remove(c,t.optInt("id")); JSONArray a=all(c); a.put(t); store(c,a); set(c,t); }
  static void fire(Context c,JSONObject t){
    ContextCompat.startForegroundService(c,new Intent(c,AlarmService.class).putExtra("task",t.toString()));
  }
  static void fired(Context c,JSONObject t){
    String rep=t.optString("rep");
    remove(c,t.optInt("id"));
    if(!rep.isEmpty()){
      long step=rep.equals("day")?86400000L:604800000L, w=t.optLong("at");
      while(w<=System.currentTimeMillis()) w+=step;
      try{ t.put("at",w); }catch(Exception e){}
      add(c,t);
    }
  }
  static void rescheduleAll(Context c){
    JSONArray a=all(c); long now=System.currentTimeMillis();
    for(int i=0;i<a.length();i++){ JSONObject o=a.optJSONObject(i); if(o==null) continue; if(o.optLong("at")>now) set(c,o); else fired(c,o); }
  }
}
