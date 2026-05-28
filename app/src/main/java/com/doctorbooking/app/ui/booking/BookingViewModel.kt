package com.doctorbooking.app.ui.booking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.doctorbooking.app.data.model.Appointment
import com.doctorbooking.app.data.remote.FirebaseService
import com.doctorbooking.app.util.Constants
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BookingUiState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null,
    val doctorName: String = "",
    val specialization: String = "",
    val hospitalName: String = "",
    val hospitalAddress: String = "",
    val consultationFee: Int = 0,
    val patientId: String = "",
    val patientName: String = "",
    val patientPhone: String = ""
)

@HiltViewModel
class BookingViewModel @Inject constructor(
    private val firebaseService: FirebaseService
) : ViewModel() {

    private val _state = MutableStateFlow(BookingUiState())
    val state: StateFlow<BookingUiState> = _state

    fun loadData(doctorId: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            val doctorResult = firebaseService.getDoctorById(doctorId)
            doctorResult.fold(
                onSuccess = { doctor ->
                    val userId = firebaseService.getCurrentUserId() ?: ""
                    val patientResult = firebaseService.getPatientProfile(userId)
                    patientResult.fold(
                        onSuccess = { patient ->
                            _state.value = _state.value.copy(
                                doctorName = doctor.name,
                                specialization = doctor.specialization,
                                hospitalName = doctor.hospitalName,
                                hospitalAddress = doctor.hospitalAddress,
                                consultationFee = doctor.consultationFee,
                                patientId = patient.id,
                                patientName = patient.name,
                                patientPhone = patient.phone,
                                isLoading = false
                            )
                        },
                        onFailure = {
                            _state.value = _state.value.copy(
                                isLoading = false, error = "Patient profile not found"
                            )
                        }
                    )
                },
                onFailure = {
                    _state.value = _state.value.copy(isLoading = false, error = it.message)
                }
            )
        }
    }

    fun bookAppointment(
        doctorId: String,
        date: String,
        timeSlot: String,
        symptoms: String
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            val userId = firebaseService.getCurrentUserId() ?: ""
            val appointment = Appointment(
                doctorId = doctorId,
                patientId = _state.value.patientId,
                doctorName = _state.value.doctorName,
                patientName = _state.value.patientName,
                patientPhone = _state.value.patientPhone,
                specialization = _state.value.specialization,
                hospitalName = _state.value.hospitalName,
                hospitalAddress = _state.value.hospitalAddress,
                date = date,
                timeSlot = timeSlot,
                symptoms = symptoms,
                fee = _state.value.consultationFee,
                status = Constants.APPOINTMENT_PENDING
            )
            val result = firebaseService.bookAppointment(appointment)
            result.fold(
                onSuccess = {
                    _state.value = _state.value.copy(isLoading = false, isSuccess = true)
                },
                onFailure = {
                    _state.value = _state.value.copy(isLoading = false, error = it.message)
                }
            )
        }
    }
}
