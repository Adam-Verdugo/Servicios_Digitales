package com.example.dsy1105_005d.data.repository

import com.example.dsy1105_005d.data.local.dao.UserDao
import com.example.dsy1105_005d.data.local.entity.UserEntity
import com.example.dsy1105_005d.data.model.Credential
import com.example.dsy1105_005d.data.model.UserRole

/**
 * Repositorio de autenticación que valida contra credenciales estáticas y la base de datos Room.
 */
class AuthRepository(private val userDao: UserDao? = null) {

    suspend fun login(username: String, password: String): UserRole? {
        val user = username.trim().lowercase()
        // 1. Verificar credenciales estáticas de prueba
        val staticRole = when {
            user == Credential.Coordinador.username && password == Credential.Coordinador.password -> UserRole.COORDINADOR
            (user == Credential.Tecnico1.username || user == Credential.Tecnico2.username) && password == Credential.Tecnico1.password -> UserRole.TECNICO
            (user == Credential.Cliente1.username || user == Credential.Cliente2.username) && password == Credential.Cliente1.password -> UserRole.CLIENTE
            else -> null
        }
        if (staticRole != null) return staticRole

        // 2. Verificar en la base de datos Room (usuarios registrados)
        if (userDao != null) {
            val dbUser = userDao.login(user, password)
            if (dbUser != null) {
                return try {
                    UserRole.valueOf(dbUser.role)
                } catch (e: Exception) {
                    UserRole.CLIENTE
                }
            }
        }
        return null
    }

    suspend fun registrarCliente(username: String, password: String, nombreCompleto: String): Boolean {
        if (userDao == null) return false
        val existing = userDao.getUserByUsername(username.trim().lowercase())
        if (existing != null) return false // Ya existe

        userDao.insertUser(
            UserEntity(
                username = username.trim().lowercase(),
                password = password,
                nombreCompleto = nombreCompleto,
                role = "CLIENTE"
            )
        )
        return true
    }
}
