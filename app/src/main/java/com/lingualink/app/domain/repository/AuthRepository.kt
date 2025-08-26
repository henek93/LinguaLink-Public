package com.lingualink.app.domain.repository

import com.google.firebase.Timestamp
import com.lingualink.app.domain.entity.UserData

interface AuthRepository {
    suspend fun getCurrentUser(): Result<UserData?>
    suspend fun signOut()
    suspend fun signInWithEmailAndPassword(email: String, password: String): Result<Unit>
    suspend fun signUp(email: String, password: String, name: String): Result<Unit>
    suspend fun updateLastActionTimestamp(timestamp: Timestamp): Result<Unit>
    suspend fun getLastActionTimestamp(): Result<Timestamp?>
    suspend fun updateLocalLastActionTimestamp(timestamp: Timestamp): Result<Unit>
    suspend fun getLocalLastActionTimestamp(): Result<Timestamp?>
    suspend fun signInWithGoogle(idToken: String): Result<Unit>
    suspend fun deleteAccount(): Result<Unit>
    suspend fun resetPassword(email: String): Result<Unit>
}