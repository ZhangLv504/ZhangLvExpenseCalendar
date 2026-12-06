package com.zhanglv.expense.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 私密财产记录：金额单位为分。
 * 仅由「私密模式」读写，不参与账目统计；kind 0 资产 / 1 负债，
 * label 为名称（如「招商银行存款」「房贷」）。
 */
@Entity(tableName = "assets")
data class AssetEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0,

    @ColumnInfo(name = "kind", defaultValue = "0")
    val kind: Int = 0,

    @ColumnInfo(name = "label")
    val label: String,

    @ColumnInfo(name = "amount_cents")
    val amountCents: Long,

    @ColumnInfo(name = "note")
    val note: String,

    @ColumnInfo(name = "created_ms")
    val createdMs: Long,

    @ColumnInfo(name = "updated_ms")
    val updatedMs: Long
)
