package com.example.txtreader;

import android.content.ActivityNotFoundException;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.view.MenuItem;
import android.widget.Toast;
import java.util.Calendar;

/* JADX INFO: loaded from: classes.dex */
class p implements android.support.design.widget.aw {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    final /* synthetic */ MainActivity f989a;

    p(MainActivity mainActivity) {
        this.f989a = mainActivity;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // android.support.design.widget.aw
    public boolean a(MenuItem menuItem) {
        switch (menuItem.getItemId()) {
            case R.id.eh /* 2131558592 */:
                new android.support.v7.app.t(this.f989a.k, this.f989a.J.booleanValue() ? android.R.style.Theme.Holo.Dialog.NoActionBar : android.R.style.Theme.Holo.Light.Dialog.NoActionBar).b(R.string.y).a(R.string.bb, (DialogInterface.OnClickListener) null).b().show();
                return false;
            case R.id.ei /* 2131558593 */:
                com.example.txtreader.a.f.a("MainActivity", "thumb clicked");
                try {
                    Intent intent = new Intent("android.intent.action.VIEW", Uri.parse("market://details?id=" + this.f989a.getPackageName()));
                    intent.addFlags(268435456);
                    this.f989a.startActivity(intent);
                    break;
                } catch (ActivityNotFoundException e) {
                    Toast.makeText(this.f989a.k, R.string.bm, 1).show();
                }
                return false;
            case R.id.ej /* 2131558594 */:
                com.example.txtreader.a.f.a("MainActivity", "feedback clicked");
                String string = this.f989a.getResources().getString(R.string.bk);
                Toast.makeText(this.f989a.k, R.string.ah, 1).show();
                com.example.txtreader.a.k.a(string, this.f989a.k);
                try {
                    Intent intent2 = new Intent("android.intent.action.SENDTO");
                    intent2.setData(Uri.parse("mailto:" + string));
                    intent2.putExtra("android.intent.extra.SUBJECT", this.f989a.getResources().getString(R.string.b2));
                    this.f989a.startActivity(intent2);
                    break;
                } catch (ActivityNotFoundException e2) {
                    Toast.makeText(this.f989a.k, R.string.bm, 1).show();
                }
                return false;
            case R.id.ek /* 2131558595 */:
                this.f989a.startActivity(new Intent(this.f989a.k, (Class<?>) BookSettingActivity.class));
                return false;
            case R.id.el /* 2131558596 */:
                this.f989a.getSharedPreferences("reader_settings", 0).edit().putInt("time_mode", this.f989a.J.booleanValue() ? 1 : 2).putInt("last_time_mode_change_date", Calendar.getInstance().get(5)).commit();
                this.f989a.recreate();
                return false;
            default:
                return false;
        }
    }
}
