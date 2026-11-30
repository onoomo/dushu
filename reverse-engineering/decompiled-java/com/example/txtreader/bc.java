package com.example.txtreader;

import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.dt;
import android.view.animation.TranslateAnimation;

/* JADX INFO: loaded from: classes.dex */
class bc extends dt {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    final /* synthetic */ SearchTxtActivity f948a;

    bc(SearchTxtActivity searchTxtActivity) {
        this.f948a = searchTxtActivity;
    }

    @Override // android.support.v7.widget.dt
    public void a(RecyclerView recyclerView, int i, int i2) {
        super.a(recyclerView, i, i2);
        if (this.f948a.j.getVisibility() == 8) {
            TranslateAnimation translateAnimation = new TranslateAnimation(-100.0f, 0.0f, 0.0f, 0.0f);
            translateAnimation.setDuration(200L);
            this.f948a.j.startAnimation(translateAnimation);
            this.f948a.j.setVisibility(0);
            this.f948a.a(3000L);
        }
    }
}
