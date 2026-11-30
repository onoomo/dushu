package com.example.txtreader;

import android.os.AsyncTask;
import android.widget.Toast;

/* JADX INFO: loaded from: classes.dex */
class l extends AsyncTask {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    com.example.txtreader.ui.f f970a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    final /* synthetic */ k f971b;

    l(k kVar) {
        this.f971b = kVar;
    }

    @Override // android.os.AsyncTask
    protected Object doInBackground(Object[] objArr) {
        this.f971b.f969a.m.k();
        return null;
    }

    @Override // android.os.AsyncTask
    protected void onPostExecute(Object obj) {
        super.onPostExecute(obj);
        this.f970a.dismiss();
        Toast.makeText(this.f971b.f969a.k, R.string.b1, 1).show();
        this.f971b.f969a.m.e();
        if (this.f971b.f969a.m.a() != 0) {
            this.f971b.f969a.m.g();
            return;
        }
        this.f971b.f969a.s.setVisibility(0);
        if (this.f971b.f969a.r == null || this.f971b.f969a.r.getVisibility() != 0) {
            return;
        }
        this.f971b.f969a.r.setVisibility(8);
    }

    @Override // android.os.AsyncTask
    protected void onPreExecute() {
        super.onPreExecute();
        this.f970a = new com.example.txtreader.ui.f(this.f971b.f969a.k, R.style.fr);
        this.f970a.setCancelable(false);
        this.f970a.show();
    }
}
