package com.example.txtreader.model;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Build;
import android.text.TextPaint;
import android.text.TextUtils;
import android.util.Log;
import android.widget.ImageView;
import com.example.txtreader.ReadActivity;
import com.example.txtreader.a.i;
import com.example.txtreader.a.k;
import java.io.File;
import java.io.FileInputStream;
import java.io.RandomAccessFile;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Vector;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes.dex */
public class b {
    private static final String o = new String(new char[]{12288, 12288});
    private int A;
    private int B;
    private int C;
    private long D;
    private String E;
    private MappedByteBuffer F;
    private String G;
    private long H;
    private long I;
    private Bitmap J;
    private int K;
    private int L;
    private int M;
    private int N;
    private boolean O;
    private String P;
    private Canvas Q;
    private ImageView R;
    private final Pattern[] S;
    private HashMap T;
    private boolean U;
    private int V;
    private Context W;

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public int f975a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public List f976b;
    public String c;
    public boolean d;
    public List e;
    public boolean f;
    public int g;
    public StringBuffer h;
    public RectF i;
    public RectF j;
    public RectF k;
    public RectF l;
    public RectF m;
    public int n;
    private int p;
    private int q;
    private final int r;
    private int s;
    private int t;
    private int u;
    private int v;
    private int w;
    private TextPaint x;
    private Paint y;
    private Paint z;

    public b() {
        this.r = 5;
        this.w = 20;
        this.f975a = 1;
        this.A = Color.parseColor("#E6E6E6");
        this.B = 40;
        this.K = Color.parseColor("#0D5661");
        this.O = false;
        this.S = new Pattern[]{Pattern.compile("[^'’”“‘\"，。,.?]*第[\\u0391-\\uFFE50-9一二三四五六七八九十\\s]{1,5}[章|卷]{0,1}.*"), Pattern.compile(".*(Chapter|No)[\\u0391-\\uFFE50-9\\.]{4}.*"), Pattern.compile(".*(☆|楔子|参考书目|\\(\\d+\\)).*"), Pattern.compile("[^'’”“‘\"，。,.?？Mm月：:星期]{0,8}[0-9]{1,4}[^:：。!！…\\u4E00-\\u9FA50-9A-Za-z]*"), Pattern.compile("[[^'’”“‘\"，。,.?:：？\\u0391-\\uFFE5]|(章|卷)]{1,8}[一二三四五六七八九十]{1,4}[、.:：\\s]+.*"), Pattern.compile(".*番外[^\\u4E00-\\u9FA5]*"), Pattern.compile(".*Part[\\u0391-\\uFFE50-9].*"), Pattern.compile("[\\\\s]*(上册|尾声|下册|序言|前言|后记|尾声|正文).*")};
        this.f = false;
        this.g = -1;
        this.U = false;
        this.V = 1;
    }

    public b(Activity activity, int i, int i2) {
        this.r = 5;
        this.w = 20;
        this.f975a = 1;
        this.A = Color.parseColor("#E6E6E6");
        this.B = 40;
        this.K = Color.parseColor("#0D5661");
        this.O = false;
        this.S = new Pattern[]{Pattern.compile("[^'’”“‘\"，。,.?]*第[\\u0391-\\uFFE50-9一二三四五六七八九十\\s]{1,5}[章|卷]{0,1}.*"), Pattern.compile(".*(Chapter|No)[\\u0391-\\uFFE50-9\\.]{4}.*"), Pattern.compile(".*(☆|楔子|参考书目|\\(\\d+\\)).*"), Pattern.compile("[^'’”“‘\"，。,.?？Mm月：:星期]{0,8}[0-9]{1,4}[^:：。!！…\\u4E00-\\u9FA50-9A-Za-z]*"), Pattern.compile("[[^'’”“‘\"，。,.?:：？\\u0391-\\uFFE5]|(章|卷)]{1,8}[一二三四五六七八九十]{1,4}[、.:：\\s]+.*"), Pattern.compile(".*番外[^\\u4E00-\\u9FA5]*"), Pattern.compile(".*Part[\\u0391-\\uFFE50-9].*"), Pattern.compile("[\\\\s]*(上册|尾声|下册|序言|前言|后记|尾声|正文).*")};
        this.f = false;
        this.g = -1;
        this.U = false;
        this.V = 1;
        this.p = i;
        this.q = i2;
        this.s = i.a(activity);
        this.u = (this.q - 5) - this.s;
        this.x = new TextPaint();
        this.x.setColor(this.A);
        this.x.setTextSize(this.B);
        this.x.setAntiAlias(true);
        this.C = (this.u / (this.B + this.w)) - 1;
        this.y = new Paint();
        this.y.setAntiAlias(true);
        this.y.setStyle(Paint.Style.STROKE);
        this.y.setColor(-7829368);
        this.y.setStrokeWidth(6.0f);
        this.d = false;
        this.z = new Paint();
        this.z.setAntiAlias(true);
        this.z.setStyle(Paint.Style.FILL);
        this.z.setStrokeWidth(this.B / 4);
        this.z.setColor(Color.parseColor("#3000baff"));
        this.W = activity;
    }

