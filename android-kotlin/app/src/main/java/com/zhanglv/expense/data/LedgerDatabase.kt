package com.zhanglv.expense.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        TransactionEntity::class,
        CategoryEntity::class,
        BudgetEntity::class,
        AssetEntity::class,
        ReceiptEntity::class
    ],
    version = 4,
    exportSchema = true
)
abstract class LedgerDatabase : RoomDatabase() {

    abstract fun categoryDao(): CategoryDao

    abstract fun transactionDao(): TransactionDao

    abstract fun budgetDao(): BudgetDao

    abstract fun assetDao(): AssetDao

    abstract fun receiptDao(): ReceiptDao

    companion object {
        /** 新账本库文件名；与任何历史文件无关，本应用只读写这一个库。 */
        const val DB_NAME = "ledger_v2.db"

        /** v1 → v2：新增私密资产表（存款等财产信息），不触碰既有账目数据。 */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `assets` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`label` TEXT NOT NULL, " +
                        "`amount_cents` INTEGER NOT NULL, " +
                        "`note` TEXT NOT NULL, " +
                        "`created_ms` INTEGER NOT NULL, " +
                        "`updated_ms` INTEGER NOT NULL)"
                )
            }
        }

        /** v3 → v4：新增账目凭证图片元数据表，不触碰既有账目数据。 */
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `tx_attachments` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`transaction_id` INTEGER NOT NULL, " +
                        "`file_name` TEXT NOT NULL, " +
                        "`mime_type` TEXT NOT NULL, " +
                        "`size_bytes` INTEGER NOT NULL, " +
                        "`created_ms` INTEGER NOT NULL)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_tx_attachments_transaction_id` " +
                        "ON `tx_attachments` (`transaction_id`)"
                )
            }
        }

        private val BUILTIN_EXPENSE = listOf(
            "餐饮", "交通", "购物", "居住", "娱乐", "医疗", "教育", "人情", "其他"
        )
        private val BUILTIN_INCOME = listOf(
            "工资", "奖金", "兼职", "理财", "红包", "其他"
        )

        fun build(context: Context): LedgerDatabase =
            Room.databaseBuilder(context, LedgerDatabase::class.java, DB_NAME)
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        seedBuiltinCategories(db)
                    }
                })
                .build()

        /** v2 → v3：私密记录增加类型（0 资产 / 1 负债），既有记录一律视为资产。 */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `assets` ADD COLUMN `kind` INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        /** 内置分类仅在库首次创建时播种。 */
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
