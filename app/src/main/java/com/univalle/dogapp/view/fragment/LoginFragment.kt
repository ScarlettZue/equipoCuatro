package com.univalle.dogapp.view.fragment

import android.graphics.Typeface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.univalle.dogapp.R
import com.univalle.dogapp.databinding.FragmentLoginBinding
import com.univalle.dogapp.viewmodel.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint

/** HU 1.0 Ventana Login y Registro con Firebase Authentication (correo y contraseña). */
@AndroidEntryPoint
class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    private val authViewModel: AuthViewModel by viewModels()

    // true mientras Firebase responde: evita enviar dos veces el mismo login o registro.
    private var isLoading = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        binding.lifecycleOwner = viewLifecycleOwner
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupInputs()
        setupListeners()
        observeProgress()
        updateButtons()
    }

    // ------------------------------------------------------------ Campos

    private fun setupInputs() {
        // Cada cambio en Email o Password recalcula si Login y Regístrate se habilitan.
        binding.etEmail.doAfterTextChanged { updateButtons() }
        binding.etPassword.doAfterTextChanged { updateButtons() }
    }

    private fun email(): String = binding.etEmail.text?.toString()?.trim().orEmpty()

    private fun password(): String = binding.etPassword.text?.toString().orEmpty()

    private fun areFieldsFilled(): Boolean = email().isNotEmpty() && password().isNotEmpty()

    /**
     * Criterios 8, 9, 12 y 13: Login y Regístrate quedan inactivos mientras falte el Email
     * o el Password. Al habilitarse, el texto se ve blanco y en negrilla.
     */
    private fun updateButtons() {
        val enabled = areFieldsFilled() && !isLoading
        val style = if (areFieldsFilled()) Typeface.BOLD else Typeface.NORMAL

        binding.btnLogin.isEnabled = enabled
        binding.btnLogin.setTypeface(null, style)
        binding.tvRegister.isEnabled = enabled
        binding.tvRegister.setTypeface(null, style)
    }

    // ------------------------------------------------------------ Login y Registro

    private fun setupListeners() {
        binding.btnLogin.setOnClickListener { login() }
        binding.tvRegister.setOnClickListener { register() }
    }

    /** Criterios 10 y 11: si el login es correcto va al Home; si no, Toast "Login incorrecto". */
    private fun login() {
        if (!areFieldsFilled() || isLoading) return
        hideKeyboard()
        authViewModel.login(email(), password()) { success ->
            onAuthFinished(success, R.string.login_error)
        }
    }

    /**
     * Criterios 14 y 15: si el registro es correcto va al Home; si falla (correo repetido,
     * formato inválido o menos de 6 dígitos), Toast "Error en el registro".
     */
    private fun register() {
        if (!areFieldsFilled() || isLoading) return
        hideKeyboard()
        authViewModel.register(email(), password()) { success ->
            onAuthFinished(success, R.string.register_error)
        }
    }

    private fun onAuthFinished(success: Boolean, @StringRes errorMessage: Int) {
        if (_binding == null) return // la ventana ya se cerró
        if (success) {
            goToHome()
        } else {
            Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_SHORT).show()
        }
    }

    /** La acción saca el Login de la pila: atrás desde el Home sale de la app (HU 2.0). */
    private fun goToHome() {
        val navController = findNavController()
        if (navController.currentDestination?.id == R.id.loginFragment) {
            navController.navigate(R.id.action_loginFragment_to_homeFragment)
        }
    }

    // ------------------------------------------------------------ Estado de carga

    private fun observeProgress() {
        authViewModel.progressState.observe(viewLifecycleOwner) { loading ->
            isLoading = loading
            binding.progressBar.isVisible = loading
            updateButtons()
        }
    }

    private fun hideKeyboard() {
        val window = requireActivity().window
        WindowCompat.getInsetsController(window, binding.root).hide(WindowInsetsCompat.Type.ime())
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