    public static String a(File file) {
        String str = null;
        if (!file.exists()) {
            System.err.println("getFileIncode: file not exists!");
            return null;
        }
        byte[] bArr = new byte[4096];
        try {
            FileInputStream fileInputStream = new FileInputStream(file);
            b.a.a.c cVar = new b.a.a.c(null);
            while (true) {
                int i = fileInputStream.read(bArr);
                if (i <= 0 || cVar.a()) {
                    break;
                }
                cVar.a(bArr, 0, i);
            }
            cVar.c();
            String strB = cVar.b();
            if (strB != null) {
                System.out.println("Detected encoding = " + strB);
            } else {
                strB = "GB2312";
                System.out.println("No encoding detected.");
            }
            cVar.d();
            fileInputStream.close();
            str = strB;
            return str;
        } catch (Exception e) {
            e.printStackTrace();
            return str;
        }
    }

    private void a(Bitmap bitmap, ImageView imageView, File file, long j) {
        this.G = file.getName();
        this.G = this.G.substring(0, this.G.length() - 4);
        this.F = new RandomAccessFile(file, "r").getChannel().map(FileChannel.MapMode.READ_ONLY, 0L, this.D);
        this.E = a(file);
        this.H = j;
        this.I = j;
        this.f976b = new ArrayList();
        if (bitmap == null) {
            return;
        }
        this.Q = new Canvas(bitmap);
        this.R = imageView;
        this.R.setImageBitmap(bitmap);
    }

    private boolean a(String str, long j) {
        boolean z;
        byte[] bArrB;
        byte[] bArrB2;
        Pattern[] patternArr = this.S;
        int length = patternArr.length;
        int i = 0;
        while (true) {
            if (i >= length) {
                z = false;
                break;
            }
            if (patternArr[i].matcher(str).matches()) {
                z = true;
                break;
            }
            i++;
        }
        if (!z) {
            return false;
        }
        String strTrim = "";
        while (TextUtils.equals("", strTrim.trim())) {
            if (j < this.D && (bArrB2 = b(j)) != null) {
                try {
                    strTrim = new String(bArrB2, this.E).trim();
                } catch (UnsupportedEncodingException e) {
                    e.printStackTrace();
                }
                j += (long) bArrB2.length;
            }
            return false;
        }
        if (strTrim.length() >= 30) {
            return true;
        }
        for (Pattern pattern : this.S) {
            if (pattern.matcher(strTrim).matches()) {
                return false;
            }
        }
        for (int i2 = 0; i2 < 3 && (bArrB = b(j)) != null; i2++) {
            String strTrim2 = "";
            try {
                strTrim2 = new String(bArrB, this.E).trim();
            } catch (UnsupportedEncodingException e2) {
                e2.printStackTrace();
            }
            if (!TextUtils.equals(strTrim2, "\n\r") && !TextUtils.equals(strTrim2, "\n") && !TextUtils.equals(strTrim2, "")) {
                return true;
            }
            j += (long) bArrB.length;
        }
        return false;
    }

    private String b(String str) {
        if (this.V == 0) {
            return str;
        }
        if (str == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < str.length(); i++) {
            sb.append(str.charAt(i));
            if (i + 1 < str.length()) {
                for (int i2 = 0; i2 < this.V; i2++) {
                    sb.append(" ");
                }
            }
        }
        return sb.toString();
    }

    private byte[] b(long j) {
        long j2;
        if (j < 0) {
            return null;
        }
        if (this.E.equals("UTF-16LE")) {
            j2 = j;
            while (j2 < this.D - 1) {
                long j3 = j2 + 1;
                byte b2 = this.F.get((int) j2);
                j2 = j3 + 1;
                byte b3 = this.F.get((int) j3);
                if (b2 == 10 && b3 == 0) {
                    break;
                }
            }
        } else if (this.E.equals("UTF-16BE")) {
            j2 = j;
            while (j2 < this.D - 1) {
                long j4 = j2 + 1;
                byte b4 = this.F.get((int) j2);
                j2 = j4 + 1;
                byte b5 = this.F.get((int) j4);
                if (b4 == 0 && b5 == 10) {
                    break;
                }
            }
        } else {
            j2 = j;
            while (j2 < this.D) {
                long j5 = j2 + 1;
                byte b6 = this.F.get((int) j2);
                if (j5 - j > 4000) {
                    j2 = j5;
                    break;
                }
                if (b6 == 10) {
                    j2 = j5;
                    break;
                }
                j2 = j5;
            }
        }
        int i = (int) (j2 - j);
        byte[] bArr = new byte[i];
        for (long j6 = 0; j6 < i; j6++) {
            bArr[(int) j6] = this.F.get((int) (j + j6));
        }
        return bArr;
    }

