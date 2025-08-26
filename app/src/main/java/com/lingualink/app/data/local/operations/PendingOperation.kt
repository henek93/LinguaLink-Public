package com.lingualink.app.data.local.operations

import androidx.room.Entity
import androidx.room.PrimaryKey

// Сущность для хранения отложенных операций синхронизации
@Entity(tableName = "pending_operations")
data class PendingOperation(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String, // Тип операции: ADD_COLLECTION, UPDATE_WORD, DELETE_COLLECTION и т.д.
    val entityId: Long, // Локальный ID сущности (Collection или Word)
    val entityType: String, // Тип сущности: COLLECTION или WORD
    val data: String, // JSON-сериализованные данные сущности
    val timestamp: Long,
    val isPendingWordSync: Boolean = false // Новый флаг
// Время создания операции для упорядочивания
)


// Константы для типов операций и сущностей
object OperationType {
    const val ADD_COLLECTION = "ADD_COLLECTION"
    const val UPDATE_COLLECTION = "UPDATE_COLLECTION"
    const val DELETE_COLLECTION = "DELETE_COLLECTION"
    const val ADD_WORD = "ADD_WORD"
    const val UPDATE_WORD = "UPDATE_WORD"
    const val DELETE_WORD = "DELETE_WORD"
    const val ADD_WORD_TO_COLLECTION = "ADD_WORD_TO_COLLECTION"
    const val REMOVE_WORD_FROM_COLLECTION = "REMOVE_WORD_FROM_COLLECTION"
}

object EntityType {
    const val COLLECTION = "COLLECTION"
    const val WORD = "WORD"
}