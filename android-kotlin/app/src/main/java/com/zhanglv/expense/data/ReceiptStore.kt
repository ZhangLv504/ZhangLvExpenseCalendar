package com.zhanglv.expense.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.zhanglv.expense.domain.LedgerException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

/** 新建或恢复后的凭证图片文件信息。 */
data class ReceiptFile(
    val fileName: String,
    val mimeType: String,
    val sizeBytes: Long
)

/**
 * 账目凭证图片存储：复制到应用私有目录并压缩为 JPEG。
 * Room 只保存元数据，相册 content:// URI 不会长期保留，避免权限失效。
 */
class ReceiptStore(context: Context) {

    private val appContext = context.applicationContext
    private val rootDir = File(appContext.filesDir, "receipts")

    suspend fun saveFromUri(transactionId: Long, uri: Uri): ReceiptFile = withContext(Dispatchers.IO) {
        val resolver = appContext.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            ?: throw LedgerException("无法读取所选图片")

        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            throw LedgerException("图片格式不受支持")
        }
        val sampleSize = computeSampleSize(bounds.outWidth, bounds.outHeight)
        val bitmap = resolver.openInputStream(uri)?.use { input ->
            BitmapFactory.decodeStream(input, null, BitmapFactory.Options().apply {
                inSampleSize = sampleSize
            })
        } ?: throw LedgerException("无法解码所选图片")

        try {
            if (bitmap.width <= 0 || bitmap.height <= 0) {
                throw LedgerException("图片解码失败")
            }
            val bytes = ByteArrayOutputStream().use { output ->
                if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 82, output)) {
                    throw LedgerException("图片压缩失败")
                }
                output.toByteArray()
            }
            if (bytes.isEmpty() || bytes.size > MAX_BYTES) {
                throw LedgerException("图片过大，请选择 8 MB 以内的图片")
            }
            val fileName = "${UUID.randomUUID()}.jpg"
            writeBytes(transactionId, fileName, bytes)
            ReceiptFile(fileName, MIME_JPEG, bytes.size.toLong())
        } finally {
            bitmap.recycle()
        }
    }

    suspend fun saveBytes(transactionId: Long, fileName: String, bytes: ByteArray) =
        withContext(Dispatchers.IO) {
            if (bytes.isEmpty() || bytes.size > MAX_BYTES) {
                throw LedgerException("备份中的凭证图片过大或损坏")
            }
            writeBytes(transactionId, fileName, bytes)
        }

    fun fileFor(transactionId: Long, fileName: String): File = safeFile(transactionId, fileName)

    suspend fun readBytes(transactionId: Long, fileName: String): ByteArray =
        withContext(Dispatchers.IO) {
            val file = safeFile(transactionId, fileName)
            if (!file.exists()) throw LedgerException("凭证图片文件丢失：$fileName")
            file.readBytes()
        }

    suspend fun delete(transactionId: Long, fileName: String) = withContext(Dispatchers.IO) {
        safeFile(transactionId, fileName).delete()
    }

    suspend fun deleteAll() = withContext(Dispatchers.IO) {
        if (rootDir.exists()) {
            rootDir.listFiles()?.forEach { dir ->
                if (dir.isDirectory) dir.listFiles()?.forEach { runCatching { it.delete() } }
                runCatching { dir.delete() }
            }
        }
    }

    suspend fun deleteAllForTransaction(transactionId: Long) = withContext(Dispatchers.IO) {
        val dir = File(rootDir, transactionId.toString())
        if (dir.exists()) {
            dir.listFiles()?.forEach { runCatching { it.delete() } }
            runCatching { dir.delete() }
        }
    }

    private fun writeBytes(transactionId: Long, fileName: String, bytes: ByteArray) {
        val file = safeFile(transactionId, fileName)
        file.parentFile?.mkdirs()
        FileOutputStream(file).use { it.write(bytes) }
    }

    private fun safeFile(transactionId: Long, fileName: String): File {
        if (!FILE_NAME.matches(fileName)) throw LedgerException("凭证文件名不合法")
        return File(File(rootDir, transactionId.toString()), fileName)
    }

    private fun computeSampleSize(width: Int, height: Int): Int {
        val maxDimension = maxOf(width, height)
        var sample = 1
        while (maxDimension / sample > MAX_DIMENSION) {
            sample *= 2
        }
        return sample.coerceAtLeast(1)
    }

    private companion object {
        const val MIME_JPEG = "image/jpeg"
        const val MAX_DIMENSION = 1600
        const val MAX_BYTES = 8 * 1024 * 1024
        val FILE_NAME = Regex("""[a-f0-9-]{36}\.jpg""")
    }
}
