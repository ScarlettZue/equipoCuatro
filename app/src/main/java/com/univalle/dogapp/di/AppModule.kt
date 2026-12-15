package com.univalle.dogapp.di

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.univalle.dogapp.utils.Constants.BASE_URL
import com.univalle.dogapp.webservice.ApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

/**
 * Dependencias que Hilt entrega a los repositorios. Hay una sola instancia de cada una
 * mientras la app está abierta (SingletonComponent).
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    /** Firebase Authentication, para el login y el registro (HU 1.0). */
    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    /** Cloud Firestore, donde se guardan las citas (HU 2.0 a 5.0). */
    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    /** Cliente de Retrofit para la API de Dog CEO. */
    @Provides
    @Singleton
    fun provideRetrofit(): Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    /** Servicio con las rutas de razas e imágenes. */
    @Provides
    @Singleton
    fun provideApiService(retrofit: Retrofit): ApiService =
        retrofit.create(ApiService::class.java)
}
