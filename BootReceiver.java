package com.example.taskreminder;
import android.content.*;

public class BootReceiver extends BroadcastReceiver {
  @Override public void onReceive(Context c,Intent i){ Alarms.rescheduleAll(c); Alarms.sync(c); }
}
