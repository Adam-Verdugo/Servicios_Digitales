package com.example.dsy1105_005d.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.dsy1105_005d.data.local.dao.CategoriaDao
import com.example.dsy1105_005d.data.local.dao.ComentarioDao
import com.example.dsy1105_005d.data.local.dao.SolicitudDao
import com.example.dsy1105_005d.data.local.dao.UserDao
import com.example.dsy1105_005d.data.local.entity.CategoriaEntity
import com.example.dsy1105_005d.data.local.entity.ComentarioEntity
import com.example.dsy1105_005d.data.local.entity.SolicitudEntity
import com.example.dsy1105_005d.data.local.entity.UserEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Base de datos principal para el sistema de Gestión y Seguimiento de Solicitudes (Caso DSY1105).
 * Contiene las tablas: solicitudes, comentarios, categorias, usuarios.
 */
@Database(
    entities = [
        SolicitudEntity::class,
        ComentarioEntity::class,
        CategoriaEntity::class,
        UserEntity::class
    ],
    version = 6,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun solicitudDao(): SolicitudDao
    abstract fun comentarioDao(): ComentarioDao
    abstract fun categoriaDao(): CategoriaDao
    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "solicitudes_clientes_db"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(DatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    populateDatabase(database)
                }
            }
        }

        override fun onOpen(db: SupportSQLiteDatabase) {
            super.onOpen(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val count = database.solicitudDao().getSolicitudesCount()
                        if (count == 0) {
                            populateDatabase(database)
                        }
                    } catch (e: Exception) {
                        // Ignorar si las tablas aún se están creando
                    }
                }
            }
        }

        private suspend fun populateDatabase(db: AppDatabase) {
            val categoriaDao = db.categoriaDao()
            val solicitudDao = db.solicitudDao()
            val comentarioDao = db.comentarioDao()
            val userDao = db.userDao()

            // ── Usuarios de prueba iniciales ──
            userDao.insertUser(UserEntity(username = "admin", password = "123", nombreCompleto = "Coordinador Admin", role = "COORDINADOR"))
            userDao.insertUser(UserEntity(username = "trabajador", password = "123", nombreCompleto = "Trabajador 1", role = "TECNICO"))
            userDao.insertUser(UserEntity(username = "trabajador2", password = "123", nombreCompleto = "Trabajador 2", role = "TECNICO"))
            userDao.insertUser(UserEntity(username = "cliente", password = "123", nombreCompleto = "Juan Pérez (Cliente 1)", role = "CLIENTE"))
            userDao.insertUser(UserEntity(username = "cliente2", password = "123", nombreCompleto = "Carlos Soto (Cliente 2)", role = "CLIENTE"))

            // ── Categorías de servicios digitales ──
            val cat1 = categoriaDao.insertCategoria(CategoriaEntity(nombre = "Desarrollo Web", descripcion = "Creación y diseño de sitios web y aplicaciones web"))
            categoriaDao.insertCategoria(CategoriaEntity(nombre = "Mantenimiento Web", descripcion = "Actualizaciones, respaldos y parches de seguridad"))
            val cat3 = categoriaDao.insertCategoria(CategoriaEntity(nombre = "Incidente Técnico", descripcion = "Problemas técnicos en plataformas o servidores"))
            val cat4 = categoriaDao.insertCategoria(CategoriaEntity(nombre = "Hosting & Dominios", descripcion = "Alojamiento cloud, SSL y gestión de dominios"))
            val cat5 = categoriaDao.insertCategoria(CategoriaEntity(nombre = "Marketing Digital", descripcion = "Campañas publicitarias y SEO/SEM"))
            val cat6 = categoriaDao.insertCategoria(CategoriaEntity(nombre = "Solicitud de Cambio", descripcion = "Nuevas funcionalidades o requerimientos específicos"))

            // ── Solicitudes / Tickets iniciales de demostración (Caso DSY1105) ──
            val s1Id = solicitudDao.insertSolicitud(
                SolicitudEntity(
                    codigoSeguimiento = "SOL-2023-001",
                    titulo = "Actualización de pasarela de pagos en sitio web",
                    descripcion = "Necesitamos integrar Webpay Plus en nuestra tienda online para clientes de la pyme.",
                    categoriaId = cat1,
                    categoriaNombre = "Desarrollo Web",
                    estado = "En proceso",
                    prioridad = "Alta",
                    clienteId = "cliente",
                    nombreCliente = "Juan Pérez (Cliente 1)",
                    tecnicoAsignadoId = "trabajador",
                    nombreTecnico = "Trabajador 1",
                    fechaCreacion = System.currentTimeMillis() - 172800000
                )
            )

            solicitudDao.insertSolicitud(
                SolicitudEntity(
                    codigoSeguimiento = "SOL-2023-002",
                    titulo = "Caída de correos corporativos y SSL expirado",
                    descripcion = "Nuestros clientes no pueden enviar correos y aparece error de certificado SSL en el dominio.",
                    categoriaId = cat4,
                    categoriaNombre = "Hosting & Dominios",
                    estado = "En revisión",
                    prioridad = "Alta",
                    clienteId = "cliente",
                    nombreCliente = "Juan Pérez (Cliente 1)",
                    tecnicoAsignadoId = "trabajador2",
                    nombreTecnico = "Trabajador 2",
                    fechaCreacion = System.currentTimeMillis() - 86400000
                )
            )

            solicitudDao.insertSolicitud(
                SolicitudEntity(
                    codigoSeguimiento = "SOL-2023-003",
                    titulo = "Cambio de banner principal y textos de oferta",
                    descripcion = "Favor actualizar el banner de portada con la promoción de primavera y ajustar precios.",
                    categoriaId = cat6,
                    categoriaNombre = "Solicitud de Cambio",
                    estado = "Recibida",
                    prioridad = "Baja",
                    clienteId = "cliente2",
                    nombreCliente = "Carlos Soto (Cliente 2)",
                    fechaCreacion = System.currentTimeMillis() - 3600000
                )
            )

            // ── Nuevas Solicitudes de Prueba ──
            solicitudDao.insertSolicitud(
                SolicitudEntity(
                    codigoSeguimiento = "SOL-2024-001",
                    titulo = "Optimización SEO y campañas de Google Ads",
                    descripcion = "Requerimos mejorar el posicionamiento en buscadores para nuestra pyme y configurar anuncios.",
                    categoriaId = cat5,
                    categoriaNombre = "Marketing Digital",
                    estado = "Recibida",
                    prioridad = "Media",
                    clienteId = "cliente",
                    nombreCliente = "Juan Pérez (Cliente 1)",
                    fechaCreacion = System.currentTimeMillis() - 43200000
                )
            )

            solicitudDao.insertSolicitud(
                SolicitudEntity(
                    codigoSeguimiento = "SOL-2024-002",
                    titulo = "Migración de base de datos a servidor Cloud AWS",
                    descripcion = "Necesitamos migrar la base de datos principal de la plataforma hacia Amazon RDS con respaldos diarios.",
                    categoriaId = cat4,
                    categoriaNombre = "Hosting & Dominios",
                    estado = "En proceso",
                    prioridad = "Alta",
                    clienteId = "cliente2",
                    nombreCliente = "Carlos Soto (Cliente 2)",
                    tecnicoAsignadoId = "trabajador",
                    nombreTecnico = "Trabajador 1",
                    fechaCreacion = System.currentTimeMillis() - 21600000
                )
            )

            solicitudDao.insertSolicitud(
                SolicitudEntity(
                    codigoSeguimiento = "SOL-2024-003",
                    titulo = "Auditoría de seguridad y pentesting web",
                    descripcion = "Solicitamos revisión de vulnerabilidades y pruebas de penetración en el formulario de acceso.",
                    categoriaId = cat3,
                    categoriaNombre = "Incidente Técnico",
                    estado = "Resuelta",
                    prioridad = "Baja",
                    clienteId = "cliente",
                    nombreCliente = "Juan Pérez (Cliente 1)",
                    tecnicoAsignadoId = "trabajador2",
                    nombreTecnico = "Trabajador 2",
                    fechaCreacion = System.currentTimeMillis() - 10800000
                )
            )

            // Comentarios iniciales
            comentarioDao.insertComentario(
                ComentarioEntity(
                    solicitudId = s1Id,
                    autorNombre = "Juan Pérez",
                    autorRol = "CLIENTE",
                    mensaje = "Solicitud creada vía WhatsApp con comprobante de requerimiento.",
                    estadoNuevo = "Recibida"
                )
            )
            comentarioDao.insertComentario(
                ComentarioEntity(
                    solicitudId = s1Id,
                    autorNombre = "Trabajador 1",
                    autorRol = "TECNICO",
                    mensaje = "He tomado el caso. Revisando credenciales de Webpay.",
                    estadoAnterior = "Recibida",
                    estadoNuevo = "En proceso"
                )
            )
        }
    }
}
