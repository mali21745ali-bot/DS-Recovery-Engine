package com.ds.recovery;
import java.io.*;
import java.util.*;
import java.util.function.BooleanSupplier;
public final class Carver {
 public interface Listener { void progress(long bytes,int found); }
 private static final byte[] JPG={(byte)255,(byte)216,(byte)255}, PNG={(byte)137,80,78,71,13,10,26,10}, PDF={37,80,68,70,45};
 private static final byte[] JEND={(byte)255,(byte)217}, PEND={0,0,0,0,73,69,78,68,(byte)174,66,96,(byte)130}, DEND={37,37,69,79,70};
 private static boolean ends(byte[] a,int n,byte[] b){if(n<b.length)return false;for(int i=0;i<b.length;i++)if(a[(n-b.length+i)%a.length]!=b[i])return false;return true;}
 public static int scan(InputStream source,File out,BooleanSupplier stop,Listener listener)throws IOException{
  if(!out.isDirectory()&&!out.mkdirs())throw new IOException("Cannot create output");
  byte[] ring=new byte[16], buf=new byte[65536]; int pos=0, found=0; long total=0, size=0; String ext=null; byte[] end=null; File tmp=null; OutputStream dest=null;
  try(InputStream in=new BufferedInputStream(source)){
   int n; while(!stop.getAsBoolean()&&(n=in.read(buf))!=-1){for(int i=0;i<n;i++){
    if((i&4095)==0&&stop.getAsBoolean())return found;
    byte v=buf[i]; ring[pos%ring.length]=v; pos++; if(pos>1000000000)pos=16+pos%16; total++;
    if(dest==null){byte[] head=null; if(ends(ring,pos,JPG)){head=JPG;end=JEND;ext="jpg";}else if(ends(ring,pos,PNG)){head=PNG;end=PEND;ext="png";}else if(ends(ring,pos,PDF)){head=PDF;end=DEND;ext="pdf";}
     if(head!=null){tmp=File.createTempFile("candidate-",".part",out);dest=new BufferedOutputStream(new FileOutputStream(tmp));dest.write(head);size=head.length;}
    }else{dest.write(v);size++;if(ends(ring,pos,end)){dest.close();dest=null;File target=new File(out,"carved-"+(total-size)+"-"+UUID.randomUUID()+"."+ext);if(!tmp.renameTo(target))throw new IOException("Cannot finalize candidate");tmp=null;found++;}else if(size>64L*1024*1024){dest.close();dest=null;tmp.delete();tmp=null;}}
   }listener.progress(total,found);}
  }finally{if(dest!=null)dest.close();if(tmp!=null)tmp.delete();}return found;
 }
}
