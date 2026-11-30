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
  byte[] ring=new byte[16], buf=new byte[1024*1024], h=new byte[12], h8=new byte[8]; int pos=0, found=0; long total=0, size=0, expected=0; int audioFrames=0; long audioBoundary=0; String ext=null; byte[] end=null; File tmp=null; OutputStream dest=null;
  try(InputStream in=source){
   int n; while(!stop.getAsBoolean()&&(n=in.read(buf))!=-1){for(int i=0;i<n;i++){
    if((i&4095)==0&&stop.getAsBoolean()){listener.progress(total,found);return found;}
    byte v=buf[i]; ring[pos%ring.length]=v; pos++; if(pos>1000000000)pos=16+pos%16; total++;
    if(dest==null){byte[] head=null; if(ends(ring,pos,JPG)){head=JPG;end=JEND;ext="jpg";}else if(ends(ring,pos,PNG)){head=PNG;end=PEND;ext="png";}else if(ends(ring,pos,PDF)){head=PDF;end=DEND;ext="pdf";}
     else if(pos>=12 && v==69 || pos>=12 && v==32){for(int k=0;k<12;k++)h[k]=ring[(pos-12+k)%ring.length];long length=8L+(h[4]&255L)+((h[5]&255L)<<8)+((h[6]&255L)<<16)+((h[7]&255L)<<24);if(h[0]==82&&h[1]==73&&h[2]==70&&h[3]==70&&length>=44&&length<=1024L*1024*1024){String kind=new String(h,8,4,java.nio.charset.StandardCharsets.US_ASCII);if(kind.equals("WAVE")||kind.equals("AVI ")){head=h;end=null;ext=kind.equals("WAVE")?"wav":"avi";expected=length;}}}
     if(head==null && pos>=8 && v==112){
       for(int k=0;k<8;k++)h8[k]=ring[(pos-8+k)%ring.length];
      long length=0;for(int k=0;k<4;k++)length=(length<<8)|(h8[k]&255L);
      if(h8[4]==102&&h8[5]==116&&h8[6]==121&&h8[7]==112&&length>=16&&length<=4096&&length%4==0){head=h8;ext="mp4";end=null;expected=length;}
     }
     if(head==null&&pos>=7&&(ring[(pos-7)%16]&255)==255){int a=ring[(pos-7)%16]&255,b=ring[(pos-6)%16]&255,c=ring[(pos-5)%16]&255,d=ring[(pos-4)%16]&255,e=ring[(pos-3)%16]&255,f=ring[(pos-2)%16]&255,g=ring[(pos-1)%16]&255;int len=Validation.audioFrame(a,b,c,d,e,f,g,"aac");String kind="aac";if(len<0){len=Validation.audioFrame(a,b,c,d,e,f,g,"mp3");kind="mp3";}if(len>=7){head=new byte[7];for(int k=0;k<7;k++)head[k]=ring[(pos-7+k)%16];ext=kind;end=null;expected=len;audioFrames=0;audioBoundary=0;}}
     if(head!=null){if(end!=null)expected=0;tmp=File.createTempFile("candidate-",".part",out);dest=new BufferedOutputStream(new FileOutputStream(tmp), 256*1024);dest.write(head);size=head.length;}
    }else{dest.write(v);size++;if(expected>0?size==expected:ends(ring,pos,end)){if(ext.equals("aac")||ext.equals("mp3")){if(audioBoundary==0||size!=audioBoundary+7){audioFrames++;audioBoundary=size;expected=size+7;continue;}int len=Validation.audioFrame(ring[(pos-7)%16]&255,ring[(pos-6)%16]&255,ring[(pos-5)%16]&255,ring[(pos-4)%16]&255,ring[(pos-3)%16]&255,ring[(pos-2)%16]&255,ring[(pos-1)%16]&255,ext);if(len>=7&&audioBoundary+len<=1024L*1024*1024){expected=audioBoundary+len;continue;}dest.close();dest=null;try(RandomAccessFile r=new RandomAccessFile(tmp,"rw")){r.setLength(audioBoundary);}if(audioFrames>=3){File target=new File(out,"carved-"+UUID.randomUUID()+"."+ext);if(!tmp.renameTo(target))throw new IOException("Cannot finalize audio");found++;}else tmp.delete();tmp=null;continue;}
     if(ext.equals("mp4")){dest.flush();long next=Validation.nextBox(tmp);if(next==0){expected=size+8;continue;}if(next>size&&next<=1024L*1024*1024){expected=next;continue;}}
     dest.close();dest=null;if((ext.equals("jpg")&&!Validation.jpeg(tmp))||(ext.equals("pdf")&&!Validation.pdf(tmp))||(ext.equals("png")&&!Validation.png(tmp))||(ext.equals("mp4")?!Validation.mp4(tmp):expected>0&&!Validation.riff(tmp,ext))){tmp.delete();tmp=null;continue;}if(ext.equals("mp4")&&Validation.quickTime(tmp))ext="mov";File target=new File(out,"carved-"+(total-size)+"-"+UUID.randomUUID()+"."+ext);if(!tmp.renameTo(target))throw new IOException("Cannot finalize candidate");tmp=null;found++;}else if(size>(expected>0?expected:64L*1024*1024)){dest.close();dest=null;tmp.delete();tmp=null;}}
   }listener.progress(total,found);}
  if(!stop.getAsBoolean()&&dest!=null&&("aac".equals(ext)||"mp3".equals(ext))&&audioFrames>=3){dest.close();dest=null;try(RandomAccessFile r=new RandomAccessFile(tmp,"rw")){r.setLength(audioBoundary);}if(!tmp.renameTo(new File(out,"carved-"+UUID.randomUUID()+"."+ext)))throw new IOException("Cannot finalize audio");tmp=null;found++;listener.progress(total,found);}
  }finally{if(dest!=null)dest.close();if(tmp!=null)tmp.delete();}return found;
 }
}
