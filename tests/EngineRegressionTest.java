import com.ds.recovery.Carver;
import java.io.*;import java.nio.file.*;import java.util.*;import java.awt.image.BufferedImage;import javax.imageio.ImageIO;
public class EngineRegressionTest {
 static void check(boolean b,String s){if(!b)throw new AssertionError(s);System.out.println("PASS: "+s);}
 public static void main(String[] args)throws Exception{
 Path dir=Files.createTempDirectory("ds-regression");try{
 ByteArrayOutputStream jpg=new ByteArrayOutputStream();ImageIO.write(new BufferedImage(32,32,BufferedImage.TYPE_INT_RGB),"jpg",jpg);byte[] photo=jpg.toByteArray();
 Path image=dir.resolve("image.bin"),out=Files.createDirectory(dir.resolve("out"));
 try(OutputStream o=Files.newOutputStream(image)){o.write(new byte[1048575]);o.write(photo);for(int i=0;i<63;i++)o.write(new byte[1048576]);}
 long start=System.nanoTime();long[] progress={0};int n=Carver.scan(Files.newInputStream(image),out.toFile(),()->false,(b,c)->progress[0]=b);
 check(n==1,"64 MiB stream, signature across chunk boundary");File[] files=out.toFile().listFiles();check(files.length==1&&Arrays.equals(photo,Files.readAllBytes(files[0].toPath())),"byte-exact JPEG recovery");check(progress[0]==Files.size(image),"final byte progress");System.out.printf(Locale.ROOT,"Host throughput %.2f MiB/s%n",Files.size(image)/1048576.0/((System.nanoTime()-start)/1e9));Files.delete(files[0].toPath());
 byte[] bad={(byte)255,(byte)216,(byte)255,0,1,(byte)255,(byte)217};check(Carver.scan(new ByteArrayInputStream(bad),out.toFile(),()->false,(b,c)->{})==0,"invalid JPEG rejected");check(Carver.scan(new ByteArrayInputStream(Arrays.copyOf(photo,photo.length-2)),out.toFile(),()->false,(b,c)->{})==0,"truncated JPEG rejected");check(out.toFile().list().length==0,"no leftover partial files");
 check(Carver.scan(new ByteArrayInputStream(new byte[4096]),out.toFile(),()->true,(b,c)->{})==0,"pre-cancelled scan");
 }finally{try(java.util.stream.Stream<Path> s=Files.walk(dir)){for(Path p:s.sorted(Comparator.reverseOrder()).toArray(Path[]::new))Files.deleteIfExists(p);}}
 }
}
