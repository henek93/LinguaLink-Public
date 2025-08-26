package com.lingualink.app.data.local.dictionary

import androidx.room.Entity
import androidx.room.ForeignKey
import com.lingualink.app.data.local.collections.CollectionEntity
import java.time.Instant

@Entity(
    tableName = "word_collection_cross_ref",
    primaryKeys = ["wordId", "collectionId"],
    foreignKeys = [
        ForeignKey(
            entity = WordEntity::class,
            parentColumns = ["id"],
            childColumns = ["wordId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = CollectionEntity::class,
            parentColumns = ["id"],
            childColumns = ["collectionId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class WordCollectionCrossRefEntity(
    val wordId: Long,
    val collectionId: Long,
    val addedAt: String = Instant.now().toString() // Время добавления
)