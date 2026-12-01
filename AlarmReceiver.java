package com.example.taskreminder;
import android.content.*;
import org.json.JSONObject;

public class AlarmReceiver extends BroadcastReceiver {
  @Override public void onReceive(Context c,Intent i){
    try{ JSONObject t=new JSONObject(i.getStringExtra("task")); Alarms.fire(c,t); Alarms.fired(c,t); }catch(Exception e){}
  }
}
