package com.example.myapplication.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.OnboardingStore
import com.example.myapplication.data.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class OnboardingViewModel(private val onboardingStore: OnboardingStore) : ViewModel() {

    private val _currentStep = MutableStateFlow(0)
    val currentStep: StateFlow<Int> = _currentStep.asStateFlow()

    // Step 2 Form States
    private val _name = MutableStateFlow("")
    val name: StateFlow<String> = _name.asStateFlow()

    private val _age = MutableStateFlow("")
    val age: StateFlow<String> = _age.asStateFlow()

    private val _phone = MutableStateFlow("")
    val phone: StateFlow<String> = _phone.asStateFlow()

    private val _otp = MutableStateFlow("")
    val otp: StateFlow<String> = _otp.asStateFlow()

    // Step 2 Error States
    private val _nameError = MutableStateFlow<String?>(null)
    val nameError: StateFlow<String?> = _nameError.asStateFlow()

    private val _ageError = MutableStateFlow<String?>(null)
    val ageError: StateFlow<String?> = _ageError.asStateFlow()

    private val _phoneError = MutableStateFlow<String?>(null)
    val phoneError: StateFlow<String?> = _phoneError.asStateFlow()

    private val _otpError = MutableStateFlow<String?>(null)
    val otpError: StateFlow<String?> = _otpError.asStateFlow()

    // Step 3 Traits States
    val availableTraits = listOf(
        "Empathetic", "Sarcastic", "Humorous", "Analytical",
        "Philosophical", "Creative", "Professional", "Supportive"
    )

    private val _selectedTraits = MutableStateFlow<Set<String>>(emptySet())
    val selectedTraits: StateFlow<Set<String>> = _selectedTraits.asStateFlow()

    private val _traitError = MutableStateFlow<String?>(null)
    val traitError: StateFlow<String?> = _traitError.asStateFlow()

    private val _onboardingComplete = MutableStateFlow(false)
    val onboardingComplete: StateFlow<Boolean> = _onboardingComplete.asStateFlow()

    init {
        // Load initial profile if exists
        viewModelScope.launch {
            val profile = onboardingStore.userProfileFlow.first()
            if (profile.name.isNotEmpty()) {
                _name.value = profile.name
                _age.value = if (profile.age > 0) profile.age.toString() else ""
                _phone.value = profile.phone
                _selectedTraits.value = profile.traits.toSet()
                _onboardingComplete.value = profile.isOnboarded
            }
        }
    }

    fun updateName(value: String) {
        _name.value = value
        _nameError.value = null
    }

    fun updateAge(value: String) {
        if (value.isEmpty() || value.all { it.isDigit() }) {
            _age.value = value
            _ageError.value = null
        }
    }

    fun updatePhone(value: String) {
        if (value.isEmpty() || value.all { it.isDigit() }) {
            _phone.value = value
            _phoneError.value = null
        }
    }

    fun updateOtp(value: String) {
        if (value.isEmpty() || value.all { it.isDigit() }) {
            _otp.value = value
            _otpError.value = null
        }
    }

    fun toggleTrait(trait: String) {
        val current = _selectedTraits.value.toMutableSet()
        if (current.contains(trait)) {
            current.remove(trait)
        } else {
            if (current.size < 3) {
                current.add(trait)
            }
        }
        _selectedTraits.value = current
        _traitError.value = null
    }

    fun nextStep(): Boolean {
        when (_currentStep.value) {
            0 -> {
                _currentStep.value = 1
                return true
            }
            1 -> {
                if (validateStep2()) {
                    _currentStep.value = 2
                    return true
                }
            }
            2 -> {
                if (validateStep3()) {
                    saveAndComplete()
                    return true
                }
            }
        }
        return false
    }

    fun previousStep() {
        if (_currentStep.value > 0) {
            _currentStep.value -= 1
        }
    }

    private fun validateStep2(): Boolean {
        var isValid = true

        if (_name.value.trim().isEmpty()) {
            _nameError.value = "Name cannot be empty"
            isValid = false
        } else {
            _nameError.value = null
        }

        val ageInt = _age.value.toIntOrNull()
        if (ageInt == null || ageInt <= 0 || ageInt > 120) {
            _ageError.value = "Enter a valid age (1-120)"
            isValid = false
        } else {
            _ageError.value = null
        }

        if (_phone.value.length != 10) {
            _phoneError.value = "Phone must be exactly 10 digits"
            isValid = false
        } else {
            _phoneError.value = null
        }

        if (_otp.value != "1234") {
            _otpError.value = "Incorrect OTP (Mock OTP is 1234)"
            isValid = false
        } else {
            _otpError.value = null
        }

        return isValid
    }

    private fun validateStep3(): Boolean {
        return if (_selectedTraits.value.size != 3) {
            _traitError.value = "Please select exactly 3 traits"
            false
        } else {
            _traitError.value = null
            true
        }
    }

    private fun saveAndComplete() {
        viewModelScope.launch {
            val profile = UserProfile(
                name = _name.value.trim(),
                age = _age.value.toIntOrNull() ?: 0,
                phone = _phone.value,
                traits = _selectedTraits.value.toList(),
                isOnboarded = true,
                lastSyncedAt = System.currentTimeMillis()
            )
            onboardingStore.saveUserProfile(profile)
            _onboardingComplete.value = true
        }
    }
}
