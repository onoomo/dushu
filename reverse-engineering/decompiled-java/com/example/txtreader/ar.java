package com.example.txtreader;

import java.util.TimerTask;

/* JADX INFO: loaded from: classes.dex */
class ar extends TimerTask {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    final /* synthetic */ ReadActivity f935a;

    ar(ReadActivity readActivity) {
        this.f935a = readActivity;
    }

    @Override // java.util.TimerTask, java.lang.Runnable
    public void run() {
        this.f935a.Z.sendEmptyMessage(1);
    }
}