    /* JADX WARN: Code duplicated, block: B:126:0x0886  */
    private void h(int i) {
        int i2;
        int size;
        float f;
        if (this.f976b.size() == 0) {
            this.f976b = i(i);
        }
        if (this.J != null) {
            this.Q.drawColor(0, PorterDuff.Mode.CLEAR);
            this.Q.drawBitmap(this.J, 0.0f, 0.0f, (Paint) null);
        } else {
            this.Q.drawColor(this.K);
        }
        boolean z = false;
        float f2 = this.B / 2.0f;
        if (f2 > this.s * 0.8f) {
            f2 = this.s * 0.8f;
        }
        this.x.setTextSize(f2);
        int i3 = (int) (((this.s - this.x.getFontMetrics().bottom) - this.x.getFontMetrics().top) / 2.0f);
        this.Q.drawText(this.G, this.t, i3, this.x);
        if (this.c != null && (this.p - this.t) - this.x.measureText(this.c) > this.x.measureText(this.G) + this.t) {
            this.Q.drawText(this.c, (this.p - this.t) - this.x.measureText(this.c), i3, this.x);
        }
        this.x.setTextSize(this.B);
        if (this.f976b.size() > 0) {
            int i4 = this.s;
            int i5 = 0;
            while (i5 < this.f976b.size()) {
                String str = (String) this.f976b.get(i5);
                int i6 = i4 + this.B + this.w;
                if (str == null) {
                    this.Q.drawLine(this.t, i6 - (this.B / 2), this.t + this.v, i6 - (this.B / 2), this.x);
                    z = true;
                } else if (!TextUtils.equals(str, "%%%%%%")) {
                    if (i5 == 0 && i5 != this.f976b.size() - 1 && this.f976b.get(i5 + 1) == null) {
                        this.x.setFakeBoldText(true);
                    }
                    this.Q.drawText(str, this.t, i6, this.x);
                    if (this.x.isFakeBoldText()) {
                        this.x.setFakeBoldText(false);
                    }
                }
                i5++;
                z = z;
                i4 = i6;
            }
        }
        boolean z2 = z;
        BigDecimal scale = new BigDecimal(k()).setScale(2, 5);
        this.x.setTextSize(this.B / 1.5f);
        this.Q.drawText(scale.toString() + " %", this.t, (this.q - 5) - this.w, this.x);
        float f3 = (this.p - this.t) - this.B;
        float f4 = f3 + this.B;
        float f5 = (this.q - 5) - this.w;
        float f6 = f5 - (this.B / 2);
        String str2 = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(Long.valueOf(System.currentTimeMillis()));
        this.Q.drawText(str2, (f3 - this.x.measureText(str2)) - this.w, (this.q - 5) - this.w, this.x);
        this.x.setTextSize(this.B / 2.0f);
        this.Q.drawText(this.L + "", ((this.B - this.x.measureText(this.L + "")) / 2.0f) + f3, f5 - ((f5 - f6) / 5.5f), this.x);
        this.x.setStyle(Paint.Style.STROKE);
        this.Q.drawRect(f3, f6, f4, f5, this.x);
        this.Q.drawRect(f4, (((f5 - f6) / 2.0f) + f6) - (this.B / 8), (this.B / 8) + f4, f6 + ((f5 - f6) / 2.0f) + (this.B / 8), this.x);
        this.x.setStyle(Paint.Style.FILL);
        this.x.setTextSize(this.B);
        if (this.d) {
            Paint paint = new Paint();
            paint.setStyle(Paint.Style.FILL);
            Path path = new Path();
            Paint paint2 = new Paint();
            paint2.setAntiAlias(true);
            paint2.setTextSize(ReadActivity.j / 3);
            paint2.setColor(-16777216);
            paint2.setFakeBoldText(true);
            float fMeasureText = paint2.measureText("上一页");
            float f7 = 0.0f;
            float textSize = 0.0f;
            float f8 = 0.0f;
            float textSize2 = 0.0f;
            if (this.n == 0) {
                path.moveTo(0.0f, this.q / 2);
                path.lineTo(0.0f, this.q);
                path.lineTo(this.p, this.q);
                path.lineTo(this.p, this.q / 2);
                path.lineTo((this.p / 2) + ReadActivity.j, this.q / 2);
                path.lineTo((this.p / 2) + ReadActivity.j, (this.q / 2) + (ReadActivity.j * 2));
                path.lineTo((this.p / 2) - ReadActivity.j, (this.q / 2) + (ReadActivity.j * 2));
                path.lineTo((this.p / 2) - ReadActivity.j, this.q / 2);
                f8 = (this.p / 2) - (fMeasureText / 2.0f);
                textSize = (paint2.getTextSize() / 2.0f) + (((this.q / 2) - (ReadActivity.j * 2)) / 2);
                textSize2 = (this.q - (((this.q / 2) - (ReadActivity.j * 2)) / 2)) + (paint2.getTextSize() / 2.0f);
                f7 = f8;
            } else if (this.n == 1) {
                path.moveTo(this.p / 2, 0.0f);
                path.lineTo(this.p, 0.0f);
                path.lineTo(this.p, this.q);
                path.lineTo(this.p / 2, this.q);
                path.lineTo(this.p / 2, (this.q / 2) + (ReadActivity.j * 2));
                path.lineTo((this.p / 2) + ReadActivity.j, (this.q / 2) + (ReadActivity.j * 2));
                path.lineTo((this.p / 2) + ReadActivity.j, (this.q / 2) - (ReadActivity.j * 2));
                path.lineTo(this.p / 2, (this.q / 2) - (ReadActivity.j * 2));
                float f9 = (((this.p / 2) - ReadActivity.j) / 2) - (fMeasureText / 2.0f);
                f8 = (((this.p / 2) + ReadActivity.j) + (((this.p / 2) - ReadActivity.j) / 2)) - (fMeasureText / 2.0f);
                float textSize3 = (((this.q / 2) - (ReadActivity.j * 2)) / 2) + (paint2.getTextSize() / 2.0f);
                textSize2 = (this.q / 2) + (paint2.getTextSize() / 2.0f);
                f7 = f9;
                textSize = textSize2;
            }
            paint.setColor(Color.parseColor("#50B5C5B1"));
            path.close();
            this.Q.drawPath(path, paint);
            paint.setColor(Color.parseColor("#50ffffff"));
            Path path2 = new Path();
            path2.moveTo((this.p / 2) - ReadActivity.j, (this.q / 2) - (ReadActivity.j * 2));
            path2.lineTo((this.p / 2) - ReadActivity.j, (this.q / 2) + (ReadActivity.j * 2));
            path2.lineTo((this.p / 2) + ReadActivity.j, (this.q / 2) + (ReadActivity.j * 2));
            path2.lineTo((this.p / 2) + ReadActivity.j, (this.q / 2) - (ReadActivity.j * 2));
            path2.close();
            this.Q.drawPath(path2, paint);
            this.Q.drawText("上一页", f7, textSize, paint2);
            this.Q.drawText("下一页", f8, textSize2, paint2);
            this.Q.drawText("菜单", (this.p / 2) - (fMeasureText / 3.0f), (this.q / 2) + (paint2.getTextSize() / 2.0f), paint2);
        }
        if (this.f) {
            if (this.h == null) {
                this.h = new StringBuffer();
            } else {
                this.h.setLength(0);
            }
            Path path3 = new Path();
            int iIntValue = ((Integer) this.T.get("copy_mode_start_line")).intValue();
            if (iIntValue > this.C) {
                i2 = this.C;
            } else if (iIntValue >= 3) {
                i2 = iIntValue;
            } else if (z2) {
                i2 = 3;
            } else if (iIntValue < 1) {
                i2 = 1;
            } else {
                i2 = iIntValue;
            }
            int iIntValue2 = ((Integer) this.T.get("copy_mode_start_column")).intValue();
            if (iIntValue2 < 0) {
                iIntValue2 = 0;
            } else if (iIntValue2 > ((String) this.f976b.get(i2 - 1)).length()) {
                iIntValue2 = ((String) this.f976b.get(i2 - 1)).length();
            }
            int iIntValue3 = ((Integer) this.T.get("copy_mode_end_line")).intValue();
            if (iIntValue3 > this.f976b.size()) {
                size = this.f976b.size();
            } else {
                size = iIntValue3 < 1 ? 1 : iIntValue3;
            }
            int iIntValue4 = ((Integer) this.T.get("copy_mode_end_column")).intValue();
            if (iIntValue4 < 1) {
                iIntValue4 = 1;
            } else if (iIntValue4 > ((String) this.f976b.get(size - 1)).length()) {
                iIntValue4 = ((String) this.f976b.get(size - 1)).length();
            }
            float fMeasureText2 = this.t + this.x.measureText(((String) this.f976b.get(i2 - 1)).substring(0, iIntValue2));
            float f10 = this.s + ((i2 - 1) * (this.w + this.B)) + this.w;
            float f11 = this.w + this.B + f10;
            this.Q.drawCircle(fMeasureText2, f10 - this.B, this.B, this.z);
            this.i = new RectF(fMeasureText2 - (this.B * 2), (f10 - this.B) - (this.B * 3), (this.B * 2) + fMeasureText2, (f10 - this.B) + this.B);
            path3.moveTo(fMeasureText2, f10);
            float fMeasureText3 = this.t + this.x.measureText(((String) this.f976b.get(size - 1)).substring(0, iIntValue4));
            float f12 = this.s + ((size - 1) * (this.w + this.B)) + this.w;
            float f13 = this.B + f12 + this.w;
            if (i2 == size) {
                path3.lineTo(fMeasureText3, f12);
                path3.lineTo(fMeasureText3, f13);
                if (!TextUtils.equals((CharSequence) this.f976b.get(size - 1), "%%%%%%")) {
                    if (iIntValue4 > iIntValue2) {
                        this.h.append(((String) this.f976b.get(size - 1)).substring(iIntValue2, iIntValue4));
                    } else {
                        this.h.append(((String) this.f976b.get(size - 1)).substring(iIntValue4, iIntValue2));
                    }
                }
            } else {
                path3.lineTo(this.p - this.t, f10);
                path3.lineTo(this.p - this.t, f12);
                path3.lineTo(fMeasureText3, f12);
                path3.lineTo(fMeasureText3, f13);
                path3.lineTo(this.t, f13);
                path3.lineTo(this.t, f11);
                if (!TextUtils.equals((CharSequence) this.f976b.get(i2 - 1), "%%%%%%")) {
                    this.h.append(((String) this.f976b.get(i2 - 1)).substring(iIntValue2));
                }
                while (i2 < size - 1) {
                    if (!TextUtils.equals((CharSequence) this.f976b.get(i2), "%%%%%%")) {
                        this.h.append((String) this.f976b.get(i2));
                    }
                    i2++;
                }
                if (!TextUtils.equals((CharSequence) this.f976b.get(size - 1), "%%%%%%")) {
                    this.h.append(((String) this.f976b.get(size - 1)).substring(0, iIntValue4));
                }
            }
            path3.lineTo(fMeasureText2, f11);
            path3.close();
            this.Q.drawPath(path3, this.z);
            this.Q.drawCircle(fMeasureText3, this.B + f13, this.B, this.z);
            this.j = new RectF(fMeasureText3 - (this.B * 2), (this.B + f13) - this.B, (this.B * 2) + fMeasureText3, this.B + f13 + (this.B * 3));
            if (this.U) {
                float f14 = fMeasureText3 + (this.B * 4);
                float f15 = f13 + (this.B * 4);
                boolean z3 = this.h.toString().trim().replaceAll(" ", "").length() <= 2;
                float f16 = z3 ? this.B * 8 : this.B * 4;
                float f17 = f14 > ((float) this.p) - f16 ? this.p - f16 : f14;
                float f18 = f17 - (this.B * 3);
                if (size == this.f976b.size()) {
                    f = this.q - ((this.B - this.w) * 2);
                } else {
                    f = f15 > ((float) this.q) ? this.q : f15;
                }
                float f19 = f - (this.B * 2);
                this.k = new RectF(f18, f19, f17, f);
                this.x.setColor(this.A);
                this.Q.drawRect(this.k, this.x);
                this.x.setColor(this.K);
                this.Q.drawText("复制", (0.5f * this.B) + f18, f - (0.6f * this.B), this.x);
                this.l = new RectF((this.B * 4) + f18, f19, (this.B * 4) + f17, f);
                this.x.setColor(this.A);
                this.Q.drawRect(this.l, this.x);
                this.x.setColor(this.K);
                this.Q.drawText("朗读", (this.B * 4) + f18 + (0.5f * this.B), f - (0.6f * this.B), this.x);
                if (z3) {
                    this.m = new RectF((this.B * 8) + f18, f19, f17 + (this.B * 8), f);
                    this.x.setColor(this.A);
                    this.Q.drawRect(this.m, this.x);
                    this.x.setColor(this.K);
                    this.Q.drawText("拼音", (this.B * 8) + f18 + (0.5f * this.B), f - (0.6f * this.B), this.x);
                }
                this.x.setColor(this.A);
            }
        }
    }

