package com.lingualink.app.domain.useCase.dictionary

import android.os.Build
import androidx.annotation.RequiresApi
import com.lingualink.app.domain.repository.CollectionRepository
import com.lingualink.app.domain.repository.DictionaryRepository
import javax.inject.Inject

class SyncDataUseCase @Inject constructor(
    private val dictionaryRepository: DictionaryRepository,
    private val collectionRepository: CollectionRepository
) {

    @RequiresApi(Build.VERSION_CODES.O)
    suspend operator fun invoke() {
        dictionaryRepository.syncWithFirebase()
        collectionRepository.syncCollectionsWithFirebase()
    }
}