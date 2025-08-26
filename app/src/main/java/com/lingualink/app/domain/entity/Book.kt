package com.lingualink.app.domain.entity

data class Book(
    val id: Int,
    val title: String,
    val author: String?,
    val coverImagePath: String?,
    val fileUri: String,
    val progress: Int = 0,
    val selected: Boolean = false,
    val scrollPosition: Int = 0,
    val readingIndex: Int = 0,
    val readingOffset: Int = 0
)