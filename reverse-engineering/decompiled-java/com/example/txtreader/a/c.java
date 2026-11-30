package com.example.txtreader.a;

import android.graphics.Color;
import android.os.Environment;

/* JADX INFO: loaded from: classes.dex */
public class c {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public static final int f912a = Color.parseColor("#141414");

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public static final int f913b = Color.parseColor("#EFE3CE");

    public static String a() {
        return Environment.getExternalStorageDirectory().getAbsolutePath();
    }
}
