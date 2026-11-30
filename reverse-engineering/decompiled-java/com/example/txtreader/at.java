package com.example.txtreader;

import android.graphics.Typeface;
import android.support.v7.widget.df;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import java.io.File;

/* JADX INFO: loaded from: classes.dex */
class at extends df {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    final /* synthetic */ ReadActivity f937a;

    at(ReadActivity readActivity) {
        this.f937a = readActivity;
    }

    @Override // android.support.v7.widget.df
    public int a() {
        return this.f937a.I.size();
    }

    @Override // android.support.v7.widget.df
    /* JADX INFO: renamed from: a, reason: merged with bridge method [inline-methods] */
    public av b(ViewGroup viewGroup, int i) {
        return new av(this, LayoutInflater.from(this.f937a.r).inflate(R.layout.am, viewGroup, false));
    }

    @Override // android.support.v7.widget.df
    public void a(av avVar, int i) {
        avVar.l.setText(((String[]) this.f937a.I.get(i))[0]);
        if (this.f937a.G != null && new File(this.f937a.G).exists()) {
            avVar.l.setTypeface(Typeface.createFromFile(this.f937a.G));
        }
        avVar.l.setTag(((String[]) this.f937a.I.get(i))[1]);
        avVar.l.setOnClickListener(new au(this));
    }
}
