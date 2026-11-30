package com.example.txtreader.ui;

import android.support.v4.view.q;
import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.ds;
import android.support.v7.widget.ef;
import android.view.MotionEvent;

/* JADX INFO: loaded from: classes.dex */
public abstract class b implements ds {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    private q f999a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    private RecyclerView f1000b;

    public b(RecyclerView recyclerView) {
        this.f1000b = recyclerView;
        this.f999a = new q(recyclerView.getContext(), new d(this));
    }

    public abstract void a(ef efVar);

    @Override // android.support.v7.widget.ds
    public void a(boolean z) {
    }

    @Override // android.support.v7.widget.ds
    public boolean a(RecyclerView recyclerView, MotionEvent motionEvent) {
        this.f999a.a(motionEvent);
        return false;
    }

    @Override // android.support.v7.widget.ds
    public void b(RecyclerView recyclerView, MotionEvent motionEvent) {
        this.f999a.a(motionEvent);
    }

    public abstract void b(ef efVar);
}
