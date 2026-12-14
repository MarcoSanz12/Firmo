# Firmo

App para firmar documentos PDF dibujando la firma, hecha con **Compose Multiplatform** para Android, iOS y escritorio.

## Estructura

| Módulo | Qué contiene |
| --- | --- |
| `shared/` | Código común (UI en Compose, tema y lógica). `commonMain` para todas las plataformas, y `androidMain`, `iosMain` y `jvmMain` para lo específico de cada una. |
| `androidApp/` | App Android: `MainActivity`, manifiesto y recursos. |
| `desktopApp/` | App de escritorio (JVM): `main.kt`. |
| `iosApp/` | Proyecto de Xcode. Integra el framework `Shared` generado por Gradle. |

## Cómo ejecutarlo

- **Android:** `./gradlew :androidApp:assembleDebug` o la configuración `androidApp` en Android Studio.
- **Escritorio:** `./gradlew :desktopApp:run`
- **iOS:** abre `iosApp/iosApp.xcodeproj` en Xcode y ejecútalo en un simulador. Para usar un dispositivo físico, pon tu `TEAM_ID` en `iosApp/Configuration/Config.xcconfig`.
- **Tests comunes:** `./gradlew :shared:jvmTest`
