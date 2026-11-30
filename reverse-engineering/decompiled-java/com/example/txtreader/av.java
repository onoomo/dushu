package com.example.txtreader;

import android.support.v7.widget.ef;
import android.view.View;
import android.widget.TextView;

/* JADX INFO: loaded from: classes.dex */
class av extends ef {
    TextView l;
    final /* synthetic */ at m;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public av(at atVar, View view) {
        super(view);
        this.m = atVar;
        this.l = (TextView) view.findViewById(R.id.dq);
        this.l.setTextSize(17.0f);
        this.l.setPadding(com.example.txtreader.a.i.a(atVar.f937a.r, 3.0f), 0, com.example.txtreader.a.i.a(atVar.f937a.r, 3.0f), 0);
        this.l.setGravity(8388611);
    }
}
