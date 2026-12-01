package com.ds.recovery;
import java.io.*;
import java.util.function.BooleanSupplier;
/** Structural WAL inspection only; does not authenticate frames or reconstruct messages. */
public final class WalAnalysis {
 public static int scan(InputStream source, Writer out, BooleanSupplier stop) throws IOException {
  DataInputStream in=new DataInputStream(new BufferedInputStream(source));
  int magic=in.readInt(),version=in.readInt(),size=in.readInt();
  if((magic!=0x377f0682&&magic!=0x377f0683)||version!=3007000||size<512||size>65536||(size&(size-1))!=0)throw new IOException("Invalid SQLite WAL header");
  in.readInt(); int salt1=in.readInt(),salt2=in.readInt();in.readLong();
  out.write("Structural WAL candidates only; checksums not verified; not deleted messages\nframe\tpage\tcommitSize\n");
  byte[] page=new byte[size];int count=0;
  while(!stop.getAsBoolean()&&count<100000){int first=in.read();if(first<0)break;int p=(first<<24)|(in.readUnsignedByte()<<16)|(in.readUnsignedByte()<<8)|in.readUnsignedByte();int commit=in.readInt(),s1=in.readInt(),s2=in.readInt();in.readLong();if(p<=0||commit<0||s1!=salt1||s2!=salt2)break;in.readFully(page);count++;out.write(count+"\t"+p+"\t"+commit+"\n");}
  return count;
 }
}
