package com.example.txtreader;

import android.app.Activity;
import android.graphics.Typeface;
import android.os.AsyncTask;
import android.os.Build;
import java.io.File;

/* JADX INFO: loaded from: classes.dex */
class ak extends AsyncTask {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    com.example.txtreader.ui.f f926a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    final /* synthetic */ ReadActivity f927b;

    ak(ReadActivity readActivity) {
        this.f927b = readActivity;
    }

    @Override // android.os.AsyncTask
    protected Object doInBackground(Object[] objArr) {
        this.f927b.m();
        this.f927b.k();
        return null;
    }

    @Override // android.os.AsyncTask
    protected void onPostExecute(Object obj) {
        super.onPostExecute(obj);
        if (this.f927b.O) {
            this.f927b.x.m.setText(R.string.c7);
        }
        if (this.f927b.A) {
            this.f927b.x.f998b.setBackgroundResource(R.drawable.bs);
        } else if (this.f927b.N) {
            com.example.txtreader.a.h.a(this.f927b, this.f927b.z);
        }
        if (this.f927b.G != null && new File(this.f927b.G).exists()) {
            this.f927b.q.a(Typeface.createFromFile(this.f927b.G));
        }
        if (Build.VERSION.SDK_INT >= 21) {
            com.example.txtreader.ui.e.a(this.f927b, this.f927b.q.e());
        } else {
            com.example.txtreader.ui.e.a((Activity) this.f927b);
        }
        this.f927b.q.m();
        this.f927b.x.f997a.setProgress((int) this.f927b.s);
        this.f927b.E();
        this.f926a.dismiss();
        if (this.f927b.D) {
            this.f927b.D = false;
        }
    }

    @Override // android.os.AsyncTask
    protected void onPreExecute() {
        super.onPreExecute();
        this.f926a = new com.example.txtreader.ui.f(this.f927b.r, R.style.fr);
        this.f926a.setCancelable(false);
        this.f926a.show();
    }
}
