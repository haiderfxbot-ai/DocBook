package com.doctorbooking.app.data.remote

import com.doctorbooking.app.data.model.Appointment
import com.doctorbooking.app.data.model.Doctor
import com.doctorbooking.app.data.model.Patient
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseService @Inject constructor() {
    private val auth = FirebaseAuth.getInstance()
    private val db: DatabaseReference = FirebaseDatabase.getInstance().reference

    suspend fun registerUser(email: String, password: String, name: String, role: String): Result<String> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val userId = result.user?.uid ?: throw Exception("Registration failed")
            val profileUpdate = UserProfileChangeRequest.Builder()
                .setDisplayName(name)
                .build()
            result.user?.updateProfile(profileUpdate)?.await()

            val userMap = mapOf(
                "name" to name,
                "email" to email,
                "role" to role,
                "createdAt" to System.currentTimeMillis()
            )
            db.child("users").child(userId).setValue(userMap).await()
            Result.success(userId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loginUser(email: String, password: String): Result<String> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val userId = result.user?.uid ?: throw Exception("Login failed")
            Result.success(userId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getCurrentUserId(): String? = auth.currentUser?.uid

    fun isLoggedIn(): Boolean = auth.currentUser != null

    suspend fun logout() {
        auth.signOut()
    }

    suspend fun getUserRole(userId: String): Result<String> {
        return try {
            val snapshot = db.child("users").child(userId).child("role").get().await()
            val role = snapshot.value as? String ?: throw Exception("Role not found")
            Result.success(role)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun doctorIdByUserId(userId: String): String? {
        val snapshot = db.child("doctors")
            .orderByChild("userId")
            .equalTo(userId)
            .get().await()
        return snapshot.children.firstOrNull()?.key
    }

    private suspend fun patientIdByUserId(userId: String): String? {
        val snapshot = db.child("patients")
            .orderByChild("userId")
            .equalTo(userId)
            .get().await()
        return snapshot.children.firstOrNull()?.key
    }

    suspend fun createDoctorProfile(doctor: Doctor): Result<Unit> {
        return try {
            val docId = doctor.id.ifEmpty { UUID.randomUUID().toString() }
            db.child("doctors").child(docId).setValue(doctor.copy(id = docId)).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getDoctorProfile(userId: String): Result<Doctor> {
        return try {
            val docKey = doctorIdByUserId(userId) ?: throw Exception("Doctor profile not found")
            val snapshot = db.child("doctors").child(docKey).get().await()
            val doctor = snapshot.getValue(Doctor::class.java) ?: throw Exception("Doctor profile not found")
            Result.success(doctor)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getDoctorById(doctorId: String): Result<Doctor> {
        return try {
            val snapshot = db.child("doctors").child(doctorId).get().await()
            val doctor = snapshot.getValue(Doctor::class.java) ?: throw Exception("Doctor not found")
            Result.success(doctor)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateDoctorProfile(doctor: Doctor): Result<Unit> {
        return try {
            db.child("doctors").child(doctor.id).setValue(doctor).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAllDoctors(): Result<List<Doctor>> {
        return try {
            val snapshot = db.child("doctors").get().await()
            val doctors = snapshot.children.mapNotNull { it.getValue(Doctor::class.java) }
            Result.success(doctors)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun searchDoctorsBySpecialization(query: String): Result<List<Doctor>> {
        return try {
            val snapshot = db.child("doctors")
                .orderByChild("specialization")
                .startAt(query)
                .endAt("$query\uf8ff")
                .get().await()
            val doctors = snapshot.children.mapNotNull { it.getValue(Doctor::class.java) }
            Result.success(doctors)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createPatientProfile(patient: Patient): Result<Unit> {
        return try {
            val docId = patient.id.ifEmpty { UUID.randomUUID().toString() }
            db.child("patients").child(docId).setValue(patient.copy(id = docId)).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getPatientProfile(userId: String): Result<Patient> {
        return try {
            val patientKey = patientIdByUserId(userId) ?: throw Exception("Patient profile not found")
            val snapshot = db.child("patients").child(patientKey).get().await()
            val patient = snapshot.getValue(Patient::class.java) ?: throw Exception("Patient profile not found")
            Result.success(patient)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updatePatientProfile(patient: Patient): Result<Unit> {
        return try {
            db.child("patients").child(patient.id).setValue(patient).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun bookAppointment(appointment: Appointment): Result<String> {
        return try {
            val docId = UUID.randomUUID().toString()
            db.child("appointments").child(docId).setValue(appointment.copy(id = docId)).await()
            Result.success(docId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getDoctorAppointments(doctorId: String): Result<List<Appointment>> {
        return try {
            val snapshot = db.child("appointments")
                .orderByChild("doctorId")
                .equalTo(doctorId)
                .get().await()
            val appointments = snapshot.children.mapNotNull { it.getValue(Appointment::class.java) }
            Result.success(appointments)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getPatientAppointments(patientId: String): Result<List<Appointment>> {
        return try {
            val snapshot = db.child("appointments")
                .orderByChild("patientId")
                .equalTo(patientId)
                .get().await()
            val appointments = snapshot.children.mapNotNull { it.getValue(Appointment::class.java) }
            Result.success(appointments)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateAppointmentStatus(appointmentId: String, status: String): Result<Unit> {
        return try {
            val updates = mapOf<String, Any>(
                "status" to status,
                "updatedAt" to System.currentTimeMillis()
            )
            db.child("appointments").child(appointmentId).updateChildren(updates).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
