package com.example.txtreader;

import android.app.Activity;
import android.os.Handler;
import android.os.Message;
import android.support.design.widget.Snackbar;
import java.lang.ref.WeakReference;

/* JADX INFO: loaded from: classes.dex */
class aw extends Handler {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    private final WeakReference f939a;

    public aw(Activity activity) {
        this.f939a = new WeakReference(activity);
    }

    @Override // android.os.Handler
    public void handleMessage(Message message) {
        super.handleMessage(message);
        ReadActivity readActivity = (ReadActivity) this.f939a.get();
        if (message.what == 1) {
            readActivity.E.setVisibility(8);
            readActivity.F.cancel();
        } else if (message.what == 2) {
            readActivity.y();
            Snackbar.a(readActivity.getWindow().getDecorView(), R.string.ch, 0).a();
        } else if (message.what == 3) {
            readActivity.y();
        }
    }
}
