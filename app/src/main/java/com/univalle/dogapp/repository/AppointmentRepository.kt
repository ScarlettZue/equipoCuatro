package com.univalle.dogapp.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.univalle.dogapp.model.Appointment
import com.univalle.dogapp.utils.Constants.COLLECTION_APPOINTMENTS
import com.univalle.dogapp.utils.Constants.COLLECTION_COUNTERS
import com.univalle.dogapp.utils.Constants.DOC_APPOINTMENTS_COUNTER
import com.univalle.dogapp.utils.Constants.FIELD_ID
import com.univalle.dogapp.utils.Constants.FIELD_LAST_ID
import com.univalle.dogapp.webservice.ApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/** Hilt entrega FirebaseFirestore y ApiService desde di/AppModule. */
@Singleton
class AppointmentRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val apiService: ApiService
) {

    // ------------------------------------------------------------ Cloud Firestore

    /**
     * Obtiene la imagen de la raza y guarda la cita en Firestore asignando un turno
     * autoincremental de forma atómica con una transacción.
     */
    suspend fun saveAppointment(appointment: Appointment): Int {
        return withContext(Dispatchers.IO) {
            val photoUrl = getBreedImage(appointment.breed)
            val counterRef = firestore.collection(COLLECTION_COUNTERS)
                .document(DOC_APPOINTMENTS_COUNTER)
            val appointmentsRef = firestore.collection(COLLECTION_APPOINTMENTS)

            firestore.runTransaction { transaction ->
                val snapshot = transaction.get(counterRef)
                val nextId = (snapshot.getLong(FIELD_LAST_ID) ?: 0L) + 1L
                val newAppointment = appointment.copy(
                    id = nextId.toInt(),
                    photoUrl = photoUrl
                )
                transaction.set(counterRef, mapOf(FIELD_LAST_ID to nextId))
                transaction.set(appointmentsRef.document(nextId.toString()), newAppointment)
                nextId.toInt()
            }.await()
        }
    }

    suspend fun getListAppointments(): MutableList<Appointment> {
        return withContext(Dispatchers.IO) {
            firestore.collection(COLLECTION_APPOINTMENTS)
                .orderBy(FIELD_ID)
                .get()
                .await()
                .toObjects(Appointment::class.java)
                .toMutableList()
        }
    }

    suspend fun getAppointmentById(id: Int): Appointment? {
        return withContext(Dispatchers.IO) {
            firestore.collection(COLLECTION_APPOINTMENTS)
                .document(id.toString())
                .get()
                .await()
                .toObject(Appointment::class.java)
        }
    }

    /**
     * Actualiza la cita en Firestore. Solo pide una imagen nueva si cambió la raza
     * o si la cita no tenía imagen; así la foto no cambia al editar otros campos.
     */
    suspend fun updateAppointment(appointment: Appointment) {
        withContext(Dispatchers.IO) {
            val saved = getAppointmentById(appointment.id)
            val keepPhoto = saved != null && saved.photoUrl.isNotEmpty() &&
                normalizeBreed(saved.breed) == normalizeBreed(appointment.breed)
            val photoUrl = if (keepPhoto) saved!!.photoUrl else getBreedImage(appointment.breed)
            val updated = appointment.copy(photoUrl = photoUrl)

            firestore.collection(COLLECTION_APPOINTMENTS)
                .document(appointment.id.toString())
                .set(updated)
                .await()
        }
    }

    suspend fun deleteAppointment(appointment: Appointment) {
        withContext(Dispatchers.IO) {
            firestore.collection(COLLECTION_APPOINTMENTS)
                .document(appointment.id.toString())
                .delete()
                .await()
        }
    }

    // ------------------------------------------------------------ API Dog CEO

    /** Lista de razas en orden alfabético. Lanza una excepción si no hay internet. */
    suspend fun getBreeds(): List<String> {
        return withContext(Dispatchers.IO) {
            apiService.getBreeds().breeds.keys.sorted()
        }
    }

    /**
     * URL de una imagen de la raza. Si la raza no existe en la API usa la
     * imagen aleatoria del enunciado; si no hay internet devuelve "".
     */
    suspend fun getBreedImage(breed: String): String {
        return withContext(Dispatchers.IO) {
            try {
                apiService.getBreedImage(normalizeBreed(breed)).imageUrl
            } catch (e: Exception) {
                try {
                    apiService.getRandomImage().imageUrl
                } catch (e: Exception) {
                    ""
                }
            }
        }
    }

    // La API espera la raza en minúscula y sin espacios alrededor.
    private fun normalizeBreed(breed: String): String = breed.trim().lowercase()
}
