# AI-LOG

Registro de cómo usé la IA en este challenge. Vengo de Flutter, así que además de generar código la usé para aprender
Kotlin y Android nativo comparando cada pieza con su equivalente en Flutter. La regla durante todo el proyecto fue que la
IA propone opciones con una recomendación y yo decido, de a una decisión por vez.

## Herramientas

| Herramienta | Para qué |
| --- | --- |
| **Claude Code** (modelo Opus 5.5) | En un proyecto con un hilo por tarea: planificar, revisar decisiones técnicas, generar el código de cada paso, abrir los PRs y explicarme Kotlin con su equivalente en Flutter (BLoC, Dio, get_it, sqflite, GoRouter). |
| **Skills de Claude** | `android-development` (basada en NowInAndroid) para estructura, capas, Hilt y Room; las de chrisbanes para Compose, coroutines y Flow; `kotlin-specialist` para Kotlin idiomático. Sirven para que la IA siga convenciones concretas y no genéricas. |
| **Claude Docs** | Un documento aparte con cada decisión, sus alternativas y cómo defenderla, y el borrador de este AI-LOG, actualizado al cerrar cada paso. |
| **Android Studio, emulador y logcat** | Compilar, correr y probar cada PR antes de mergearlo. Logcat fue la fuente de datos para diagnosticar los bugs que la IA no podía ver. |
| **GitHub Actions** | Verificación automática en cada PR (ktlint, detekt, Lint, tests y build). El entorno de la IA no tiene Android SDK, así que el CI era la única forma de validar que compilaba. |

## Interacciones clave

| Tarea | Herramienta | Qué pedí | Qué devolvió | Qué hice con el resultado | Por qué |
| --- | --- | --- | --- | --- | --- |
| Estructura del proyecto | Claude Code | Un plan para el proyecto. Le pasé los requisitos técnicos del enunciado y la descripción de la búsqueda laboral. | Dos alternativas para la estructura. Una era un solo módulo con paquetes por capa (`data`, `domain`, `ui`, `di`). La otra era multi-módulo, separando por capa y por feature en 8 módulos Gradle, para mostrar la experiencia en multi-módulo que pide el puesto. | Analicé la complejidad y los beneficios de cada una para esta prueba, y elegí un solo módulo. | El challenge no necesitaba tanta complejidad: son tres pantallas, y varios módulos suman configuración sin un beneficio real a este tamaño. La separación de capas se mantiene igual: `domain` no importa nada de `data` ni de Android. |
| Plan técnico y use cases | Claude Code + skills | Que me presentara cada decisión del plan de a una, con las alternativas y una recomendación basada en las buenas prácticas de Kotlin y Android y en las skills que había instalado (NowInAndroid, chrisbanes, kotlin-specialist). | Una tarjeta por decisión, con la consecuencia de cada opción y qué decía cada skill. En los use cases recomendaba crearlos solo donde hay lógica, como sugiere la guía oficial de Android. | Fui iterando cada definición: pedí más detalle cuando no me convencía y elegí cada opcional según su costo. En los use cases elegí uno por operación, aunque algunos solo deleguen al repositorio. | Con una regla uniforme los ViewModels nunca conocen los repositorios y cada operación tiene un lugar único y testeable. Decidir de a una me permitió llegar a la mejor opción para este proyecto en vez de aceptar un plan armado. |
| Carga del catálogo | Claude Code + skills | Cuándo y dónde disparar la carga del catálogo, y cómo reintentar si falla. | Antes de proponer revisó las skills. Una desaconseja lanzar corrutinas en el `init` del ViewModel y otra usa `stateIn`. Propuso cargar cuando la UI se suscribe (`onStart` + `stateIn(WhileSubscribed(5000))`) y reintentar con un `MutableSharedFlow` + `flatMapLatest`. | Lo elegí frente a `init { load() }` y a un `LaunchedEffect` en la pantalla. | No recarga al rotar y el ViewModel queda testeable. Hay un test que verifica que no carga si nadie lo observa. |
| Total del carrito | Claude Code | La pantalla del carrito con cantidad e importe total. | `GetCartSummaryUseCase`, que redondea el precio unitario en pesos antes de multiplicar por la cantidad, para que "precio c/u × cantidad" coincida con el subtotal que ve el usuario. Sumó un test del caso donde el orden cambia el resultado (0,36 contra 0,38). | Lo acepté después de entender el caso del test. | La lógica de dinero queda testeada y fuera de la UI. |
| Caché del catálogo | Claude Code | Antes de elegir cómo cachear el catálogo, que me explicara la alternativa offline-first frente a seguir solo con red. | La diferencia entre usar Room como caché de respaldo y usarlo como fuente de verdad, con el flujo de cada una y qué ve el usuario sin conexión. | Elegí Room como fuente de verdad, con refresco en segundo plano y un snackbar con Reintentar cuando falla y hay datos guardados. | Los productos se ven al instante y sin conexión, y Room ya estaba en el proyecto por el carrito. |

## Errores de la IA

