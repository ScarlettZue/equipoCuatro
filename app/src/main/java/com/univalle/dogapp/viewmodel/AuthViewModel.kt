package com.univalle.dogapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.univalle.dogapp.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _progressState = MutableLiveData(false)
    val progressState: LiveData<Boolean> = _progressState

    fun login(email: String, password: String, onFinished: (Boolean) -> Unit) {
        runAuthOperation(onFinished) {
            authRepository.login(email, password)
        }
    }

    fun register(email: String, password: String, onFinished: (Boolean) -> Unit) {
        runAuthOperation(onFinished) {
            authRepository.register(email, password)
        }
    }

    private fun runAuthOperation(
        onFinished: (Boolean) -> Unit,
        operation: suspend () -> Unit
    ) {
        viewModelScope.launch {
            _progressState.value = true
            val success = try {
                operation()
                true
            } catch (e: Exception) {
                false
            }
            _progressState.value = false
            onFinished(success)
        }
    }
}
