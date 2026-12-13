package com.example.dsy1105_005d

import android.app.Application
import com.example.dsy1105_005d.data.local.AppDatabase
import com.example.dsy1105_005d.data.repository.SolicitudRepository

/**
 * Clase Application personalizada para el Caso DSY1105.
 */
class
App : Application() {

    val database: AppDatabase by lazy { AppDatabase.getDatabase(this) }
    val repository: SolicitudRepository by lazy {
        SolicitudRepository(
            database.solicitudDao(),
            database.comentarioDao(),
            database.categoriaDao()
        )
    }

    companion object {
        lateinit var instance: App
            private set
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }
}
