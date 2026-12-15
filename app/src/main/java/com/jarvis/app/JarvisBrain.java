package com.jarvis.app;
import android.content.*;import org.json.*;import java.io.*;import java.net.*;import java.util.*;
public class JarvisBrain {
 static final List<JSONObject> H = new ArrayList<>();
 static String ask(Context c, String txt) {
  String act = PhoneControl.handle(c, txt); if (act != null) return act;
  String k = c.getSharedPreferences("jarvis", 0).getString("oai", "");
  if (k.isEmpty()) return "Tap KEY and paste your OpenAI key, Sir.";
  try {
   String sys = "You are Jarvis, built and created by the user (your creator). Speak naturally like a real human, warm and varied. Call the user Sir only occasionally when it feels natural—never repeat Sir in every reply. Talk freely, naturally, and in full detail like a real human—never cap your replies. User: born 22 Feb 2009, Ejisu, Ashanti Region, Ghana, dark complexion. If asked to control phone (call, dial, flashlight, bright, dim, volume, battery, wifi, bluetooth, airplane, hotspot, location, data, eye care, extra dim, open youtube/tiktok/instagram/whatsapp), reply ONLY CMD:<short command>.";
   JSONArray ms = new JSONArray().put(new JSONObject().put("role","system").put("content",sys));
   for (JSONObject m : H) ms.put(m);
   ms.put(new JSONObject().put("role","user").put("content",txt));
   JSONObject body = new JSONObject().put("model","openrouter/free").put("messages",ms);
   HttpURLConnection u = (HttpURLConnection) new URL("https://openrouter.ai/api/v1/chat/completions").openConnection();
   u.setRequestMethod("POST"); u.setRequestProperty("Content-Type","application/json"); u.setRequestProperty("Authorization","Bearer "+k); u.setDoOutput(true);
   try (OutputStream o = u.getOutputStream()) { o.write(body.toString().getBytes("UTF-8")); }
   InputStream is = u.getResponseCode()<400?u.getInputStream():u.getErrorStream(); String res = new Scanner(is,"UTF-8").useDelimiter("\\A").next(); if(u.getResponseCode()>=400) return "OpenAI "+u.getResponseCode()+": "+new JSONObject(res).getJSONObject("error").getString("message");
   String r = new JSONObject(res).getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content").trim();
   if (r.toUpperCase().startsWith("CMD")) { String a = PhoneControl.handle(c, r.replaceFirst("(?i)^cmd[:_\\s]+","")); if (a != null) return a; }
   H.add(new JSONObject().put("role","user").put("content",txt)); H.add(new JSONObject().put("role","assistant").put("content",r));
   if (H.size() > 8) { H.remove(0); H.remove(0); }
   return r;
  } catch (Exception e) { return "Error: " + e.getMessage(); }
 }
}
