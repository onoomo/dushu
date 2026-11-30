package com.example.txtreader;

import android.content.ContentValues;
import android.content.DialogInterface;

/* JADX INFO: loaded from: classes.dex */
class s implements DialogInterface.OnClickListener {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    final /* synthetic */ int f993a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    final /* synthetic */ q f994b;

    s(q qVar, int i) {
        this.f994b = qVar;
        this.f993a = i;
    }

    @Override // android.content.DialogInterface.OnClickListener
    public void onClick(DialogInterface dialogInterface, int i) {
        com.example.txtreader.model.d dVar = (com.example.txtreader.model.d) this.f994b.f990a.l.get(this.f993a);
        this.f994b.f990a.l.remove(this.f993a);
        this.f994b.f990a.n.c(this.f993a);
        this.f994b.f990a.m.delete(com.example.txtreader.model.e.f981a, "book_path =? ", new String[]{dVar.b()});
        ContentValues contentValues = new ContentValues();
        contentValues.put("if_opened", (Integer) 0);
        this.f994b.f990a.m.update(com.example.txtreader.model.g.f983a, contentValues, "book_path =? ", new String[]{dVar.b()});
    }
}
