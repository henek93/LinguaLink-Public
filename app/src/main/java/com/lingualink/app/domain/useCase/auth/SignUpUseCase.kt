package com.lingualink.app.domain.useCase.auth

import com.lingualink.app.domain.repository.AuthRepository
import javax.inject.Inject

class SignUpUseCase @Inject constructor(private val authRepository: AuthRepository) {
    suspend operator fun invoke(email: String, password: String, name: String): Result<Unit> {
        return authRepository.signUp(email, password, name)
    }
}