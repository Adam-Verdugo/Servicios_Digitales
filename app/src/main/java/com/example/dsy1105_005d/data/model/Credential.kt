package com.example.dsy1105_005d.data.model

/**
 * Credenciales para autenticación con asignación de rol (Caso DSY1105).
 */
data class Credential(
    val username: String,
    val password: String,
    val role: UserRole
) {
    companion object {
        val Coordinador = Credential(username = "admin", password = "123", role = UserRole.COORDINADOR)
        val Tecnico1 = Credential(username = "trabajador", password = "123", role = UserRole.TECNICO)
        val Tecnico2 = Credential(username = "trabajador2", password = "123", role = UserRole.TECNICO)
        val Cliente1 = Credential(username = "cliente", password = "123", role = UserRole.CLIENTE)
        val Cliente2 = Credential(username = "cliente2", password = "123", role = UserRole.CLIENTE)
    }
}
