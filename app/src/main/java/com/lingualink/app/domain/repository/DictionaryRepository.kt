package com.lingualink.app.domain.repository

import com.lingualink.app.domain.entity.Word
import kotlinx.coroutines.flow.Flow

interface DictionaryRepository {
    suspend fun getAllWords(): Flow<List<Word>>
    suspend fun addWord(word: Word): Word
    suspend fun updateWord(word: Word)
    suspend fun deleteWord(word: Word)
    suspend fun clearCache()
    suspend fun loadWordDetailsInBackground(word: Word)
    fun cancelSync()
    suspend fun syncWithFirebase()
}