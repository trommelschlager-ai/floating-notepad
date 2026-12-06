package com.floatingnotepad.app;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.*;
public class MainActivity extends Activity {
 private TextView status; private boolean waiting;
 private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 @Override public void onCreate(Bundle b){super.onCreate(b);
 LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setGravity(Gravity.CENTER);l.setPadding(dp(24),dp(24),dp(24),dp(24));l.setBackgroundColor(Color.rgb(23,25,34));
 TextView title=new TextView(this);title.setText("Плавающий блокнот");title.setTextSize(27);title.setTextColor(Color.WHITE);title.setGravity(Gravity.CENTER);l.addView(title);
 status=new TextView(this);status.setTextSize(16);status.setTextColor(0xffddd9d0);status.setGravity(Gravity.CENTER);status.setPadding(0,dp(16),0,dp(20));l.addView(status);
 Button start=new Button(this);start.setText("Открыть блокнот");start.setOnClickListener(v->open());l.addView(start,new LinearLayout.LayoutParams(-1,-2));
 Button stop=new Button(this);stop.setText("Закрыть плавающее окно");stop.setOnClickListener(v->stopService(new Intent(this,NoteService.class)));l.addView(stop,new LinearLayout.LayoutParams(-1,-2));setContentView(l);}
 private void open(){if(!Settings.canDrawOverlays(this)){waiting=true;startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName())));}else launch();}
 private void launch(){try{startForegroundService(new Intent(this,NoteService.class));moveTaskToBack(true);}catch(Exception e){Toast.makeText(this,"Не удалось открыть: "+e.getMessage(),Toast.LENGTH_LONG).show();}}
 @Override protected void onResume(){super.onResume();if(status!=null)status.setText(Settings.canDrawOverlays(this)?"Разрешение получено. Заметки хранятся на устройстве.":"Разреши отображение поверх других окон.");if(waiting&&Settings.canDrawOverlays(this)){waiting=false;launch();}}
}
