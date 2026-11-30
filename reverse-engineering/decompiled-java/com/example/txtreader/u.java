package com.example.txtreader;

import android.content.DialogInterface;

/* JADX INFO: loaded from: classes.dex */
class u implements DialogInterface.OnClickListener {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    final /* synthetic */ MainActivity f996a;

    u(MainActivity mainActivity) {
        this.f996a = mainActivity;
    }

    @Override // android.content.DialogInterface.OnClickListener
    public void onClick(DialogInterface dialogInterface, int i) {
        this.f996a.q.setImageBitmap(null);
        this.f996a.y = null;
        if (this.f996a.z != null) {
            this.f996a.z.recycle();
        }
        this.f996a.r();
    }
}
