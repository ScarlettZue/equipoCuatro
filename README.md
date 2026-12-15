# DogApp - equipoCuatro

Agenda de citas para mascotas. Miniproyecto 2 de Desarrollo de Aplicaciones para Dispositivos Móviles (Universidad del Valle, 2026-2).

## Requisitos para abrir el proyecto

- Android Studio con el SDK de Android 34.
- **JDK 17 para Gradle.** El proyecto usa Gradle 8.0, AGP 8.1.1 y Kotlin 1.9.0 (la misma configuración de los ejemplos de clase), que no funcionan con un JDK más nuevo. En Android Studio: `Settings > Build, Execution, Deployment > Build Tools > Gradle > Gradle JDK` y elegir un JDK 17.

## Arquitectura

MVVM con Repository e inyección de dependencias con Dagger Hilt. Todo el código está en `app/src/main/java/com/univalle/dogapp`:

| Paquete | Contenido |
|---|---|
| `view` | `MainActivity` (contenedor del Navigation), `fragment`, `adapter` y `viewholder` |
| `viewmodel` | ViewModels con LiveData |
| `repository` | Puente entre los ViewModels y las fuentes de datos |
| `model` | Data class de las citas (Firestore) y respuestas de la API |
| `di` | Módulo de Hilt que provee FirebaseAuth, FirebaseFirestore, Retrofit y ApiService |
| `webservice` | Servicio de Retrofit para la API de Dog CEO |
| `utils` | Constantes |

Regla del equipo: ningún fragment o activity consulta la base de datos ni la API directamente; siempre se pasa por ViewModel y Repository.

Con Hilt, `MainActivity` y los fragments llevan `@AndroidEntryPoint`, los ViewModels `@HiltViewModel` y los repositorios reciben sus dependencias con `@Inject constructor`. La clase `DogAppApplication` (`@HiltAndroidApp`) está registrada en el manifest.

## Login y Registro (HU 1.0)

`AuthViewModel` usa Firebase Authentication con correo y contraseña:

| Necesito | Llamar | Observar |
|---|---|---|
| Iniciar sesión | `login(email, password) { ok -> ... }` | `progressState` |
| Registrar un usuario | `register(email, password) { ok -> ... }` | `progressState` |

Firebase exige contraseñas de al menos 6 caracteres; como el campo Password admite máximo 6 números, para registrarse hay que escribir exactamente 6 dígitos (por ejemplo `123456`).

## Capa de datos de las citas

Todas las historias usan el mismo `AppointmentViewModel`:

```kotlin
private val appointmentViewModel: AppointmentViewModel by viewModels()
```

| Necesito | Llamar | Observar |
|---|---|---|
| Listar las citas (Home) | `getListAppointments()` | `listAppointments` |
| Traer una cita por su id (Detalle, Editar) | `getAppointmentById(id)` | `appointment` |
| Guardar una cita (Nueva Cita) | `saveAppointment(cita) { ok -> ... }` | |
| Editar una cita | `updateAppointment(cita) { ok -> ... }` | |
| Eliminar una cita | `deleteAppointment(cita) { ok -> ... }` | |
| Lista de razas para el campo Raza | `getBreeds()` | `listBreeds` |
| Saber si hay una operación en curso (loading) | | `progressState` |

- Las citas se guardan en Cloud Firestore (colección `appointments`); las reglas exigen un usuario autenticado, así que primero hay que iniciar sesión.
- La cita es el modelo `Appointment` (`id`, `dogName`, `breed`, `ownerName`, `phone`, `symptom`, `photoUrl`). El `id` es el turno: se asigna con una transacción sobre el contador `counters/appointments`.
- Al guardar no se envía `photoUrl`: el repositorio consulta la imagen de la raza en la API y la guarda con la cita. Al editar solo se cambia la imagen si cambió la raza.
- La función que va entre llaves en guardar, editar y eliminar se ejecuta cuando la operación termina; ahí se navega al Home.
## Pruebas unitarias

Están en `app/src/test/java/com/univalle/dogapp/viewmodel` (JUnit + Mockito, con los repositorios simulados) y cubren todos los métodos de `AuthViewModel` y `AppointmentViewModel`. Se ejecutan sin emulador:

```bash
./gradlew testDebugUnitTest
```

## Navegación

Un solo `MainActivity` con el grafo `res/navigation/nav_graph.xml`:

| Historia | Fragment |
|---|---|
| HU 0.1 Ventana Splash | `SplashFragment` |
| HU 1.0 Ventana Login y Registro | `LoginFragment` |
| HU 2.0 Home Administrador de Citas | `HomeFragment` |
| HU 3.0 Ventana Nueva Cita | `AddAppointmentFragment` |
| HU 4.0 Ventana Detalle de la Cita | `AppointmentDetailsFragment` |
| HU 5.0 Ventana Editar Cita | `EditAppointmentFragment` |

## Librerías

Firebase Authentication, Cloud Firestore, Dagger Hilt, Navigation, corrutinas, ViewModel y LiveData, DataBinding, Retrofit con Gson, Glide y Lottie. Pruebas: JUnit, Mockito, mockito-kotlin, kotlinx-coroutines-test y core-testing.

## Convención de commits

[Conventional Commits](https://www.conventionalcommits.org/es/): `tipo: descripción en minúscula`, por ejemplo `feat: agregar animación de huella en el login`. Tipos usados: `feat`, `fix`, `chore`, `build`, `docs`, `style`, `refactor`, `test`.
