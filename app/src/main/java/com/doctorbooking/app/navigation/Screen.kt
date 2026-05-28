package com.doctorbooking.app.navigation

import kotlinx.serialization.Serializable

sealed interface Screen {
    @Serializable
    data object Splash : Screen

    @Serializable
    data object RoleSelection : Screen

    @Serializable
    data class Login(val role: String) : Screen

    @Serializable
    data class Register(val role: String) : Screen

    @Serializable
    data object DoctorDashboard : Screen

    @Serializable
    data object DoctorProfile : Screen

    @Serializable
    data object DoctorAppointments : Screen

    @Serializable
    data object PatientHome : Screen

    @Serializable
    data object PatientProfile : Screen

    @Serializable
    data object PatientAppointments : Screen

    @Serializable
    data class DoctorDetail(val doctorId: String) : Screen

    @Serializable
    data class Booking(val doctorId: String) : Screen
}
