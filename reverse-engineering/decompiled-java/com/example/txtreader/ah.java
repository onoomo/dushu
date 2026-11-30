package com.example.txtreader;

import android.text.TextUtils;
import java.io.File;
import java.io.FileFilter;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes.dex */
class ah implements FileFilter {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    final /* synthetic */ Pattern f923a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    final /* synthetic */ String[] f924b;
    final /* synthetic */ String[] c;
    final /* synthetic */ MainActivity d;

    ah(MainActivity mainActivity, Pattern pattern, String[] strArr, String[] strArr2) {
        this.d = mainActivity;
        this.f923a = pattern;
        this.f924b = strArr;
        this.c = strArr2;
    }

    @Override // java.io.FileFilter
    public boolean accept(File file) {
        String lowerCase = file.getName().toLowerCase();
        if (!file.isFile()) {
            if (!file.isDirectory()) {
                return false;
            }
            if (this.f923a.matcher(lowerCase).matches()) {
                for (String str : this.c) {
                    if (TextUtils.equals(lowerCase, str)) {
                        return false;
                    }
                }
            }
            return true;
        }
        if (!lowerCase.endsWith(".txt") || file.length() < 612) {
            return false;
        }
        String strSubstring = lowerCase.substring(0, lowerCase.length() - 4);
        if (this.f923a.matcher(strSubstring).matches()) {
            for (String str2 : this.f924b) {
                if (strSubstring.startsWith(str2) || strSubstring.endsWith(str2)) {
                    return false;
                }
            }
        }
        return true;
    }
}
