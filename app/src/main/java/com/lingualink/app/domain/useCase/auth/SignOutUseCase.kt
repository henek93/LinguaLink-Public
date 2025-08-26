package com.lingualink.app.domain.useCase.auth

import com.lingualink.app.domain.repository.AuthRepository
import com.lingualink.app.domain.repository.CollectionRepository
import com.lingualink.app.domain.repository.DictionaryRepository
import javax.inject.Inject

class SignOutUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val collectionRepository: CollectionRepository,
    private val dictionaryRepository: DictionaryRepository
) {
    suspend operator fun invoke(): Result<Unit> {
        return try {
            authRepository.signOut() // Сначала выход и очистка базы
            collectionRepository.clearCache() // Сброс кэша коллекций
            dictionaryRepository.clearCache() // Сброс кэша слов
            collectionRepository.cancelSync() // Остановка синхронизации коллекций
            dictionaryRepository.cancelSync()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}