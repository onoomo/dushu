package com.example.txtreader;

import java.io.File;
import java.io.FileFilter;

/* JADX INFO: loaded from: classes.dex */
class ag implements Runnable {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    final /* synthetic */ File f921a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    final /* synthetic */ FileFilter f922b;
    final /* synthetic */ String c;
    final /* synthetic */ MainActivity d;

    ag(MainActivity mainActivity, File file, FileFilter fileFilter, String str) {
        this.d = mainActivity;
        this.f921a = file;
        this.f922b = fileFilter;
        this.c = str;
    }

    @Override // java.lang.Runnable
    public void run() {
        File[] fileArrListFiles = this.f921a.listFiles(this.f922b);
        if (fileArrListFiles != null && fileArrListFiles.length != 0) {
            for (File file : fileArrListFiles) {
                this.d.a(file, this.c, this.f922b);
            }
        }
        this.d.F = false;
        com.example.txtreader.a.f.c("MainActivity", System.currentTimeMillis() + " finish finding txt files and stat rank by letter in " + this.c);
    }
}
