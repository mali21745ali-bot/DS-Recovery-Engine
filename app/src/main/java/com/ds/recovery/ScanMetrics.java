package com.ds.recovery;
import java.util.Locale;
public final class ScanMetrics {
 private final long length,start=System.nanoTime(); private long last=0;
 public ScanMetrics(long length){this.length=length;}
 public boolean ready(){long now=System.nanoTime();if(last!=0&&now-last<250_000_000L)return false;last=now;return true;}
 public String describe(long bytes,int count){double seconds=Math.max(.001,(System.nanoTime()-start)/1e9), speed=bytes/seconds;String s=String.format(Locale.ROOT,"Bytes scanned: %d | %.2f MiB/s | Candidates: %d",bytes,speed/1048576,count);if(length>0&&bytes<=length){s+=String.format(Locale.ROOT," | %.1f%%",100.0*bytes/length);if(speed>0)s+=String.format(Locale.ROOT," | ETA %.0f s",(length-bytes)/speed);}return s;}
}
