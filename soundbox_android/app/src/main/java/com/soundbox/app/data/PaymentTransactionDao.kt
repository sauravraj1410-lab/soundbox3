package com.soundbox.app.data

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface PaymentTransactionDao {
    @Query("SELECT * FROM payment_history ORDER BY createdAt DESC")
    fun observeAll(): LiveData<List<PaymentTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: PaymentTransactionEntity)
}
