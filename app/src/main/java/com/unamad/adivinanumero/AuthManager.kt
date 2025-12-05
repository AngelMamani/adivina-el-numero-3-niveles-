package com.unamad.adivinanumero

import android.content.Context
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await

object AuthManager {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    
    fun getCurrentUser(): FirebaseUser? = auth.currentUser
    
    fun isUserSignedIn(): Boolean {
        return auth.currentUser != null
    }
    
    fun addAuthStateListener(listener: com.google.firebase.auth.FirebaseAuth.AuthStateListener) {
        auth.addAuthStateListener(listener)
    }
    
    fun removeAuthStateListener(listener: com.google.firebase.auth.FirebaseAuth.AuthStateListener) {
        auth.removeAuthStateListener(listener)
    }
    
    fun getGoogleSignInClient(context: Context): GoogleSignInClient {
        val webClientId = try {
            val clientId = context.getString(R.string.default_web_client_id)
            if (clientId.isNotEmpty()) clientId else null
        } catch (e: Exception) {
            null
        }
        
        val gsoBuilder = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
        
        webClientId?.let {
            gsoBuilder.requestIdToken(it)
        } ?: run {
            // Si no hay web client ID, aún podemos intentar el sign-in básico
            // pero necesitarás agregar el google-services.json para que funcione completamente
        }
        
        return GoogleSignIn.getClient(context, gsoBuilder.build())
    }
    
    suspend fun signInWithGoogle(account: GoogleSignInAccount): Result<FirebaseUser> {
        return try {
            if (account.idToken == null) {
                return Result.failure(Exception("No se pudo obtener el token de Google"))
            }
            
            val credential = GoogleAuthProvider.getCredential(account.idToken, null)
            val result = auth.signInWithCredential(credential).await()
            val user = result.user ?: return Result.failure(Exception("No se pudo obtener el usuario"))
            
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    fun signOut(context: Context) {
        auth.signOut()
        getGoogleSignInClient(context).signOut()
    }
}

