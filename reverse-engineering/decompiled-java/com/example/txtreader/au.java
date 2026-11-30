package com.example.txtreader;

import android.view.View;

/* JADX INFO: loaded from: classes.dex */
class au implements View.OnClickListener {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    final /* synthetic */ at f938a;

    au(at atVar) {
        this.f938a = atVar;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        this.f938a.f937a.q.a(Long.parseLong((String) view.getTag()));
        this.f938a.f937a.y = true;
        this.f938a.f937a.x.f997a.setProgress((int) this.f938a.f937a.q.k());
    }
}
