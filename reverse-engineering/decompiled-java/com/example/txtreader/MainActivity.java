package com.example.txtreader;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.os.Build;
import android.os.Bundle;
import android.os.Vibrator;
import android.support.design.widget.AppBarLayout;
import android.support.design.widget.FloatingActionButton;
import android.support.design.widget.NavigationView;
import android.support.v4.widget.DrawerLayout;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.Toolbar;
import android.support.v7.widget.by;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.io.FileFilter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes.dex */
public class MainActivity extends AppCompatActivity implements android.support.design.widget.i, View.OnClickListener, View.OnFocusChangeListener, View.OnTouchListener, ViewTreeObserver.OnGlobalLayoutListener {
    private SharedPreferences A;
    private boolean B = false;
    private final int C = 100;
    private boolean D = false;
    private final int E = 101;
    private boolean F = false;
    private boolean G = false;
    private int H;
    private String I;
    private Boolean J;
    private Vibrator K;
    private float L;
    private float M;
    private float N;
    private float O;
    private RecyclerView j;
    private Context k;
    private List l;
    private ContentResolver m;
    private ai n;
    private int o;
    private FloatingActionButton p;
    private ImageView q;
    private EditText r;
    private Toolbar s;
    private DrawerLayout t;
    private NavigationView u;
    private ImageButton v;
    private TextView w;
    private AppBarLayout x;
    private String y;
    private Bitmap z;

