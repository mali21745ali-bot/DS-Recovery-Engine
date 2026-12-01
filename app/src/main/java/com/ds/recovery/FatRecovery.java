package com.ds.recovery;
import java.io.*;
import java.util.function.BooleanSupplier;
/** Conservative FAT32 root-directory deleted short-name recovery from a volume image. */
public final class FatRecovery {
 static long u(byte[] b,int p,int n){long v=0;for(int i=n-1;i>=0;i--)v=(v<<8)|(b[p+i]&255);return v;}
 static byte[] read(RandomAccessFile f,long p,int n)throws IOException{if(p<0||p>f.length()-n)throw new IOException("Outside image");byte[] b=new byte[n];f.seek(p);f.readFully(b);return b;}
 public static int recover(RandomAccessFile f,File out,BooleanSupplier stop)throws IOException{
 byte[] b=read(f,0,512);long s=u(b,11,2),c=u(b,13,1),r=u(b,14,2),nf=u(b,16,1),fs=u(b,36,4),total=u(b,32,4),root=u(b,44,4);
 if(u(b,510,2)!=0xaa55||!(s==512||s==1024||s==2048||s==4096)||c<1||c>128||(c&(c-1))!=0||r<1||nf<1||nf>2||fs<1||u(b,17,2)!=0||u(b,22,2)!=0||total>f.length()/s)throw new IOException("Expected FAT32 volume image");
 long base=(r+nf*fs)*s,cs=s*c,max=(total*s-base)/cs+2;if(max<3||root<2||root>=max||max*4>fs*s)throw new IOException("Invalid FAT geometry");
 if(!out.isDirectory()&&!out.mkdirs())throw new IOException("Destination unavailable");int count=0;java.util.HashSet<Long> seen=new java.util.HashSet<>();
 while(root>=2&&root<max&&!stop.getAsBoolean()&&seen.size()<65536&&seen.add(root)){
 byte[] dir=read(f,base+(root-2)*cs,(int)cs);for(int p=0;p<dir.length&&!stop.getAsBoolean();p+=32){int first=dir[p]&255,a=dir[p+11]&255;if(first==0)return count;if(first!=229||(a&24)!=0||a==15)continue;
 long start=(u(dir,p+20,2)<<16)|u(dir,p+26,2),size=u(dir,p+28,4),need=(size+cs-1)/cs;if(size==0||start<2||start>=max||need>max-start||size>1024L*1024*1024)continue;
 boolean free=true;for(long j=0;j<need;j++){if(stop.getAsBoolean()){free=false;break;}for(int k=0;k<nf;k++)if((u(read(f,(r+k*fs)*s+(start+j)*4,4),0,4)&0xfffffff)!=0){free=false;break;}if(!free)break;}if(!free)continue;
 String ext=new String(dir,p+8,3,java.nio.charset.StandardCharsets.US_ASCII).trim().replaceAll("[^A-Za-z0-9]","");File dest=File.createTempFile("fat_candidate_",ext.isEmpty()?".bin":"."+ext,out);boolean ok=false;try(OutputStream os=new BufferedOutputStream(new FileOutputStream(dest))){f.seek(base+(start-2)*cs);byte[] buf=new byte[65536];long left=size;while(left>0&&!stop.getAsBoolean()){int n=(int)Math.min(left,buf.length);f.readFully(buf,0,n);os.write(buf,0,n);left-=n;}ok=left==0;}finally{if(!ok)dest.delete();}if(ok)count++;
 }root=u(read(f,r*s+root*4,4),0,4)&0xfffffff;}return count;
 }
}
