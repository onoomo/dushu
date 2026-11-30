package com.example.txtreader;

import android.view.animation.Animation;

/* JADX INFO: loaded from: classes.dex */
class f extends com.example.txtreader.model.a {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    final /* synthetic */ FileSelectActivity f963a;

    f(FileSelectActivity fileSelectActivity) {
        this.f963a = fileSelectActivity;
    }

    @Override // com.example.txtreader.model.a, android.view.animation.Animation.AnimationListener
    public void onAnimationEnd(Animation animation) {
        super.onAnimationEnd(animation);
        this.f963a.r.setVisibility(0);
    }
}
