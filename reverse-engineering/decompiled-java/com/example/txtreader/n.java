package com.example.txtreader;

import android.os.AsyncTask;
import android.widget.Toast;

/* JADX INFO: loaded from: classes.dex */
class n extends AsyncTask {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    com.example.txtreader.ui.f f986a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    final /* synthetic */ m f987b;

    n(m mVar) {
        this.f987b = mVar;
    }

    @Override // android.os.AsyncTask
    protected Object doInBackground(Object[] objArr) {
        this.f987b.f972a.m.j();
        return null;
    }

    @Override // android.os.AsyncTask
    protected void onPostExecute(Object obj) {
        super.onPostExecute(obj);
        this.f986a.dismiss();
        Toast.makeText(this.f987b.f972a.k, R.string.b9, 1).show();
        this.f987b.f972a.m.e();
        if (this.f987b.f972a.m.a() != 0) {
            this.f987b.f972a.m.g();
            return;
        }
        this.f987b.f972a.s.setVisibility(0);
        if (this.f987b.f972a.r == null || this.f987b.f972a.r.getVisibility() != 0) {
            return;
        }
        this.f987b.f972a.r.setVisibility(8);
    }

    @Override // android.os.AsyncTask
    protected void onPreExecute() {
        super.onPreExecute();
        this.f986a = new com.example.txtreader.ui.f(this.f987b.f972a.k, R.style.fr);
        this.f986a.setCancelable(false);
        this.f986a.show();
    }
}
