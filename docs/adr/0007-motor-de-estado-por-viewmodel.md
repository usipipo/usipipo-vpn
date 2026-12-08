# El motor de estado vive en los ViewModel, no en la base de datos

El estado que la UI pinta sale de un `StateFlow` expuesto por el ViewModel de la pantalla. El ViewModel es el que observa la fuente de verdad (`AppSettings.observe {}`, `ConfigStore.configs`) y lo proyecta a un `UiState` inmutable.

## Consequences

- Las pantallas reciben datos, no leen fuentes: `HomeScreen(vm = ...)`, `AppearanceRoute(viewModel = ...)`. Un composable no sabe de dónde viene su estado.
- El patrón canónico es `appSettings.observe { readState() }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), initialValue = readState())`. Ocho ViewModel de Ajustes lo repiten literalmente: es duplicación conocida, aceptada mientras la forma de leer sea idéntica; un helper genérico solo compensa si los estados dejan de divergir.
- `ConfigStore` se inyecta por interfaz (con un único adaptador, `EncryptedFileConfigStore`); `AppSettings` se inyecta por tipo concreto. La asimetría es deliberada: el primero tiene dos o más operaciones con estados de error propios, el segundo es una fachada de getters y setters.
