package cat.ereza.customactivityoncrash.activity;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import cat.ereza.customactivityoncrash.h;
import cat.ereza.customactivityoncrash.i;
import cat.ereza.customactivityoncrash.j;

/* JADX INFO: loaded from: classes.dex */
public final class DefaultErrorActivity extends Activity {
    /* JADX INFO: Access modifiers changed from: private */
    public void a() {
        String strA = cat.ereza.customactivityoncrash.a.a(this, getIntent());
        if (Build.VERSION.SDK_INT >= 11) {
            ((ClipboardManager) getSystemService("clipboard")).setPrimaryClip(ClipData.newPlainText(getString(j.customactivityoncrash_error_activity_error_details_clipboard_label), strA));
        } else {
            ((android.text.ClipboardManager) getSystemService("clipboard")).setText(strA);
        }
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(i.customactivityoncrash_default_error_activity);
        Button button = (Button) findViewById(h.customactivityoncrash_error_activity_restart_button);
        Class clsD = cat.ereza.customactivityoncrash.a.d(getIntent());
        cat.ereza.customactivityoncrash.d dVarE = cat.ereza.customactivityoncrash.a.e(getIntent());
        if (clsD != null) {
            button.setText(j.customactivityoncrash_error_activity_restart_app);
            button.setOnClickListener(new a(this, clsD, dVarE));
        } else {
            button.setOnClickListener(new b(this, dVarE));
        }
        Button button2 = (Button) findViewById(h.customactivityoncrash_error_activity_more_info_button);
        if (cat.ereza.customactivityoncrash.a.a(getIntent())) {
            button2.setOnClickListener(new c(this));
        } else {
            button2.setVisibility(8);
        }
        int iB = cat.ereza.customactivityoncrash.a.b(getIntent());
        ImageView imageView = (ImageView) findViewById(h.customactivityoncrash_error_activity_image);
        if (Build.VERSION.SDK_INT >= 21) {
            imageView.setImageDrawable(getResources().getDrawable(iB, getTheme()));
        } else {
            imageView.setImageDrawable(getResources().getDrawable(iB));
        }
    }
}
