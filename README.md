# ConexaShop

[![CI](https://github.com/EzequielSalagoity/conexa-shop-challenge/actions/workflows/ci.yml/badge.svg)](https://github.com/EzequielSalagoity/conexa-shop-challenge/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/EzequielSalagoity/conexa-shop-challenge)](https://github.com/EzequielSalagoity/conexa-shop-challenge/releases/latest)

App Android de catálogo de productos con carrito, hecha en Kotlin y Jetpack Compose para el Android Developer
Challenge de Conexa. Consume la [FakeStore API](https://fakestoreapi.com), muestra los precios en pesos argentinos,
guarda el carrito en el dispositivo y sigue funcionando sin conexión con el último catálogo descargado.

<p align="center">
  <img src="docs/demo.gif" width="300" alt="Demo de la app: splash, catálogo, búsqueda, filtros y carrito">
</p>

| Catálogo | Modo oscuro | Búsqueda y filtro |
| :---: | :---: | :---: |
| <img src="docs/screenshots/catalogo.png" width="240" alt="Catálogo en tema claro"> | <img src="docs/screenshots/catalogo-oscuro.png" width="240" alt="Catálogo en tema oscuro"> | <img src="docs/screenshots/filtros.png" width="240" alt="Búsqueda con filtro de categoría"> |
| **Carrito** | **Ajustes** | **Sin conexión** |
| <img src="docs/screenshots/carrito.png" width="240" alt="Carrito con totales"> | <img src="docs/screenshots/ajustes.png" width="240" alt="Ajustes de tema e idioma"> | <img src="docs/screenshots/sin-conexion.png" width="240" alt="Catálogo guardado con aviso de sin conexión"> |

## Contenido

- [Funcionalidades](#funcionalidades)
- [Tecnologías](#tecnologías)
- [Cómo levantar el proyecto](#cómo-levantar-el-proyecto)
- [Arquitectura](#arquitectura)
- [Decisiones principales](#decisiones-principales)
- [Tests y calidad](#tests-y-calidad)
- [CI y release](#ci-y-release)
- [Mejoras futuras](#mejoras-futuras)
- [Uso de IA](#uso-de-ia)

## Funcionalidades

Las marcadas con **(plus)** son opcionales del enunciado y las marcadas con **(extra)** no estaban pedidas.

### Catálogo

- Grilla de productos con foto, título, precio en pesos argentinos (2 decimales) y botón **Agregar**. Cuando el
  producto ya está en el carrito, el botón pasa a ser un contador con **−** y **+**.
- Búsqueda por título en el listado, con botón para limpiarla.
- Filtro por categoría con chips; las categorías salen de los productos descargados.
- **(plus)** Ordenar por nombre (A-Z, Z-A) o por precio (menor a mayor y al revés), además del orden original.
- Badge en el ícono del carrito con la cantidad total de unidades.
- Estados de pantalla: carga, error con **Reintentar** (distingue sin conexión, servidor caído y error desconocido),
  catálogo vacío y búsqueda sin resultados.
- **(extra)** Grilla adaptativa (`GridCells.Adaptive`): suma columnas en tablets y en horizontal.
- **(extra)** El teclado se cierra al tocar fuera del buscador o al scrollear la grilla.

### Carrito

- Lista de productos con precio unitario, cantidad, subtotal y controles para sumar, restar y eliminar.
- Cantidad total de unidades e importe total en pesos, fijos abajo.
- Persistencia local con Room: el carrito sigue ahí al cerrar y volver a abrir la app.
- **(plus)** Vaciar el carrito, con diálogo de confirmación.
- Estado vacío con mensaje.

### Funcionamiento sin conexión **(plus)**

El catálogo se guarda en Room cada vez que se descarga, y la pantalla siempre lee de la base:

- **Con catálogo guardado y sin red:** se muestran los productos guardados y un snackbar avisa que no se pudo
  actualizar, con **Reintentar**. Se puede buscar, filtrar, ordenar y usar el carrito normalmente.
- **Primera apertura sin red (sin nada guardado):** pantalla de error con **Reintentar**.
- **Al volver la conexión:** Reintentar, o volver a la app, descarga el catálogo nuevo y la grilla se actualiza sola.

Las imágenes las cachea Coil en disco, así que las que ya se vieron también se muestran sin red.

### Ajustes, temas e idiomas

- **(plus)** Tema claro y oscuro con paleta propia (índigo, sin dynamic color). En **Ajustes** se elige Sistema,
  Claro u Oscuro y la elección se guarda con DataStore.
- **(plus)** Español e inglés. En **Ajustes** se elige Sistema, Español o English; usa los idiomas por app de
  Android 13+ y también funciona en versiones anteriores. El cambio se aplica al instante, sin reiniciar la pantalla.
- **(extra)** Pantalla de **Ajustes** accesible desde el engranaje del catálogo.

### Otros extras

- **(extra)** Ícono adaptativo propio, con capa monocromática para los íconos temáticos de Android 13+.
- **(extra)** Splash con la SplashScreen API: muestra el ícono hasta que se carga el tema guardado, así la app no
  arranca con el tema equivocado.
- **(extra)** Transición de deslizamiento horizontal entre pantallas.
- **(plus)** CI en cada PR y **(extra)** release automático con APK firmado (ver [CI y release](#ci-y-release)).

## Tecnologías

| Área | Librerías |
| --- | --- |
| Lenguaje y build | Kotlin 2.4, AGP 9.5 (Kotlin integrado), Gradle 9.9 con version catalog, KSP |
| UI | Jetpack Compose (BOM 2026.12), Material 3, Coil 3 para imágenes |
| Navegación | Navigation Compose 2.10 con rutas `@Serializable` |
| Asincronía | Coroutines y Flow (`StateFlow`, `combine`, `stateIn`) |
| Red | Retrofit 3, OkHttp 5 con logging interceptor, kotlinx.serialization |
| Persistencia | Room 2.8 (catálogo y carrito), DataStore Preferences (tema) |
| Inyección de dependencias | Hilt |
| Idioma y splash | AppCompat (idiomas por app), core-splashscreen |
| Tests | JUnit 4, MockK, Turbine, kotlinx-coroutines-test, Robolectric con Compose UI Test |
| Calidad | ktlint, detekt, Android Lint |
| CI/CD | GitHub Actions, R8 |

Requisitos: minSdk 26 (Android 8.0), targetSdk y compileSdk 37.

## Cómo levantar el proyecto

### Instalar el APK

Descargar `conexa-shop-v1.0.apk` desde el [último release](https://github.com/EzequielSalagoity/conexa-shop-challenge/releases/latest)
e instalarlo en un dispositivo con Android 8.0 o superior (hay que permitir instalar apps de orígenes desconocidos).

### Compilar desde el código

Requisitos:

- Android Studio con soporte para AGP 9.5.
- JDK 25 para el daemon de Gradle (Android Studio lo puede descargar desde *Settings → Build Tools → Gradle*).
- Android SDK 37.

```bash
git clone https://github.com/EzequielSalagoity/conexa-shop-challenge.git
cd conexa-shop-challenge
./gradlew installDebug       # compila e instala en el dispositivo o emulador conectado
```

No hace falta ninguna API key. La URL de la API y la cotización del dólar están en `BuildConfig`
(`app/build.gradle.kts`).

### Comandos útiles

```bash
./gradlew ktlintCheck          # formato (ktlintFormat para corregir)
./gradlew detekt               # análisis estático
./gradlew lintDebug            # Android Lint
./gradlew testDebugUnitTest    # tests unitarios y de UI (Robolectric)
./gradlew assembleRelease      # APK con R8, firmado con la clave debug
```

## Arquitectura

Clean Architecture + MVVM con flujo unidireccional de datos (UDF), en un solo módulo `app` con paquetes por capa.

### Capas y dependencias

Las flechas indican "depende de". `domain` es Kotlin puro: no conoce Android, Room, Retrofit ni Compose. `data`
implementa las interfaces que define `domain` (inversión de dependencias) y Hilt conecta cada interfaz con su
implementación.

```mermaid
flowchart LR
    subgraph ui["ui"]
        Screen["XxxScreen<br/>(Compose, sin estado)"]
        VM["XxxViewModel<br/>StateFlow#lt;UiState#gt;"]
    end
    subgraph domain["domain (Kotlin puro)"]
        UC["Use cases<br/>operator fun invoke"]
        RepoI["Interfaces de repositorio"]
        Model["Modelos<br/>Product, CartItem, DataResult"]
    end
    subgraph data["data"]
        RepoImpl["RepositoryImpl"]
        Room[("Room<br/>products, cart_items")]
        DataStore[("DataStore<br/>tema")]
        Api["Retrofit<br/>FakeStore API"]
    end
    DI["di (Hilt)"]

    Screen --> VM
    VM --> UC
    UC --> RepoI
    UC --> Model
    RepoImpl -. implementa .-> RepoI
    RepoImpl --> Room
    RepoImpl --> DataStore
    RepoImpl --> Api
    DI -. "@Binds" .-> RepoImpl
```

### Flujo unidireccional

La pantalla solo dibuja un `UiState` inmutable y avisa eventos; el ViewModel decide. Los datos vuelven siempre como
`Flow`, así que un cambio en Room (por ejemplo, agregar al carrito) llega solo a todas las pantallas que lo observan.

```mermaid
sequenceDiagram
    participant S as CatalogScreen
    participant VM as CatalogViewModel
    participant UC as AddToCartUseCase
    participant R as CartRepository
    participant DB as Room

    S->>VM: onAddToCart(id)
    VM->>UC: invoke(product)
    UC->>R: addProduct(product)
    R->>DB: addOrIncrement() en una transacción
    DB-->>R: Flow#lt;List#lt;CartItemEntity#gt;#gt; emite
    R-->>VM: Flow#lt;List#lt;CartItem#gt;#gt;
    VM-->>S: StateFlow#lt;CatalogUiState#gt; (cantidad y badge)
```

### Catálogo offline-first

Room es la fuente de verdad. La pantalla observa la base y, en paralelo, se pide a la API una versión nueva que
reemplaza la guardada. Si la red falla y hay catálogo guardado, se muestran los productos con un aviso y Reintentar;
sin catálogo guardado se muestra el error a pantalla completa.

```mermaid
sequenceDiagram
    participant VM as CatalogViewModel
    participant R as ProductRepository
    participant DB as Room
    participant API as FakeStore API

    VM->>R: observeProducts()
    R->>DB: SELECT ... ORDER BY position
    DB-->>VM: productos guardados (o lista vacía)
    VM->>R: refresh()
    R->>API: GET /products
    alt respuesta OK
        API-->>R: List#lt;ProductDto#gt;
        R->>DB: replaceAll() en una transacción
        DB-->>VM: Flow emite el catálogo nuevo
    else sin red o error del servidor
        API-->>R: IOException / HttpException
        R-->>VM: DataResult.Error(DataError)
        Note over VM: con caché: productos + snackbar con Reintentar<br/>sin caché: pantalla de error
    end
```

### Estructura de paquetes

```
com.ezequielsalagoity.conexashop
├── data
│   ├── local          Room (entidades, DAOs, base, converters) y AppLocaleController (idioma vía AppCompat)
│   ├── remote         FakeStoreApi (Retrofit), DTOs y mappers DTO → entidad → dominio
│   └── repository     ProductRepositoryImpl, CartRepositoryImpl, SettingsRepositoryImpl
├── domain
│   ├── model          Product, CartItem, CartSummary, ProductSort, ThemeMode, AppLanguage, DataResult, DataError
│   ├── repository     Interfaces: ProductRepository, CartRepository, SettingsRepository
│   └── usecase        Un use case por operación (16) + PriceConverter (USD → ARS)
├── ui
│   ├── catalog        CatalogRoute/Screen, ViewModel, UiState, filtros y tarjeta de producto
│   ├── cart           CartRoute/Screen, ViewModel, UiState, diálogo de vaciar
│   ├── settings       SettingsRoute/Screen, ViewModel, UiState
│   ├── components     Piezas compartidas: estados de carga/error, imagen, botón del carrito, formato de precio
│   ├── navigation     NavHost con destinos @Serializable
│   └── theme          Tema claro/oscuro índigo y tipografía
├── di                 Módulos de Hilt: red, base de datos y DataStore, repositorios, dominio
├── MainActivity       Splash, tema elegido y NavHost
└── MainViewModel      Tema guardado (retiene la splash hasta tenerlo)
```

### Convenciones

- **Pantallas:** cada una tiene un `XxxRoute`, que obtiene el ViewModel con Hilt, y un `XxxScreen` sin estado que
  recibe el `UiState` y lambdas. El `XxxScreen` es lo que usan los previews y los tests de UI.
- **ViewModels:** dependen solo de use cases, nunca de repositorios. Exponen un único `StateFlow<UiState>` con
  `stateIn(WhileSubscribed(5000))`.
- **Errores:** el repositorio convierte las excepciones en `DataResult.Error(DataError.Network | Server | Unknown)`,
  y la UI elige el mensaje según el tipo.
- **Precios:** se guardan en USD como `BigDecimal`. `PriceConverter` pasa a ARS con una cotización fija en
  `BuildConfig` y redondeo `HALF_EVEN`, y la UI solo formatea con locale `es-AR`.

## Decisiones principales

| Tema | Decisión | Por qué |
| --- | --- | --- |
| Módulos | Un solo módulo `app` con paquetes por capa | Para el tamaño del challenge, varios módulos Gradle suman configuración sin beneficio real. Los paquetes mantienen la separación y `domain` no importa nada de `data` ni de Android. |
| Use cases | Uno por operación, aunque algunos solo delegan | Los ViewModels quedan desacoplados de los repositorios y cada regla (filtrar, ordenar, calcular totales, convertir precios) tiene un lugar único y testeable. |
| Precios | USD como `BigDecimal`, conversión en dominio con cotización fija en `BuildConfig` | `Double` acumula errores de redondeo al sumar. La API no da pesos, así que la cotización es fija y fácil de cambiar en un solo lugar; `HALF_EVEN` evita sesgos al redondear. |
| Fuente de verdad | Room para el catálogo y el carrito | El enunciado pide que el carrito persista, así que Room ya era necesario. Guardar también el catálogo en la misma base suma el modo sin conexión con poco esfuerzo: la UI siempre lee de Room, y la red solo actualiza esos datos cuando hay conexión. |
| Errores | `DataResult` y `DataError` sellados en vez de excepciones | El ViewModel decide qué mostrar con un `when` exhaustivo, y la UI muestra un mensaje distinto para sin conexión, servidor y error desconocido. |
| Estado de pantalla | Un `UiState` inmutable por pantalla en un `StateFlow`, pantalla sin estado | Un solo lugar de verdad por pantalla, fácil de testear y de previsualizar. `WhileSubscribed(5000)` deja de escuchar en segundo plano pero sobrevive a una rotación. |
| Navegación | Navigation Compose con rutas `@Serializable` | Es lo que pedía el enunciado, y las rutas tipadas evitan armar strings a mano. |
| Tema | Paleta índigo propia generada con Material Color Utilities, sin dynamic color | La app mantiene su identidad en todos los dispositivos, y el selector Sistema/Claro/Oscuro da control al usuario. |
| Idioma | Idiomas por app con AppCompat, aplicados sin recrear la Activity | Es la API oficial: en Android 13+ se integra con los ajustes del sistema y AppCompat la extiende a versiones anteriores. Manejar el cambio de configuración evita el parpadeo al cambiar. Los nombres de idioma se muestran en su propio idioma, como en Android. |
| Splash | SplashScreen API, retenida hasta tener el tema guardado | Evita que la app arranque un instante con el tema claro y salte al oscuro. |
| Tests | Fakes para los ViewModels, MockK para los repositorios, Robolectric para la UI | Los fakes se comportan como un repositorio real y hacen los tests más legibles. MockK simula Retrofit y los DAOs. Robolectric corre los tests de Compose en la JVM, así que entran en el CI sin emulador. |
| Calidad | ktlint y detekt en el CI | El formato y los *code smells* (código duplicado, funciones demasiado largas o complejas) se revisan solos en cada PR. Se usa detekt 2.0.0-alpha.7 porque es la única versión compatible con AGP 9. |
| Release | APK con R8 publicado al crear un tag `v*` | Generar un release en cada PR no aporta: el CI ya compila. El tag marca una versión real. El APK se firma con la clave debug para que se pueda instalar sin manejar secretos. |
| Accesibilidad | Fuera del alcance | Se priorizó el resto de los plus. Queda en mejoras futuras. |

## Tests y calidad

Hay 79 tests que corren en la JVM con `./gradlew testDebugUnitTest`:

- **Use cases:** todos tienen tests, incluyendo filtro y búsqueda, orden, totales del carrito y conversión de precios.
- **Repositorios:** con MockK sobre Retrofit y los DAOs, verificando el mapeo de errores, el refresh del catálogo y las
  operaciones del carrito.
- **ViewModels:** con repositorios fake y Turbine para los `StateFlow`: estados de carga, error, vacío y offline,
  filtros y acciones del carrito.
- **UI:** 15 tests de Compose con Robolectric sobre las pantallas de catálogo y carrito: estados, agregar y quitar,
  vaciar con confirmación y cierre del teclado.
- **Formato de precios:** separadores y decimales con locale `es-AR`.

La calidad se controla con ktlint (estilo `android_studio`), detekt y Android Lint, los tres en el CI.

## CI y release

- **CI** ([ci.yml](.github/workflows/ci.yml)): en cada PR y en cada push a `main` corre ktlint, detekt, Android Lint,
  los tests y el build debug. Los reportes quedan como artefacto. Un PR se mergea solo con el CI en verde.
- **Release** ([release.yml](.github/workflows/release.yml)): al pushear un tag `v*` compila el APK de release con R8 y
  crea el GitHub Release con el APK adjunto. Si un PR modifica el workflow, lo prueba y sube el APK como artefacto,
  sin publicar.

El historial tiene un PR por paso del desarrollo, con commits convencionales.

## Mejoras futuras

- **Accesibilidad:** descripciones para TalkBack, áreas táctiles de 48 dp y revisión de contraste.
- **Pantallas grandes:** layout de dos paneles con catálogo y carrito lado a lado en tablets.
- **Detalle de producto:** pantalla con descripción y rating, que la API ya devuelve.
- **Skeleton cards** durante la carga en lugar del indicador circular.
- **Cotización real** del dólar desde una API o Remote Config, en lugar del valor fijo.
- **Tests de arquitectura** con Konsist, para que las reglas de capas se verifiquen solas.
- **Screenshot tests** con Roborazzi.
- **SonarCloud** con cobertura de tests (Kover o JaCoCo) en el CI.
- **Publicación:** firma con un keystore real, AAB y Play App Signing.

## Uso de IA

El desarrollo se hizo con asistencia de IA. El detalle de herramientas, interacciones clave, errores de la IA,
decisiones propias y qué no delegaría está en [AI-LOG.md](AI-LOG.md).
