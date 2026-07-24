package com.example.data

import kotlinx.coroutines.flow.Flow

class BloodRepository(
    private val donorDao: DonorDao,
    private val bloodRequestDao: BloodRequestDao
) {
    val allDonors: Flow<List<Donor>> = donorDao.getAllDonors()
    val totalDonorsCount: Flow<Int> = donorDao.getDonorCount()
    val availableDonorsCount: Flow<Int> = donorDao.getAvailableDonorCount()

    val allBloodRequests: Flow<List<BloodRequest>> = bloodRequestDao.getAllRequests()
    val totalRequestsCount: Flow<Int> = bloodRequestDao.getRequestCount()

    fun searchDonors(
        bloodGroup: String?,
        state: String?,
        district: String?,
        city: String?
    ): Flow<List<Donor>> {
        return donorDao.searchDonors(
            bloodGroup = if (bloodGroup.isNull_or_blank()) null else bloodGroup,
            state = if (state.isNull_or_blank()) null else state,
            district = if (district.isNull_or_blank()) null else district,
            city = if (city.isNull_or_blank()) null else city
        )
    }

    suspend fun registerDonor(donor: Donor): Long {
        return donorDao.insertDonor(donor)
    }

    suspend fun updateDonor(donor: Donor) {
        donorDao.updateDonor(donor)
    }

    suspend fun deleteDonor(donor: Donor) {
        donorDao.deleteDonor(donor)
    }

    suspend fun deleteDonorById(id: Int) {
        donorDao.deleteDonorById(id)
    }

    suspend fun createBloodRequest(request: BloodRequest): Long {
        return bloodRequestDao.insertRequest(request)
    }

    suspend fun deleteBloodRequest(request: BloodRequest) {
        bloodRequestDao.deleteRequest(request)
    }

    private fun String?.isNull_or_blank(): Boolean {
        return this == null || this.trim().isEmpty() || this == "All"
    }
}
