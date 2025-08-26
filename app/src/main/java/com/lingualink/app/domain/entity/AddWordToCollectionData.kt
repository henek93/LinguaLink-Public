package com.lingualink.app.domain.entity

import com.google.gson.annotations.SerializedName

// Data-класс для десериализации данных операции ADD_WORD_TO_COLLECTION
data class AddWordToCollectionData(
    @SerializedName("wordId") val wordId: Long? = null,
    @SerializedName("wordFirebaseId") val wordFirebaseId: String? = null,
    @SerializedName("collectionId") val collectionId: Long,
    @SerializedName("addedAt") val addedAt: String
)
