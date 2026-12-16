package app.tkb;
import android.app.*; import android.content.*; import android.net.Uri; import android.os.Bundle;
import android.webkit.*;
public class Main extends Activity {
  WebView w; ValueCallback<Uri[]> pick;
  public void onCreate(Bundle b){
    super.onCreate(b);
    w=new WebView(this); w.setFitsSystemWindows(true);
    w.getSettings().setJavaScriptEnabled(true); w.getSettings().setDomStorageEnabled(true); w.getSettings().setAllowFileAccess(true);
    w.addJavascriptInterface(new Object(){
      @JavascriptInterface public void sync(String json){
        try{ org.json.JSONObject o=new org.json.JSONObject(json);
          getSharedPreferences("tkb",0).edit().putString("data",json).putBoolean("snd",o.optBoolean("snd",true)).putBoolean("vib",o.optBoolean("vib",true)).apply();
          Alarm.schedule(Main.this);
        }catch(Exception e){ android.util.Log.e("tkb","sync",e); }
      }
      @JavascriptInterface public void test(boolean s,boolean v){ Alarm.show(Main.this,"Đây là báo thử",s,v); }
    },"Android");
    w.setWebChromeClient(new WebChromeClient(){
      public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams p){
        if(pick!=null)pick.onReceiveValue(null); pick=cb;
        startActivityForResult(new Intent(Intent.ACTION_GET_CONTENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"),1);
        return true;
      }
    });
    setContentView(w); w.loadUrl("file:///android_asset/index.html");
    if(android.os.Build.VERSION.SDK_INT>=33) requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},2);
    stop(getIntent());
  }
  void stop(Intent i){ if(i.getBooleanExtra("stop",false)) ((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).cancel(1); }
  protected void onNewIntent(Intent i){ super.onNewIntent(i); stop(i); }
  protected void onActivityResult(int req,int res,Intent d){
    if(req==1&&pick!=null){ pick.onReceiveValue(res==RESULT_OK&&d!=null&&d.getData()!=null?new Uri[]{d.getData()}:null); pick=null; }
  }
}
