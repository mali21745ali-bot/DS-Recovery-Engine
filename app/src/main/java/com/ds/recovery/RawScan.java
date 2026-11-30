package com.ds.recovery;
import java.io.*;
import java.util.function.BooleanSupplier;
public final class RawScan {
 public static final String DEVICE="/dev/block/by-name/userdata";
 static String command(String device){if(!DEVICE.equals(device)&&!"/dev/block/bootdevice/by-name/userdata".equals(device))throw new IllegalArgumentException("Unsupported partition");return "exec cat "+device;}
 public static int scan(String device,File output,BooleanSupplier stop,Carver.Listener listener)throws IOException,InterruptedException{
  Process p=new ProcessBuilder("su","-c",command(device)).start();
  return consume(p,output,stop,listener);
 }
 static int consume(Process p,File output,BooleanSupplier stop,Carver.Listener listener)throws IOException,InterruptedException{
  Thread drain=new Thread(()->{try(InputStream err=p.getErrorStream()){byte[] b=new byte[4096];while(err.read(b)!=-1){}}catch(IOException ignored){}});drain.setDaemon(true);drain.start();
  Thread watcher=new Thread(()->{try{while(p.isAlive()){if(stop.getAsBoolean()){p.destroyForcibly();return;}Thread.sleep(100);}}catch(InterruptedException ignored){}});watcher.setDaemon(true);watcher.start();
  try{int count;try{count=Carver.scan(p.getInputStream(),output,stop,listener);}catch(IOException e){if(stop.getAsBoolean())return 0;throw e;}if(!stop.getAsBoolean()&&p.waitFor()!=0)throw new IOException("RAW read failed: root denied, partition unavailable or read error");return count;}finally{p.destroyForcibly();watcher.interrupt();}
 }
}
