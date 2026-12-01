package com.ds.recovery;
import java.io.*;import java.nio.*;
public class F2fsAnalysisTest {
 public static void main(String[] args)throws Exception {
 File tmp=File.createTempFile("f2fs-test", ".img");
 try(RandomAccessFile f=new RandomAccessFile(tmp,"rw")){
 f.setLength(4096L*4096); ByteBuffer b=ByteBuffer.allocate(96).order(ByteOrder.LITTLE_ENDIAN);
 b.putInt(0,0xf2f52010);b.putInt(16,12);b.putInt(20,9);b.putLong(36,4096);for(int i=0;i<5;i++)b.putInt(76+4*i,512*(i+1));
 f.seek(5120);f.write(b.array());
 if(!F2fsAnalysis.inspect(f,()->false).contains("superblock at 5120"))throw new AssertionError();
 if(!F2fsAnalysis.inspect(f,()->true).contains("stopped"))throw new AssertionError();
 f.setLength(6000);try{F2fsAnalysis.inspect(f,()->false);throw new AssertionError();}catch(IOException expected){}
 System.out.println("F2FS backup superblock, cancellation and truncated image checks passed");
 }finally{tmp.delete();}
 }
}
