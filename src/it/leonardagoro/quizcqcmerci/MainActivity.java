package it.leonardagoro.quizcqcmerci;
import android.app.Activity;import android.os.Bundle;import android.os.Build;
import android.webkit.*;import android.content.*;import android.net.Uri;
import android.util.Base64;import android.widget.Toast;import android.speech.tts.TextToSpeech;
import android.provider.MediaStore;import java.io.*;import java.util.Locale;
public class MainActivity extends Activity{
 WebView w;TextToSpeech tts;ValueCallback<Uri[]> fileCb;
 public class Bridge{
  @JavascriptInterface public void speak(final String text){
   runOnUiThread(()->{if(tts!=null){tts.setLanguage(Locale.ITALIAN);
    tts.speak(text,TextToSpeech.QUEUE_FLUSH,null,"q");}});
  }
  @JavascriptInterface public void setOrientation(final boolean landscape){
   runOnUiThread(()->setRequestedOrientation(landscape?
    android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE:
    android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT));}
  @JavascriptInterface public void openUrl(final String url){
   runOnUiThread(()->{try{
    Intent i=new Intent(Intent.ACTION_VIEW,Uri.parse(url));
    i.setPackage("com.google.android.apps.maps");
    startActivity(i);
   }catch(Exception e){try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));}
    catch(Exception e2){Toast.makeText(MainActivity.this,"Impossibile aprire il collegamento",Toast.LENGTH_LONG).show();}}});
  }
  @JavascriptInterface public void savePdf(String b64,String name){
   try{byte[] data=Base64.decode(b64,0);String where;
    if(Build.VERSION.SDK_INT>=29){
     ContentValues v=new ContentValues();
     v.put(MediaStore.Downloads.DISPLAY_NAME,name);
     v.put(MediaStore.Downloads.MIME_TYPE,"application/pdf");
     v.put(MediaStore.Downloads.RELATIVE_PATH,"Download");
     Uri uri=getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI,v);
     OutputStream o=getContentResolver().openOutputStream(uri);o.write(data);o.close();
     where="Download/"+name;
    }else{
     File dir=android.os.Environment.getExternalStoragePublicDirectory(
      android.os.Environment.DIRECTORY_DOWNLOADS);
     File f=new File(dir,name);FileOutputStream o=new FileOutputStream(f);
     o.write(data);o.close();where=f.getAbsolutePath();}
    runOnUiThread(()->Toast.makeText(MainActivity.this,
     "PDF salvato in "+where,Toast.LENGTH_LONG).show());
   }catch(Exception e){runOnUiThread(()->Toast.makeText(MainActivity.this,
     "Errore PDF: "+e.getMessage(),Toast.LENGTH_LONG).show());}
  }
 }
 protected void onCreate(Bundle b){super.onCreate(b);
  tts=new TextToSpeech(this,st->{if(st==TextToSpeech.SUCCESS)
   tts.setLanguage(Locale.ITALIAN);});
  w=new WebView(this);setContentView(w);
  WebSettings s=w.getSettings();s.setJavaScriptEnabled(true);
  s.setDomStorageEnabled(true);s.setAllowFileAccess(true);
  s.setMediaPlaybackRequiresUserGesture(false);
  w.addJavascriptInterface(new Bridge(),"AndroidBridge");
  w.setWebChromeClient(new WebChromeClient(){
   public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,
    FileChooserParams params){fileCb=cb;
    Intent i=new Intent(Intent.ACTION_GET_CONTENT);
    i.setType("image/*");i.addCategory(Intent.CATEGORY_OPENABLE);
    try{startActivityForResult(Intent.createChooser(i,"Scegli foto"),77);
     return true;}catch(Exception e){fileCb=null;return false;}}
  });
  w.setWebViewClient(new WebViewClient(){
   public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){
    String u=r.getUrl().toString();if(u.startsWith("file://"))return false;
    try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(u)));}catch(Exception e){}
    return true;}
  });
  w.loadUrl("file:///android_asset/index.html");
 }
 protected void onActivityResult(int req,int res,Intent data){
  super.onActivityResult(req,res,data);
  if(req==77&&fileCb!=null){
   Uri[] r=null;
   if(res==RESULT_OK&&data!=null&&data.getData()!=null)r=new Uri[]{data.getData()};
   fileCb.onReceiveValue(r);fileCb=null;}}
 public void onBackPressed(){if(w.canGoBack())w.goBack();else super.onBackPressed();}
 protected void onDestroy(){if(tts!=null){tts.stop();tts.shutdown();}super.onDestroy();}
}
