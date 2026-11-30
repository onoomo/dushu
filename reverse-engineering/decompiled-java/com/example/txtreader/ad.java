package com.example.txtreader;

/* JADX INFO: loaded from: classes.dex */
class ad implements Runnable {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    final /* synthetic */ com.example.txtreader.ui.f f917a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    final /* synthetic */ MainActivity f918b;

    ad(MainActivity mainActivity, com.example.txtreader.ui.f fVar) {
        this.f918b = mainActivity;
        this.f917a = fVar;
    }

    @Override // java.lang.Runnable
    public void run() {
        this.f918b.k();
        this.f918b.runOnUiThread(new ae(this));
    }
}
