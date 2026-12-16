Nombre del proyecto: Gestion de Servicios Digitales.

Nombres Intengrantes: Adam Verdugo, Daniel coppia.

Autenticación y registro de clientes, control por roles (COORDINADOR, TECNICO, CLIENTE), dashboard con métricas por estado, gestión y seguimiento de solicitudes con comentarios, 
administración de usuarios, integración con WhatsApp, visor/escáner QR con CameraX + ML Kit y persistencia Offline-First con Room.

Microservicios propios: Los 10 endpoints REST definidos en SolicitudApiService.kt sobre http://10.0.2.2:8080/ (RetrofitClient.kt), indicando cuáles invoca actualmente SolicitudRepository.kt.

Servicio externo: URI https://api.whatsapp.com/send?text={mensaje} utilizada mediante Intent en WhatsAppHelper.kt.


Configuración y ejecución: Requisitos (JDK 11, compileSdk 36, targetSdk 36, minSdk 24, Gradle 8.13 / AGP 8.12.3),
clonado, configuración de BASE_URL opcional, comandos gradlew de compilación/pruebas y tabla de credenciales precargadas.
