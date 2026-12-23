package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ProductEntity::class, ShopProfileEntity::class],
    version = 1,
    exportSchema = false
)
abstract class BoutiqueDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun shopProfileDao(): ShopProfileDao

    companion object {
        @Volatile
        private var INSTANCE: BoutiqueDatabase? = null

        fun getInstance(context: Context): BoutiqueDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BoutiqueDatabase::class.java,
                    "boutique_kora.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
