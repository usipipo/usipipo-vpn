# Cada ruta construye su propio ViewModel, la raíz solo navega

`UsipipoRoot.kt` es navegación: pestañas, transición, ciclo de vida y diálogo de actualización. Nada más. Cada `Route` recibe el `AppContainer` y construye su propio `ViewModel` con `viewModel(factory = viewModelFactory { initializer { ... } })`; la navegación de Ajustes vive en `SettingsNavigation.kt`, con su `when` exhaustivo sobre `SettingsRoute`.

## Considered Options

- **Dejar las fábricas en la raíz** — descartado: cada sección nueva obligaba a editar `UsipipoRoot.kt`, que ya era el archivo más grande de la app, y las 15 fábricas ocupaban 160 de sus 594 líneas.
- **Un ViewModel por sección con `key` explícito** — descartado: `viewModel()` sin `key` ya resuelve por clase en el almacén del `Activity`, así que las instancias compartidas (`HomeViewModel` entre Inicio y Perfiles, `CountryPingViewModel` en toda la app, `StatsViewModel` entre Inicio y Detalles) se conservan sin configuración extra.
- **Un contenedor de ViewModels propio** — descartado: no añade nada sobre `AppContainer` y crea un segundo lugar donde vive el estado.

## Consequences

- Un `Route` nuevo se añade con su `Route`, `Screen` y `ViewModel`, y con su entrada en el `when` de `SettingsNavigation.kt`. `UsipipoRoot.kt` no crece por sección.
- El `Route` pasa a depender de `AppContainer` en vez del `ViewModel`: la pantalla sigue recibiendo un `ViewModel` ya construido, pero quien lo construye es su ruta. `RouteViewModelOwnershipTest` fija esa propiedad: la raíz no contiene `viewModelFactory` y cada ruta sí contiene `viewModel<`.
- `CountryPingViewModel` sigue siendo de toda la app: lo construye `countryPingViewModel(container)` en la raíz, porque la consulta de país ocurre al conectar, no solo al abrir Detalles. El observador de ciclo de vida permanece en la raíz para leer el estado vivo de `showDetails`.
- Las dependencias que antes recibía la fábrica (permiso de notificaciones, permiso de superposición, tamaño del almacenamiento, lista de actualizaciones) se resuelven ahora dentro del `Route`, que ya tiene el `AppContainer`.
