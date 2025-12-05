package com.unamad.adivinanumero

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

data class UserProfile(
    val userId: String,
    val email: String,
    val username: String,
    val createdAt: Long = System.currentTimeMillis()
)

object UserRepository {
    private val db = FirebaseFirestore.getInstance()
    private const val COLLECTION_USERS = "users"

    suspend fun saveUsername(userId: String, email: String, username: String): Result<Unit> {
        return try {
            // Usar nombres de campos abreviados: a=userId, b=email, c=username, d=createdAt
            val userData = hashMapOf(
                "a" to userId,
                "b" to email,
                "c" to username,
                "d" to System.currentTimeMillis()
            )
            
            db.collection(COLLECTION_USERS)
                .document(userId)
                .set(userData)
                .await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUsername(userId: String): Result<String?> {
        return try {
            val document = db.collection(COLLECTION_USERS)
                .document(userId)
                .get()
                .await()
            
            if (document.exists()) {
                // Leer username desde campo "c" (formato abreviado)
                val username = document.getString("c")
                Result.success(username)
            } else {
                Result.success(null)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun hasUsername(userId: String): Boolean {
        return try {
            val result = getUsername(userId)
            result.getOrNull() != null
        } catch (e: Exception) {
            false
        }
    }

    suspend fun getUserProfile(userId: String): Result<UserProfile?> {
        return try {
            val document = db.collection(COLLECTION_USERS)
                .document(userId)
                .get()
                .await()
            
            if (document.exists()) {
                val profile = document.toObject(UserProfile::class.java)
                Result.success(profile)
            } else {
                Result.success(null)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

