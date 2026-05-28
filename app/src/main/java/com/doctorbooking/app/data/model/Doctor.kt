package com.doctorbooking.app.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Doctor(
    val id: String = "",
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val profileImage: String = "",
    val specialization: String = "",
    val experience: Int = 0,
    val qualification: String = "",
    val hospitalName: String = "",
    val hospitalAddress: String = "",
    val consultationFee: Int = 0,
    val availableDays: List<Int> = emptyList(),
    val availableTimeStart: String = "",
    val availableTimeEnd: String = "",
    val about: String = "",
    val rating: Float = 0f,
    val totalRatings: Int = 0,
    val isAvailable: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
