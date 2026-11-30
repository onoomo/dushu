package com.example.txtreader;

/* JADX INFO: loaded from: classes.dex */
class bl implements Runnable {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    final /* synthetic */ SearchTxtActivity f958a;

    bl(SearchTxtActivity searchTxtActivity) {
        this.f958a = searchTxtActivity;
    }

    @Override // java.lang.Runnable
    public void run() {
        this.f958a.z.sendEmptyMessage(0);
    }
}
