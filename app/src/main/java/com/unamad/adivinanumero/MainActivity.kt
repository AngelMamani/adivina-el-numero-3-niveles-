package com.unamad.adivinanumero

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.unamad.adivinanumero.ui.theme.AdivinaNumeroTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AdivinaNumeroTheme {
                AppContentWithFooter()
            }
        }
    }
}

// Función para cargar el username del usuario desde Firebase
private suspend fun cargarUsername(
    userId: String,
    onSuccess: (String?) -> Unit,
    onFailure: () -> Unit
) {
    val result = UserRepository.getUsername(userId)
    result.fold(
        onSuccess = { savedUsername ->
            onSuccess(savedUsername)
        },
        onFailure = {
            onFailure()
        }
    )
}

// Función para manejar el estado de autenticación del usuario
private fun manejarAuthState(
    auth: FirebaseAuth,
    onUserChange: (FirebaseUser?) -> Unit,
    onUsernameLoaded: (String?) -> Unit,
    scope: kotlinx.coroutines.CoroutineScope
): FirebaseAuth.AuthStateListener {
    return FirebaseAuth.AuthStateListener { firebaseAuth ->
        val user = firebaseAuth.currentUser
        onUserChange(user)
        
        if (user != null) {
            scope.launch {
                val userId = user.uid
                cargarUsername(
                    userId = userId,
                    onSuccess = { savedUsername ->
                        onUsernameLoaded(savedUsername)
                    },
                    onFailure = {
                        onUsernameLoaded(null)
                    }
                )
            }
        } else {
            onUsernameLoaded(null)
        }
    }
}

// Función para cerrar sesión del usuario
private fun cerrarSesion(
    context: android.content.Context,
    onSignOutComplete: () -> Unit
) {
    AuthManager.signOut(context)
    onSignOutComplete()
}

@Composable
fun AppContentWithFooter() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    // Estados del juego
    var isAuthenticated by remember { mutableStateOf(AuthManager.isUserSignedIn()) }
    var currentUser by remember { mutableStateOf(AuthManager.getCurrentUser()) }
    var username by remember { mutableStateOf<String?>(null) }
    var showUsernameScreen by remember { mutableStateOf(false) }
    var isLoadingUsername by remember { mutableStateOf(true) }
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Menu) }
    
    // Determinar si se debe mostrar el pie de página
    val mostrarFooter = isAuthenticated && 
                       currentUser != null && 
                       !isLoadingUsername && 
                       !showUsernameScreen

    // Función para actualizar el estado de username
    fun actualizarUsername(savedUsername: String?) {
        username = savedUsername
        showUsernameScreen = savedUsername == null || savedUsername.isEmpty()
        isLoadingUsername = false
    }

    // Función para manejar el login exitoso
    fun onLoginExitoso() {
        isAuthenticated = true
        currentUser = AuthManager.getCurrentUser()
    }

    // Función para manejar cuando se guarda el username
    fun onUsernameGuardado(savedUsername: String) {
        username = savedUsername
        showUsernameScreen = false
    }

    // Función para cambiar de pantalla
    fun cambiarPantalla(screen: Screen) {
        currentScreen = screen
    }

    // Función para manejar el cierre de sesión
    fun manejarCerrarSesion() {
        cerrarSesion(context) {
            isAuthenticated = false
            currentUser = null
            username = null
            showUsernameScreen = false
            isLoadingUsername = false
            currentScreen = Screen.Menu
        }
    }

    // Función para actualizar el username en el perfil
    fun actualizarUsernamePerfil(newUsername: String) {
        username = newUsername
    }

    // Verificar username desde Firebase cuando el usuario se autentica
    DisposableEffect(Unit) {
        val authStateListener = manejarAuthState(
            auth = FirebaseAuth.getInstance(),
            onUserChange = { user ->
                currentUser = user
                isAuthenticated = user != null
                if (user != null) {
                    isLoadingUsername = true
                } else {
                    username = null
                    showUsernameScreen = false
                    isLoadingUsername = false
                }
            },
            onUsernameLoaded = { savedUsername ->
                actualizarUsername(savedUsername)
            },
            scope = scope
        )
        
        AuthManager.addAuthStateListener(authStateListener)
        
        onDispose {
            AuthManager.removeAuthStateListener(authStateListener)
        }
    }

    // Verificar username cuando cambia el usuario autenticado
    LaunchedEffect(currentUser?.uid) {
        val userId = currentUser?.uid
        if (userId != null && username == null && !isLoadingUsername) {
            isLoadingUsername = true
            cargarUsername(
                userId = userId,
                onSuccess = { savedUsername ->
                    actualizarUsername(savedUsername)
                },
                onFailure = {
                    username = null
                    showUsernameScreen = true
                    isLoadingUsername = false
                }
            )
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (mostrarFooter) {
                FooterComponent()
            }
        }
    ) { innerPadding ->
        AppContent(
            modifier = Modifier.padding(innerPadding),
            isAuthenticated = isAuthenticated,
            currentUser = currentUser,
            username = username,
            showUsernameScreen = showUsernameScreen,
            isLoadingUsername = isLoadingUsername,
            currentScreen = currentScreen,
            onLoginExitoso = { onLoginExitoso() },
            onUsernameGuardado = { savedUsername -> onUsernameGuardado(savedUsername) },
            cambiarPantalla = { screen -> cambiarPantalla(screen) },
            manejarCerrarSesion = { manejarCerrarSesion() },
            actualizarUsernamePerfil = { newUsername -> actualizarUsernamePerfil(newUsername) },
            scope = scope,
            context = context
        )
    }
}

