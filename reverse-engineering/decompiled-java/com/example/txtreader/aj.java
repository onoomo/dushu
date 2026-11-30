package com.example.txtreader;

import android.support.v7.widget.ef;
import android.view.View;
import android.widget.TextView;

/* JADX INFO: loaded from: classes.dex */
class aj extends ef {
    TextView l;
    TextView m;
    TextView n;
    final /* synthetic */ ai o;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public aj(ai aiVar, View view) {
        super(view);
        this.o = aiVar;
        this.l = (TextView) view.findViewById(R.id.co);
        this.m = (TextView) view.findViewById(R.id.cp);
        this.n = (TextView) view.findViewById(R.id.cq);
    }
}
