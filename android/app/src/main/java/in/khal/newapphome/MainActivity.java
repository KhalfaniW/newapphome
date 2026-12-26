package in.khal.newapphome;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.*;
import android.webkit.*;
import android.widget.*;
import org.json.*;
import java.io.ByteArrayOutputStream;
import java.util.*;

public class MainActivity extends Activity {
 LinearLayout root, panel;
 WebView home, site;
 TextView address;
 SharedPreferences prefs;
 Map<String,ComponentName> targets=new HashMap<>();
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 public void onCreate(Bundle state){
  super.onCreate(state);
  getWindow().setStatusBarColor(0xff122040);
  prefs=getSharedPreferences("workspace",0);
  root=new LinearLayout(this);
  root.setOrientation(1);
  root.setBackgroundColor(0xff122040);
  setContentView(root);
  panel=new LinearLayout(this);
  panel.setOrientation(1);
  root.addView(panel,-1,getResources().getDisplayMetrics().heightPixels/3);
  LinearLayout bar=new LinearLayout(this);
  panel.addView(bar,-1,dp(40));
  address=new TextView(this);
  address.setSingleLine();
  address.setTextColor(Color.WHITE);
  address.setPadding(dp(14),0,0,0);
  address.setGravity(Gravity.CENTER_VERTICAL);
  bar.addView(address,new LinearLayout.LayoutParams(0,-1,1));
  address.setOnClickListener(v->edit());
  for(String action:new String[]{"↻","Expand","×"}){
   TextView b=new TextView(this);
   b.setText(action); b.setTextColor(Color.WHITE); b.setGravity(17);
   bar.addView(b,dp(action.equals("Expand")?72:48),-1);
   b.setOnClickListener(v->{
    if(action.equals("↻"))site.reload();
    else if(action.equals("×"))show("");
    else {boolean expand=home.getVisibility()==0; home.setVisibility(expand?8:0); panel.getLayoutParams().height=expand?-1:getResources().getDisplayMetrics().heightPixels/3; b.setText(expand?"Collapse":"Expand");panel.requestLayout();}
   });
  }
  site=new WebView(this);
  panel.addView(site,-1,-1);
  site.getSettings().setJavaScriptEnabled(true);
  site.getSettings().setDomStorageEnabled(true);
  site.getSettings().setAllowFileAccess(false);
  site.getSettings().setAllowContentAccess(false);
  CookieManager.getInstance().setAcceptCookie(true);
  site.setWebViewClient(new WebViewClient(){
   public boolean shouldOverrideUrlLoading(WebView w,WebResourceRequest r){return !"https".equals(r.getUrl().getScheme());}
   public void onPageStarted(WebView w,String url,Bitmap icon){address.setText(android.net.Uri.parse(url).getHost());}
   public void onPageFinished(WebView w,String url){CookieManager.getInstance().flush();}
  });
  home=new WebView(this);
  home.getSettings().setJavaScriptEnabled(true);
  home.getSettings().setDomStorageEnabled(true);
  home.getSettings().setBlockNetworkLoads(true);
  home.setWebViewClient(new WebViewClient(){public boolean shouldOverrideUrlLoading(WebView w,WebResourceRequest r){return true;}});
  home.addJavascriptInterface(new Bridge(),"Android");
  root.addView(home,new LinearLayout.LayoutParams(-1,0,1));
  home.loadUrl("file:///android_asset/index.html");
  show(prefs.getString("url",""));
 }
 void show(String url){
  prefs.edit().putString("url",url).apply();
  if(url.isEmpty()){home.setVisibility(0);panel.setVisibility(8);site.loadUrl("about:blank");}
  else {panel.setVisibility(0);site.loadUrl(url);}
 }
 void edit(){
  EditText e=new EditText(this);e.setHint("https://…");e.setSingleLine();e.setText(prefs.getString("url",""));
  new AlertDialog.Builder(this).setTitle("Website widget").setView(e).setNeutralButton("Wikipedia",(d,i)->show("https://www.wikipedia.org/")).setNegativeButton("Cancel",null).setPositiveButton("Save",(d,i)->{
   String url=e.getText().toString().trim();
   if(!url.contains("://"))url="https://"+url;
   try{java.net.URI u=new java.net.URI(url);if(!"https".equals(u.getScheme())||u.getHost()==null||u.getUserInfo()!=null)throw new Exception();show(url);}
   catch(Exception ex){Toast.makeText(this,"Enter a valid HTTPS address",0).show();}
  }).show();
 }
 protected void onPause(){CookieManager.getInstance().flush();super.onPause();}
 public void onBackPressed(){if(site.hasFocus()&&site.canGoBack())site.goBack();else home.evaluateJavascript("document.querySelector('.close')?.click()",null);}
 public class Bridge{
  @JavascriptInterface public void website(){runOnUiThread(()->edit());}
  @JavascriptInterface public String apps(){
   JSONArray list=new JSONArray();
   PackageManager pm=getPackageManager();
   for(ResolveInfo r:pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0)){
    try{
     String pkg=r.activityInfo.packageName;
     if(pkg.equals(getPackageName()))continue;
     ComponentName c=new ComponentName(pkg,r.activityInfo.name);
     String id=c.flattenToString();targets.put(id,c);
     Drawable d=r.loadIcon(pm);Bitmap b=Bitmap.createBitmap(120,120,Bitmap.Config.ARGB_8888);
     d.setBounds(0,0,120,120);d.draw(new Canvas(b));
     ByteArrayOutputStream bytes=new ByteArrayOutputStream();b.compress(Bitmap.CompressFormat.PNG,100,bytes);
     list.put(new JSONObject().put("id",id).put("name",r.loadLabel(pm).toString()).put("installed",pm.getPackageInfo(pkg,0).firstInstallTime).put("icon","data:image/png;base64,"+android.util.Base64.encodeToString(bytes.toByteArray(),2)));
    }catch(Exception ignored){}
   }return list.toString();
  }
  @JavascriptInterface public void launch(String id){ComponentName c=targets.get(id);if(c!=null)runOnUiThread(()->{try{startActivity(Intent.makeMainActivity(c));}catch(Exception ex){home.reload();}});}
 }
}