    private List i(int i) {
        byte[] bArrB;
        String str;
        boolean z;
        UnsupportedEncodingException e;
        ArrayList arrayList = new ArrayList();
        String strReplace = "";
        if (i == 2) {
            if (this.M == 0) {
                this.M = this.C;
            }
            if (this.N == this.M) {
                this.N = this.C;
                this.M = this.C;
            } else {
                this.N = this.M;
                this.c = this.P;
                this.O = false;
            }
            q();
            if (this.M != this.C) {
                this.M = this.C;
            }
        } else {
            this.H = this.I;
            this.N = this.C;
        }
        this.O = false;
        while (true) {
            String str2 = strReplace;
            if (arrayList.size() >= this.N || this.I >= this.D || (bArrB = b(this.I)) == null) {
                break;
            }
            this.I += (long) bArrB.length;
            try {
                strReplace = new String(bArrB, this.E);
            } catch (UnsupportedEncodingException e2) {
                e2.printStackTrace();
                strReplace = str2;
            }
            String strTrim = k.b(strReplace).trim();
            if (!strTrim.equals("\r\n") && !strTrim.equals("\n")) {
                if (!strTrim.equals("")) {
                    if (strReplace.length() < 30 && a(strReplace.trim(), this.I)) {
                        if (arrayList.size() > 0) {
                            this.M = arrayList.size();
                            this.N = this.M;
                            if (strReplace.length() != 0) {
                                try {
                                    if (this.V != 0) {
                                        strReplace = strReplace.replace(" ", "");
                                    }
                                    this.I -= (long) strReplace.getBytes(this.E).length;
                                } catch (UnsupportedEncodingException e3) {
                                    e3.printStackTrace();
                                }
                            }
                            return arrayList;
                        }
                        this.P = this.c;
                        this.c = k.b(strReplace);
                        str = strReplace;
                        z = true;
                    } else if (arrayList.size() == 0 && this.H != 0 && this.F.get((int) (this.H - 1)) == 10) {
                        str = o + k.b(strReplace);
                        z = false;
                    } else if (arrayList.size() == 0 || strReplace.length() <= 0) {
                        str = strReplace;
                        z = false;
                    } else {
                        str = o + k.b(strReplace);
                        z = false;
                    }
                    String strB = b(str);
                    while (strB.length() > 0) {
                        if (TextUtils.equals(strB.replaceAll(" ", "").trim(), "")) {
                            strB = "";
                            break;
                        }
                        while (strB.startsWith(" ")) {
                            strB = strB.replaceFirst(" ", "");
                        }
                        int iBreakText = this.x.breakText(strB, true, this.v, null);
                        if (iBreakText > strB.length()) {
                            iBreakText = strB.length();
                        }
                        String strSubstring = strB.substring(iBreakText);
                        String strSubstring2 = strB.substring(0, iBreakText);
                        while (strSubstring2.endsWith(" ")) {
                            strSubstring2 = strSubstring2.substring(0, strSubstring2.length() - 1);
                        }
                        String strReplaceFirst = strSubstring;
                        int i2 = 0;
                        while (strReplaceFirst.startsWith(" ")) {
                            strReplaceFirst = strReplaceFirst.replaceFirst(" ", "");
                            i2++;
                        }
                        if (strReplaceFirst.length() > 0 && Pattern.compile("[\\p{P}]").matcher(String.valueOf(strReplaceFirst.charAt(0))).matches()) {
                            strSubstring2 = strSubstring2 + strReplaceFirst.charAt(0);
                            i2++;
                        }
                        arrayList.add(strSubstring2);
                        strB = strB.substring(iBreakText + i2);
                        if (arrayList.size() >= this.N) {
                            break;
                        }
                    }
                    if (z) {
                        arrayList.add(null);
                        this.O = true;
                    }
                    if (strB.length() != 0) {
                        try {
                            strReplace = this.V != 0 ? strB.replace(" ", "") : strB;
                            try {
                                this.I -= (long) strReplace.getBytes(this.E).length;
                            } catch (UnsupportedEncodingException e4) {
                                e = e4;
                                e.printStackTrace();
                            }
                        } catch (UnsupportedEncodingException e5) {
                            strReplace = strB;
                            e = e5;
                        }
                    } else {
                        if (!z) {
                            for (int i3 = 0; i3 < this.f975a; i3++) {
                                arrayList.add("%%%%%%");
                            }
                        }
                        strReplace = strB;
                    }
                }
            }
        }
        if (!this.O) {
            this.M = this.N;
        }
        return arrayList;
    }

