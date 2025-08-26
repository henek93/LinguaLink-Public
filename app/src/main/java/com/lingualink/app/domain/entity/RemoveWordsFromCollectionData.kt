package com.lingualink.app.domain.entity

data class RemoveWordsFromCollectionData(
    val wordIds: List<String>, // Теперь храним firebaseId слов
    val collectionId: Long
)