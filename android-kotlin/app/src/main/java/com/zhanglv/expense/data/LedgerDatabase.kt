package com.zhanglv.expense.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [TransactionEntity::class, CategoryEntity::class, BudgetEntity::class],
    version = 1,
    exportSchema = true
)
abstract class LedgerDatabase : RoomDatabase() {

    abstract fun categoryDao(): CategoryDao

    abstract fun transactionDao(): TransactionDao

    abstract fun budgetDao(): BudgetDao

    companion object {
        /** 新账本库文件名；与任何历史文件无关，本应用只读写这一个库。 */
        const val DB_NAME = "ledger_v2.db"

        private val BUILTIN_EXPENSE = listOf(
            "餐饮", "交通", "购物", "居住", "娱乐", "医疗", "教育", "人情", "其他"
        )
        private val BUILTIN_INCOME = listOf(
            "工资", "奖金", "兼职", "理财", "红包", "其他"
        )

        fun build(context: Context): LedgerDatabase =
            Room.databaseBuilder(context, LedgerDatabase::class.java, DB_NAME)
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        seedBuiltinCategories(db)
                    }
                })
                .build()

        /** 仅在库首次创建时执行一次，播种内置分类（幂等由 onCreate 语义保证）。 */
        private fun seedBuiltinCategories(db: SupportSQLiteDatabase) {
            val statement = db.compileStatement(
                "INSERT INTO categories (type, name, builtin, sort_order) VALUES (?, ?, 1, ?)"
            )
            BUILTIN_EXPENSE.forEachIndexed { index, name ->
                statement.bindLong(1, 0)
                statement.bindString(2, name)
                statement.bindLong(3, index.toLong())
                statement.executeInsert()
            }
            BUILTIN_INCOME.forEachIndexed { index, name ->
                statement.bindLong(1, 1)
                statement.bindString(2, name)
                statement.bindLong(3, index.toLong())
                statement.executeInsert()
            }
        }
    }
}
