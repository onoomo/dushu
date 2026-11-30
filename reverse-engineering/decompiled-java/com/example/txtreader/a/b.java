package com.example.txtreader.a;

import android.content.ContentResolver;
import android.content.ContentValues;

/* JADX INFO: loaded from: classes.dex */
final class b implements Runnable {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    final /* synthetic */ com.example.txtreader.model.d f910a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    final /* synthetic */ ContentResolver f911b;

    b(com.example.txtreader.model.d dVar, ContentResolver contentResolver) {
        this.f910a = dVar;
        this.f911b = contentResolver;
    }

    @Override // java.lang.Runnable
    public void run() {
        try {
            String strA = new com.example.txtreader.model.b().a(this.f910a.b()).a();
            if (strA.equals("")) {
                return;
            }
            ContentValues contentValues = new ContentValues();
            contentValues.put("book_chapters", strA);
            this.f911b.update(com.example.txtreader.model.e.f981a, contentValues, "book_path = ?", new String[]{this.f910a.b()});
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
