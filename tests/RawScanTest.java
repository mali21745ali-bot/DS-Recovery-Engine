package com.ds.recovery;
import java.io.*;
import java.nio.file.*;
public class RawScanTest {public static void main(String[] args)throws Exception{File out=Files.createTempDirectory("rawtest").toFile();long[] bytes={0};RawScan.consume(new ProcessBuilder("sh","-c","printf abcdef").start(),out,()->false,(b,n)->bytes[0]=b);if(bytes[0]!=6)throw new AssertionError();try{RawScan.consume(new ProcessBuilder("sh","-c","exit 3").start(),out,()->false,(b,n)->{});throw new AssertionError();}catch(IOException expected){}try{RawScan.command("; reboot");throw new AssertionError();}catch(IllegalArgumentException expected){}System.out.println("3 RAW stream tests passed");}}
