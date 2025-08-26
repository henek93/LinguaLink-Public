package com.lingualink.app.domain.entity

import com.google.firebase.database.IgnoreExtraProperties
import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.PropertyName

@IgnoreExtraProperties
data class Collection(
    @get:Exclude val id: Long = 0, // Исключаем id из Firestore
    val name: String = "",
    val firebaseId: String? = null,
    @PropertyName("words") val words: List<Map<String, String>>? = null, // Список слов с id и addedAt
    @PropertyName("createdAt") val createdAt: String? = null // Новое поле
) {
    constructor() : this(0, "", null, null)
}