| Tarea | Herramienta | Qué detecté | Cómo lo corregí | Qué aprendí |
| --- | --- | --- | --- | --- |
| Plan inicial | Claude Code | Antes de conocer el puesto, la IA recomendaba un solo módulo. Cuando le pasé la descripción de la búsqueda, cambió a multi-módulo con 8 módulos porque el puesto lo menciona. Ninguna de las dos salía de analizar el tamaño real de la app. | Le pedí las dos alternativas con sus costos y beneficios, y decidí yo (ver interacción 1). | Una recomendación de la IA refleja el contexto que le das, no necesariamente lo que el proyecto necesita. |
| Tests de PriceConverter | Claude Code | En el test de `PriceConverter` puso 109,95 × 1645 = 180.882,75; el valor correcto es 180.867,75. El CI lo detectó: 16 de 17 tests pasaron y falló ese. El código de conversión estaba bien. | Corregí el valor esperado con un cálculo exacto. | Los valores esperados de un test se verifican con una herramienta. Un valor mal calculado puede esconder un bug o inventar uno. |
| Imágenes del catálogo | Claude Code | Con el CI en verde, en el emulador las tarjetas aparecían con la caja de la foto en blanco. Las imágenes de FakeStore (PNG de 1500 px) tardaban en descargar y nada indicaba la carga. | Como la IA no llega a la API desde su entorno, le pasé datos de logcat y sumó un logger de Coil para diagnosticar. Después agregamos placeholder e ícono de error en las fotos. | CI verde no es lo mismo que app correcta. Hay que probar cada paso en el dispositivo. |
| Filtros del catálogo | Claude Code | Al pasar de una categoría a "Todas", parecía que los productos se agregaban al final. `LazyVerticalGrid` con `key` mantiene a la vista el primer producto visible cuando cambia la lista. Lo encontré en el emulador y ningún test lo cubría. | La grilla vuelve arriba cuando cambia el filtro, recordando el último filtro para no hacerlo al rotar. | Las listas lazy con `key` priorizan mantener la posición, que es lo correcto para actualizaciones pero no para un filtro nuevo. Un cambio de filtro es un contenido distinto, y el scroll tiene que tratarlo así. |
| Navegación | Claude Code | Dos toques rápidos hacían dos `popBackStack()` y sacaban también el catálogo. La IA no lo previó; lo encontré en el emulador. | `dropUnlessResumed` en las acciones de navegación, que ignora toques mientras la pantalla no está activa. | En Compose, un toque puede llegar mientras la pantalla todavía está saliendo, así que una acción de navegación no es idempotente por sí sola. Hay que protegerla y probar los toques rápidos en cada pantalla. |
| Cambio de idioma | Claude Code | Quedaba un destello negro al elegir idioma por primera vez. Le pasé el logcat y leyó el valor de `wm_relaunch_resume_activity` (2104) como decimal, así que propuso declarar cuatro cambios de configuración que no correspondían. Al repetir la prueba, el destello seguía. | El valor era hexadecimal (0x2104 = `locale \| screenLayout \| layoutDirection`). Declaramos `screenLayout` y sacamos los cuatro cambios equivocados. | Antes de decodificar un valor hay que confirmar en qué base lo escribe el sistema, y cada fix se valida con la misma prueba que mostró el problema. |

## Decisiones de diseño propias

| Tarea | Decisión | Qué proponía la IA o qué alternativas había | Por qué lo decidí así |
| --- | --- | --- | --- |
| Estructura del proyecto | Un solo módulo con paquetes por capa | Multi-módulo con 8 módulos | El challenge no necesitaba tanta complejidad; la separación de capas se mantiene igual (ver interacción 1). |
| Tests | Testear todos los use cases | No testear los que solo delegan | Cobertura pareja y coherente con tener un use case por operación. |
| Calidad | CI y lint desde el primer paso | Configurar el CI en el paso 8 | Cada PR progresivo muestra el check verde y los errores aparecen temprano. El CI detectó varios errores de la IA desde el día uno. |
| Filtro de categorías | Categorías derivadas de los productos y filtrado en el cliente | Usar los endpoints de categorías y de productos por categoría | Una sola llamada a la API: filtro, búsqueda y orden se combinan en memoria sin estados intermedios de carga. |
| Tests de UI | Tests de UI con Robolectric del catálogo y el carrito | Solo el catálogo, o un flujo completo con Hilt | Cubre las dos pantallas obligatorias con tests rápidos sobre las pantallas sin estado, en el CI y sin emulador. |
| Release | APK de release solo al crear un tag `v*` | Compilar el release en cada PR | No veía la ventaja de generar una versión todo el tiempo y pedí que me lo explicara mejor. El release es para publicar, y el workflow se prueba solo en los PRs que lo modifican, para no descubrir errores de R8 o de firma el día del tag. |

## Qué haría distinto y qué no delegaría

### Qué no delegaría a una IA

- **Las decisiones de arquitectura y alcance** que dependen del negocio y del equipo. La IA cambió de recomendación según
  el contexto que le di; el criterio tiene que ser mío.
- **Verificar que la app funciona en un dispositivo real.** Varios bugs pasaron el CI en verde y solo aparecieron en el
  emulador.
- **La lógica de dinero y redondeo** sin revisar y testear cada caso. Un error ahí no se ve hasta que alguien suma a mano.
- **Elegir versiones de dependencias** sin chequear compatibilidad. Las versiones que la IA conocía estaban
  desactualizadas o no eran compatibles con AGP 9.

### Qué haría distinto

- **Escribir las reglas de trabajo con la IA desde el día 1**, como consultar antes de decidir o no tocar un PR en
  revisión, en vez de agregarlas después de cada error.
- **Escribir los tests de UI junto con cada pantalla** y no en un paso aparte: el scroll que no volvía arriba y el doble
  Volver los encontré recién en el emulador.
- **Fijar las versiones de las herramientas iguales en local, en Android Studio y en el CI desde el primer commit.** El
  primer CI falló porque el ktlint local y el del plugin de Gradle eran versiones distintas.
- **Sumar Konsist desde el inicio**, para que la regla de capas se verifique sola en cada PR en lugar de depender de la
  revisión.
