package com.zhanglv.expense.domain

import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec
import org.json.JSONObject

/**
 * 备份文件的轻量加密层：AES-256-GCM + PBKDF2WithHmacSHA256。
 *
 * 说明：应用完全离线、没有账号体系，密钥由内置口令派生，目的是让备份文件不可直接阅读、
 * 防止误传误看；它**不是**抗专业攻击的强安全方案。加密后的文件仍是 JSON 信封，
 * 导入时由 [decrypt] 解密后再交给 [BackupCodec] 严格校验。
 */
object BackupCipher {

    const val FORMAT = "zhanglv-expense-backup-encrypted"
    const val VERSION = 1
    const val KDF = "PBKDF2WithHmacSHA256"

    private const val APP_SECRET = "ZhangLv-Expense|offline-ledger|2026"
    private const val ITERATIONS = 100_000
    private const val MIN_ITERATIONS = 10_000
    private const val MAX_ITERATIONS = 1_000_000
    private const val KEY_BITS = 256
    private const val SALT_BYTES = 16
    private const val IV_BYTES = 12
    private const val TAG_BITS = 128
    private const val TRANSFORMATION = "AES/GCM/NoPadding"

    private val random = SecureRandom()

    /** 将明文备份加密为 JSON 信封字符串。 */
    fun encrypt(plainText: String): String {
        val salt = ByteArray(SALT_BYTES).also(random::nextBytes)
        val iv = ByteArray(IV_BYTES).also(random::nextBytes)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(
            Cipher.ENCRYPT_MODE,
            SecretKeySpec(deriveKey(salt, ITERATIONS), "AES"),
            GCMParameterSpec(TAG_BITS, iv)
        )
        val encrypted = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
        return JSONObject()
            .put("format", FORMAT)
            .put("version", VERSION)
            .put("kdf", KDF)
            .put("iterations", ITERATIONS)
            .put("salt", encode(salt))
            .put("iv", encode(iv))
            .put("payload", encode(encrypted))
            .toString()
    }

    /** 是否为加密信封（用于区分旧版明文备份）。 */
    fun isEncrypted(raw: String): Boolean {
        val root = runCatching { JSONObject(raw.trimStart('\uFEFF')) }.getOrNull() ?: return false
        return root.optString("format") == FORMAT
    }

    /** 解密并返回明文备份；格式不符、被篡改或损坏时抛出 [LedgerException]。 */
    fun decrypt(raw: String): String {
        val root = runCatching { JSONObject(raw.trimStart('\uFEFF')) }
            .getOrElse { fail("不是有效的备份文件") }
        if (root.optString("format") != FORMAT) fail("不是加密的备份文件")
        if (root.optInt("version", -1) != VERSION) fail("加密备份版本不受支持")
        if (root.optString("kdf") != KDF) fail("不支持的密钥派生算法")
        val iterations = root.optInt("iterations", -1)
        if (iterations !in MIN_ITERATIONS..MAX_ITERATIONS) fail("密钥派生参数不合法")
        val salt = decode(root.optString("salt")) ?: fail("盐值缺失或损坏")
        val iv = decode(root.optString("iv")) ?: fail("初始向量缺失或损坏")
        val payload = decode(root.optString("payload")) ?: fail("密文缺失或损坏")
        if (iv.size != IV_BYTES) fail("初始向量长度不合法")

        val plain = runCatching {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(
                Cipher.DECRYPT_MODE,
                SecretKeySpec(deriveKey(salt, iterations), "AES"),
                GCMParameterSpec(TAG_BITS, iv)
            )
            cipher.doFinal(payload)
        }.getOrElse { fail("解密失败：文件已损坏或被修改") }
        return String(plain, Charsets.UTF_8)
    }

    private fun deriveKey(salt: ByteArray, iterations: Int): ByteArray {
        val spec = PBEKeySpec(APP_SECRET.toCharArray(), salt, iterations, KEY_BITS)
        return SecretKeyFactory.getInstance(KDF).generateSecret(spec).encoded
    }

    private fun encode(bytes: ByteArray): String = Base64.getEncoder().encodeToString(bytes)

    private fun decode(text: String): ByteArray? =
        if (text.isEmpty()) null else runCatching { Base64.getDecoder().decode(text) }.getOrNull()

    private fun fail(message: String): Nothing = throw LedgerException("备份文件无效：$message")
}
