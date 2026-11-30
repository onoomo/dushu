package com.example.txtreader;

import android.content.DialogInterface;
import android.widget.RadioGroup;

/* JADX INFO: loaded from: classes.dex */
class x implements DialogInterface.OnDismissListener {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    final /* synthetic */ RadioGroup f1007a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    final /* synthetic */ MainActivity f1008b;

    x(MainActivity mainActivity, RadioGroup radioGroup) {
        this.f1008b = mainActivity;
        this.f1007a = radioGroup;
    }

    @Override // android.content.DialogInterface.OnDismissListener
    public void onDismiss(DialogInterface dialogInterface) {
        this.f1008b.A.edit().putInt("import_mode", this.f1007a.getCheckedRadioButtonId() == R.id.e8 ? 0 : 1).commit();
    }
}
