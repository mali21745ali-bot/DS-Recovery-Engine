package com.ds.recovery;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.function.BooleanSupplier;
/** Read-only heuristic ASCII remnants in table-leaf freeblocks and unallocated space. */
public final class SqliteRecovery {
 static int u16(byte[] b,int p){return ((b[p]&255)<<8)|(b[p+1]&255);}
 static int emit(byte[] b,int start,int end,long page,Writer w,int budget)throws IOException{
  int count=0; for(int i=start;i<end&&count<budget;){int j=i;while(j<end&&(b[j]&255)>=32&&(b[j]&255)<=126)j++;if(j-i>=8){w.write(page+"\t"+i+"\t"+new String(b,i,Math.min(j-i,1024),StandardCharsets.US_ASCII)+"\n");count++;}i=j+1;}return count;
 }
 public static int scan(InputStream input,Writer out,BooleanSupplier stop)throws IOException{
  DataInputStream in=new DataInputStream(new BufferedInputStream(input));byte[] header=new byte[100];in.readFully(header);if(!new String(header,0,16,StandardCharsets.US_ASCII).equals("SQLite format 3\0"))throw new IOException("Not a plaintext SQLite database");int size=u16(header,16);if(size==1)size=65536;if(size<512||size>65536||(size&(size-1))!=0)throw new IOException("Invalid page size");int usable=size-(header[20]&255);if(usable<480)throw new IOException("Invalid reserved area");byte[] b=new byte[size];System.arraycopy(header,0,b,0,100);in.readFully(b,100,size-100);int count=0;long page=1;out.write("Unverified ASCII remnants; not confirmed deleted records\npage\toffset\ttext\n");while(!stop.getAsBoolean()&&count<10000){int h=page==1?100:0;if(b[h]==13){int cells=u16(b,h+3),start=h+8+2*cells,end=u16(b,h+5);if(end==0&&size==65536)end=65536;if(start<=end&&end<=usable){count+=emit(b,start,end,page,out,10000-count);int f=u16(b,h+1);while(f>=end&&f>0&&f+4<=usable&&count<10000){int next=u16(b,f),len=u16(b,f+2);if(len<4||f+len>usable)break;count+=emit(b,f+4,f+len,page,out,10000-count);if(next<f+len)break;f=next;}}}if(stop.getAsBoolean())break;int first=in.read();if(first<0)break;b[0]=(byte)first;in.readFully(b,1,size-1);page++;}return count;
 }
}
