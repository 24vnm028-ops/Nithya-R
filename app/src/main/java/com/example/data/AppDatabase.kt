package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [Donor::class, BloodRequest::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun donorDao(): DonorDao
    abstract fun bloodRequestDao(): BloodRequestDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "lifelink_database"
                )
                    .addCallback(AppDatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class AppDatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateDatabase(database.donorDao(), database.bloodRequestDao())
                    }
                }
            }

            suspend fun populateDatabase(donorDao: DonorDao, requestDao: BloodRequestDao) {
                val initialDonors = listOf(
                    Donor(
                        fullName = "Rajesh Kumar",
                        age = 29,
                        gender = "Male",
                        bloodGroup = "O+",
                        mobileNumber = "+91 98765 43210",
                        email = "rajesh.k@gmail.com",
                        address = "42 Green Park Colony",
                        city = "Bangalore",
                        district = "Bangalore Urban",
                        state = "Karnataka",
                        pincode = "560001",
                        lastDonationDate = "2025-11-15",
                        healthStatus = "Excellent",
                        isAvailable = true
                    ),
                    Donor(
                        fullName = "Ananya Sharma",
                        age = 24,
                        gender = "Female",
                        bloodGroup = "A+",
                        mobileNumber = "+91 91234 56789",
                        email = "ananya.s@yahoo.com",
                        address = "12 Sector 14",
                        city = "Mumbai",
                        district = "Mumbai City",
                        state = "Maharashtra",
                        pincode = "400001",
                        lastDonationDate = "2025-12-10",
                        healthStatus = "Good",
                        isAvailable = true
                    ),
                    Donor(
                        fullName = "Vikram Singh",
                        age = 34,
                        gender = "Male",
                        bloodGroup = "O-",
                        mobileNumber = "+91 98111 22334",
                        email = "vikram.singh@outlook.com",
                        address = "88 Civil Lines",
                        city = "Delhi",
                        district = "North Delhi",
                        state = "Delhi",
                        pincode = "110054",
                        lastDonationDate = "2025-09-05",
                        healthStatus = "Excellent",
                        isAvailable = true
                    ),
                    Donor(
                        fullName = "Priya Nair",
                        age = 27,
                        gender = "Female",
                        bloodGroup = "B+",
                        mobileNumber = "+91 94470 11223",
                        email = "priya.nair@gmail.com",
                        address = "15 MG Road",
                        city = "Kochi",
                        district = "Ernakulam",
                        state = "Kerala",
                        pincode = "682016",
                        lastDonationDate = "2026-01-20",
                        healthStatus = "Regular",
                        isAvailable = false
                    ),
                    Donor(
                        fullName = "Amit Patel",
                        age = 31,
                        gender = "Male",
                        bloodGroup = "AB+",
                        mobileNumber = "+91 97230 44556",
                        email = "amit.patel@gmail.com",
                        address = "104 Ashram Road",
                        city = "Ahmedabad",
                        district = "Ahmedabad",
                        state = "Gujarat",
                        pincode = "380009",
                        lastDonationDate = "2025-10-18",
                        healthStatus = "Excellent",
                        isAvailable = true
                    ),
                    Donor(
                        fullName = "Kavitha Reddy",
                        age = 26,
                        gender = "Female",
                        bloodGroup = "B-",
                        mobileNumber = "+91 99887 66554",
                        email = "kavitha.r@gmail.com",
                        address = "55 Jubilee Hills",
                        city = "Hyderabad",
                        district = "Hyderabad",
                        state = "Telangana",
                        pincode = "500033",
                        lastDonationDate = "2025-08-30",
                        healthStatus = "Fit & Healthy",
                        isAvailable = true
                    ),
                    Donor(
                        fullName = "Suresh Sundaram",
                        age = 38,
                        gender = "Male",
                        bloodGroup = "A-",
                        mobileNumber = "+91 94440 99887",
                        email = "suresh.s@hotmail.com",
                        address = "22 T. Nagar",
                        city = "Chennai",
                        district = "Chennai",
                        state = "Tamil Nadu",
                        pincode = "600017",
                        lastDonationDate = "2025-11-01",
                        healthStatus = "Excellent",
                        isAvailable = true
                    ),
                    Donor(
                        fullName = "Ritu Roy",
                        age = 23,
                        gender = "Female",
                        bloodGroup = "AB-",
                        mobileNumber = "+91 98300 12345",
                        email = "ritu.roy@gmail.com",
                        address = "7 Park Street",
                        city = "Kolkata",
                        district = "Kolkata",
                        state = "West Bengal",
                        pincode = "700016",
                        lastDonationDate = "2025-07-14",
                        healthStatus = "Good",
                        isAvailable = true
                    )
                )
                donorDao.insertAll(initialDonors)

                val initialRequests = listOf(
                    BloodRequest(
                        patientName = "Sanjay Verma",
                        hospitalName = "Apollo Speciality Hospital",
                        bloodGroup = "O-",
                        city = "Delhi",
                        district = "North Delhi",
                        state = "Delhi",
                        contactNumber = "+91 98760 11111",
                        unitsNeeded = 2,
                        urgency = "Critical",
                        notes = "Emergency surgery scheduled tomorrow morning. Universal donors requested immediately."
                    ),
                    BloodRequest(
                        patientName = "Meera Das",
                        hospitalName = "Manipal Hospital",
                        bloodGroup = "AB+",
                        city = "Bangalore",
                        district = "Bangalore Urban",
                        state = "Karnataka",
                        contactNumber = "+91 99000 22222",
                        unitsNeeded = 1,
                        urgency = "Urgent",
                        notes = "Dengue treatment patient, platelets required."
                    ),
                    BloodRequest(
                        patientName = "Rahul Joshi",
                        hospitalName = "Fortis Hospital",
                        bloodGroup = "B+",
                        city = "Mumbai",
                        district = "Mumbai Suburban",
                        state = "Maharashtra",
                        contactNumber = "+91 98200 33333",
                        unitsNeeded = 3,
                        urgency = "Standard",
                        notes = "Post-accident recovery. Blood units required by weekend."
                    )
                )
                requestDao.insertAll(initialRequests)
            }
        }
    }
}