    private byte[] j(int i) {
        int i2;
        switch (this.E) {
            case "UTF-16LE":
                i2 = i - 2;
                while (i2 > 0) {
                    byte b2 = this.F.get(i2);
                    byte b3 = this.F.get(i2 + 1);
                    if (b2 == 10 && b3 == 0 && i2 != i - 2) {
                        i2 += 2;
                    } else {
                        i2--;
                    }
                    break;
                }
                break;
            case "UTF-16BE":
                i2 = i - 2;
                while (i2 > 0) {
                    byte b4 = this.F.get(i2);
                    byte b5 = this.F.get(i2 + 1);
                    if (b4 == 0 && b5 == 10 && i2 != i - 2) {
                        i2 += 2;
                    } else {
                        i2--;
                    }
                    break;
                }
                break;
            default:
                i2 = i - 1;
                while (i2 > 0) {
                    byte b6 = this.F.get(i2);
                    if (i2 - i <= 4000) {
                        if (b6 == 10 && i2 != i - 1) {
                            i2++;
                        } else {
                            i2--;
                        }
                    }
                    break;
                }
                break;
        }
        if (i2 < 0) {
            i2 = 0;
        }
        int i3 = i - i2;
        byte[] bArr = new byte[i3];
        for (int i4 = 0; i4 < i3; i4++) {
            bArr[i4] = this.F.get(i2 + i4);
        }
        return bArr;
    }

