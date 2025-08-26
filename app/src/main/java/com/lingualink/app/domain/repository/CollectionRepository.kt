package com.lingualink.app.domain.repository

import com.lingualink.app.domain.entity.Collection
import com.lingualink.app.domain.entity.Word
import kotlinx.coroutines.flow.Flow

interface CollectionRepository {
    suspend fun syncCollectionsWithFirebase() // Убираем serverTimestamp
    suspend fun clearCache()
    suspend fun getAllCollections(): Flow<List<Collection>>
    suspend fun addCollection(collection: Collection): Collection
    suspend fun getWordsForCollection(collectionId: Long): List<Word>
    suspend fun addWordToCollections(word: Word, collectionIds: List<Long>)
    suspend fun removeWordFromCollection(word: Word, collectionId: Long)
    suspend fun removeWordsFromCollection(wordIds: List<Long>, collectionId: Long)
    suspend fun deleteCollections(collections: List<Collection>)
    fun cancelSync()
}