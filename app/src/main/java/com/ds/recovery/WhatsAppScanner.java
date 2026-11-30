package com.ds.recovery;
import android.content.ContentResolver;
import android.database.Cursor;
import android.net.Uri;
import android.provider.DocumentsContract;
import java.io.*;
import java.util.*;
import java.util.function.BooleanSupplier;
final class WhatsAppScanner {
 interface Progress {void update(String text);}
 static final class Entry {final Uri uri;final String name,category,path; Entry(Uri u,String n,String c,String p){uri=u;name=n;category=c;path=p;}}
 static List<Entry> scan(ContentResolver resolver,Uri tree,BooleanSupplier stop,Progress progress)throws IOException {
  List<Entry> found=new ArrayList<>(); ArrayDeque<String[]> queue=new ArrayDeque<>(); Set<String> seen=new HashSet<>();
  queue.add(new String[]{DocumentsContract.getTreeDocumentId(tree),""}); int errors=0; long listed=0;
  while(!queue.isEmpty()&&!stop.getAsBoolean()){
   String[] node=queue.remove(); if(!seen.add(node[0]))continue;
   try(Cursor c=resolver.query(DocumentsContract.buildChildDocumentsUriUsingTree(tree,node[0]),new String[]{"document_id","_display_name","mime_type"},null,null,null)){
    if(c==null){errors++;continue;}
    while(c.moveToNext()&&!stop.getAsBoolean()){
     String id=c.getString(0),name=c.getString(1);if(id==null||name==null)continue;
     String path=node[1]+"/"+name;
     if(DocumentsContract.Document.MIME_TYPE_DIR.equals(c.getString(2))){queue.add(new String[]{id,path});continue;}
     if(!seen.add(id))continue;listed++;String category=WhatsAppFiles.category(name);
     if(category!=null)found.add(new Entry(DocumentsContract.buildDocumentUriUsingTree(tree,id),name,category,path));
    }
   }catch(SecurityException|IllegalArgumentException e){errors++;}
   progress.update("WhatsApp scan: "+listed+" files listed | "+found.size()+" matches | "+errors+" inaccessible folders");
  }
  progress.update((stop.getAsBoolean()?"Stopped":"Finished")+": "+found.size()+" existing media/backup matches; "+errors+" inaccessible folders. No deleted-data or decryption claim.");return found;
 }
 static int export(ContentResolver resolver,Uri tree,List<Entry> entries,BooleanSupplier stop,Progress progress)throws IOException{
  Uri parent=DocumentsContract.buildDocumentUriUsingTree(tree,DocumentsContract.getTreeDocumentId(tree));int count=0,failed=0;byte[] buf=new byte[65536];
  for(Entry e:entries){if(stop.getAsBoolean())break;Uri target=null;boolean complete=false;
   try(InputStream in=resolver.openInputStream(e.uri)){
    if(in==null)throw new IOException("Unreadable source");
    target=DocumentsContract.createDocument(resolver,parent,"application/octet-stream","DS-"+UUID.randomUUID()+"-"+e.name.replaceAll("[^a-zA-Z0-9._-]","_"));
    if(target==null)throw new IOException("Cannot create destination");
    try(OutputStream out=resolver.openOutputStream(target,"w")){if(out==null)throw new IOException("Cannot write destination");int n;while(!stop.getAsBoolean()&&(n=in.read(buf))!=-1)out.write(buf,0,n);}
    complete=!stop.getAsBoolean();if(complete)count++;
   }catch(IOException|SecurityException|IllegalArgumentException ex){failed++;}finally{if(!complete&&target!=null)try{DocumentsContract.deleteDocument(resolver,target);}catch(Exception ignored){}}
   progress.update("Exported "+count+" existing copies | failed: "+failed);
  }progress.update((stop.getAsBoolean()?"Stopped":"Finished")+": exported "+count+" existing copies; failed: "+failed+". Backups remain encrypted.");return count;
 }
}
