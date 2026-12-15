package com.jarvis.app;
import android.app.*;import android.content.*;import android.os.*;import android.speech.tts.*;
import android.webkit.*;import android.widget.*;import androidx.appcompat.app.AppCompatActivity;import java.util.*;
public class MainActivity extends AppCompatActivity {
 WebView wv; TextToSpeech tts;
 protected void onCreate(Bundle b) {
  super.onCreate(b);
  requestPermissions(new String[]{"android.permission.RECORD_AUDIO","android.permission.READ_CONTACTS","android.permission.CALL_PHONE","android.permission.CAMERA"}, 1);
  tts = new TextToSpeech(this, s -> { if (s == 0) tts.setLanguage(Locale.UK); });
  wv = new WebView(this); wv.getSettings().setJavaScriptEnabled(true);
  wv.addJavascriptInterface(new Object() {
   @JavascriptInterface public void mic(){ runOnUiThread(()->startActivityForResult(new Intent("android.speech.action.RECOGNIZE_SPEECH").putExtra("android.speech.extra.LANGUAGE_MODEL","free_form"),99)); }
   @JavascriptInterface public void key(){ runOnUiThread(()->{ EditText e=new EditText(MainActivity.this); new AlertDialog.Builder(MainActivity.this).setTitle("OpenAI API Key").setView(e).setPositiveButton("Save",(d,w)->getSharedPreferences("jarvis",0).edit().putString("oai",e.getText().toString().trim()).apply()).show(); }); }
  }, "J");
  wv.loadUrl("file:///android_asset/index.html"); setContentView(wv);
 }
 protected void onActivityResult(int q,int c,Intent d){
  super.onActivityResult(q,c,d);
  if(q==99&&c==-1&&d!=null){ ArrayList<String> l=d.getStringArrayListExtra("android.speech.extra.RESULTS"); if(l!=null&&!l.isEmpty()){ String t=l.get(0); new Thread(()->{ String r=JarvisBrain.ask(this,t); runOnUiThread(()->{ tts.speak(r,0,null,"m"); wv.evaluateJavascript("done("+org.json.JSONObject.quote(r)+")",null); }); }).start(); } else wv.evaluateJavascript("done('')",null); }
 }
 protected void onDestroy(){ if(tts!=null)tts.shutdown(); super.onDestroy(); }
}
