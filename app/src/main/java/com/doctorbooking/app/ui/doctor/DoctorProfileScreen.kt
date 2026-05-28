package com.doctorbooking.app.ui.doctor

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.doctorbooking.app.ui.common.AppButton
import com.doctorbooking.app.ui.common.AppTextField
import com.doctorbooking.app.ui.common.LoadingScreen
import com.doctorbooking.app.ui.common.SectionHeader
import com.doctorbooking.app.ui.theme.Primary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorProfileScreen(
    viewModel: DoctorViewModel,
    onNavigateBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val doctor = state.doctor

    var specialization by remember { mutableStateOf("") }
    var experience by remember { mutableIntStateOf(0) }
    var qualification by remember { mutableStateOf("") }
    var hospitalName by remember { mutableStateOf("") }
    var hospitalAddress by remember { mutableStateOf("") }
    var consultationFee by remember { mutableIntStateOf(0) }
    var availableTimeStart by remember { mutableStateOf("") }
    var availableTimeEnd by remember { mutableStateOf("") }
    var about by remember { mutableStateOf("") }

    LaunchedEffect(doctor) {
        doctor?.let {
            specialization = it.specialization
            experience = it.experience
            qualification = it.qualification
            hospitalName = it.hospitalName
            hospitalAddress = it.hospitalAddress
            consultationFee = it.consultationFee
            availableTimeStart = it.availableTimeStart
            availableTimeEnd = it.availableTimeEnd
            about = it.about
        }
    }

    LaunchedEffect(state.isProfileSaved) {
        if (state.isProfileSaved) onNavigateBack()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Profile", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Primary,
                    titleContentColor = Color.White
                )
            )
        }
    ) { padding ->
        if (state.isLoading && doctor == null) {
            LoadingScreen()
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                SectionHeader("Professional Information")
                AppTextField(
                    value = specialization,
                    onValueChange = { specialization = it },
                    label = "Specialization",
                    leadingIcon = { Icon(Icons.Default.MedicalServices, contentDescription = null) }
                )
                Spacer(modifier = Modifier.height(12.dp))
                AppTextField(
                    value = if (experience == 0) "" else experience.toString(),
                    onValueChange = { experience = it.toIntOrNull() ?: 0 },
                    label = "Years of Experience",
                    keyboardType = KeyboardType.Number,
                    leadingIcon = { Icon(Icons.Default.Timer, contentDescription = null) }
                )
                Spacer(modifier = Modifier.height(12.dp))
                AppTextField(
                    value = qualification,
                    onValueChange = { qualification = it },
                    label = "Qualification",
                    leadingIcon = { Icon(Icons.Default.School, contentDescription = null) }
                )
                Spacer(modifier = Modifier.height(20.dp))
                SectionHeader("Clinic/Hospital Information")
                AppTextField(
                    value = hospitalName,
                    onValueChange = { hospitalName = it },
                    label = "Hospital/Clinic Name",
                    leadingIcon = { Icon(Icons.Default.Business, contentDescription = null) }
                )
                Spacer(modifier = Modifier.height(12.dp))
                AppTextField(
                    value = hospitalAddress,
                    onValueChange = { hospitalAddress = it },
                    label = "Address",
                    leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null) }
                )
                Spacer(modifier = Modifier.height(12.dp))
                AppTextField(
                    value = if (consultationFee == 0) "" else consultationFee.toString(),
                    onValueChange = { consultationFee = it.toIntOrNull() ?: 0 },
                    label = "Consultation Fee (Rs)",
                    keyboardType = KeyboardType.Number,
                    leadingIcon = { Icon(Icons.Default.MonetizationOn, contentDescription = null) }
                )
                Spacer(modifier = Modifier.height(20.dp))
                SectionHeader("Availability")
                AppTextField(
                    value = availableTimeStart,
                    onValueChange = { availableTimeStart = it },
                    label = "Start Time (e.g., 09:00 AM)",
                    leadingIcon = { Icon(Icons.Default.Timer, contentDescription = null) }
                )
                Spacer(modifier = Modifier.height(12.dp))
                AppTextField(
                    value = availableTimeEnd,
                    onValueChange = { availableTimeEnd = it },
                    label = "End Time (e.g., 05:00 PM)",
                    leadingIcon = { Icon(Icons.Default.Timer, contentDescription = null) }
                )
                Spacer(modifier = Modifier.height(20.dp))
                SectionHeader("About")
                AppTextField(
                    value = about,
                    onValueChange = { about = it },
                    label = "About yourself"
                )
                state.error?.let { error ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
                AppButton(
                    text = "Save Profile",
                    onClick = {
                        viewModel.saveProfile(
                            specialization, experience, qualification,
                            hospitalName, hospitalAddress, consultationFee,
                            emptyList(), availableTimeStart, availableTimeEnd, about
                        )
                    },
                    isLoading = state.isLoading
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
