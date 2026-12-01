package com.ds.recovery;
import java.io.*;
import java.util.function.BooleanSupplier;
import static com.ds.recovery.FatRecovery.*;
/** Conservative deleted regular inode extraction from a standalone ext4 image. */
public final class Ext4Recovery {
 public static int recover(RandomAccessFile f,File out,BooleanSupplier stop)throws IOException{
 byte[] s=read(f,1024,1024); long log=u(s,24,4), incompat=u(s,96,4), ro=u(s,100,4);
 if(u(s,56,2)!=0xef53||log>2||(incompat & ~0x2c2L)!=0||(ro&0x200)!=0)throw new IOException("Unsupported EXT4 geometry/features");
 long bs=1024L<<log, blocks=u(s,4,4), first=u(s,20,4), bpg=u(s,32,4), ipg=u(s,40,4), total=u(s,0,4); int is=(int)u(s,88,2), ds=(incompat&128)!=0?(int)u(s,254,2):32;
 if((incompat&128)!=0&&u(s,336,4)!=0)throw new IOException("Large block counts unsupported");
 if(blocks>f.length()/bs||blocks<=first||bpg<1||bpg>bs*8||ipg<1||ipg>bs*8||is<128||is>bs||ds<32||ds>bs||((incompat&128)!=0&&ds<64))throw new IOException("Invalid EXT4 geometry");
 long groups=(blocks-first+bpg-1)/bpg;if(total>groups*ipg||groups>1000000)throw new IOException("Invalid group count");
 if(!out.isDirectory()&&!out.mkdirs())throw new IOException("Destination unavailable");int count=0;
 for(long g=0;g<groups&&!stop.getAsBoolean();g++){
 byte[] d=read(f,(first+1)*bs+g*ds,ds);if((u(d,18,2)&3)!=0)continue;long bb=u(d,0,4),ib=u(d,4,4),it=u(d,8,4);if(ds>=64&&(u(d,32,4)!=0||u(d,36,4)!=0||u(d,40,4)!=0))continue;
 if(bb<1||ib<1||it<1||bb>=blocks||ib>=blocks||it>=blocks||ipg*is>(blocks-it)*bs)continue;byte[] bits=read(f,ib*bs,(int)bs);
 for(int j=0;j<ipg&&g*ipg+j<total&&!stop.getAsBoolean();j++){
 if(g*ipg+j+1<11||(bits[j/8]&(1<<(j%8)))!=0)continue;byte[] n=read(f,it*bs+(long)j*is,is);
 long size=u(n,4,4)+(u(n,108,4)<<32);if((u(n,0,2)&0xf000)!=0x8000||u(n,20,4)==0||u(n,26,2)!=0||u(n,32,4)!=0x80000||size<=0||size>1073741824L||u(n,40,2)!=0xf30a||u(n,46,2)>1)continue;
 int entries=(int)u(n,42,2);if(entries<1||entries>4)continue;
 byte[] ext=n; int offset=52;
 if(u(n,46,2)==1){ByteArrayOutputStream records=new ByteArrayOutputStream();java.util.HashSet<Long> leaves=new java.util.HashSet<>();boolean valid=true;long previous=-1;
 for(int k=0;k<entries;k++){int p=52+k*12;long key=u(n,p,4), leaf=u(n,p+4,4)+(u(n,p+8,2)<<32);if(key<=previous||leaf<first||leaf>=blocks||!leaves.add(leaf)||stop.getAsBoolean()){valid=false;break;}previous=key;byte[] page=read(f,leaf*bs,(int)bs);int ne=(int)u(page,2,2);if(u(page,0,2)!=0xf30a||u(page,6,2)!=0||ne<1||ne>(bs-12)/12||u(page,12,4)!=key){valid=false;break;}records.write(page,12,ne*12);}
 if(!valid)continue;ext=records.toByteArray();offset=0;entries=ext.length/12;}
long needed=(size+bs-1)/bs, logical=0;long[] starts=new long[entries],lens=new long[entries];boolean ok=true;
 for(int k=0;k<entries;k++){int p=offset+k*12;long len=u(ext,p+4,2), start=u(ext,p+8,4)+(u(ext,p+6,2)<<32);if(u(ext,p,4)!=logical||len<1||len>32768||start<first||start>=blocks||len>blocks-start){ok=false;break;}for(int prev=0;prev<k;prev++)if(start<starts[prev]+lens[prev]&&starts[prev]<start+len)ok=false; if(!ok)break; starts[k]=start;lens[k]=len;logical+=len;
 for(long x=start;x<start+len;x++){if(stop.getAsBoolean()){ok=false;break;}long group=(x-first)/bpg, bit=(x-first)%bpg;byte[] gd=read(f,(first+1)*bs+group*ds,ds);long bitmap=u(gd,0,4);if(bitmap<1||bitmap>=blocks||(u(gd,18,2)&2)!=0||(ds>=64&&u(gd,32,4)!=0)){ok=false;break;}byte[] v=read(f,bitmap*bs+bit/8,1);if((v[0]&(1<<(bit%8)))!=0){ok=false;break;}}
 if(!ok)break;}
 if(!ok||logical!=needed)continue;File dest=File.createTempFile("ext4_candidate_",".bin",out);boolean complete=false;try(OutputStream os=new BufferedOutputStream(new FileOutputStream(dest))){long left=size;byte[] buf=new byte[65536];for(int k=0;k<entries&&!stop.getAsBoolean();k++){f.seek(starts[k]*bs);long remain=Math.min(left,lens[k]*bs);while(remain>0&&!stop.getAsBoolean()){int z=(int)Math.min(remain,buf.length);f.readFully(buf,0,z);os.write(buf,0,z);remain-=z;left-=z;}}complete=left==0;}finally{if(!complete)dest.delete();}if(complete)count++;
 }
 }return count;
 }
}
