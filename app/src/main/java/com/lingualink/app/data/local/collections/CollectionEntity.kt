package com.lingualink.app.data.local.collections

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.lingualink.app.domain.entity.Collection

@Entity(tableName = "collections")
data class CollectionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val firebaseId: String? = null,
    val createdAt: String? // Новое поле
)

@RequiresApi(Build.VERSION_CODES.O)
fun Collection.toEntity() = CollectionEntity(id, name, firebaseId, createdAt)

@RequiresApi(Build.VERSION_CODES.O)
fun CollectionEntity.toDomain(words: List<Map<String, String>>? = null) =
    Collection(id, name, firebaseId, words, createdAt)