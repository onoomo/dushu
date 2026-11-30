package com.example.txtreader;

import android.os.AsyncTask;
import android.widget.Toast;

/* JADX INFO: loaded from: classes.dex */
class ay extends AsyncTask {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    com.example.txtreader.ui.f f941a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    final /* synthetic */ ax f942b;

    ay(ax axVar) {
        this.f942b = axVar;
    }

    @Override // android.os.AsyncTask
    protected Object doInBackground(Object[] objArr) {
        this.f942b.f940a.l.k();
        return null;
    }

    @Override // android.os.AsyncTask
    protected void onPostExecute(Object obj) {
        super.onPostExecute(obj);
        this.f941a.dismiss();
        Toast.makeText(this.f942b.f940a, R.string.b1, 1).show();
        this.f942b.f940a.l.e();
        if (this.f942b.f940a.l.a() == 0) {
            this.f942b.f940a.findViewById(R.id.c8).setVisibility(0);
            this.f942b.f940a.m();
        }
    }

    @Override // android.os.AsyncTask
    protected void onPreExecute() {
        super.onPreExecute();
        this.f941a = new com.example.txtreader.ui.f(this.f942b.f940a, R.style.fr);
        this.f941a.setCancelable(false);
        this.f941a.show();
    }
}
