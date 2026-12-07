package com.zhanglv.expense.domain

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupCipherTest {

    @Test
    fun `加密后可原样解密（含中文与金额）`() {
        val plain = """{"format":"zhanglv-expense-backup","schema":3,"note":"餐饮 12.34 元"}"""
        val encrypted = BackupCipher.encrypt(plain)
        assertTrue(BackupCipher.isEncrypted(encrypted))
        assertEquals(plain, BackupCipher.decrypt(encrypted))
    }

    @Test
    fun `同一明文两次加密结果不同`() {
        val plain = "hello"
        val first = BackupCipher.encrypt(plain)
        val second = BackupCipher.encrypt(plain)
        assertNotEquals(first, second)
        assertEquals(plain, BackupCipher.decrypt(first))
        assertEquals(plain, BackupCipher.decrypt(second))
    }

    @Test
    fun `密文中不含明文`() {
        val plain = "SECRET-PLAINTEXT-123456"
        val encrypted = BackupCipher.encrypt(plain)
        assertFalse(encrypted.contains(plain))
    }

    @Test
    fun `篡改密文后拒绝解密`() {
        val encrypted = BackupCipher.encrypt("hello")
        val root = JSONObject(encrypted)
        val payload = root.getString("payload")
        root.put("payload", payload.dropLast(4) + "AAAA")
        val error = runCatching { BackupCipher.decrypt(root.toString()) }.exceptionOrNull()
        assertTrue(error is LedgerException)
        assertTrue(error!!.message!!.contains("解密失败"))
    }

    @Test
    fun `非加密信封被识别并拒绝`() {
        val plain = """{"format":"zhanglv-expense-backup","schema":3}"""
        assertFalse(BackupCipher.isEncrypted(plain))
        val error = runCatching { BackupCipher.decrypt(plain) }.exceptionOrNull()
        assertTrue(error is LedgerException)
    }

    @Test
    fun `含私密资产的完整备份加密往返后可解析`() {
        val data = BackupData(
            categories = listOf(BackupCategory(1, 0, "餐饮", true, 0)),
            transactions = emptyList(),
            budgets = emptyList(),
            assets = listOf(
                BackupAsset(1, "存款", 500000, "", 1000, 2000, 0),
                BackupAsset(2, "房贷", 300000, "", 1000, 2000, 1)
            )
        )
        val json = BackupCodec.build(data, exportedAt = 1765000000000)
        val parsed = BackupCodec.parse(BackupCipher.decrypt(BackupCipher.encrypt(json)))
        assertEquals(2, parsed.assets.size)
        assertEquals(0, parsed.assets[0].kind)
        assertEquals(1, parsed.assets[1].kind)
        assertEquals(500000L, parsed.assets[0].amountCents)
    }
}
