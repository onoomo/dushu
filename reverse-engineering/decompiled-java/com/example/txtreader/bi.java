package com.example.txtreader;

import android.os.Looper;

/* JADX INFO: loaded from: classes.dex */
class bi implements com.example.txtreader.ui.j {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    final /* synthetic */ bf f954a;

    bi(bf bfVar) {
        this.f954a = bfVar;
    }

    @Override // com.example.txtreader.ui.j
    public void a() {
        this.f954a.f951a.findViewById(R.id.c8).setVisibility(0);
        this.f954a.f951a.m();
    }

    @Override // com.example.txtreader.ui.j
    public void a(String str) {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            this.f954a.f951a.runOnUiThread(new bj(this, str));
        } else {
            this.f954a.f951a.a(str);
        }
    }

    @Override // com.example.txtreader.ui.j
    public boolean a(int i) {
        return false;
    }
}
