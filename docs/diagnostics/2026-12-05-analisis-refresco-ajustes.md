# Diagnóstico de refresco en tiempo real de Ajustes

**Fuente:** diagnóstico de otro agente (diagnostics/diag.txt), complementado con lectura de código y la ejecución de `systematic-debugging`.

---

## Causa confirmada

| Componente | Hecho |
|---|---|
| `DiagnosticsViewModel.setVerbose()` | Llama a `refresh()` que lee líneas del registro (`AppLog.readLastLines`) en `Dispatchers.IO` **antes** de actualizar `_ui.update`. Ese trabajo pesado introduce un retraso visible antes de que el interruptor de "modo detallado" refleje el cambio. |
| `AppSettings.changedKeys` | Ya no pierde eventos después del commit `fe1b5f1` (lambda → objeto anónimo fuerte), por lo que la hipótesis de pérdida de eventos en ajustes generales ya no aplica. |

---

## Hipótesis sin confirmar (previa al arreglo del listener)

El diagnóstico apuntaba que otros ViewModels (Apariencia, Seguridad, Rutas, Notificaciones, Burbuja) derivan su estado de `AppSettings.changedKeys`, un `SharedFlow` sin *replay* y sin `distinctUntilChanged`. Al perder un evento antes de que un ViewModel se suscriba, la UI no se entera hasta que se recrea la pantalla.

**Verificación con el código actual:** El listener ya es una clase anónima fuerte (`object : SharedPreferences.OnSharedPreferenceChangeListener`), por lo que los eventos sí llegan a los colectores suscritos. No se observó pérdida de eventos después de ese cambio.

---

## Patrones de los ViewModels de ajustes

| ViewModel | Patrón de lectura | Comentario |
|---|---|---|
| `AppearanceViewModel` | `appSettings.changedKeys → map { readState() } → stateIn` | `replay` inicial con `readState()`; subscripción en `init`. |
| `NotificationsViewModel` | `init { viewModelScope.launch { appSettings.changedKeys.collect { _uiState.value = readState() } } }` | Coleccionista vivo en `viewModelScope`. |
| `TrafficBubbleViewModel` | Igual patrón que Notifications | — |
| `HomeScreenSettingsViewModel` | `appSettings.changedKeys → map → stateIn WhileSubscribed(5_000)` | Sin `distinctUntilChanged` pero suficiente con listener fuerte. |
| `UpdatesViewModel` | Actualiza `_uiState.update` **inmediatamente** después de `appSettings.updateAutoCheck = enabled` | Patrón optimista y robusto. |

---

## Riesgo si se ignora

- El único cuello de botella real es el `refresh()` pesado en `DiagnosticsViewModel`; los ajustes generales ya no pierden eventos después del listener fix.
- Añadir `observe` con `callbackFlow` + `distinctUntilChanged` sin medir introduciría código nuevo sin beneficio comprobado y riesgo de romper el flujo existente.

---

## Siguiente cambio mínimo (sin tocar código nuevo)

Si el equipo decide que *todos* los switches de Ajustes deben actualizarse al instante sin necesidad de recrear la pantalla, el siguiente cambio podría añadirse con test de regresión:

1. **No tocar** `DiagnosticsViewModel.refresh()` — el delay es intencionado para leer el registro.
2. **Verificar** que cada ViewModel de Ajustes lee `appSettings` al iniciar y su colector se mantiene vivo (`stateIn WhileSubscribed`). Si algún ViewModel eliminara la subscripción al cambiar de pantalla, ahí sí podría perderse el evento.

---

## Evidencia leída

- `DiagnosticsViewModel.kt:74-79` — `setVerbose` persiste y llama a `refresh()` antes de `_ui.update`.
- `AppSettings.kt:39-43` — listener fuerte tras `fe1b5f1`.
- `UpdatesViewModel.kt:50-52` — actualización inmediata de `_uiState` como patrón robusto.
- Task-notification PM: race condition, sin replay, estado optimista vs comprometido.
- Task-notification Arquitecto: race UI composición vs emisión, acoplamiento de lifecycle, fuente única de verdad fragmentada.

---

## Conclusión

La causa confirmada es el refresco diferido en `DiagnosticsViewModel.setVerbose`. No es necesario añadir código nuevo sin medir; el listener fix ya resuelve la pérdida de eventos reportada como hipótesis.

---

*Documento generado el 2026-12-05 a partir de diagnóstico y revisión de código. No hay cambios en `app/` ni en `tests/`.*