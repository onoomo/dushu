package cat.ereza.customactivityoncrash.activity;

import android.view.View;

/* JADX INFO: loaded from: classes.dex */
class b implements View.OnClickListener {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    final /* synthetic */ cat.ereza.customactivityoncrash.d f878a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    final /* synthetic */ DefaultErrorActivity f879b;

    b(DefaultErrorActivity defaultErrorActivity, cat.ereza.customactivityoncrash.d dVar) {
        this.f879b = defaultErrorActivity;
        this.f878a = dVar;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        cat.ereza.customactivityoncrash.a.a(this.f879b, this.f878a);
    }
}
