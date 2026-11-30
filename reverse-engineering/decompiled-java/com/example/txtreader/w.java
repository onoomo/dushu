package com.example.txtreader;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.view.View;
import android.widget.RadioGroup;
import android.widget.Toast;

/* JADX INFO: loaded from: classes.dex */
class w implements View.OnClickListener {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    final /* synthetic */ android.support.v7.app.s f1005a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    final /* synthetic */ RadioGroup f1006b;
    final /* synthetic */ MainActivity c;

    w(MainActivity mainActivity, android.support.v7.app.s sVar, RadioGroup radioGroup) {
        this.c = mainActivity;
        this.f1005a = sVar;
        this.f1006b = radioGroup;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        if (view.getId() == R.id.e_) {
            this.f1005a.dismiss();
            return;
        }
        if (this.f1006b.getCheckedRadioButtonId() != R.id.e8) {
            if (this.c.F) {
                Toast.makeText(this.c.k, R.string.v, 1).show();
            } else {
                try {
                    this.c.startActivityForResult(new Intent(this.c, (Class<?>) FileSelectActivity.class), 4);
                } catch (ActivityNotFoundException e) {
                    com.example.txtreader.a.f.c("MainActivity", e.getMessage());
                    Toast.makeText(this.c.k, R.string.bm, 1).show();
                }
            }
        } else if (this.c.F) {
            Toast.makeText(this.c.k, R.string.v, 1).show();
        } else {
            this.c.startActivityForResult(new Intent(this.c.k, (Class<?>) SearchTxtActivity.class), 1);
        }
        this.f1005a.dismiss();
    }
}
