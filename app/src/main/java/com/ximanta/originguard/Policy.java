package com.ximanta.originguard;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

final class Policy {
    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("guard_preferences", Context.MODE_PRIVATE); }
    static Intent launcherIntent() { return new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER); }
    static Set<String> homes(Context c) {
        Set<String> result = new HashSet<>();
        for (ResolveInfo r : c.getPackageManager().queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME), 0)) result.add(r.activityInfo.packageName);
        return result;
    }
    static boolean excludedSystem(Context c, String p) {
        if (p == null || p.equals(c.getPackageName()) || p.equals("android") || p.equals("com.android.settings") || p.equals("com.android.systemui") || p.contains("permissioncontroller") || p.contains("packageinstaller") || p.equals("com.android.emergency") || p.equals("com.android.phone") || homes(c).contains(p)) return true;
        List<ResolveInfo> dialers = c.getPackageManager().queryIntentActivities(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:112")), 0);
        for (ResolveInfo r : dialers) if (p.equals(r.activityInfo.packageName)) return true;
        return false;
    }
    static boolean launchable(Context c, String p) {
        if (p == null) return false;
        return !c.getPackageManager().queryIntentActivities(launcherIntent().setPackage(p), 0).isEmpty();
    }
    static boolean protects(Context c, String p) {
        return prefs(c).getBoolean("enabled", false) && !excludedSystem(c,p) && launchable(c,p) && !prefs(c).getStringSet("excluded", Set.of()).contains(p);
    }
    static String label(Context c, String p) {
        try { return c.getPackageManager().getApplicationLabel(c.getPackageManager().getApplicationInfo(p,0)).toString(); }
        catch (PackageManager.NameNotFoundException e) { return p; }
    }
}
