package com.zhanglv.expense.domain

/**
 * 账目 CSV 导出器（纯 Kotlin，可 JVM 单测）。
 * 输出 UTF-8 带 BOM、CRLF 换行、RFC4180 转义；分类与备注做公式注入防护；
 * 金额由 Money.format 输出，恒为正数，收支由「类型」列区分。
 */
object CsvExporter {

    private const val BOM = "\uFEFF"

    fun build(records: List<TransactionRecord>): String {
        val sb = StringBuilder()
        sb.append(BOM)
        sb.append("日期,类型,分类,金额(元),备注\r\n")
        records.forEach { record ->
            sb.append(escape(DateUtil.formatDate(record.date), guardFormula = false)).append(',')
            sb.append(if (record.type == TxType.INCOME) "收入" else "支出").append(',')
            sb.append(escape(record.categoryName, guardFormula = true)).append(',')
            sb.append(escape(record.amountText, guardFormula = false)).append(',')
            sb.append(escape(record.note, guardFormula = true)).append("\r\n")
        }
        return sb.toString()
    }

    /** RFC4180 转义；guardFormula 为 true 时给 = + - @ 开头的文本加前置单引号。 */
    fun escape(text: String, guardFormula: Boolean): String {
        var value = text
        if (guardFormula && value.isNotEmpty()) {
            when (value[0]) {
                '=', '+', '-', '@' -> value = "'" + value
            }
        }
        val needsQuote = value.contains(',') || value.contains('"') ||
            value.contains('\n') || value.contains('\r')
        if (!needsQuote) return value
        return "\"" + value.replace("\"", "\"\"") + "\""
    }
}
