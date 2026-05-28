package com.doctorbooking.app.data.model

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val role: String = "",
    val profileImage: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
