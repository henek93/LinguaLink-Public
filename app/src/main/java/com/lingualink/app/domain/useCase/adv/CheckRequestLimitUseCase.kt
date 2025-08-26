package com.lingualink.app.domain.useCase.adv

import com.lingualink.app.domain.entity.RequestLimit
import com.lingualink.app.domain.repository.RequestLimitRepository
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar

class CheckRequestLimitUseCase @Inject constructor(
    private val repository: RequestLimitRepository
) {
    operator fun invoke(): Flow<RequestLimit> {
        return repository.getRequestLimit().map { limit ->
            // Проверяем, нужно ли сбросить счетчик (новый день)
            val currentDay = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis

            if (limit.lastResetTimestamp < currentDay) {
                repository.resetRequestCount()
                RequestLimit(0, currentDay, false)
            } else {
                limit
            }
        }
    }
}