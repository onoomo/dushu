package com.example.txtreader;

/* JADX INFO: loaded from: classes.dex */
class aa implements Runnable {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    final /* synthetic */ MainActivity f914a;

    aa(MainActivity mainActivity) {
        this.f914a = mainActivity;
    }

    @Override // java.lang.Runnable
    public void run() {
        this.f914a.q();
        this.f914a.runOnUiThread(new ab(this));
    }
}
