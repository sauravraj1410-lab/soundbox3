package com.soundbox.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [PaymentTransactionEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class LocalHistoryDatabase : RoomDatabase() {
    abstract fun paymentTransactionDao(): PaymentTransactionDao

    companion object {
        @Volatile
        private var INSTANCE: LocalHistoryDatabase? = null

        fun getInstance(context: Context): LocalHistoryDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LocalHistoryDatabase::class.java,
                    "soundbox_history.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
