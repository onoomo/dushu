package com.example.txtreader;

/* JADX INFO: loaded from: classes.dex */
class ae implements Runnable {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    final /* synthetic */ ad f919a;

    ae(ad adVar) {
        this.f919a = adVar;
    }

    @Override // java.lang.Runnable
    public void run() {
        this.f919a.f917a.dismiss();
        this.f919a.f918b.s();
    }
}
