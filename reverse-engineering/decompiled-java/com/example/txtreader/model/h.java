package com.example.txtreader.model;

import android.net.Uri;
import android.text.TextUtils;

/* JADX INFO: loaded from: classes.dex */
public class h {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final String f984a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final String f985b;
    public final String[] c;

    public h(Uri uri, String str, String[] strArr) {
        if (uri.getPathSegments().size() == 1) {
            this.f984a = uri.getPathSegments().get(0);
            this.f985b = str;
            this.c = strArr;
        } else {
            if (uri.getPathSegments().size() != 2) {
                throw new IllegalArgumentException("Invalid URI: " + uri);
            }
            this.f984a = uri.getPathSegments().get(0);
            this.f985b = "book_path = '" + uri.getPathSegments().get(1) + "' " + (TextUtils.isEmpty(str) ? "" : " AND " + str);
            this.c = strArr;
        }
    }
}
