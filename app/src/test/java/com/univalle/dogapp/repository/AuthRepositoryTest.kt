package com.univalle.dogapp.repository

import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

/**
 * Pruebas unitarias de AuthRepository (HU 1.0) con FirebaseAuth simulado.
 * Cubre el 100% de los métodos públicos del repositorio (login, register, isUserLoggedIn y logout).
 */
class AuthRepositoryTest {

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var authRepository: AuthRepository

    @Before
    fun setUp() {
        firebaseAuth = mock()
        authRepository = AuthRepository(firebaseAuth)
    }

    @Test
    fun login_conEspaciosEnCorreo_recortaEspaciosYLlamaAFirebaseAuth() = runTest {
        val authResult: AuthResult = mock()
        whenever(firebaseAuth.signInWithEmailAndPassword("test@dogapp.com", "123456"))
            .thenReturn(Tasks.forResult(authResult))

        authRepository.login("  test@dogapp.com  ", "123456")

        verify(firebaseAuth).signInWithEmailAndPassword("test@dogapp.com", "123456")
    }

    @Test
    fun register_conEspaciosEnCorreo_recortaEspaciosYCreaUsuarioEnFirebase() = runTest {
        val authResult: AuthResult = mock()
        whenever(firebaseAuth.createUserWithEmailAndPassword("nuevo@dogapp.com", "123456"))
            .thenReturn(Tasks.forResult(authResult))

        authRepository.register("  nuevo@dogapp.com ", "123456")

        verify(firebaseAuth).createUserWithEmailAndPassword("nuevo@dogapp.com", "123456")
    }

    @Test
    fun isUserLoggedIn_cuandoHayUsuarioActivo_devuelveTrue() {
        val currentUser: FirebaseUser = mock()
        whenever(firebaseAuth.currentUser).thenReturn(currentUser)

        val result = authRepository.isUserLoggedIn()

        assertTrue(result)
    }

    @Test
    fun isUserLoggedIn_cuandoNoHayUsuarioActivo_devuelveFalse() {
        whenever(firebaseAuth.currentUser).thenReturn(null)

        val result = authRepository.isUserLoggedIn()

        assertFalse(result)
    }

    @Test
    fun logout_cierraSesionEnFirebaseAuth() {
        authRepository.logout()

        verify(firebaseAuth).signOut()
    }
}