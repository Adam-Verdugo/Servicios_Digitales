package com.example.dsy1105_005d.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.dsy1105_005d.data.repository.AuthRepository
import com.example.dsy1105_005d.data.model.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

open class AuthViewModel(
    private val repo: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun onUsernameChange(value: String) {
        _uiState.update { it.copy(username = value, error = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, error = null) }
    }

    fun submit(onSuccess: (username: String, role: UserRole) -> Unit) {
        viewModelScope.launch {
            val current = _uiState.value
            val usernameTrimmed = current.username.trim()

            _uiState.update { it.copy(isLoading = true, error = null) }

            val assignedRole = repo.login(usernameTrimmed, current.password)

            if (assignedRole != null) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        role = assignedRole,
                        isAuthenticated = true,
                        error = null
                    )
                }
                onSuccess(usernameTrimmed, assignedRole)
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Credenciales Inválidas. Use admin/123, trabajador/123 o cliente/123"
                    )
                }
            }
        }
    }

    fun register(username: String, password: String, nombreCompleto: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            if (username.isBlank() || password.isBlank() || nombreCompleto.isBlank()) {
                onError("Todos los campos son obligatorios")
                return@launch
            }
            val success = repo.registrarCliente(username, password, nombreCompleto)
            if (success) {
                onSuccess()
            } else {
                onError("El nombre de usuario ya está registrado")
            }
        }
    }

    fun logout() {
        _uiState.value = AuthUiState()
    }

    class Factory(private val repo: AuthRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AuthViewModel(repo) as T
        }
    }
}
