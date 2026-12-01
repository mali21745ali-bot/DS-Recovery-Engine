package com.ds.recovery;
import java.io.*;
public class NativeIndexTest {
 public static void main(String[] args)throws Exception{
  byte[] b=new byte[1024*1024+30]; int k=1024*1024+13;
  byte[] sig="SQLite format 3\0".getBytes("US-ASCII"); System.arraycopy(sig,0,b,k,sig.length);
  b[0]=(byte)255;b[1]=(byte)216;b[2]=(byte)255;
  long hits=NativeScanner.scan(new ByteArrayInputStream(b),()->false,(x,y)->{});
  if(hits!=2)throw new AssertionError("Expected 2, got "+hits);
  if(NativeScanner.scan(new ByteArrayInputStream(b),()->true,(x,y)->{})!=0)throw new AssertionError("cancel");
  System.out.println("Native JNI index: boundary and cancellation passed");
 }
}
