package com.example.txtreader;

import android.content.Intent;
import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.ef;

/* JADX INFO: loaded from: classes.dex */
class q extends com.example.txtreader.ui.b {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    final /* synthetic */ MainActivity f990a;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    q(MainActivity mainActivity, RecyclerView recyclerView) {
        super(recyclerView);
        this.f990a = mainActivity;
    }

    @Override // com.example.txtreader.ui.b
    public void a(ef efVar) {
        Intent intent = new Intent(this.f990a.k, (Class<?>) ReadActivity.class);
        com.example.txtreader.model.d dVar = (com.example.txtreader.model.d) this.f990a.l.get(efVar.d());
        intent.putExtra("txt_info", dVar);
        this.f990a.startActivityForResult(intent, 2);
        this.f990a.l.remove(dVar);
        this.f990a.l.add(0, dVar);
        this.f990a.n.a(efVar.d(), 0);
        this.f990a.j.a(0);
    }

    @Override // com.example.txtreader.ui.b
    public void b(ef efVar) {
        this.f990a.K.vibrate(50L);
        int iD = efVar.d();
        new android.support.v7.app.t(this.f990a.k, this.f990a.J.booleanValue() ? android.R.style.Theme.Holo.Dialog.NoActionBar : android.R.style.Theme.Holo.Light.Dialog.NoActionBar).a(R.string.ax).a(R.string.av, new s(this, iD)).b(android.R.string.no, null).c(R.string.az, new DialogInterfaceOnClickListenerC0000r(this, iD)).c();
    }
}
