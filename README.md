# Kotlin Fundamentals - KMP Project

[![Kotlin Multiplatform](https://img.shields.io/badge/Kotlin-Multiplatform-blue?logo=kotlin)](https://kotlinlang.org/docs/multiplatform.html)
[![Compose Multiplatform](https://img.shields.io/badge/Compose-Multiplatform-purple?logo=jetpackcompose)](https://github.com/JetBrains/compose-multiplatform)
[![Platform Android](https://img.shields.io/badge/Platform-Android-green?logo=android)](https://developer.android.com/)
[![Platform iOS](https://img.shields.io/badge/Platform-iOS-black?logo=apple)](https://developer.apple.com/ios/)

Este es un proyecto educativo de **Kotlin Multiplatform (KMP)** desarrollado como parte del taller práctico de la materia **Aplicaciones Móviles (GR2)** de la **Escuela Politécnica Nacional**. 

El proyecto demuestra la integración de interfaces de usuario unificadas con **Compose Multiplatform** y la resolución de comportamientos nativos específicos de cada sistema operativo (Android y iOS), estructurando cuatro módulos fundamentales: **CRUD con base de datos dual**, **Consumo REST (Ktor)**, **Seguridad Local Multicapa** e **Intents Nativos (Comunicación Inter-App)**.

---

## 🛠️ Arquitectura y Estructura del Proyecto

El repositorio está organizado siguiendo los estándares de Kotlin Multiplatform para compartir lógica y UI de forma óptima:

- `shared/commonMain`: Código Kotlin y Compose Multiplatform común para Android y iOS.
  - `ui/`: Definición de vistas (screens) y componentes comunes.
  - `repository/` & `model/`: Capa de datos abstracta y lógica de negocio.
  - `network/`: Cliente REST común usando Ktor.
  - `security/`: Abstracciones y Enums para almacenamiento seguro.
- `shared/androidMain`: Código específico de plataforma para Android (e.g., conversión nativa de bitmaps, storage nativo).
- `shared/iosMain`: Código específico de plataforma para iOS (e.g., stubs de almacenamiento, procesamiento gráfico con Skia).
- `composeApp/`: Aplicación compilada para Android (contiene `MainActivity.kt` y la configuración de `AndroidManifest.xml`).
- `iosApp/`: Punto de entrada nativo en Swift para iOS que consume el framework compartido.

```mermaid
graph TD
    subgraph Capa de Presentación [shared/commonMain/ui]
        AppUI[App.kt / Navegación]
        CRUD[IntentsScreen / RestScreen / SecretsScreen]
    end

    subgraph Lógica de Negocio y Datos [shared/commonMain]
        DualRepo[DualTaskRepository]
        PostVM[PostViewModel]
        SecStorage[SecurityStorage Interface]
    end

    subgraph Módulo Android [composeApp & androidMain]
        Activity[MainActivity.kt]
        AndIntents[Intent Filters / Outgoing Intents]
        AndSec[AndroidSecurityStorage: DataStore, EncryptedPrefs]
        BitmapAnd[BitmapFactory: actual byteArrayToImageBitmap]
    end

    subgraph Módulo iOS [iosApp & iosMain]
        IosVC[MainViewController.kt / iosApp]
        IosSec[IosSecurityStorage: stub]
        BitmapIos[Skia Image: actual byteArrayToImageBitmap]
    end

    AppUI --> CRUD
    CRUD --> DualRepo
    CRUD --> PostVM
    CRUD --> SecStorage

    DualRepo -->|SQLDelight / JSON| LocalFiles[tasks.db / tasks_nosql.json]
    PostVM -->|Ktor Client| RestAPI[JSON REST API]

    Activity -->|Inyecta dependencias nativas| AppUI
    AndSec -.->|Implementa| SecStorage
    IosSec -.->|Implementa| SecStorage
    BitmapAnd -.->|Implementa expect| AppUI
    BitmapIos -.->|Implementa expect| AppUI
```

---

## 🚀 Módulos del Proyecto

### 1. 🗄️ Módulo CRUD (Persistencia Dual)
Ofrece un sistema de gestión de tareas local con soporte para dos motores de persistencia diferentes que se pueden intercambiar en tiempo de ejecución:
- **SQLite (Relacional):** Implementado mediante **SQLDelight**, generando el esquema `AppDatabase` de forma estática y utilizando drivers nativos (`AndroidSqliteDriver` / `NativeSqliteDriver`).
- **NoSQL (Documental):** Implementado con **KStore**, persistiendo colecciones serializadas en un archivo JSON local (`tasks_nosql.json`).
- **Intercambiador en Caliente:** Un switch en la UI invoca `switchDatabase()` en el repositorio `DualTaskRepository`, alterando instantáneamente la fuente de datos en memoria para las operaciones CRUD sin interrumpir la experiencia.

### 2. 🌐 Módulo REST (Consumo de API Externa)
Permite interactuar de forma asíncrona con una API web externa:
- **Cliente Ktor:** Configurado con negociación de contenido JSON (`kotlinx.serialization`).
- **Gestión de Estado:** A través de `PostViewModel` que administra los estados de la petición (cargando, éxito, error) y emite notificaciones a la UI (`UpdateSuccess`) al actualizar posts.

### 3. 🔒 Módulo Seguridad (Almacenamiento Seguro)
Demuestra el manejo de datos sensibles en el dispositivo. En Android, soporta tres mecanismos de almacenamiento:
- **SharedPreferences:** Persistencia clave-valor estándar.
- **Preferences DataStore:** Persistencia asíncrona no bloqueante basada en flujos (`Flow`).
- **EncryptedSharedPreferences:** Cifrado simétrico de claves y valores usando el esquema AES256 a través de Jetpack Security (`androidx.security.crypto.MasterKey`).
En iOS, cuenta con una implementación puente para expandir en el futuro mediante Keychain o NSUserDefaults.

### 4. 📲 Módulo Intents (Comunicación Inter-App)
Permite a la aplicación interactuar con el sistema operativo Android y con otras aplicaciones en el dispositivo:
- **Acciones Salientes (Delegación):**
  - *Llamador:* Abre el marcador telefónico cargado con un número de teléfono usando `Intent.ACTION_DIAL`.
  - *Cámara:* Dispara la cámara usando la API moderna de Jetpack `registerForActivityResult(ActivityResultContracts.TakePicturePreview())`, capturando y renderizando la miniatura resultante.
- **Acciones Entrantes (Recepción/Compartición):**
  - La aplicación actúa como receptora de información compartida desde el exterior mediante filtros de intent en `AndroidManifest.xml` para tipos mime `text/plain` y `image/*`.
  - Procesa los intents entrantes de forma robusta tanto en frío (`onCreate()`) como en caliente con la app abierta en segundo plano (`onNewIntent(intent)`), evitando pérdidas de datos o reinicios no deseados del estado.
  - **Expect/Actual Gráfico:** Convierte de forma multiplataforma un flujo plano de bytes (`ByteArray`) a un `ImageBitmap` renderizable en Compose, usando `BitmapFactory.decodeByteArray` en Android e `Image.makeFromEncoded` (Skia) en iOS.

---

## 🛠️ Tecnologías Utilizadas

- **Kotlin:** v2.4.0
- **Compose Multiplatform:** v1.11.0
- **SQLDelight:** v2.3.2 (SQLite relacional)
- **KStore:** v1.0.0 (NoSQL JSON serializado)
- **Ktor Client:** v3.5.0 (Peticiones HTTP y serialización JSON)
- **Jetpack Security Crypto & DataStore:** v1.1.0 / v1.2.1 (Persistencia segura en Android)
- **Coroutines:** v1.11.0 (Concurrencia asíncrona y estructurada)

---

## 💻 Construcción y Ejecución

### Requisitos Previos
- **Android Studio** Ladybug o superior instalado.
- **JDK 17** o superior configurado.
- **Xcode** (únicamente si vas a compilar y ejecutar para iOS en un entorno macOS).

### 🤖 Ejecución en Android
Puedes usar la configuración de ejecución predeterminada desde Android Studio o ejecutar a través del terminal desde la raíz del proyecto:

```bash
# En Windows (PowerShell/Cmd)
.\gradlew.bat :composeApp:assembleDebug

# En macOS/Linux (Bash/Zsh)
./gradlew :composeApp:assembleDebug
```

Una vez compilado, puedes instalar el archivo APK generado en un emulador o dispositivo físico conectado.

### 🍎 Ejecución en iOS
Abre el directorio `/iosApp` en Xcode y ejecuta el proyecto directamente desde allí hacia un Simulador de iOS o dispositivo físico compatible.

---

## 🎓 Información Académica

- **Institución:** Escuela Politécnica Nacional
- **Facultad:** Facultad de Ingeniería de Sistemas
- **Materia:** Aplicaciones Móviles (GR2)
- **Estudiante:** Ángel Sebastián Pastaz Quishpe
- **Semestre:** 2026-A

---
*Este proyecto fue estructurado y verificado en cumplimiento con las directrices académicas del Taller Práctico sobre Intents Nativos y Fundamentos de Kotlin Multiplatform.*