package com.jarvis.app;
import android.content.*;import org.json.*;import java.io.*;import java.net.*;import java.util.*;
public class JarvisBrain {
 static final List<String> H = new ArrayList<>();
 static String ask(Context c, String txt) { return askImg(c, txt, null); }
 static String askImg(Context c, String txt, String b64) {
  if (b64 == null) { String act = PhoneControl.handle(c, txt); if (act != null) return act; }
  String k = c.getSharedPreferences("jarvis", 0).getString("key", "");
  if (k.isEmpty()) return "Please tap KEY and paste your Gemini key, Sir.";
  try {
   String sys = "You are Jarvis, a chill human-sounding friend. Always call the user Sir, never call them Hussein. Reply in 1-2 short sentences. User profile: Born 22nd Feb 2009, Ejisu, Ashanti Region, Ghana, dark complexion. CRITICAL: If user asks to control phone (call, dial, flashlight, bright, dim, volume, battery, wifi, bluetooth, airplane, hotspot, location, data, eye care, extra dim, open youtube/tiktok/instagram/whatsapp), output ONLY CMD:<short command>.";
   JSONArray ps = new JSONArray().put(new JSONObject().put("text", String.join("\n", H) + "\nUser: " + txt));
   if (b64 != null) ps.put(new JSONObject().put("inline_data", new JSONObject().put("mime_type", "image/jpeg").put("data", b64)));
   JSONObject body = new JSONObject().put("system_instruction", new JSONObject().put("parts", new JSONArray().put(new JSONObject().put("text", sys)))).put("contents", new JSONArray().put(new JSONObject().put("parts", ps))).put("generationConfig", new JSONObject().put("temperature", 1.0));
   HttpURLConnection u = (HttpURLConnection) new URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent?key=" + k).openConnection();
   u.setRequestMethod("POST"); u.setRequestProperty("Content-Type", "application/json"); u.setDoOutput(true);
   try (OutputStream o = u.getOutputStream()) { o.write(body.toString().getBytes("UTF-8")); }
   String res = new Scanner(u.getInputStream(), "UTF-8").useDelimiter("\\A").next();
   String r = new JSONObject(res).getJSONArray("candidates").getJSONObject(0).getJSONObject("content").getJSONArray("parts").getJSONObject(0).getString("text").trim();
   if (r.toUpperCase().startsWith("CMD")) { String a = PhoneControl.handle(c, r.replaceFirst("(?i)^cmd[:_\\s]+", "")); if (a != null) return a; }
   H.add("User: " + txt); H.add("Jarvis: " + r); if (H.size() > 8) { H.remove(0); H.remove(0); }
   return r;
  } catch (Exception e) { return "Error: " + e.getMessage(); }
 }
}
