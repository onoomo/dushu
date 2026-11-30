package com.example.txtreader.reader

/**
 * 章节检测器。
 *
 * 8 条正则完全沿用原版 model.b 的 S 数组：
 *  1. 第X章 / 第X卷
 *  2. Chapter/No + 数字
 *  3. ☆ / 楔子 / 参考书目 / (数字)
 *  4. 数字编号行
 *  5. 中文数字 + 顿号/点
 *  6. 番外
 *  7. Part + 编号
 *  8. 上册/尾声/下册/序言/前言/后记/正文
 */
object ChapterDetector {

    data class Chapter(val title: String, val position: Int)

    private val PATTERNS = arrayOf(
        Regex("[^'’”“‘\"，。,.?]*第[\\u0391-\\uFFE50-9一二三四五六七八九十\\s]{1,5}[章|卷]{0,1}.*"),
        Regex(".*(Chapter|No)[\\u0391-\\uFFE50-9\\.]{4}.*"),
        Regex(".*(☆|楔子|参考书目|\\(\\d+\\)).*"),
        Regex("[^'’”“‘\"，。,.?？Mm月：:星期]{0,8}[0-9]{1,4}[^:：。!！…\\u4E00-\\u9FA50-9A-Za-z]*"),
        Regex("[[^'’”“‘\"，。,.?:：？\\u0391-\\uFFE5]|(章|卷)]{1,8}[一二三四五六七八九十]{1,4}[、.:：\\s]+.*"),
        Regex(".*番外[^\\u4E00-\\u9FA5]*"),
        Regex(".*Part[\\u0391-\\uFFE50-9].*"),
        Regex("[\\s]*(上册|尾声|下册|序言|前言|后记|尾声|正文).*")
    )

    /** 判断一行文本是否为章节标题 */
    fun isChapterLine(line: String): Boolean {
        val trimmed = line.trim()
        if (trimmed.length >= 200) return false
        return PATTERNS.any { it.matches(trimmed) }
    }

    /**
     * 从完整文本中扫描章节。为避免误判，章节行需满足：
     * 匹配正则，且长度适中（原版逻辑：>30 字符直接排除，随后再看后续行）。
     */
    fun detect(text: String): List<Chapter> {
        val result = mutableListOf<Chapter>()
        var offset = 0
        text.split('\n').forEach { line ->
            val trimmed = line.trim()
            if (trimmed.isNotEmpty() && trimmed.length <= 30 && isChapterLine(trimmed)) {
                result += Chapter(trimmed, offset)
            }
            offset += line.length + 1
        }
        return result
    }

    /** 将章节列表序列化为可存库的文本（原版以特殊分隔符拼接） */
    fun serialize(chapters: List<Chapter>): String =
        chapters.joinToString("\u0001") { "${it.title}\u0002${it.position}" }

    fun deserialize(raw: String): List<Chapter> {
        if (raw.isBlank()) return emptyList()
        return raw.split('\u0001').mapNotNull { part ->
            val p = part.split('\u0002', limit = 2)
            if (p.size == 2) Chapter(p[0], p[1].toIntOrNull() ?: 0) else null
        }
    }
}
