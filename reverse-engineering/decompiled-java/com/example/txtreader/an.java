package com.example.txtreader;

import android.content.DialogInterface;

/* JADX INFO: loaded from: classes.dex */
class an implements DialogInterface.OnClickListener {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    final /* synthetic */ ReadActivity f930a;

    an(ReadActivity readActivity) {
        this.f930a = readActivity;
    }

    @Override // android.content.DialogInterface.OnClickListener
    public void onClick(DialogInterface dialogInterface, int i) {
        new android.support.v7.app.t(this.f930a.r, this.f930a.O ? android.R.style.Theme.Holo.Dialog.NoActionBar : android.R.style.Theme.Holo.Light.Dialog.NoActionBar).b(R.string.a8).a(R.string.bb, new ao(this)).c();
    }
}
