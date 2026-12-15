package com.jarvis.app;
import android.content.*;import android.database.*;import android.hardware.camera2.*;
import android.media.*;import android.net.Uri;import android.os.*;import android.provider.*;
public class PhoneControl {
 static String handle(Context c, String raw) {
  String t = raw.toLowerCase().trim();
  if (t.startsWith("call ") || t.startsWith("dial ")) {
   String g = t.replaceFirst("^(call|dial)\\s+", "").trim();
   String d = g.replaceAll("[^\\d+]", "");
   if (d.length() >= 7) { call(c, d); return "Dialing " + d + ", Sir."; }
   String[] res = findContact(c, g);
   if (res != null) { call(c, res[1]); return "Calling " + res[0] + ", Sir."; }
   return "Couldn't find " + g + " in your contacts, Sir.";
  }
  if (t.contains("flashlight on") || t.contains("torch on")) return torch(c, true);
  if (t.contains("flashlight off") || t.contains("torch off")) return torch(c, false);
  if (t.contains("battery")) {
   BatteryManager bm = (BatteryManager) c.getSystemService(Context.BATTERY_SERVICE);
   return "Battery is at " + bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) + "%, Sir.";
  }
  return extra(c, t);
 }
 static String extra(Context c, String t) {
  if (t.contains("volume")||t.contains("louder")||t.contains("mute")) {
   AudioManager am=(AudioManager)c.getSystemService(Context.AUDIO_SERVICE);
   if (t.contains("mute")) am.setStreamVolume(3,0,1);
   else if (t.contains("max")) am.setStreamVolume(3,am.getStreamMaxVolume(3),1);
   else am.adjustStreamVolume(3,t.contains("down")||t.contains("low")?-1:1,1);
   return "Volume updated, Sir.";
  }
  if (t.contains("bright")||t.contains("dim")) {
   if (t.contains("extra dim")) { act(c, Settings.ACTION_ACCESSIBILITY_SETTINGS); return "Opening accessibility, Sir."; }
   if (!Settings.System.canWrite(c)) { c.startActivity(new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS,Uri.parse("package:"+c.getPackageName())).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); return "Allow Modify System Settings, Sir."; }
   if (t.contains("auto")||t.contains("adaptive")) { Settings.System.putInt(c.getContentResolver(),"screen_brightness_mode",1); return "Adaptive brightness on, Sir."; }
   Settings.System.putInt(c.getContentResolver(),"screen_brightness_mode",0);
   Settings.System.putInt(c.getContentResolver(),"screen_brightness",t.contains("dim")||t.contains("down")?40:255);
   return "Brightness adjusted, Sir.";
  }
  String[][] s={{"wifi","android.settings.panel.action.WIFI"},{"bluetooth",Settings.ACTION_BLUETOOTH_SETTINGS},{"airplane",Settings.ACTION_AIRPLANE_MODE_SETTINGS},{"location",Settings.ACTION_LOCATION_SOURCE_SETTINGS},{"hotspot",Settings.ACTION_WIRELESS_SETTINGS},{"data","android.settings.panel.action.INTERNET_CONNECTIVITY"},{"eye care",Settings.ACTION_DISPLAY_SETTINGS},{"auto rotate",Settings.ACTION_DISPLAY_SETTINGS}};
  for (String[] p:s) if (t.contains(p[0])) { act(c,p[1]); return "Opening "+p[0]+", Sir."; }
  String[][] a={{"youtube","https://youtube.com"},{"tiktok","https://tiktok.com"},{"instagram","https://instagram.com"},{"whatsapp","https://wa.me/"}};
  for (String[] p:a) if (t.contains("open "+p[0])) { c.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(p[1])).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); return "Opening "+p[0]+", Sir."; }
  return null;
 }
 static void act(Context c, String a) { c.startActivity(new Intent(a).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); }
 static String torch(Context c, boolean on) {
  try { CameraManager cm=(CameraManager)c.getSystemService(Context.CAMERA_SERVICE); cm.setTorchMode(cm.getCameraIdList()[0],on); return "Flashlight "+(on?"on":"off")+", Sir."; }
  catch (Exception e) { return "Flashlight error: "+e.getMessage(); }
 }
 static void call(Context c, String num) { c.startActivity(new Intent(Intent.ACTION_CALL,Uri.parse("tel:"+num)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); }
 static String[] findContact(Context c, String q) {
  try (Cursor cur=c.getContentResolver().query(ContactsContract.CommonDataKinds.Phone.CONTENT_URI,null,null,null,null)) {
   while (cur!=null&&cur.moveToNext()) {
    String n=cur.getString(cur.getColumnIndexOrThrow("display_name")), num=cur.getString(cur.getColumnIndexOrThrow("data1"));
    if (n!=null&&n.toLowerCase().contains(q)) return new String[]{n,num.replace(" ","")};
   }
  } catch (Exception e) {}
  return null;
 }
}
