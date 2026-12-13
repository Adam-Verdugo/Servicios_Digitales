package com.example.dsy1105_005d.ui.login

import com.example.dsy1105_005d.data.model.UserRole

/**
 * Estado inmutable de autenticación expuesto como StateFlow.
 * Almacena credenciales en edición, estado de carga, errores y el [UserRole] activo.
 */
data class AuthUiState(
    val username: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val role: UserRole? = null,
    val isAuthenticated: Boolean = false
)