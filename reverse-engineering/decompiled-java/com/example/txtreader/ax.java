package com.example.txtreader;

import android.content.DialogInterface;

/* JADX INFO: loaded from: classes.dex */
class ax implements DialogInterface.OnClickListener {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    final /* synthetic */ SearchTxtActivity f940a;

    ax(SearchTxtActivity searchTxtActivity) {
        this.f940a = searchTxtActivity;
    }

    @Override // android.content.DialogInterface.OnClickListener
    public void onClick(DialogInterface dialogInterface, int i) {
        new ay(this).execute(new Object[0]);
    }
}
