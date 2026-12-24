package dk.hduus.pooltester;
import android.app.Activity; import android.os.Bundle; import android.webkit.WebView;
public class MainActivity extends Activity {
 @Override public void onCreate(Bundle b){super.onCreate(b); WebView w=new WebView(this); w.getSettings().setJavaScriptEnabled(true); w.getSettings().setDomStorageEnabled(true); w.getSettings().setAllowFileAccess(false); w.getSettings().setAllowContentAccess(false); setContentView(w); w.loadUrl("file:///android_asset/index.html");}
}