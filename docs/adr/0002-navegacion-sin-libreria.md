# Navegación propia sin librería

La navegación se resuelve con enums y `when`/`if` dentro de `UsipipoRoot.kt`: `MainTab` para las cuatro pestañas inferiores y `SettingsRoute` para las secciones de Ajustes. No se usa Navigation Compose ni ninguna otra librería de navegación.

## Considered Options

- **Navigation Compose** — descartado: añade una dependencia y un grafo declarativo para una app de cuatro pestañas y once subpantallas, donde el estado de navegación cabe en cuatro variables `rememberSaveable`.
- **Una librería por sección** — descartado: el coste de dependencia no compensa para once pantallas.

## Consequences

`UsipipoRoot.kt` concentra la resolución de destinos y las fábricas de ViewModel de todas las secciones: es el punto de mayor fricción del repositorio y el candidato natural a extraer cuando siga creciendo. La alternativa natural es un mapa declarativo `SettingsRoute -> composable` en un archivo propio, sin cambiar el modelo de estado.
