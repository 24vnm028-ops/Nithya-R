package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "blood_requests")
data class BloodRequest(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val patientName: String,
    val hospitalName: String,
    val bloodGroup: String,
    val city: String,
    val district: String,
    val state: String,
    val contactNumber: String,
    val unitsNeeded: Int = 1,
    val urgency: String = "Urgent", // Critical, Urgent, Standard
    val notes: String = "",
    val requestTimestamp: Long = System.currentTimeMillis()
)
