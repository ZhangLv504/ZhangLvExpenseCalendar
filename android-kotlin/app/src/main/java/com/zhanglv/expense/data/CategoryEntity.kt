package com.zhanglv.expense.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 分类：type 0 支出 / 1 收入；builtin 为 true 表示内置不可删。
 * 同类型下分类名唯一。
 */
@Entity(
    tableName = "categories",
    indices = [Index(value = ["type", "name"], unique = true)]
)
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0,

    @ColumnInfo(name = "type")
    val type: Int,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "builtin")
    val builtin: Boolean,

    @ColumnInfo(name = "sort_order")
    val sortOrder: Int = 0
)
