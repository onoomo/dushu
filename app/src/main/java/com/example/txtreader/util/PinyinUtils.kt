package com.example.txtreader.util

/**
 * 汉字转拼音首字母。
 *
 * 原版使用 a.a.a.a 里的 pinyin 库 + unicode_to_hanyu_pinyin.txt 数据表。
 * 这里使用 Unicode 汉字区间做近似：常用汉字按 GB2312 一级字库顺序，
 * 其拼音首字母可通过区位码推断；其余字符归入 #。
 *
 * 为了不引入重型依赖，采用一个精简的边界表；对排序用途已足够。
 */
object PinyinUtils {

    private val boundaries = intArrayOf(
        0xB0A1, 0xB0C5, 0xB2C1, 0xB4EE, 0xB6EA, 0xB7A2, 0xB8C1, 0xB9FE,
        0xBBF7, 0xBFA6, 0xC0AC, 0xC2E8, 0xC4C3, 0xC5B6, 0xC5BE, 0xC6DA,
        0xC8BB, 0xC8F6, 0xCBFA, 0xCDDA, 0xCEF4, 0xD1B9, 0xD4D1
    )
    private val letters = charArrayOf(
        'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'J', 'K', 'L', 'M',
        'N', 'O', 'P', 'Q', 'R', 'S', 'T', 'W', 'X', 'Y', 'Z'
    )

    /** 取字符串首个有效字符的首字母（大写），非汉字/英文返回 # */
    fun firstLetter(input: String): String {
        val s = input.trimStart(' ', '\u00A0', '\u3000', '\uFEFF')
        if (s.isEmpty()) return "#"
        val c = s[0]
        if (c in 'a'..'z') return c.uppercaseChar().toString()
        if (c in 'A'..'Z') return c.toString()
        if (c in '0'..'9') return "#"

        // GB2312 区位码推断
        val code = gb2312Code(c) ?: return "#"
        for (i in boundaries.indices) {
            if (code < boundaries[i]) return letters[i].toString()
        }
        return "Z"
    }

    private fun gb2312Code(c: Char): Int? = runCatching {
        val bytes = String(charArrayOf(c)).toByteArray(charset("GB2312"))
        if (bytes.size >= 2) (bytes[0].toInt() and 0xFF) shl 8 or (bytes[1].toInt() and 0xFF) else null
    }.getOrNull()
}
