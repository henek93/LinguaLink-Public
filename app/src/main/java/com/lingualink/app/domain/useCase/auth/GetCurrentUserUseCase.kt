package com.lingualink.app.domain.useCase.auth

import com.lingualink.app.domain.entity.UserData
import com.lingualink.app.domain.repository.AuthRepository
import javax.inject.Inject

class GetCurrentUserUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(): Result<UserData?> {
        return authRepository.getCurrentUser()
    }
}