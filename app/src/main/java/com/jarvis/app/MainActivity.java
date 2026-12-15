package com.jarvis.app;
import android.app.*;import android.content.*;import android.graphics.*;import android.os.*;
import android.provider.MediaStore;import android.speech.tts.*;import android.util.Base64;
import android.widget.*;import androidx.appcompat.app.AppCompatActivity;import java.io.*;import java.util.*;
public class MainActivity extends AppCompatActivity {
 TextView log; EditText inp; TextToSpeech tts; boolean bgOn=false;
 BroadcastReceiver rx=new BroadcastReceiver(){ public void onReceive(Context c,Intent i){ append(i.getStringExtra("m")); } };
 protected void onCreate(Bundle b) {
  super.onCreate(b);
  requestPermissions(new String[]{"android.permission.RECORD_AUDIO","android.permission.READ_CONTACTS","android.permission.CALL_PHONE","android.permission.CAMERA","android.permission.POST_NOTIFICATIONS"}, 1);
  tts = new TextToSpeech(this, s -> { if (s == 0) tts.setLanguage(Locale.UK); });
  LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setBackgroundColor(0xFF050B14); root.setPadding(32,64,32,32);
  TextView hdr=new TextView(this); hdr.setText("J.A.R.V.I.S. // ONLINE"); hdr.setTextColor(0xFF00E5FF); hdr.setTextSize(20); hdr.setTypeface(null,1);
  log=new TextView(this); log.setTextColor(0xFFE0F7FA); log.setTextSize(15); log.setText("Systems ready, Sir.\n");
  ScrollView sv=new ScrollView(this); sv.addView(log);
  root.addView(hdr); root.addView(sv, new LinearLayout.LayoutParams(-1,0,1f));
  LinearLayout r1=new LinearLayout(this); inp=new EditText(this); inp.setHint("Ask Jarvis..."); inp.setHintTextColor(0xFF546E7A); inp.setTextColor(-1);
  Button sb=new Button(this); sb.setText("SEND"); sb.setOnClickListener(v->send(null));
  r1.addView(inp,new LinearLayout.LayoutParams(0,-2,1f)); r1.addView(sb);
  LinearLayout r2=new LinearLayout(this);
  Button mb=new Button(this); mb.setText("MIC"); mb.setOnClickListener(v->startActivityForResult(new Intent("android.speech.action.RECOGNIZE_SPEECH").putExtra("android.speech.extra.LANGUAGE_MODEL","free_form"),99));
  Button cb=new Button(this); cb.setText("CAM"); cb.setOnClickListener(v->startActivityForResult(new Intent(MediaStore.ACTION_IMAGE_CAPTURE),98));
  Button bg=new Button(this); bg.setText("BG: OFF"); bg.setOnClickListener(v->{ bgOn=!bgOn; bg.setText(bgOn?"BG: ON":"BG: OFF"); Intent i=new Intent(this,JarvisService.class); if(bgOn)startForegroundService(i); else stopService(i); });
  Button kb=new Button(this); kb.setText("KEY"); kb.setOnClickListener(v->askKey());
  r2.addView(mb); r2.addView(cb); r2.addView(bg); r2.addView(kb);
  root.addView(r2); root.addView(r1); setContentView(root);
  if (Build.VERSION.SDK_INT>=33) registerReceiver(rx,new IntentFilter("J_LOG"),4); else registerReceiver(rx,new IntentFilter("J_LOG"));
 }
 protected void onActivityResult(int q,int c,Intent d){
  super.onActivityResult(q,c,d);
  if(q==99&&c==-1&&d!=null){ ArrayList<String> l=d.getStringArrayListExtra("android.speech.extra.RESULTS"); if(l!=null&&!l.isEmpty()){ inp.setText(l.get(0)); send(null); } }
  if(q==98&&c==-1&&d!=null&&d.getExtras()!=null){ Bitmap bm=(Bitmap)d.getExtras().get("data"); if(bm!=null){ ByteArrayOutputStream o=new ByteArrayOutputStream(); bm.compress(Bitmap.CompressFormat.JPEG,80,o); send(Base64.encodeToString(o.toByteArray(),2)); } }
 }
 void send(String b64){ String raw=inp.getText().toString().trim(); if(raw.isEmpty()&&b64==null)return; String t=raw.isEmpty()?"What do you see?":raw; inp.setText(""); append("You: "+t); new Thread(()->{ String r=JarvisBrain.askImg(this,t,b64); runOnUiThread(()->{ append("Jarvis: "+r); tts.speak(r,0,null,"m"); }); }).start(); }
 void append(String s){ log.append(s+"\n"); }
 void askKey(){ EditText e=new EditText(this); new AlertDialog.Builder(this).setTitle("Gemini API Key").setView(e).setPositiveButton("Save",(d,w)->getSharedPreferences("jarvis",0).edit().putString("key",e.getText().toString().trim()).apply()).show(); }
 protected void onDestroy(){ unregisterReceiver(rx); if(tts!=null)tts.shutdown(); super.onDestroy(); }
}
