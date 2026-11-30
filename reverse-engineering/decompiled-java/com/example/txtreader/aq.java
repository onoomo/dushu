package com.example.txtreader;

import android.view.animation.Animation;

/* JADX INFO: loaded from: classes.dex */
class aq extends com.example.txtreader.model.a {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    final /* synthetic */ ReadActivity f934a;

    aq(ReadActivity readActivity) {
        this.f934a = readActivity;
    }

    @Override // com.example.txtreader.model.a, android.view.animation.Animation.AnimationListener
    public void onAnimationEnd(Animation animation) {
        this.f934a.C();
        this.f934a.C = true;
    }
}
