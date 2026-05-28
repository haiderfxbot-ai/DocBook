package com.doctorbooking.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.doctorbooking.app.data.model.Doctor
import com.doctorbooking.app.data.model.Patient
import com.doctorbooking.app.data.remote.FirebaseService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val isLoggedIn: Boolean = false,
    val role: String = ""
)

data class RegisterUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val isRegistered: Boolean = false,
    val role: String = ""
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val firebaseService: FirebaseService
) : ViewModel() {

    private val _loginState = MutableStateFlow(AuthUiState())
    val loginState: StateFlow<AuthUiState> = _loginState

    private val _registerState = MutableStateFlow(RegisterUiState())
    val registerState: StateFlow<RegisterUiState> = _registerState

    fun login(email: String, password: String, role: String) {
        viewModelScope.launch {
            _loginState.value = AuthUiState(isLoading = true)
            val result = firebaseService.loginUser(email, password)
            result.fold(
                onSuccess = {
                    _loginState.value = AuthUiState(isLoggedIn = true, role = role)
                },
                onFailure = {
                    _loginState.value = AuthUiState(error = it.message ?: "Login failed")
                }
            )
        }
    }

    fun register(
        name: String,
        email: String,
        password: String,
        phone: String,
        role: String
    ) {
        viewModelScope.launch {
            _registerState.value = RegisterUiState(isLoading = true)
            val result = firebaseService.registerUser(email, password, name, role)
            result.fold(
                onSuccess = { userId ->
                    if (role == "doctor") {
                        val doctor = Doctor(
                            userId = userId,
                            name = name,
                            email = email,
                            phone = phone
                        )
                        firebaseService.createDoctorProfile(doctor)
                    } else {
                        val patient = Patient(
                            userId = userId,
                            name = name,
                            email = email,
                            phone = phone
                        )
                        firebaseService.createPatientProfile(patient)
                    }
                    _registerState.value = RegisterUiState(isRegistered = true, role = role)
                },
                onFailure = {
                    _registerState.value = RegisterUiState(error = it.message ?: "Registration failed")
                }
            )
        }
    }

    fun clearError() {
        _loginState.value = _loginState.value.copy(error = null)
        _registerState.value = _registerState.value.copy(error = null)
    }
}
