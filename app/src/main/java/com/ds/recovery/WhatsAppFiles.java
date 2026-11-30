package com.ds.recovery;
import java.util.Locale;
public final class WhatsAppFiles {
 public static String category(String name) {
  String n=name==null?"":name.toLowerCase(Locale.ROOT);
  if(n.matches("msgstore.*\\.db(?:\\.crypt[0-9]+)?")||n.matches("wa\\.db(?:\\.crypt[0-9]+)?"))return "Chat backup";
  if(n.endsWith(".opus")||n.endsWith(".ogg"))return "Voice/audio";
  if(n.matches(".*\\.(mp3|aac|m4a|wav|amr)"))return "Voice/audio";
  if(n.matches(".*\\.(jpg|jpeg|png|heic|gif)"))return "Photo";
  if(n.endsWith(".webp"))return "Image/sticker";
  if(n.matches(".*\\.(mp4|mov|3gp|avi|mkv)"))return "Video";
  if(n.matches(".*\\.(pdf|docx?|xlsx?|pptx?|txt|zip|rar)"))return "Document";
  return null;
 }
}
