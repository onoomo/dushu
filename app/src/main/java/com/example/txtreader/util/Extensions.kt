package com.example.txtreader.util

import android.content.Context
import android.widget.Toast

/** 是否处于夜间模式：与原版及阅读页一致，time_mode == 1 表示夜间 */
fun Context.isNightMode(): Boolean =
    getSharedPreferences("reader_settings", Context.MODE_PRIVATE).getInt("time_mode", 0) == 1

fun Context.toast(text: CharSequence, duration: Int = Toast.LENGTH_SHORT) {
    Toast.makeText(this, text, duration).show()
}

fun Context.toast(resId: Int, duration: Int = Toast.LENGTH_SHORT) {
    Toast.makeText(this, resId, duration).show()
}

fun String.trimBom(): String = removePrefix("\uFEFF")

/** 去掉文件名末尾的 .txt 后缀（大小写不敏感） */
fun String.bookNameFromFileName(): String =
    if (length > 4 && substring(length - 4).equals(".txt", ignoreCase = true))
        substring(0, length - 4) else this

fun formatFileSize(bytes: Long): String = when {
    bytes < 1024 -> "$bytes B"
    bytes < 1024 * 1024 -> String.format("%.1f KB", bytes / 1024.0)
    else -> String.format("%.1f MB", bytes / (1024.0 * 1024.0))
}
