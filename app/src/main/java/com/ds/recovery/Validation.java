package com.ds.recovery;
import java.io.*;
import java.util.zip.CRC32;
public final class Validation {
 private static final int[] MP3_RATES={44100,48000,32000}, MP3_KB={0,32,40,48,56,64,80,96,112,128,160,192,224,256,320};
 // Structural JPEG check: parse marker lengths, require a frame and scan.
 public static boolean jpeg(File f)throws IOException {
  try(RandomAccessFile r=new RandomAccessFile(f,"r")){
   if(r.readUnsignedShort()!=0xffd8)return false;
   boolean frame=false,scan=false,entropy=false;
   while(r.getFilePointer()<r.length()){
    int a=r.readUnsignedByte(); if(a!=255){if(entropy)continue;return false;}
    int m;do{m=r.readUnsignedByte();}while(m==255);
    if(entropy&&(m==0||(m>=208&&m<=215)))continue;
    if(m==217)return frame&&scan&&r.getFilePointer()==r.length();
    if(m==0||m==216||(m>=208&&m<=215))return false;
    entropy=false;if(m==1)continue;
    int n=r.readUnsignedShort();long start=r.getFilePointer();
    if(n<2||n-2>r.length()-start)return false;
    if(m>=192&&m<=207&&m!=196&&m!=200&&m!=204){
     if(n<11)return false;r.readUnsignedByte();int h=r.readUnsignedShort(),w=r.readUnsignedShort(),c=r.readUnsignedByte();
     if(w==0||h==0||c==0||n!=8+3*c)return false;frame=true;
    }
    if(m==218){if(!frame||n<8)return false;int c=r.readUnsignedByte();if(c==0||n!=6+2*c)return false;scan=true;entropy=true;}
    r.seek(start+n-2);
   }return false;
  }catch(EOFException e){return false;}
 }
 // Conservative PDF candidate check, not a full PDF parser.
 public static boolean pdf(File f)throws IOException {
  try(RandomAccessFile r=new RandomAccessFile(f,"r")){
   if(r.length()<24)return false;String header=r.readLine();
   if(header==null||!header.matches("%PDF-[12]\\.[0-9]"))return false;
   int n=(int)Math.min(r.length(),4096);byte[] tail=new byte[n];r.seek(r.length()-n);r.readFully(tail);
   String t=new String(tail,java.nio.charset.StandardCharsets.ISO_8859_1);
   java.util.regex.Matcher m=java.util.regex.Pattern.compile("startxref\\s+([0-9]+)\\s+%%EOF$").matcher(t);
   if(!m.find())return false;long off;try{off=Long.parseLong(m.group(1));}catch(NumberFormatException e){return false;}
   if(off<0||off>=r.length()-5)return false;r.seek(off);byte[] b=new byte[(int)Math.min(128,r.length()-off)];r.readFully(b);
   String x=new String(b,java.nio.charset.StandardCharsets.ISO_8859_1);return x.startsWith("xref")||x.matches("(?s)[0-9]+\\s+[0-9]+\\s+obj\\b.*");
  }
 }
 public static boolean quickTime(File f)throws IOException {try(RandomAccessFile r=new RandomAccessFile(f,"r")){return r.length()>=12&&r.readInt()>=16&&r.readInt()==0x66747970&&r.readInt()==0x71742020;}}
 // MPEG-1 Layer III and AAC ADTS only; reject reserved/free-format headers.
 public static int audioFrame(int a,int b,int c,int d,int e,int f,int g,String kind){
  if(a!=255)return -1;
  if(kind.equals("aac")){if((b&0xf6)!=0xf0||((c>>2)&15)>12)return -1;int n=((d&3)<<11)|(e<<3)|(f>>5);return n>9?n:-1;}
  if((b&0xfe)!=0xfa)return -1;int rate=(c>>2)&3,br=c>>4;if(rate==3||br==0||br==15)return -1;
  return 144000*MP3_KB[br]/MP3_RATES[rate]+((c>>1)&1);
 }

 // Return next boundary, 0 when another header is needed, -1 when complete/invalid.
 public static long nextBox(File f)throws IOException {
  try(RandomAccessFile r=new RandomAccessFile(f,"r")){
   long pos=0;boolean moov=false,mdat=false;while(pos<r.length()){
    if(r.length()-pos<8)return pos+8;r.seek(pos);long n=Integer.toUnsignedLong(r.readInt());int t=r.readInt();
    if(n<8||n>1024L*1024*1024||pos+n>1024L*1024*1024)return -1;
    if(pos==0&&(t!=0x66747970||n<16))return -1;
    if(pos+n>r.length())return pos+n;
    if(t==0x6d6f6f76&&n>8)moov=true;if(t==0x6d646174&&n>8)mdat=true;pos+=n;
   }return moov&&mdat?-1:0;
  }
 }
 public static boolean mp4(File f)throws IOException {
  try(RandomAccessFile r=new RandomAccessFile(f,"r")){
   long pos=0;boolean moov=false,mdat=false;while(pos<r.length()){
    if(r.length()-pos<8)return false;r.seek(pos);long n=Integer.toUnsignedLong(r.readInt());int t=r.readInt();
    if(n<8||n>r.length()-pos)return false;if(pos==0&&(t!=0x66747970||n<16))return false;
    if(t==0x6d6f6f76&&n>8)moov=true;if(t==0x6d646174&&n>8)mdat=true;pos+=n;
   }return moov&&mdat;
  }
 }
 public static boolean riff(File f,String ext)throws IOException {
  try(RandomAccessFile r=new RandomAccessFile(f,"r")){
   if(r.readInt()!=0x52494646||8L+Integer.toUnsignedLong(Integer.reverseBytes(r.readInt()))!=r.length())return false;
   if(r.readInt()!=(ext.equals("wav")?0x57415645:0x41564920))return false;
   boolean format=false,data=false;
   while(r.getFilePointer()<r.length()){
    if(r.length()-r.getFilePointer()<8)return false;
    int type=r.readInt();long n=Integer.toUnsignedLong(Integer.reverseBytes(r.readInt()));long start=r.getFilePointer(),end=start+n+(n&1);
    if(end>r.length())return false;
    if(ext.equals("wav")){if(type==0x666d7420&&n>=16)format=true;if(type==0x64617461&&n>0)data=true;}
    else if(type==0x4c495354&&n>=4){int kind=r.readInt();if(kind==0x6864726c)format=true;if(kind==0x6d6f7669&&n>4)data=true;}
    r.seek(end);
   }return format&&data;
  }catch(EOFException e){return false;}
 }
 public static boolean png(File f) throws IOException {
  try(DataInputStream in=new DataInputStream(new BufferedInputStream(new FileInputStream(f)))){
   if(in.readLong()!=0x89504e470d0a1a0aL)return false;
   boolean first=true,idat=false; byte[] b=new byte[8192];
   while(true){long len=Integer.toUnsignedLong(in.readInt()); if(len>f.length())return false; int type=in.readInt(); if(first&&(type!=0x49484452||len!=13))return false; first=false;
    CRC32 crc=new CRC32(); for(int shift=24;shift>=0;shift-=8)crc.update(type>>>shift&255);
    long left=len; while(left>0){int n=(int)Math.min(left,b.length);in.readFully(b,0,n);crc.update(b,0,n);left-=n;}
    if(crc.getValue()!=Integer.toUnsignedLong(in.readInt()))return false;
    if(type==0x49444154)idat=true; if(type==0x49454e44)return len==0&&idat&&in.read()==-1;
   }
  }catch(EOFException e){return false;}
 }
}
