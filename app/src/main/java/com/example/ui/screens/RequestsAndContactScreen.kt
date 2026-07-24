package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BloodRequest
import com.example.ui.BloodViewModel
import com.example.ui.components.EmergencyRequestCard
import com.example.ui.components.makeCall
import com.example.ui.theme.CrimsonContainerLight
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.CrimsonPrimaryDark

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestsAndContactScreen(
    viewModel: BloodViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val bloodRequests by viewModel.bloodRequests.collectAsState()

    var selectedTabIndex by remember { mutableIntStateOf(0) }

    // Emergency Request Form States
    var patientName by remember { mutableStateOf("") }
    var hospitalName by remember { mutableStateOf("") }
    var requestBloodGroup by remember { mutableStateOf("O+") }
    var city by remember { mutableStateOf("") }
    var contactNumber by remember { mutableStateOf("") }
    var unitsNeeded by remember { mutableStateOf("2") }
    var urgency by remember { mutableStateOf("Urgent") }
    var notes by remember { mutableStateOf("") }

    var bgDropdownExpanded by remember { mutableStateOf(false) }
    var urgencyDropdownExpanded by remember { mutableStateOf(false) }

    // Contact Us Inquiry Form States
    var contactName by remember { mutableStateOf("") }
    var contactEmail by remember { mutableStateOf("") }
    var contactMessage by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("requests_and_contact_screen")
    ) {
        // Tab Navigation Bar
        TabRow(
            selectedTabIndex = selectedTabIndex,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = CrimsonPrimary,
            indicator = { tabPositions ->
                TabRowDefaults.PrimaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                    color = CrimsonPrimary
                )
            }
        ) {
            Tab(
                selected = selectedTabIndex == 0,
                onClick = { selectedTabIndex = 0 },
                text = { Text("Emergency Requests", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                modifier = Modifier.testTag("tab_emergency_requests")
            )
            Tab(
                selected = selectedTabIndex == 1,
                onClick = { selectedTabIndex = 1 },
                text = { Text("Contact & Helpline", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                modifier = Modifier.testTag("tab_contact_helpline")
            )
            Tab(
                selected = selectedTabIndex == 2,
                onClick = { selectedTabIndex = 2 },
                text = { Text("FAQs", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                modifier = Modifier.testTag("tab_faqs")
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            when (selectedTabIndex) {
                0 -> {
                    // TAB 1: Emergency Blood Requests & Post Request Form
                    Text(
                        text = "Post Emergency Blood Request",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Broadcast urgent hospital blood requirement to nearby registered donors",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = patientName,
                                onValueChange = { patientName = it },
                                label = { Text("Patient Name *") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CrimsonPrimary),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("request_patient_name")
                            )

                            OutlinedTextField(
                                value = hospitalName,
                                onValueChange = { hospitalName = it },
                                label = { Text("Hospital Name & Location *") },
                                leadingIcon = { Icon(Icons.Default.LocalHospital, contentDescription = "Hospital") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CrimsonPrimary),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("request_hospital_name")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Blood Group Picker Dropdown
                                ExposedDropdownMenuBox(
                                    expanded = bgDropdownExpanded,
                                    onExpandedChange = { bgDropdownExpanded = it },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    OutlinedTextField(
                                        value = requestBloodGroup,
                                        onValueChange = {},
                                        readOnly = true,
                                        label = { Text("Blood Group *") },
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = bgDropdownExpanded) },
                                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CrimsonPrimary),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.menuAnchor()
                                    )

                                    ExposedDropdownMenu(
                                        expanded = bgDropdownExpanded,
                                        onDismissRequest = { bgDropdownExpanded = false }
                                    ) {
                                        listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-").forEach { bg ->
                                            DropdownMenuItem(
                                                text = { Text(bg, fontWeight = FontWeight.Bold) },
                                                onClick = {
                                                    requestBloodGroup = bg
                                                    bgDropdownExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = unitsNeeded,
                                    onValueChange = { unitsNeeded = it.take(2) },
                                    label = { Text("Units Needed *") },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CrimsonPrimary),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("request_units_needed")
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = city,
                                    onValueChange = { city = it },
                                    label = { Text("City *") },
                                    leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = "City") },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CrimsonPrimary),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                )

                                OutlinedTextField(
                                    value = contactNumber,
                                    onValueChange = { contactNumber = it },
                                    label = { Text("Contact Phone *") },
                                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = "Phone") },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CrimsonPrimary),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            // Urgency Dropdown
                            ExposedDropdownMenuBox(
                                expanded = urgencyDropdownExpanded,
                                onExpandedChange = { urgencyDropdownExpanded = it },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedTextField(
                                    value = urgency,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Urgency Level") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = urgencyDropdownExpanded) },
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CrimsonPrimary),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor()
                                )

                                ExposedDropdownMenu(
                                    expanded = urgencyDropdownExpanded,
                                    onDismissRequest = { urgencyDropdownExpanded = false }
                                ) {
                                    listOf("Critical", "Urgent", "Standard").forEach { u ->
                                        DropdownMenuItem(
                                            text = { Text(u, fontWeight = FontWeight.Bold) },
                                            onClick = {
                                                urgency = u
                                                urgencyDropdownExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = notes,
                                onValueChange = { notes = it },
                                label = { Text("Medical Notes / Special Instructions") },
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CrimsonPrimary),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Button(
                                onClick = {
                                    if (patientName.isBlank() || hospitalName.isBlank() || city.isBlank() || contactNumber.isBlank()) {
                                        Toast.makeText(context, "Please complete required request fields.", Toast.LENGTH_SHORT).show()
                                    } else {
                                        val request = BloodRequest(
                                            patientName = patientName.trim(),
                                            hospitalName = hospitalName.trim(),
                                            bloodGroup = requestBloodGroup,
                                            city = city.trim(),
                                            district = city.trim(),
                                            state = "State",
                                            contactNumber = contactNumber.trim(),
                                            unitsNeeded = unitsNeeded.toIntOrNull() ?: 1,
                                            urgency = urgency,
                                            notes = notes.trim()
                                        )

                                        viewModel.submitBloodRequest(request) { success ->
                                            if (success) {
                                                Toast.makeText(context, "Emergency Blood Request Broadcasted Successfully!", Toast.LENGTH_LONG).show()
                                                patientName = ""
                                                hospitalName = ""
                                                notes = ""
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("submit_emergency_request_btn"),
                                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Send, contentDescription = "Submit")
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Broadcast Request Now", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "Active Hospital Blood Requests (${bloodRequests.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        bloodRequests.forEach { request ->
                            EmergencyRequestCard(request = request)
                        }
                    }
                }

                1 -> {
                    // TAB 2: Contact, Helplines & Google Maps Representation
                    Text(
                        text = "24/7 Blood Emergency Helplines",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Emergency Helpline Cards
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HelplineCard(
                            title = "National Blood Line",
                            phone = "1800-11-4011",
                            description = "Toll-Free 24/7 Assistance",
                            modifier = Modifier.weight(1f)
                        )

                        HelplineCard(
                            title = "Ambulance / Trauma",
                            phone = "108",
                            description = "Emergency Response",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Headquarters Contact Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "LifeLink Central Headquarters",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = CrimsonPrimary
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            ContactRow(
                                icon = Icons.Default.LocationOn,
                                title = "Address",
                                detail = "LifeLink Blood Building, 45 Healthcare Avenue, Medical District, Bangalore - 560001"
                            )

                            ContactRow(
                                icon = Icons.Default.Email,
                                title = "Email",
                                detail = "support@lifelinkbloodconnect.org"
                            )

                            ContactRow(
                                icon = Icons.Default.Call,
                                title = "Direct Line",
                                detail = "+91 (080) 2345-6789"
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Google Maps Location Representation Visual
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                                    .background(Color(0xFFE3F2FD)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.Map,
                                        contentDescription = "Map Location",
                                        tint = CrimsonPrimary,
                                        modifier = Modifier.size(40.dp)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Google Maps Location Hub",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color(0xFF1565C0)
                                    )
                                    Text(
                                        text = "Lat: 12.9716° N, Long: 77.5946° E",
                                        fontSize = 11.sp,
                                        color = Color.DarkGray
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "LifeLink Central Blood Bank",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                OutlinedButton(
                                    onClick = {
                                        try {
                                            val gmmIntentUri = android.net.Uri.parse("geo:12.9716,77.5946?q=Blood+Bank")
                                            val mapIntent = android.content.Intent(android.content.Intent.ACTION_VIEW, gmmIntentUri)
                                            context.startActivity(mapIntent)
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "Opening Map Location...", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Open Map", fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Contact Inquiry Form
                    Text(
                        text = "Send Us a Message",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = contactName,
                                onValueChange = { contactName = it },
                                label = { Text("Your Name") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CrimsonPrimary),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = contactEmail,
                                onValueChange = { contactEmail = it },
                                label = { Text("Your Email") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CrimsonPrimary),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = contactMessage,
                                onValueChange = { contactMessage = it },
                                label = { Text("Message / Inquiry") },
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CrimsonPrimary),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Button(
                                onClick = {
                                    if (contactName.isBlank() || contactMessage.isBlank()) {
                                        Toast.makeText(context, "Please fill in your name and message.", Toast.LENGTH_SHORT).show()
                                    } else {
                                        Toast.makeText(context, "Thank you $contactName! Your message has been received.", Toast.LENGTH_LONG).show()
                                        contactName = ""
                                        contactEmail = ""
                                        contactMessage = ""
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Send Inquiry", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                2 -> {
                    // TAB 3: Frequently Asked Questions (FAQ) Accordions
                    Text(
                        text = "Frequently Asked Questions",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Everything you need to know about blood donation",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    FaqItem(
                        question = "Who is eligible to donate blood?",
                        answer = "Any healthy individual aged 18 to 65 years, weighing at least 50 kg, with a hemoglobin level of 12.5 g/dL or higher, can donate blood every 3 months."
                    )

                    FaqItem(
                        question = "How often can I donate blood?",
                        answer = "Male donors can donate whole blood every 90 days (3 months), and female donors can donate every 120 days (4 months)."
                    )

                    FaqItem(
                        question = "Does donating blood cause weakness or harm health?",
                        answer = "No! The human body replaces the fluid volume lost within 24-48 hours. Fresh red blood cells are manufactured within weeks."
                    )

                    FaqItem(
                        question = "How long does the blood donation process take?",
                        answer = "The actual blood extraction takes only about 8-10 minutes. The whole process, including registration and brief post-donation refreshment, takes about 30 minutes."
                    )

                    FaqItem(
                        question = "What should I eat before and after donating?",
                        answer = "Eat a healthy, light meal 2-3 hours before donating and drink plenty of water. Avoid fatty foods or alcohol prior to donation."
                    )
                }
            }
        }
    }
}

@Composable
private fun HelplineCard(
    title: String,
    phone: String,
    description: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CrimsonContainerLight)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(CrimsonPrimary),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = Icons.Default.Call, contentDescription = title, tint = Color.White, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = CrimsonPrimaryDark)
            Text(text = phone, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = CrimsonPrimary)
            Text(text = description, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { makeCall(context, phone) },
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Text("Call Now", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ContactRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, detail: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(imageVector = icon, contentDescription = title, tint = CrimsonPrimary, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(text = title, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = detail, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun FaqItem(question: String, answer: String) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(imageVector = Icons.Default.Help, contentDescription = "FAQ", tint = CrimsonPrimary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = question,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = "Toggle"
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = answer,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 18.sp
                    )
                }
            }
        }
    }
}
