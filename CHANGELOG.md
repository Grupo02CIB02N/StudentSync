# Bitácora de cambios — StudentSync

Formato: una sección por versión, con fecha y los apartados **Añadido**, **Cambiado** y **Corregido**.
La versión `v1.0` corresponde a la entrega final (tag en `main`).

## [1.0.0] — 2026-12-01 — Sprint 4 (entrega final)

### Añadido
- App: **editar un movimiento** con doble clic en Finanzas y **filtros** por tipo y categoría (seb19, PR #7 y #8).
- App: **editar una actividad con un solo clic** en las vistas semanal y mensual; el «+N más» del mes es clicable (Luis, PR #5 y #9).
- App: **crear una actividad con doble clic** en un espacio vacío de la semana, con fecha y hora prellenadas (Juan y Luis, PR #12 y #14).
- App: **editar tareas** con doble clic, opción «Ver completadas» y abrir Horarios desde «Próximos 7 días» del Resumen (Juan, PR #11).
- App: **editar gastos fijos y deudas** con doble clic (Juan, PR #12).
- Bot: comando **/semana** con la agenda de los próximos 7 días (Juan, PR #12).
- App: barra lateral desplegable y botón de tema dinámico con icono de sol en modo oscuro (PR #3, GRU-6).
- Despliegue: **`.jar` ejecutable** con `maven-shade-plugin` (Guía 11): `desktop/target/StudentSync.jar` y `bot/target/StudentSyncBot.jar`.
- Entrega: backup `db-backup/StudentSync.bak` (E1), carpeta `docs/` versionada con la guía de diagramas UML y las fichas de casos de uso (E3, E4).
- App: **identidad de marca**: logotipo de StudentSync (negro en tema claro, blanco en oscuro) y colores del logo (#00AEC4, #00E4EB) en toda la interfaz; la "S" del logo como icono de las ventanas.
- App: **cruces de horario** (aporte de seb19, PR #1): las actividades que se superponen se dividen en dos carriles y se resaltan en rojo con aviso.
- App: **interfaz moderna**: barra lateral con iconos y avatar, Login y Registro en dos paneles, tarjetas con indicadores, Resumen con gráfico de dona y tablas con insignias de color, montos con signo y barras de avance (Deudas y Presupuestos). Iconos SVG de JavaFX, sin librerías nuevas.
- Bot: **menú** `/menu` que separa lo que responde al instante (sin IA) de lo que usa Gemini, con la cuota que queda; botón de menú "/" en Telegram (`setMyCommands`).
- Bot: consultas instantáneas **/hoy**, **/manana**, **/tareas** y **/saldo** (0 tokens).
- Bot: horarios semanales desde una foto: un ítem por curso con sus días (`rep`), código de curso y **aula**; la serie empieza el primer día marcado.
- Bot: corrección local "corrige: invierte las horas"; con algo pendiente, un texto libre se toma como corrección.
- App: **color propio** por actividad (selector en el formulario) y color **automático por curso** (teoría y laboratorio del mismo curso comparten color).
- App: **tema oscuro** con botón en la barra superior; se recuerda al volver a abrir la app.
- BD: columna `Actividad.color` y migración `05_color_actividad.sql`.

### Cambiado
- Bot: las fotos y notas de voz usan `gemini.modeloArchivos` (por defecto `gemini-2.5-flash`), con techo de 2048 tokens y la resolución del modelo; el texto sigue con `gemini-2.5-flash-lite`.

### Corregido
- App: el saludo del Resumen muestra «Buenas noches» también de madrugada.
- Integración: se unificó la creación por doble clic, implementada en paralelo en `main` y `develop`, en una sola versión con su prueba (`finPorDefecto`).
- Bot: horas de inicio y fin invertidas (Gemini escribía los campos en orden alfabético: `hf` antes que `hi`). Se fija `propertyOrdering` y las horas se ordenan localmente.
- Bot: un horario completo cortaba la respuesta JSON (`MalformedJsonException`); ahora se detecta `MAX_TOKENS` y se pide enviarlo por partes.

## Sprint 3 (incluido en 1.0.0)

### Añadido
- App: **Resumen** con balance, gráfico de gasto por categoría, próximos 7 días, tareas vencidas y presupuestos excedidos.
- App: pestañas de Finanzas: **Gastos fijos**, **Deudas** (registrar pago en transacción) y **Presupuestos**.
- App: vista **mensual** de Horarios; editar y eliminar actividades (también una serie completa) con doble clic.
- App: ventana de **Vincular Telegram** con botón copiar.
- Bot: **recordatorios** automáticos por Telegram, sin duplicados.
- Bot: **caché** de fotos y audios (0 tokens al reenviar) y **cuota diaria** de llamadas a la IA.
- Bot: mensajes claros cuando una foto o un audio no se pueden leer.
- Núcleo: `GastoFijoDAO`, `DeudaDAO` (pago transaccional), `PresupuestoDAO`, `gastoPorCategoria`, `conRecordatorioEntre`, `actualizarConRecurrencia`.
- BD: `04_datos_carga.sql` (1 000 movimientos y 500 actividades) para medir el RNF-02.

### Corregido
- Bot: el `file_id` se codifica en la URL de descarga (revisión OWASP).

## Sprint 2 (incluido en 1.0.0)

### Añadido
- App: vista semanal de **Horarios** con bloques por categoría, formulario de actividad con repetición semanal y panel de **tareas** con check.
- App: pantalla de **Finanzas** con movimientos del mes, totales, formulario de ingreso o gasto y eliminar con confirmación.
- App: hoja de estilos común `estilos.css`.
- Bot: registra **actividades y tareas** confirmadas, todas en una sola transacción.
- Bot: correcciones sin IA ("corrige: hora 10:00", "corrige monto 15", "corrige 2 fecha mañana").
- Bot: cada interpretación queda en `CapturaBot` (parser local o IA, con tokens) y se resuelve como Confirmada, Corregida o Rechazada.
- Bot: la IA recibe los nombres de las categorías del usuario.
- Núcleo: `TareaDAO`, `RecurrenciaDAO`, actividades recurrentes en `ActividadDAO`, `MovimientoDAO.listarDelMes` y `eliminar`.

## Sprint 1 (incluido en 1.0.0)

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
