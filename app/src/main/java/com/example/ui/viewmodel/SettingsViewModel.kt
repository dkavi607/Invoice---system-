package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.BusinessProfile
import com.example.data.model.UserAccount
import com.example.data.repository.InvoiceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(private val repository: InvoiceRepository) : ViewModel() {

    val businessProfile: StateFlow<BusinessProfile?> = repository.businessProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val users: StateFlow<List<UserAccount>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    fun updateProfile(profile: BusinessProfile, onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.saveBusinessProfile(profile)
            _statusMessage.value = "Business profile saved successfully"
            onComplete()
        }
    }

    fun saveUser(user: UserAccount, onComplete: () -> Unit) {
        viewModelScope.launch {
            if (user.id == 0L) {
                repository.insertUser(user)
            } else {
                repository.updateUser(user)
            }
            _statusMessage.value = "User saved"
            onComplete()
        }
    }

    fun deleteUser(userId: Long, onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.deleteUser(userId)
            _statusMessage.value = "User removed"
            onComplete()
        }
    }

    fun deleteAllData(onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.clearAllData()
            _statusMessage.value = "All invoice, customer, product, and financial records cleared"
            onComplete()
        }
    }

    fun resetToDemoData(onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.resetToSampleData()
            _statusMessage.value = "Sample Sri Lankan business data restored"
            onComplete()
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    class Factory(private val repository: InvoiceRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SettingsViewModel(repository) as T
        }
    }
}
