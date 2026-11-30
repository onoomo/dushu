package com.example.txtreader.data

import android.content.ContentProvider
import android.content.ContentUris
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.net.Uri

/**
 * 书籍 ContentProvider，保留原版的 URI 契约，便于外部应用/组件访问。
 *
 * URI:
 *  content://<authority>/bookList       全部阅读列表
 *  content://<authority>/bookList/#     单条阅读列表
 *  content://<authority>/allBookList    全部扫描到的书
 *  content://<authority>/allBookList/#  单条
 */
class BookContentProvider : ContentProvider() {

    companion object {
        private const val AUTHORITY = "com.example.txtreader"
        private const val BOOK_LIST = 1
        private const val BOOK_LIST_ID = 2
        private const val ALL_LIST = 3
        private const val ALL_LIST_ID = 4

        val URI_ALL: Uri = Uri.parse("content://$AUTHORITY/allBookList")
        val URI_BOOK: Uri = Uri.parse("content://$AUTHORITY/bookList")

        private val MATCHER = UriMatcher(UriMatcher.NO_MATCH).apply {
            addURI(AUTHORITY, "bookList", BOOK_LIST)
            addURI(AUTHORITY, "bookList/#", BOOK_LIST_ID)
            addURI(AUTHORITY, "allBookList", ALL_LIST)
            addURI(AUTHORITY, "allBookList/#", ALL_LIST_ID)
        }

        private fun tableAndSelection(uri: Uri, selection: String?): Pair<String, String?> {
            val table: String
            val where: String?
            when (MATCHER.match(uri)) {
                BOOK_LIST -> { table = BookDatabase.TABLE_BOOK; where = selection }
                BOOK_LIST_ID -> {
                    table = BookDatabase.TABLE_BOOK
                    where = appendId("_id = ${uri.lastPathSegment}", selection)
                }
                ALL_LIST -> { table = BookDatabase.TABLE_ALL; where = selection }
                ALL_LIST_ID -> {
                    table = BookDatabase.TABLE_ALL
                    where = appendId("_id = ${uri.lastPathSegment}", selection)
                }
                else -> throw IllegalArgumentException("Unknown URI $uri")
            }
            return table to where
        }

        private fun appendId(idClause: String, selection: String?): String =
            if (selection.isNullOrBlank()) idClause else "$idClause AND ($selection)"
    }

    private lateinit var dbHelper: BookDatabase

    override fun onCreate(): Boolean {
        dbHelper = BookDatabase(context!!)
        return true
    }

    override fun query(
        uri: Uri, projection: Array<String>?, selection: String?,
        selectionArgs: Array<String>?, sortOrder: String?
    ): Cursor {
        val (table, where) = tableAndSelection(uri, selection)
        val cursor = dbHelper.readableDatabase.query(
            table, projection, where, selectionArgs, null, null, sortOrder
        )
        cursor.setNotificationUri(context!!.contentResolver, uri)
        return cursor
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri {
        val table = when (MATCHER.match(uri)) {
            BOOK_LIST -> BookDatabase.TABLE_BOOK
            ALL_LIST -> BookDatabase.TABLE_ALL
            else -> throw IllegalArgumentException("Illegal URI $uri")
        }
        val id = dbHelper.writableDatabase.insert(table, null, values)
        val inserted = ContentUris.withAppendedId(uri, id)
        context!!.contentResolver.notifyChange(inserted, null)
        return inserted
    }

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<String>?): Int {
        val (table, where) = tableAndSelection(uri, selection)
        val count = dbHelper.writableDatabase.delete(table, where, selectionArgs)
        context!!.contentResolver.notifyChange(uri, null)
        return count
    }

    override fun update(
        uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<String>?
    ): Int {
        val (table, where) = tableAndSelection(uri, selection)
        val count = dbHelper.writableDatabase.update(table, values, where, selectionArgs)
        context!!.contentResolver.notifyChange(uri, null)
        return count
    }

    override fun getType(uri: Uri): String = when (MATCHER.match(uri)) {
        BOOK_LIST, ALL_LIST -> "vnd.android.cursor.dir/vnd.example.txtreader"
        BOOK_LIST_ID, ALL_LIST_ID -> "vnd.android.cursor.item/vnd.example.txtreader"
        else -> throw IllegalArgumentException("Unknown URI $uri")
    }
}
