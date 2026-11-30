package com.example.txtreader;

import android.widget.Toast;

/* JADX INFO: loaded from: classes.dex */
class af implements Runnable {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    final /* synthetic */ MainActivity f920a;

    af(MainActivity mainActivity) {
        this.f920a = mainActivity;
    }

    @Override // java.lang.Runnable
    public void run() {
        Toast.makeText(this.f920a.k, R.string.br, 1).show();
    }
}
