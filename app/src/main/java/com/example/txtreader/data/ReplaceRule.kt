package com.example.txtreader.data

/** 净化替换规则：把符合 pattern 的文本替换为 replacement。 */
data class ReplaceRule(
    var enabled: Boolean = true,
    var pattern: String = "",
    var replacement: String = "",
    var isRegex: Boolean = false
) {
    companion object {
        private const val RULE_SEP = '\u0001'
        private const val FIELD_SEP = '\u0002'

        fun serialize(rules: List<ReplaceRule>): String =
            rules.joinToString(RULE_SEP.toString()) {
                listOf(
                    if (it.enabled) "1" else "0",
                    it.pattern,
                    it.replacement,
                    if (it.isRegex) "1" else "0"
                ).joinToString(FIELD_SEP.toString())
            }

        fun deserialize(raw: String): List<ReplaceRule> {
            if (raw.isBlank()) return emptyList()
            return raw.split(RULE_SEP).mapNotNull { part ->
                val f = part.split(FIELD_SEP, limit = 4)
                if (f.size == 4 && f[1].isNotEmpty()) {
                    ReplaceRule(
                        enabled = f[0] == "1",
                        pattern = f[1],
                        replacement = f[2],
                        isRegex = f[3] == "1"
                    )
                } else null
            }
        }
    }
}
