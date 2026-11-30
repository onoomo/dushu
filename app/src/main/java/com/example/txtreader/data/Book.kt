package com.example.txtreader.data

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * 书籍信息。
 *
 * 对应原版 com.example.txtreader.model.d（Serializable），
 * 字段来自数据库 allBookList / bookList 两张表。
 */
@Parcelize
data class Book(
    var id: Long = 0,
    /** 书名（去掉 .txt 后缀的文件名） */
    var name: String = "",
    /** 文件绝对路径 */
    var path: String = "",
    /** 文件字节数 */
    var length: Long = 0,
    /** 书名首字母（用于拼音排序 / 侧边索引） */
    var firstLetter: String = "#",
    /** 最后修改时间展示文本 */
    var lastModifyTime: String = "",
    /** 书籍摘要（简介，取正文前若干字） */
    var summary: String = "",
    /** 章节列表序列化文本 */
    var chapters: String = "",
    /** 当前章节标题 */
    var currentChapterTitle: String = "",
    /** 阅读进度 0.0 ~ 1.0 */
    var progress: Double = 0.0,
    /** 上次阅读时间戳 */
    var lastReadTime: Long = 0,
    /** 正文缓冲区起始偏移 */
    var bufBegin: Long = 0,
    /** 正文缓冲区结束偏移 */
    var bufEnd: Long = 0,
    /** 是否已加入阅读列表 */
    var opened: Boolean = false,
    /** 相对根目录的父路径 */
    var parentPath: String = "",
    /** SD 卡根目录 */
    var sdRoot: String = ""
) : Parcelable
