package com.zhanglv.expense.domain

import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.util.Base64

/**
 * 备份编解码（当前 schema=4，generator=kotlin）。
 * schema=2 增加私密资产，schema=3 增加私密记录类型（资产/负债），schema=4 增加账目凭证图片；
 * 读取时兼容 schema=1（无私密数据）、schema=2（全部视为资产）与 schema=3（无凭证图片）。
 * 严格校验：格式标识、版本、字段范围、引用关系任一不合法即整体失败，不产生部分导入。
 */
object BackupCodec {

    const val FORMAT = "zhanglv-expense-backup"
    const val SCHEMA = 4
    private const val MIN_SCHEMA = 1
    const val GENERATOR = "kotlin"

    private val MIN_DAY = LocalDate.of(1900, 1, 1).toEpochDay()
    private val MAX_DAY = LocalDate.of(2200, 12, 31).toEpochDay()
    private val RECEIPT_FILE_NAME = Regex("""[a-f0-9-]{36}\.jpg""")
    private const val MAX_RECEIPT_BYTES = 8L * 1024L * 1024L

    fun build(data: BackupData, exportedAt: Long = System.currentTimeMillis()): String {
        val root = JSONObject()
        root.put("format", FORMAT)
        root.put("schema", SCHEMA)
        root.put("generator", GENERATOR)
        root.put("exportedAt", exportedAt)

        val categories = JSONArray()
        data.categories.forEach { item ->
            categories.put(
                JSONObject()
                    .put("id", item.id)
                    .put("type", item.type)
                    .put("name", item.name)
                    .put("builtin", item.builtin)
                    .put("sortOrder", item.sortOrder)
            )
        }
        root.put("categories", categories)

        val transactions = JSONArray()
        data.transactions.forEach { item ->
            transactions.put(
                JSONObject()
                    .put("id", item.id)
                    .put("type", item.type)
                    .put("amountCents", item.amountCents)
                    .put("categoryId", item.categoryId)
                    .put("categoryName", item.categoryName)
                    .put("note", item.note)
                    .put("dateEpochDay", item.dateEpochDay)
                    .put("createdMs", item.createdMs)
            )
        }
        root.put("transactions", transactions)

        val budgets = JSONArray()
        data.budgets.forEach { item ->
            budgets.put(
                JSONObject()
                    .put("year", item.year)
                    .put("month", item.month)
                    .put("type", item.type)
                    .put("amountCents", item.amountCents)
            )
        }
        root.put("budgets", budgets)

        val assets = JSONArray()
        data.assets.forEach { item ->
            assets.put(
                JSONObject()
                    .put("id", item.id)
                    .put("label", item.label)
                    .put("amountCents", item.amountCents)
                    .put("note", item.note)
                    .put("createdMs", item.createdMs)
                    .put("updatedMs", item.updatedMs)
                    .put("kind", item.kind)
            )
        }
        root.put("assets", assets)

        val receipts = JSONArray()
        data.receipts.forEach { item ->
            receipts.put(
                JSONObject()
                    .put("id", item.id)
                    .put("transactionId", item.transactionId)
                    .put("fileName", item.fileName)
                    .put("mimeType", item.mimeType)
                    .put("sizeBytes", item.sizeBytes)
                    .put("createdMs", item.createdMs)
                    .put("bytesBase64", item.bytesBase64)
            )
        }
        root.put("receipts", receipts)

        return root.toString()
    }

    /** 是否为当前 App 可识别的格式（schema=1 旧备份也视为可识别）。 */
    fun isNewFormat(raw: String): Boolean {
        val root = runCatching { JSONObject(raw) }.getOrNull() ?: return false
        return root.optString("format") == FORMAT &&
            root.optInt("schema", -1) in MIN_SCHEMA..SCHEMA &&
            root.optString("generator") == GENERATOR
    }

