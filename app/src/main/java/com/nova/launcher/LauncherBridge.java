package com.nova.launcher;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.webkit.JavascriptInterface;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;

/**
 * Web katmani ile Android API'si arasindaki kopru.
 * @JavascriptInterface metotlari WebView'in kendi thread'inde calisir,
 * bu yuzden UI islemleri runOnUiThread ile sarilir.
 */
public class LauncherBridge {

    private final Activity activity;

    public LauncherBridge(Activity activity) {
        this.activity = activity;
    }

    @JavascriptInterface
    public boolean isNative() {
        return true;
    }

    @JavascriptInterface
    public String getInstalledApps() {
        JSONArray out = new JSONArray();
        try {
            PackageManager pm = activity.getPackageManager();
            Intent main = new Intent(Intent.ACTION_MAIN, null);
            main.addCategory(Intent.CATEGORY_LAUNCHER);
            List<ResolveInfo> found = pm.queryIntentActivities(main, 0);
            for (ResolveInfo ri : found) {
                try {
                    if (ri.activityInfo == null) {
                        continue;
                    }
                    JSONObject o = new JSONObject();
                    o.put("package", ri.activityInfo.packageName);
                    o.put("label", String.valueOf(ri.loadLabel(pm)));
                    boolean sys = (ri.activityInfo.applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) != 0;
                    o.put("system", sys);
                    out.put(o);
                } catch (Exception ignored) {
                }
            }
        } catch (Exception ignored) {
        }
        return out.toString();
    }

    @JavascriptInterface
    public void launchApp(String pkg) {
        if (pkg == null || pkg.isEmpty()) {
            return;
        }
        activity.runOnUiThread(() -> {
            try {
                Intent i = activity.getPackageManager().getLaunchIntentForPackage(pkg);
                if (i != null) {
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    activity.startActivity(i);
                }
            } catch (Exception ignored) {
            }
        });
    }

    @JavascriptInterface
    public void openAppInfo(String pkg) {
        if (pkg == null) {
            return;
        }
        activity.runOnUiThread(() -> {
            try {
                Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:" + pkg));
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                activity.startActivity(i);
            } catch (Exception ignored) {
            }
        });
    }

    @JavascriptInterface
    public void openSystemSettings() {
        activity.runOnUiThread(() -> {
            try {
                Intent i = new Intent(Settings.ACTION_SETTINGS);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                activity.startActivity(i);
            } catch (Exception ignored) {
            }
        });
    }

    @JavascriptInterface
    public void openWifiSettings() {
        activity.runOnUiThread(() -> {
            try {
                Intent i = new Intent(Settings.ACTION_WIFI_SETTINGS);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                activity.startActivity(i);
            } catch (Exception ignored) {
            }
        });
    }

    @JavascriptInterface
    public void openStore() {
        activity.runOnUiThread(() -> {
            try {
                Intent i = new Intent(Intent.ACTION_VIEW,
                        Uri.parse("market://details?id=" + activity.getPackageName()));
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                activity.startActivity(i);
            } catch (Exception ignored) {
            }
        });
    }

    @JavascriptInterface
    public String getDeviceInfo() {
        JSONObject o = new JSONObject();
        try {
            o.put("model", Build.MODEL);
            o.put("manufacturer", Build.MANUFACTURER);
            o.put("android", Build.VERSION.RELEASE);
            o.put("sdk", Build.VERSION.SDK_INT);
            o.put("width", activity.getResources().getDisplayMetrics().widthPixels);
            o.put("height", activity.getResources().getDisplayMetrics().heightPixels);
            o.put("package", activity.getPackageName());
        } catch (Exception ignored) {
        }
        return o.toString();
    }

    @JavascriptInterface
    public void exitLauncher() {
        activity.runOnUiThread(() -> activity.moveTaskToBack(true));
    }
}
