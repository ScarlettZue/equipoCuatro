package com.univalle.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.univalle.dogapp.repository.AuthRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

/** Pruebas de AuthViewModel (HU 1.0) con el repositorio de Firebase Auth simulado. */
@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var authRepository: AuthRepository
    private lateinit var authViewModel: AuthViewModel

    private val email = "test@dogapp.com"
    private val password = "123456"

    @Before
    fun setUp() {
        authRepository = mock()
        authViewModel = AuthViewModel(authRepository)
    }

    // ------------------------------------------------------------ login

    @Test
    fun login_credencialesCorrectas_devuelveTrue() = runTest {
        whenever(authRepository.login(email, password)).thenReturn(Unit)
        var result: Boolean? = null

        authViewModel.login(email, password) { result = it }

        verify(authRepository).login(email, password)
        assertEquals(true, result)
        assertEquals(false, authViewModel.progressState.value)
    }

    @Test
    fun login_credencialesIncorrectas_devuelveFalse() = runTest {
        whenever(authRepository.login(any(), any()))
            .thenThrow(RuntimeException("Credenciales inválidas"))
        var result: Boolean? = null

        authViewModel.login(email, "000000") { result = it }

        assertEquals(false, result)
        assertEquals(false, authViewModel.progressState.value)
    }

    @Test
    fun login_muestraYOcultaElLoading() = runTest {
        whenever(authRepository.login(email, password)).thenReturn(Unit)
        val states = mutableListOf<Boolean>()
        authViewModel.progressState.observeForever { states.add(it) }

        authViewModel.login(email, password) { }

        // Valor inicial, inicio de la operación y fin de la operación.
        assertEquals(listOf(false, true, false), states)
    }

    // ------------------------------------------------------------ register

    @Test
    fun register_datosValidos_devuelveTrue() = runTest {
        whenever(authRepository.register(email, password)).thenReturn(Unit)
        var result: Boolean? = null

        authViewModel.register(email, password) { result = it }

        verify(authRepository).register(email, password)
        assertTrue(result!!)
    }

    @Test
    fun register_errorDeFirebase_devuelveFalse() = runTest {
        // Por ejemplo: correo ya registrado o contraseña de menos de 6 dígitos.
        whenever(authRepository.register(any(), any()))
            .thenThrow(RuntimeException("Error en el registro"))
        var result: Boolean? = null

        authViewModel.register(email, "123") { result = it }

        assertFalse(result!!)
        assertEquals(false, authViewModel.progressState.value)
    }
}
