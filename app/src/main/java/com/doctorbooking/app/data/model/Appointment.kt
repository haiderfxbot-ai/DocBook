package com.doctorbooking.app.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Appointment(
    val id: String = "",
    val doctorId: String = "",
    val patientId: String = "",
    val doctorName: String = "",
    val patientName: String = "",
    val patientPhone: String = "",
    val specialization: String = "",
    val hospitalName: String = "",
    val hospitalAddress: String = "",
    val date: String = "",
    val timeSlot: String = "",
    val status: String = "pending",
    val symptoms: String = "",
    val fee: Int = 0,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