    /* JADX WARN: Code duplicated, block: B:91:0x0233 A[PHI: r0 r2
      0x0233: PHI (r0v13 boolean) = (r0v11 boolean), (r0v53 boolean) binds: [B:47:0x00fa, B:33:0x0091] A[DONT_GENERATE, DONT_INLINE]
      0x0233: PHI (r2v5 int) = (r2v2 int), (r2v9 int) binds: [B:47:0x00fa, B:33:0x0091] A[DONT_GENERATE, DONT_INLINE]] */
    private void q() {
        int i;
        String str;
        boolean z;
        int i2;
        String str2;
        int i3;
        String str3;
        int size;
        if (this.H < 0) {
            this.I = 0L;
            this.H = 0L;
            return;
        }
        String strB = "";
        int i4 = 0;
        String str4 = "";
        while (i4 < this.M && this.H > 0) {
            byte[] bArrJ = j((int) this.H);
            try {
                strB = new String(bArrJ, this.E);
            } catch (UnsupportedEncodingException e) {
                Log.e("BookPageFactory", "pageUp->转换编码失败", e);
            }
            String strTrim = k.b(strB).trim();
            if (strTrim.equals("\r\n") || strTrim.equals("\n") || strTrim.equals("")) {
                this.H -= (long) bArrJ.length;
            } else {
                boolean z2 = false;
                if (strB.length() < 30 && a(strB.trim(), this.H)) {
                    i4++;
                    if (i4 == this.M && this.O) {
                        this.H -= (long) bArrJ.length;
                        this.I = this.H;
                        return;
                    }
                    z2 = true;
                    if (this.O) {
                        this.c = k.b(strB);
                        i = i4;
                        str = str4;
                        z = true;
                    } else {
                        boolean z3 = z2;
                        i = i4;
                        str = str4;
                        z = z3;
                    }
                } else if (strB.length() > 0) {
                    String strB2 = k.b(strB);
                    String strReplace = strB.replace(strB2, "");
                    strB = b(o + strB2);
                    i = i4;
                    str = strReplace;
                    z = false;
                } else {
                    boolean z4 = z2;
                    i = i4;
                    str = str4;
                    z = z4;
                }
                this.H -= (long) bArrJ.length;
                Vector vector = new Vector();
                String strReplaceFirst = strB;
                int i5 = 0;
                while (true) {
                    if (strReplaceFirst.length() <= 0) {
                        i2 = i;
                        str2 = strReplaceFirst;
                        break;
                    }
                    if (TextUtils.equals(strReplaceFirst.replaceAll(" ", "").trim(), "")) {
                        str2 = "";
                        i2 = i;
                        break;
                    }
                    while (true) {
                        str3 = strReplaceFirst;
                        if (!str3.startsWith(" ")) {
                            break;
                        } else {
                            strReplaceFirst = str3.replaceFirst(" ", "");
                        }
                    }
                    int i6 = i + 1;
                    int iBreakText = this.x.breakText(str3, true, this.v, null);
                    if (iBreakText > str3.length()) {
                        iBreakText = str3.length();
                    }
                    String strSubstring = str3.substring(iBreakText);
                    int i7 = 0;
                    String strSubstring2 = str3.substring(0, iBreakText);
                    while (strSubstring2.endsWith(" ")) {
                        strSubstring2 = strSubstring2.substring(0, strSubstring2.length() - 1);
                    }
                    while (strSubstring.startsWith(" ")) {
                        strSubstring = strSubstring.replaceFirst(" ", "");
                        i7++;
                    }
                    if (strSubstring.length() > 0 && Pattern.compile("[\\p{P}]").matcher(String.valueOf(strSubstring.charAt(0))).matches()) {
                        strSubstring2 = strSubstring2 + strSubstring.charAt(0);
                        i7++;
                    }
                    vector.add(strSubstring2);
                    String strSubstring3 = str3.substring(iBreakText + i7);
                    if (i6 != this.M) {
                        size = i5;
                    } else {
                        if (strSubstring3.length() <= 0) {
                            i2 = i6;
                            str2 = strSubstring3;
                            break;
                        }
                        size = vector.size();
                    }
                    i5 = size;
                    i = i6;
                    strReplaceFirst = strSubstring3;
                }
                if (i5 != 0) {
                    String strReplace2 = "";
                    int i8 = 0;
                    while (i8 < vector.size() - i5) {
                        String str5 = strReplace2 + ((String) vector.get(i8));
                        i8++;
                        strReplace2 = str5;
                    }
                    try {
                        if (!TextUtils.equals(strReplace2, "")) {
                            if (this.V != 0) {
                                strReplace2 = strReplace2.replace(" ", "");
                            }
                            this.H += (long) (str + strReplace2.replace(o, "")).getBytes(this.E).length;
                        }
                        this.I = this.H;
                        return;
                    } catch (UnsupportedEncodingException e2) {
                        e2.printStackTrace();
                        i3 = i2;
                    }
                } else {
                    i3 = !z ? this.f975a + i2 : i2;
                }
                if (z) {
                    if (!this.O) {
                        break;
                    }
                    this.I = this.H;
                    this.H = this.I;
                    break;
                }
                str4 = str;
                strB = str2;
                i4 = i3;
            }
        }
        this.I = this.H;
    }

