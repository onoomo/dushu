package com.example.txtreader;

import android.widget.ListAdapter;
import android.widget.SimpleAdapter;

/* JADX INFO: loaded from: classes.dex */
class bf implements Runnable {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    final /* synthetic */ SearchTxtActivity f951a;

    bf(SearchTxtActivity searchTxtActivity) {
        this.f951a = searchTxtActivity;
    }

    @Override // java.lang.Runnable
    public void run() {
        if (this.f951a.n.size() == 0) {
            this.f951a.findViewById(R.id.c8).setVisibility(0);
            this.f951a.m();
        }
        this.f951a.k.setAdapter(this.f951a.l = new com.example.txtreader.ui.g(this.f951a.n, this.f951a.k, this.f951a));
        this.f951a.l.a(new bg(this));
        this.f951a.l.a(new bh(this));
        this.f951a.l.a(new bi(this));
        this.f951a.j.setAdapter((ListAdapter) new SimpleAdapter(this.f951a.getBaseContext(), this.f951a.p, R.layout.am, new String[]{"letter"}, new int[]{R.id.dq}));
        if (this.f951a.s == null || !this.f951a.s.isShowing()) {
            return;
        }
        this.f951a.s.dismiss();
    }
}
