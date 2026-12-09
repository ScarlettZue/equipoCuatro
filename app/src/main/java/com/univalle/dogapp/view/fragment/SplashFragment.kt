package com.univalle.dogapp.view.fragment

import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.animation.AnimationUtils
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.univalle.dogapp.R
import com.univalle.dogapp.databinding.FragmentSplashBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashFragment : Fragment() {
    private lateinit var binding: FragmentSplashBinding

    // Tiempo que le falta al splash. Se descuenta solo mientras la ventana está visible,
    // así que si el usuario minimiza la app el conteo sigue donde iba al volver.
    private var tiempoRestante = DURACION_SPLASH

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentSplashBinding.inflate(inflater)
        binding.lifecycleOwner = this
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // Al girar el celular se conserva lo que ya se había esperado.
        tiempoRestante = savedInstanceState?.getLong(KEY_TIEMPO_RESTANTE) ?: DURACION_SPLASH
        animarIcono()
        esperarYNavegar()
    }

    override fun onResume() {
        super.onResume()
        // Sin barras de estado ni de navegación durante el splash (criterio 1).
        mostrarBarrasSistema(false)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // Las demás ventanas sí muestran las barras.
        mostrarBarrasSistema(true)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putLong(KEY_TIEMPO_RESTANTE, tiempoRestante)
    }

    private fun animarIcono() {
        val animacion = AnimationUtils.loadAnimation(requireContext(), R.anim.splash_paw)
        binding.ivPaw.startAnimation(animacion)
    }

    private fun esperarYNavegar() {
        viewLifecycleOwner.lifecycleScope.launch {
            // Solo cuenta mientras la ventana está en primer plano: si la app está minimizada
            // no se navega, porque el cambio de fragment fallaría con la actividad detenida.
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                val inicio = SystemClock.elapsedRealtime()
                try {
                    delay(tiempoRestante)
                    // A los 5 segundos pasa al login (criterio 4). La acción saca el splash
                    // de la pila, así que atrás en el login sale de la app (criterio 5).
                    findNavController().navigate(R.id.action_splashFragment_to_loginFragment)
                } finally {
                    val esperado = SystemClock.elapsedRealtime() - inicio
                    tiempoRestante = (tiempoRestante - esperado).coerceAtLeast(0)
                }
            }
        }
    }

    private fun mostrarBarrasSistema(mostrar: Boolean) {
        val window = requireActivity().window
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            // Sin barras, Android deja en negro la franja de la cámara frontal. Mientras dura
            // el splash, el fondo azul también la cubre.
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode = if (mostrar) {
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_DEFAULT
                } else {
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                }
            }
        }
        // El contenido ocupa también el espacio de las barras ocultas, para que no quede una franja vacía.
        WindowCompat.setDecorFitsSystemWindows(window, mostrar)
        if (mostrar) {
            controller.show(WindowInsetsCompat.Type.systemBars())
        } else {
            // Si el usuario desliza desde el borde, las barras aparecen un momento y se vuelven a ocultar.
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        }
    }

    companion object {
        private const val DURACION_SPLASH = 5_000L
        private const val KEY_TIEMPO_RESTANTE = "tiempo_restante"
    }
}
