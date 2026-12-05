package com.zhanglv.expense.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class CsvExporterTest {

    @Test
    fun `空列表也输出表头与BOM`() {
        val csv = CsvExporter.build(emptyList())
        assertTrue(csv.startsWith("\uFEFF日期,类型,分类,金额(元),备注\r\n"))
    }

    @Test
    fun `文本字段公式注入防护`() {
        assertEquals("'=1+1", CsvExporter.escape("=1+1", guardFormula = true))
        assertEquals("'+86", CsvExporter.escape("+86", guardFormula = true))
        assertEquals("'-测试", CsvExporter.escape("-测试", guardFormula = true))
        assertEquals("'@name", CsvExporter.escape("@name", guardFormula = true))
        // 金额列不启用防护
        assertEquals("-12.34", CsvExporter.escape("-12.34", guardFormula = false))
    }

    @Test
    fun `RFC4180 转义逗号引号换行`() {
        assertEquals("\"a,b\"", CsvExporter.escape("a,b", guardFormula = true))
        assertEquals("\"他说\"\"好\"\"\"", CsvExporter.escape("他说\"好\"", guardFormula = false))
        assertEquals("\"第一行\n第二行\"", CsvExporter.escape("第一行\n第二行", guardFormula = false))
    }

    @Test
    fun `整条记录输出`() {
        val record = TransactionRecord(
            id = 1,
            type = TxType.EXPENSE,
            amountCents = 1234,
            categoryId = 1,
            categoryName = "餐饮",
            note = "早餐,含\"豆浆\"",
            date = LocalDate.of(2026, 12, 4),
            createdMs = 0
        )
        val csv = CsvExporter.build(listOf(record))
        assertTrue(csv.contains("2026-12-04,支出,餐饮,12.34,\"早餐,含\"\"豆浆\"\"\"\r\n"))
    }

    @Test
    fun `收入行类型与正数金额`() {
        val record = TransactionRecord(
            id = 2,
            type = TxType.INCOME,
            amountCents = 500000,
            categoryId = 2,
            categoryName = "工资",
            note = "",
            date = LocalDate.of(2026, 12, 5),
            createdMs = 0
        )
        val csv = CsvExporter.build(listOf(record))
        assertTrue(csv.contains("2026-12-05,收入,工资,5000.00,\r\n"))
    }
}
