package com.unamad.adivinanumero

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun ConfigScreen(
    currentUsername: String,
    userEmail: String,
    userId: String,
    onUsernameUpdated: (String) -> Unit,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var username by remember { mutableStateOf(currentUsername) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFE3F2FD))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Configuración",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1976D2),
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Text(
            text = "Cambia tu nombre de usuario",
            fontSize = 16.sp,
            color = Color(0xFF757575),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Text(
            text = userEmail,
            fontSize = 14.sp,
            color = Color(0xFF9E9E9E),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        TextField(
            value = username,
            onValueChange = {
                username = it
                errorMessage = null
            },
            label = { Text("Nombre de usuario") },
            placeholder = { Text("Ej: Jugador123") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            singleLine = true,
            isError = errorMessage != null
        )

        if (errorMessage != null) {
            Text(
                text = errorMessage ?: "",
                fontSize = 12.sp,
                color = Color(0xFFD32F2F),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            )
        }

        Button(
            onClick = {
                val trimmedUsername = username.trim()

                when {
                    trimmedUsername.isEmpty() -> {
                        errorMessage = "El nombre de usuario no puede estar vacío"
                    }
                    trimmedUsername.length < 3 -> {
                        errorMessage = "El nombre de usuario debe tener al menos 3 caracteres"
                    }
                    trimmedUsername.length > 20 -> {
                        errorMessage = "El nombre de usuario no puede tener más de 20 caracteres"
                    }
                    !trimmedUsername.matches(Regex("^[a-zA-Z0-9_]+$")) -> {
                        errorMessage = "Solo se permiten letras, números y guiones bajos"
                    }
                    else -> {
                        isLoading = true
                        errorMessage = null

                        scope.launch {
                            val saveResult = UserRepository.saveUsername(userId, userEmail, trimmedUsername)
                            saveResult.fold(
                                onSuccess = {
                                    val updateRankingResult = RankingRepository.updateUsernameInRankings(userId, trimmedUsername)
                                    updateRankingResult.fold(
                                        onSuccess = {
                                            onUsernameUpdated(trimmedUsername)
                                            onVolver()
                                        },
                                        onFailure = { exception ->
                                            errorMessage = "Error al actualizar rankings: ${exception.message ?: "Error desconocido"}"
                                            isLoading = false
                                        }
                                    )
                                },
                                onFailure = { exception ->
                                    errorMessage = "Error al guardar en la base de datos: ${exception.message ?: "Error desconocido"}"
                                    isLoading = false
                                }
                            )
                        }
                    }
                }
            },
            enabled = !isLoading && username.trim().isNotEmpty(),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(bottom = 16.dp)
        ) {
            Text(
                text = if (isLoading) "Guardando..." else "Guardar cambios",
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium
            )
        }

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

