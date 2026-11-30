package com.example.txtreader.model;

import java.io.Serializable;

/* JADX INFO: loaded from: classes.dex */
public class d implements Serializable {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    private String f979a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    private String f980b;
    private long c;
    private String d;
    private String e;
    private double f;
    private String g;
    private String h;
    private String i;
    private String j;
    private String k;

    public d() {
    }

    public d(String str, String str2, long j, String str3, String str4) {
        this.f979a = str;
        this.f980b = str2;
        this.c = j;
        this.d = str3;
        this.e = str4;
    }

    public String a() {
        return this.f979a;
    }

    public void a(double d) {
        this.f = d;
    }

    public void a(long j) {
        this.c = j;
    }

    public void a(String str) {
        this.f979a = str;
    }

    public String b() {
        return this.f980b;
    }

    public void b(String str) {
        this.f980b = str;
    }

    public long c() {
        return this.c;
    }

    public void c(String str) {
        this.d = str;
    }

    public String d() {
        return this.d;
    }

    public void d(String str) {
        this.e = str;
    }

    public String e() {
        return this.e;
    }

    public void e(String str) {
        this.g = str;
    }

    public double f() {
        return this.f;
    }

    public void f(String str) {
        this.h = str;
    }

    public String g() {
        return this.g;
    }

    public void g(String str) {
        this.i = str;
    }

    public String h() {
        return this.h;
    }

    public void h(String str) {
        this.j = str;
    }

    public String i() {
        return this.i;
    }

    public void i(String str) {
        this.k = str;
    }

    public String j() {
        return this.j;
    }

    public String k() {
        return this.k;
    }
}
