package com.zhanglv.expense.data.legacy

import com.zhanglv.expense.domain.BackupBudget
import com.zhanglv.expense.domain.BackupCategory
import com.zhanglv.expense.domain.BackupData
import com.zhanglv.expense.domain.BackupTransaction
import com.zhanglv.expense.domain.LedgerException
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant
import java.time.ZoneId

/**
 * 【临时模块】Qt 版（1.0.x）JSON 备份导入器。
 *
 * 旧格式特征：format=zhanglv-expense-backup、schema=1、无 generator 字段；
 * 金额/ID/时间戳以字符串存储、账目只带分类名。导入后即与旧格式彻底脱钩。
 * 若日后不再需要兼容旧备份，删除本文件并移除「备份与恢复」页中的 isLegacyFormat 分支即可。
 */
object LegacyBackupImporter {

    private const val FORMAT = "zhanglv-expense-backup"

    fun isLegacyFormat(raw: String): Boolean {
        val root = runCatching { JSONObject(raw.trimStart('\uFEFF')) }.getOrNull() ?: return false
        return root.optString("format") == FORMAT &&
            root.optInt("schema", -1) == 1 &&
            !root.has("generator")
    }

    fun parse(raw: String): BackupData {
        val root = runCatching { JSONObject(raw.trimStart('\uFEFF')) }
            .getOrElse { fail("不是有效的 JSON") }
        if (root.optString("format") != FORMAT) fail("格式标识不匹配")
        if (root.optInt("schema", -1) != 1) fail("备份版本不受支持")
        if (root.has("generator")) fail("不是旧版备份")

        val categoryArray = root.optJSONArray("categories") ?: fail("缺少分类数据")
        val transactionArray = root.optJSONArray("transactions") ?: fail("缺少账目数据")
        val budgetArray = root.optJSONArray("budgets") ?: fail("缺少预算数据")

        // (type, name) -> 新 id，按首次出现顺序分配
        val categoryMap = LinkedHashMap<Pair<Int, String>, BackupCategory>()
        fun ensureCategory(type: Int, name: String) {
            val key = type to name
            if (categoryMap.containsKey(key)) return
            val sortOrder = categoryMap.size
            categoryMap[key] = BackupCategory(
                id = categoryMap.size + 1L,
                type = type,
                name = name,
                builtin = false,
                sortOrder = sortOrder
            )
        }

        forEachObject(categoryArray, "分类记录格式错误") { item ->
            val type = intValue(item, "type", "分类类型")
            if (type != 0 && type != 1) fail("分类类型不合法")
            val name = item.optString("name").trim()
            if (name.isEmpty()) fail("分类名称不能为空")
            ensureCategory(type, name)
            if (item.optBoolean("builtin", false)) {
                val key = type to name
                categoryMap[key] = categoryMap.getValue(key).copy(builtin = true)
            }
        }

        val transactions = mutableListOf<BackupTransaction>()
        var nextTransactionId = 1L
        forEachObject(transactionArray, "账目记录格式错误") { item ->
            val legacyId = stringLong(item, "id", "账目 id")
            if (legacyId <= 0) fail("账目 id 不合法")
            val type = intValue(item, "type", "账目类型")
            if (type != 0 && type != 1) fail("账目类型不合法")
            val amount = stringLong(item, "amountCents", "账目金额")
            if (amount <= 0) fail("账目金额必须大于 0")
            val createdMs = stringLong(item, "createdMs", "账目日期")
            if (createdMs <= 0) fail("账目日期不合法")
            val categoryName = item.optString("category").trim()
            if (categoryName.isEmpty()) fail("账目分类不能为空")
            val note = item.optString("note").trim()

            ensureCategory(type, categoryName)
            val category = categoryMap.getValue(type to categoryName)
            val day = runCatching {
                Instant.ofEpochMilli(createdMs).atZone(ZoneId.systemDefault()).toLocalDate().toEpochDay()
            }.getOrElse { fail("账目日期不合法") }

            transactions += BackupTransaction(
                id = nextTransactionId++,
                type = type,
                amountCents = amount,
                categoryId = category.id,
                categoryName = category.name,
                note = note,
                dateEpochDay = day,
                createdMs = createdMs
            )
        }

        val budgets = mutableListOf<BackupBudget>()
        forEachObject(budgetArray, "预算记录格式错误") { item ->
            val year = intValue(item, "year", "预算年份")
            val month = intValue(item, "month", "预算月份")
            val type = intValue(item, "type", "预算类型")
            val amount = stringLong(item, "amountCents", "预算金额")
            if (year !in 2000..9999) fail("预算年份不合法")
            if (month !in 1..12) fail("预算月份不合法")
            if (type != 0 && type != 1) fail("预算类型不合法")
            if (amount < 0) fail("预算金额不合法")
            // 旧版允许 0 表示未设置，新库不落 0 预算
            if (amount > 0) {
                budgets += BackupBudget(year, month, type, amount)
            }
        }

        return BackupData(categoryMap.values.toList(), transactions, budgets)
    }

    private fun forEachObject(array: JSONArray, message: String, block: (JSONObject) -> Unit) {
        for (index in 0 until array.length()) {
            val item = array.optJSONObject(index) ?: fail(message)
            block(item)
        }
    }

    private fun fail(message: String): Nothing = throw LedgerException("旧版备份无效：$message")

    /** 旧格式数字字段为字符串，严格按十进制解析。 */
    private fun stringLong(obj: JSONObject, key: String, label: String): Long {
        val raw = obj.opt(key) as? String ?: fail("$label 缺失或类型错误")
        return raw.trim().toLongOrNull() ?: fail("$label 不是合法整数")
    }

    private fun intValue(obj: JSONObject, key: String, label: String): Int {
        return when (val value = obj.opt(key)) {
            is Int -> value
            is Long -> {
                if (value < Int.MIN_VALUE || value > Int.MAX_VALUE) fail("$label 超出范围")
                value.toInt()
            }
            else -> fail("$label 缺失或类型错误")
        }
    }
}