    public b a(String str) {
        File file = new File(str);
        this.D = file.length();
        this.F = new RandomAccessFile(file, "r").getChannel().map(FileChannel.MapMode.READ_ONLY, 0L, this.D);
        this.E = a(file);
        this.H = 0L;
        this.I = 0L;
        return this;
    }

    public String a() {
        StringBuilder sb = new StringBuilder();
        int i = 0;
        while (true) {
            if (i >= 200) {
                if (!sb.toString().equals("")) {
                    break;
                }
                break;
            }
            i++;
            if (this.I == this.D) {
                break;
            }
            byte[] bArrB = b(this.I);
            if (bArrB != null) {
                this.I += (long) bArrB.length;
                String strTrim = "";
                try {
                    strTrim = new String(bArrB, this.E).trim();
                } catch (UnsupportedEncodingException e) {
                    e.printStackTrace();
                }
                if (TextUtils.equals(strTrim, "\n\r") || TextUtils.equals(strTrim, "\n") || TextUtils.equals(strTrim, "")) {
                    i--;
                } else if (strTrim.length() < 30 && a(strTrim, this.I)) {
                    if (!sb.toString().equals("")) {
                        sb.append("~~~~~~");
                    }
                    sb.append(k.b(strTrim));
                    sb.append("%%%%%%");
                    sb.append(this.I - ((long) bArrB.length));
                }
            }
        }
        return sb.toString();
    }

    public void a(double d) {
        this.c = null;
        this.I = (long) ((this.D * d) / 100.0d);
        this.H = this.I;
        this.f976b.clear();
        m();
    }

    public void a(float f, float f2) {
        int size;
        this.U = true;
        if (f < this.t || f > this.p - this.t || f2 < this.s + this.w + this.B || f2 > ((this.q - 5) - this.w) - this.B) {
            return;
        }
        if (this.T == null) {
            this.T = new HashMap();
        }
        int i = (int) ((f2 - this.s) / (this.B + this.w));
        int i2 = (((int) ((f - this.t) / (this.B + ((this.V * this.B) / 4)))) * (this.V + 1)) - this.V;
        if (this.O && i == 1) {
            return;
        }
        if (i > this.f976b.size()) {
            size = this.f976b.size();
        } else {
            size = i < 1 ? 1 : i;
        }
        String str = (String) this.f976b.get(size - 1);
        if (TextUtils.isEmpty(str)) {
            return;
        }
        if (str == null || str.length() >= i2) {
            int i3 = (str.length() != i2 && this.t + ((this.B + ((this.V * this.B) / 4)) * i2) <= (this.p - this.t) - this.B) ? ((this.V + 1) * 2) + i2 : this.V + 1 + i2;
            this.f = true;
            this.T.put("copy_mode_start_line", Integer.valueOf(size));
            this.T.put("copy_mode_start_column", Integer.valueOf(i2));
            this.T.put("copy_mode_end_line", Integer.valueOf(size));
            this.T.put("copy_mode_end_column", Integer.valueOf(i3));
            h(1);
            this.R.invalidate();
        }
    }

