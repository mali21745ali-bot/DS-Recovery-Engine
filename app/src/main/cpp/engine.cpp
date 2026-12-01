#include <jni.h>
#include <cstdint>
#include <vector>
#include <cstring>
// Return offsets of candidate signatures, including overlapping signatures.
extern "C" JNIEXPORT jlongArray JNICALL Java_com_ds_recovery_NativeScanner_find(JNIEnv* env,jclass,jbyteArray input,jint length){
 if(!input || length<0 || length>env->GetArrayLength(input)) return nullptr;
 std::vector<unsigned char> b(length); if(length) env->GetByteArrayRegion(input,0,length,reinterpret_cast<jbyte*>(b.data()));
 if(env->ExceptionCheck()) return nullptr;
 std::vector<jlong> hits;
 for(int i=0;i<length;i++){
  int n=length-i; const auto* p=b.data()+i; int type=0;
  if(n>=3 && p[0]==255 && p[1]==216 && p[2]==255) type=1;
  else if(n>=8 && !memcmp(p,"\x89PNG\r\n\x1a\n",8)) type=2;
  else if(n>=5 && !memcmp(p,"%PDF-",5)) type=3;
  else if(n>=6 && (!memcmp(p,"GIF87a",6)||!memcmp(p,"GIF89a",6))) type=4;
  else if(n>=4 && !memcmp(p,"PK\x03\x04",4)) type=5;
  else if(n>=16 && !memcmp(p,"SQLite format 3\0",16)) type=6;
  if(type){hits.push_back(i);hits.push_back(type);}
 }
 auto out=env->NewLongArray(static_cast<jsize>(hits.size())); if(out&&!hits.empty())env->SetLongArrayRegion(out,0,hits.size(),hits.data()); return out;
}
