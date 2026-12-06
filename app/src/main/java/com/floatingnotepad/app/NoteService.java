package com.floatingnotepad.app;
import android.app.*;
import android.content.*;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.provider.Settings;
import android.text.*;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
public class NoteService extends Service {
 private WindowManager wm; private WindowManager.LayoutParams p; private LinearLayout root; private EditText editor;
 private boolean collapsed=false, attached=false; private int x=12,y=140;
 private static final String CHANNEL="floating_note"; private static final int ID=10;
 private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 @Override public IBinder onBind(Intent i){return null;}
 @Override public void onCreate(){super.onCreate();wm=(WindowManager)getSystemService(WINDOW_SERVICE);x=dp(12);y=dp(140);}
 @Override public int onStartCommand(Intent i,int flags,int startId){
 if(i!=null&&"close".equals(i.getAction())){stopSelf();return START_NOT_STICKY;}
 NotificationManager nm=getSystemService(NotificationManager.class);nm.createNotificationChannel(new NotificationChannel(CHANNEL,"Плавающий блокнот",NotificationManager.IMPORTANCE_LOW));
 PendingIntent open=PendingIntent.getActivity(this,0,new Intent(this,MainActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
 PendingIntent close=PendingIntent.getService(this,1,new Intent(this,NoteService.class).setAction("close"),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
 Notification n=new Notification.Builder(this,CHANNEL).setSmallIcon(android.R.drawable.ic_menu_edit).setContentTitle("Плавающий блокнот").setContentText("Блокнот работает поверх приложений").setOngoing(true).setContentIntent(open).addAction(new Notification.Action.Builder((android.graphics.drawable.Icon)null,"Закрыть",close).build()).build();
 startForeground(ID,n);
 if(!Settings.canDrawOverlays(this)){stopSelf();return START_NOT_STICKY;}
 if(!attached){try{show(false);}catch(RuntimeException e){Toast.makeText(this,"Не удалось открыть плавающее окно",Toast.LENGTH_LONG).show();stopSelf();}}
 return START_NOT_STICKY;}
 private GradientDrawable bg(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
 private TextView text(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setGravity(Gravity.CENTER);return t;}
 private TextView button(String s,String desc,Runnable action){TextView t=text(s,21,0xfff3cc78);t.setContentDescription(desc);t.setBackground(bg(0xff323645,10));t.setOnClickListener(v->action.run());return t;}
 private void save(){if(editor!=null)getSharedPreferences("notes",MODE_PRIVATE).edit().putString("text",editor.getText().toString()).apply();}
 private void hideKeyboard(){if(editor!=null)((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(editor.getWindowToken(),0);}
 private void detach(){if(attached){wm.removeView(root);attached=false;}root=null;editor=null;}
 private int screenWidth(){return getResources().getDisplayMetrics().widthPixels;}
 private int screenHeight(){return getResources().getDisplayMetrics().heightPixels;}
 private void clamp(){int w=p.width,h=p.height>0?p.height:dp(52);p.x=Math.max(0,Math.min(p.x,Math.max(0,screenWidth()-w)));p.y=Math.max(0,Math.min(p.y,Math.max(0,screenHeight()-h-dp(56))));}
 private void show(boolean mini){save();hideKeyboard();if(attached){x=p.x;y=p.y;detach();}collapsed=mini;
 root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(mini?3:12),dp(mini?3:10),dp(mini?3:12),dp(mini?3:10));root.setBackground(bg(0xff20232e,mini?26:18));root.setElevation(dp(8));
 int flags=WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL|WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
 p=new WindowManager.LayoutParams(mini?dp(54):Math.min(dp(340),screenWidth()-dp(20)),mini?dp(54):Math.min(dp(320),screenHeight()-dp(100)),WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,flags,PixelFormat.TRANSLUCENT);p.gravity=Gravity.TOP|Gravity.LEFT;p.x=x;p.y=y;p.softInputMode=WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE;clamp();
 if(mini){TextView bubble=text("✎",27,0xfff3cc78);bubble.setContentDescription("Развернуть блокнот");root.addView(bubble,new LinearLayout.LayoutParams(-1,-1));drag(bubble,()->show(false));}
 else{
 LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);root.addView(header,new LinearLayout.LayoutParams(-1,dp(43)));
 TextView title=text("☰  Блокнот",17,0xfff3cc78);title.setTypeface(null,Typeface.BOLD);title.setGravity(Gravity.CENTER_VERTICAL);header.addView(title,new LinearLayout.LayoutParams(0,-1,1));drag(title,null);
 TextView min=button("−","Свернуть",()->show(true));header.addView(min,new LinearLayout.LayoutParams(dp(42),dp(38)));
 TextView close=button("×","Закрыть",()->stopSelf());LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(dp(42),dp(38));cp.leftMargin=dp(6);header.addView(close,cp);
 editor=new EditText(this);editor.setTextColor(0xffffffff);editor.setHintTextColor(0xff9a9ba8);editor.setTextSize(17);editor.setHint("Напиши заметку…");editor.setGravity(Gravity.TOP|Gravity.START);editor.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE|android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);editor.setBackground(bg(0xff171922,12));editor.setPadding(dp(12),dp(12),dp(12),dp(12));editor.setText(getSharedPreferences("notes",MODE_PRIVATE).getString("text",""));
 LinearLayout.LayoutParams ep=new LinearLayout.LayoutParams(-1,0,1);ep.topMargin=dp(8);ep.bottomMargin=dp(8);root.addView(editor,ep);
 editor.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int b,int c){save();}public void afterTextChanged(Editable e){}});
 editor.setOnTouchListener((v,e)->{if(e.getActionMasked()==MotionEvent.ACTION_DOWN&&(p.flags&WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE)!=0){p.flags&=~WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;wm.updateViewLayout(root,p);editor.requestFocus();editor.post(()->{if(editor!=null)((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showSoftInput(editor,InputMethodManager.SHOW_IMPLICIT);});}return false;});
 LinearLayout footer=new LinearLayout(this);footer.setGravity(Gravity.CENTER_VERTICAL);root.addView(footer,new LinearLayout.LayoutParams(-1,dp(38)));
 TextView label=text("Автосохранение",12,0xffb7bac8);label.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);footer.addView(label,new LinearLayout.LayoutParams(0,-1,1));
 TextView copy=button("⧉","Копировать",()->{((ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("Заметка",editor.getText()));Toast.makeText(this,"Скопировано",Toast.LENGTH_SHORT).show();});footer.addView(copy,new LinearLayout.LayoutParams(dp(42),-1));
 TextView done=button("✓","Скрыть клавиатуру",()->{save();hideKeyboard();editor.clearFocus();p.flags|=WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;wm.updateViewLayout(root,p);});LinearLayout.LayoutParams dcp=new LinearLayout.LayoutParams(dp(42),-1);dcp.leftMargin=dp(6);footer.addView(done,dcp);}
 wm.addView(root,p);attached=true;}
 private void drag(View v,Runnable tap){v.setOnTouchListener(new View.OnTouchListener(){float sx,sy;int ox,oy;boolean moved;public boolean onTouch(View a,MotionEvent e){switch(e.getActionMasked()){case MotionEvent.ACTION_DOWN:sx=e.getRawX();sy=e.getRawY();ox=p.x;oy=p.y;moved=false;return true;case MotionEvent.ACTION_MOVE:float dx=e.getRawX()-sx,dy=e.getRawY()-sy;if(Math.abs(dx)+Math.abs(dy)>dp(6))moved=true;if(moved){p.x=ox+(int)dx;p.y=oy+(int)dy;clamp();wm.updateViewLayout(root,p);}return true;case MotionEvent.ACTION_UP:if(!moved&&tap!=null){a.performClick();tap.run();}return true;case MotionEvent.ACTION_CANCEL:return true;default:return false;}}});}
 @Override public void onConfigurationChanged(android.content.res.Configuration c){super.onConfigurationChanged(c);if(attached)show(collapsed);}
 @Override public void onDestroy(){save();hideKeyboard();detach();stopForeground(STOP_FOREGROUND_REMOVE);super.onDestroy();}
}
