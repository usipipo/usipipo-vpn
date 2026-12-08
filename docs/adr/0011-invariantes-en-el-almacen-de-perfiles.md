# Los invariantes del perfil se garantizan en el almacén, no en la pantalla

`EncryptedFileConfigStore` es la única implementación de `ConfigStore` y garantiza tres reglas sobre los perfiles que guarda: el nombre no está vacío, el nombre es único (sin distinguir mayúsculas) y el índice `index.json` coincide con los archivos cifrados en disco. Si al reabrir el índice hay una entrada sin nombre, con nombre repetido o sin archivo, se descarta; un `.enc` sin entrada en el índice se borra, porque no tiene nombre con el que mostrarlo.

## Considered Options

- **Un módulo `ProfileStore` nuevo** — descartado: `ConfigStore` + `EncryptedFileConfigStore` ya son ese módulo. Una capa intermedia solo repartiría el mismo código en dos sitios.
- **Validar solo en la UI** — descartado: la validación desaparece en cuanto hay un segundo camino de entrada (importar, restaurar, migrar). La frontera de persistencia es donde el dato se vuelve definitivo.
- **Rechazar toda la app si el índice está corrupto** — descartado: un perfil ilegible no debe invalidar el resto. Se descarta solo la entrada mala.

## Consequences

- `add` falla con `IllegalArgumentException` si el nombre queda vacío, igual que `rename`. `ImportViewModel` ya comprobaba el nombre vacío antes de guardar: la garantía vive ahora también en el almacén.
- La unicidad se comprueba con la misma regla en todas partes (`equals(ignoreCase = true)`), incluida la carga del índice.
- Al abrir la app, el índice se reescribe solo si se descartó algo. Los `.enc` huérfanos se borran en ese momento.
- La cobertura vive en `EncryptedFileConfigStoreProfilesTest`, `EncryptedFileConfigStoreIndexTest` y `ConfigImporterTest`: las nueve operaciones de `ConfigStore` y el importador tienen tests.