    public void a(float f, float f2, boolean z) {
        if (this.T.get("copy_mode_start_line_temp") == null) {
            this.T.put("copy_mode_start_line_temp", this.T.get("copy_mode_start_line"));
            this.T.put("copy_mode_start_column_temp", this.T.get("copy_mode_start_column"));
            this.T.put("copy_mode_end_line_temp", this.T.get("copy_mode_end_line"));
            this.T.put("copy_mode_end_column_temp", this.T.get("copy_mode_end_column"));
        }
        int i = (int) (f2 / (this.B + this.w));
        int i2 = (this.V + 1) * ((int) (f / (this.B + ((this.V * this.B) / 4))));
        if (this.g == 0) {
            this.T.put("copy_mode_start_line", Integer.valueOf(((Integer) this.T.get("copy_mode_start_line_temp")).intValue() + i));
            this.T.put("copy_mode_start_column", Integer.valueOf(((Integer) this.T.get("copy_mode_start_column_temp")).intValue() + i2));
        } else if (this.g == 1) {
            this.T.put("copy_mode_end_line", Integer.valueOf(((Integer) this.T.get("copy_mode_end_line_temp")).intValue() + i));
            this.T.put("copy_mode_end_column", Integer.valueOf(((Integer) this.T.get("copy_mode_end_column_temp")).intValue() + i2));
        }
        if (((Integer) this.T.get("copy_mode_start_line")).intValue() > ((Integer) this.T.get("copy_mode_end_line")).intValue()) {
            if (this.g == 0) {
                this.T.put("copy_mode_start_line", this.T.get("copy_mode_end_line"));
            } else if (this.g == 1) {
                this.T.put("copy_mode_end_line", this.T.get("copy_mode_start_line"));
            }
        }
        if (z) {
            this.T.remove("copy_mode_start_line_temp");
            this.T.remove("copy_mode_start_column_temp");
            this.T.remove("copy_mode_end_line_temp");
            this.T.remove("copy_mode_end_column_temp");
            this.g = -1;
            this.U = true;
        } else if (this.U) {
            this.U = false;
        }
        h(1);
        this.R.invalidate();
    }

    public void a(int i) {
        this.V = i;
    }

    public void a(long j) {
        this.H = j;
        this.I = this.H;
        this.f976b.clear();
        m();
    }

    public void a(Canvas canvas, int i, int i2) {
        if (Build.VERSION.SDK_INT >= 21) {
            canvas.drawRoundRect(0.0f, 0.0f, i, i2, 20.0f, 20.0f, this.y);
        } else {
            canvas.drawRect(0.0f, 0.0f, i, i2, this.y);
        }
    }

    public void a(Typeface typeface) {
        this.x.setTypeface(typeface);
        if (this.f976b != null) {
            h(1);
        }
    }

    public void a(String str, double d, Bitmap bitmap, ImageView imageView) {
        if (d > 100.0d) {
            throw new RuntimeException("progress can not more than 1");
        }
        File file = new File(str);
        this.D = file.length();
        a(bitmap, imageView, file, (long) ((this.D * d) / 100.0d));
    }

    public void a(String str, long j, Bitmap bitmap, ImageView imageView) {
        if (j < 0) {
            throw new RuntimeException("begin must more than 0");
        }
        File file = new File(str);
        this.D = file.length();
        if (j > this.D) {
            throw new RuntimeException("begin can not be more than 0 totalLength");
        }
        a(bitmap, imageView, file, j);
    }

    public int b() {
        return this.B;
    }

    public void b(int i) {
        this.L = i;
    }

    public int c() {
        return this.V;
    }

    public void c(int i) {
        this.B = i;
        this.x.setTextSize(this.B);
        this.C = (this.u / (this.B + this.w)) - 1;
    }

    public int d() {
        return this.w;
    }

    public void d(int i) {
        this.t = i;
        this.v = this.p - (this.t * 2);
        this.C = (this.u / (this.B + this.w)) - 1;
    }

    public int e() {
        return this.K;
    }

    public void e(int i) {
        this.w = i;
        this.C = (this.u / (this.B + this.w)) - 1;
    }

    public int f() {
        return this.A;
    }

    public void f(int i) {
        this.K = i;
    }

    public void g() {
        this.f976b.clear();
        h(1);
    }

    public void g(int i) {
        this.A = i;
        this.x.setColor(this.A);
    }

    public void h() {
        this.f976b.clear();
        h(2);
    }

    public void i() {
        boolean z;
        String str;
        boolean z2;
        if ((this.e != null && this.e.size() != 0) || this.c != null || this.P != null) {
            if (this.O) {
                this.O = false;
                z = false;
            } else {
                z = true;
            }
            String str2 = "";
            boolean z3 = z;
            while (this.H > 0) {
                byte[] bArrJ = j((int) this.H);
                try {
                    str = new String(bArrJ, this.E);
                } catch (UnsupportedEncodingException e) {
                    Log.e("BookPageFactory", "pageUp->转换编码失败", e);
                    str = str2;
                }
                if (str.length() >= 30 || !a(str.trim(), this.H)) {
                    z2 = z3;
                } else {
                    if (!z3) {
                        this.H -= (long) bArrJ.length;
                        this.I = this.H;
                        this.f976b.clear();
                        this.N = this.C;
                        this.f976b = i(1);
                        h(1);
                        return;
                    }
                    z2 = false;
                }
                this.H -= (long) bArrJ.length;
                z3 = z2;
                str2 = str;
            }
        }
        a(k() > 1.0d ? k() - 1.0d : 0.0d);
    }

    public void j() {
        if ((this.e == null || this.e.size() == 0) && this.c == null && this.P == null) {
            a(k() < 99.0d ? k() + 1.0d : 100.0d);
            return;
        }
        this.O = false;
        while (!this.O) {
            this.f976b.clear();
            this.f976b = i(1);
            if (this.I == this.D) {
                break;
            }
        }
        h(1);
    }

    public double k() {
        if (this.D == 0) {
            return 0.0d;
        }
        return (this.I / this.D) * 100.0d;
    }

    public int l() {
        return this.t;
    }

    public void m() {
        h(1);
        this.R.invalidate();
    }

    public void n() {
        this.I = this.H;
        this.f976b.clear();
        h(1);
        this.R.invalidate();
    }

    public long o() {
        return this.H;
    }

    public boolean p() {
        return this.I == this.D;
    }
}
