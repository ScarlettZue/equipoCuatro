package com.univalle.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.univalle.dogapp.model.Appointment
import com.univalle.dogapp.repository.AppointmentRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.doThrow
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

/**
 * Pruebas de AppointmentViewModel (HU 2.0 a 5.0) con el repositorio de Firestore y Retrofit
 * simulado. Cubre los 6 métodos públicos del ViewModel.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class AppointmentViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var appointmentRepository: AppointmentRepository
    private lateinit var appointmentViewModel: AppointmentViewModel

    private val firstAppointment = Appointment(
        id = 1,
        dogName = "Firulais",
        breed = "Beagle",
        ownerName = "Ana",
        phone = "3001234567",
        symptom = "No come",
        photoUrl = "https://images.dog.ceo/breeds/beagle/1.jpg"
    )
    private val secondAppointment = firstAppointment.copy(id = 2, dogName = "Toby")

    @Before
    fun setUp() {
        appointmentRepository = mock()
        appointmentViewModel = AppointmentViewModel(appointmentRepository)
    }

    // ------------------------------------------------------------ getListAppointments

    @Test
    fun getListAppointments_actualizaLaListaDelHome() = runTest {
        val appointments = mutableListOf(firstAppointment, secondAppointment)
        whenever(appointmentRepository.getListAppointments()).thenReturn(appointments)

        appointmentViewModel.getListAppointments()

        assertEquals(appointments, appointmentViewModel.listAppointments.value)
        assertEquals(false, appointmentViewModel.progressState.value)
    }

    // ------------------------------------------------------------ getAppointmentById

    @Test
    fun getAppointmentById_existente_publicaLaCita() = runTest {
        whenever(appointmentRepository.getAppointmentById(1)).thenReturn(firstAppointment)

        appointmentViewModel.getAppointmentById(1)

        assertEquals(firstAppointment, appointmentViewModel.appointment.value)
    }

    @Test
    fun getAppointmentById_inexistente_publicaNull() = runTest {
        whenever(appointmentRepository.getAppointmentById(99)).thenReturn(null)

        appointmentViewModel.getAppointmentById(99)

        assertNull(appointmentViewModel.appointment.value)
    }

    // ------------------------------------------------------------ saveAppointment

    @Test
    fun saveAppointment_exitoso_llamaAlRepositorioYDevuelveTrue() = runTest {
        val newAppointment = firstAppointment.copy(id = 0, photoUrl = "")
        // saveAppointment devuelve Int: con doReturn el stub no evalúa el valor de la llamada.
        doReturn(1).whenever(appointmentRepository).saveAppointment(newAppointment)
        var result: Boolean? = null

        appointmentViewModel.saveAppointment(newAppointment) { result = it }

        verify(appointmentRepository).saveAppointment(newAppointment)
        assertTrue(result!!)
        assertEquals(false, appointmentViewModel.progressState.value)
    }

    @Test
    fun saveAppointment_conError_devuelveFalse() = runTest {
        doThrow(RuntimeException("Sin conexión"))
            .whenever(appointmentRepository).saveAppointment(any())
        var result: Boolean? = null

        appointmentViewModel.saveAppointment(firstAppointment) { result = it }

        assertFalse(result!!)
        assertEquals(false, appointmentViewModel.progressState.value)
    }

    // ------------------------------------------------------------ updateAppointment

    @Test
    fun updateAppointment_exitoso_devuelveTrue() = runTest {
        val edited = firstAppointment.copy(dogName = "Firulais Jr")
        whenever(appointmentRepository.updateAppointment(edited)).thenReturn(Unit)
        var result: Boolean? = null

        appointmentViewModel.updateAppointment(edited) { result = it }

        verify(appointmentRepository).updateAppointment(edited)
        assertTrue(result!!)
    }

    @Test
    fun updateAppointment_conError_devuelveFalse() = runTest {
        whenever(appointmentRepository.updateAppointment(any()))
            .thenThrow(RuntimeException("Sin permisos"))
        var result: Boolean? = null

        appointmentViewModel.updateAppointment(firstAppointment) { result = it }

        assertFalse(result!!)
    }

    // ------------------------------------------------------------ deleteAppointment

    @Test
    fun deleteAppointment_exitoso_devuelveTrue() = runTest {
        whenever(appointmentRepository.deleteAppointment(firstAppointment)).thenReturn(Unit)
        var result: Boolean? = null

        appointmentViewModel.deleteAppointment(firstAppointment) { result = it }

        verify(appointmentRepository).deleteAppointment(firstAppointment)
        assertTrue(result!!)
    }

    @Test
    fun deleteAppointment_conError_devuelveFalse() = runTest {
        whenever(appointmentRepository.deleteAppointment(any()))
            .thenThrow(RuntimeException("Sin conexión"))
        var result: Boolean? = null

        appointmentViewModel.deleteAppointment(firstAppointment) { result = it }

        assertFalse(result!!)
    }

    // ------------------------------------------------------------ getBreeds

    @Test
    fun getBreeds_conInternet_publicaLasRazas() = runTest {
        val breeds = listOf("beagle", "boxer", "pug")
        whenever(appointmentRepository.getBreeds()).thenReturn(breeds)

        appointmentViewModel.getBreeds()

        assertEquals(breeds, appointmentViewModel.listBreeds.value)
    }

    @Test
    fun getBreeds_sinInternet_publicaListaVacia() = runTest {
        whenever(appointmentRepository.getBreeds()).thenThrow(RuntimeException("Sin internet"))

        appointmentViewModel.getBreeds()

        assertEquals(emptyList<String>(), appointmentViewModel.listBreeds.value)
    }
}
