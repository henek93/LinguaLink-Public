package com.lingualink.app.data.repositories

import android.content.Context
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.core.content.edit
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.lingualink.app.data.local.AppDatabase
import com.lingualink.app.domain.entity.UserData
import com.lingualink.app.domain.repository.AuthRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject

@RequiresApi(Build.VERSION_CODES.O)
class FirebaseAuthRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val db: AppDatabase,
    private val firestore: FirebaseFirestore,
    @ApplicationContext private val context: Context
) : AuthRepository {

    private val TAG = "FirebaseAuthRepository"
    private val sharedPreferences = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)

    override suspend fun signInWithGoogle(idToken: String): Result<Unit> {
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val result = firebaseAuth.signInWithCredential(credential).await()
            val userId =
                result.user?.uid ?: throw IllegalStateException("No user after Google sign-in")
            createUserDocument(userId)
            Log.d(TAG, "Successful Google sign-in for userId=$userId")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Google sign-in failed: ${e.message}", e)
            Result.failure(e)
        }
    }

    override suspend fun getCurrentUser(): Result<UserData?> {
        return try {
            val user = firebaseAuth.currentUser
            if (user != null) {
                val userDoc = firestore.collection("users").document(user.uid).get().await()
                val lastActionTimestamp = userDoc.getTimestamp("lastActionTimestamp")
                val userData = UserData(
                    uid = user.uid,
                    name = user.displayName ?: "Unknown",
                    email = user.email ?: "No email",
                    lastActionTimestamp = UserData.fromFirebaseTimestamp(lastActionTimestamp)
                )
                Log.d(TAG, "Текущий пользователь: $userData")
                Result.success(userData)
            } else {
                Result.success(null)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Ошибка получения пользователя: ${e.message}", e)
            Result.failure(e)
        }
    }

    override suspend fun updateLastActionTimestamp(timestamp: Timestamp): Result<Unit> {
        return try {
            val userId =
                firebaseAuth.currentUser?.uid ?: throw IllegalStateException("Нет пользователя")
            val userDocRef = firestore.collection("users").document(userId)
            val document = userDocRef.get().await()
            if (document.exists()) {
                userDocRef.update("lastActionTimestamp", timestamp).await()
                Log.d(TAG, "Обновлен lastActionTimestamp для userId=$userId: $timestamp")
            } else {
                userDocRef.set(
                    mapOf(
                        "lastActionTimestamp" to timestamp, "createdAt" to Timestamp.now()
                    )
                ).await()
                Log.d(TAG, "Создан документ с lastActionTimestamp для userId=$userId: $timestamp")
            }
            updateLocalLastActionTimestamp(timestamp)
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Ошибка обновления lastActionTimestamp для userId: ${e.message}", e)
            Result.failure(e)
        }
    }

    override suspend fun getLastActionTimestamp(): Result<Timestamp?> {
        return try {
            val userId = firebaseAuth.currentUser?.uid ?: return Result.success(null)
            val userDoc = firestore.collection("users").document(userId).get().await()
            val timestamp = userDoc.getTimestamp("lastActionTimestamp")
            Log.d(TAG, "Получен lastActionTimestamp: $timestamp")
            Result.success(timestamp)
        } catch (e: Exception) {
            Log.e(TAG, "Ошибка получения lastActionTimestamp: ${e.message}", e)
            Result.failure(e)
        }
    }

    override suspend fun updateLocalLastActionTimestamp(timestamp: Timestamp): Result<Unit> {
        return try {
            sharedPreferences.edit {
                putLong("lastActionTimestamp", timestamp.seconds)
            }
            Log.d(TAG, "Локальный lastActionTimestamp обновлен: $timestamp")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Ошибка обновления локального lastActionTimestamp: ${e.message}", e)
            Result.failure(e)
        }
    }

    override suspend fun getLocalLastActionTimestamp(): Result<Timestamp?> {
        return try {
            val seconds = sharedPreferences.getLong("lastActionTimestamp", 0L)
            val timestamp = if (seconds == 0L) null else Timestamp(seconds, 0)
            Log.d(TAG, "Получен локальный lastActionTimestamp: $timestamp")
            Result.success(timestamp)
        } catch (e: Exception) {
            Log.e(TAG, "Ошибка получения локального lastActionTimestamp: ${e.message}", e)
            Result.failure(e)
        }
    }

    override suspend fun signOut() {
        try {
            firebaseAuth.signOut()
            Log.d(TAG, "Firebase Auth session cleared")
            val credentialManager = CredentialManager.create(context)
            val clearRequest = ClearCredentialStateRequest()
            try {
                credentialManager.clearCredentialState(clearRequest)
                Log.d(TAG, "Credential Manager state cleared")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to clear Credential Manager state: ${e.message}", e)
            }
            withContext(Dispatchers.IO) {
                try {
                    db.clearAllTables()
                    db.query("VACUUM", null)
                    Log.d(TAG, "Local database cleared and vacuumed")
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to clear local database: ${e.message}", e)
                }
                try {
                    sharedPreferences.edit { clear() }
                    Log.d(TAG, "SharedPreferences cleared")
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to clear SharedPreferences: ${e.message}", e)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected error during sign-out: ${e.message}", e)
            throw e
        }
    }

    override suspend fun signInWithEmailAndPassword(email: String, password: String): Result<Unit> {
        return try {
            val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            val userId =
                result.user?.uid ?: throw IllegalStateException("Нет пользователя после входа")
            createUserDocument(userId)
            Log.d(TAG, "Успешный вход для userId=$userId")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Ошибка входа: ${e.message}", e)
            Result.failure(e)
        }
    }

    override suspend fun signUp(email: String, password: String, name: String): Result<Unit> {
        return try {
            val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            val userId = result.user?.uid
                ?: throw IllegalStateException("Нет пользователя после регистрации")
            val user = firebaseAuth.currentUser
            user?.updateProfile(
                UserProfileChangeRequest.Builder().setDisplayName(name).build()
            )?.await()
            createUserDocument(userId)
            Log.d(TAG, "Успешная регистрация для userId=$userId")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Ошибка регистрации: ${e.message}", e)
            Result.failure(e)
        }
    }

    override suspend fun resetPassword(email: String): Result<Unit> {
        return try {
            firebaseAuth.sendPasswordResetEmail(email).await()
            Log.d(TAG, "Письмо для сброса пароля отправлено на $email")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Ошибка отправки письма для сброса пароля: ${e.message}", e)
            Result.failure(e)
        }
    }

    override suspend fun deleteAccount(): Result<Unit> {
        return try {
            val user = firebaseAuth.currentUser
                ?: throw IllegalStateException("Нет пользователя для удаления")
            val userId = user.uid
            firestore.collection("users").document(userId).delete().await()
            Log.d(TAG, "Документ пользователя userId=$userId удален из Firestore")
            withContext(Dispatchers.IO) {
                try {
                    db.clearAllTables()
                    db.query("VACUUM", null)
                    Log.d(TAG, "Локальная база данных очищена и вакуумирована")
                } catch (e: Exception) {
                    Log.e(TAG, "Ошибка очистки локальной базы данных: ${e.message}", e)
                }
                try {
                    sharedPreferences.edit { clear() }
                    Log.d(TAG, "SharedPreferences очищены")
                } catch (e: Exception) {
                    Log.e(TAG, "Ошибка очистки SharedPreferences: ${e.message}", e)
                }
            }
            user.delete().await()
            Log.d(TAG, "Аккаунт userId=$userId успешно удален из Firebase Auth")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Ошибка удаления аккаунта: ${e.message}", e)
            Result.failure(e)
        }
    }

    private suspend fun createUserDocument(userId: String) {
        val userDocRef = firestore.collection("users").document(userId)
        try {
            val document = userDocRef.get().await()
            if (!document.exists()) {
                userDocRef.set(
                    mapOf(
                        "lastActionTimestamp" to null,
                    )
                ).await()
                Log.d(TAG, "Создан документ для userId=$userId")
            } else {
                Log.d(TAG, "Документ для userId=$userId уже существует")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Ошибка создания документа для userId=$userId: ${e.message}", e)
        }
    }
}