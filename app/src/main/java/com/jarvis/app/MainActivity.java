package com.jarvis.app;
import android.app.*;import android.content.*;import android.graphics.*;import android.os.*;
import android.provider.MediaStore;import android.speech.tts.*;import android.util.Base64;
import android.webkit.*;import android.widget.*;import androidx.appcompat.app.AppCompatActivity;
import java.io.*;import java.util.*;
public class MainActivity extends AppCompatActivity {
 WebView wv; TextToSpeech tts;
 protected void onCreate(Bundle b) {
  super.onCreate(b);
  requestPermissions(new String[]{"android.permission.RECORD_AUDIO","android.permission.READ_CONTACTS","android.permission.CALL_PHONE","android.permission.CAMERA","android.permission.POST_NOTIFICATIONS"}, 1);
  tts = new TextToSpeech(this, s -> { if (s == 0) tts.setLanguage(Locale.UK); });
  wv = new WebView(this);
  wv.getSettings().setJavaScriptEnabled(true);
  wv.getSettings().setDomStorageEnabled(true);
  wv.addJavascriptInterface(new JBridge(), "JBridge");
  wv.loadUrl("file:///android_asset/index.html");
  setContentView(wv);
 }
 class JBridge {
  @JavascriptInterface public void ask(String t){ new Thread(()->{ String r=JarvisBrain.ask(MainActivity.this,t); runOnUiThread(()->{ tts.speak(r,0,null,"m"); wv.evaluateJavascript("onReply("+org.json.JSONObject.quote(r)+")",null); }); }).start(); }
  @JavascriptInterface public void say(String t){ runOnUiThread(()->tts.speak(t,0,null,"m")); }
  @JavascriptInterface public void stop(){ runOnUiThread(()->tts.stop()); }
  @JavascriptInterface public void mic(){ runOnUiThread(()->startActivityForResult(new Intent("android.speech.action.RECOGNIZE_SPEECH").putExtra("android.speech.extra.LANGUAGE_MODEL","free_form"),99)); }
  @JavascriptInterface public void cam(){ runOnUiThread(()->startActivityForResult(new Intent(MediaStore.ACTION_IMAGE_CAPTURE),98)); }
  @JavascriptInterface public void key(){ runOnUiThread(()->{ EditText e=new EditText(MainActivity.this); new AlertDialog.Builder(MainActivity.this).setTitle("Gemini API Key").setView(e).setPositiveButton("Save",(d,w)->getSharedPreferences("jarvis",0).edit().putString("key",e.getText().toString().trim()).apply()).show(); }); }
  @JavascriptInterface public int bat(){ return ((BatteryManager)getSystemService(BATTERY_SERVICE)).getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY); }
 }
 protected void onActivityResult(int q,int c,Intent d){
  super.onActivityResult(q,c,d);
  if(q==99&&c==-1&&d!=null){ ArrayList<String> l=d.getStringArrayListExtra("android.speech.extra.RESULTS"); if(l!=null&&!l.isEmpty()){ String t=l.get(0); wv.evaluateJavascript("onMic("+org.json.JSONObject.quote(t)+")",null); } }
  if(q==98&&c==-1&&d!=null&&d.getExtras()!=null){ Bitmap bm=(Bitmap)d.getExtras().get("data"); if(bm!=null){ ByteArrayOutputStream o=new ByteArrayOutputStream(); bm.compress(Bitmap.CompressFormat.JPEG,80,o); String b=Base64.encodeToString(o.toByteArray(),2); new Thread(()->{ String r=JarvisBrain.askImg(this,"What do you see?",b); runOnUiThread(()->{ tts.speak(r,0,null,"m"); wv.evaluateJavascript("onReply("+org.json.JSONObject.quote(r)+")",null); }); }).start(); } }
 }
 protected void onDestroy(){ if(tts!=null)tts.shutdown(); super.onDestroy(); }
}
 protected void onActivityResult(int q,int c,Intent d){
  super.onActivityResult(q,c,d);
  if(q==99&&c==-1&&d!=null){ ArrayList<String> l=d.getStringArrayListExtra("android.speech.extra.RESULTS"); if(l!=null&&!l.isEmpty()){ String t=l.get(0); wv.evaluateJavascript("onMic("+org.json.JSONObject.quote(t)+")",null); } }
  if(q==98&&c==-1&&d!=null&&d.getExtras()!=null){ Bitmap bm=(Bitmap)d.getExtras().get("data"); if(bm!=null){ ByteArrayOutputStream o=new ByteArrayOutputStream(); bm.compress(Bitmap.CompressFormat.JPEG,80,o); String b=Base64.encodeToString(o.toByteArray(),2); new Thread(()->{ String r=JarvisBrain.askImg(this,"What do you see?",b); runOnUiThread(()->{ tts.speak(r,0,null,"m"); wv.evaluateJavascript("onReply("+org.json.JSONObject.quote(r)+")",null); }); }).start(); } }
 }
 protected void onDestroy(){ if(tts!=null)tts.shutdown(); super.onDcat << 'EOF' >> index.html
<main><section class="panel"><div class="hd">◈ SYSTEM DIAGNOSTICS</div>
<div class="st"><div class="sn">BATTERY POWER</div><div class="sv" id="cpu">--%</div><div class="bar"><div class="bf" id="cpuBar" style="width:70%"></div></div></div>
<div class="st"><div class="sn">MEMORY STATUS</div><div class="sv" id="ram">62%</div><div class="bar"><div class="bf" id="ramBar" style="width:62%"></div></div></div>
<div class="st"><div class="sn">NETWORK CONNECTION</div><div class="sv g" id="network">CONNECTED</div></div>
<div class="st"><div class="sn">AI CORE TEMPERATURE</div><div class="sv">OPTIMAL</div></div>
<div class="hd" style="margin-top:12px">◈ ENVIRONMENT</div>
<div class="si"><span>TIME</span><span id="t2">--:--</span></div><div class="si"><span>DATE</span><span id="dt">--</span></div><div class="si"><span>PLATFORM</span><span>ANDROID 2.0</span></div><div class="si"><span>SECURITY</span><span class="g">ACTIVE</span></div></section>
<section class="ctr"><div class="cw" id="core"><div class="cr r1"></div><div class="cr r2"></div><div class="cr r3"></div><div class="cr r4"></div><div class="cc"></div><div class="wc" id="waves"></div></div>
