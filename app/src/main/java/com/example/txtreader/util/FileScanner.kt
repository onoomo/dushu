package com.example.txtreader.util

import android.os.Environment
import com.example.txtreader.data.Book
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * 扫描本地 TXT 文件（原版 MainActivity 的递归扫描逻辑）。
 */
object FileScanner {

    private val TXT_FILTER = FileFilterExtension { it.isDirectory || it.name.endsWith(".txt", ignoreCase = true) }

    suspend fun scan(root: File = Environment.getExternalStorageDirectory()): List<Book> =
        withContext(Dispatchers.IO) {
            val result = mutableListOf<Book>()
            val fmt = SimpleDateFormat("MM月dd日", Locale.getDefault())
            val rootPath = root.absolutePath
            walk(root, rootPath, fmt, result)
            result
        }

    private fun walk(dir: File, rootPath: String, fmt: SimpleDateFormat, out: MutableList<Book>) {
        val children = dir.listFiles(TXT_FILTER) ?: return
        for (file in children) {
            if (file.isDirectory) {
                walk(file, rootPath, fmt, out)
            } else {
                val name = file.name.bookNameFromFileName()
                out += Book(
                    name = name,
                    path = file.absolutePath,
                    length = file.length(),
                    firstLetter = PinyinUtils.firstLetter(name).uppercase(),
                    lastModifyTime = fmt.format(file.lastModified()),
                    parentPath = file.parent?.replace(rootPath, "")?.removePrefix("/") ?: "",
                    sdRoot = rootPath
                )
            }
        }
    }

    fun listDir(dir: File): List<File> =
        dir.listFiles(TXT_FILTER)?.sortedWith(compareBy({ !it.isDirectory }, { it.name })) ?: emptyList()

    private class FileFilterExtension(private val predicate: (File) -> Boolean) : java.io.FileFilter {
        override fun accept(pathname: File) = predicate(pathname)
    }
}
