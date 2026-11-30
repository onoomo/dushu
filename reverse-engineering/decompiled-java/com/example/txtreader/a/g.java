package com.example.txtreader.a;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.widget.Toast;

/* JADX INFO: loaded from: classes.dex */
public class g {
    public static boolean a(Activity activity, int i) {
        if (Build.VERSION.SDK_INT < 23 || Settings.System.canWrite(activity)) {
            return true;
        }
        Intent intent = new Intent("android.settings.action.MANAGE_WRITE_SETTINGS");
        intent.setData(Uri.parse("package:" + activity.getPackageName()));
        intent.addFlags(268435456);
        activity.startActivityForResult(intent, i);
        return false;
    }

    public static boolean a(Activity activity, String[] strArr, int i, int i2) {
        if (a(activity, strArr[0])) {
            return true;
        }
        if (android.support.v4.app.a.a(activity, strArr[0])) {
            Toast.makeText(activity, i, 1).show();
        }
        android.support.v4.app.a.a(activity, strArr, i2);
        return false;
    }

    public static boolean a(Context context, String str) {
        return Build.VERSION.SDK_INT < 23 || android.support.v4.content.a.a(context, str) == 0;
    }
}
