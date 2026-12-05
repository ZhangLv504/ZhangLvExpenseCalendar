package com.zhanglv.expense.data.legacy

import com.zhanglv.expense.domain.BackupCodec
import com.zhanglv.expense.domain.LedgerException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class LegacyBackupImporterTest {

    private val dayMs: Long =
        LocalDate.of(2026, 12, 4).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

    private fun legacyJson(budgetCents: String = "0"): String = """
        {
          "format": "zhanglv-expense-backup",
          "schema": 1,
          "transactions": [
            {"id":"1","type":0,"amountCents":"1234","category":"餐饮","note":"早餐","createdMs":"$dayMs"},
            {"id":"2","type":0,"amountCents":"500","category":"自定义","note":"","createdMs":"$dayMs"}
          ],
          "categories": [
            {"type":0,"name":"餐饮","builtin":true}
          ],
          "budgets": [
            {"year":2026,"month":12,"type":0,"amountCents":"$budgetCents"}
          ]
        }
    """.trimIndent()

    @Test
    fun `识别旧格式并映射分类编号`() {
        val raw = legacyJson()
        assertTrue(LegacyBackupImporter.isLegacyFormat(raw))
        val data = LegacyBackupImporter.parse(raw)
        assertEquals(2, data.categories.size)
        assertEquals("餐饮", data.categories[0].name)
        assertTrue(data.categories[0].builtin)
        assertEquals("自定义", data.categories[1].name)
        assertFalse(data.categories[1].builtin)
        assertEquals(2, data.transactions.size)
        assertEquals(data.categories[0].id, data.transactions[0].categoryId)
        assertEquals(data.categories[1].id, data.transactions[1].categoryId)
        assertEquals(1234L, data.transactions[0].amountCents)
        assertEquals(LocalDate.of(2026, 12, 4).toEpochDay(), data.transactions[0].dateEpochDay)
        assertEquals("早餐", data.transactions[0].note)
    }

    @Test
    fun `旧版零预算被忽略`() {
        val data = LegacyBackupImporter.parse(legacyJson(budgetCents = "0"))
        assertTrue(data.budgets.isEmpty())

        val withBudget = LegacyBackupImporter.parse(legacyJson(budgetCents = "20000"))
        assertEquals(1, withBudget.budgets.size)
        assertEquals(20000L, withBudget.budgets[0].amountCents)
    }

    @Test
    fun `新版备份不会被当作旧格式`() {
        val raw = BackupCodec.build(
            com.zhanglv.expense.domain.BackupData(emptyList(), emptyList(), emptyList())
        )
        assertFalse(LegacyBackupImporter.isLegacyFormat(raw))
    }

    @Test
    fun `旧版金额字符串非法时整体失败`() {
        val raw = legacyJson().replace("\"1234\"", "\"12.34\"")
        val error = runCatching { LegacyBackupImporter.parse(raw) }.exceptionOrNull()
        assertTrue(error is LedgerException)
        assertTrue(error!!.message!!.contains("账目金额"))
    }

    @Test
    fun `旧版缺少数据段时失败`() {
        val raw = """{"format":"zhanglv-expense-backup","schema":1,"transactions":[],"categories":[]}"""
        val error = runCatching { LegacyBackupImporter.parse(raw) }.exceptionOrNull()
        assertTrue(error is LedgerException)
        assertTrue(error!!.message!!.contains("预算"))
    }
}
