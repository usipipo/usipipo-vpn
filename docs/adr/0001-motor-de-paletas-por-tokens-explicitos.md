# Motor de paletas por tokens explícitos — supersedido por ADR 0012

> **Supersedido por ADR 0012** (2027-01-01): la identidad ahora es una única paleta fija, sin paletas seleccionables. Este ADR queda como historia del motor que sigue vigente; no es la referencia para la identidad de color.

Cada paleta es una entrada de `PaletteVariant` con dos tablas privadas de 29 tokens ARGB (claro y oscuro). No hay color semilla del que derivar el resto: el contraste de cada par relevante se garaniza a mano y lo verifica `PaletteTokensContrastTest`.

## Considered Options

- **Paletas como datos en runtime** (JSON, resources) — descartado: añade una abstracción y un cargador que nadie pidió para un conjunto cerrado de paletas.
- **Tokens derivados de un color semilla** — descartado: el contraste no es garantizable de forma automática; el precedente real es que Aqua tuvo que bajar su primario de `#3483E0` a `#0A6B90` a mano para cumplir el umbral.

## Consequences

Añadir una paleta es trabajo manual y repetitivo (dos tablas de 29 valores). Es lo correcto: la garantía de contraste es el requisito, y automatizarla costaría más que escribirla. `docs/plans/2026-12-06-apariencia-moderna-design.md` §1 documenta el caso de un token duplicado que obliga a elegir otro token para las muestras de color.