    fun parse(raw: String): BackupData {
        val root = runCatching { JSONObject(raw.trimStart('\uFEFF')) }
            .getOrElse { fail("不是有效的 JSON") }
        if (root.optString("format") != FORMAT) fail("格式标识不匹配")
        val schema = root.optInt("schema", -1)
        if (schema !in MIN_SCHEMA..SCHEMA) fail("备份版本不受支持")
        if (root.optString("generator") != GENERATOR) fail("生成器标识不匹配")

        val categoryArray = root.optJSONArray("categories") ?: fail("缺少分类数据")
        val transactionArray = root.optJSONArray("transactions") ?: fail("缺少账目数据")
        val budgetArray = root.optJSONArray("budgets") ?: fail("缺少预算数据")

        val categories = mutableListOf<BackupCategory>()
        val categoryIds = mutableSetOf<Long>()
        val categoryKeys = mutableSetOf<Pair<Int, String>>()
        for (index in 0 until categoryArray.length()) {
            val item = categoryArray.optJSONObject(index) ?: fail("分类记录格式错误")
            val id = longValue(item, "id", "分类 id")
            if (id <= 0) fail("分类 id 不合法")
            if (!categoryIds.add(id)) fail("分类 id 重复")
            val type = intValue(item, "type", "分类类型")
            if (type != 0 && type != 1) fail("分类类型不合法")
            val name = item.optString("name").trim()
            if (name.isEmpty()) fail("分类名称不能为空")
            if (!categoryKeys.add(type to name)) fail("分类名称重复")
            val builtin = item.opt("builtin") as? Boolean ?: false
            val sortOrder = intValue(item, "sortOrder", "分类排序号")
            categories += BackupCategory(id, type, name, builtin, sortOrder)
        }

        val categoryById = categories.associateBy { it.id }
        val transactions = mutableListOf<BackupTransaction>()
        val transactionIds = mutableSetOf<Long>()
        for (index in 0 until transactionArray.length()) {
            val item = transactionArray.optJSONObject(index) ?: fail("账目记录格式错误")
            val id = longValue(item, "id", "账目 id")
            if (id <= 0) fail("账目 id 不合法")
            if (!transactionIds.add(id)) fail("账目 id 重复")
            val type = intValue(item, "type", "账目类型")
            if (type != 0 && type != 1) fail("账目类型不合法")
            val amount = longValue(item, "amountCents", "账目金额")
            if (amount <= 0) fail("账目金额必须大于 0")
            val categoryId = longValue(item, "categoryId", "账目分类")
            val category = categoryById[categoryId] ?: fail("账目引用了不存在的分类")
            if (category.type != type) fail("账目分类类型不一致")
            val note = item.optString("note")
            val day = longValue(item, "dateEpochDay", "账目日期")
            if (day < MIN_DAY || day > MAX_DAY) fail("账目日期超出允许范围")
            val createdMs = longValue(item, "createdMs", "账目创建时间")
            if (createdMs <= 0) fail("账目创建时间不合法")
            transactions += BackupTransaction(
                id = id,
                type = type,
                amountCents = amount,
                categoryId = categoryId,
                categoryName = category.name,
                note = note,
                dateEpochDay = day,
                createdMs = createdMs
            )
        }

        val budgets = mutableListOf<BackupBudget>()
        val budgetKeys = mutableSetOf<Triple<Int, Int, Int>>()
        for (index in 0 until budgetArray.length()) {
            val item = budgetArray.optJSONObject(index) ?: fail("预算记录格式错误")
            val year = intValue(item, "year", "预算年份")
            val month = intValue(item, "month", "预算月份")
            val type = intValue(item, "type", "预算类型")
            val amount = longValue(item, "amountCents", "预算金额")
            if (year !in 2000..9999) fail("预算年份不合法")
            if (month !in 1..12) fail("预算月份不合法")
            if (type != 0 && type != 1) fail("预算类型不合法")
            if (amount <= 0) fail("预算金额必须大于 0")
            if (!budgetKeys.add(Triple(year, month, type))) fail("预算记录重复")
            budgets += BackupBudget(year, month, type, amount)
        }

        // 旧备份（schema=1）没有资产字段，视为空；新备份必须带 assets 数组。
        val assets = mutableListOf<BackupAsset>()
        val assetArray = if (schema >= 2) {
            root.optJSONArray("assets") ?: fail("缺少资产数据")
        } else {
            null
        }
        if (assetArray != null) {
            val assetIds = mutableSetOf<Long>()
            for (index in 0 until assetArray.length()) {
                val item = assetArray.optJSONObject(index) ?: fail("资产记录格式错误")
                val id = longValue(item, "id", "资产 id")
                if (id <= 0) fail("资产 id 不合法")
                if (!assetIds.add(id)) fail("资产 id 重复")
                val label = item.optString("label").trim()
                if (label.isEmpty()) fail("资产名称不能为空")
                val amount = longValue(item, "amountCents", "资产金额")
                if (amount < 0) fail("资产金额不能为负")
                val note = item.optString("note")
                val createdMs = longValue(item, "createdMs", "资产创建时间")
                val updatedMs = longValue(item, "updatedMs", "资产更新时间")
                if (createdMs <= 0 || updatedMs <= 0) fail("资产时间不合法")
                val kind = if (schema >= 3) {
                    intValue(item, "kind", "记录类型").also {
                        if (it != 0 && it != 1) fail("记录类型不合法")
                    }
                } else {
                    0
                }
                assets += BackupAsset(id, label, amount, note, createdMs, updatedMs, kind)
            }
        }

        val receipts = mutableListOf<BackupReceipt>()
        val receiptArray = if (schema >= 4) {
            root.optJSONArray("receipts") ?: fail("缺少凭证图片数据")
        } else {
            null
        }
        if (receiptArray != null) {
            val receiptIds = mutableSetOf<Long>()
            for (index in 0 until receiptArray.length()) {
                val item = receiptArray.optJSONObject(index) ?: fail("凭证图片记录格式错误")
                val id = longValue(item, "id", "凭证 id")
                if (id <= 0 || !receiptIds.add(id)) fail("凭证 id 不合法或重复")
                val transactionId = longValue(item, "transactionId", "凭证所属账目")
                if (transactionId !in transactionIds) fail("凭证引用了不存在的账目")
                val fileName = item.optString("fileName")
                if (!RECEIPT_FILE_NAME.matches(fileName)) fail("凭证文件名不合法")
                val mimeType = item.optString("mimeType")
                if (mimeType != "image/jpeg") fail("凭证图片类型不受支持")
                val sizeBytes = longValue(item, "sizeBytes", "凭证图片大小")
                if (sizeBytes <= 0 || sizeBytes > MAX_RECEIPT_BYTES) fail("凭证图片大小不合法")
                val createdMs = longValue(item, "createdMs", "凭证创建时间")
                if (createdMs <= 0) fail("凭证创建时间不合法")
                val encoded = item.optString("bytesBase64")
                if (encoded.isEmpty()) fail("凭证图片内容缺失")
                val decoded = runCatching { Base64.getDecoder().decode(encoded) }
                    .getOrElse { fail("凭证图片内容损坏") }
                if (decoded.isEmpty() || decoded.size.toLong() != sizeBytes) {
                    fail("凭证图片内容与大小不一致")
                }
                receipts += BackupReceipt(
                    id, transactionId, fileName, mimeType, sizeBytes, createdMs, encoded
                )
            }
        }

        return BackupData(categories, transactions, budgets, assets, receipts)
    }

    private fun fail(message: String): Nothing = throw LedgerException("备份文件无效：$message")

    private fun longValue(obj: JSONObject, key: String, label: String): Long {
        return when (val value = obj.opt(key)) {
            is Int -> value.toLong()
            is Long -> value
            is Double -> {
                if (value.isNaN() || value.isInfinite() || value != Math.floor(value)) {
                    fail("$label 必须为整数")
                }
                value.toLong()
            }
            null -> fail("$label 缺失")
            else -> fail("$label 类型错误")
        }
    }

    private fun intValue(obj: JSONObject, key: String, label: String): Int {
        val value = longValue(obj, key, label)
        if (value < Int.MIN_VALUE || value > Int.MAX_VALUE) fail("$label 超出范围")
        return value.toInt()
    }
}
