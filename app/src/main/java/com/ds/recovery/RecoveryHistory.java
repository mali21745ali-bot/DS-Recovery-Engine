package com.ds.recovery;
import android.content.Context;import android.content.SharedPreferences;import org.json.*;import java.util.*;
final class RecoveryHistory {
 static synchronized void add(Context c,String type,String summary){SharedPreferences p=c.getSharedPreferences("recovery_history",0);JSONArray old=read(c), next=new JSONArray();try{JSONObject item=new JSONObject();item.put("time",System.currentTimeMillis());item.put("type",type);item.put("summary",summary);next.put(item);for(int i=0;i<Math.min(199,old.length());i++)next.put(old.get(i));p.edit().putString("events",next.toString()).commit();}catch(JSONException e){throw new IllegalStateException(e);}}
 static JSONArray read(Context c){try{return new JSONArray(c.getSharedPreferences("recovery_history",0).getString("events","[]"));}catch(JSONException e){return new JSONArray();}}
}
