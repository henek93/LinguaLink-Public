package com.lingualink.app.data.local.collections

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.lingualink.app.data.local.dictionary.WordCollectionCrossRefEntity
import com.lingualink.app.data.local.dictionary.WordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CollectionDao {
    @Query("SELECT * FROM collections")
    fun getAllCollections(): Flow<List<CollectionEntity>>

    @Query("SELECT collectionId FROM word_collection_cross_ref WHERE wordId = :wordId")
    suspend fun getCollectionIdsForWord(wordId: Long): List<Long>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCollection(collection: CollectionEntity): Long

    @Update
    suspend fun update(collection: CollectionEntity)

    @Query("DELETE FROM collections WHERE id = :id")
    suspend fun delete(id: Long)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertWordCollectionCrossRef(crossRef: WordCollectionCrossRefEntity)

    @Query(
        """
        SELECT w.* FROM words w
        INNER JOIN word_collection_cross_ref wc ON w.id = wc.wordId
        WHERE wc.collectionId = :collectionId
        ORDER BY wc.addedAt ASC
    """
    )
    fun getWordsForCollection(collectionId: Long): Flow<List<WordEntity>>

    @Query("DELETE FROM word_collection_cross_ref WHERE wordId = :wordId AND collectionId = :collectionId")
    suspend fun removeWordFromCollection(wordId: Long, collectionId: Long)

    @Query("DELETE FROM word_collection_cross_ref WHERE wordId = :wordId")
    suspend fun clearWordCollectionCrossRefsForWord(wordId: Long)

    @Query("SELECT c.* FROM collections c INNER JOIN word_collection_cross_ref wccr ON c.id = wccr.collectionId WHERE wccr.wordId = :wordId")
    suspend fun getCollectionsForWord(wordId: Long): List<CollectionEntity>

    @Query("SELECT * FROM collections ORDER BY createdAt DESC")
    fun getAllCollectionsSortedByCreatedAt(): Flow<List<CollectionEntity>>
}