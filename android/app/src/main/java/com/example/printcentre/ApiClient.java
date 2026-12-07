package com.example.printcentre;
import android.content.*;import android.net.*;import android.os.*;import android.provider.OpenableColumns;import org.json.*;import java.io.*;import java.net.*;import java.util.*;import java.util.concurrent.*;
public class ApiClient {
 public interface Callback { void onSuccess(JSONObject value); void onError(String message); }
 private static final ExecutorService pool=Executors.newSingleThreadExecutor(); private final Handler main=new Handler(Looper.getMainLooper()); private final Context context; private final Session session;
 public ApiClient(Context c){context=c.getApplicationContext();session=new Session(c);}
 public void postForm(String endpoint,Map<String,String> params,Callback cb){pool.execute(()->{try{JSONObject v=send(endpoint,params,null);main.post(()->cb.onSuccess(v));}catch(Exception e){deliverError(e,cb);}});}
 public void postMultipart(String endpoint,Map<String,String> params,Uri uri,Callback cb){pool.execute(()->{try{JSONObject v=send(endpoint,params,uri);main.post(()->cb.onSuccess(v));}catch(Exception e){deliverError(e,cb);}});}
 private void deliverError(Exception e,Callback cb){
  String m=e instanceof IOException
   ?"Cannot reach the server ("+e.getClass().getSimpleName()+"): "+(e.getMessage()==null?"no further details":e.getMessage())
   :e.getMessage();
  android.util.Log.e("ApiClient","Request to "+Config.BASE_URL+" failed",e);
  main.post(()->cb.onError(m));
 }
 private JSONObject send(String endpoint,Map<String,String> fields,Uri pdf)throws Exception{
  String boundary="----PrintCentre"+UUID.randomUUID(); HttpURLConnection c=(HttpURLConnection)new URL(Config.BASE_URL+endpoint).openConnection(); c.setConnectTimeout(15000);c.setReadTimeout(20000);c.setRequestMethod("POST");c.setDoOutput(true);c.setRequestProperty("Content-Type","multipart/form-data; boundary="+boundary);
  try(DataOutputStream o=new DataOutputStream(c.getOutputStream())){Map<String,String> all=new LinkedHashMap<>(fields);all.putIfAbsent("username",session.username());all.putIfAbsent("password",session.password()); for(Map.Entry<String,String> e:all.entrySet()){o.writeBytes("--"+boundary+"\r\nContent-Disposition: form-data; name=\""+e.getKey()+"\"\r\n\r\n"+e.getValue()+"\r\n");}
   if(pdf!=null){String filename="upload.pdf";try(android.database.Cursor cur=context.getContentResolver().query(pdf,null,null,null,null)){if(cur!=null&&cur.moveToFirst()){int i=cur.getColumnIndex(OpenableColumns.DISPLAY_NAME);if(i>=0)filename=cur.getString(i);}}o.writeBytes("--"+boundary+"\r\nContent-Disposition: form-data; name=\"pdf\"; filename=\""+filename+"\"\r\nContent-Type: application/pdf\r\n\r\n");try(InputStream in=context.getContentResolver().openInputStream(pdf)){byte[] b=new byte[8192];int n;while((n=in.read(b))>0)o.write(b,0,n);}o.writeBytes("\r\n");}o.writeBytes("--"+boundary+"--\r\n");}
  int code=c.getResponseCode();InputStream in=code>=400?c.getErrorStream():c.getInputStream();if(in==null)throw new IOException("The server returned an empty response (HTTP "+code+")");byte[] bytes;try(InputStream response=in){bytes=readAll(response);}if(endpoint.equals("get_file.php")&&code<400){File f=new File(context.getCacheDir(),"request.pdf");try(FileOutputStream out=new FileOutputStream(f)){out.write(bytes);}return new JSONObject().put("file",f.getAbsolutePath());}String responseText=new String(bytes,"UTF-8");JSONObject j;try{j=new JSONObject(responseText);}catch(JSONException invalidResponse){String detail=android.text.Html.fromHtml(responseText,android.text.Html.FROM_HTML_MODE_LEGACY).toString().replaceAll("\\s+"," ").trim();if(detail.length()>220)detail=detail.substring(0,220)+"…";if(detail.isEmpty())detail="No response details were returned.";throw new Exception("Server returned non-JSON (HTTP "+code+"): "+detail,invalidResponse);}if(code>=400)throw new Exception(j.optString("message","Request failed"));return j;
 }
 private byte[] readAll(InputStream in)throws IOException{ByteArrayOutputStream b=new ByteArrayOutputStream();byte[] x=new byte[8192];int n;while((n=in.read(x))!=-1)b.write(x,0,n);return b.toByteArray();}
 public void downloadPdf(int id,Callback cb){postForm("get_file.php",Collections.singletonMap("request_id",String.valueOf(id)),cb);}
}
