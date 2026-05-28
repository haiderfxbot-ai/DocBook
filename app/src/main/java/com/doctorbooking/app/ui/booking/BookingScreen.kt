package com.doctorbooking.app.ui.booking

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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Sick
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import com.doctorbooking.app.ui.common.InfoRow
import com.doctorbooking.app.ui.common.LoadingScreen
import com.doctorbooking.app.ui.theme.Primary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(
    viewModel: BookingViewModel,
    doctorId: String,
    onNavigateBack: () -> Unit,
    onBookingSuccess: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    var selectedDate by remember { mutableStateOf("") }
    var selectedTime by remember { mutableStateOf("") }
    var symptoms by remember { mutableStateOf("") }

    LaunchedEffect(doctorId) {
        viewModel.loadData(doctorId)
    }

    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) onBookingSuccess()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Book Appointment", fontWeight = FontWeight.Bold) },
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

        if (state.isLoading && state.doctorName.isBlank()) {
            LoadingScreen()
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Dr. ${state.doctorName}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        InfoRow(label = "Specialization", value = state.specialization)
                        InfoRow(label = "Hospital", value = state.hospitalName)
                        InfoRow(label = "Fee", value = "Rs. ${state.consultationFee}")
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Appointment Details",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                AppTextField(
                    value = selectedDate,
                    onValueChange = { selectedDate = it },
                    label = "Date (DD/MM/YYYY)",
                    keyboardType = KeyboardType.Number,
                    leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null) }
                )
                Spacer(modifier = Modifier.height(12.dp))
                AppTextField(
                    value = selectedTime,
                    onValueChange = { selectedTime = it },
                    label = "Time Slot (e.g., 10:00 AM - 10:30 AM)",
                    leadingIcon = { Icon(Icons.Default.Schedule, contentDescription = null) }
                )
                Spacer(modifier = Modifier.height(12.dp))
                AppTextField(
                    value = symptoms,
                    onValueChange = { symptoms = it },
                    label = "Symptoms (optional)",
                    leadingIcon = { Icon(Icons.Default.Sick, contentDescription = null) }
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
                    text = "Book Appointment - Rs. ${state.consultationFee}",
                    onClick = {
                        viewModel.bookAppointment(
                            doctorId, selectedDate, selectedTime, symptoms
                        )
                    },
                    isLoading = state.isLoading,
                    enabled = selectedDate.isNotBlank() && selectedTime.isNotBlank()
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
