package cat.ereza.customactivityoncrash.activity;

import android.content.DialogInterface;
import android.widget.Toast;
import cat.ereza.customactivityoncrash.j;

/* JADX INFO: loaded from: classes.dex */
class d implements DialogInterface.OnClickListener {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    final /* synthetic */ c f881a;

    d(c cVar) {
        this.f881a = cVar;
    }

    @Override // android.content.DialogInterface.OnClickListener
    public void onClick(DialogInterface dialogInterface, int i) {
        this.f881a.f880a.a();
        Toast.makeText(this.f881a.f880a, j.customactivityoncrash_error_activity_error_details_copied, 0).show();
    }
}
