package com.univalle.dogapp.model

import java.io.Serializable

/**
 * Cita de una mascota almacenada en Cloud Firestore.
 * Todos los campos tienen valor por defecto para que Firestore pueda deserializar el objeto.
 */
data class Appointment(
    val id: Int = 0,
    val dogName: String = "",
    val breed: String = "",
    val ownerName: String = "",
    val phone: String = "",
    val symptom: String = "",
    // URL de la imagen de la raza. Se guarda para que el Home y el Detalle
    // muestren la misma imagen (la API devuelve una distinta en cada llamada).
    val photoUrl: String = ""
) : Serializable
