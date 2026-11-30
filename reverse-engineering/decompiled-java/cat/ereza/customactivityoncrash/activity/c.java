package cat.ereza.customactivityoncrash.activity;

import android.R;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.view.View;
import android.widget.TextView;
import cat.ereza.customactivityoncrash.f;
import cat.ereza.customactivityoncrash.j;

/* JADX INFO: loaded from: classes.dex */
class c implements View.OnClickListener {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    final /* synthetic */ DefaultErrorActivity f880a;

    c(DefaultErrorActivity defaultErrorActivity) {
        this.f880a = defaultErrorActivity;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        ((TextView) new AlertDialog.Builder(this.f880a).setTitle(j.customactivityoncrash_error_activity_error_details_title).setMessage(cat.ereza.customactivityoncrash.a.a(this.f880a, this.f880a.getIntent())).setPositiveButton(j.customactivityoncrash_error_activity_error_details_close, (DialogInterface.OnClickListener) null).setNeutralButton(j.customactivityoncrash_error_activity_error_details_copy, new d(this)).show().findViewById(R.id.message)).setTextSize(0, this.f880a.getResources().getDimension(f.customactivityoncrash_error_activity_error_details_text_size));
    }
}