@Composable
private fun AppContent(
    modifier: Modifier = Modifier,
    isAuthenticated: Boolean,
    currentUser: FirebaseUser?,
    username: String?,
    showUsernameScreen: Boolean,
    isLoadingUsername: Boolean,
    currentScreen: Screen,
    onLoginExitoso: () -> Unit,
    onUsernameGuardado: (String) -> Unit,
    cambiarPantalla: (Screen) -> Unit,
    manejarCerrarSesion: () -> Unit,
    actualizarUsernamePerfil: (String) -> Unit,
    scope: kotlinx.coroutines.CoroutineScope,
    context: android.content.Context
) {
    // Renderizado de pantallas según el estado de autenticación
    when {
        !isAuthenticated || currentUser == null -> {
            LoginScreen(
                onLoginSuccess = { onLoginExitoso() },
                modifier = modifier
            )
        }
        isLoadingUsername -> {
            PantallaCarga(modifier = modifier)
        }
        showUsernameScreen -> {
            val email = currentUser?.email ?: ""
            val userId = currentUser?.uid ?: ""
            UsernameScreen(
                userEmail = email,
                userId = userId,
                onUsernameSaved = { savedUsername -> onUsernameGuardado(savedUsername) },
                modifier = modifier
            )
        }
        else -> {
            val email = currentUser?.email ?: ""
            val displayName = username ?: email
            
            NavegacionPantallas(
                currentScreen = currentScreen,
                userId = currentUser?.uid ?: "",
                username = displayName,
                email = email,
                onCambiarPantalla = { screen -> cambiarPantalla(screen) },
                onCerrarSesion = { manejarCerrarSesion() },
                onActualizarUsername = { newUsername -> actualizarUsernamePerfil(newUsername) },
                modifier = modifier
            )
        }
    }
}

// Función para mostrar la pantalla de carga
@Composable
private fun PantallaCarga(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFE3F2FD)),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.material3.CircularProgressIndicator(
            color = Color(0xFF1976D2)
        )
    }
}

// Función para manejar la navegación entre pantallas
@Composable
private fun NavegacionPantallas(
    currentScreen: Screen,
    userId: String,
    username: String,
    email: String,
    onCambiarPantalla: (Screen) -> Unit,
    onCerrarSesion: () -> Unit,
    onActualizarUsername: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    when (currentScreen) {
        Screen.Menu -> {
            MenuScreen(
                username = username,
                onSelectMode = { screen -> onCambiarPantalla(screen) },
                onConfig = { onCambiarPantalla(Screen.Config) },
                onSignOut = { onCerrarSesion() },
                modifier = modifier
            )
        }
        Screen.Facil -> {
            JuegoFacil(
                userId = userId,
                username = username,
                onVolver = { onCambiarPantalla(Screen.Menu) },
                onVerRanking = { onCambiarPantalla(Screen.RankingFacil) },
                modifier = modifier
            )
        }
        Screen.Intermedio -> {
            JuegoIntermedio(
                userId = userId,
                username = username,
                onVolver = { onCambiarPantalla(Screen.Menu) },
                onVerRanking = { onCambiarPantalla(Screen.RankingIntermedio) },
                modifier = modifier
            )
        }
        Screen.Dificil -> {
            JuegoDificil(
                userId = userId,
                username = username,
                onVolver = { onCambiarPantalla(Screen.Menu) },
                onVerRanking = { onCambiarPantalla(Screen.RankingDificil) },
                modifier = modifier
            )
        }
        Screen.Config -> {
            ConfigScreen(
                currentUsername = username,
                userEmail = email,
                userId = userId,
                onUsernameUpdated = { newUsername -> onActualizarUsername(newUsername) },
                onVolver = { onCambiarPantalla(Screen.Menu) },
                modifier = modifier
            )
        }
        Screen.RankingFacil -> {
            RankingFacil(
                currentUserId = userId,
                onVolver = { onCambiarPantalla(Screen.Facil) },
                modifier = modifier
            )
        }
        Screen.RankingIntermedio -> {
            RankingIntermedio(
                currentUserId = userId,
                onVolver = { onCambiarPantalla(Screen.Intermedio) },
                modifier = modifier
            )
        }
        Screen.RankingDificil -> {
            RankingDificil(
                currentUserId = userId,
                onVolver = { onCambiarPantalla(Screen.Dificil) },
                modifier = modifier
            )
        }
    }
}
