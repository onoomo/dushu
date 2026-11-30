package com.example.txtreader;

import android.view.animation.Animation;

/* JADX INFO: loaded from: classes.dex */
class bk extends com.example.txtreader.model.a {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    final /* synthetic */ SearchTxtActivity f957a;

    bk(SearchTxtActivity searchTxtActivity) {
        this.f957a = searchTxtActivity;
    }

    @Override // com.example.txtreader.model.a, android.view.animation.Animation.AnimationListener
    public void onAnimationEnd(Animation animation) {
        super.onAnimationEnd(animation);
        this.f957a.u.setVisibility(0);
    }
}
