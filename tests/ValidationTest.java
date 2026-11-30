import com.ds.recovery.*;import java.io.*;import java.nio.file.*;import java.awt.image.BufferedImage;import javax.imageio.ImageIO;
public class ValidationTest {
 public static void main(String[] args)throws Exception{
 File dir=Files.createTempDirectory("validation").toFile();File jpg=new File(dir,"real.jpg");ImageIO.write(new BufferedImage(16,16,BufferedImage.TYPE_INT_RGB),"jpg",jpg);
 if(!Validation.jpeg(jpg))throw new AssertionError("real JPEG");
 File bad=new File(dir,"bad.jpg");Files.write(bad.toPath(),new byte[]{-1,-40,-1,0,1,-1,-39});if(Validation.jpeg(bad))throw new AssertionError("fake JPEG");
 File pdf=new File(dir,"test.pdf");String prefix="%PDF-1.4\n1 0 obj\n<<>>\nendobj\n";Files.writeString(pdf.toPath(),prefix+"xref\n0 1\n0000000000 65535 f\nstartxref\n"+prefix.length()+"\n%%EOF");if(!Validation.pdf(pdf))throw new AssertionError("PDF structure");
 Files.writeString(pdf.toPath(),"%PDF-1.4\nstartxref\n99999\n%%EOF");if(Validation.pdf(pdf))throw new AssertionError("invalid PDF offset");
 File out=new File(dir,"out");if(Carver.scan(new FileInputStream(jpg),out,()->false,(x,y)->{})!=1)throw new AssertionError("JPEG carving");
 if(Carver.scan(new FileInputStream(bad),out,()->false,(x,y)->{})!=0)throw new AssertionError("false candidate");
 System.out.println("6 validation and carving checks passed");
 }
}
