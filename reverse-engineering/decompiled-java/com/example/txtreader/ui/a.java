package com.example.txtreader.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.SeekBar;
import android.widget.TextView;
import com.example.txtreader.R;
import java.io.File;

/* JADX INFO: loaded from: classes.dex */
public class a extends PopupWindow {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final SeekBar f997a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final TextView f998b;
    public final TextView c;
    public final TextView d;
    public final TextView e;
    public final TextView f;
    public final TextView g;
    public final TextView h;
    public final TextView i;
    public final TextView j;
    public final LinearLayout k;
    public final LinearLayout l;
    public final TextView m;
    private final String[] n;
    private final String[] o;
    private final Context p;
    private View.OnClickListener q;

    public a(Context context, View.OnClickListener onClickListener, SeekBar.OnSeekBarChangeListener onSeekBarChangeListener) {
        View viewInflate = ((LayoutInflater) context.getSystemService("layout_inflater")).inflate(R.layout.a6, (ViewGroup) null);
        this.p = context;
        this.f997a = (SeekBar) viewInflate.findViewById(R.id.cz);
        this.f997a.setMax(100);
        this.c = (TextView) viewInflate.findViewById(R.id.cw);
        this.f998b = (TextView) viewInflate.findViewById(R.id.cv);
        this.d = (TextView) viewInflate.findViewById(R.id.cy);
        this.d.setTag(1);
        this.e = (TextView) viewInflate.findViewById(R.id.d0);
        this.h = (TextView) viewInflate.findViewById(R.id.da);
        this.j = (TextView) viewInflate.findViewById(R.id.cu);
        this.m = (TextView) viewInflate.findViewById(R.id.cx);
        this.i = (TextView) viewInflate.findViewById(R.id.d8);
        this.l = (LinearLayout) viewInflate.findViewById(R.id.d1);
        this.f = (TextView) viewInflate.findViewById(R.id.d9);
        this.g = (TextView) viewInflate.findViewById(R.id.d_);
        this.k = (LinearLayout) viewInflate.findViewById(R.id.db);
        this.k.setTag(7);
        this.n = context.getResources().getStringArray(R.array.a);
        this.o = context.getResources().getStringArray(R.array.d);
        if (onSeekBarChangeListener != null) {
            this.f997a.setOnSeekBarChangeListener(onSeekBarChangeListener);
        }
        if (onClickListener != null) {
            this.q = onClickListener;
            this.c.setOnClickListener(onClickListener);
            this.f998b.setOnClickListener(onClickListener);
            this.d.setOnClickListener(onClickListener);
            this.e.setOnClickListener(onClickListener);
            this.f.setOnClickListener(onClickListener);
            this.g.setOnClickListener(onClickListener);
            this.h.setOnClickListener(onClickListener);
            this.j.setOnClickListener(onClickListener);
            this.m.setOnClickListener(onClickListener);
            this.i.setOnClickListener(onClickListener);
            for (int i = 1; i < this.l.getChildCount(); i++) {
                this.l.getChildAt(i).setOnClickListener(onClickListener);
            }
        }
        a();
        setContentView(viewInflate);
        setWidth(-1);
        setHeight(-2);
        setFocusable(true);
        setBackgroundDrawable(new ColorDrawable(-1342177280));
        setOutsideTouchable(true);
    }

    public void a() {
        this.k.removeAllViews();
        this.k.setGravity(17);
        for (String str : this.n) {
            ClickTextView clickTextView = new ClickTextView(this.p);
            clickTextView.setBackgroundColor(Color.parseColor(str));
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(com.example.txtreader.a.i.a(this.p, 28.0f), com.example.txtreader.a.i.a(this.p, 28.0f));
            layoutParams.rightMargin = com.example.txtreader.a.i.a(this.p, 5.0f);
            layoutParams.leftMargin = com.example.txtreader.a.i.a(this.p, 5.0f);
            if (this.q != null) {
                clickTextView.setOnClickListener(this.q);
            }
            this.k.addView(clickTextView, layoutParams);
        }
    }

    public void b() {
        this.k.removeAllViews();
        this.k.setGravity(17);
        for (String str : this.o) {
            ClickTextView clickTextView = new ClickTextView(this.p);
            clickTextView.setBackgroundColor(Color.parseColor(str));
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(com.example.txtreader.a.i.a(this.p, 28.0f), com.example.txtreader.a.i.a(this.p, 28.0f));
            layoutParams.rightMargin = com.example.txtreader.a.i.a(this.p, 8.0f);
            layoutParams.leftMargin = com.example.txtreader.a.i.a(this.p, 8.0f);
            if (this.q != null) {
                clickTextView.setOnClickListener(this.q);
            }
            this.k.addView(clickTextView, layoutParams);
        }
    }

    public void c() {
        this.k.removeAllViews();
        this.k.setGravity(8388611);
        File file = new File(com.example.txtreader.a.c.a() + "/txtReader/fonts");
        if ((file.exists() || file.mkdirs()) && file.isDirectory()) {
            File[] fileArrListFiles = file.listFiles();
            if (fileArrListFiles.length <= 0) {
                this.k.setGravity(17);
                ClickTextView clickTextView = new ClickTextView(this.p);
                clickTextView.setTextColor(-1);
                clickTextView.setText(Html.fromHtml(String.format(this.p.getResources().getString(R.string.bu), "/txtReader/fonts")));
                File file2 = new File("/txtReader/fonts");
                if (!file2.exists()) {
                    file2.mkdirs();
                }
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
                layoutParams.rightMargin = com.example.txtreader.a.i.a(this.p, 8.0f);
                layoutParams.leftMargin = com.example.txtreader.a.i.a(this.p, 8.0f);
                if (this.q != null) {
                    clickTextView.setOnClickListener(this.q);
                }
                this.k.addView(clickTextView, layoutParams);
                return;
            }
            if (fileArrListFiles.length < 7) {
                this.k.setGravity(17);
            }
            ClickTextView clickTextView2 = new ClickTextView(this.p);
            clickTextView2.setTextColor(-1);
            clickTextView2.setText(R.string.cf);
            LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-2, com.example.txtreader.a.i.a(this.p, 28.0f));
            layoutParams2.rightMargin = com.example.txtreader.a.i.a(this.p, 8.0f);
            layoutParams2.leftMargin = com.example.txtreader.a.i.a(this.p, 8.0f);
            if (this.q != null) {
                clickTextView2.setOnClickListener(this.q);
            }
            this.k.addView(clickTextView2, layoutParams2);
            for (File file3 : fileArrListFiles) {
                if (file3.getAbsolutePath().toLowerCase().endsWith(".ttf")) {
                    ClickTextView clickTextView3 = new ClickTextView(this.p);
                    clickTextView3.setTextColor(-1);
                    clickTextView3.setTypeface(Typeface.createFromFile(file3));
                    clickTextView3.setText(R.string.cf);
                    clickTextView3.setTag(file3.getAbsolutePath());
                    if (this.q != null) {
                        clickTextView3.setOnClickListener(this.q);
                    }
                    this.k.addView(clickTextView3, layoutParams2);
                }
            }
        }
    }
}
