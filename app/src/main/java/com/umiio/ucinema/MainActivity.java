package com.umiio.ucinema;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ApplicationInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.text.format.Formatter;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private final int BG = Color.rgb(9,11,16), PANEL = Color.rgb(21,25,34), GOLD = Color.rgb(214,164,93), MUTED = Color.rgb(157,166,180), WHITE = Color.WHITE;
    private TextView clock, network;
    private LinearLayout root;

    @Override public void onCreate(Bundle b) { super.onCreate(b); getWindow().getDecorView().setSystemUiVisibility( View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY); build(); }

    private GradientDrawable shape(int color, int stroke) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(18));
        if (stroke != 0) d.setStroke(dp(1), stroke); return d;
    }
    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + .5f); }
    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextColor(color); t.setTextSize(size);
        if (bold) t.setTypeface(Typeface.create("sans-serif", Typeface.BOLD)); return t;
    }
    private LinearLayout column() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l; }
    private LinearLayout row() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.HORIZONTAL); l.setGravity(Gravity.CENTER_VERTICAL); return l; }
    private void build() {
        root = column(); root.setPadding(dp(42),dp(25),dp(42),dp(25)); root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{Color.rgb(19,27,42),BG,BG}));
        setContentView(root, new ViewGroup.LayoutParams(-1,-1));
        LinearLayout top = row();
        TextView brand = text("U8  /  CINEMA", 17, GOLD, true); top.addView(brand, new LinearLayout.LayoutParams(0,-2,1));
        clock = text("",16,WHITE,true); top.addView(clock); root.addView(top);
        TextView eyebrow = text("YOUR PRIVATE THEATER",11,MUTED,true); eyebrow.setLetterSpacing(.18f); LinearLayout.LayoutParams ep = new LinearLayout.LayoutParams(-2,-2); ep.topMargin=dp(38); root.addView(eyebrow,ep);
        TextView title = text("Good evening.",34,WHITE,true); LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-2,-2); tp.topMargin=dp(5); root.addView(title,tp);
        TextView sub = text("Your movies. Your screen. Your moment.",15,MUTED,false); LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-2,-2); sp.topMargin=dp(5); root.addView(sub,sp);

        LinearLayout cards = row(); LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1,0,1); cp.topMargin=dp(30); cp.bottomMargin=dp(22); root.addView(cards,cp);
        cards.addView(card("▶","VLC PLAYER","Browse your phone library over DLNA / UPnP","OPEN PLAYER",true,()->openVlc()),new LinearLayout.LayoutParams(0,-1,1.55f));
        View gap = new View(this); cards.addView(gap,new LinearLayout.LayoutParams(dp(15),1));
        LinearLayout side = column(); cards.addView(side,new LinearLayout.LayoutParams(0,-1,1));
        side.addView(card("⌁","CONNECTION",wifiInfo(),"NETWORK STATUS",false,()->showNetwork()),new LinearLayout.LayoutParams(-1,0,1));
        View g2=new View(this); side.addView(g2,new LinearLayout.LayoutParams(1,dp(12)));
        side.addView(card("▦","APPLICATIONS","Open other apps installed on this projector","APP LIBRARY",false,()->showApps()),new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout bottom=row(); TextView hint=text("D-PAD  Navigate     OK  Select     BACK  Return",12,MUTED,false); bottom.addView(hint,new LinearLayout.LayoutParams(0,-2,1));
        TextView settings=text("⚙  SETTINGS",13,GOLD,true); settings.setPadding(dp(16),dp(10),dp(16),dp(10)); settings.setFocusable(true); settings.setBackground(shape(PANEL,Color.rgb(65,58,48))); settings.setOnClickListener(v->openSettings()); bottom.addView(settings); root.addView(bottom);
        clock.setText(new SimpleDateFormat("EEE, MMM d   •   h:mm a",Locale.ENGLISH).format(new Date()));
    }
    private View card(String icon,String heading,String description,String action,boolean primary,Runnable run) {
        LinearLayout box=column(); box.setPadding(dp(23),dp(21),dp(23),dp(19)); box.setGravity(Gravity.CENTER_VERTICAL); box.setBackground(shape(primary?Color.rgb(34,43,58):PANEL,primary?GOLD:Color.rgb(48,55,68))); box.setFocusable(true); box.setClickable(true);
        TextView ic=text(icon,34,GOLD,true); box.addView(ic);
        TextView h=text(heading,primary?23:18,WHITE,true); LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(-1,-2); hp.topMargin=dp(12); box.addView(h,hp);
        TextView desc=text(description,primary?14:12,MUTED,false); desc.setMaxLines(3); LinearLayout.LayoutParams dp1=new LinearLayout.LayoutParams(-1,-2); dp1.topMargin=dp(7); box.addView(desc,dp1);
        TextView a=text("›   "+action,11,GOLD,true); LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(-1,-2); ap.topMargin=dp(18); box.addView(a,ap);
        box.setOnClickListener(v->run.run()); box.setOnKeyListener((v,key,e)->{if(e.getAction()==KeyEvent.ACTION_UP&&(key==KeyEvent.KEYCODE_DPAD_CENTER||key==KeyEvent.KEYCODE_ENTER||key==KeyEvent.KEYCODE_NUMPAD_ENTER)){run.run();return true;}return false;});
        box.setOnFocusChangeListener((v,focused)->box.setBackground(shape(focused?Color.rgb(48,57,72):(primary?Color.rgb(34,43,58):PANEL),focused?GOLD:(primary?GOLD:Color.rgb(48,55,68)))));
        return box;
    }
    private String wifiInfo(){ try { WifiManager w=(WifiManager)getApplicationContext().getSystemService(WIFI_SERVICE); if(w==null||!w.isWifiEnabled())return "Wi-Fi is off. Connect to the same network as your phone."; int ip=w.getConnectionInfo().getIpAddress(); if(ip==0)return "Wi-Fi enabled. Waiting for network connection."; return "Connected  •  "+Formatter.formatIpAddress(ip)+"\nKeep your phone on the same Wi-Fi."; } catch(Exception e){return "Check your Wi-Fi connection in Settings.";} }
    private void showNetwork(){ new AlertDialog.Builder(this).setTitle("NETWORK STATUS").setMessage(wifiInfo()+"\n\nFor DLNA, connect the phone and projector to the same local network.").setPositiveButton("OK",null).setNeutralButton("SETTINGS",(d,w)->openWifi()).show(); }
    private void openVlc(){ String[] pkgs={"org.videolan.vlc","org.videolan.vlc.tv"}; for(String p:pkgs){ try { Intent i=getPackageManager().getLaunchIntentForPackage(p); if(i!=null){startActivity(i);return;} }catch(Exception ignored){} } new AlertDialog.Builder(this).setTitle("VLC NOT FOUND").setMessage("Install VLC for Android, then open it from this screen. DLNA / UPnP browsing remains inside VLC.").setPositiveButton("OK",null).show(); }
    private void showApps(){ final PackageManager pm=getPackageManager(); List<ApplicationInfo> apps=pm.getInstalledApplications(PackageManager.GET_META_DATA); java.util.ArrayList<String> names=new java.util.ArrayList<>(); java.util.ArrayList<Intent> intents=new java.util.ArrayList<>(); for(ApplicationInfo a:apps){ if((a.flags&ApplicationInfo.FLAG_SYSTEM)!=0)continue; Intent i=pm.getLaunchIntentForPackage(a.packageName); if(i!=null){names.add(pm.getApplicationLabel(a).toString());intents.add(i);} } if(names.isEmpty()){new AlertDialog.Builder(this).setMessage("No launchable user apps found.").setPositiveButton("OK",null).show();return;} String[] arr=names.toArray(new String[0]); new AlertDialog.Builder(this).setTitle("APPLICATIONS").setItems(arr,(d,which)->{try{startActivity(intents.get(which));}catch(Exception ignored){}}).setNegativeButton("CLOSE",null).show(); }
    private void openSettings(){ try{startActivity(new Intent(android.provider.Settings.ACTION_SETTINGS));}catch(Exception e){openWifi();} }
    private void openWifi(){try{startActivity(new Intent(android.provider.Settings.ACTION_WIFI_SETTINGS));}catch(Exception ignored){}}
    @Override public boolean onKeyDown(int key,KeyEvent event){ if(key==KeyEvent.KEYCODE_MENU){showApps();return true;} return super.onKeyDown(key,event); }
}
