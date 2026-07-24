package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DonorDao {
    @Query("SELECT * FROM donors ORDER BY id DESC")
    fun getAllDonors(): Flow<List<Donor>>

    @Query("SELECT * FROM donors WHERE id = :id")
    fun getDonorById(id: Int): Flow<Donor?>

    @Query("SELECT * FROM donors WHERE (:bloodGroup IS NULL OR :bloodGroup = '' OR bloodGroup = :bloodGroup) AND (:state IS NULL OR :state = '' OR state = :state) AND (:district IS NULL OR :district = '' OR district = :district) AND (:city IS NULL OR :city = '' OR city LIKE '%' || :city || '%') ORDER BY isAvailable DESC, id DESC")
    fun searchDonors(bloodGroup: String?, state: String?, district: String?, city: String?): Flow<List<Donor>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDonor(donor: Donor): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(donors: List<Donor>)

    @Update
    suspend fun updateDonor(donor: Donor)

    @Delete
    suspend fun deleteDonor(donor: Donor)

    @Query("DELETE FROM donors WHERE id = :id")
    suspend fun deleteDonorById(id: Int)

    @Query("SELECT COUNT(*) FROM donors")
    fun getDonorCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM donors WHERE isAvailable = 1")
    fun getAvailableDonorCount(): Flow<Int>
}
