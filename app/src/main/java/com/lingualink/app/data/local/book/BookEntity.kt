package com.lingualink.app.data.local.book

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val author: String?,
    val coverImagePath: String?,
    val fileUri: String,
    val addedAt: Long = System.currentTimeMillis(),
    val readingIndex: Int = 0,
    val readingOffset: Int = 0
)