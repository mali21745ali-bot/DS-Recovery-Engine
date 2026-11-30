package com.ds.recovery;
import java.io.*;
public class CancelIndexTest {public static void main(String[] args)throws Exception {File f=File.createTempFile("cancel",".bin");try{try(FileOutputStream o=new FileOutputStream(f)){o.write(new byte[100]);}try{RecoveryIndex.hash(f,()->true);throw new AssertionError("not cancelled");}catch(InterruptedIOException expected){}try{RecoveryIndex.duplicates(new File[]{f},()->true);throw new AssertionError("not cancelled");}catch(InterruptedIOException expected){}System.out.println("Cancellation checks passed");}finally{f.delete();}}}
