package us.universalgaming.mapart;
import android.app.Activity;
import android.content.ContentValues;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.webkit.*;
import android.widget.Toast;
import androidx.webkit.WebViewAssetLoader;
import java.io.OutputStream;

public class MainActivity extends Activity {
    private static final String HOST = "appassets.androidplatform.net";
    private WebView web;
    private ValueCallback<Uri[]> chooser;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        WebViewAssetLoader loader = new WebViewAssetLoader.Builder()
            .addPathHandler("/UGN-mapart/", new WebViewAssetLoader.AssetsPathHandler(this)).build();
        web = new WebView(this);
        setContentView(web);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setAllowFileAccess(false);
        web.getSettings().setAllowContentAccess(true);
        web.addJavascriptInterface(new ExportBridge(), "UGNAndroid");
        web.setWebViewClient(new WebViewClient() {
            @Override public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest req) {
                return loader.shouldInterceptRequest(req.getUrl());
            }
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest req) {
                Uri u = req.getUrl();
                if ("https".equals(u.getScheme()) && HOST.equals(u.getHost()) && u.getPath()!=null && u.getPath().startsWith("/UGN-mapart/")) return false;
                if ("https".equals(u.getScheme()) && req.isForMainFrame()) {
                    try { startActivity(new Intent(Intent.ACTION_VIEW,u)); } catch(Exception ignored) {}
                }
                return true;
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (chooser!=null) chooser.onReceiveValue(null);
                chooser=callback;
                Intent intent=new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.setType("image/*"); intent.addCategory(Intent.CATEGORY_OPENABLE);
                try {startActivityForResult(intent,42);} catch(Exception e) {chooser.onReceiveValue(null);chooser=null;}
                return true;
            }
        });
        web.loadUrl("https://"+HOST+"/UGN-mapart/index.html");
    }
    @Override protected void onActivityResult(int request,int result,Intent data) {
        super.onActivityResult(request,result,data);
        if(request==42 && chooser!=null) {
            chooser.onReceiveValue(result==RESULT_OK && data!=null && data.getData()!=null ? new Uri[]{data.getData()} : null);chooser=null;
        }
    }
    public class ExportBridge {
        @JavascriptInterface public void save(String name,String encoded) {
            if(encoded==null || encoded.length()>100000000 || name==null || !name.matches("[^/\\\\]{1,180}") || name.startsWith(".")) return;
            new Thread(()->{
                Uri uri=null;
                try {
                    byte[] bytes=Base64.decode(encoded,Base64.DEFAULT);
                    ContentValues values=new ContentValues();
                    values.put(MediaStore.Downloads.DISPLAY_NAME,name);
                    values.put(MediaStore.Downloads.MIME_TYPE,"application/octet-stream");
                    values.put(MediaStore.Downloads.IS_PENDING,1);
                    uri=getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI,values);
                    if(uri==null)throw new IllegalStateException("No download destination");
                    try(OutputStream out=getContentResolver().openOutputStream(uri)){if(out==null)throw new IllegalStateException("Cannot open destination");out.write(bytes);}
                    values.clear();values.put(MediaStore.Downloads.IS_PENDING,0);getContentResolver().update(uri,values,null,null);
                    runOnUiThread(()->Toast.makeText(MainActivity.this,"Saved to Downloads",Toast.LENGTH_SHORT).show());
                } catch(Exception e) {
                    if(uri!=null)getContentResolver().delete(uri,null,null);
                    runOnUiThread(()->Toast.makeText(MainActivity.this,"Export failed",Toast.LENGTH_LONG).show());
                }
            }).start();
        }
    }
    @Override public void onBackPressed(){if(web.canGoBack())web.goBack();else super.onBackPressed();}
}
