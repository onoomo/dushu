package com.example.txtreader;

import java.util.TimerTask;

/* JADX INFO: loaded from: classes.dex */
class am extends TimerTask {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    final /* synthetic */ ReadActivity f929a;

    am(ReadActivity readActivity) {
        this.f929a = readActivity;
    }

    @Override // java.util.TimerTask, java.lang.Runnable
    public void run() {
        if (System.currentTimeMillis() - this.f929a.L >= 480000) {
            this.f929a.Z.sendEmptyMessage(3);
            this.f929a.an = false;
            com.example.txtreader.a.f.b("ReadActivity", "quit keep screen on");
        }
    }
}
