package com.ds.recovery;
public class WhatsAppFilesTest {
 public static void main(String[] args){String[][] cases={{"msgstore-2026-11-30.1.db.crypt14","Chat backup"},{"msgstore.db.crypt15","Chat backup"},{"PTT-20261130.opus","Voice/audio"},{"IMG.JPG","Photo"},{"VID.mp4","Video"},{"STK.webp","Image/sticker"},{"file.pdf","Document"},{"random.crypt14",null},{"x.exe",null}};for(String[] c:cases)if(!java.util.Objects.equals(WhatsAppFiles.category(c[0]),c[1]))throw new AssertionError(c[0]);System.out.println("9 classification cases passed");}
}
