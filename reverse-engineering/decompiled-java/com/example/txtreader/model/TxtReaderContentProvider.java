package com.example.txtreader.model;

import android.content.ContentProvider;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;

/* JADX INFO: loaded from: classes.dex */
public class TxtReaderContentProvider extends ContentProvider {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    private static UriMatcher f973a = new UriMatcher(-1);

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    private f f974b;

    static {
        f973a.addURI("com.example.txtreader", "bookList", 1);
        f973a.addURI("com.example.txtreader", "bookList/#", 2);
        f973a.addURI("com.example.txtreader", "allBookList", 3);
        f973a.addURI("com.example.txtreader", "allBookList/#", 4);
    }

    @Override // android.content.ContentProvider
    public int delete(Uri uri, String str, String[] strArr) {
        SQLiteDatabase writableDatabase = this.f974b.getWritableDatabase();
        h hVar = new h(uri, str, strArr);
        int iDelete = writableDatabase.delete(hVar.f984a, hVar.f985b, hVar.c);
        getContext().getContentResolver().notifyChange(uri, null);
        return iDelete;
    }

    @Override // android.content.ContentProvider
    public String getType(Uri uri) {
        switch (f973a.match(uri)) {
            case 1:
                return "vnd.android.cursor.dir/vnd.example.txtreader";
            case 2:
                return "vnd.android.cursor.item/vnd.example.txtreader";
            default:
                throw new IllegalArgumentException("Unknown URI " + uri);
        }
    }

    @Override // android.content.ContentProvider
    public Uri insert(Uri uri, ContentValues contentValues) {
        long jInsert;
        SQLiteDatabase writableDatabase = this.f974b.getWritableDatabase();
        switch (f973a.match(uri)) {
            case 1:
                jInsert = writableDatabase.insert("bookList", null, contentValues);
                break;
            case 2:
            default:
                throw new IllegalArgumentException("Illegal URI " + uri);
            case 3:
                jInsert = writableDatabase.insert("allBookList", null, contentValues);
                break;
        }
        if (jInsert <= 0) {
            throw new IllegalArgumentException("Unknown URI " + uri);
        }
        Uri uriWithAppendedId = ContentUris.withAppendedId(e.f981a, jInsert);
        getContext().getContentResolver().notifyChange(uriWithAppendedId, null);
        return uriWithAppendedId;
    }

    @Override // android.content.ContentProvider
    public boolean onCreate() {
        this.f974b = new f(getContext());
        return false;
    }

    @Override // android.content.ContentProvider
    public Cursor query(Uri uri, String[] strArr, String str, String[] strArr2, String str2) {
        SQLiteDatabase writableDatabase = this.f974b.getWritableDatabase();
        h hVar = new h(uri, str, strArr2);
        Cursor cursorQuery = writableDatabase.query(hVar.f984a, strArr, hVar.f985b, hVar.c, null, null, str2);
        cursorQuery.setNotificationUri(getContext().getContentResolver(), uri);
        return cursorQuery;
    }

    @Override // android.content.ContentProvider
    public int update(Uri uri, ContentValues contentValues, String str, String[] strArr) {
        SQLiteDatabase writableDatabase = this.f974b.getWritableDatabase();
        h hVar = new h(uri, str, strArr);
        int iUpdate = writableDatabase.update(hVar.f984a, contentValues, hVar.f985b, hVar.c);
        getContext().getContentResolver().notifyChange(uri, null);
        return iUpdate;
    }
}
