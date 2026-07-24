package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Donor
import com.example.ui.BloodViewModel
import com.example.ui.theme.CrimsonPrimary

val GENDERS = listOf("Male", "Female", "Other")
val HEALTH_STATUSES = listOf("Fit & Healthy", "Excellent", "Good", "Under Medication", "Regular Donor")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterDonorScreen(
    viewModel: BloodViewModel,
    onSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    var fullName by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("25") }
    var selectedGender by remember { mutableStateOf("Male") }
    var selectedBloodGroup by remember { mutableStateOf("O+") }
    var mobileNumber by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("") }
    var selectedState by remember { mutableStateOf("Karnataka") }
    var pincode by remember { mutableStateOf("") }
    var lastDonationDate by remember { mutableStateOf("2025-10-15") }
    var selectedHealthStatus by remember { mutableStateOf("Fit & Healthy") }
    var isAvailable by remember { mutableStateOf(true) }

    var bgDropdownExpanded by remember { mutableStateOf(false) }
    var stateDropdownExpanded by remember { mutableStateOf(false) }
    var healthDropdownExpanded by remember { mutableStateOf(false) }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("register_donor_screen")
    ) {
        Text(
            text = "Register as a Blood Donor",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Fill in your details to join LifeLink's emergency donor registry",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Form Card Container
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Personal Information Header
                Text(
                    text = "Personal Information",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = CrimsonPrimary
                )

                // Full Name
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Full Name *") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Name") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CrimsonPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_full_name")
                )

                // Age & Gender Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = age,
                        onValueChange = { age = it.take(2) },
                        label = { Text("Age *") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CrimsonPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_age")
                    )

                    // Gender Selection
                    ExposedDropdownMenuBox(
                        expanded = bgDropdownExpanded,
                        onExpandedChange = { bgDropdownExpanded = it },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = selectedBloodGroup,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Blood Group *") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = bgDropdownExpanded) },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CrimsonPrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .menuAnchor()
                                .testTag("picker_blood_group")
                        )

                        ExposedDropdownMenu(
                            expanded = bgDropdownExpanded,
                            onDismissRequest = { bgDropdownExpanded = false }
                        ) {
                            listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-").forEach { bg ->
                                DropdownMenuItem(
                                    text = { Text(bg, fontWeight = FontWeight.Bold) },
                                    onClick = {
                                        selectedBloodGroup = bg
                                        bgDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Gender Segmented Buttons
                Text(text = "Gender", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    GENDERS.forEachIndexed { index, gender ->
                        SegmentedButton(
                            selected = selectedGender == gender,
                            onClick = { selectedGender = gender },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = GENDERS.size)
                        ) {
                            Text(gender, fontSize = 12.sp)
                        }
                    }
                }

                // Contact Details Header
                Text(
                    text = "Contact Information",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = CrimsonPrimary,
                    modifier = Modifier.padding(top = 8.dp)
                )

                // Mobile Number
                OutlinedTextField(
                    value = mobileNumber,
                    onValueChange = { mobileNumber = it },
                    label = { Text("Mobile Number (WhatsApp) *") },
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = "Phone") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CrimsonPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_mobile_number")
                )

                // Email
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CrimsonPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_email")
                )

                // Location Header
                Text(
                    text = "Address & Location",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = CrimsonPrimary,
                    modifier = Modifier.padding(top = 8.dp)
                )

                // Address
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Street Address / Area *") },
                    leadingIcon = { Icon(Icons.Default.Home, contentDescription = "Address") },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CrimsonPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_address")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = city,
                        onValueChange = { city = it },
                        label = { Text("City *") },
                        leadingIcon = { Icon(Icons.Default.LocationCity, contentDescription = "City") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CrimsonPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_city")
                    )

                    OutlinedTextField(
                        value = district,
                        onValueChange = { district = it },
                        label = { Text("District *") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CrimsonPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_district")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // State Selection Dropdown
                    ExposedDropdownMenuBox(
                        expanded = stateDropdownExpanded,
                        onExpandedChange = { stateDropdownExpanded = it },
                        modifier = Modifier.weight(1.2f)
                    ) {
                        OutlinedTextField(
                            value = selectedState,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("State *") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = stateDropdownExpanded) },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CrimsonPrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.menuAnchor()
                        )

                        ExposedDropdownMenu(
                            expanded = stateDropdownExpanded,
                            onDismissRequest = { stateDropdownExpanded = false }
                        ) {
                            listOf("Karnataka", "Maharashtra", "Delhi", "Kerala", "Gujarat", "Telangana", "Tamil Nadu", "West Bengal").forEach { st ->
                                DropdownMenuItem(
                                    text = { Text(st) },
                                    onClick = {
                                        selectedState = st
                                        stateDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = pincode,
                        onValueChange = { pincode = it.take(6) },
                        label = { Text("Pincode *") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CrimsonPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_pincode")
                    )
                }

                // Medical Status Header
                Text(
                    text = "Medical & Availability",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = CrimsonPrimary,
                    modifier = Modifier.padding(top = 8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = lastDonationDate,
                        onValueChange = { lastDonationDate = it },
                        label = { Text("Last Donation Date") },
                        leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = "Date") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CrimsonPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_last_donation_date")
                    )

                    // Health Status Dropdown
                    ExposedDropdownMenuBox(
                        expanded = healthDropdownExpanded,
                        onExpandedChange = { healthDropdownExpanded = it },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = selectedHealthStatus,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Health Status") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = healthDropdownExpanded) },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CrimsonPrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.menuAnchor()
                        )

                        ExposedDropdownMenu(
                            expanded = healthDropdownExpanded,
                            onDismissRequest = { healthDropdownExpanded = false }
                        ) {
                            HEALTH_STATUSES.forEach { status ->
                                DropdownMenuItem(
                                    text = { Text(status) },
                                    onClick = {
                                        selectedHealthStatus = status
                                        healthDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Availability Switch Toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Available for Emergency Calls",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "Toggle off if currently unable to donate",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Switch(
                        checked = isAvailable,
                        onCheckedChange = { isAvailable = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = CrimsonPrimary),
                        modifier = Modifier.testTag("toggle_availability_switch")
                    )
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Submit Registration Button
                Button(
                    onClick = {
                        val ageInt = age.toIntOrNull() ?: 0
                        if (fullName.isBlank()) {
                            errorMessage = "Please enter your Full Name."
                        } else if (ageInt < 18 || ageInt > 65) {
                            errorMessage = "Eligible age for donor registration is between 18 and 65."
                        } else if (mobileNumber.length < 8) {
                            errorMessage = "Please enter a valid Mobile Number."
                        } else if (city.isBlank() || address.isBlank()) {
                            errorMessage = "Please complete your City and Address."
                        } else {
                            errorMessage = null
                            val newDonor = Donor(
                                fullName = fullName.trim(),
                                age = ageInt,
                                gender = selectedGender,
                                bloodGroup = selectedBloodGroup,
                                mobileNumber = mobileNumber.trim(),
                                email = email.trim(),
                                address = address.trim(),
                                city = city.trim(),
                                district = district.ifBlank { city }.trim(),
                                state = selectedState,
                                pincode = pincode.trim(),
                                lastDonationDate = lastDonationDate.trim(),
                                healthStatus = selectedHealthStatus,
                                isAvailable = isAvailable
                            )

                            viewModel.registerDonor(newDonor) { success ->
                                if (success) {
                                    Toast.makeText(context, "Registration Successful! Thank you for joining LifeLink.", Toast.LENGTH_LONG).show()
                                    onSuccess()
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("submit_donor_registration_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Submit")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Submit Donor Registration", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }
    }
}
