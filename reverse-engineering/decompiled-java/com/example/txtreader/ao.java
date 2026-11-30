package com.example.txtreader;

import android.content.DialogInterface;

/* JADX INFO: loaded from: classes.dex */
class ao implements DialogInterface.OnClickListener {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    final /* synthetic */ an f931a;

    ao(an anVar) {
        this.f931a = anVar;
    }

    @Override // android.content.DialogInterface.OnClickListener
    public void onClick(DialogInterface dialogInterface, int i) {
        this.f931a.f930a.B.edit().putBoolean("if_first_time_read", false).apply();
        this.f931a.f930a.q.d = false;
        this.f931a.f930a.q.m();
    }
}
