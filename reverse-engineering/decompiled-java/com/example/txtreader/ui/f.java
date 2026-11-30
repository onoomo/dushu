package com.example.txtreader.ui;

import android.app.ProgressDialog;
import android.content.Context;
import android.os.Bundle;
import com.example.txtreader.R;

/* JADX INFO: loaded from: classes.dex */
public class f extends ProgressDialog {
    public f(Context context, int i) {
        super(context, i);
    }

    @Override // android.app.ProgressDialog, android.app.AlertDialog, android.app.Dialog
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.a9);
    }
}
