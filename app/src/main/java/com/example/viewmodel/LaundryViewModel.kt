package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AccountCreationResult
import com.example.data.LaundryRepository
import com.example.data.WeatherData
import com.example.data.WeatherRepository
import com.example.model.LaundryOrder
import com.example.model.LaundryService
import com.example.model.NavigationTab
import com.example.model.UserProfile
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn

class LaundryViewModel(
  private val repository: LaundryRepository,
) : ViewModel() {

  // Auth State (Section 5.1)
  private val _isLoggedIn = MutableStateFlow(true)
  val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()
  private val _activeAccountId = MutableStateFlow<String?>(LaundryRepository.DEMO_ACCOUNT_ID)

  // Navigation State
  private val _currentTab = MutableStateFlow(NavigationTab.HOME)
  val currentTab: StateFlow<NavigationTab> = _currentTab.asStateFlow()

  // Active tracking order (Section 5.4)
  private val _trackingOrderId = MutableStateFlow<String?>(null)
  val trackingOrderId: StateFlow<String?> = _trackingOrderId.asStateFlow()

  // Repository Data
  val availableServices: StateFlow<List<LaundryService>> = repository.availableServices
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), repository.defaultServices)

  val userProfile: StateFlow<UserProfile> = _activeAccountId
    .flatMapLatest { accountId ->
      accountId?.let(repository::observeUserProfile) ?: flowOf(null)
    }
    .map { it ?: repository.defaultUserProfile }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), repository.defaultUserProfile)

  val orders: StateFlow<List<LaundryOrder>> = _activeAccountId
    .flatMapLatest { accountId ->
      accountId?.let(repository::observeOrders) ?: flowOf(emptyList())
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  // FITUR 2: API Cuaca Real-time
  private val _weatherData = MutableStateFlow<WeatherData?>(null)
  val weatherData: StateFlow<WeatherData?> = _weatherData.asStateFlow()

  fun refreshWeather() {
    viewModelScope.launch {
      _weatherData.value = WeatherRepository.fetchWeather()
    }
  }

  // FITUR 1: Foto Cucian (Kamera/Galeri)
  private val _orderPhotoPath = MutableStateFlow<String?>(null)
  val orderPhotoPath: StateFlow<String?> = _orderPhotoPath.asStateFlow()

  fun setOrderPhotoPath(path: String?) {
    _orderPhotoPath.value = path
  }

  init {
    viewModelScope.launch {
      repository.initializeData()
      refreshWeather()
    }
  }

  // Order Form State (Section 5.3)
  private val _selectedService = MutableStateFlow(repository.defaultServices[0])
  val selectedService: StateFlow<LaundryService> = _selectedService.asStateFlow()

  private val _weightText = MutableStateFlow("3.0")
  val weightText: StateFlow<String> = _weightText.asStateFlow()

  private val _pickupAddress = MutableStateFlow(repository.defaultUserProfile.address)
  val pickupAddress: StateFlow<String> = _pickupAddress.asStateFlow()

  private val _pickupNote = MutableStateFlow("")
  val pickupNote: StateFlow<String> = _pickupNote.asStateFlow()

  private val _pickupDate = MutableStateFlow("Hari ini")
  val pickupDate: StateFlow<String> = _pickupDate.asStateFlow()

  private val _pickupTime = MutableStateFlow("13:00 - 15:00")
  val pickupTime: StateFlow<String> = _pickupTime.asStateFlow()

  private val _formErrorMessage = MutableStateFlow<String?>(null)
  val formErrorMessage: StateFlow<String?> = _formErrorMessage.asStateFlow()

  // Dialog & Modal states
  private val _showOrderSuccessDialog = MutableStateFlow(false)
  val showOrderSuccessDialog: StateFlow<Boolean> = _showOrderSuccessDialog.asStateFlow()

  private val _showEditProfileDialog = MutableStateFlow(false)
  val showEditProfileDialog: StateFlow<Boolean> = _showEditProfileDialog.asStateFlow()

  private val _showAboutDialog = MutableStateFlow(false)
  val showAboutDialog: StateFlow<Boolean> = _showAboutDialog.asStateFlow()

  private val _showHelpDialog = MutableStateFlow(false)
  val showHelpDialog: StateFlow<Boolean> = _showHelpDialog.asStateFlow()

  private val _lastCreatedOrder = MutableStateFlow<LaundryOrder?>(null)
  val lastCreatedOrder: StateFlow<LaundryOrder?> = _lastCreatedOrder.asStateFlow()

  // Navigation handlers
  fun selectTab(tab: NavigationTab) {
    _trackingOrderId.value = null
    _currentTab.value = tab
  }

  fun openOrderWithService(service: LaundryService) {
    _selectedService.value = service
    _trackingOrderId.value = null
    _currentTab.value = NavigationTab.ORDER
  }

  fun trackOrder(orderId: String) {
    _trackingOrderId.value = orderId
  }

  fun closeTracking() {
    _trackingOrderId.value = null
  }

  // Form updates
  fun setService(service: LaundryService) {
    _selectedService.value = service
  }

  fun setWeight(weight: String) {
    _weightText.value = weight
    _formErrorMessage.value = null
  }

  fun incrementWeight(step: Double = 0.5) {
    val current = _weightText.value.toDoubleOrNull() ?: 1.0
    val updated = (current + step).coerceAtLeast(0.5)
    _weightText.value = String.format(java.util.Locale.US, "%.1f", updated)
    _formErrorMessage.value = null
  }

  fun decrementWeight(step: Double = 0.5) {
    val current = _weightText.value.toDoubleOrNull() ?: 1.0
    val updated = (current - step).coerceAtLeast(0.5)
    _weightText.value = String.format(java.util.Locale.US, "%.1f", updated)
    _formErrorMessage.value = null
  }

  fun setPickupAddress(address: String) {
    _pickupAddress.value = address
    _formErrorMessage.value = null
  }

  fun setPickupNote(note: String) {
    _pickupNote.value = note
  }

  fun setPickupDate(date: String) {
    _pickupDate.value = date
  }

  fun setPickupTime(time: String) {
    _pickupTime.value = time
  }

  fun calculateSubtotal(): Int {
    val weight = _weightText.value.toDoubleOrNull() ?: 0.0
    return (_selectedService.value.pricePerKg * weight).toInt()
  }

  fun calculateDeliveryFee(): Int = 5000

  fun calculateTotal(): Int = calculateSubtotal() + calculateDeliveryFee()

  fun submitOrder(): Boolean {
    val weight = _weightText.value.toDoubleOrNull()
    if (weight == null || weight <= 0.0) {
      _formErrorMessage.value = "Masukkan perkiraan berat cucian yang valid (minimal 0.5 kg)"
      return false
    }
    if (_pickupAddress.value.trim().isEmpty()) {
      _formErrorMessage.value = "Alamat penjemputan tidak boleh kosong"
      return false
    }

    _formErrorMessage.value = null
    val selectedService = _selectedService.value
    val accountId = _activeAccountId.value ?: return false
    val pickupAddress = _pickupAddress.value.trim()
    val pickupNote = _pickupNote.value.trim()
    val pickupDate = _pickupDate.value
    val pickupTime = _pickupTime.value
    val photoPath = _orderPhotoPath.value
    viewModelScope.launch {
      val newOrder = repository.addOrder(
        accountId = accountId,
        service = selectedService,
        weightKg = weight,
        pickupAddress = pickupAddress,
        pickupNote = pickupNote,
        pickupDate = pickupDate,
        pickupTime = pickupTime,
        imagePath = photoPath,
      )
      _lastCreatedOrder.value = newOrder
      _orderPhotoPath.value = null
      _showOrderSuccessDialog.value = true
    }
    return true
  }

  fun dismissSuccessDialogAndTrack() {
    _showOrderSuccessDialog.value = false
    val order = _lastCreatedOrder.value
    if (order != null) {
      _trackingOrderId.value = order.orderId
    }
  }

  fun advanceStatus(orderId: String) {
    val accountId = _activeAccountId.value ?: return
    viewModelScope.launch {
      repository.advanceOrderStatus(orderId, accountId)
    }
  }

  // Auth actions
  suspend fun login(emailOrPhone: String, password: String): Boolean {
    if (emailOrPhone.trim().isEmpty() || password.isEmpty()) return false
    val accountId = repository.authenticate(emailOrPhone, password) ?: return false
    val profile = repository.observeUserProfile(accountId).first() ?: return false
    _activeAccountId.value = accountId
    _pickupAddress.value = profile.address
    _trackingOrderId.value = null
    _currentTab.value = NavigationTab.HOME
    _isLoggedIn.value = true
    return true
  }

  suspend fun register(
    name: String,
    emailOrPhone: String,
    password: String,
    address: String,
  ): AccountCreationResult {
    if (name.trim().isEmpty() || emailOrPhone.trim().isEmpty() || password.trim().isEmpty()) {
      return AccountCreationResult.INVALID_INPUT
    }
    val result = repository.createAccount(
      name = name,
      emailOrPhone = emailOrPhone,
      password = password,
      address = address,
    )
    if (result == AccountCreationResult.CREATED) {
      _activeAccountId.value = null
      _isLoggedIn.value = false
      _trackingOrderId.value = null
      _currentTab.value = NavigationTab.HOME
    }
    return result
  }

  fun logout() {
    _isLoggedIn.value = false
    _activeAccountId.value = null
    _trackingOrderId.value = null
    _currentTab.value = NavigationTab.HOME
  }

  // Profile dialog actions
  fun openEditProfile() {
    _showEditProfileDialog.value = true
  }

  fun closeEditProfile() {
    _showEditProfileDialog.value = false
  }

  fun saveProfile(name: String, email: String, phone: String, address: String) {
    val accountId = _activeAccountId.value ?: return
    viewModelScope.launch {
      repository.updateProfile(accountId, name, email, phone, address)
      _pickupAddress.value = address
      _showEditProfileDialog.value = false
    }
  }

  fun openAbout() {
    _showAboutDialog.value = true
  }

  fun closeAbout() {
    _showAboutDialog.value = false
  }

  fun openHelp() {
    _showHelpDialog.value = true
  }

  fun closeHelp() {
    _showHelpDialog.value = false
  }
}
