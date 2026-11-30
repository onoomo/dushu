package com.example.txtreader;

import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

/* JADX INFO: loaded from: classes.dex */
class b implements com.example.txtreader.ui.h {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    final /* synthetic */ FileSelectActivity f944a;

    b(FileSelectActivity fileSelectActivity) {
        this.f944a = fileSelectActivity;
    }

    @Override // com.example.txtreader.ui.h
    public void onClick(View view, int i, Object obj) {
        if (this.f944a.m.f() == 1) {
            Toast.makeText(this.f944a.k, "请先退出批量模式", 1).show();
            return;
        }
        com.example.txtreader.model.c cVar = (com.example.txtreader.model.c) obj;
        this.f944a.o.add(Integer.valueOf(i));
        this.f944a.m.a(cVar.c);
        this.f944a.m.e();
        if (TextUtils.isEmpty(cVar.f977a)) {
            return;
        }
        this.f944a.f().a(cVar.f977a);
    }
}
