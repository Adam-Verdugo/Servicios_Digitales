package com.example.dsy1105_005d

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.dsy1105_005d.data.local.AppDatabase
import com.example.dsy1105_005d.data.local.dao.SolicitudDao
import com.example.dsy1105_005d.data.local.entity.SolicitudEntity
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SolicitudDaoTest {
    private lateinit var db: AppDatabase
    private lateinit var solicitudDao: SolicitudDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        solicitudDao = db.solicitudDao()
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun crearNuevoServicioYSolicitud() = runBlocking {
        val nuevaSolicitud = SolicitudEntity(
            codigoSeguimiento = "SOL-TEST-001",
            titulo = "Instalación de Red Wi-Fi Corporativa",
            descripcion = "Configurar puntos de acceso en oficinas centrales.",
            categoriaId = 1L,
            categoriaNombre = "Redes y Conectividad",
            estado = "Recibida",
            prioridad = "Alta",
            clienteId = "cliente1",
            nombreCliente = "Empresa Demo SpA"
        )

        val insertedId = solicitudDao.insertSolicitud(nuevaSolicitud)
        assertTrue(insertedId > 0)

        val retrieved = solicitudDao.getSolicitudByCodigo("SOL-TEST-001")
        assertNotNull(retrieved)
        assertEquals("Instalación de Red Wi-Fi Corporativa", retrieved?.titulo)
        assertEquals("Alta", retrieved?.prioridad)
        assertEquals("Empresa Demo SpA", retrieved?.nombreCliente)
        assertEquals("Recibida", retrieved?.estado)
    }
}
