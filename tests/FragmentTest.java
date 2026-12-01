package com.ds.recovery;
import java.io.*;import java.nio.file.*;import java.util.*;
public class FragmentTest {
 static void p(byte[] a,int o,long v,int n){for(int i=0;i<n;i++)a[o+i]=(byte)(v>>(8*i));}
 public static void main(String[] args)throws Exception{
 Path dir=Files.createTempDirectory("fragment");try{byte[] a=new byte[65536];int s=1024,n=5120+1280;
 p(a,s,16,4);p(a,s+4,64,4);p(a,s+20,1,4);p(a,s+32,63,4);p(a,s+40,16,4);p(a,s+56,0xef53,2);p(a,s+88,128,2);p(a,s+96,64,4);p(a,2048,3,4);p(a,2052,4,4);p(a,2056,5,4);
 p(a,n,0x8000,2);p(a,n+4,1500,4);p(a,n+20,1,4);p(a,n+32,0x80000,4);p(a,n+40,0xf30a,2);p(a,n+42,1,2);p(a,n+46,1,2);p(a,n+56,10,4);
 int l=10240;p(a,l,0xf30a,2);p(a,l+2,2,2);p(a,l+16,1,2);p(a,l+20,20,4);p(a,l+24,1,4);p(a,l+28,1,2);p(a,l+32,30,4);
 Arrays.fill(a,20480,21504,(byte)65);Arrays.fill(a,30720,31744,(byte)66);Path img=dir.resolve("img");Files.write(img,a);File out=dir.resolve("out").toFile();try(RandomAccessFile f=new RandomAccessFile(img.toFile(),"r")){if(Ext4Recovery.recover(f,out,()->false)!=1)throw new AssertionError("count");byte[] b=Files.readAllBytes(out.listFiles()[0].toPath());if(b.length!=1500)throw new AssertionError("size");for(int i=0;i<b.length;i++)if(b[i]!=(i<1024?65:66))throw new AssertionError("order");}
 p(a,l+32,20,4);Files.write(img,a);try(RandomAccessFile f=new RandomAccessFile(img.toFile(),"r")){if(Ext4Recovery.recover(f,out,()->false)!=0)throw new AssertionError("overlap");}System.out.println("PASS: depth-one extent reconstruction, exact bytes, overlap rejection");
 }finally{try(java.util.stream.Stream<Path> st=Files.walk(dir)){for(Path x:st.sorted(Comparator.reverseOrder()).toArray(Path[]::new))Files.delete(x);}}}
}
