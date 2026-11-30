package com.example.txtreader;

import android.os.AsyncTask;
import android.widget.Toast;

/* JADX INFO: loaded from: classes.dex */
class ba extends AsyncTask {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    com.example.txtreader.ui.f f945a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    final /* synthetic */ az f946b;

    ba(az azVar) {
        this.f946b = azVar;
    }

    @Override // android.os.AsyncTask
    protected Object doInBackground(Object[] objArr) {
        this.f946b.f943a.l.j();
        return null;
    }

    @Override // android.os.AsyncTask
    protected void onPostExecute(Object obj) {
        super.onPostExecute(obj);
        this.f945a.dismiss();
        Toast.makeText(this.f946b.f943a, R.string.b9, 1).show();
        this.f946b.f943a.l.e();
        if (this.f946b.f943a.l.a() == 0) {
            this.f946b.f943a.findViewById(R.id.c8).setVisibility(0);
            this.f946b.f943a.m();
        }
    }

    @Override // android.os.AsyncTask
    protected void onPreExecute() {
        super.onPreExecute();
        this.f945a = new com.example.txtreader.ui.f(this.f946b.f943a, R.style.fr);
        this.f945a.setCancelable(false);
        this.f945a.show();
    }
}
