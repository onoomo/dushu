package com.example.txtreader;

import android.content.DialogInterface;

/* JADX INFO: loaded from: classes.dex */
class z implements DialogInterface.OnClickListener {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    final /* synthetic */ MainActivity f1010a;

    z(MainActivity mainActivity) {
        this.f1010a = mainActivity;
    }

    @Override // android.content.DialogInterface.OnClickListener
    public void onClick(DialogInterface dialogInterface, int i) {
        this.f1010a.A.edit().putBoolean("main_top_know_edit", true).apply();
    }
}
