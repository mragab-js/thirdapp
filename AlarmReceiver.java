package com.example.taskreminder;
import android.content.*;
import org.json.JSONObject;

public class AlarmReceiver extends BroadcastReceiver {
  @Override public void onReceive(Context c,Intent i){
    try{
      JSONObject t=new JSONObject(i.getStringExtra("task"));
      long late=(System.currentTimeMillis()-t.optLong("at"))/1000;
      Alarms.log(c,"وصل المنبه "+t.optString("title")+" متأخر "+late+" ث");
      Alarms.fire(c,t); Alarms.fired(c,t); Alarms.sync(c);
    }catch(Exception e){ Alarms.log(c,"خطأ: "+e); }
  }
}
