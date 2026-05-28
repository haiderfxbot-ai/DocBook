package com.doctorbooking.app.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Patient(
    val id: String = "",
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val profileImage: String = "",
    val dateOfBirth: String = "",
    val gender: String = "",
    val address: String = "",
    val bloodGroup: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
