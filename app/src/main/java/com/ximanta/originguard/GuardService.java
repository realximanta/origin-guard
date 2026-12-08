package com.ximanta.originguard;

import android.accessibilityservice.AccessibilityService;
import android.app.KeyguardManager;
import android.content.*;
import android.view.accessibility.AccessibilityEvent;

public final class GuardService extends AccessibilityService {
    static boolean connected;
    private static String granted, pending;
    private static long session;
    private BroadcastReceiver screenOff;
    static void reset(){granted=null;pending=null;session++;}
    static boolean valid(String p,long s){return connected && s==session && p!=null && p.equals(pending);}
    static void approve(String p,long s){if(valid(p,s)){granted=p;pending=null;}}
    static void reject(String p,long s){if(valid(p,s)){pending=null;granted=null;session++;}}
    @Override protected void onServiceConnected(){
        super.onServiceConnected(); connected=true;reset();
        screenOff=new BroadcastReceiver(){@Override public void onReceive(Context c,Intent i){reset();}};
        registerReceiver(screenOff,new IntentFilter(Intent.ACTION_SCREEN_OFF));
    }
    @Override public void onAccessibilityEvent(AccessibilityEvent e){
        if(e==null || e.getEventType()!=AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED || e.getPackageName()==null)return;
        String p=e.getPackageName().toString();
        if(p.equals(getPackageName()))return;
        if(Policy.homes(this).contains(p)){reset();return;}
        if(getSystemService(KeyguardManager.class).isKeyguardLocked()) { reset();return; }
        if(!Policy.prefs(this).getBoolean("enabled",false)){reset();return;}
        if(!Policy.protects(this,p)){
            if(pending==null && Policy.launchable(this,p))granted=null;
            return;
        }
        if(!getSystemService(KeyguardManager.class).isDeviceSecure())return;
        if(p.equals(granted)||p.equals(pending))return;
        granted=null; pending=p; long id=++session;
        Intent gate=new Intent(this,GateActivity.class).putExtra("package",p).putExtra("session",id).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS);
        try {startActivity(gate);} catch(RuntimeException ex){reject(p,id);}
    }
    @Override public void onInterrupt(){reset();}
    @Override public void onDestroy(){connected=false;reset();if(screenOff!=null)unregisterReceiver(screenOff);super.onDestroy();}
}
