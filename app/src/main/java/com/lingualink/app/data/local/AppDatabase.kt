package com.lingualink.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.lingualink.app.data.local.book.BookDao
import com.lingualink.app.data.local.book.BookEntity
import com.lingualink.app.data.local.collections.CollectionDao
import com.lingualink.app.data.local.collections.CollectionEntity
import com.lingualink.app.data.local.dictionary.WordCollectionCrossRefEntity
import com.lingualink.app.data.local.dictionary.WordDao
import com.lingualink.app.data.local.dictionary.WordEntity
import com.lingualink.app.data.local.operations.PendingOperation
import com.lingualink.app.data.local.operations.PendingOperationDao

@Database(
    entities = [
        WordEntity::class,
        CollectionEntity::class,
        WordCollectionCrossRefEntity::class,
        PendingOperation::class,
        BookEntity::class // Добавляем BookEntity
    ],
    version = 38, // Увеличиваем версию из-за изменения схемы
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun wordDao(): WordDao
    abstract fun collectionDao(): CollectionDao
    abstract fun pendingOperationDao(): PendingOperationDao
    abstract fun bookDao(): BookDao // Добавляем BookDao
}