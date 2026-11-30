import com.ds.recovery.Carver;
import java.io.*;
import java.nio.file.*;
public class Mp4Test {
 public static void main(String[] args)throws Exception{
  ByteArrayOutputStream b=new ByteArrayOutputStream();DataOutputStream d=new DataOutputStream(b);
  d.writeByte(0);d.writeInt(16);d.writeBytes("ftypisom");d.writeInt(0);
  d.writeInt(12);d.writeBytes("mdat");d.writeInt(123);
  d.writeInt(12);d.writeBytes("moov");d.writeInt(456);d.writeByte(0);
  File out=Files.createTempDirectory("mp4test").toFile();
  int n=Carver.scan(new ByteArrayInputStream(b.toByteArray()),out,()->false,(x,y)->{});
  if(n!=1||out.listFiles()[0].length()!=40)throw new AssertionError("MP4 carving failed "+n);
  System.out.println("MP4 synthetic box test passed");
 }
}
