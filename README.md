# GoldemTime - Aplicación para Reducir la Dependencia de TikTok

Aplicación Android desarrollada con Jetpack Compose que ayuda a los usuarios a controlar y reducir su tiempo de uso en TikTok.

## Características Principales

### ✅ Módulo de Gestión de Usuario
- Registro e inicio de sesión con correo electrónico
- Guardado de sesión
- Configuración de límites de uso diario
- Personalización según nivel de dependencia

### ✅ Módulo de Monitoreo
- Registro de tiempo de uso
- Identificación de patrones de uso
- Estadísticas diarias, semanales y mensuales

### ✅ Módulo de Intervención
- Bloqueo automático cuando se alcanza el límite
- Modo de enfoque
- Notificaciones de aviso

### ✅ Módulo de Motivación
- Visualización de progreso
- Sistema de logros y rachas
- Mensajes motivacionales
- Gestión de metas personales

## Diseño

- **Fondo:** Azul oscuro (#0D1B2A)
- **Botones:** Verde pastel (#95D5B2)
- **Tema:** Oscuro por defecto con colores suaves y motivadores

## Tecnologías Utilizadas

- **Jetpack Compose** - UI moderna y declarativa
- **Supabase** - Backend como servicio (BaaS)
- **Kotlin Coroutines** - Programación asíncrona
- **Material Design 3** - Componentes de diseño
- **Navigation Component** - Navegación entre pantallas
- **ViewModel** - Gestión de estado de la UI
- **DataStore** - Almacenamiento local de preferencias

## Configuración de Supabase

La aplicación está configurada para usar Supabase con:
- URL: `https://nxotzjuxpkhrixeatwtv.supabase.co`
- API Key: Configurada en `SupabaseClient.kt`

### Estructura de Base de Datos

Las tablas de la base de datos están basadas en el ERD proporcionado:
- `bd_tiktok_usuarios` - Usuarios
- `bd_tiktok_estadisticas_uso` - Estadísticas de uso
- `bd_tiktok_logros` - Logros disponibles
- `bd_tiktok_logros_usuario` - Logros desbloqueados por usuarios
- `bd_tiktok_actividades` - Actividades alternativas
- `bd_tiktok_actividades_usuario` - Actividades realizadas por usuarios
- `bd_tiktok_metas` - Metas de los usuarios

## Instalación

1. Clona el repositorio
2. Abre el proyecto en Android Studio
3. Sincroniza las dependencias de Gradle
4. Configura las credenciales de Supabase si es necesario
5. Ejecuta la aplicación en un dispositivo o emulador Android

## Estructura del Proyecto

```
app/
├── src/main/java/com/example/goldemtime1/
│   ├── data/
│   │   ├── SupabaseClient.kt          # Cliente de Supabase
│   │   ├── models/                     # Modelos de datos
│   │   └── repository/                 # Repositorios de datos
│   ├── ui/
│   │   ├── screens/                    # Pantallas de la aplicación
│   │   ├── theme/                      # Tema y colores
│   │   └── viewmodel/                  # ViewModels
│   ├── navigation/                     # Navegación
│   └── MainActivity.kt                 # Actividad principal
```

## Requisitos

- Android Studio Hedgehog o superior
- Min SDK: 24 (Android 7.0)
- Target SDK: 36
- Kotlin 2.0.21
- JDK 11

## Funcionalidades Implementadas

### ✅ Completadas
- Sistema de autenticación (Login/Registro)
- Dashboard principal con estadísticas
- Pantalla de estadísticas detalladas
- Sistema de logros
- Configuración de usuario
- Navegación entre pantallas
- Tema personalizado (azul oscuro + verde pastel)

### 🔄 Pendientes/Mejoras
- Integración completa con monitoreo real de TikTok (requiere permisos especiales)
- Bloqueo automático de la aplicación TikTok
- Sistema de notificaciones push
- Modo de enfoque completo
- Pantalla de actividades alternativas
- Sistema de metas personalizadas
- Compartir progreso
- Integración con Google/Apple Sign-In

## Notas de Desarrollo

- La aplicación está diseñada para ser fácil de usar y aprender en menos de 5 minutos
- El consumo de batería está optimizado para ser bajo (<5% por hora en segundo plano)
- Los datos están cifrados en tránsito mediante HTTPS
- La interfaz utiliza un lenguaje positivo y motivador

## Licencia

Este proyecto es parte de un trabajo académico para ayudar a reducir la dependencia a las redes sociales.

## Contribuciones

Este es un proyecto académico, pero las mejoras y sugerencias son bienvenidas.

