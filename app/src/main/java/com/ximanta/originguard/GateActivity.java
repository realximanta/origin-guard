package com.ximanta.originguard;

import android.app.Activity;
import android.app.KeyguardManager;
import android.content.Intent;
import android.hardware.biometrics.BiometricManager;
import android.hardware.biometrics.BiometricPrompt;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.*;

public final class GateActivity extends Activity {
    private String target;
    private long session;
    private CancellationSignal cancellation;
    private boolean finished;
    @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);initialize(getIntent());}
    @Override protected void onNewIntent(Intent i){super.onNewIntent(i);setIntent(i);initialize(i);}
    private void initialize(Intent i){
        if(cancellation!=null)cancellation.cancel();
        target=i.getStringExtra("package");session=i.getLongExtra("session",-1);finished=false;
        if(!GuardService.valid(target,session)||!Policy.protects(this,target)){finished=true;finishAndRemoveTask();return;}
        LinearLayout root=new LinearLayout(this);root.setGravity(Gravity.CENTER);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(40,40,40,40);
        TextView title=new TextView(this);title.setText("Origin Guard\n"+Policy.label(this,target)+" is protected");title.setTextSize(24);title.setGravity(Gravity.CENTER);root.addView(title);
        TextView description=new TextView(this);description.setText("Verify using the official Android device credential prompt.");description.setGravity(Gravity.CENTER);root.addView(description);
        Button unlock=new Button(this);unlock.setText("Authenticate");root.addView(unlock);unlock.setOnClickListener(v->authenticate());
        Button home=new Button(this);home.setText("Return home");root.addView(home);home.setOnClickListener(v->deny());setContentView(root);
        root.post(()->authenticate());
    }
    private void authenticate(){
        if(finished||isFinishing()||!GuardService.valid(target,session))return;
        if(!getSystemService(KeyguardManager.class).isDeviceSecure()){deny();return;}
        if(cancellation!=null && !cancellation.isCanceled())return;
        final String p=target; final long id=session; cancellation=new CancellationSignal();
        BiometricPrompt prompt=new BiometricPrompt.Builder(this).setTitle("Unlock "+Policy.label(this,p)).setSubtitle("Origin Guard · verify device screen lock").setAllowedAuthenticators(BiometricManager.Authenticators.DEVICE_CREDENTIAL).build();
        try {prompt.authenticate(cancellation,getMainExecutor(),new BiometricPrompt.AuthenticationCallback(){
            @Override public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult r){if(id!=session||finished)return;if(!GuardService.valid(p,id)){deny();return;}GuardService.approve(p,id);finished=true;finishAndRemoveTask();}
            @Override public void onAuthenticationError(int code,CharSequence message){if(id==session&&!finished){deny();}}
        });} catch(RuntimeException ex){deny();}
    }
    private void deny(){if(finished)return;finished=true;GuardService.reject(target,session);if(cancellation!=null)cancellation.cancel();startActivity(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));finishAndRemoveTask();}
    @Override public void onBackPressed(){deny();}
    @Override protected void onDestroy(){finished=true;if(cancellation!=null)cancellation.cancel();GuardService.reject(target,session);super.onDestroy();}
}
