package com.example.dsy1105_005d.data.model

/**
 * Roles de usuario admitidos en el sistema según el caso DSY1105:
 * - COORDINADOR: Administrador / Coordinador (gestiona, clasifica, asigna prioridad y técnico a las solicitudes).
 * - TECNICO: Técnico ejecutor (recibe asignación, registra avances y propone solución).
 * - CLIENTE: Cliente (crea solicitudes, adjunta evidencia, consulta estado y confirma cierre).
 */
enum class UserRole {
    COORDINADOR,
    TECNICO,
    CLIENTE
}
