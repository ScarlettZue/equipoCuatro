package com.univalle.dogapp.repository

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/** Hilt entrega FirebaseAuth desde di/AppModule. */
@Singleton
class AuthRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth
) {

    /** Inicia sesión con correo y contraseña en Firebase Auth. */
    suspend fun login(email: String, password: String) {
        withContext(Dispatchers.IO) {
            firebaseAuth.signInWithEmailAndPassword(email.trim(), password).await()
        }
    }

    /** Registra un nuevo usuario en Firebase Auth. */
    suspend fun register(email: String, password: String) {
        withContext(Dispatchers.IO) {
            firebaseAuth.createUserWithEmailAndPassword(email.trim(), password).await()
        }
    }

    fun isUserLoggedIn(): Boolean = firebaseAuth.currentUser != null

    fun logout() {
        firebaseAuth.signOut()
    }
}
