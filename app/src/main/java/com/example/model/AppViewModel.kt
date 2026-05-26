package com.example.model

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val repository = AppRepository(database)

    val allMaterials: StateFlow<List<MaterialFile>> = repository.allMaterials
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allUsers: StateFlow<List<User>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isAdminSetupComplete = MutableStateFlow<Boolean?>(null)
    val isAdminSetupComplete: StateFlow<Boolean?> = _isAdminSetupComplete

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError

    init {
        checkAdminSetup()
    }

    private fun checkAdminSetup() {
        viewModelScope.launch {
            _isAdminSetupComplete.value = repository.isAdminSetupComplete()
        }
    }

    fun completeAdminSetup(password: String) {
        viewModelScope.launch {
            repository.completeAdminSetup(password)
            _isAdminSetupComplete.value = true
            
            // Seed a valid user range
            repository.insertUser(User("11A001", "1234", isActive = true))
            repository.insertUser(User("11A002", "1234", isActive = true))
        }
    }

    fun verifyAdmin(password: String, onSuccess: () -> Unit, onError: () -> Unit) {
        viewModelScope.launch {
            if (repository.verifyAdminPassword(password)) {
                onSuccess()
            } else {
                onError()
            }
        }
    }

    fun userLogin(userId: String, pin: String) {
        viewModelScope.launch {
            _loginError.value = null
            // Check valid range format
            if (!userId.startsWith("11A") || userId.length != 6) {
                _loginError.value = "Invalid ID Format. Expected 11A001 to 11A2500"
                return@launch
            }
            
            val num = userId.substring(3).toIntOrNull()
            if (num == null || num < 1 || num > 2500) {
                _loginError.value = "ID out of valid range (11A001 - 11A2500)"
                return@launch
            }

            val user = repository.getUser(userId)
            if (user == null) {
                _loginError.value = "User ID not found or unregistered"
                return@launch
            }

            if (!user.isActive) {
                _loginError.value = "Account deactivated by Admin"
                return@launch
            }

            if (user.pin != pin) {
                _loginError.value = "Invalid PIN"
                return@launch
            }

            // Simulate Device Binding
            val mockDeviceId = "DEV_ID_555" // Simulated device ID for demo
            if (user.deviceId == null) {
                repository.bindDevice(userId, mockDeviceId)
                _currentUser.value = user.copy(deviceId = mockDeviceId)
            } else if (user.deviceId != mockDeviceId) {
                _loginError.value = "Login restricted to registered device"
                return@launch
            } else {
                _currentUser.value = user
            }
        }
    }

    fun logout() {
        _currentUser.value = null
    }

    fun addMaterial(title: String, type: String, subject: String, content: String) {
        viewModelScope.launch {
            repository.insertMaterial(
                MaterialFile(
                    id = UUID.randomUUID().toString(),
                    title = title,
                    type = type,
                    subject = subject,
                    content = content
                )
            )
        }
    }
    
    fun toggleUserStatus(user: User) {
        viewModelScope.launch {
            repository.insertUser(user.copy(isActive = !user.isActive))
        }
    }

    fun getMaterialSync(materialId: String, onResult: (MaterialFile?) -> Unit) {
        viewModelScope.launch {
            // A bit hacky, but fine for simple prototype
            onResult(allMaterials.value.find { it.id == materialId })
        }
    }
}
