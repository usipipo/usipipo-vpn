# Ajustes persistidos sobre `SharedPreferences`, sin DataStore

`AppSettings` es una fachada tipada sobre `SharedPreferences` (archivo `usipipo_settings`, `MODE_PRIVATE`). Cada ajuste es una propiedad `var` con su clave string constante y su valor por defecto explícito. No hay DataStore, ni protobuf, ni serialización de enums.

## Considered Options

- **DataStore / Proto DataStore** — descartado: aporta tipado y corrutinas, pero obliga a migrar 17 ajustes ya en uso y a reescribir el acceso; el volumen y la simplicidad actual de los ajustes no lo justifican.
- **Serializar el enum como nombre de constante** — descartado: cambiar el nombre de una variante rompería la preferencia guardada del usuario. La clave string (`theme_mode`, `palette`, `routes_mode`) sobrevive a los renombrados; por eso cada enum expone `fromKey(key: String?)` con un valor por defecto.

## Consequences

- Un ajuste nuevo es una propiedad `var` más y su `KEY_*`. El flujo `observe { read() }` (con `callbackFlow` + `conflate` + `distinctUntilChanged`) es el mecanismo para que la UI reaccione en vivo.
- `SharedPreferences` guarda los listeners con referencia débil: por eso el listener vive en un campo de la clase, no en una lambda local, y por eso `observe()` registra su listener **antes** de leer el valor inicial.
- `AppSettings` es una clase concreta, no una interfaz. Los ViewModels dependen del tipo concreto; a diferencia de `ConfigStore`, que sí se inyecta por interfaz.
