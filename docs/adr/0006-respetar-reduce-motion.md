# Toda animación respeta la reducción de movimiento

El movimiento de la app se apaga si el usuario lo apaga en Ajustes (`animationsEnabled`) o si el sistema reduce el movimiento (accesibilidad de Android). El helper `effectiveReduceMotion(animationsEnabled, systemReducesMotion)` combina ambos, y `LocalReduceMotion` / `rememberReduceMotion()` exponen el resultado a la UI.

## Consequences

- Con movimiento reducido no se crea **ninguna** transición infinita: el halo, el aro expansivo y las ondas no se dibujan en movimiento (quedan estáticos en su valor final).
- Las duraciones efectivas se calculan con `MotionTokens.duration(baseMillis, reduceMotion)`, que devuelve 0 cuando hay reducción. No hay números de milisegundos sueltos en el código nuevo.
- Las animaciones infinitas (halo, aro, ondas) se pausan con el ciclo de vida: `LifecycleEventObserver` en `ON_PAUSE`/`ON_RESUME`. En segundo plano consumen batería y no son visibles.
- El ajuste de la app manda mientras el usuario no lo desactive, pero el sistema siempre puede imponer la reducción.
