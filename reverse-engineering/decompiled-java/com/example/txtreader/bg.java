package com.example.txtreader;

import android.view.MotionEvent;
import android.view.View;

/* JADX INFO: loaded from: classes.dex */
class bg implements com.example.txtreader.ui.k {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    final /* synthetic */ bf f952a;

    bg(bf bfVar) {
        this.f952a = bfVar;
    }

    @Override // com.example.txtreader.ui.k
    public boolean a(View view, MotionEvent motionEvent) {
        if (this.f952a.f951a.j.getVisibility() != 0) {
            return false;
        }
        this.f952a.f951a.a(0L);
        return false;
    }
}
