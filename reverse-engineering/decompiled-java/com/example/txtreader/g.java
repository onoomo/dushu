package com.example.txtreader;

import java.text.Collator;
import java.util.Comparator;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
class g implements Comparator {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    Collator f964a = Collator.getInstance(Locale.CHINA);

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    final /* synthetic */ FileSelectActivity f965b;

    g(FileSelectActivity fileSelectActivity) {
        this.f965b = fileSelectActivity;
    }

    @Override // java.util.Comparator
    public int compare(Object obj, Object obj2) {
        if ((obj instanceof com.example.txtreader.model.d) && (obj2 instanceof com.example.txtreader.model.d)) {
            return this.f964a.compare(((com.example.txtreader.model.d) obj).a(), ((com.example.txtreader.model.d) obj2).a());
        }
        if ((obj instanceof com.example.txtreader.model.c) && (obj2 instanceof com.example.txtreader.model.c)) {
            return this.f964a.compare(((com.example.txtreader.model.c) obj).f977a, ((com.example.txtreader.model.c) obj2).f977a);
        }
        return 0;
    }
}
