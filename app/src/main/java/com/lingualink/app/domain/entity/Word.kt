package com.lingualink.app.domain.entity

import com.google.firebase.database.IgnoreExtraProperties
import com.google.firebase.database.PropertyName
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.google.firebase.firestore.Exclude

@IgnoreExtraProperties
data class Word(
    @get:Exclude val id: Long = 0, // Исключаем id из Firestore
    val original: String = "",
    val translation: String = "",
    val isLearned: Boolean = false,
    val sourceLanguage: String? = null,
    val targetLanguage: String? = null,
    val firebaseId: String? = null,
    val transcription: String? = null,
    val partOfSpeech: String? = null,
    val isRegular: Boolean? = null,
    @PropertyName("forms") val forms: List<VerbForm>? = null,
    @PropertyName("examples") val examples: List<String>? = null,
    @PropertyName("exampleTranslations") val exampleTranslations: List<String>? = null,
    @PropertyName("synonyms") val synonyms: List<String>? = null,
    @PropertyName("synonymTranslations") val synonymTranslations: List<String>? = null,
    @PropertyName("phrases") val phrases: List<String>? = null,
    @PropertyName("phraseTranslations") val phraseTranslations: List<String>? = null,
    val interval: Int = 0,
    val repetitions: Int = 0,
    val easeFactor: Float = 2.5f,
    @PropertyName("dueDate") val dueDate: String? = null,
    @PropertyName("lastReviewed") val lastReviewed: String? = null,
    @PropertyName("createdAt") val createdAt: String? = null // Новое поле
) {
    constructor() : this(0, "", "", false, null, null, null, null, null, null)


    companion object {
        fun fromJson(json: String): Word = Gson().fromJson(json, Word::class.java)
        fun listToJson(list: List<String>?): String = Gson().toJson(list)
        fun jsonToList(json: String?): List<String>? =
            json?.let { Gson().fromJson(it, object : TypeToken<List<String>>() {}.type) }
    }
}

data class VerbForm(
    val tense: String,
    val usage: String,
    val form: String,
    val example: String
) {
    constructor() : this("", "", "", "")
}