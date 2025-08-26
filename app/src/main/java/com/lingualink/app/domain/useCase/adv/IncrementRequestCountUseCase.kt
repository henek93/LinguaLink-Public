package com.lingualink.app.domain.useCase.adv

import com.lingualink.app.domain.repository.RequestLimitRepository
import jakarta.inject.Inject

class IncrementRequestCountUseCase @Inject constructor(
    private val repository: RequestLimitRepository
) {
    suspend operator fun invoke() {
        repository.incrementRequestCount()
    }
}