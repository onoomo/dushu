package com.example.txtreader;

import android.content.DialogInterface;

/* JADX INFO: loaded from: classes.dex */
class az implements DialogInterface.OnClickListener {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    final /* synthetic */ SearchTxtActivity f943a;

    az(SearchTxtActivity searchTxtActivity) {
        this.f943a = searchTxtActivity;
    }

    @Override // android.content.DialogInterface.OnClickListener
    public void onClick(DialogInterface dialogInterface, int i) {
        new ba(this).execute(new Object[0]);
    }
}
