# Verificación por CI, no por build local

La máquina de trabajo del repositorio no tiene JDK, Android SDK ni Gradle: no se compila ni se ejecutan tests en local. El verificador es el workflow `android-ci.yml` (GitHub Actions), que corre `testDebugUnitTest`, `assembleDebug` y `assembleRelease` en cada push.

## Consequences

- Un test se escribe y se empuja **antes** de implementar, para ver el rojo en la CI; el commit de producción llega después. Por eso las tareas tienen dos commits (`test(...)` y `feat(...)`) en vez de uno.
- La CI solo dispara en push o PR contra `main|master|develop`. Para verificar la rama de trabajo se lanza a mano: `gh workflow run android-ci.yml --ref <rama>`.
- No se instala nada en la máquina local (AGENTS.md). Un test que no se puede ejecutar aquí no bloquea el trabajo: se escribe, se documenta el rojo esperado y lo confirma la CI.
- El rojo y el verde son pruebas de CI, no de escritorio. Cada rama de trabajo mantiene su propio `docs/plans/<fecha>-<slug>.md` con los pasos y el resultado esperado de cada verificación.
