package com.lingualink.app.domain.useCase.dictionary.collection

import com.lingualink.app.domain.entity.Collection
import com.lingualink.app.domain.entity.Word
import com.lingualink.app.domain.repository.CollectionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class CollectionUseCases @Inject constructor(
    private val collectionRepository: CollectionRepository
) {
    suspend fun getAllCollections(): Flow<List<Collection>> {
        return collectionRepository.getAllCollections()
    }

    suspend fun addCollection(collection: Collection): Collection =
        collectionRepository.addCollection(collection)

    suspend fun getWordsForCollection(collectionId: Long): List<Word> {
        return collectionRepository.getWordsForCollection(collectionId)
    }

    suspend fun addWordToCollections(word: Word, collectionIds: List<Long>) {
        collectionRepository.addWordToCollections(word, collectionIds)
    }

    suspend fun removeWordFromCollection(word: Word, collectionId: Long) {
        collectionRepository.removeWordFromCollection(word, collectionId)
    }

    suspend fun removeWordsFromCollection(wordIds: List<Long>, collectionId: Long) {
        collectionRepository.removeWordsFromCollection(wordIds, collectionId)
    }

    suspend fun deleteCollections(collections: List<Collection>) {
        collectionRepository.deleteCollections(collections)
    }
}