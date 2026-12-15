package com.jarvis.app;
import android.app.*;import android.content.*;import android.os.*;import android.speech.*;
import android.speech.tts.*;import android.webkit.*;import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;import java.util.*;
public class MainActivity extends AppCompatActivity {
 WebView wv; TextToSpeech tts; SpeechRecognizer sr; boolean bg=true;
 BroadcastReceiver rx=new BroadcastReceiver(){ public void onReceive(Context c,Intent i){ wv.evaluateJavascript("done("+org.json.JSONObject.quote(i.getStringExtra("m"))+")",null); } };
 protected void onCreate(Bundle b) {
  super.onCreate(b);
  requestPermissions(new String[]{"android.permission.RECORD_AUDIO","android.permission.READ_CONTACTS","android.permission.CALL_PHONE","android.permission.CAMERA","android.permission.POST_NOTIFICATIONS"}, 1);
  tts = new TextToSpeech(this, s -> { if (s == 0) { tts.setLanguage(Locale.UK); tts.setPitch(0.85f); } });
  startForegroundService(new Intent(this, JarvisService.class));
  if (Build.VERSION.SDK_INT>=33) registerReceiver(rx,new IntentFilter("J_LOG"),4); else registerReceiver(rx,new IntentFilter("J_LOG"));
  wv = new WebView(this); wv.getSettings().setJavaScriptEnabled(true);
  wv.addJavascriptInterface(new Object() {
   @JavascriptInterface public void mic(){ runOnUiThread(()->startMic()); }
   @JavascriptInterface public void togBg(){ runOnUiThread(()->{ bg=!bg; Intent i=new Intent(MainActivity.this,JarvisService.class); if(bg)startForegroundService(i); else stopService(i); wv.evaluateJavascript("setBg("+bg+")",null); }); }
   @JavascriptInterface public void el(){ runOnUiThread(()->{ EditText e=new EditText(MainActivity.this); new AlertDialog.Builder(MainActivity.this).setTitle("ElevenLabs Key").setView(e).setPositiveButton("Save",(d,w)->getSharedPreferences("jarvis",0).edit().putString("el",e.getText().toString().trim()).apply()).show(); }); }
   @JavascriptInterface public void key(){ runOnUiThread(()->{ EditText e=new EditText(MainActivity.this); new AlertDialog.Builder(MainActivity.this).setTitle("OpenRouter Key").setView(e).setPositiveButton("Save",(d,w)->getSharedPreferences("jarvis",0).edit().putString("oai",e.getText().toString().trim()).apply()).show(); }); }
  }, "J");
  wv.loadUrl("file:///android_asset/index.html"); setContentView(wv);
 }
 void startMic(){
  try{
   if(sr!=null)sr.destroy();
   sr=SpeechRecognizer.createSpeechRecognizer(this);
   sr.setRecognitionListener(new RecognitionListener(){
    public void onReadyForSpeech(Bundle b){} public void onBeginningOfSpeech(){} public void onRmsChanged(float r){} public void onBufferReceived(byte[] b){} public void onEndOfSpeech(){} public void onPartialResults(Bundle b){} public void onEvent(int t,Bundle b){}
    public void onError(int e){ wv.evaluateJavascript("done('Tap JARVIS to speak')",null); }
    public void onResults(Bundle b){
     ArrayList<String> l=b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
     if(l!=null&&!l.isEmpty()){ String t=l.get(0); new Thread(()->{ String r=JarvisBrain.ask(MainActivity.this,t); runOnUiThread(()->{ JarvisBrain.speak(MainActivity.this,tts,r); wv.evaluateJavascript("done("+org.json.JSONObject.quote(r)+")",null); }); }).start(); }
     else wv.evaluateJavascript("done('')",null);
    }
   });
   sr.startListening(new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM));
  }catch(Exception e){wv.evaluateJavascript("done('Mic err')",null);}
 }
 protected void onDestroy(){unregisterReceiver(rx);if(sr!=null)sr.destroy();if(tts!=null)tts.shutdown();super.onDestroy();}
}
