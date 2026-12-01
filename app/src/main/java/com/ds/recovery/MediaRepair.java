package com.ds.recovery;
import android.media.*;import android.content.Context;import android.net.Uri;import java.io.*;import java.nio.ByteBuffer;import java.util.*;import java.util.function.BooleanSupplier;
/** Best-effort MP4 remux of readable AVC/HEVC/AAC samples, not missing-data reconstruction. */
final class MediaRepair {
 static File remux(Context context,Uri source,File dir,BooleanSupplier stop)throws IOException {
  if(!dir.isDirectory()&&!dir.mkdirs())throw new IOException("Destination unavailable");
  MediaExtractor ex=new MediaExtractor(); MediaMuxer mux=null; File out=null; boolean success=false;
  try {ex.setDataSource(context,source,null);out=File.createTempFile("remux_",".mp4",dir);mux=new MediaMuxer(out.getPath(),MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
   Map<Integer,Integer> tracks=new HashMap<>(); Map<Integer,Long> last=new HashMap<>();
   for(int i=0;i<ex.getTrackCount();i++){MediaFormat f=ex.getTrackFormat(i);String mime=f.getString(MediaFormat.KEY_MIME);if(!Arrays.asList("video/avc","video/hevc","audio/mp4a-latm").contains(mime))continue;tracks.put(i,mux.addTrack(f));ex.selectTrack(i);}
   if(tracks.isEmpty())throw new IOException("No supported readable tracks");mux.start();ByteBuffer buf=ByteBuffer.allocateDirect(16*1024*1024);MediaCodec.BufferInfo info=new MediaCodec.BufferInfo();long count=0;
   while(!stop.getAsBoolean()){int track=ex.getSampleTrackIndex();if(track<0)break; if(android.os.Build.VERSION.SDK_INT>=28&&ex.getSampleSize()>buf.capacity())throw new IOException("Sample exceeds buffer limit");buf.clear();int n=ex.readSampleData(buf,0);if(n<0)break;long time=ex.getSampleTime();int flags=ex.getSampleFlags();if((flags&MediaExtractor.SAMPLE_FLAG_ENCRYPTED)!=0)throw new IOException("Encrypted sample");if(time<0||time<last.getOrDefault(track,-1L))throw new IOException("Unsupported sample timestamp order");last.put(track,time);info.set(0,n,time,(flags&MediaExtractor.SAMPLE_FLAG_SYNC)!=0?MediaCodec.BUFFER_FLAG_KEY_FRAME:0);mux.writeSampleData(tracks.get(track),buf,info);count++;ex.advance();}
   if(stop.getAsBoolean()||count==0)throw new IOException("Cancelled or no samples");mux.stop();mux.release();mux=null;success=true;return out;
  }finally{ex.release();if(mux!=null)try{mux.release();}catch(Exception ignored){}if(!success&&out!=null)out.delete();}
 }
}
