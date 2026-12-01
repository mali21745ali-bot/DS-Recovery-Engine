package com.ds.recovery;
import java.io.*;
import java.util.function.BooleanSupplier;
public final class NativeScanner {
 static { System.loadLibrary("dsrecovery"); }
 static native long[] find(byte[] input,int length);
 public interface Progress { void update(long bytes,long hits); }
 // Index only: signatures are not proof of deleted or intact files.
 public static long scan(InputStream source, BooleanSupplier stop, Progress progress) throws IOException {
  byte[] b=new byte[1024*1024+15]; int carry=0; long bytes=0,hits=0;
  try(InputStream in=source){while(!stop.getAsBoolean()){
   int n=in.read(b,carry,b.length-carry); if(n<0)break; if(n==0)continue;
   int size=carry+n; long[] found=find(b,size); if(found==null)throw new IOException("Native index failed");
   for(int i=0;i<found.length;i+=2){int offset=(int)found[i]; int type=(int)found[i+1]; int len=type==1?3:type==2?8:type==3?5:type==4?6:type==5?4:16;
    if(offset+len>carry)hits++;}
   bytes+=n; carry=Math.min(15,size); System.arraycopy(b,size-carry,b,0,carry); progress.update(bytes,hits);
  }}return hits;
 }
}
