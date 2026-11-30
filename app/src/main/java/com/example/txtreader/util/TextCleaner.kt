package com.example.txtreader.util

import com.example.txtreader.data.ReplaceRule

/**
 * 净化替换：按用户规则对正文做正则/纯文本替换，用于去广告、替换正文内容。
 * 处理顺序：逐条应用启用的规则；正则无效时安全跳过，绝不让一条坏规则导致整章崩溃。
 */
object TextCleaner {

    /** 内置默认规则：常见的盗版站广告/网址/乱码行 */
    val DEFAULT_RULES = listOf(
        ReplaceRule(true, "请记住本书首发域名[：:].*", "", true),
        ReplaceRule(true, "本书由.*?(整理|制作|提供).*?", "", true),
        ReplaceRule(true, "(www\\.|https?://)[^\\s\\u4e00-\\u9fa5]+", "", true),
        ReplaceRule(true, "手机阅读|最新网址|请使用app阅读|APP下载", "", true),
        ReplaceRule(true, "(\\s*\\u3000\\s*){3,}", "\n\n", true)
    )

    fun clean(text: String, rules: List<ReplaceRule>): String {
        var result = text
        for (rule in rules) {
            if (!rule.enabled || rule.pattern.isEmpty()) continue
            result = try {
                if (rule.isRegex) {
                    Regex(rule.pattern).replace(result, rule.replacement)
                } else {
                    result.replace(rule.pattern, rule.replacement)
                }
            } catch (e: Exception) {
                result
            }
        }
        return result
    }
}
