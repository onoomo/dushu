package com.example.txtreader;

import android.app.Activity;
import android.os.Handler;
import android.os.Message;
import android.view.animation.TranslateAnimation;
import java.lang.ref.WeakReference;

/* JADX INFO: loaded from: classes.dex */
class bm extends Handler {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    private final WeakReference f959a;

    public bm(Activity activity) {
        this.f959a = new WeakReference(activity);
    }

    @Override // android.os.Handler
    public void handleMessage(Message message) {
        super.handleMessage(message);
        SearchTxtActivity searchTxtActivity = (SearchTxtActivity) this.f959a.get();
        if (message.what == 0) {
            TranslateAnimation translateAnimation = new TranslateAnimation(0.0f, -100.0f, 0.0f, 0.0f);
            translateAnimation.setDuration(200L);
            searchTxtActivity.j.startAnimation(translateAnimation);
            searchTxtActivity.j.setVisibility(8);
            if (searchTxtActivity.o.getVisibility() == 0) {
                searchTxtActivity.o.setVisibility(8);
            }
            removeCallbacks(searchTxtActivity.r);
            searchTxtActivity.r = null;
        }
    }
}
