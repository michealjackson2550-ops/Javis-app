package com.jarvis.app;
import android.app.*;import android.content.*;import android.os.*;
import android.speech.*;import android.speech.tts.*;import java.util.*;
public class JarvisService extends Service {
 SpeechRecognizer sr; TextToSpeech tts; Handler h; boolean awake=false, run=true, busy=false;
 public IBinder onBind(Intent i) { return null; }
 public void onCreate() {
  super.onCreate(); h = new Handler(Looper.getMainLooper());
  NotificationManager nm = getSystemService(NotificationManager.class);
  nm.createNotificationChannel(new NotificationChannel("j", "Jarvis", NotificationManager.IMPORTANCE_LOW));
  startForeground(1, new Notification.Builder(this, "j").setContentTitle("J.A.R.V.I.S. Online").setContentText("Listening for \"Jarvis\"...").setSmallIcon(android.R.drawable.ic_btn_speak_now).build());
  tts = new TextToSpeech(this, s -> { if (s == 0) { tts.setLanguage(Locale.UK); try { for (Voice v : tts.getVoices()) if (v.getLocale().equals(Locale.UK) && v.getName().contains("male")) tts.setVoice(v); } catch (Exception e) {} } });
  listen();
 }
 void listen() {
  if (!run || busy) return;
  h.post(() -> {
   try {
    if (sr != null) sr.destroy();
    sr = SpeechRecognizer.createSpeechRecognizer(this);
    sr.setRecognitionListener(new RecognitionListener() {
     public void onReadyForSpeech(Bundle b){} public void onBeginningOfSpeech(){} public void onRmsChanged(float r){} public void onBufferReceived(byte[] b){} public void onEndOfSpeech(){} public void onPartialResults(Bundle b){} public void onEvent(int t,Bundle b){}
     public void onError(int e) {
      if(e==9||e==3||e==5){sendBroadcast(new Intent("J_LOG").putExtra("m","BG Mic err "+e));run=false;return;}
      h.postDelayed(() -> listen(), 1200);
     }
     public void onResults(Bundle b) {
      ArrayList<String> l = b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
      if (l != null && !l.isEmpty()) handle(l.get(0)); else h.postDelayed(() -> listen(), 600);
     }
    });
    android.media.AudioManager am = (android.media.AudioManager) getSystemService(AUDIO_SERVICE);
    am.adjustStreamVolume(5, -100, 0); h.postDelayed(() -> am.adjustStreamVolume(5, 100, 0), 400);
    sr.startListening(new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM));
   } catch (Exception e) { h.postDelayed(() -> listen(), 1200); }
  });
 }
 void handle(String tx) {
  String lo = tx.toLowerCase();
  if (awake) { awake = false; runCmd(tx); return; }
  int m = lo.indexOf("jarvis"); if (m < 0) m = lo.indexOf("jervis");
  if (m >= 0) {
   String q = tx.substring(m + 6).trim();
   if (q.length() > 2) runCmd(q);
   else { awake = true; String[] rs={"Yes sir, what's going on?","Hey sir, what are you up to?","Right here sir, how's your day going?","Yes sir, what's on your mind?","What's good sir, what do you want to do?","Listening sir, talk to me."}; say(rs[new Random().nextInt(rs.length)]); }
  } else listen();
 }
 void runCmd(String q) {
  busy = true; sendBroadcast(new Intent("J_LOG").putExtra("m", "You: " + q));
  new Thread(() -> { String r = JarvisBrain.ask(this, q); sendBroadcast(new Intent("J_LOG").putExtra("m", "Jarvis: " + r)); say(r); }).start();
 }
 void say(String t) {
  busy = true;
  tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
   public void onStart(String id){} public void onError(String id){ busy=false; listen(); }
   public void onDone(String id){ busy=false; listen(); }
  });
  tts.speak(t, TextToSpeech.QUEUE_FLUSH, null, "u1");
 }
 public void onDestroy() { run = false; if (sr != null) sr.destroy(); if (tts != null) tts.shutdown(); super.onDestroy(); }
}