    private void a(File file, String str) {
        String name = file.getName();
        String strSubstring = name.substring(0, name.length() - 4);
        com.example.txtreader.model.d dVar = new com.example.txtreader.model.d(strSubstring, file.getAbsolutePath(), file.length(), new SimpleDateFormat(getString(R.string.at), Locale.getDefault()).format(Long.valueOf(file.lastModified())), "");
        dVar.i(str);
        dVar.h(file.getParent().replace(str, "").replaceFirst("/", ""));
        dVar.d(com.example.txtreader.a.k.a(strSubstring).toUpperCase());
        ContentValues contentValues = new ContentValues();
        contentValues.put("book_path", dVar.b());
        contentValues.put("book_name", dVar.a());
        contentValues.put("book_length", Long.valueOf(dVar.c()));
        contentValues.put("book_name_firstletter", dVar.e());
        contentValues.put("last_modify_time", dVar.d());
        contentValues.put("parent_path", dVar.j());
        contentValues.put("sd_root", dVar.k());
        if (this.m.insert(com.example.txtreader.model.g.f983a, contentValues) != null) {
            com.example.txtreader.a.f.b("MainActivity", "add " + file.getPath() + " to allBookList sdroot = " + dVar.k() + "  parent_path = " + (dVar.j() == null ? "" : dVar.j()));
        } else {
            com.example.txtreader.a.f.b("MainActivity", "add " + file.getPath() + " to allBookList error");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void a(File file, String str, FileFilter fileFilter) {
        File[] fileArrListFiles;
        if (file != null) {
            if (!file.isFile()) {
                if (!file.isDirectory() || (fileArrListFiles = file.listFiles(fileFilter)) == null || fileArrListFiles.length == 0) {
                    return;
                }
                for (File file2 : fileArrListFiles) {
                    a(file2, str, fileFilter);
                }
                return;
            }
            if (!file.getName().toLowerCase().endsWith(".txt") || file.length() == 0) {
                return;
            }
            if (this.B) {
                a(file, str);
                return;
            }
            Cursor cursorQuery = this.m.query(com.example.txtreader.model.g.f983a, null, "book_path = ? ", new String[]{file.getPath()}, null);
            if (cursorQuery == null || !cursorQuery.moveToNext()) {
                a(file, str);
            }
            if (cursorQuery != null) {
                cursorQuery.close();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void j() {
        Cursor cursorQuery = this.m.query(com.example.txtreader.model.g.f983a, new String[]{"book_path"}, null, null, null);
        if (cursorQuery != null) {
            while (cursorQuery.moveToNext()) {
                String string = cursorQuery.getString(0);
                if (!new File(string).exists() && this.m.delete(com.example.txtreader.model.g.f983a, "book_path = ? ", new String[]{string}) != -1) {
                    com.example.txtreader.a.f.b("MainActivity", "delete inexistent book " + string);
                }
            }
            cursorQuery.close();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void k() {
        if (!com.example.txtreader.a.j.a()) {
            runOnUiThread(new af(this));
            finish();
        }
        String[] strArrA = com.example.txtreader.a.j.a(this.k);
        com.example.txtreader.a.f.c("MainActivity", System.currentTimeMillis() + " start finding txt files");
        FileFilter fileFilterL = l();
        for (String str : strArrA) {
            File file = new File(str);
            if (file.isDirectory()) {
                new Thread(new ag(this, file, fileFilterL, str)).start();
            }
        }
    }

    private FileFilter l() {
        String[] stringArray = this.k.getResources().getStringArray(R.array.c);
        return new ah(this, Pattern.compile("[^\\u4e00-\\u9fa5]+"), this.k.getResources().getStringArray(R.array.b), stringArray);
    }

    private void m() {
        a(this.s);
        f().a(true);
        f().a("");
        p();
        String string = this.A.getString("main_top_text", null);
        if (string != null) {
            this.r.setText(string);
        }
        if (Build.VERSION.SDK_INT < 19 || Build.VERSION.SDK_INT >= 21) {
            return;
        }
        findViewById(R.id.ce).setFitsSystemWindows(false);
    }

    private void n() {
        this.q.setOnClickListener(this);
        this.r.setOnFocusChangeListener(this);
        this.r.setOnTouchListener(this);
        this.p.setOnClickListener(this);
        this.t.getViewTreeObserver().addOnGlobalLayoutListener(this);
        this.w.setOnClickListener(this);
        this.v.setOnClickListener(this);
        this.x.a(this);
        if (this.J.booleanValue()) {
            this.u.getMenu().findItem(R.id.el).setTitle(R.string.au);
        } else {
            this.u.getMenu().findItem(R.id.el).setTitle(R.string.bl);
        }
        this.u.setNavigationItemSelectedListener(new p(this));
        this.j.a(new q(this, this.j));
    }

    private void o() {
        this.s = (Toolbar) findViewById(R.id.c7);
        this.v = (ImageButton) this.s.findViewById(R.id.ci);
        this.j = (RecyclerView) findViewById(R.id.dc);
        this.p = (FloatingActionButton) findViewById(R.id.cj);
        ((ViewGroup.MarginLayoutParams) this.p.getLayoutParams()).bottomMargin += com.example.txtreader.a.i.c(this);
        this.q = (ImageView) findViewById(R.id.cf);
        View viewInflate = LayoutInflater.from(this).inflate(R.layout.ak, (ViewGroup) null);
        int i = (int) ((this.H * 3.0f) / 5.0f);
        viewInflate.setLayoutParams(new FrameLayout.LayoutParams(i, (int) ((i * 570.0f) / 912.0f)));
        ((TextView) viewInflate.findViewById(R.id.dn)).setText(String.format(getResources().getString(R.string.cg), this.I));
        if (this.J.booleanValue()) {
            this.q.setColorFilter(-7829368, PorterDuff.Mode.MULTIPLY);
        }
        this.u = (NavigationView) findViewById(R.id.ck);
        this.u.getLayoutParams().width = i;
        this.u.a(viewInflate);
        this.r = (EditText) findViewById(R.id.cg);
        this.w = (TextView) findViewById(R.id.ch);
        this.x = (AppBarLayout) findViewById(R.id.ac);
        this.t = (DrawerLayout) findViewById(R.id.cd);
    }

    private void p() {
        q();
        this.j.setItemAnimator(new t(this));
        this.j.setLayoutManager(new by(this));
        RecyclerView recyclerView = this.j;
        ai aiVar = new ai(this);
        this.n = aiVar;
        recyclerView.setAdapter(aiVar);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void q() {
        if (this.l == null) {
            this.l = new ArrayList();
        } else {
            this.l.clear();
        }
        Cursor cursorQuery = this.m.query(com.example.txtreader.model.e.f981a, new String[]{"book_name", "book_path", "book_progress", "book_summary", "current_chapter_title"}, null, null, "last_read_time desc");
        if (cursorQuery == null) {
            return;
        }
        while (cursorQuery.moveToNext()) {
            String string = cursorQuery.getString(1);
            if (new File(string).exists()) {
                com.example.txtreader.model.d dVar = new com.example.txtreader.model.d();
                dVar.a(cursorQuery.getString(0));
                dVar.b(string);
                dVar.a(new BigDecimal(cursorQuery.getDouble(2)).setScale(2, RoundingMode.HALF_DOWN).doubleValue());
                dVar.e(cursorQuery.getString(3) == null ? "" : cursorQuery.getString(3));
                dVar.g(cursorQuery.getString(4));
                this.l.add(dVar);
            } else {
                this.m.delete(com.example.txtreader.model.e.f981a, "book_path = ?", new String[]{string});
            }
        }
        cursorQuery.close();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void r() {
        int width;
        int width2;
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = 2;
        if (this.y == null) {
            this.z = BitmapFactory.decodeResource(getResources(), R.drawable.bt, options);
        } else {
            this.z = BitmapFactory.decodeFile(this.y, options);
        }
        int height = this.x.getHeight();
        if (this.z.getHeight() >= height) {
            if ((this.z.getHeight() * 1.0f) / this.z.getWidth() >= (height * 1.0f) / this.H) {
                this.q.setImageBitmap(this.z);
                return;
            }
            int height2 = (int) (((this.H * 1.0f) / height) * this.z.getHeight());
            if (height2 > this.z.getWidth()) {
                height2 = this.z.getWidth();
                width = 0;
            } else {
                width = (this.z.getWidth() - height2) / 2;
            }
            Bitmap bitmapCreateBitmap = Bitmap.createBitmap(this.z, width, 0, height2, this.z.getHeight());
            this.z = Bitmap.createBitmap(bitmapCreateBitmap);
            bitmapCreateBitmap.recycle();
            this.q.setImageBitmap(this.z);
            return;
        }
        if (this.G && this.z.getHeight() < height / 3) {
            Toast.makeText(this, R.string.c2, 0).show();
        }
        float height3 = (height * 1.0f) / this.z.getHeight();
        Matrix matrix = new Matrix();
        matrix.setScale(height3, height3);
        int height4 = (int) (((this.H * 1.0f) / height) * this.z.getHeight());
        if (height4 > this.z.getWidth()) {
            height4 = this.z.getWidth();
            width2 = 0;
        } else {
            width2 = (this.z.getWidth() - height4) / 2;
        }
        Bitmap bitmapCreateBitmap2 = Bitmap.createBitmap(this.z, width2, 0, height4, this.z.getHeight(), matrix, true);
        this.z = Bitmap.createBitmap(bitmapCreateBitmap2);
        bitmapCreateBitmap2.recycle();
        this.q.setImageBitmap(this.z);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void s() {
        View viewInflate = LayoutInflater.from(this).inflate(R.layout.aw, (ViewGroup) null);
        android.support.v7.app.t tVar = new android.support.v7.app.t(this);
        tVar.b(viewInflate);
        android.support.v7.app.s sVarB = tVar.b();
        RadioGroup radioGroup = (RadioGroup) viewInflate.findViewById(R.id.e7);
        radioGroup.check(this.A.getInt("import_mode", 0) == 0 ? R.id.e8 : R.id.e9);
        w wVar = new w(this, sVarB, radioGroup);
        sVarB.setOnDismissListener(new x(this, radioGroup));
        viewInflate.findViewById(R.id.ea).setOnClickListener(wVar);
        viewInflate.findViewById(R.id.e_).setOnClickListener(wVar);
        sVarB.show();
    }

    @Override // android.support.design.widget.i
    public void a(AppBarLayout appBarLayout, int i) {
        if (i >= (-this.x.getHeight()) / 2 || this.w.getVisibility() != 0) {
            return;
        }
        this.w.setVisibility(8);
        this.r.clearFocus();
    }

    @Override // android.support.v4.app.FragmentActivity, android.app.Activity
    protected void onActivityResult(int i, int i2, Intent intent) {
        if (i != 1 || intent == null) {
            if (i == 2) {
                if (this.J.booleanValue() != com.example.txtreader.a.d.a(this)) {
                    recreate();
                }
                if (intent != null) {
                    this.l.set(this.o, (com.example.txtreader.model.d) intent.getSerializableExtra("txt_info"));
                    this.n.e();
                }
            } else if (i == 3 && intent != null) {
                this.y = com.example.txtreader.a.e.a(this, intent.getData());
                if (this.z != null && !this.z.isRecycled()) {
                    this.z.recycle();
                }
                r();
            } else if (i == 4 && intent != null) {
                p();
                this.n.e();
            }
        } else if (intent.getBooleanExtra("searchtxt_notify_update", false)) {
            p();
            this.n.e();
        }
        super.onActivityResult(i, i2, intent);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.cf /* 2131558516 */:
                new android.support.v7.app.t(this, this.J.booleanValue() ? android.R.style.Theme.Holo.Dialog.NoActionBar : android.R.style.Theme.Holo.Light.Dialog.NoActionBar).a(R.string.af).b(android.R.string.no, null).a(R.string.ag, new v(this)).c(R.string.c4, new u(this)).c();
                break;
            case R.id.ch /* 2131558518 */:
                this.r.clearFocus();
                this.w.setVisibility(8);
                break;
            case R.id.ci /* 2131558519 */:
                if (!this.t.j(this.u)) {
                    this.t.h(this.u);
                }
                break;
            case R.id.cj /* 2131558520 */:
                if (this.D) {
                    s();
                } else if (Build.VERSION.SDK_INT >= 16) {
                    com.example.txtreader.a.g.a(this, new String[]{"android.permission.READ_EXTERNAL_STORAGE", "android.permission.WRITE_EXTERNAL_STORAGE"}, R.string.bt, 101);
                }
                break;
        }
    }

    @Override // android.support.v7.app.AppCompatActivity, android.support.v4.app.FragmentActivity, android.support.v4.app.q, android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        boolean z = bundle != null ? bundle.getBoolean("recreate") : false;
        this.J = Boolean.valueOf(com.example.txtreader.a.d.a(this));
        if (this.J.booleanValue()) {
            setTheme(R.style.dr);
        } else {
            setTheme(R.style.dq);
        }
        setContentView(R.layout.a1);
        com.example.txtreader.ui.e.a((Activity) this);
        this.k = this;
        this.H = com.example.txtreader.a.i.a((Context) this);
        this.K = (Vibrator) getSystemService("vibrator");
        try {
            this.I = getPackageManager().getPackageInfo(getPackageName(), 16384).versionName;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            this.I = "1.0";
        }
        this.m = getContentResolver();
        this.A = getSharedPreferences("main_top_pref", 0);
        if (this.A.getBoolean("if_first_time_open", true)) {
            this.B = true;
            this.A.edit().putBoolean("if_first_time_open", false).apply();
        }
        this.D = Build.VERSION.SDK_INT < 23 || com.example.txtreader.a.g.a(this, new String[]{"android.permission.READ_EXTERNAL_STORAGE", "android.permission.WRITE_EXTERNAL_STORAGE"}, R.string.bt, 100);
        if (!z && !this.B && System.currentTimeMillis() - this.A.getLong("bookchange_service_start_time", 0L) > 3600000 && this.D) {
            new Thread(new o(this)).start();
        }
        if (!z && this.D) {
            if (this.B) {
                this.F = true;
            }
            new Thread(new y(this)).start();
        }
        this.A.edit().putLong("bookchange_service_start_time", System.currentTimeMillis()).apply();
        o();
        n();
        m();
    }

    @Override // android.support.v7.app.AppCompatActivity, android.support.v4.app.FragmentActivity, android.app.Activity
    protected void onDestroy() {
        super.onDestroy();
        this.A.edit().putString("main_top_text", this.r.getText().toString()).putString("main_top_picture_path", this.y).apply();
    }

    @Override // android.view.View.OnFocusChangeListener
    public void onFocusChange(View view, boolean z) {
        if (z) {
            if (this.w.getVisibility() == 8) {
                this.w.setVisibility(0);
            }
        } else {
            InputMethodManager inputMethodManager = (InputMethodManager) getSystemService("input_method");
            if (inputMethodManager.isActive()) {
                inputMethodManager.hideSoftInputFromWindow(this.r.getWindowToken(), 0);
            }
        }
    }

    @Override // android.view.ViewTreeObserver.OnGlobalLayoutListener
    public void onGlobalLayout() {
        if (this.t.getRootView().getHeight() - this.t.getHeight() < (-com.example.txtreader.a.i.b(this)) / 3) {
            this.r.clearFocus();
        }
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        return super.onOptionsItemSelected(menuItem);
    }

    @Override // android.support.v4.app.FragmentActivity, android.app.Activity, android.support.v4.app.c
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        if (i == 100 && iArr.length > 0 && iArr[0] == 0) {
            this.D = true;
            new Thread(new ac(this)).start();
        } else if (i == 101 && iArr[0] == 0) {
            this.D = true;
            com.example.txtreader.ui.f fVar = new com.example.txtreader.ui.f(this, R.style.fr);
            fVar.show();
            new Thread(new ad(this, fVar)).start();
        }
        super.onRequestPermissionsResult(i, strArr, iArr);
    }

    @Override // android.support.v4.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        if (this.A.getBoolean("open_book_outside", false)) {
            this.A.edit().putBoolean("open_book_outside", false).apply();
            new Thread(new aa(this)).start();
            com.example.txtreader.a.f.b("MainActivity", "update books as open book outside");
        }
    }

    @Override // android.support.v4.app.FragmentActivity, android.app.Activity
    protected void onSaveInstanceState(Bundle bundle) {
        super.onSaveInstanceState(bundle);
        bundle.putBoolean("recreate", true);
    }

    @Override // android.view.View.OnTouchListener
    public boolean onTouch(View view, MotionEvent motionEvent) {
        this.r.clearFocus();
        switch (motionEvent.getAction()) {
            case 0:
                this.L = motionEvent.getX();
                this.M = motionEvent.getY();
                this.N = motionEvent.getX();
                this.O = motionEvent.getY();
                break;
            case 2:
                RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) this.r.getLayoutParams();
                layoutParams.leftMargin = (int) (layoutParams.leftMargin + (motionEvent.getX() - this.N));
                layoutParams.topMargin = (int) (layoutParams.topMargin + (motionEvent.getY() - this.O));
                this.r.setLayoutParams(layoutParams);
                this.N = motionEvent.getX();
                this.O = motionEvent.getY();
                break;
        }
        return false;
    }

    @Override // android.app.Activity, android.view.Window.Callback
    public void onWindowFocusChanged(boolean z) {
        if (!this.G) {
            if (Build.VERSION.SDK_INT > 19) {
                Rect rect = new Rect();
                getWindow().getDecorView().getWindowVisibleDisplayFrame(rect);
                ((FrameLayout.LayoutParams) this.s.getLayoutParams()).topMargin = rect.top;
            }
            this.q.setMaxWidth(this.H);
            this.q.setMaxHeight(this.x.getHeight());
            this.y = this.A.getString("main_top_picture_path", null);
            r();
            this.G = true;
            if (!this.A.getBoolean("main_top_know_edit", false)) {
                new android.support.v7.app.t(this, this.J.booleanValue() ? android.R.style.Theme.Holo.Dialog.NoActionBar : android.R.style.Theme.Holo.Light.Dialog.NoActionBar).b(R.string.bg).a(R.string.bb, new z(this)).c();
            }
        }
        super.onWindowFocusChanged(z);
    }
}
