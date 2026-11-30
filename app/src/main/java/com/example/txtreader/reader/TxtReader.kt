package com.example.txtreader.reader

import android.graphics.Paint
import com.example.txtreader.data.ReplaceRule
import com.example.txtreader.util.ChineseConverter
import com.example.txtreader.util.TextCleaner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.RandomAccessFile
import java.nio.charset.Charset

/**
 * TXT 阅读引擎（Kotlin 重写版）。
 *
 * 对应原版 com.example.txtreader.model.b：负责
 *  - 按检测到的编码读取文件正文
 *  - 章节识别
 *  - 根据画布尺寸与排版参数进行分页
 *  - 维护阅读进度
 *
 * 相比原版的 MappedByteBuffer 逐字节扫描，这里按“字符”分页，
 * 逻辑更清晰，同时保留页码/偏移/章节映射的核心能力。
 */
class TxtReader(
    val file: File,
    settings: ReaderSettingsProvider
) {
    /** 由外部提供当前排版设置，便于动态调整字号后重新分页 */
    interface ReaderSettingsProvider {
        val textSize: Float
        val lineSpacing: Float
        val paragraphSpacing: Int
        val letterSpacing: Int
        val marginSpace: Int
        val typefacePath: String
    }

    var charsetName: String = "GB2312"
        private set

    var fullText: String = ""
        private set

    var chapters: List<ChapterDetector.Chapter> = emptyList()
        private set

    /** 分页结果：每页记录起止字符偏移与标题 */
    data class Page(val start: Int, val end: Int, val chapterIndex: Int)

    private var pages: List<Page> = emptyList()
    private var currentPage = 0

    /**
     * 载入文件正文并检测编码。
     * @param rules 净化替换规则（仅 cleanEnabled 时非空）
     * @param traditional 是否把正文转为繁体
     */
    suspend fun load(
        rules: List<ReplaceRule> = emptyList(),
        traditional: Boolean = false
    ): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            charsetName = CharsetDetector.detect(file)
            val cs: Charset = CharsetDetector.charsetOf(charsetName)
            val bytes = RandomAccessFile(file, "r").use { raf ->
                ByteArray(raf.length().toInt()).also { raf.readFully(it) }
            }
            fullText = String(bytes, cs)
            // 去掉 BOM 字符
            if (fullText.isNotEmpty() && fullText[0] == '\uFEFF') fullText = fullText.substring(1)
            // 净化替换：去广告 / 替换正文
            if (rules.isNotEmpty()) fullText = TextCleaner.clean(fullText, rules)
            // 简繁转换：正文转繁体
            if (traditional) fullText = ChineseConverter.toTraditional(fullText)
            // 处理后再识别章节，保证章节偏移与净化后的正文一致
            chapters = ChapterDetector.detect(fullText)
            true
        }.getOrElse { false }
    }

    /**
     * 分页。charsPerPage 由外部依据 View 尺寸与 Paint 测量结果计算后传入。
     */
    fun paginate(charsPerPage: Int) {
        if (charsPerPage <= 0 || fullText.isEmpty()) {
            pages = emptyList()
            return
        }
        val result = mutableListOf<Page>()
        var pos = 0
        var chapterIdx = -1
        val len = fullText.length
        while (pos < len) {
            var end = (pos + charsPerPage).coerceAtMost(len)
            // 尽量在换行处断开，避免截断段落观感
            if (end < len) {
                val nl = fullText.indexOf('\n', startIndex = end - minOf(200, charsPerPage))
                if (nl in (pos + charsPerPage / 2) until end) end = nl + 1
            }
            // 更新章节索引：若本页起点越过了下一章起点
            while (chapterIdx + 1 < chapters.size && chapters[chapterIdx + 1].position <= pos) {
                chapterIdx++
            }
            result += Page(pos, end, chapterIdx)
            pos = end
        }
        pages = result
    }

    val pageCount: Int get() = pages.size

    fun pageText(index: Int): String {
        if (index !in pages.indices) return ""
        val p = pages[index]
        return fullText.substring(p.start, p.end)
    }

    fun currentPageText(): String = pageText(currentPage)

    fun goTo(index: Int) {
        currentPage = index.coerceIn(0, maxOf(0, pages.size - 1))
    }

    fun nextPage(): Boolean {
        if (currentPage < pages.size - 1) { currentPage++; return true }
        return false
    }

    fun prevPage(): Boolean {
        if (currentPage > 0) { currentPage--; return true }
        return false
    }

    fun getPageIndex(): Int = currentPage

    fun getProgress(): Double =
        if (pages.isEmpty()) 0.0 else (currentPage + 1).toDouble() / pages.size

    fun seekToProgress(progress: Double) {
        if (pages.isEmpty()) return
        currentPage = (progress * pages.size).toInt().coerceIn(0, pages.size - 1)
    }

    fun currentChapterTitle(): String =
        if (currentPage in pages.indices && pages[currentPage].chapterIndex >= 0)
            chapters[pages[currentPage].chapterIndex].title
        else ""

    /** 依据 Paint 与可用宽高，估算每页字符数 */
    fun measureCharsPerPage(paint: Paint, width: Int, height: Int, settings: ReaderSettingsProvider): Int {
        val sample = "测"
        val charW = paint.measureText(sample).toInt().coerceAtLeast(1) + settings.letterSpacing
        val lineH = (paint.fontSpacing * settings.lineSpacing).toInt().coerceAtLeast(1)
        val usableW = (width - settings.marginSpace * 2).coerceAtLeast(charW)
        val usableH = (height - settings.marginSpace * 2).coerceAtLeast(lineH)
        val charsPerLine = usableW / charW
        val linesPerPage = usableH / lineH
        return (charsPerLine * linesPerPage).toInt().coerceAtLeast(1)
    }

    /** 按搜索词定位第一个命中的页码 */
    fun findPage(query: String): Int {
        if (query.isBlank()) return -1
        val idx = fullText.indexOf(query, ignoreCase = true)
        if (idx < 0) return -1
        return pages.indexOfFirst { idx in it.start until it.end }.let { if (it >= 0) it else 0 }
    }
}
