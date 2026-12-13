package com.example.dsy1105_005d.ui.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

object WhatsAppHelper {
    /**
     * Construye el mensaje estructurado de WhatsApp que incluye el código de seguimiento,
     * título, categoría y detalles de la solicitud.
     */
    fun construirMensajeWhatsApp(codigoSeguimiento: String, titulo: String, categoria: String, descripcion: String): String {
        return """
            *Nueva Solicitud de Servicio / Ticket*
            🎫 *Código:* $codigoSeguimiento
            📌 *Título:* $titulo
            📂 *Categoría:* $categoria
            📝 *Descripción:* $descripcion
            
            _Enviado desde App Servicios Digitales - Seguimiento de Solicitudes (Caso DSY1105)_
        """.trimIndent()
    }

    /**
     * Abre WhatsApp con un mensaje estructurado que incluye el código de seguimiento,
     * título y detalles de la solicitud del cliente.
     */
    fun compartirSolicitudWhatsApp(context: Context, codigoSeguimiento: String, titulo: String, categoria: String, descripcion: String) {
        val mensaje = construirMensajeWhatsApp(codigoSeguimiento, titulo, categoria, descripcion)

        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse("https://api.whatsapp.com/send?text=${Uri.encode(mensaje)}")
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            try {
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, mensaje)
                    setPackage("com.whatsapp")
                }
                context.startActivity(sendIntent)
            } catch (ex: Exception) {
                Toast.makeText(context, "No se pudo abrir WhatsApp. Código de seguimiento: $codigoSeguimiento", Toast.LENGTH_LONG).show()
            }
        }
    }
}
