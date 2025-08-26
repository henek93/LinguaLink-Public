package com.lingualink.app.data.local.dictionary

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.lingualink.app.domain.entity.VerbForm
import com.lingualink.app.domain.entity.Word
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

@Entity(
    tableName = "words",
    indices = [Index(value = ["original", "translation"], unique = true)]
)
data class WordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val original: String,
    val translation: String,
    val isLearned: Boolean = false,
    val sourceLanguage: String? = null,
    val targetLanguage: String? = null,
    val firebaseId: String? = null,
    val transcription: String? = null,
    val partOfSpeech: String? = null,
    val isRegular: Boolean? = null,
    val forms: String? = null,
    val examples: String? = null,
    val exampleTranslations: String? = null,
    val synonyms: String? = null,
    val synonymTranslations: String? = null,
    val phrases: String? = null,
    val phraseTranslations: String? = null,
    val interval: Int = 0,
    val repetitions: Int = 0,
    val easeFactor: Float = 2.5f,
    val dueDate: String? = null,
    val lastReviewed: String? = null,
    val createdAt: String?
)

@RequiresApi(Build.VERSION_CODES.O)
fun WordEntity.toDomain(): Word = Word(
    id = id,
    original = original,
    translation = translation,
    isLearned = isLearned,
    sourceLanguage = sourceLanguage,
    targetLanguage = targetLanguage,
    firebaseId = firebaseId,
    transcription = transcription,
    partOfSpeech = partOfSpeech,
    isRegular = isRegular,
    forms = jsonToVerbForms(forms),
    examples = Word.jsonToList(examples),
    exampleTranslations = Word.jsonToList(exampleTranslations),
    synonyms = Word.jsonToList(synonyms),
    synonymTranslations = Word.jsonToList(synonymTranslations),
    phrases = Word.jsonToList(phrases),
    phraseTranslations = Word.jsonToList(phraseTranslations),
    interval = interval,
    repetitions = repetitions,
    easeFactor = easeFactor,
    dueDate = dueDate,
    lastReviewed = lastReviewed,
    createdAt = createdAt
)

@RequiresApi(Build.VERSION_CODES.O)
fun Word.toEntity(): WordEntity = WordEntity(
    id = id,
    original = original,
    translation = translation,
    isLearned = isLearned,
    sourceLanguage = sourceLanguage,
    targetLanguage = targetLanguage,
    firebaseId = firebaseId,
    transcription = transcription,
    partOfSpeech = partOfSpeech,
    isRegular = isRegular,
    forms = verbFormsToJson(forms),
    examples = Word.listToJson(examples),
    exampleTranslations = Word.listToJson(exampleTranslations),
    synonyms = Word.listToJson(synonyms),
    synonymTranslations = Word.listToJson(synonymTranslations),
    phrases = Word.listToJson(phrases),
    phraseTranslations = Word.listToJson(phraseTranslations),
    interval = interval,
    repetitions = repetitions,
    easeFactor = easeFactor,
    dueDate = dueDate,
    lastReviewed = lastReviewed,
    createdAt = createdAt
)

fun jsonToVerbForms(json: String?): List<VerbForm>? =
    json?.let { Gson().fromJson(it, object : TypeToken<List<VerbForm>>() {}.type) }

fun verbFormsToJson(forms: List<VerbForm>?): String? = Gson().toJson(forms)