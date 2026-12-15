package com.univalle.dogapp

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/** Punto de entrada de Dagger Hilt: genera el contenedor de dependencias de toda la app. */
@HiltAndroidApp
class DogAppApplication : Application()
