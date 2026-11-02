# Bitácora de cambios — StudentSync

Formato: una sección por versión, con fecha y los apartados **Añadido**, **Cambiado** y **Corregido**.
La versión `v1.0` corresponde a la entrega final (tag en `main`).

## [Sin publicar] — Sprint 1

### Añadido
- App: pantalla **Registro** con validaciones (enlace "Crear cuenta" en el Login) y barra lateral de navegación.
- Bot: fechas relativas en el parser local, sin IA: `ayer`, `anteayer`, `hoy`, `mañana`, `pasado mañana`, días de la semana y `dd/mm`.
- Bot: comando `/ayuda` con ejemplos de mensajes que se entienden sin IA.
- Núcleo: `CategoriaDAO`, `ActividadDAO` (CRUD), `UsuarioDAO.existe`, `ConexionBD.enTransaccion`, `CapturaBotDAO` (historial, caché y cuota) y `VinculoTelegramDAO.buscarChatPorUsuario`.

### Cambiado
- Modelo: `Actividad` guarda el recordatorio y la recurrencia; `Clase` el código del curso; `Examen` el lugar.

## [0.1.0] — 2026-11-01
### Añadido
- Base del proyecto: módulos `core`, `desktop` y `bot`; Login; Resumen con el balance del mes; bot con `/start`, `/vincular`, gastos e ingresos por texto y lectura de fotos y voz con Gemini.
