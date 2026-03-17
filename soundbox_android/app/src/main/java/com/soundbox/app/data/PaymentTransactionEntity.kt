package com.soundbox.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "payment_history")
data class PaymentTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: String,
    val sender: String?,
    val rawMessage: String,
    val announcement: String,
    val backendStatus: String,
    val createdAt: Long,
)
