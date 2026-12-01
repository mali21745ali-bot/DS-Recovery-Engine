package com.ds.recovery;
import java.io.*;
import java.nio.*;
import java.util.function.BooleanSupplier;
/** Read-only geometry inspection, not deleted-file extraction. */
public final class F2fsAnalysis {
 public static String inspect(RandomAccessFile f, BooleanSupplier stop) throws IOException {
  for(long offset:new long[]{1024,5120}) {
   if(stop.getAsBoolean()) return "F2FS inspection stopped";
   if(f.length()<offset+96) continue;
   byte[] raw=new byte[96]; f.seek(offset); f.readFully(raw);
   ByteBuffer b=ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN);
   if(b.getInt(0)!=0xf2f52010) continue;
   int log=b.getInt(16), seg=b.getInt(20);
   if(log!=12||seg!=9) continue;
   long blocks=b.getLong(36), cp=u(b,76), sit=u(b,80), nat=u(b,84), ssa=u(b,88), main=u(b,92);
   if(blocks<=0||blocks>f.length()/4096||cp==0||!(cp<sit&&sit<nat&&nat<ssa&&ssa<main&&main<blocks)) continue;
   if(stop.getAsBoolean()) return "F2FS inspection stopped";
   return "F2FS geometry detected (superblock at "+offset+") | blocks: "+blocks+" | checkpoint: "+cp+" | SIT: "+sit+" | NAT: "+nat+" | SSA: "+ssa+" | main: "+main+". Metadata locations only; no deleted files recovered.";
  }
  throw new IOException("No supported F2FS volume geometry found; use an unencrypted volume image, not a whole partitioned disk.");
 }
 private static long u(ByteBuffer b,int offset){return Integer.toUnsignedLong(b.getInt(offset));}
}
