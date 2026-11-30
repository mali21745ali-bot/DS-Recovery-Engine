package com.ds.recovery;
import java.io.*;import java.security.*;import java.util.*;
final class RecoveryIndex {
 static String hash(File f)throws IOException {try {MessageDigest md=MessageDigest.getInstance("SHA-256");try(InputStream in=new FileInputStream(f)){byte[] b=new byte[65536];int n;while((n=in.read(b))!=-1){if(Thread.currentThread().isInterrupted())throw new InterruptedIOException();md.update(b,0,n);}}StringBuilder s=new StringBuilder();for(byte b:md.digest())s.append(String.format(Locale.ROOT,"%02x",b&255));return s.toString();}catch(NoSuchAlgorithmException e){throw new AssertionError(e);}}
 static Map<String,List<File>> duplicates(File[] files)throws IOException {Map<String,List<File>> m=new LinkedHashMap<>();for(File f:files){if(!f.isFile()||f.getName().endsWith(".part"))continue;m.computeIfAbsent(hash(f),k->new ArrayList<>()).add(f);}m.values().removeIf(v->v.size()<2);return m;}
}
