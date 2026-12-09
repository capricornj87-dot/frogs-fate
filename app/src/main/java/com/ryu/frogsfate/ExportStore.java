package com.ryu.frogsfate;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import java.io.*;
/** Persist pending SAF payload across activity recreation; never store outside app-private cache. */
final class ExportStore {
 final Activity activity;final String key;final int request;File pending;
 ExportStore(Activity a,String key,int req,Bundle state){activity=a;this.key=key;request=req;if(state!=null){String name=state.getString(key);if(name!=null&&name.startsWith(key+"-")&&!name.contains("/")&&!name.contains("\\")){File file=new File(a.getCacheDir(),name);if(file.isFile())pending=file;}}}
 void state(Bundle b){if(pending!=null)b.putString(key,pending.getName());}
 boolean begin(String name,String mime,byte[] bytes){if(pending!=null)return false;try{pending=File.createTempFile(key+"-",".tmp",activity.getCacheDir());try(FileOutputStream out=new FileOutputStream(pending)){out.write(bytes);out.getFD().sync();}Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType(mime);i.putExtra(Intent.EXTRA_TITLE,name);activity.startActivityForResult(i,request);return true;}catch(Exception e){clear();return false;}}
 int finish(int req,int result,Intent data){if(req!=request)return -2;if(result!=Activity.RESULT_OK||data==null||data.getData()==null){clear();return -1;}if(pending==null)return 0;try(InputStream in=new FileInputStream(pending);OutputStream out=activity.getContentResolver().openOutputStream(data.getData())){if(out==null)throw new IOException();byte[] b=new byte[8192];for(int n;(n=in.read(b))!=-1;)out.write(b,0,n);out.flush();clear();return 1;}catch(Exception e){clear();return 0;}}
 void clear(){if(pending!=null){pending.delete();pending=null;}}
}
