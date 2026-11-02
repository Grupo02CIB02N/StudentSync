# Casos de prueba — StudentSync

Trazabilidad: requisito → historia → caso de prueba (ver `docs/PROYECTO.md`, matriz de trazabilidad).
**Tipo:** A = automática (JUnit, se ejecuta con `mvnw test`) · M = manual (con captura en `docs/pruebas/img/`).
Entorno: Windows 11 · JDK 21 · SQL Server 2025 Developer · IntelliJ IDEA 2025.3.

## Funcionales y de validación

| ID | Requisito | Tipo | Pasos | Resultado esperado | Resultado obtenido | Fecha |
|---|---|---|---|---|---|---|
| CP-01 | RF-01 | A + M | A: `ActividadDAOTest.registraYLeeCadaSubclaseConSusDatos`. M: Horarios → nueva actividad válida | La actividad aparece en Horarios el día correspondiente | A: ✅ pasa · M: pendiente | 2026-11-02 |
| CP-02 | RF-01 | A + M | A: `ModeloTest.rechazaActividadConFinAntesDelInicio`. M: formulario con fin ≤ inicio | Se rechaza con un mensaje claro, sin guardar | A: ✅ pasa · M: pendiente | 2026-11-02 |
| CP-03 | RF-02 | A + M | A: `MovimientoDAOTest.listarDelMesBalanceYEliminar`. M: Finanzas → + Gasto de S/ 15.00 | Aparece en la tabla y el balance del mes baja S/ 15.00 | A: ✅ pasa · M: pendiente | 2026-11-02 |
| CP-04 | RF-02 | A + M | A: `ModeloTest.rechazaMovimientoConMontoCeroONegativo` y `leerMontoAceptaFormatosComunesYRechazaLosInvalidos`. M: + Gasto con monto 0, -5 y "doce" | Mensaje "El monto debe ser mayor que cero." / "Ingrese un monto válido"; no se guarda | A: ✅ pasa · M: pendiente | 2026-11-02 |
| CP-05 | RF-03 | M | Enviar al bot la foto de un cronograma de prueba con 4 exámenes → "sí" | El bot lista los 4 con fecha y hora; tras "sí" hay 4 actividades tipo Examen con origen Bot | Pendiente (Sprint 2 del bot) | — |
| CP-06 | RNF-01 | A + M | A: `SeguridadTest`. M: `SELECT usuario, claveHash, sal FROM Usuario` en SSMS | Ninguna contraseña en claro; misma contraseña → hashes distintos | A: ✅ pasa · M: pendiente | 2026-11-02 |
| CP-07 | HU-01 | A + M | A: `UsuarioTest`, `UsuarioDAOTest.existeDetectaUsuarioOCorreoYaRegistrados`. M: Crear cuenta con datos inválidos y con un usuario existente | Mensajes claros; no se crea la cuenta | A: ✅ pasa · M: ✅ (probado por I1) | 2026-11-02 |
| CP-08 | HU-04 | A | `RecurrenciaTest` y `ActividadDAOTest.claseLunesYMiercolesPorOchoSemanasApareceEnDieciseisFechas` | 16 ocurrencias, todas lunes o miércoles | ✅ pasa | 2026-11-02 |
| CP-09 | HU-09 | A | `ParserLocalTest` (fechas relativas) | "gasto 10 almuerzo ayer" → fecha de ayer, sin IA | ✅ pasa | 2026-11-02 |
| CP-10 | HU-09 | A | `CorreccionTest`, `ConversorItemsTest` | "corrige: hora 10:00" se aplica sin IA; un ítem incompleto explica qué falta | ✅ pasa | 2026-11-02 |
| CP-11 | HU-12 | A + M | A: `ServicioRecordatoriosTest.unaOcurrenciaSeAvisaUnaSolaVez` y `ActividadDAOTest.conRecordatorioEntre...`. M: actividad con recordatorio de 30 min | Llega **un solo** mensaje 30 min antes | A: ✅ pasa · M: pendiente | 2026-11-02 |
| CP-12 | RNF-04 | M | Enviar dos veces la misma foto al bot | La segunda vez no gasta tokens: `CapturaBot.procesadoPor = 'Cache'` y la consola muestra `[CACHÉ]` | Pendiente | — |
| CP-13 | RNF-04 | M | Bajar `bot.cuotaDiariaIA` a 1 y enviar dos mensajes que necesiten IA | El segundo recibe el aviso amable de cuota agotada | Pendiente | — |
| CP-14 | RF-03 | A + M | A: `PromptsIATest`, `CorreccionTest.ordenaLasHorasCruzadasSinIA`. M (02/11, I1): foto del lunes del horario → la IA devolvió 15:00–13:00; "solo corregir los ordenes" no se entendió | Inicio siempre antes que fin; "invierte las horas" se corrige sin IA | M antes del cambio: ❌ (horas invertidas, no se pudo corregir) · A: ✅ pasa · M tras el cambio: pendiente | 2026-11-02 |
| CP-15 | RF-03 | M | Enviar al bot la foto del horario **completo** de la semana | Lista un ítem por curso y sesión con sus días; si son demasiados datos, pide enviarlo por partes (sin error) | M antes del cambio: ❌ (`MalformedJsonException`, respuesta cortada) · tras el cambio: pendiente | 2026-11-02 |
| CP-16 | HU-09 | A + M | A: `MenuBotTest`. M: `/menu`, `/hoy`, `/tareas`, `/saldo` en Telegram | El menú separa "Al instante" de "Con IA" con la cuota restante; las consultas responden sin llamar a la IA (consola sin `[IA]`) | A: ✅ pasa · M: pendiente | 2026-11-02 |
| CP-17 | HU-03 | A + M | A: `ActividadDAOTest.elColorPropioSeGuardaSeEditaYLoHeredanLasOcurrencias`, `ColoresActividadTest`. M: editar una clase → desmarcar Automático → elegir un color | Todas las fechas de la serie cambian de color; dos sesiones del mismo curso comparten el color automático | A: ✅ pasa · M: pendiente | 2026-11-02 |
| CP-18 | RNF-03 | A + M | A: `TemaTest`. M: botón "Tema oscuro" → cerrar y abrir la app | Todas las ventanas cambian al instante y el tema se recuerda | A: ✅ pasa · M: pendiente | 2026-11-02 |

