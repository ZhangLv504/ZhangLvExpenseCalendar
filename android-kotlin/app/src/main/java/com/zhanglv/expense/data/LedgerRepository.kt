package com.zhanglv.expense.data

import androidx.room.withTransaction
import com.zhanglv.expense.domain.CategoryRecord
import com.zhanglv.expense.domain.DateUtil
import com.zhanglv.expense.domain.LedgerException
import com.zhanglv.expense.domain.TransactionRecord
import com.zhanglv.expense.domain.TxType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

/** 账本数据访问入口：UI 只经由它读写 SQLite。 */
class LedgerRepository(
    private val db: LedgerDatabase,
    private val categoryDao: CategoryDao,
    private val transactionDao: TransactionDao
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

    suspend fun getRecord(id: Long): TransactionRecord? = transactionDao.getById(id)?.toRecord()

    /** 新增账目；金额须大于 0，分类须存在且与类型一致。 */
    suspend fun addRecord(
        type: TxType,
        amountCents: Long,
        categoryId: Long,
        note: String,
        date: LocalDate
    ) {
        requireValidAmount(amountCents)
        requireCategory(categoryId, type)
        transactionDao.insert(
            TransactionEntity(
                type = type.code,
                amountCents = amountCents,
                categoryId = categoryId,
                note = note.trim(),
                dateEpochDay = DateUtil.toEpochDay(date),
                createdMs = System.currentTimeMillis()
            )
        )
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
        if (transactionDao.deleteById(id) == 0) {
            throw LedgerException("账目不存在，可能已被删除")
        }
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

    private fun requireValidAmount(amountCents: Long) {
        if (amountCents <= 0) throw LedgerException("金额必须大于 0")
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

private fun CategoryEntity.toRecord(): CategoryRecord = CategoryRecord(
    id = id,
    type = TxType.fromCode(type) ?: TxType.EXPENSE,
    name = name,
    builtin = builtin
)
