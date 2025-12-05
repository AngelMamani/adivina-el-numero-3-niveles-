# Adivina el Número - Juego con 3 Niveles

Aplicación móvil Android desarrollada con Kotlin y Jetpack Compose que permite a los usuarios adivinar un número en tres niveles de dificultad diferentes.

## Características

- **Tres niveles de dificultad**: Fácil, Intermedio y Difícil
- **Autenticación con Firebase**: Login con Google
- **Sistema de ranking**: Clasificación de jugadores por nivel
- **Perfil de usuario**: Configuración personalizada de nombre de usuario
- **Interfaz moderna**: Diseño con Material Design 3 y Jetpack Compose
- **Orientación bloqueada**: Modo vertical para mejor experiencia

## Tecnologías Utilizadas

- **Kotlin**: Lenguaje de programación
- **Jetpack Compose**: Framework de UI declarativa
- **Firebase Authentication**: Autenticación de usuarios
- **Firebase Firestore**: Base de datos en la nube
- **Material Design 3**: Sistema de diseño moderno

## Desarrolladores

Este proyecto fue elaborado por:
- **Ángel Mamani**
- **Alexander Carpio**
- **Germán Panduro**

## Requisitos

- Android Studio Hedgehog o superior
- Android SDK 31 o superior
- JDK 11 o superior
- Google Services configurado (google-services.json)

## Instalación

1. Clona el repositorio:
```bash
git clone https://github.com/AngelMamani/adivina-el-numero-3-niveles-.git
```

2. Abre el proyecto en Android Studio

3. Configura Firebase:
   - Agrega tu archivo `google-services.json` en `app/`

4. Sincroniza el proyecto con Gradle

5. Ejecuta la aplicación en un dispositivo o emulador

## Compilación

Para generar un APK de release:
```bash
./gradlew assembleRelease
```

El APK se generará en: `app/build/outputs/apk/release/`

## Estructura del Proyecto

```
app/
├── src/
│   └── main/
│       ├── java/com/unamad/adivinanumero/
│       │   ├── MainActivity.kt
│       │   ├── AuthManager.kt
│       │   ├── FooterComponent.kt
│       │   ├── MenuScreen.kt
│       │   ├── JuegoFacil.kt
│       │   ├── JuegoIntermedio.kt
│       │   ├── JuegoDificil.kt
│       │   ├── RankingFacil.kt
│       │   ├── RankingIntermedio.kt
│       │   ├── RankingDificil.kt
│       │   ├── ConfigScreen.kt
│       │   ├── LoginScreen.kt
│       │   ├── UsernameScreen.kt
│       │   ├── UserRepository.kt
│       │   └── RankingRepository.kt
│       └── res/
└── build.gradle.kts
```

## Licencia

Este proyecto es de uso educativo.

