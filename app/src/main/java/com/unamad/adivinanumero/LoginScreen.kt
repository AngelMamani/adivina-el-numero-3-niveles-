package com.unamad.adivinanumero

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.common.api.ApiException
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val signInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        scope.launch {
            isLoading = false
            errorMessage = null
            
            try {
                if (result.data == null) {
                    errorMessage = "No se pudo obtener la información de la cuenta"
                    return@launch
                }
                
                val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
                val account = task.getResult(ApiException::class.java)
                
                if (account == null) {
                    errorMessage = "No se pudo obtener la cuenta de Google"
                    return@launch
                }
                
                val email = account.email
                if (email == null) {
                    errorMessage = "No se pudo obtener el correo electrónico"
                    return@launch
                }
                
                isLoading = true
                errorMessage = null
                
                val authResult = AuthManager.signInWithGoogle(account)
                authResult.fold(
                    onSuccess = { user ->
                        onLoginSuccess()
                    },
                    onFailure = { exception ->
                        errorMessage = "Error al iniciar sesión: ${exception.message ?: "Error desconocido"}"
                        isLoading = false
                    }
                )
            } catch (e: ApiException) {
                when (e.statusCode) {
                    12501 -> {
                        errorMessage = null
                    }
                    10 -> errorMessage = "Error de desarrollo. Verifica la configuración"
                    else -> errorMessage = "Error al iniciar sesión con Google: ${e.message ?: "Error desconocido"}"
                }
                isLoading = false
            } catch (e: Exception) {
                errorMessage = "Error inesperado: ${e.message ?: "Error desconocido"}"
                isLoading = false
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFE3F2FD))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Adivina el Número",
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1976D2),
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Text(
            text = "Inicia sesión con tu cuenta de Google",
            fontSize = 16.sp,
            color = Color(0xFF757575),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 48.dp)
        )

        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.padding(16.dp),
                color = Color(0xFF1976D2)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Iniciando sesión...",
                fontSize = 14.sp,
                color = Color(0xFF757575)
            )
        } else {
            Button(
                onClick = {
                    errorMessage = null
                    isLoading = false
                    try {
                        val signInClient = AuthManager.getGoogleSignInClient(context)
                        signInLauncher.launch(signInClient.signInIntent)
                    } catch (e: Exception) {
                        errorMessage = "Error al iniciar sesión: ${e.message ?: "Verifica la configuración de Google Sign-In"}"
                        isLoading = false
                    }
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(
                    text = "Continuar con Google",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        errorMessage?.let { error ->
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = error,
                fontSize = 14.sp,
                color = Color(0xFFD32F2F),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = "Se requiere una cuenta de Google para acceder",
            fontSize = 12.sp,
            color = Color(0xFF9E9E9E),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}

