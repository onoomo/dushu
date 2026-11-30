package cat.ereza.customactivityoncrash.activity;

import android.content.Intent;
import android.view.View;

/* JADX INFO: loaded from: classes.dex */
class a implements View.OnClickListener {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    final /* synthetic */ Class f876a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    final /* synthetic */ cat.ereza.customactivityoncrash.d f877b;
    final /* synthetic */ DefaultErrorActivity c;

    a(DefaultErrorActivity defaultErrorActivity, Class cls, cat.ereza.customactivityoncrash.d dVar) {
        this.c = defaultErrorActivity;
        this.f876a = cls;
        this.f877b = dVar;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        cat.ereza.customactivityoncrash.a.a(this.c, new Intent(this.c, (Class<?>) this.f876a), this.f877b);
    }
}
