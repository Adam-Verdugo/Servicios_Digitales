package com.example.dsy1105_005d

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.dsy1105_005d.ui.util.WhatsAppHelper
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WhatsAppHelperTest {

    @Test
    fun testConstruirMensajeWhatsAppContieneDetallesCorrectos() {
        val codigo = "SOL-2024-999"
        val titulo = "Soporte Técnico Impresora"
        val categoria = "Incidente Técnico"
        val descripcion = "Impresora principal no enciende."

        val mensaje = WhatsAppHelper.construirMensajeWhatsApp(codigo, titulo, categoria, descripcion)

        assertNotNull(mensaje)
        assertTrue(mensaje.contains(codigo))
        assertTrue(mensaje.contains(titulo))
        assertTrue(mensaje.contains(categoria))
        assertTrue(mensaje.contains(descripcion))
        assertTrue(mensaje.contains("Nueva Solicitud de Servicio / Ticket"))
        assertTrue(mensaje.contains("Caso DSY1105"))
    }
}
