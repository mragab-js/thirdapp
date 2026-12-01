package com.example.taskreminder;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.*;
import android.view.*;
import android.widget.*;
import org.json.JSONObject;
import java.text.DateFormat;
import java.util.Date;

public class AlarmActivity extends Activity {
  @Override protected void onCreate(Bundle b){
    super.onCreate(b);
    if(Build.VERSION.SDK_INT>=27){ setShowWhenLocked(true); setTurnScreenOn(true); }
    getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED|WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON|WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON|WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD);
    JSONObject t;
    try{ t=new JSONObject(getIntent().getStringExtra("task")); }catch(Exception e){ finish(); return; }
    int bg,fg;
    try{ bg=Color.parseColor(t.optString("bg","#0f2a2e")); fg=Color.parseColor(t.optString("fg","#f3efe6")); }catch(Exception e){ bg=Color.BLACK; fg=Color.WHITE; }
    LinearLayout l=new LinearLayout(this);
    l.setOrientation(LinearLayout.VERTICAL); l.setGravity(Gravity.CENTER); l.setBackgroundColor(bg); l.setPadding(60,60,60,60);
    TextView a=new TextView(this); a.setText(t.optString("title")); a.setTextColor(fg); a.setTextSize(36); a.setGravity(Gravity.CENTER);
    TextView c=new TextView(this); c.setText(DateFormat.getTimeInstance(DateFormat.SHORT).format(new Date())); c.setTextColor(fg); c.setTextSize(20); c.setPadding(0,24,0,72);
    Button s=new Button(this); s.setText("تم"); s.setTextSize(22);
    s.setOnClickListener(v->{ startService(new Intent(this,AlarmService.class).setAction("STOP")); finish(); });
    l.addView(a); l.addView(c); l.addView(s);
    setContentView(l);
  }
}
