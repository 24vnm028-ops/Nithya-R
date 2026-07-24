package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Donor
import com.example.ui.BloodViewModel
import com.example.ui.components.BloodGroupBadge
import com.example.ui.theme.CrimsonContainerLight
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.StatusGreen

@Composable
fun AdminPanelScreen(
    viewModel: BloodViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isAdminLoggedIn by viewModel.isAdminLoggedIn.collectAsState()
    val adminError by viewModel.adminError.collectAsState()

    val donors by viewModel.allDonors.collectAsState()
    val totalDonors by viewModel.totalDonorsCount.collectAsState()
    val availableDonors by viewModel.availableDonorsCount.collectAsState()

    var passcode by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    var donorToEdit by remember { mutableStateOf<Donor?>(null) }
    var donorToDelete by remember { mutableStateOf<Donor?>(null) }
    var adminSearchQuery by remember { mutableStateOf("") }

    val filteredDonors = donors.filter {
        adminSearchQuery.isEmpty() ||
                it.fullName.contains(adminSearchQuery, ignoreCase = true) ||
                it.city.contains(adminSearchQuery, ignoreCase = true) ||
                it.bloodGroup.contains(adminSearchQuery, ignoreCase = true) ||
                it.mobileNumber.contains(adminSearchQuery, ignoreCase = true)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("admin_panel_screen")
    ) {
        if (!isAdminLoggedIn) {
            // ADMIN LOGIN FORM
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(CrimsonContainerLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = "Admin Login",
                                tint = CrimsonPrimary,
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        Text(
                            text = "Admin Portal Login",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Enter passcode to manage donor database and records",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        OutlinedTextField(
                            value = passcode,
                            onValueChange = { passcode = it },
                            label = { Text("Passcode (Default: 1234)") },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Passcode") },
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = "Toggle password visibility"
                                    )
                                }
                            },
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CrimsonPrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_passcode_input")
                        )

                        if (adminError != null) {
                            Text(
                                text = adminError!!,
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Button(
                            onClick = {
                                if (viewModel.loginAdmin(passcode)) {
                                    Toast.makeText(context, "Admin Login Successful!", Toast.LENGTH_SHORT).show()
                                    passcode = ""
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("admin_login_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Login to Dashboard", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            // ADMIN DASHBOARD & DONOR MANAGEMENT
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Admin Management Dashboard",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Real-time statistics & donor controls",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                OutlinedButton(
                    onClick = { viewModel.logoutAdmin() },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("admin_logout_btn")
                ) {
                    Icon(imageVector = Icons.Default.Logout, contentDescription = "Logout", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Logout", fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Blood Group Statistics Card Grid
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Blood Group Statistics",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = CrimsonPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatBox(title = "Total Donors", value = "$totalDonors", modifier = Modifier.weight(1f))
                        StatBox(title = "Available Now", value = "$availableDonors", modifier = Modifier.weight(1f))
                        StatBox(
                            title = "Availability Rate",
                            value = if (totalDonors > 0) "${(availableDonors * 100) / totalDonors}%" else "0%",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Distribution by Blood Group",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    val groupDistribution = listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-").associateWith { group ->
                        donors.count { it.bloodGroup == group }
                    }

                    groupDistribution.entries.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEach { (group, count) ->
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = group,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        modifier = Modifier.width(32.dp)
                                    )
                                    val progress = if (totalDonors > 0) count.toFloat() / totalDonors else 0f
                                    LinearProgressIndicator(
                                        progress = { progress },
                                        color = CrimsonPrimary,
                                        trackColor = CrimsonContainerLight,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(8.dp)
                                            .clip(CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = "$count", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Search Bar for Donors
            OutlinedTextField(
                value = adminSearchQuery,
                onValueChange = { adminSearchQuery = it },
                label = { Text("Search Donors by Name, City, Phone or Blood Group") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CrimsonPrimary),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_donor_search_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Manage Registered Donors (${filteredDonors.size})",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Donor Management List
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredDonors, key = { it.id }) { donor ->
                    AdminDonorRow(
                        donor = donor,
                        onToggleAvailability = { viewModel.toggleDonorAvailability(donor) },
                        onEdit = { donorToEdit = donor },
                        onDelete = { donorToDelete = donor }
                    )
                }
            }
        }
    }

    // Edit Donor Dialog
    if (donorToEdit != null) {
        EditDonorDialog(
            donor = donorToEdit!!,
            onDismiss = { donorToEdit = null },
            onSave = { updatedDonor ->
                viewModel.updateDonor(updatedDonor)
                donorToEdit = null
                Toast.makeText(context, "Donor Details Updated Successfully!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // Delete Donor Confirmation Dialog
    if (donorToDelete != null) {
        AlertDialog(
            onDismissRequest = { donorToDelete = null },
            title = { Text("Confirm Delete Donor") },
            text = { Text("Are you sure you want to delete ${donorToDelete!!.fullName} (${donorToDelete!!.bloodGroup}) from the registry?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteDonor(donorToDelete!!)
                        donorToDelete = null
                        Toast.makeText(context, "Donor record deleted.", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { donorToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun StatBox(title: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = title, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = CrimsonPrimary)
        }
    }
}

@Composable
private fun AdminDonorRow(
    donor: Donor,
    onToggleAvailability: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_donor_row_${donor.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BloodGroupBadge(bloodGroup = donor.bloodGroup, size = 42.dp)
            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(text = donor.fullName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(
                    text = "${donor.city}, ${donor.state} • ${donor.mobileNumber}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Status: ${if (donor.isAvailable) "Available" else "Busy"}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (donor.isAvailable) StatusGreen else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Quick Toggle Availability Switch
            Switch(
                checked = donor.isAvailable,
                onCheckedChange = { onToggleAvailability() },
                colors = SwitchDefaults.colors(checkedThumbColor = CrimsonPrimary),
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_donor_${donor.id}")) {
                Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit", tint = CrimsonPrimary, modifier = Modifier.size(20.dp))
            }

            IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_donor_${donor.id}")) {
                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun EditDonorDialog(
    donor: Donor,
    onDismiss: () -> Unit,
    onSave: (Donor) -> Unit
) {
    var name by remember { mutableStateOf(donor.fullName) }
    var mobile by remember { mutableStateOf(donor.mobileNumber) }
    var city by remember { mutableStateOf(donor.city) }
    var lastDonation by remember { mutableStateOf(donor.lastDonationDate) }
    var health by remember { mutableStateOf(donor.healthStatus) }
    var available by remember { mutableStateOf(donor.isAvailable) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Donor Details") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, singleLine = true)
                OutlinedTextField(value = mobile, onValueChange = { mobile = it }, label = { Text("Mobile") }, singleLine = true)
                OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City") }, singleLine = true)
                OutlinedTextField(value = lastDonation, onValueChange = { lastDonation = it }, label = { Text("Last Donation Date") }, singleLine = true)
                OutlinedTextField(value = health, onValueChange = { health = it }, label = { Text("Health Status") }, singleLine = true)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Availability Status", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Switch(checked = available, onCheckedChange = { available = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        donor.copy(
                            fullName = name.trim(),
                            mobileNumber = mobile.trim(),
                            city = city.trim(),
                            lastDonationDate = lastDonation.trim(),
                            healthStatus = health.trim(),
                            isAvailable = available
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
            ) {
                Text("Save Changes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
