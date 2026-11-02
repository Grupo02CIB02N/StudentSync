# Bitácora de cambios — StudentSync

Formato: una sección por versión, con fecha y los apartados **Añadido**, **Cambiado** y **Corregido**.
La versión `v1.0` corresponde a la entrega final (tag en `main`).

## [Sin publicar] — Sprint 2

### Añadido
- App: vista semanal de **Horarios** con bloques por categoría, formulario de actividad con repetición semanal y panel de **tareas** con check.
- App: pantalla de **Finanzas** con movimientos del mes, totales, formulario de ingreso o gasto y eliminar con confirmación.
- App: hoja de estilos común `estilos.css`.
- Bot: registra **actividades y tareas** confirmadas, todas en una sola transacción.
- Bot: correcciones sin IA ("corrige: hora 10:00", "corrige monto 15", "corrige 2 fecha mañana").
- Bot: cada interpretación queda en `CapturaBot` (parser local o IA, con tokens) y se resuelve como Confirmada, Corregida o Rechazada.
- Bot: la IA recibe los nombres de las categorías del usuario.
- Núcleo: `TareaDAO`, `RecurrenciaDAO`, actividades recurrentes en `ActividadDAO`, `MovimientoDAO.listarDelMes` y `eliminar`.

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