## Transacciones

| ID | Operación | Tipo | Pasos | Resultado esperado | Resultado obtenido | Fecha |
|---|---|---|---|---|---|---|
| CT-01 | `ConexionBD.enTransaccion` | A | `ConexionBDTest.siLaSegundaInsercionFallaLaPrimeraNoQuedaGuardada` | Nada guardado; la conexión vuelve a `autoCommit` | ✅ pasa | 2026-11-02 |
| CT-02 | Actividad con recurrencia | A | `TransaccionActividadTest.siFallaLaActividadNoQuedaGuardadaLaRecurrencia` | Falla la actividad → la recurrencia tampoco queda | ✅ pasa | 2026-11-02 |
| CT-03 | Confirmar varios ítems del bot | A | `RegistradorBotTest.siFallaElTercerItemNoQuedaNinguno`: examen + tarea + gasto con monto que no cabe en `DECIMAL(10,2)` | Si falla el 3.er ítem, no queda ninguno | ✅ pasa | 2026-11-02 |
| CT-04 | Pago de deuda | A | `TransaccionDeudaTest.unErrorAMitadDelPagoNoDejaNadaAMedias`: el UPDATE de la deuda se ejecuta y falla el INSERT del gasto | La deuda queda igual y no hay gasto nuevo | ✅ pasa | 2026-11-02 |

## No funcionales (mediciones)

| ID | Requisito | Cómo se mide | Meta | Resultado | Fecha |
|---|---|---|---|---|---|
| CN-01 | RNF-02 | Log de tiempo al abrir Resumen con 1 000 movimientos y 500 actividades | < 2 s | Pendiente (Sprint 3) | — |
| CN-02 | RNF-03 | 3 estudiantes externos registran su primer gasto sin ayuda | ≥ 2 de 3 en < 60 s | Pendiente | — |
| CN-03 | RNF-04 | Consulta 7 de `03_consultas.sql` tras una semana de uso | < 1 500 tokens por captura con IA | Pendiente (requiere `CapturaBot` en el bot) | — |
| CN-04 | RNF-05 | Consulta 7: `pctTextoLocal` | ≥ 40 % | Pendiente | — |
