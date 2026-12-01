package com.ds.recovery;
import java.io.*;
public class WalAnalysisTest {
 public static void main(String[] args)throws Exception{ByteArrayOutputStream b=new ByteArrayOutputStream();DataOutputStream d=new DataOutputStream(b);for(int v:new int[]{0x377f0682,3007000,512,0,7,8,0,0,2,3,7,8,0,0})d.writeInt(v);d.write(new byte[512]);StringWriter w=new StringWriter();if(WalAnalysis.scan(new ByteArrayInputStream(b.toByteArray()),w,()->false)!=1||!w.toString().contains("1\t2\t3"))throw new AssertionError();if(WalAnalysis.scan(new ByteArrayInputStream(b.toByteArray()),new StringWriter(),()->true)!=0)throw new AssertionError();try{WalAnalysis.scan(new ByteArrayInputStream(new byte[32]),new StringWriter(),()->false);throw new AssertionError();}catch(IOException expected){}System.out.println("WAL structural, cancellation and invalid header tests passed");}
}
