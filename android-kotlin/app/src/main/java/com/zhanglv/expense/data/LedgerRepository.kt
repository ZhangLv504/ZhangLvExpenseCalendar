package com.zhanglv.expense.data

import android.net.Uri
import androidx.room.withTransaction
import com.zhanglv.expense.domain.AssetKind
import com.zhanglv.expense.domain.AssetRecord
import com.zhanglv.expense.domain.CategoryRecord
import com.zhanglv.expense.domain.CategoryStat
import com.zhanglv.expense.domain.DateUtil
import com.zhanglv.expense.domain.BackupAsset
import com.zhanglv.expense.domain.BackupBudget
import com.zhanglv.expense.domain.BackupCategory
import com.zhanglv.expense.domain.BackupData
import com.zhanglv.expense.domain.BackupReceipt
import com.zhanglv.expense.domain.BackupTransaction
import com.zhanglv.expense.domain.LedgerException
import com.zhanglv.expense.domain.MonthPoint
import com.zhanglv.expense.domain.NewTransaction
import com.zhanglv.expense.domain.ReceiptRecord
import com.zhanglv.expense.domain.TransactionRecord
import com.zhanglv.expense.domain.TxType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.YearMonth
import java.util.Base64

/** 账本数据访问入口：UI 只经由它读写 SQLite。 */
class LedgerRepository(
    private val db: LedgerDatabase,
    private val categoryDao: CategoryDao,
    private val transactionDao: TransactionDao,
    private val budgetDao: BudgetDao,
    private val assetDao: AssetDao,
    private val receiptDao: ReceiptDao,
    private val receiptStore: ReceiptStore
) {

    /** 指定年月的账目（按日期倒序），金额单位：分。 */
    fun observeMonth(year: Int, month: Int): Flow<List<TransactionRecord>> {
        val startDay = DateUtil.toEpochDay(DateUtil.monthStart(year, month))
        val endDay = DateUtil.toEpochDay(DateUtil.monthEnd(year, month))
        return transactionDao.observeByMonth(startDay, endDay)
            .map { rows -> rows.map { it.toRecord() } }
    }

    fun observeCategories(type: TxType): Flow<List<CategoryRecord>> =
        categoryDao.observeByType(type.code).map { rows -> rows.map { it.toRecord() } }

    /** 一次性读取全部分类（供语音记账构建分类白名单）。 */
    suspend fun getAllCategoriesOnce(): List<CategoryRecord> =
        categoryDao.getAllOnce().map { it.toRecord() }

    /**
     * 带筛选的月度账目：type 传 -1 表示全部类型；keyword 在分类名与备注中做包含匹配。
     * 通配符在此转义，避免用户输入的 % 与 _ 影响匹配范围。
     */
    fun observeMonthFiltered(
        year: Int,
        month: Int,
        type: Int,
        keyword: String
    ): Flow<List<TransactionRecord>> {
        val startDay = DateUtil.toEpochDay(DateUtil.monthStart(year, month))
        val endDay = DateUtil.toEpochDay(DateUtil.monthEnd(year, month))
        val pattern = escapeLikePattern(keyword.trim())
        return transactionDao.observeByMonthFiltered(startDay, endDay, type, pattern)
            .map { rows -> rows.map { it.toRecord() } }
    }

    /** 单日账目（账单页按天浏览）：type 传 -1 表示全部类型，keyword 规则同上。 */
    fun observeDayFiltered(
        date: LocalDate,
        type: Int,
        keyword: String
    ): Flow<List<TransactionRecord>> {
        val day = DateUtil.toEpochDay(date)
        val pattern = escapeLikePattern(keyword.trim())
        return transactionDao.observeByMonthFiltered(day, day, type, pattern)
            .map { rows -> rows.map { it.toRecord() } }
    }

    /** 指定类型、指定年月的分类汇总，按金额降序；percent 为整数四舍五入占比。 */
    fun observeCategoryStats(
        year: Int,
        month: Int,
        type: TxType
    ): Flow<List<CategoryStat>> {
        val startDay = DateUtil.toEpochDay(DateUtil.monthStart(year, month))
        val endDay = DateUtil.toEpochDay(DateUtil.monthEnd(year, month))
        return transactionDao.observeCategoryStats(type.code, startDay, endDay).map { rows ->
            val total = rows.sumOf { it.totalCents }
            rows.map { row ->
                CategoryStat(
                    name = row.category,
                    totalCents = row.totalCents,
                    count = row.count,
                    percent = if (total > 0) {
                        ((row.totalCents * 100 + total / 2) / total).toInt()
                    } else {
                        0
                    }
                )
            }
        }
    }

    suspend fun getRecord(id: Long): TransactionRecord? = transactionDao.getById(id)?.toRecord()

    /** 含 endYear-endMonth 在内的近 count 个月收支序列，按时间升序。 */
    fun observeMonthSeries(endYear: Int, endMonth: Int, count: Int): Flow<List<MonthPoint>> {
        val end = YearMonth.of(endYear, endMonth)
        val start = end.minusMonths((count - 1).toLong())
        val startDay = start.atDay(1).toEpochDay()
        val endDay = end.atEndOfMonth().toEpochDay()
        return transactionDao.observeRange(startDay, endDay).map { rows ->
            val buckets = LinkedHashMap<YearMonth, LongArray>()
            repeat(count) { index -> buckets[start.plusMonths(index.toLong())] = longArrayOf(0L, 0L) }
            rows.forEach { row ->
                val ym = YearMonth.from(LocalDate.ofEpochDay(row.dateEpochDay))
                val bucket = buckets[ym] ?: return@forEach
                if (row.type == TxType.INCOME.code) {
                    bucket[0] += row.amountCents
                } else {
                    bucket[1] += row.amountCents
                }
            }
            buckets.map { (ym, sums) -> MonthPoint(ym.year, ym.monthValue, sums[0], sums[1]) }
        }
    }

    /** 一次性读取指定年月账目（按时间升序），供 CSV 导出。 */
    suspend fun queryMonthRecords(year: Int, month: Int): List<TransactionRecord> {
        val startDay = DateUtil.toEpochDay(DateUtil.monthStart(year, month))
        val endDay = DateUtil.toEpochDay(DateUtil.monthEnd(year, month))
        return transactionDao.queryRange(startDay, endDay).map { it.toRecord() }
    }

    /** 新增账目；金额须大于 0，分类须存在且与类型一致。 */
    suspend fun addRecord(
        type: TxType,
        amountCents: Long,
        categoryId: Long,
        note: String,
        date: LocalDate
    ) {
        addRecords(listOf(NewTransaction(type, amountCents, categoryId, note, date)))
    }

    /** 同批账目在一个事务中校验并写入。任一笔失败时整批回滚。 */
    suspend fun addRecords(records: List<NewTransaction>) {
        db.withTransaction {
            val createdMs = System.currentTimeMillis()
            for (record in records) {
                requireValidAmount(record.amountCents)
                requireCategory(record.categoryId, record.type)
                transactionDao.insert(
                    TransactionEntity(
                        type = record.type.code,
                        amountCents = record.amountCents,
                        categoryId = record.categoryId,
                        note = record.note.trim(),
                        dateEpochDay = DateUtil.toEpochDay(record.date),
                        createdMs = createdMs
                    )
                )
            }
        }
    }

    /** 按 id 更新账目，保留原始创建时间。 */
    suspend fun updateRecord(
        id: Long,
        type: TxType,
        amountCents: Long,
        categoryId: Long,
        note: String,
        date: LocalDate
    ) {
        requireValidAmount(amountCents)
        val existing = transactionDao.getById(id) ?: throw LedgerException("账目不存在，可能已被删除")
        requireCategory(categoryId, type)
        transactionDao.update(
            TransactionEntity(
                id = id,
                type = type.code,
                amountCents = amountCents,
                categoryId = categoryId,
                note = note.trim(),
                dateEpochDay = DateUtil.toEpochDay(date),
                createdMs = existing.createdMs
            )
        )
    }

    suspend fun deleteRecord(id: Long) {
        val receipts = receiptDao.getByTransactionOnce(id)
        db.withTransaction {
            if (transactionDao.deleteById(id) == 0) {
                throw LedgerException("账目不存在，可能已被删除")
            }
            receiptDao.deleteByTransaction(id)
        }
        receipts.forEach { runCatching { receiptStore.delete(id, it.fileName) } }
    }

    /** 新增自定义分类；名称不能为空且同类型不可重名。 */
    suspend fun addCategory(type: TxType, name: String) {
        val clean = name.trim()
        if (clean.isEmpty()) throw LedgerException("分类名称不能为空")
        if (categoryDao.findByName(type.code, clean) != null) throw LedgerException("该分类已存在")
        val sortOrder = categoryDao.maxSortOrder(type.code) + 1
        categoryDao.insert(
            CategoryEntity(type = type.code, name = clean, builtin = false, sortOrder = sortOrder)
        )
    }

    /** 删除自定义分类：内置不可删，已被账目引用不可删。 */
    suspend fun removeCategory(id: Long) {
        db.withTransaction {
            val category = categoryDao.getById(id) ?: throw LedgerException("分类不存在")
            if (category.builtin) throw LedgerException("内置分类不可删除")
            if (transactionDao.countByCategory(id) > 0) {
                throw LedgerException("该分类已被账目使用，不可删除")
            }
            categoryDao.deleteById(id)
        }
    }

    suspend fun categoryCount(): Int = categoryDao.countAll()

    suspend fun transactionCount(): Int = transactionDao.countAll()

    // ---- 账目凭证图片 ----

    fun observeReceipts(transactionId: Long): Flow<List<ReceiptRecord>> =
        receiptDao.observeByTransaction(transactionId).map { rows -> rows.map { it.toRecord() } }

    suspend fun getReceiptsOnce(transactionId: Long): List<ReceiptRecord> =
        receiptDao.getByTransactionOnce(transactionId).map { it.toRecord() }

    /** 给已保存账目添加凭证图片：先写文件，再写元数据；任一失败都不留半成品。 */
    suspend fun addReceipt(transactionId: Long, uri: Uri): ReceiptRecord {
        if (transactionDao.getById(transactionId) == null) {
            throw LedgerException("账目不存在，无法添加凭证")
        }
        val saved = receiptStore.saveFromUri(transactionId, uri)
        val entity = ReceiptEntity(
            transactionId = transactionId,
            fileName = saved.fileName,
            mimeType = saved.mimeType,
            sizeBytes = saved.sizeBytes,
            createdMs = System.currentTimeMillis()
        )
        val id = try {
            receiptDao.insert(entity)
        } catch (e: Exception) {
            runCatching { receiptStore.delete(transactionId, saved.fileName) }
            throw e
        }
        return entity.copy(id = id).toRecord()
    }

    suspend fun removeReceipt(receipt: ReceiptRecord) {
        if (receiptDao.deleteById(receipt.id) == 0) {
            throw LedgerException("凭证不存在，可能已被删除")
        }
        runCatching { receiptStore.delete(receipt.transactionId, receipt.fileName) }
    }

    // ---- 月度预算 ----

    /** 读取指定年月的预算（分）；未设置时返回 null。 */
    fun observeBudget(year: Int, month: Int, type: TxType): Flow<Long?> =
        budgetDao.observeAmount(year, month, type.code)

    /** 设置/更新预算，金额必须大于 0。 */
    suspend fun setBudget(year: Int, month: Int, type: TxType, amountCents: Long) {
        if (month !in 1..12) throw LedgerException("无效的月份")
        if (amountCents <= 0) throw LedgerException("预算金额必须大于 0")
        budgetDao.upsert(BudgetEntity(year = year, month = month, type = type.code, amountCents = amountCents))
    }

    /** 清除指定年月的预算。 */
    suspend fun clearBudget(year: Int, month: Int, type: TxType) {
        budgetDao.delete(year, month, type.code)
    }

    // ---- 私密资产（私密模式） ----

    /** 私密记录列表，金额单位：分。 */
    fun observeAssets(): Flow<List<AssetRecord>> =
        assetDao.observeAll().map { rows -> rows.map { it.toRecord() } }

    /** 最近一次私密记录更新时间（毫秒）；没有任何记录时为 null。 */
    fun observeLastPrivateUpdateMs(): Flow<Long?> = assetDao.observeLastUpdatedMs()

    /** 新增资产或负债；名称为空或金额为负时拒绝。 */
    suspend fun addAsset(kind: AssetKind, label: String, amountCents: Long, note: String) {
        val clean = requireAssetLabel(label)
        requireAssetAmount(amountCents)
        val now = System.currentTimeMillis()
        assetDao.insert(
            AssetEntity(
                kind = kind.code,
                label = clean,
                amountCents = amountCents,
                note = note.trim(),
                createdMs = now,
                updatedMs = now
            )
        )
    }

    /** 按 id 更新资产或负债，保留原始创建时间。 */
    suspend fun updateAsset(id: Long, kind: AssetKind, label: String, amountCents: Long, note: String) {
        val clean = requireAssetLabel(label)
        requireAssetAmount(amountCents)
        val existing = assetDao.getById(id) ?: throw LedgerException("记录不存在，可能已被删除")
        assetDao.update(
            existing.copy(
                kind = kind.code,
                label = clean,
                amountCents = amountCents,
                note = note.trim(),
                updatedMs = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteAsset(id: Long) {
        if (assetDao.deleteById(id) == 0) {
            throw LedgerException("记录不存在，可能已被删除")
        }
    }

    // ---- 完整备份 / 恢复 ----

    suspend fun exportBackup(): BackupData = db.withTransaction {
        val categories = categoryDao.getAllOnce()
        val nameById = categories.associate { it.id to it.name }
        BackupData(
            categories = categories.map {
                BackupCategory(it.id, it.type, it.name, it.builtin, it.sortOrder)
            },
            transactions = transactionDao.getAllOnce().map {
                BackupTransaction(
                    id = it.id,
                    type = it.type,
                    amountCents = it.amountCents,
                    categoryId = it.categoryId,
                    categoryName = nameById[it.categoryId].orEmpty(),
                    note = it.note,
                    dateEpochDay = it.dateEpochDay,
                    createdMs = it.createdMs
                )
            },
            budgets = budgetDao.getAllOnce().map {
                BackupBudget(it.year, it.month, it.type, it.amountCents)
            },
            assets = assetDao.getAllOnce().map {
                BackupAsset(it.id, it.label, it.amountCents, it.note, it.createdMs, it.updatedMs, it.kind)
            },
            receipts = receiptDao.getAllOnce().map {
                BackupReceipt(
                    id = it.id,
                    transactionId = it.transactionId,
                    fileName = it.fileName,
                    mimeType = it.mimeType,
                    sizeBytes = it.sizeBytes,
                    createdMs = it.createdMs,
                    bytesBase64 = Base64.getEncoder().encodeToString(
                        receiptStore.readBytes(it.transactionId, it.fileName)
                    )
                )
            }
        )
    }

    /** 覆盖式恢复；图片先落盘，元数据与其余表在同一事务内清空重建，失败清理已写图片。 */
    suspend fun importBackup(data: BackupData) {
        val written = mutableListOf<Pair<Long, String>>()
        try {
            receiptStore.deleteAll()
            data.receipts.forEach { receipt ->
                val bytes = runCatching { Base64.getDecoder().decode(receipt.bytesBase64) }
                    .getOrElse { throw LedgerException("凭证图片内容损坏") }
                receiptStore.saveBytes(receipt.transactionId, receipt.fileName, bytes)
                written += receipt.transactionId to receipt.fileName
            }
            db.withTransaction {
                transactionDao.deleteAll()
                budgetDao.deleteAll()
                assetDao.deleteAll()
                receiptDao.deleteAll()
                categoryDao.deleteAll()
                categoryDao.insertAll(
                    data.categories.map {
                        CategoryEntity(it.id, it.type, it.name, it.builtin, it.sortOrder)
                    }
                )
                transactionDao.insertAll(
                    data.transactions.map {
                        TransactionEntity(
                            id = it.id,
                            type = it.type,
                            amountCents = it.amountCents,
                            categoryId = it.categoryId,
                            note = it.note,
                            dateEpochDay = it.dateEpochDay,
                            createdMs = it.createdMs
                        )
                    }
                )
                budgetDao.insertAll(
                    data.budgets.map {
                        BudgetEntity(it.year, it.month, it.type, it.amountCents)
                    }
                )
                assetDao.insertAll(
                    data.assets.map {
                        AssetEntity(
                            id = it.id,
                            kind = it.kind,
                            label = it.label,
                            amountCents = it.amountCents,
                            note = it.note,
                            createdMs = it.createdMs,
                            updatedMs = it.updatedMs
                        )
                    }
                )
                receiptDao.insertAll(
                    data.receipts.map {
                        ReceiptEntity(
                            id = it.id,
                            transactionId = it.transactionId,
                            fileName = it.fileName,
                            mimeType = it.mimeType,
                            sizeBytes = it.sizeBytes,
                            createdMs = it.createdMs
                        )
                    }
                )
            }
        } catch (e: Exception) {
            written.forEach { (transactionId, fileName) ->
                runCatching { receiptStore.delete(transactionId, fileName) }
            }
            throw e
        }
    }

    private fun requireValidAmount(amountCents: Long) {
        if (amountCents <= 0) throw LedgerException("金额必须大于 0")
    }

    private fun requireAssetLabel(label: String): String {
        val clean = label.trim()
        if (clean.isEmpty()) throw LedgerException("名称不能为空")
        return clean
    }

    private fun requireAssetAmount(amountCents: Long) {
        if (amountCents < 0) throw LedgerException("金额不能为负")
    }

    private suspend fun requireCategory(categoryId: Long, type: TxType) {
        val category = categoryDao.getById(categoryId) ?: throw LedgerException("请选择分类")
        if (category.type != type.code) throw LedgerException("分类与收支类型不匹配")
    }
}

private fun TransactionRow.toRecord(): TransactionRecord = TransactionRecord(
    id = id,
    type = TxType.fromCode(type) ?: TxType.EXPENSE,
    amountCents = amountCents,
    categoryId = categoryId,
    categoryName = categoryName,
    note = note,
    date = DateUtil.fromEpochDay(dateEpochDay),
    createdMs = createdMs
)

/** 转义 LIKE 通配符，返回可用于 "LIKE ? ESCAPE '\'" 的包含匹配模式。 */
private fun escapeLikePattern(keyword: String): String {
    if (keyword.isEmpty()) return ""
    val escaped = keyword
        .replace("\\", "\\\\")
        .replace("%", "\\%")
        .replace("_", "\\_")
    return "%$escaped%"
}
private fun CategoryEntity.toRecord(): CategoryRecord = CategoryRecord(
    id = id,
    type = TxType.fromCode(type) ?: TxType.EXPENSE,
    name = name,
    builtin = builtin
)

private fun ReceiptEntity.toRecord(): ReceiptRecord = ReceiptRecord(
    id = id,
    transactionId = transactionId,
    fileName = fileName,
    mimeType = mimeType,
    sizeBytes = sizeBytes,
    createdMs = createdMs
)

private fun AssetEntity.toRecord(): AssetRecord = AssetRecord(
    id = id,
    kind = AssetKind.fromCode(kind) ?: AssetKind.ASSET,
    label = label,
    amountCents = amountCents,
    note = note,
    updatedMs = updatedMs
)
