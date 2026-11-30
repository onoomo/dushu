package com.example.txtreader;

import android.support.v7.widget.df;
import android.view.LayoutInflater;
import android.view.ViewGroup;

/* JADX INFO: loaded from: classes.dex */
class ai extends df {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    final /* synthetic */ MainActivity f925a;

    ai(MainActivity mainActivity) {
        this.f925a = mainActivity;
    }

    @Override // android.support.v7.widget.df
    public int a() {
        return this.f925a.l.size();
    }

    @Override // android.support.v7.widget.df
    /* JADX INFO: renamed from: a, reason: merged with bridge method [inline-methods] */
    public aj b(ViewGroup viewGroup, int i) {
        return new aj(this, LayoutInflater.from(this.f925a.k).inflate(R.layout.a4, viewGroup, false));
    }

    @Override // android.support.v7.widget.df
    public void a(aj ajVar, int i) {
        com.example.txtreader.model.d dVar = (com.example.txtreader.model.d) this.f925a.l.get(i);
        ajVar.l.setText(dVar.a());
        ajVar.n.setText(dVar.g());
        ajVar.m.setText("阅读至 " + dVar.f() + "%");
    }
}
