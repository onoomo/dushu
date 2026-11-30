package com.example.txtreader.model;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.example.txtreader.a.j;
import java.io.File;

/* JADX INFO: loaded from: classes.dex */
public class f extends SQLiteOpenHelper {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    private Context f982a;

    public f(Context context) {
        super(context, "TXTReader", (SQLiteDatabase.CursorFactory) null, 3);
        this.f982a = context;
    }

    private void a(SQLiteDatabase sQLiteDatabase) {
        int iUpdate;
        try {
            sQLiteDatabase.beginTransaction();
            Cursor cursorQuery = sQLiteDatabase.query("allBookList", new String[]{"sd_root", "book_path"}, null, null, null, null, null);
            if (cursorQuery != null) {
                iUpdate = 0;
                while (cursorQuery.moveToNext()) {
                    String string = cursorQuery.getString(0);
                    String string2 = cursorQuery.getString(1);
                    String strReplaceFirst = new File(string2).getParent().replace(string, "").replaceFirst("/", "");
                    ContentValues contentValues = new ContentValues();
                    contentValues.put("parent_path", strReplaceFirst);
                    iUpdate += sQLiteDatabase.update("allBookList", contentValues, "book_path = ? ", new String[]{string2});
                }
                cursorQuery.close();
            } else {
                iUpdate = 0;
            }
            com.example.txtreader.a.f.b("TxtReaderContentProvider", "dBVersion2To3 更新数据 " + iUpdate + " 条");
            sQLiteDatabase.setTransactionSuccessful();
        } catch (Exception e) {
            com.example.txtreader.a.f.c("TxtReaderContentProvider", "dBVersion2To3 ERROR");
        } finally {
            sQLiteDatabase.endTransaction();
        }
    }

    private void b(SQLiteDatabase sQLiteDatabase) {
        try {
            sQLiteDatabase.beginTransaction();
            sQLiteDatabase.execSQL("ALTER TABLE bookList ADD last_read_time long default 0");
            sQLiteDatabase.execSQL("ALTER TABLE bookList ADD book_buf_begin long");
            sQLiteDatabase.execSQL("ALTER TABLE bookList ADD book_buf_end long default 0");
            sQLiteDatabase.execSQL("ALTER TABLE allBookList  RENAME TO allBookList_temp");
            sQLiteDatabase.execSQL("create table allBookList(_id integer primary key autoincrement not null, book_name text not null, book_path text not null, book_name_firstletter text not null, book_length long, if_opened int default 0, last_modify_time long,parent_path text,sd_root text);");
            String[] strArrA = j.a(this.f982a);
            Cursor cursorRawQuery = sQLiteDatabase.rawQuery("select book_name, book_path, book_name_firstletter, book_length, if_opened, last_modify_time from allBookList_temp", null);
            while (cursorRawQuery != null && cursorRawQuery.moveToNext()) {
                String string = cursorRawQuery.getString(0);
                String string2 = cursorRawQuery.getString(1);
                String string3 = cursorRawQuery.getString(2);
                long j = cursorRawQuery.getLong(3);
                int i = cursorRawQuery.getInt(4);
                long j2 = cursorRawQuery.getLong(5);
                String str = "";
                int length = strArrA.length;
                int i2 = 0;
                while (true) {
                    int i3 = i2;
                    if (i3 >= length) {
                        break;
                    }
                    String str2 = strArrA[i3];
                    if (string2.contains(str2)) {
                        str = str2;
                        break;
                    }
                    i2 = i3 + 1;
                }
                String strSubstring = string2.replace(str, "").substring(1);
                sQLiteDatabase.execSQL("INSERT INTO allBookList (book_name, book_path, book_name_firstletter, book_length, if_opened, last_modify_time, parent_path, sd_root) values ('" + string + "', '" + string2 + "', '" + string3 + "', " + j + ", " + i + ", " + j2 + ", '" + (strSubstring.contains("/") ? strSubstring.substring(0, strSubstring.indexOf("/")) : "") + "', '" + str + "');");
            }
            if (cursorRawQuery != null) {
                cursorRawQuery.close();
            }
            sQLiteDatabase.execSQL("DROP TABLE IF EXISTS allBookList_temp");
            sQLiteDatabase.setTransactionSuccessful();
        } catch (Exception e) {
            com.example.txtreader.a.f.c("TxtReaderContentProvider", "更新数据库出错");
        } finally {
            sQLiteDatabase.endTransaction();
        }
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onCreate(SQLiteDatabase sQLiteDatabase) {
        sQLiteDatabase.execSQL("create table bookList(_id integer primary key autoincrement not null, book_name text not null, book_path text not null, book_length long, book_summary text, book_chapters text, current_chapter_title text, book_progress double not null, last_read_time long default 0, book_buf_begin long, book_buf_end long );");
        sQLiteDatabase.execSQL("create table allBookList(_id integer primary key autoincrement not null, book_name text not null, book_path text not null, book_name_firstletter text not null, book_length long, if_opened int default 0, last_modify_time long,parent_path text,sd_root text);");
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onUpgrade(SQLiteDatabase sQLiteDatabase, int i, int i2) {
        if (i != i2) {
            for (int i3 = i; i3 < i2; i3++) {
                switch (i3) {
                    case 1:
                        b(sQLiteDatabase);
                        break;
                    case 2:
                        a(sQLiteDatabase);
                        break;
                }
            }
        }
        com.example.txtreader.a.f.b("TxtReaderContentProvider", " 数据库版本从 " + i + " 升级到 " + i2);
    }
}
