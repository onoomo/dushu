package com.example.txtreader;

import android.content.DialogInterface;
import android.widget.Toast;
import java.io.File;

/* JADX INFO: renamed from: com.example.txtreader.r, reason: case insensitive filesystem */
/* JADX INFO: loaded from: classes.dex */
class DialogInterfaceOnClickListenerC0000r implements DialogInterface.OnClickListener {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    final /* synthetic */ int f991a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    final /* synthetic */ q f992b;

    DialogInterfaceOnClickListenerC0000r(q qVar, int i) {
        this.f992b = qVar;
        this.f991a = i;
    }

    @Override // android.content.DialogInterface.OnClickListener
    public void onClick(DialogInterface dialogInterface, int i) {
        com.example.txtreader.model.d dVar = (com.example.txtreader.model.d) this.f992b.f990a.l.get(this.f991a);
        this.f992b.f990a.l.remove(this.f991a);
        this.f992b.f990a.n.c(this.f991a);
        this.f992b.f990a.m.delete(com.example.txtreader.model.e.f981a, "book_path =? ", new String[]{dVar.b()});
        if (new File(dVar.b()).delete()) {
            Toast.makeText(this.f992b.f990a.k, R.string.b0, 0).show();
        } else {
            Toast.makeText(this.f992b.f990a.k, R.string.ay, 0).show();
        }
        this.f992b.f990a.m.delete(com.example.txtreader.model.g.f983a, "book_path =? ", new String[]{dVar.b()});
    }
}
