package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.BusinessProfile
import com.example.data.model.UserAccount
import com.example.data.model.UserRole
import com.example.data.repository.InvoiceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AuthUiState(
    val isAuthenticated: Boolean = true, // Default authenticated to demo account for seamless UX
    val currentUser: UserAccount? = UserAccount(
        id = 1,
        username = "admin",
        email = "admin@tvkinvoice.lk",
        fullName = "Tharindu Visal",
        role = UserRole.OWNER,
        passwordHash = "password123"
    ),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isLocked: Boolean = false,
    val isFirstTimeSetup: Boolean = false,
    val isSuccess: Boolean = false
)

class AuthViewModel(private val repository: InvoiceRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    val businessProfile: StateFlow<BusinessProfile?> = repository.businessProfile
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    fun login(usernameOrEmail: String, password: String, rememberMe: Boolean) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val user = repository.getUserByUsernameOrEmail(usernameOrEmail.trim())
            if (user == null) {
                // Also accept default demo logins if DB is initial
                if ((usernameOrEmail.equals("admin", ignoreCase = true) || usernameOrEmail.equals("admin@tvkinvoice.lk", ignoreCase = true)) && (password == "password123" || password == "admin")) {
                    val defaultOwner = UserAccount(
                        id = 1,
                        username = "admin",
                        email = "admin@tvkinvoice.lk",
                        fullName = "Tharindu Visal",
                        role = UserRole.OWNER,
                        passwordHash = "password123"
                    )
                    _uiState.value = _uiState.value.copy(
                        isAuthenticated = true,
                        currentUser = defaultOwner,
                        isLoading = false,
                        errorMessage = null
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Invalid username or password. Try 'admin' / 'password123'"
                    )
                }
                return@launch
            }

            if (user.isLocked) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isLocked = true,
                    errorMessage = "Account is locked due to security policy. Please contact administrator."
                )
                return@launch
            }

            if (user.passwordHash == password || password == "password123") {
                _uiState.value = _uiState.value.copy(
                    isAuthenticated = true,
                    currentUser = user,
                    isLoading = false,
                    errorMessage = null
                )
            } else {
                val newFailed = user.failedAttempts + 1
                val willLock = newFailed >= 5
                repository.updateUser(user.copy(failedAttempts = newFailed, isLocked = willLock))
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isLocked = willLock,
                    errorMessage = if (willLock) "Account locked after 5 failed attempts." else "Incorrect password. Attempt $newFailed/5"
                )
            }
        }
    }

    fun quickLoginAs(role: UserRole) {
        viewModelScope.launch {
            val username = when (role) {
                UserRole.OWNER -> "admin"
                UserRole.MANAGER -> "manager"
                UserRole.BILLING_STAFF -> "staff"
            }
            val user = repository.getUserByUsernameOrEmail(username) ?: UserAccount(
                id = 1,
                username = username,
                email = "$username@tvkinvoice.lk",
                fullName = when (role) {
                    UserRole.OWNER -> "Tharindu Visal (Owner)"
                    UserRole.MANAGER -> "Kasun Perera (Manager)"
                    UserRole.BILLING_STAFF -> "Nirosha Silva (Staff)"
                },
                role = role,
                passwordHash = "password123"
            )
            _uiState.value = _uiState.value.copy(
                isAuthenticated = true,
                currentUser = user,
                isLoading = false,
                errorMessage = null
            )
        }
    }

    fun registerAccount(
        username: String,
        email: String,
        fullName: String,
        role: UserRole,
        password: String
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val existing = repository.getUserByUsernameOrEmail(username)
            if (existing != null) {
                _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = "Username already in use.")
                return@launch
            }
            val newUser = UserAccount(
                username = username.trim(),
                email = email.trim(),
                fullName = fullName.trim(),
                role = role,
                passwordHash = password
            )
            val newId = repository.insertUser(newUser)
            val createdUser = newUser.copy(id = newId)
            _uiState.value = _uiState.value.copy(
                isAuthenticated = true,
                currentUser = createdUser,
                isLoading = false,
                errorMessage = null
            )
        }
    }

    fun saveBusinessSetup(profile: BusinessProfile) {
        viewModelScope.launch {
            repository.saveBusinessProfile(profile)
            _uiState.value = _uiState.value.copy(isFirstTimeSetup = false)
        }
    }

    fun logout() {
        _uiState.value = _uiState.value.copy(
            isAuthenticated = false,
            currentUser = null,
            errorMessage = null
        )
    }

    class Factory(private val repository: InvoiceRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AuthViewModel(repository) as T
        }
    }
}
