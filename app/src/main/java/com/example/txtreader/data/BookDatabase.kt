package com.example.txtreader.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * 书籍数据库。
 *
 * 表结构完全沿用原版（数据库名 TXTReader，版本 3）：
 * - allBookList：所有扫描到的 txt 文件
 * - bookList：加入阅读列表的书及阅读进度
 */
class BookDatabase(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME = "TXTReader"
        const val DATABASE_VERSION = 3

        const val TABLE_ALL = "allBookList"
        const val TABLE_BOOK = "bookList"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE bookList(
              _id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
              book_name TEXT NOT NULL,
              book_path TEXT NOT NULL,
              book_length LONG,
              book_summary TEXT,
              book_chapters TEXT,
              current_chapter_title TEXT,
              book_progress DOUBLE NOT NULL,
              last_read_time LONG DEFAULT 0,
              book_buf_begin LONG,
              book_buf_end LONG
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE allBookList(
              _id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
              book_name TEXT NOT NULL,
              book_path TEXT NOT NULL,
              book_name_firstletter TEXT NOT NULL,
              book_length LONG,
              if_opened INT DEFAULT 0,
              last_modify_time LONG,
              parent_path TEXT,
              sd_root TEXT
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // 原版升级逻辑（v1->v2 增列并重建 allBookList；v2->v3 回填 parent_path）
        // 这里用更简洁的方式：重建为当前 schema，保留数据。
        if (oldVersion < 2) {
            ensureColumn(db, TABLE_BOOK, "last_read_time", "LONG DEFAULT 0")
            ensureColumn(db, TABLE_BOOK, "book_buf_begin", "LONG")
            ensureColumn(db, TABLE_BOOK, "book_buf_end", "LONG DEFAULT 0")
        }
        if (oldVersion < 3) {
            ensureColumn(db, TABLE_ALL, "parent_path", "TEXT")
            ensureColumn(db, TABLE_ALL, "sd_root", "TEXT")
        }
    }

    private fun ensureColumn(db: SQLiteDatabase, table: String, column: String, type: String) {
        val cursor = db.rawQuery("PRAGMA table_info($table)", null)
        val exists = use(cursor) { c ->
            val idx = c.getColumnIndex("name")
            generateSequence { if (c.moveToNext()) c.getString(idx) else null }.any { it == column }
        }
        if (!exists) db.execSQL("ALTER TABLE $table ADD COLUMN $column $type")
    }
}

private fun <T> use(cursor: android.database.Cursor, block: (android.database.Cursor) -> T): T {
    try {
        return block(cursor)
    } finally {
        cursor.close()
    }
}
