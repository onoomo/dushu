package com.example.txtreader;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/* JADX INFO: loaded from: classes.dex */
class as extends BroadcastReceiver {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    final /* synthetic */ ReadActivity f936a;

    as(ReadActivity readActivity) {
        this.f936a = readActivity;
    }

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        if (this.f936a.q == null || !"android.intent.action.BATTERY_CHANGED".equals(intent.getAction())) {
            return;
        }
        this.f936a.q.b(intent.getIntExtra("level", 0));
        if (this.f936a.q.f976b != null) {
            this.f936a.q.m();
        }
    }
}
