package com.ds.recovery;
import java.io.*;
import java.util.zip.*;
public final class ExtraFormats {
 static long le(RandomAccessFile r)throws IOException{return Integer.toUnsignedLong(Integer.reverseBytes(r.readInt()));}
 static String validate(File f,String ext)throws IOException{
 try(RandomAccessFile r=new RandomAccessFile(f,"r")){
 long n=r.length();
 switch(ext){
 case "bmp": if(r.readUnsignedShort()!=0x424d||le(r)!=n)return null;r.skipBytes(4);long offset=le(r),dib=le(r);return dib>=40&&offset>=14+dib&&offset<n?ext:null;
 case "webp": if(r.readInt()!=0x52494646||le(r)+8!=n||r.readInt()!=0x57454250)return null;boolean image=false;while(r.getFilePointer()<n){int t=r.readInt();long s=le(r),end=r.getFilePointer()+s+(s&1);if(end>n)return null;if((t==0x56503820||t==0x5650384c||t==0x414e4d46)&&s>0)image=true;r.seek(end);}return image?ext:null;
 case "sqlite": r.seek(16);int page=r.readUnsignedShort();if(page==1)page=65536;r.seek(28);long pages=Integer.toUnsignedLong(r.readInt());return page>=512&&page<=65536&&(page&(page-1))==0&&pages>0&&pages*page==n?"sqlite":null;
 case "zip": return zip(f);
 default:return null;
 }
 }catch(EOFException|ZipException e){return null;}
 }
 static String zip(File f)throws IOException{
 try(ZipFile z=new ZipFile(f)){boolean word=false,excel=false,ppt=false,types=false;long total=0;int count=0;byte[] b=new byte[8192];java.util.Enumeration<? extends ZipEntry> entries=z.entries();while(entries.hasMoreElements()){ZipEntry e=entries.nextElement();if(++count>10000)return null;String name=e.getName();word|=name.equals("word/document.xml");excel|=name.equals("xl/workbook.xml");ppt|=name.equals("ppt/presentation.xml");types|=name.equals("[Content_Types].xml");CRC32 crc=new CRC32();long size=0;try(InputStream in=z.getInputStream(e)){int k;while((k=in.read(b))!=-1){size+=k;total+=k;if(total>512L*1024*1024)return null;crc.update(b,0,k);}}if(size!=e.getSize()||crc.getValue()!=e.getCrc())return null;}if(count==0)return null;return types?(word?"docx":excel?"xlsx":ppt?"pptx":"zip"):"zip";}
 }
}
