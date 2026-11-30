package com.example.txtreader;

import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
class h implements Runnable {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    final /* synthetic */ FileSelectActivity f966a;

    h(FileSelectActivity fileSelectActivity) {
        this.f966a = fileSelectActivity;
    }

    @Override // java.lang.Runnable
    public void run() {
        if (this.f966a.l.size() == 1) {
            this.f966a.l = ((com.example.txtreader.model.c) this.f966a.l.get(0)).c;
            if (((com.example.txtreader.model.c) this.f966a.l.get(0)).f978b != null) {
                this.f966a.f().a(((com.example.txtreader.model.c) this.f966a.l.get(0)).f978b);
            }
        } else {
            this.f966a.f().a("sdcard");
        }
        ArrayList arrayList = new ArrayList(this.f966a.l);
        this.f966a.j.setAdapter(this.f966a.m = new com.example.txtreader.ui.g(arrayList, this.f966a.j, this.f966a.k, this.f966a.t));
        this.f966a.m.a(new i(this));
        this.f966a.m.a(new j(this));
        if (this.f966a.m.a() == 0) {
            this.f966a.s.setVisibility(0);
        }
        if (this.f966a.v == null || !this.f966a.v.isShowing()) {
            return;
        }
        this.f966a.v.dismiss();
    }
}
