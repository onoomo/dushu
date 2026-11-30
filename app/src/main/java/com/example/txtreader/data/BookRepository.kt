package com.example.txtreader.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 书籍数据仓库。封装原版通过 ContentProvider 执行的增删改查。
 */
class BookRepository(context: Context) {

    private val dbHelper = BookDatabase(context)

    suspend fun queryAllBooks(): List<Book> = withContext(Dispatchers.IO) {
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            BookDatabase.TABLE_ALL, null, null, null, null, null,
            "book_name_firstletter ASC, book_name ASC"
        )
        cursor.use { mapAll(it) }
    }

    suspend fun queryReadingList(): List<Book> = withContext(Dispatchers.IO) {
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery(
            """SELECT b.*, a.book_name_firstletter, a.parent_path, a.sd_root
               FROM ${BookDatabase.TABLE_BOOK} b
               LEFT JOIN ${BookDatabase.TABLE_ALL} a ON b.book_path = a.book_path
               ORDER BY b.last_read_time DESC""", null
        )
        cursor.use { mapJoined(it) }
    }

    suspend fun findByPath(path: String): Book? = withContext(Dispatchers.IO) {
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            BookDatabase.TABLE_ALL, null, "book_path = ?", arrayOf(path), null, null, null
        )
        cursor.use { c -> if (c.moveToFirst()) mapOne(c) else null }
    }

    suspend fun insertAll(book: Book): Long = withContext(Dispatchers.IO) {
        val db = dbHelper.writableDatabase
        db.insert(BookDatabase.TABLE_ALL, null, ContentValues().apply {
            put("book_name", book.name)
            put("book_path", book.path)
            put("book_name_firstletter", book.firstLetter)
            put("book_length", book.length)
            put("if_opened", if (book.opened) 1 else 0)
            put("last_modify_time", book.lastModifyTime)
            put("parent_path", book.parentPath)
            put("sd_root", book.sdRoot)
        })
    }

    suspend fun addToReadingList(book: Book): Long = withContext(Dispatchers.IO) {
        val db = dbHelper.writableDatabase
        val existing = db.query(
            BookDatabase.TABLE_BOOK, null, "book_path = ?", arrayOf(book.path), null, null, null
        )
        val already = existing.use { it.count > 0 }
        if (already) return@withContext -1L

        val row = db.insert(BookDatabase.TABLE_BOOK, null, ContentValues().apply {
            put("book_name", book.name)
            put("book_path", book.path)
            put("book_length", book.length)
            put("book_summary", book.summary)
            put("book_chapters", book.chapters)
            put("current_chapter_title", book.currentChapterTitle)
            put("book_progress", book.progress)
            put("last_read_time", System.currentTimeMillis())
        })
        db.update(
            BookDatabase.TABLE_ALL,
            ContentValues().apply { put("if_opened", 1) },
            "book_path = ?", arrayOf(book.path)
        )
        row
    }

    suspend fun updateProgress(
        path: String,
        progress: Double,
        chapterTitle: String,
        chapters: String,
        bufBegin: Long,
        bufEnd: Long
    ) = withContext(Dispatchers.IO) {
        val db = dbHelper.writableDatabase
        db.update(
            BookDatabase.TABLE_BOOK,
            ContentValues().apply {
                put("book_progress", progress)
                put("current_chapter_title", chapterTitle)
                put("book_chapters", chapters)
                put("book_buf_begin", bufBegin)
                put("book_buf_end", bufEnd)
                put("last_read_time", System.currentTimeMillis())
            },
            "book_path = ?", arrayOf(path)
        )
    }

    suspend fun deleteBook(path: String, alsoDeleteFile: Boolean = false): Int =
        withContext(Dispatchers.IO) {
            val db = dbHelper.writableDatabase
            db.delete(BookDatabase.TABLE_BOOK, "book_path = ?", arrayOf(path))
            val count = db.delete(BookDatabase.TABLE_ALL, "book_path = ?", arrayOf(path))
            if (alsoDeleteFile) runCatching { java.io.File(path).delete() }
            count
        }

    suspend fun updateOpened(path: String, opened: Boolean) = withContext(Dispatchers.IO) {
        dbHelper.writableDatabase.update(
            BookDatabase.TABLE_ALL,
            ContentValues().apply { put("if_opened", if (opened) 1 else 0) },
            "book_path = ?", arrayOf(path)
        )
    }

    private fun mapAll(c: Cursor): List<Book> {
        val list = mutableListOf<Book>()
        while (c.moveToNext()) list.add(mapOne(c))
        return list
    }

    private fun mapOne(c: Cursor) = Book(
        id = c.getLong(c.getColumnIndexOrThrow("_id")),
        name = c.getString(c.getColumnIndexOrThrow("book_name")),
        path = c.getString(c.getColumnIndexOrThrow("book_path")),
        length = c.getLong(c.getColumnIndexOrThrow("book_length")),
        firstLetter = c.getString(c.getColumnIndexOrThrow("book_name_firstletter")),
        lastModifyTime = c.getString(c.getColumnIndexOrThrow("last_modify_time")),
        opened = c.getInt(c.getColumnIndexOrThrow("if_opened")) == 1,
        parentPath = c.getStringSafe("parent_path"),
        sdRoot = c.getStringSafe("sd_root")
    )

    private fun mapJoined(c: Cursor): List<Book> {
        val list = mutableListOf<Book>()
        while (c.moveToNext()) {
            list.add(
                Book(
                    id = c.getLong(c.getColumnIndexOrThrow("_id")),
                    name = c.getString(c.getColumnIndexOrThrow("book_name")),
                    path = c.getString(c.getColumnIndexOrThrow("book_path")),
                    length = c.getLong(c.getColumnIndexOrThrow("book_length")),
                    summary = c.getStringSafe("book_summary"),
                    chapters = c.getStringSafe("book_chapters"),
                    currentChapterTitle = c.getStringSafe("current_chapter_title"),
                    progress = runCatching { c.getDouble(c.getColumnIndexOrThrow("book_progress")) }
                        .getOrDefault(0.0),
                    lastReadTime = c.getLongSafe("last_read_time"),
                    bufBegin = c.getLongSafe("book_buf_begin"),
                    bufEnd = c.getLongSafe("book_buf_end"),
                    firstLetter = c.getStringSafe("book_name_firstletter"),
                    parentPath = c.getStringSafe("parent_path"),
                    sdRoot = c.getStringSafe("sd_root")
                )
            )
        }
        return list
    }
}

private fun Cursor.getStringSafe(name: String): String {
    val idx = getColumnIndex(name)
    return if (idx >= 0 && !isNull(idx)) getString(idx) else ""
}

private fun Cursor.getLongSafe(name: String): Long {
    val idx = getColumnIndex(name)
    return if (idx >= 0 && !isNull(idx)) getLong(idx) else 0L
}
