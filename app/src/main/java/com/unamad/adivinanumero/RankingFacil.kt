package com.unamad.adivinanumero

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun RankingFacil(
    currentUserId: String,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var rankings by remember { mutableStateOf<List<RankingEntry>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun loadRanking() {
        scope.launch {
            isLoading = true
            errorMessage = null
            val result = RankingRepository.getRanking("facil")
            result.fold(
                onSuccess = { rankingList ->
                    rankings = rankingList
                    isLoading = false
                },
                onFailure = { exception ->
                    val errorMsg = exception.message ?: "Error desconocido"
                    errorMessage = if (errorMsg.contains("PERMISSION_DENIED", ignoreCase = true)) {
                        "Error de permisos: Verifica las reglas de Firestore en Firebase Console"
                    } else {
                        "Error al cargar el ranking: $errorMsg"
                    }
                    isLoading = false
                }
            )
        }
    }

    LaunchedEffect(Unit) {
        loadRanking()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFE3F2FD))
            .padding(16.dp)
    ) {
        Text(
            text = "Ranking - Modo Fácil",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1976D2),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            textAlign = TextAlign.Center
        )

        Text(
            text = "Números del 1 al 100",
            fontSize = 14.sp,
            color = Color(0xFF757575),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            textAlign = TextAlign.Center
        )

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF1976D2))
            }
        } else if (errorMessage != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = errorMessage ?: "",
                    color = Color(0xFFD32F2F),
                    textAlign = TextAlign.Center
                )
            }
        } else if (rankings.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Aún no hay usuarios registrados",
                    color = Color(0xFF757575),
                    textAlign = TextAlign.Center
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1976D2))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Pos",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.weight(0.15f)
                )
                Text(
                    text = "Usuario",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.weight(0.4f)
                )
                Text(
                    text = "Juegos",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.weight(0.2f),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Record",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.weight(0.2f),
                    textAlign = TextAlign.Center
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                itemsIndexed(rankings) { index, entry ->
                    RankingItem(
                        position = index + 1,
                        entry = entry,
                        isCurrentUser = entry.userId == currentUserId,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onVolver,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text("Volver", fontSize = 16.sp)
        }
    }
}

@Composable
fun RankingItem(
    position: Int,
    entry: RankingEntry,
    isCurrentUser: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .background(
                if (isCurrentUser) Color(0xFFFFEB3B) else Color.White
            )
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$position",
            fontSize = 14.sp,
            fontWeight = if (position <= 3) FontWeight.Bold else FontWeight.Normal,
            color = if (position <= 3) Color(0xFF1976D2) else Color(0xFF424242),
            modifier = Modifier.weight(0.15f)
        )
        Text(
            text = entry.username.ifEmpty { "Usuario" },
            fontSize = 14.sp,
            fontWeight = if (isCurrentUser) FontWeight.Bold else FontWeight.Normal,
            color = if (isCurrentUser) Color(0xFF1976D2) else Color(0xFF424242),
            modifier = Modifier.weight(0.4f)
        )
        Text(
            text = "${entry.totalGames}",
            fontSize = 14.sp,
            color = Color(0xFF424242),
            modifier = Modifier.weight(0.2f),
            textAlign = TextAlign.Center
        )
        Text(
            text = if (entry.bestScore == Int.MAX_VALUE) "-" else "${entry.bestScore}",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = if (entry.bestScore <= 5) Color(0xFF4CAF50) else Color(0xFF424242),
            modifier = Modifier.weight(0.2f),
            textAlign = TextAlign.Center
        )
    }
}

