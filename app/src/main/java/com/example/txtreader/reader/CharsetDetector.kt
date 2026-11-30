package com.example.txtreader.reader

import java.io.File
import java.io.FileInputStream

/**
 * 文本编码检测。原版使用 b.a.a.c（jcharset 库），
 * 这里实现一个等价的 BOM + 统计检测，覆盖中文 txt 常见编码：
 * UTF-8 / UTF-16LE / UTF-16BE / GBK(GB2312)。
 */
object CharsetDetector {

    /** 与原版一致的编码名，供 String(bytes, charset) 使用 */
    fun detect(file: File): String {
        if (!file.exists()) return "GB2312"
        FileInputStream(file).use { input ->
            val head = ByteArray(4096)
            val n = input.read(head)
            if (n <= 0) return "GB2312"
            val bytes = head.copyOf(n)

            // BOM 优先
            if (bytes.size >= 3 && bytes[0] == 0xEF.toByte() && bytes[1] == 0xBB.toByte() && bytes[2] == 0xBF.toByte())
                return "UTF-8"
            if (bytes.size >= 2 && bytes[0] == 0xFF.toByte() && bytes[1] == 0xFE.toByte()) return "UTF-16LE"
            if (bytes.size >= 2 && bytes[0] == 0xFE.toByte() && bytes[1] == 0xFF.toByte()) return "UTF-16BE"

            // UTF-8 合法性统计
            if (isValidUtf8(bytes)) return "UTF-8"

            // UTF-16 无 BOM 启发式：偶数位为 0 的比例高 => BE，奇数位为 0 => LE
            val len = bytes.size - bytes.size % 2
            if (len > 8) {
                var evenZero = 0; var oddZero = 0
                for (i in 0 until len step 2) {
                    if (bytes[i] == 0.toByte()) evenZero++
                    if (bytes[i + 1] == 0.toByte()) oddZero++
                }
                val half = len / 2
                if (evenZero > half * 0.6) return "UTF-16BE"
                if (oddZero > half * 0.6) return "UTF-16LE"
            }
            return "GB2312"
        }
    }

    fun charsetOf(name: String) = try {
        java.nio.charset.Charset.forName(name)
    } catch (e: Exception) {
        java.nio.charset.Charset.forName("GBK")
    }

    private fun isValidUtf8(bytes: ByteArray): Boolean {
        var i = 0
        var valid = 0
        var invalid = 0
        while (i < bytes.size) {
            val b = bytes[i].toInt() and 0xFF
            when {
                b <= 0x7F -> { i += 1; valid++ }
                b in 0xC2..0xDF -> {
                    if (i + 1 >= bytes.size) { invalid++; break }
                    val b1 = bytes[i + 1].toInt() and 0xFF
                    if (b1 in 0x80..0xBF) { i += 2; valid++ } else { invalid++; i++ }
                }
                b in 0xE0..0xEF -> {
                    if (i + 2 >= bytes.size) { invalid++; break }
                    val b1 = bytes[i + 1].toInt() and 0xFF
                    val b2 = bytes[i + 2].toInt() and 0xFF
                    if (b1 in 0x80..0xBF && b2 in 0x80..0xBF) { i += 3; valid++ } else { invalid++; i++ }
                }
                b == 0xF0 -> {
                    if (i + 3 >= bytes.size) { invalid++; break }
                    val b1 = bytes[i + 1].toInt() and 0xFF
                    val b2 = bytes[i + 2].toInt() and 0xFF
                    val b3 = bytes[i + 3].toInt() and 0xFF
                    if (b1 in 0x90..0xBF && b2 in 0x80..0xBF && b3 in 0x80..0xBF) { i += 4; valid++ } else { invalid++; i++ }
                }
                else -> { invalid++; i++ }
            }
        }
        return valid > 0 && invalid.toDouble() / (valid + invalid) < 0.02
    }
}
