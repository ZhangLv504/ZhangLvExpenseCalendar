package com.zhanglv.expense.domain

/**
 * 金额工具：全链路以 Long 表示“分”，禁止使用 Float/Double。
 * 解析与格式化均按字符串逐字符处理，不经过任何浮点运算。
 */
object Money {

    /**
     * 将用户输入的金额文本解析为“分”，解析失败返回 null。
     * 支持：可选前导 '-' / '+'、整数部分、可选小数点 + 最多两位小数。
     * 允许 "5" / "5.2" / "5.20" / "-0.01"；拒绝空串、多余小数位、非法字符与溢出。
     */
    fun parse(text: String): Long? {
        val s = text.trim()
        if (s.isEmpty()) return null

        var i = 0
        var negative = false
        when (s[0]) {
            '-' -> {
                negative = true
                i++
            }
            '+' -> i++
        }
        if (i >= s.length) return null

        var whole = 0L
        var wholeDigits = 0
        while (i < s.length && s[i] in '0'..'9') {
            val d = s[i] - '0'
            if (whole > (Long.MAX_VALUE - d) / 10) return null // 整数部分溢出
            whole = whole * 10 + d
            wholeDigits++
            i++
        }

        var frac = 0L // 两位小数，例如 ".05" -> 5
        var fracDigits = 0
        if (i < s.length && s[i] == '.') {
            i++
            while (i < s.length && s[i] in '0'..'9') {
                if (fracDigits >= 2) {
                    // 第三位小数：直接拒绝，不做四舍五入，保证账目精确
                    return null
                }
                frac = frac * 10 + (s[i] - '0')
                fracDigits++
                i++
            }
        }

        if (i != s.length) return null // 残留非法字符
        if (wholeDigits == 0 && fracDigits == 0) return null // 只有符号或只有小数点

        if (fracDigits == 1) frac *= 10 // ".5" -> 50 分

        if (whole > (Long.MAX_VALUE - frac) / 100) return null
        val magnitude = whole * 100 + frac

        return if (negative) -magnitude else magnitude
    }

    /** 解析失败时返回 0。 */
    fun parseOrZero(text: String): Long = parse(text) ?: 0L

    /**
     * 将“分”格式化为元字符串，固定保留两位小数，例如 1234 -> "12.34"，-5 -> "-0.05"。
     */
    fun format(cents: Long): String {
        val negative = cents < 0
        // 用无符号取绝对值，避免 Long.MIN_VALUE 取负溢出
        val magnitude: ULong = if (negative) (-(cents + 1)).toULong() + 1uL else cents.toULong()
        val whole = magnitude / 100uL
        val frac = (magnitude % 100uL).toInt()
        val fracText = frac.toString().padStart(2, '0')
        return (if (negative) "-" else "") + whole.toString() + "." + fracText
    }
}
