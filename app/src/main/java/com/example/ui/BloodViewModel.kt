package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.BloodRepository
import com.example.data.BloodRequest
import com.example.data.Donor
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BloodViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: BloodRepository

    val isDarkMode = MutableStateFlow(false)

    // Filter states for Find Donor
    val selectedBloodGroup = MutableStateFlow("All")
    val selectedState = MutableStateFlow("All")
    val selectedDistrict = MutableStateFlow("All")
    val searchQueryCity = MutableStateFlow("")

    // Admin Auth State
    private val _isAdminLoggedIn = MutableStateFlow(false)
    val isAdminLoggedIn: StateFlow<Boolean> = _isAdminLoggedIn.asStateFlow()

    private val _adminError = MutableStateFlow<String?>(null)
    val adminError: StateFlow<String?> = _adminError.asStateFlow()

    // Donor Profile Detail Dialog State
    private val _selectedDonor = MutableStateFlow<Donor?>(null)
    val selectedDonor: StateFlow<Donor?> = _selectedDonor.asStateFlow()

    // Registration Form Status Message
    private val _registrationMessage = MutableStateFlow<String?>(null)
    val registrationMessage: StateFlow<String?> = _registrationMessage.asStateFlow()

    // Request Creation Status Message
    private val _requestMessage = MutableStateFlow<String?>(null)
    val requestMessage: StateFlow<String?> = _requestMessage.asStateFlow()

    init {
        val db = AppDatabase.getDatabase(application, viewModelScope)
        repository = BloodRepository(db.donorDao(), db.bloodRequestDao())
    }

    // Reactive Donors List based on active filters
    @OptIn(ExperimentalCoroutinesApi::class)
    val filteredDonors: StateFlow<List<Donor>> = combine(
        selectedBloodGroup,
        selectedState,
        selectedDistrict,
        searchQueryCity
    ) { bloodGroup, state, district, city ->
        listOf(bloodGroup, state, district, city)
    }.flatMapLatest { filters ->
        val bg = filters[0]
        val st = filters[1]
        val dt = filters[2]
        val ct = filters[3]
        repository.searchDonors(bg, st, dt, ct)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allDonors: StateFlow<List<Donor>> = repository.allDonors.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val totalDonorsCount: StateFlow<Int> = repository.totalDonorsCount.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val availableDonorsCount: StateFlow<Int> = repository.availableDonorsCount.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val bloodRequests: StateFlow<List<BloodRequest>> = repository.allBloodRequests.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val totalRequestsCount: StateFlow<Int> = repository.totalRequestsCount.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    fun registerDonor(donor: Donor, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                repository.registerDonor(donor)
                _registrationMessage.value = "Donor registered successfully!"
                onComplete(true)
            } catch (e: Exception) {
                _registrationMessage.value = "Failed to register: ${e.message}"
                onComplete(false)
            }
        }
    }

    fun updateDonor(donor: Donor) {
        viewModelScope.launch {
            repository.updateDonor(donor)
        }
    }

    fun deleteDonor(donor: Donor) {
        viewModelScope.launch {
            repository.deleteDonor(donor)
            if (_selectedDonor.value?.id == donor.id) {
                _selectedDonor.value = null
            }
        }
    }

    fun toggleDonorAvailability(donor: Donor) {
        viewModelScope.launch {
            repository.updateDonor(donor.copy(isAvailable = !donor.isAvailable))
        }
    }

    fun submitBloodRequest(request: BloodRequest, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                repository.createBloodRequest(request)
                _requestMessage.value = "Blood Request submitted successfully!"
                onComplete(true)
            } catch (e: Exception) {
                _requestMessage.value = "Failed to submit request: ${e.message}"
                onComplete(false)
            }
        }
    }

    fun loginAdmin(pin: String): Boolean {
        if (pin == "1234" || pin == "admin" || pin == "8888") {
            _isAdminLoggedIn.value = true
            _adminError.value = null
            return true
        } else {
            _adminError.value = "Invalid PIN. Use default passcode '1234'"
            return false
        }
    }

    fun logoutAdmin() {
        _isAdminLoggedIn.value = false
    }

    fun selectDonorForDetail(donor: Donor?) {
        _selectedDonor.value = donor
    }

    fun clearRegistrationMessage() {
        _registrationMessage.value = null
    }

    fun clearRequestMessage() {
        _requestMessage.value = null
    }

    fun resetFilters() {
        selectedBloodGroup.value = "All"
        selectedState.value = "All"
        selectedDistrict.value = "All"
        searchQueryCity.value = ""
    }
}
