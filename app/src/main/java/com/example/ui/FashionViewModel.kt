package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.data.BespokeOrder
import com.example.data.FashionDatabase
import com.example.data.FashionRepository
import com.example.data.MeasurementProfile
import com.example.model.CatalogItem
import com.example.model.FashionCatalog
import com.example.network.GeminiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FashionViewModel(application: Application) : AndroidViewModel(application) {

    // Initialize Room Database carefully using Application instance to fulfill Repository Pattern
    private val database: FashionDatabase by lazy {
        Room.databaseBuilder(
            application,
            FashionDatabase::class.java,
            "wachiko_fashion_db"
        )
        .fallbackToDestructiveMigration()
        .build()
    }

    private val repository: FashionRepository by lazy {
        FashionRepository(database.fashionDao())
    }

    // Reactive lists from Database
    val measurementProfiles: StateFlow<List<MeasurementProfile>> by lazy {
        repository.allMeasurements.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    val bespokeOrders: StateFlow<List<BespokeOrder>> by lazy {
        repository.allOrders.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    // UI States
    private val _selectedTab = MutableStateFlow(0) // 0: Catalog, 1: Measurements Tracker, 2: Book Bespoke, 3: AI Style Matcher
    val selectedTab = _selectedTab.asStateFlow()

    private val _selectedGenderFilter = MutableStateFlow("All") // "All", "Male", "Female"
    val selectedGenderFilter = _selectedGenderFilter.asStateFlow()

    private val _selectedCatalogItem = MutableStateFlow<CatalogItem?>(null)
    val selectedCatalogItem = _selectedCatalogItem.asStateFlow()

    // Customized Order Configuration State (for customizer screen)
    private val _customFabric = MutableStateFlow("Premium Atiku")
    val customFabric = _customFabric.asStateFlow()

    private val _customColor = MutableStateFlow("Emerald Green")
    val customColor = _customColor.asStateFlow()

    private val _customEmbroidery = MutableStateFlow("Sarki Diamond Heavy Stitch")
    val customEmbroidery = _customEmbroidery.asStateFlow()

    private val _customCapColor = MutableStateFlow("Matching Gold-Green Fula")
    val customCapColor = _customCapColor.asStateFlow()

    private val _selectedProfileForOrder = MutableStateFlow<MeasurementProfile?>(null)
    val selectedProfileForOrder = _selectedProfileForOrder.asStateFlow()

    // Measurement Profile Form State
    private val _profileFormName = MutableStateFlow("")
    val profileFormName = _profileFormName.asStateFlow()

    private val _chest = MutableStateFlow("40.0")
    val chest = _chest.asStateFlow()

    private val _shoulder = MutableStateFlow("18.0")
    val shoulder = _shoulder.asStateFlow()

    private val _neck = MutableStateFlow("15.5")
    val neck = _neck.asStateFlow()

    private val _sleeve = MutableStateFlow("24.5")
    val sleeve = _sleeve.asStateFlow()

    private val _lengthKaftan = MutableStateFlow("42.0")
    val lengthKaftan = _lengthKaftan.asStateFlow()

    private val _lengthBabbanRiga = MutableStateFlow("54.0")
    val lengthBabbanRiga = _lengthBabbanRiga.asStateFlow()

    private val _trouserLength = MutableStateFlow("40.0")
    val trouserLength = _trouserLength.asStateFlow()

    private val _fulaCapSize = MutableStateFlow("22.5")
    val fulaCapSize = _fulaCapSize.asStateFlow()

    private val _specialInstructions = MutableStateFlow("")
    val specialInstructions = _specialInstructions.asStateFlow()

    // AI Styling State
    private val _aiOccasionInput = MutableStateFlow("")
    val aiOccasionInput = _aiOccasionInput.asStateFlow()

    private val _aiAdviceResponse = MutableStateFlow<String?>(null)
    val aiAdviceResponse = _aiAdviceResponse.asStateFlow()

    private val _aiLoading = MutableStateFlow(false)
    val aiLoading = _aiLoading.asStateFlow()

    // Tab & Catalog Controls
    fun setTab(tab: Int) {
        _selectedTab.value = tab
    }

    fun setGenderFilter(gender: String) {
        _selectedGenderFilter.value = gender
    }

    fun selectCatalogItem(item: CatalogItem?) {
        _selectedCatalogItem.value = item
        if (item != null) {
            // Preset customizer options to sensible defaults from the catalog item
            _customFabric.value = item.fabricRecommendations.firstOrNull() ?: "Premium Atiku"
            _customEmbroidery.value = item.embroideryStyles.firstOrNull() ?: "Standard Crown Stitch"
            _customColor.value = "Royal White"
            _customCapColor.value = "Beige-Gold Fula"
        }
    }

    // Customizer Setters
    fun setCustomFabric(fabric: String) { _customFabric.value = fabric }
    fun setCustomColor(color: String) { _customColor.value = color }
    fun setCustomEmbroidery(embroidery: String) { _customEmbroidery.value = embroidery }
    fun setCustomCapColor(cap: String) { _customCapColor.value = cap }
    fun setSelectedProfileForOrder(profile: MeasurementProfile?) { _selectedProfileForOrder.value = profile }

    // Measurement Profile Actions
    fun updateProfileForm(
        name: String, chest: String, shoulder: String, neck: String,
        sleeve: String, kaftan: String, babbanRiga: String, trouser: String,
        cap: String, notes: String
    ) {
        _profileFormName.value = name
        _chest.value = chest
        _shoulder.value = shoulder
        _neck.value = neck
        _sleeve.value = sleeve
        _lengthKaftan.value = kaftan
        _lengthBabbanRiga.value = babbanRiga
        _trouserLength.value = trouser
        _fulaCapSize.value = cap
        _specialInstructions.value = notes
    }

    fun fillFormFromProfile(profile: MeasurementProfile) {
        _profileFormName.value = profile.profileName
        _chest.value = profile.chest.toString()
        _shoulder.value = profile.shoulder.toString()
        _neck.value = profile.neck.toString()
        _sleeve.value = profile.sleeve.toString()
        _lengthKaftan.value = profile.lengthKaftan.toString()
        _lengthBabbanRiga.value = profile.lengthBabbanRiga.toString()
        _trouserLength.value = profile.trouserLength.toString()
        _fulaCapSize.value = profile.fulaCapSize.toString()
        _specialInstructions.value = profile.specialInstructions
    }

    fun clearProfileForm() {
        _profileFormName.value = ""
        _chest.value = "40.0"
        _shoulder.value = "18.0"
        _neck.value = "15.5"
        _sleeve.value = "24.5"
        _lengthKaftan.value = "42.0"
        _lengthBabbanRiga.value = "54.0"
        _trouserLength.value = "40.0"
        _fulaCapSize.value = "22.5"
        _specialInstructions.value = ""
    }

    fun saveProfile() {
        if (_profileFormName.value.isBlank()) return

        val profile = MeasurementProfile(
            profileName = _profileFormName.value,
            chest = _chest.value.toFloatOrNull() ?: 40.0f,
            shoulder = _shoulder.value.toFloatOrNull() ?: 18.0f,
            neck = _neck.value.toFloatOrNull() ?: 15.5f,
            sleeve = _sleeve.value.toFloatOrNull() ?: 24.5f,
            lengthKaftan = _lengthKaftan.value.toFloatOrNull() ?: 42.0f,
            lengthBabbanRiga = _lengthBabbanRiga.value.toFloatOrNull() ?: 54.0f,
            trouserLength = _trouserLength.value.toFloatOrNull() ?: 40.0f,
            fulaCapSize = _fulaCapSize.value.toFloatOrNull() ?: 22.5f,
            specialInstructions = _specialInstructions.value
        )

        viewModelScope.launch {
            repository.saveMeasurementProfile(profile)
            clearProfileForm()
        }
    }

    fun deleteProfile(profile: MeasurementProfile) {
        viewModelScope.launch {
            repository.deleteMeasurementProfile(profile)
            if (_selectedProfileForOrder.value?.id == profile.id) {
                _selectedProfileForOrder.value = null
            }
        }
    }

    // Bespoke Order Actions
    fun submitBespokeOrder(scheduledDate: String, notes: String, name: String) {
        val style = _selectedCatalogItem.value
        val actualCustomerName = if (name.isNotBlank()) name else (_selectedProfileForOrder.value?.profileName ?: "Royal Client")

        val order = BespokeOrder(
            customerName = actualCustomerName,
            styleName = style?.name ?: "Custom Traditional Attire",
            fabricType = _customFabric.value,
            fabricColor = _customColor.value,
            embroideryStyle = _customEmbroidery.value,
            chosenCapColor = _customCapColor.value,
            profileId = _selectedProfileForOrder.value?.id,
            scheduledDate = if (scheduledDate.isNotBlank()) scheduledDate else "June 15, 2026 (Eid)",
            notes = notes,
            status = "Confirmed" // Instantly transition to confirmed for high conversions
        )

        viewModelScope.launch {
            repository.saveBespokeOrder(order)
            // Back to list / bookings tab
            _selectedTab.value = 2 // Switch to Booking/Order Overview
            _selectedCatalogItem.value = null // Close customizer
        }
    }

    fun cancelOrder(orderId: Long) {
        viewModelScope.launch {
            repository.deleteBespokeOrderById(orderId)
        }
    }

    // AI Consultant advice request
    fun askAiConsultant(customPrompt: String) {
        val input = if (customPrompt.isNotBlank()) customPrompt else _aiOccasionInput.value
        if (input.isBlank()) return

        _aiLoading.value = true
        _aiAdviceResponse.value = null

        viewModelScope.launch {
            val response = GeminiService.getStylingAdvice(input)
            _aiAdviceResponse.value = response
            _aiLoading.value = false
        }
    }

    fun setAiInput(text: String) {
        _aiOccasionInput.value = text
    }

    // Helper: preset prompt
    fun selectPresetOccasion(occasion: String) {
        _aiOccasionInput.value = when (occasion) {
            "Wedding" -> "I am the chief groom's-man at a Royal Hausa Wedding in Kaduna. I need an impressive design."
            "Friday Prayers" -> "Looking for a clean, professional, and comfortable weekend Kaftan for Jumu'ah congregations and meeting elders."
            "Eid Festival" -> "Help me plan my festive Sallah attire for Eid Al-Adha celebrations. I want bright, modern colors and matching caps."
            else -> occasion
        }
        askAiConsultant(_aiOccasionInput.value)
    }
}

// ViewModel Factory
class FashionViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FashionViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FashionViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
