package com.example.txtreader.data

import android.content.Context
import android.content.SharedPreferences

/**
 * 阅读设置，键值与原版 reader_settings / main_top_pref 完全一致，
 * 保证与原版数据兼容。新增字段用于「高度自定义 / 净化替换 / 翻页模式」。
 */
data class ReaderSettings(
    var textSize: Float = 20f,
    var lineSpacing: Float = 1.3f,
    var paragraphSpacing: Int = 20,
    var letterSpacing: Int = 0,
    var marginSpace: Int = 20,
    var textColor: Int = 0xFF333333.toInt(),
    var bgColor: Int = 0xFFE6E6E6.toInt(),
    var typefacePath: String = "",
    var brightnessDay: Int = -1,
    var brightnessNight: Int = -1,
    var brightnessMode: Int = 0,
    var timeMode: Int = 0,              // 0 白天, 1 夜间
    var autoDayNight: Boolean = false,
    var pageAnimSwitch: Boolean = true,
    var pageWay: Int = 0,               // 0 左右, 1 上下
    var lastTimeModeChangeDate: String = "",
    // —— 高度自定义 ——
    var textBold: Boolean = false,      // 字体加粗
    var traditional: Boolean = false,   // 简繁转换（正文转繁体）
    var bgPreset: Int = 0,              // 预设背景方案索引
    // —— 翻页模式 —— 0 覆盖, 1 仿真, 2 滑动, 3 滚动
    var pageAnim: Int = 0,
    // —— 净化替换 ——
    var cleanEnabled: Boolean = false   // 是否启用净化替换
)

val BG_PRESETS = intArrayOf(
    0xFFE6E6E6.toInt(), // 0 默认浅灰
    0xFFF5E9D6.toInt(), // 1 羊皮纸
    0xFFD6E8D0.toInt(), // 2 护眼绿
    0xFFFFFFFF.toInt(), // 3 纯白
    0xFF1A1A1A.toInt(), // 4 夜间黑
    0xFF23272E.toInt()  // 5 深蓝灰
)

class PreferencesManager(context: Context) {

    private val readerPrefs: SharedPreferences =
        context.getSharedPreferences("reader_settings", Context.MODE_PRIVATE)
    private val topPrefs: SharedPreferences =
        context.getSharedPreferences("main_top_pref", Context.MODE_PRIVATE)

    fun loadReaderSettings(): ReaderSettings = ReaderSettings(
        textSize = readerPrefs.getFloat("reader_settings_textsize", 20f),
        lineSpacing = readerPrefs.getFloat("reader_settings_linespace", 1.3f),
        paragraphSpacing = readerPrefs.getInt("reader_settings_paragraphspace", 20),
        letterSpacing = readerPrefs.getInt("reader_settings_textspace", 0),
        marginSpace = readerPrefs.getInt("reader_settings_marginspace", 20),
        textColor = readerPrefs.getInt("reader_settings_textcolor", 0xFF333333.toInt()),
        bgColor = readerPrefs.getInt("reader_settings_bgcolor", 0xFFE6E6E6.toInt()),
        typefacePath = readerPrefs.getString("reader_settings_typeface", "") ?: "",
        brightnessDay = readerPrefs.getInt("screen_brightness_mode", -1),
        brightnessNight = readerPrefs.getInt("reader_settings_brightness_day", -1),
        timeMode = readerPrefs.getInt("time_mode", 0),
        autoDayNight = readerPrefs.getBoolean("auto_day_night_switch", false),
        pageAnimSwitch = readerPrefs.getBoolean("page_anim_switch", true),
        pageWay = readerPrefs.getInt("page_way", 0),
        lastTimeModeChangeDate = readerPrefs.getString("last_time_mode_change_date", "") ?: "",
        textBold = readerPrefs.getBoolean("reader_text_bold", false),
        traditional = readerPrefs.getBoolean("reader_traditional", false),
        bgPreset = readerPrefs.getInt("reader_bg_preset", 0),
        pageAnim = readerPrefs.getInt("reader_page_anim", 0),
        cleanEnabled = readerPrefs.getBoolean("reader_clean_enabled", false)
    )

    fun saveReaderSettings(s: ReaderSettings) {
        readerPrefs.edit()
            .putFloat("reader_settings_textsize", s.textSize)
            .putFloat("reader_settings_linespace", s.lineSpacing)
            .putInt("reader_settings_paragraphspace", s.paragraphSpacing)
            .putInt("reader_settings_textspace", s.letterSpacing)
            .putInt("reader_settings_marginspace", s.marginSpace)
            .putInt("reader_settings_textcolor", s.textColor)
            .putInt("reader_settings_bgcolor", s.bgColor)
            .putString("reader_settings_typeface", s.typefacePath)
            .putInt("screen_brightness_mode", s.brightnessDay)
            .putInt("reader_settings_brightness_day", s.brightnessNight)
            .putInt("time_mode", s.timeMode)
            .putBoolean("auto_day_night_switch", s.autoDayNight)
            .putBoolean("page_anim_switch", s.pageAnimSwitch)
            .putInt("page_way", s.pageWay)
            .putString("last_time_mode_change_date", s.lastTimeModeChangeDate)
            .putBoolean("reader_text_bold", s.textBold)
            .putBoolean("reader_traditional", s.traditional)
            .putInt("reader_bg_preset", s.bgPreset)
            .putInt("reader_page_anim", s.pageAnim)
            .putBoolean("reader_clean_enabled", s.cleanEnabled)
            .apply()
    }

    /** 明暗模式：0 白天，1 夜间（与原版 time_mode 键一致） */
    var timeMode: Int
        get() = readerPrefs.getInt("time_mode", 0)
        set(value) = readerPrefs.edit().putInt("time_mode", value).apply()

    var topText: String
        get() = topPrefs.getString("main_top_text", "") ?: ""
        set(value) = topPrefs.edit().putString("main_top_text", value).apply()

    var topPicturePath: String
        get() = topPrefs.getString("main_top_picture_path", "") ?: ""
        set(value) = topPrefs.edit().putString("main_top_picture_path", value).apply()

    var firstTimeOpen: Boolean
        get() = topPrefs.getBoolean("if_first_time_open", true)
        set(value) = topPrefs.edit().putBoolean("if_first_time_open", value).apply()

    var firstTimeRead: Boolean
        get() = topPrefs.getBoolean("if_first_time_read", true)
        set(value) = topPrefs.edit().putBoolean("if_first_time_read", value).apply()

    // —— 净化替换规则 ——
    var replaceRulesRaw: String
        get() = readerPrefs.getString("reader_replace_rules", "") ?: ""
        set(value) = readerPrefs.edit().putString("reader_replace_rules", value).apply()
}
