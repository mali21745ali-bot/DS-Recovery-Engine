package com.ds.recovery;
import java.io.*;
import java.util.function.BooleanSupplier;
import static com.ds.recovery.FatRecovery.*;
/** Conservative contiguous deleted exFAT root entries; allocation bitmap must confirm free clusters. */
public final class ExfatRecovery {
 public static int recover(RandomAccessFile f, File out, BooleanSupplier stop) throws IOException {
 byte[] b=read(f,0,512); int ss=b[108]&255, cs=b[109]&255;
 if(!new String(b,3,8,java.nio.charset.StandardCharsets.US_ASCII).equals("EXFAT   ")||u(b,510,2)!=0xaa55||ss<9||ss>12||cs>25-ss||b[110]!=1)throw new IOException("Expected single-FAT exFAT volume");
 long sector=1L<<ss, cluster=sector<<cs, volume=u(b,72,8), fat=u(b,80,4), fl=u(b,84,4), heap=u(b,88,4), count=u(b,92,4), root=u(b,96,4);
 if(volume<=0||volume>f.length()/sector||fat<24||fl<1||heap<fat+fl||count<1||count>0xfffffff5L||root<2||root>count+1||count>(volume-heap)/(1L<<cs)||fl*sector<(count+2)*4||cluster>4*1024*1024)throw new IOException("Unsupported exFAT geometry");
 long base=heap*sector; byte[] dir=read(f,base+(root-2)*cluster,(int)cluster); long bitmap=0,bl=0;
 for(int p=0;p+32<=dir.length;p+=32){int t=dir[p]&255;if(t==0)break;if(t==0x81){bitmap=u(dir,p+20,4);bl=u(dir,p+24,8);break;}}
 if(bitmap<2||bitmap>count+1||bl<(count+7)/8||bl>cluster)throw new IOException("Only single-cluster allocation bitmap supported");
 byte[] bits=read(f,base+(bitmap-2)*cluster,(int)bl);if(!out.isDirectory()&&!out.mkdirs())throw new IOException("Destination unavailable");int recovered=0;
 for(int p=0;p+64<=dir.length&&!stop.getAsBoolean();p+=32){int t=dir[p]&255;if(t==0)break;if(t!=5)continue;int n=dir[p+1]&255;if(n<2||n>18||p+(n+1)*32>dir.length||(dir[p+32]&255)!=0x40||(u(dir,p+4,2)&16)!=0)continue;
 int q=p+32; if((dir[q+1]&3)!=3)continue;long start=u(dir,q+20,4),size=u(dir,q+24,8),valid=u(dir,q+8,8);if(size<=0||size>1073741824L||valid!=size||start<2||start>count+1)continue;long need=(size+cluster-1)/cluster;if(need>count+2-start)continue;
 boolean free=true;for(long j=0;j<need;j++){long k=start+j-2;if(stop.getAsBoolean()||start+j==root||start+j==bitmap||(bits[(int)(k/8)]&(1<<(k%8)))!=0){free=false;break;}}if(!free)continue;
 StringBuilder name=new StringBuilder();int len=dir[q+3]&255;boolean names=true;for(int i=2;i<=n;i++){int a=p+i*32;if((dir[a]&255)!=0x41){names=false;break;}for(int k=2;k<32&&name.length()<len;k+=2)name.append((char)u(dir,a+k,2));}if(!names||len==0||name.length()!=len)continue;
 String ext="";int dot=name.lastIndexOf(".");if(dot>=0)ext=name.substring(dot+1).replaceAll("[^A-Za-z0-9]","");if(ext.length()>12)ext="";
 File dest=File.createTempFile("exfat_candidate_",ext.isEmpty()?".bin":"."+ext,out);boolean ok=false;try(OutputStream os=new BufferedOutputStream(new FileOutputStream(dest))){f.seek(base+(start-2)*cluster);byte[] buf=new byte[65536];long left=size;while(left>0&&!stop.getAsBoolean()){int z=(int)Math.min(left,buf.length);f.readFully(buf,0,z);os.write(buf,0,z);left-=z;}ok=left==0;}finally{if(!ok)dest.delete();}if(ok)recovered++;
 }return recovered;
 }
}
