# CLAUDE.md

App Android de catálogo de productos con carrito para el Android Developer Challenge de Conexa.
Consume la [FakeStore API](https://fakestoreapi.com). Entrega: lunes 14/12/2026.

## Reglas de trabajo

- Escribir en español (código en inglés, comentarios y docs en español).
- **Consultar siempre antes de tomar una decisión** técnica o de producto. Si hay ambigüedad sobre qué skill usar, preguntar.
- Explicar el código nuevo con su equivalente en Flutter (BLoC/Cubit, Dio, get_it, sqflite, GoRouter, etc.).
- Un branch y un PR por paso del cronograma, con commits convencionales (`feat:`, `fix:`, `test:`, `chore:`, `docs:`, `ci:`). Se mergea con el CI en verde.
- AI-LOG: se registra en un doc aparte (no en el repo) con el contexto de cada decisión, interacción y error de la IA.
  Al final del proyecto se eligen las mejores entradas y recién ahí se crea `AI-LOG.md`.
- No se puede compilar Android desde el entorno de Claude: el CI de GitHub Actions y Android Studio son la verificación.

## Arquitectura

Clean Architecture + MVVM con flujo unidireccional. Un solo módulo `app`, paquetes por capa:

```
com.ezequielsalagoity.conexashop
├─ data/      remote (Retrofit + DTOs), local (Room, DataStore), repository (implementaciones)
├─ domain/    model, repository (interfaces), usecase — sin imports de data, ui ni Android
├─ ui/        catalog, cart, settings, components, navigation, theme
└─ di/        módulos de Hilt
```

- `domain` define las interfaces de repositorio; `data` las implementa (inversión de dependencias).
- Un use case por operación, con `operator fun invoke`. Los ViewModels dependen solo de use cases.
- Cada pantalla: `XxxRoute` (con ViewModel) + `XxxScreen` sin estado, un `UiState` inmutable expuesto como `StateFlow`.
- Errores: `DataError` sealed (`Network`, `Server`, `Unknown`) del repositorio al ViewModel.
- Precios: USD como `BigDecimal` en modelo y Room; `PriceConverter` de dominio convierte a ARS (cotización fija
  en `BuildConfig`, redondeo `HALF_EVEN` a 2 decimales); la UI solo formatea con locale `es-AR`.

## Decisiones principales

| Tema | Decisión |
| --- | --- |
| Navegación | Navigation Compose 2.x con rutas `@Serializable`: catálogo, carrito, ajustes |
| Caché del catálogo | Solo red hasta el paso 7; después Room como fuente de verdad |
| Tests | Fakes para ViewModels, MockK para repositorios, tests de todos los use cases, Turbine para Flows. Test de UI de Compose con Robolectric |
| UI | Grilla adaptativa (`GridCells.Adaptive`), tema claro/oscuro propio (sin dynamic color) con selector, es/en con selector de idioma por app, pantalla Ajustes. Sin trabajo de accesibilidad |
| Opcionales | Ordenar (A-Z, Z-A, precio ↑↓), vaciar carrito con confirmación |
| Calidad | ktlint (`android_studio`) + detekt 2.0.0-alpha.7 (único compatible con AGP 9), CI en cada PR |
| Release | APK con R8 firmado con clave debug como artefacto del CI y GitHub Release `v1.0` |

## Skills

- `android-development` (dpconde): estructura, capas, Hilt, Room. Sus templates traen versiones viejas: no copiar versiones.
- Skills de chrisbanes (`compose-*`, `kotlin-concurrency-and-flow`, `kotlin-control-flow`, `kotlin-api-design`): Compose y Flow.
- `kotlin-specialist`: Kotlin idiomático.
- Si dos skills se contradicen, consultar.

## Toolchain

AGP 9.5.3 (Kotlin integrado, no aplicar `kotlin-android`), Kotlin 2.4.21, KSP 2.3.15, Gradle 9.9.3, JDK 25 para el daemon,
compileSdk/targetSdk 37, minSdk 26. Versiones en `gradle/libs.versions.toml`.

## Comandos

```bash
./gradlew ktlintCheck      # formato (ktlintFormat para corregir)
./gradlew detekt           # análisis estático
./gradlew lintDebug        # Android Lint
./gradlew testDebugUnitTest
./gradlew assembleDebug
```
