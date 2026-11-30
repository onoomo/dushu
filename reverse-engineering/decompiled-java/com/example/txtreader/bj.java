package com.example.txtreader;

/* JADX INFO: loaded from: classes.dex */
class bj implements Runnable {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    final /* synthetic */ String f955a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    final /* synthetic */ bi f956b;

    bj(bi biVar, String str) {
        this.f956b = biVar;
        this.f955a = str;
    }

    @Override // java.lang.Runnable
    public void run() {
        this.f956b.f954a.f951a.a(this.f955a);
    }
}
