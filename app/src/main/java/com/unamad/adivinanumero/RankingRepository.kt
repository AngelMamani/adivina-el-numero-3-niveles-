package com.unamad.adivinanumero

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

data class RankingEntry(
    val userId: String = "",
    val username: String = "",
    val totalGames: Int = 0,
    val bestScore: Int = Int.MAX_VALUE,
    val lastPlayed: Long = System.currentTimeMillis()
)

object RankingRepository {
    private val db = FirebaseFirestore.getInstance()
    
    private const val COLLECTION_FACIL = "rankings_facil"
    private const val COLLECTION_INTERMEDIO = "rankings_intermedio"
    private const val COLLECTION_DIFICIL = "rankings_dificil"

    private fun getCollection(mode: String): String {
        return when (mode) {
            "facil" -> COLLECTION_FACIL
            "intermedio" -> COLLECTION_INTERMEDIO
            "dificil" -> COLLECTION_DIFICIL
            else -> COLLECTION_FACIL
        }
    }

    suspend fun saveGameResult(
        mode: String,
        userId: String,
        username: String,
        intentos: Int
    ): Result<Unit> {
        return try {
            // Obtener el username actualizado de la colección "users" (fuente de verdad)
            val currentUsername = try {
                val userDoc = db.collection("users").document(userId).get().await()
                userDoc.getString("username")?.takeIf { it.isNotBlank() } ?: username
            } catch (e: Exception) {
                username
            }
            
            val collection = getCollection(mode)
            val userDocRef = db.collection(collection).document(userId)
            
            // Obtener datos actuales o usar valores por defecto
            var currentTotalGames = 0
            var currentBestScore = Int.MAX_VALUE
            
            try {
                val currentData = userDocRef.get().await()
                if (currentData.exists()) {
                    currentTotalGames = currentData.getLong("totalGames")?.toInt() ?: 0
                    currentBestScore = currentData.getLong("bestScore")?.toInt() ?: Int.MAX_VALUE
                }
            } catch (e: Exception) {
                // Si no existe el documento, usar valores por defecto
                currentTotalGames = 0
                currentBestScore = Int.MAX_VALUE
            }
            
            val newTotalGames = currentTotalGames + 1
            val newBestScore = minOf(currentBestScore, intentos)
            
            // Guardar estadísticas: siempre usar el username actualizado de la colección "users"
            val rankingEntry = hashMapOf(
                "userId" to userId,
                "username" to currentUsername,
                "totalGames" to newTotalGames,
                "bestScore" to newBestScore,
                "lastPlayed" to System.currentTimeMillis()
            )
            
            userDocRef.set(rankingEntry).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getRanking(mode: String): Result<List<RankingEntry>> {
        return try {
            val collection = getCollection(mode)
            
            // 1. Obtener todos los documentos de la colección de ranking (cada doc.id es el userId)
            val statsSnapshot = try {
                db.collection(collection).get().await()
            } catch (e: Exception) {
                null
            }
            
            // 2. Para cada documento, obtener el username usando su userId (doc.id)
            val rankingsWithStats = statsSnapshot?.documents?.mapNotNull { doc ->
                val userId = doc.id // El ID del documento es el userId
                
                // Consultar el username desde la colección "users" usando el userId
                // Campo "c" = username (formato abreviado)
                val username = try {
                    val userDoc = db.collection("users").document(userId).get().await()
                    userDoc.getString("c")?.takeIf { it.isNotBlank() } ?: "Usuario"
                } catch (e: Exception) {
                    // Si falla, usar el username guardado en las estadísticas como fallback
                    doc.getString("username")?.takeIf { it.isNotBlank() } ?: "Usuario"
                }
                
                RankingEntry(
                    userId = userId,
                    username = username,
                    totalGames = doc.getLong("totalGames")?.toInt() ?: 0,
                    bestScore = doc.getLong("bestScore")?.toInt() ?: Int.MAX_VALUE,
                    lastPlayed = doc.getLong("lastPlayed") ?: 0L
                )
            } ?: emptyList()
            
            // 3. Obtener todos los usuarios registrados que NO tienen estadísticas en este modo
            val allUsers = try {
                val allUsersSnapshot = db.collection("users").get().await()
                allUsersSnapshot.documents.mapNotNull { doc ->
                    val userId = doc.id
                    // Campo "c" = username (formato abreviado)
                    val username = doc.getString("c")?.takeIf { it.isNotBlank() } ?: "Usuario"
                    userId to username
                }
            } catch (e: Exception) {
                emptyList()
            }
            
            // 4. Obtener los userIds que ya tienen estadísticas
            val userIdsWithStats = rankingsWithStats.map { it.userId }.toSet()
            
            // 5. Agregar usuarios sin estadísticas
            val usersWithoutStats = allUsers
                .filter { (userId, _) -> userId !in userIdsWithStats }
                .map { (userId, username) ->
                    RankingEntry(
                        userId = userId,
                        username = username,
                        totalGames = 0,
                        bestScore = Int.MAX_VALUE,
                        lastPlayed = 0L
                    )
                }
            
            // 6. Combinar y ordenar
            val allRankings = (rankingsWithStats + usersWithoutStats).sortedWith(
                // Ordenar: primero los que tienen juegos (totalGames > 0), luego por mejor score, luego por última vez jugado
                // Los usuarios sin juegos aparecerán al final con totalGames = 0 y bestScore = Int.MAX_VALUE
                compareBy<RankingEntry> { it.totalGames == 0 }
                    .thenBy { it.bestScore }
                    .thenByDescending { it.lastPlayed }
            )
            
            Result.success(allRankings)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUserStats(mode: String, userId: String): Result<RankingEntry?> {
        return try {
            val collection = getCollection(mode)
            val doc = db.collection(collection)
                .document(userId)
                .get()
                .await()
            
            if (doc.exists()) {
                val entry = RankingEntry(
                    userId = doc.getString("userId") ?: "",
                    username = doc.getString("username") ?: "",
                    totalGames = doc.getLong("totalGames")?.toInt() ?: 0,
                    bestScore = doc.getLong("bestScore")?.toInt() ?: Int.MAX_VALUE,
                    lastPlayed = doc.getLong("lastPlayed") ?: 0L
                )
                Result.success(entry)
            } else {
                Result.success(null)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateUsernameInRankings(userId: String, newUsername: String): Result<Unit> {
        return try {
            val modes = listOf("facil", "intermedio", "dificil")
            modes.forEach { mode ->
                val collection = getCollection(mode)
                val docRef = db.collection(collection).document(userId)
                val doc = docRef.get().await()
                
                if (doc.exists()) {
                    docRef.update("username", newUsername).await()
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

