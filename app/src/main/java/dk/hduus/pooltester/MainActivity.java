package dk.hduus.pooltester;

import android.app.Activity;
import android.os.*;
import android.webkit.*;
import android.graphics.Color;

public class MainActivity extends Activity {
    WebView web;
    int pending=-1;
    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        getWindow().setStatusBarColor(Color.rgb(6,47,70));
        getWindow().setNavigationBarColor(Color.rgb(6,47,70));
        web=new WebView(this);
        web.setWebChromeClient(new WebChromeClient());
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setAllowFileAccess(false);
        web.getSettings().setAllowContentAccess(false);
        web.setWebViewClient(new WebViewClient(){
            public boolean shouldOverrideUrlLoading(WebView w,String url){return true;}
            public boolean shouldOverrideUrlLoading(WebView w,WebResourceRequest r){return true;}
        });
        web.addJavascriptInterface(new Object(){
            @JavascriptInterface public int time(){return Reminder.minute(MainActivity.this);}
            @JavascriptInterface public boolean enabled(){return Reminder.allowed(MainActivity.this);}
            @JavascriptInterface public void setTime(int at){
                if(at< -1||at>=1440)return;
                runOnUiThread(()->{
                    if(at>=0&&Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0){
                        pending=at;requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},7);
                    }else apply(at);
                });
            }
        },"Pool");
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
    }
    void apply(int at){
        if(at<0||Reminder.allowed(this))Reminder.schedule(this,at);
        web.evaluateJavascript("showReminder(true)",null);
    }
    @Override public void onRequestPermissionsResult(int code,String[] p,int[] result){
        super.onRequestPermissionsResult(code,p,result);
        if(code==7&&pending>=0){apply(pending);pending=-1;}
    }
    @Override protected void onResume(){
        super.onResume();web.evaluateJavascript("if(window.showReminder)showReminder(false)",null);
    }
    @Override protected void onDestroy(){web.destroy();super.onDestroy();}
}
