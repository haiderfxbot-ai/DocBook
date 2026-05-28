package com.doctorbooking.app.ui.patient

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.doctorbooking.app.data.model.Appointment
import com.doctorbooking.app.data.model.Doctor
import com.doctorbooking.app.data.model.Patient
import com.doctorbooking.app.data.remote.FirebaseService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PatientUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val patient: Patient? = null,
    val doctors: List<Doctor> = emptyList(),
    val selectedDoctor: Doctor? = null,
    val appointments: List<Appointment> = emptyList(),
    val searchQuery: String = "",
    val isProfileSaved: Boolean = false
)

@HiltViewModel
class PatientViewModel @Inject constructor(
    private val firebaseService: FirebaseService
) : ViewModel() {

    private val _state = MutableStateFlow(PatientUiState())
    val state: StateFlow<PatientUiState> = _state

    init {
        loadDoctors()
        loadPatientProfile()
        loadAppointments()
    }

    fun loadDoctors() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            val result = firebaseService.getAllDoctors()
            result.fold(
                onSuccess = { doctors ->
                    _state.value = _state.value.copy(
                        doctors = doctors.filter { it.isAvailable },
                        isLoading = false
                    )
                },
                onFailure = {
                    _state.value = _state.value.copy(isLoading = false, error = it.message)
                }
            )
        }
    }

    fun searchDoctors(query: String) {
        _state.value = _state.value.copy(searchQuery = query)
        if (query.isBlank()) {
            loadDoctors()
            return
        }
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            val result = firebaseService.searchDoctorsBySpecialization(query)
            result.fold(
                onSuccess = { doctors ->
                    _state.value = _state.value.copy(
                        doctors = doctors.filter { it.isAvailable },
                        isLoading = false
                    )
                },
                onFailure = {
                    _state.value = _state.value.copy(isLoading = false, error = it.message)
                }
            )
        }
    }

    fun loadDoctorDetail(doctorId: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            val result = firebaseService.getDoctorById(doctorId)
            result.fold(
                onSuccess = { doctor ->
                    _state.value = _state.value.copy(selectedDoctor = doctor, isLoading = false)
                },
                onFailure = {
                    _state.value = _state.value.copy(isLoading = false, error = it.message)
                }
            )
        }
    }

    private fun loadPatientProfile() {
        viewModelScope.launch {
            val userId = firebaseService.getCurrentUserId() ?: return@launch
            val result = firebaseService.getPatientProfile(userId)
            result.fold(
                onSuccess = { patient ->
                    _state.value = _state.value.copy(patient = patient)
                },
                onFailure = { }
            )
        }
    }

    private fun loadAppointments() {
        viewModelScope.launch {
            val userId = firebaseService.getCurrentUserId() ?: return@launch
            val patientResult = firebaseService.getPatientProfile(userId)
            patientResult.fold(
                onSuccess = { patient ->
                    val result = firebaseService.getPatientAppointments(patient.id)
                    result.fold(
                        onSuccess = { appointments ->
                            _state.value = _state.value.copy(appointments = appointments)
                        },
                        onFailure = { }
                    )
                },
                onFailure = { }
            )
        }
    }

    fun saveProfile(
        name: String,
        phone: String,
        dateOfBirth: String,
        gender: String,
        address: String,
        bloodGroup: String
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            val currentPatient = _state.value.patient ?: return@launch
            val updatedPatient = currentPatient.copy(
                name = name,
                phone = phone,
                dateOfBirth = dateOfBirth,
                gender = gender,
                address = address,
                bloodGroup = bloodGroup
            )
            val result = firebaseService.updatePatientProfile(updatedPatient)
            result.fold(
                onSuccess = {
                    _state.value = _state.value.copy(
                        patient = updatedPatient,
                        isProfileSaved = true,
                        isLoading = false
                    )
                },
                onFailure = {
                    _state.value = _state.value.copy(error = it.message, isLoading = false)
                }
            )
        }
    }

    fun cancelAppointment(appointmentId: String) {
        viewModelScope.launch {
            firebaseService.updateAppointmentStatus(appointmentId, "cancelled")
            loadAppointments()
        }
    }
}
