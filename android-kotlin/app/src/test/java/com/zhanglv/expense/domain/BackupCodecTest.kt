package com.zhanglv.expense.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Base64

class BackupCodecTest {

    private fun sampleData(): BackupData = BackupData(
        categories = listOf(
            BackupCategory(id = 1, type = 0, name = "餐饮", builtin = true, sortOrder = 0),
            BackupCategory(id = 2, type = 1, name = "工资", builtin = true, sortOrder = 0)
        ),
        transactions = listOf(
            BackupTransaction(1, 0, 1234, 1, "餐饮", "早餐", 20400, 1765000000000),
            BackupTransaction(2, 1, 500000, 2, "工资", "", 20401, 1765000000001)
        ),
        budgets = listOf(
            BackupBudget(2026, 12, 0, 20000)
        ),
        assets = listOf(
            BackupAsset(1, "银行存款", 5000000, "工资卡", 1765000000000, 1765000000002, 0),
            BackupAsset(2, "房贷", 3000000, "", 1765000000003, 1765000000004, 1)
        )
    )

    @Test
    fun `构建后可原样解析`() {
        val json = BackupCodec.build(sampleData(), exportedAt = 1765000000000)
        assertTrue(BackupCodec.isNewFormat(json))
        val parsed = BackupCodec.parse(json)
        assertEquals(2, parsed.categories.size)
        assertEquals(2, parsed.transactions.size)
        assertEquals(1, parsed.budgets.size)
        assertEquals(1234L, parsed.transactions[0].amountCents)
        assertEquals("餐饮", parsed.transactions[0].categoryName)
        assertEquals(20000L, parsed.budgets[0].amountCents)
        assertEquals(2, parsed.assets.size)
        assertEquals("银行存款", parsed.assets[0].label)
        assertEquals(5000000L, parsed.assets[0].amountCents)
        assertEquals(0, parsed.assets[0].kind)
        assertEquals(1, parsed.assets[1].kind)
    }

    @Test
    fun `schema4 凭证图片可往返`() {
        val bytes = byteArrayOf(1, 2, 3, 4)
        val data = sampleData().copy(
            receipts = listOf(
                BackupReceipt(
                    id = 1,
                    transactionId = 1,
                    fileName = "11111111-1111-1111-1111-111111111111.jpg",
                    mimeType = "image/jpeg",
                    sizeBytes = bytes.size.toLong(),
                    createdMs = 1765000000002,
                    bytesBase64 = Base64.getEncoder().encodeToString(bytes)
                )
            )
        )

        val parsed = BackupCodec.parse(BackupCodec.build(data, exportedAt = 1765000000000))

        assertEquals(4, BackupCodec.SCHEMA)
        assertEquals(1, parsed.receipts.size)
        assertEquals(1L, parsed.receipts[0].transactionId)
        assertEquals(bytes.size.toLong(), parsed.receipts[0].sizeBytes)
        assertEquals(data.receipts[0].bytesBase64, parsed.receipts[0].bytesBase64)
    }

    @Test
    fun `旧版 schema1 备份没有资产也能解析`() {
        val json = """{"format":"zhanglv-expense-backup","schema":1,"generator":"kotlin","categories":[],"transactions":[],"budgets":[]}"""
        assertTrue(BackupCodec.isNewFormat(json))
        val parsed = BackupCodec.parse(json)
        assertEquals(0, parsed.assets.size)
    }

    @Test
    fun `schema2 备份的私密记录默认为资产`() {
        val json = """{"format":"zhanglv-expense-backup","schema":2,"generator":"kotlin","categories":[],"transactions":[],"budgets":[],"assets":[{"id":1,"label":"存款","amountCents":100,"note":"","createdMs":1,"updatedMs":2}]}"""
        assertTrue(BackupCodec.isNewFormat(json))
        val parsed = BackupCodec.parse(json)
        assertEquals(1, parsed.assets.size)
        assertEquals(0, parsed.assets[0].kind)
    }

    @Test
    fun `私密记录类型非法时拒绝`() {
        val json = BackupCodec.build(
            sampleData().copy(
                assets = listOf(BackupAsset(1, "存款", 100, "", 1765000000000, 1765000000001, 2))
            )
        )
        val error = runCatching { BackupCodec.parse(json) }.exceptionOrNull()
        assertTrue(error is LedgerException)
        assertTrue(error!!.message!!.contains("记录类型"))
    }

    @Test
    fun `资产金额为负时拒绝`() {
        val json = BackupCodec.build(
            sampleData().copy(
                assets = listOf(BackupAsset(1, "存款", -1, "", 1765000000000, 1765000000001))
            )
        )
        val error = runCatching { BackupCodec.parse(json) }.exceptionOrNull()
        assertTrue(error is LedgerException)
        assertTrue(error!!.message!!.contains("资产金额"))
    }

    @Test
    fun `格式标识不符时拒绝`() {
        val json = """{"format":"other","schema":1,"generator":"kotlin","categories":[],"transactions":[],"budgets":[]}"""
        val error = runCatching { BackupCodec.parse(json) }.exceptionOrNull()
        assertTrue(error is LedgerException)
        assertTrue(error!!.message!!.contains("格式标识"))
    }

    @Test
    fun `账目引用不存在的分类时拒绝`() {
        val json = BackupCodec.build(
            sampleData().copy(
                transactions = listOf(
                    BackupTransaction(1, 0, 1234, 99, "不存在", "", 20400, 1765000000000)
                )
            )
        )
        val error = runCatching { BackupCodec.parse(json) }.exceptionOrNull()
        assertTrue(error is LedgerException)
        assertTrue(error!!.message!!.contains("不存在的分类"))
    }

    @Test
    fun `金额为零时拒绝`() {
        val json = BackupCodec.build(
            sampleData().copy(
                transactions = listOf(
                    BackupTransaction(1, 0, 0, 1, "餐饮", "", 20400, 1765000000000)
                )
            )
        )
        val error = runCatching { BackupCodec.parse(json) }.exceptionOrNull()
        assertTrue(error is LedgerException)
        assertTrue(error!!.message!!.contains("金额"))
    }

    @Test
    fun `重复分类名称时拒绝`() {
        val json = BackupCodec.build(
            sampleData().copy(
                categories = listOf(
                    BackupCategory(1, 0, "餐饮", true, 0),
                    BackupCategory(2, 0, "餐饮", false, 1)
                )
            )
        )
        val error = runCatching { BackupCodec.parse(json) }.exceptionOrNull()
        assertTrue(error is LedgerException)
        assertTrue(error!!.message!!.contains("分类名称重复"))
    }
}
