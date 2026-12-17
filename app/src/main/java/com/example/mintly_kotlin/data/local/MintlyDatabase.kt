package com.example.mintly_kotlin.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [CardEntity::class, CartItemEntity::class, CollectionItemEntity::class],
    version = 2,
    exportSchema = false
)
abstract class MintlyDatabase : RoomDatabase() {
    abstract fun cardDao(): CardDao
    abstract fun cartDao(): CartDao
    abstract fun collectionDao(): CollectionDao
}
