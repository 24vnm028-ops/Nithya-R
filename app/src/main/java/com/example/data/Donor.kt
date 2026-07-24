package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "donors")
data class Donor(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val fullName: String,
    val age: Int,
    val gender: String,
    val bloodGroup: String,
    val mobileNumber: String,
    val email: String,
    val address: String,
    val city: String,
    val district: String,
    val state: String,
    val pincode: String,
    val lastDonationDate: String,
    val healthStatus: String,
    val isAvailable: Boolean = true,
    val registeredTimestamp: Long = System.currentTimeMillis()
)
