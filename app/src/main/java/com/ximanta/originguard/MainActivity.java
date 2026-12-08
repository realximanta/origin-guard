package com.ximanta.originguard;

import android.app.Activity;
import android.app.KeyguardManager;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.widget.*;
import java.util.*;

public final class MainActivity extends Activity {
    private TextView status;
    private Switch enabled;
    private boolean updating;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(24),dp(24),dp(24),dp(24));
        root.setOnApplyWindowInsetsListener((v,i)-> { android.graphics.Insets in = i.getInsets(WindowInsets.Type.systemBars()); v.setPadding(dp(24),dp(24)+in.top,dp(24),dp(24)+in.bottom); return i; });
        scroll.addView(root); setContentView(scroll);
        TextView title = text("Origin Guard",32); title.setTextColor(Color.parseColor("#B8F56A")); root.addView(title);
        root.addView(text("App protection using your existing Android screen lock. Your PIN never enters this app.",16));
        status = text("",16); root.addView(status);
        Button settings = new Button(this); settings.setText("Open Accessibility settings"); root.addView(settings);
        settings.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        enabled = new Switch(this); enabled.setText("Enable app protection"); root.addView(enabled);
        enabled.setOnCheckedChangeListener((v,on)-> {
            if (updating) return;
            if (on && !getSystemService(KeyguardManager.class).isDeviceSecure()) {
                Toast.makeText(this,"Set a device screen lock first.",Toast.LENGTH_LONG).show(); enabled.setChecked(false); return;
            }
            Policy.prefs(this).edit().putBoolean("enabled",on).apply(); GuardService.reset(); refresh();
        });
        root.addView(text("Protected apps",23));
        root.addView(text("All eligible apps are selected by default. Uncheck any app to exclude it. Settings, the launcher, emergency/phone apps and Origin Guard stay accessible.",14));
        List<ResolveInfo> apps = getPackageManager().queryIntentActivities(Policy.launcherIntent(),0);
        TreeMap<String,String> unique = new TreeMap<>();
        for (ResolveInfo a:apps) { String p=a.activityInfo.packageName; if(!Policy.excludedSystem(this,p)) unique.put(p,Policy.label(this,p)); }
        List<String> packages = new ArrayList<>(unique.keySet()); packages.sort(Comparator.comparing(unique::get,String.CASE_INSENSITIVE_ORDER));
        for(String p:packages) {
            CheckBox box=new CheckBox(this); box.setText(unique.get(p)); box.setChecked(!Policy.prefs(this).getStringSet("excluded",Set.of()).contains(p)); root.addView(box);
            box.setOnCheckedChangeListener((v,on)-> { Set<String> excluded=new HashSet<>(Policy.prefs(this).getStringSet("excluded",Set.of())); if(on) excluded.remove(p); else excluded.add(p); Policy.prefs(this).edit().putStringSet("excluded",excluded).apply(); GuardService.reset(); });
        }
        root.addView(text("To stop protection, turn it off here, disable the Accessibility service, or uninstall Origin Guard. This is a convenience lock, not a security boundary.",14));
    }
    @Override protected void onResume(){super.onResume(); refresh();}
    private void refresh(){ if(status==null)return; boolean secure=getSystemService(KeyguardManager.class).isDeviceSecure(); boolean service=GuardService.connected; boolean on=Policy.prefs(this).getBoolean("enabled",false); updating=true; enabled.setChecked(on); updating=false; status.setText(!secure?"Set a screen lock in Android settings first.":!service?"Accessibility service: disabled. Enable Origin Guard in settings.":on?"Protection active":"Protection paused"); }
    private TextView text(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(Color.WHITE);t.setPadding(0,dp(10),0,dp(10));return t;}
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
}
