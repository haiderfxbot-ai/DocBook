package com.doctorbooking.app.ui.patient

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Wc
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
fun PatientProfileScreen(
    viewModel: PatientViewModel,
    onNavigateBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val patient = state.patient

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var dateOfBirth by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var bloodGroup by remember { mutableStateOf("") }

    LaunchedEffect(patient) {
        patient?.let {
            name = it.name
            phone = it.phone
            dateOfBirth = it.dateOfBirth
            gender = it.gender
            address = it.address
            bloodGroup = it.bloodGroup
        }
    }

    LaunchedEffect(state.isProfileSaved) {
        if (state.isProfileSaved) onNavigateBack()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Profile", fontWeight = FontWeight.Bold) },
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
        if (state.isLoading && patient == null) {
            LoadingScreen()
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                SectionHeader("Personal Information")
                AppTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = "Full Name",
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) }
                )
                Spacer(modifier = Modifier.height(12.dp))
                AppTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = "Phone Number",
                    keyboardType = KeyboardType.Phone,
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) }
                )
                Spacer(modifier = Modifier.height(12.dp))
                AppTextField(
                    value = dateOfBirth,
                    onValueChange = { dateOfBirth = it },
                    label = "Date of Birth (DD/MM/YYYY)",
                    leadingIcon = { Icon(Icons.Default.Cake, contentDescription = null) }
                )
                Spacer(modifier = Modifier.height(12.dp))
                AppTextField(
                    value = gender,
                    onValueChange = { gender = it },
                    label = "Gender",
                    leadingIcon = { Icon(Icons.Default.Wc, contentDescription = null) }
                )
                Spacer(modifier = Modifier.height(12.dp))
                AppTextField(
                    value = bloodGroup,
                    onValueChange = { bloodGroup = it },
                    label = "Blood Group",
                    leadingIcon = { Icon(Icons.Default.Bloodtype, contentDescription = null) }
                )
                Spacer(modifier = Modifier.height(12.dp))
                AppTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = "Address",
                    leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null) }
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
                        viewModel.saveProfile(name, phone, dateOfBirth, gender, address, bloodGroup)
                    },
                    isLoading = state.isLoading
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
