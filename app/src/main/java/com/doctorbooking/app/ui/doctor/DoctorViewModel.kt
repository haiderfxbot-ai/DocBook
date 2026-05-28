package com.doctorbooking.app.ui.doctor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.doctorbooking.app.data.model.Appointment
import com.doctorbooking.app.data.model.Doctor
import com.doctorbooking.app.data.remote.FirebaseService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DoctorUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val doctor: Doctor? = null,
    val appointments: List<Appointment> = emptyList(),
    val stats: DoctorStats = DoctorStats(),
    val isProfileSaved: Boolean = false
)

data class DoctorStats(
    val totalAppointments: Int = 0,
    val confirmedAppointments: Int = 0,
    val pendingAppointments: Int = 0,
    val completedAppointments: Int = 0
)

@HiltViewModel
class DoctorViewModel @Inject constructor(
    private val firebaseService: FirebaseService
) : ViewModel() {

    private val _state = MutableStateFlow(DoctorUiState())
    val state: StateFlow<DoctorUiState> = _state

    init {
        loadProfile()
    }

    fun loadProfile() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            val userId = firebaseService.getCurrentUserId() ?: ""
            val result = firebaseService.getDoctorProfile(userId)
            result.fold(
                onSuccess = { doctor ->
                    _state.value = _state.value.copy(doctor = doctor, isLoading = false)
                    loadAppointments(doctor.id)
                },
                onFailure = {
                    _state.value = _state.value.copy(isLoading = false, error = it.message)
                }
            )
        }
    }

    private fun loadAppointments(doctorId: String) {
        viewModelScope.launch {
            val result = firebaseService.getDoctorAppointments(doctorId)
            result.fold(
                onSuccess = { appointments ->
                    _state.value = _state.value.copy(appointments = appointments)
                    calculateStats(appointments)
                },
                onFailure = {
                    _state.value = _state.value.copy(error = it.message)
                }
            )
        }
    }

    private fun calculateStats(appointments: List<Appointment>) {
        val stats = DoctorStats(
            totalAppointments = appointments.size,
            confirmedAppointments = appointments.count { it.status == "confirmed" },
            pendingAppointments = appointments.count { it.status == "pending" },
            completedAppointments = appointments.count { it.status == "completed" }
        )
        _state.value = _state.value.copy(stats = stats)
    }

    fun saveProfile(
        specialization: String,
        experience: Int,
        qualification: String,
        hospitalName: String,
        hospitalAddress: String,
        consultationFee: Int,
        availableDays: List<Int>,
        availableTimeStart: String,
        availableTimeEnd: String,
        about: String
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            val currentDoctor = _state.value.doctor ?: return@launch
            val updatedDoctor = currentDoctor.copy(
                specialization = specialization,
                experience = experience,
                qualification = qualification,
                hospitalName = hospitalName,
                hospitalAddress = hospitalAddress,
                consultationFee = consultationFee,
                availableDays = availableDays,
                availableTimeStart = availableTimeStart,
                availableTimeEnd = availableTimeEnd,
                about = about
            )
            val result = firebaseService.updateDoctorProfile(updatedDoctor)
            result.fold(
                onSuccess = {
                    _state.value = _state.value.copy(
                        doctor = updatedDoctor,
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

    fun updateAppointmentStatus(appointmentId: String, status: String) {
        viewModelScope.launch {
            firebaseService.updateAppointmentStatus(appointmentId, status)
            loadProfile()
        }
    }
}
