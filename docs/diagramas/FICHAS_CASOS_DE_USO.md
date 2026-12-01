# Especificación textual de los casos de uso de StudentSync

Formato de la Sesión 05: identificador y nombre, actor principal, precondición, flujo básico, flujos alternativos,
postcondición y criterio de aceptación. Corresponden al diagrama de casos de uso del sistema
(`GUIA_DIAGRAMAS.md`, sección 3). En el documento de sustentación van en la sección **8.3**, justo después del diagrama.

---

### CU-01 · Registrar cuenta
| Campo | Detalle |
|---|---|
| Actor principal | Estudiante |
| Precondición | La aplicación está abierta en la pantalla de inicio de sesión y hay conexión con la base de datos. |
| Flujo básico | 1. El estudiante pulsa «Crear cuenta». 2. Ingresa usuario, nombres, correo, contraseña y su confirmación. 3. El sistema valida formato, longitud y coincidencia de contraseñas. 4. El sistema verifica que el usuario y el correo no existan (`UsuarioDAO.existe`). 5. El sistema genera una sal y el hash PBKDF2 de la contraseña y registra la cuenta. 6. Muestra «Cuenta creada. Ya puede iniciar sesión.» |
| Flujos alternativos | 3a. Un dato es inválido: se indica el campo y no se registra. 4a. El usuario o el correo ya existen: «El usuario o correo ya está registrado.» 5a. Falla la base de datos: mensaje genérico; el detalle va a la consola. |
| Postcondición | Existe una fila en `Usuario` con la contraseña protegida (nunca en texto plano). |
| Criterio de aceptación | Dos cuentas con la misma contraseña tienen hashes distintos y ninguna fila contiene la contraseña en claro (RNF-01). |

### CU-02 · Iniciar sesión
| Campo | Detalle |
|---|---|
| Actor principal | Estudiante |
| Precondición | El estudiante tiene una cuenta activa. |
| Flujo básico | 1. Ingresa usuario y contraseña. 2. El sistema busca el usuario (`UsuarioDAO.autenticar`). 3. Verifica la contraseña con su sal (`Seguridad.verificarClave`). 4. Abre la ventana principal en la sección Resumen. |
| Flujos alternativos | 1a. Algún campo vacío: «Ingrese usuario y contraseña.» 3a. Credenciales inválidas: «Usuario o contraseña incorrectos.» (sin indicar cuál falló). 2a. Sin conexión: «No se pudo conectar a la base de datos.» |
| Postcondición | Queda una sesión activa (`Sesion`) asociada al `idUsuario`; todas las consultas se filtran por él. |
| Criterio de aceptación | Con `demo` / `demo2026` se ingresa al Resumen; con una contraseña errónea no se ingresa y el mensaje no revela si el usuario existe. |

### CU-03 · Consultar resumen del mes
| Campo | Detalle |
|---|---|
| Actor principal | Estudiante |
| Precondición | Sesión iniciada. |
| Flujo básico | 1. El estudiante abre Resumen (pantalla inicial). 2. El sistema calcula ingresos, gastos y balance del mes. 3. Muestra el gráfico de gasto por categoría, las actividades de los próximos 7 días, las tareas vencidas y los presupuestos excedidos. 4. El estudiante puede abrir Horarios desde «Próximos 7 días». |
| Flujos alternativos | 2a. Sin movimientos en el mes: totales en S/ 0.00 y gráfico vacío con aviso. 2b. Error de BD: mensaje genérico. |
| Postcondición | Ninguna (solo lectura). |
| Criterio de aceptación | Con 1 000 movimientos y 500 actividades el Resumen carga en menos de 2 s (RNF-02; medido en la prueba `[RNF-02]`). |

### CU-04 · Gestionar actividades
| Campo | Detalle |
|---|---|
| Actor principal | Estudiante |
| Precondición | Sesión iniciada; el estudiante está en Horarios. |
| Flujo básico | 1. Pulsa «Actividad» o hace doble clic en un espacio vacío de la semana (fecha y hora prellenadas). 2. Elige tipo (Clase, Examen o Evento), título, fecha, inicio, fin, categoría, recordatorio y color. 3. El sistema valida que el fin sea posterior al inicio. 4. Registra la actividad (`ActividadDAO.registrar`). 5. La actividad aparece en la vista semanal y mensual. 6. Con un clic sobre una actividad existente, el estudiante la edita o elimina (una ocurrencia o toda la serie). |
| Flujos alternativos | 2a. El estudiante marca «Repetir» → CU-05. 3a. Fin ≤ inicio: se rechaza con mensaje y no se guarda. 5a. Dos actividades se cruzan: se muestran en dos carriles resaltadas en rojo. |
| Postcondición | La actividad (y su recurrencia, si existe) queda registrada para el usuario. |
| Criterio de aceptación | Una actividad válida aparece en el día y la hora correctos; una con fin ≤ inicio no se guarda (RF-01, CP-01 y CP-02). |

### CU-05 · Definir repetición semanal (extiende CU-04)
| Campo | Detalle |
|---|---|
| Actor principal | Estudiante |
| Precondición | El estudiante está creando o editando una actividad (CU-04). |
| Flujo básico | 1. Marca «Repetir» y elige los días de la semana y la fecha «hasta». 2. El sistema crea la `Recurrencia` y la actividad dentro de una transacción (`registrarConRecurrencia`). 3. Horarios muestra cada ocurrencia en los días marcados. |
| Flujos alternativos | 1a. Ningún día marcado: «Elija al menos un día de la semana.» 1b. Entre las fechas no cae ningún día marcado: se rechaza con mensaje. 2a. Falla el registro de la actividad: se deshace también la recurrencia (rollback). |
| Postcondición | Existe una serie de actividades con un solo registro de patrón. |
| Criterio de aceptación | Una clase de lunes y miércoles durante 8 semanas aparece en 16 fechas, todas lunes o miércoles (CP-08). |

### CU-06 · Consultar horario (semanal y mensual)
| Campo | Detalle |
|---|---|
| Actor principal | Estudiante |
| Precondición | Sesión iniciada. |
| Flujo básico | 1. Abre Horarios (vista semanal por defecto). 2. El sistema lista las actividades de la semana, expande las series y las pinta con su color. 3. El estudiante navega entre semanas o cambia a la vista mensual. |
| Flujos alternativos | 3a. En la vista mensual un día tiene más actividades de las que caben: se muestra «+N más», que se puede pulsar. |
| Postcondición | Ninguna (solo lectura). |
| Criterio de aceptación | Las actividades recurrentes aparecen en todas sus fechas y con el color de su curso o el elegido. |

### CU-07 · Gestionar tareas
| Campo | Detalle |
|---|---|
| Actor principal | Estudiante |
| Precondición | Sesión iniciada. |
| Flujo básico | 1. En el panel de tareas ingresa título y fecha límite. 2. El sistema registra la tarea (`TareaDAO.registrar`). 3. El estudiante la marca como completada con el check. 4. Puede editarla con doble clic o ver las completadas. |
| Flujos alternativos | 1a. Título vacío: no se guarda. 3a. La tarea vence sin completarse: se resalta como vencida y aparece en Resumen. |
| Postcondición | La tarea queda pendiente o completada (con `fechaCompletada`). |
| Criterio de aceptación | Una tarea marcada desaparece de pendientes y figura en «Ver completadas». |

### CU-08 · Registrar y editar movimientos
| Campo | Detalle |
|---|---|
| Actor principal | Estudiante |
| Precondición | Sesión iniciada; el estudiante está en Finanzas. |
| Flujo básico | 1. Pulsa «+ Ingreso» o «+ Gasto». 2. Ingresa monto, fecha, descripción, categoría y, si es gasto, método de pago. 3. El sistema valida los datos. 4. Registra el movimiento (`MovimientoDAO.registrar`). 5. Actualiza la tabla, los totales y el balance del mes. 6. Con doble clic sobre un movimiento, lo edita; también puede filtrar por tipo y categoría. |
| Flujos alternativos | 3a. Monto vacío, cero, negativo o no numérico: «El monto es obligatorio.» / mensaje de monto inválido. 3b. Fecha futura: «La fecha no puede ser posterior a hoy.» 3c. Sin categoría: «Elija una categoría.» |
| Postcondición | El movimiento queda registrado y el balance del mes cambia en su monto. |
| Criterio de aceptación | Un gasto de S/ 15.00 reduce el balance del mes en S/ 15.00; un monto ≤ 0 no se guarda (RF-02, CP-03 y CP-04). |

### CU-09 · Gestionar gastos fijos
| Campo | Detalle |
|---|---|
| Actor principal | Estudiante |
| Precondición | Sesión iniciada; pestaña Gastos fijos. |
| Flujo básico | 1. Ingresa descripción, monto, día de pago y categoría. 2. El sistema valida (monto > 0, día entre 1 y 31). 3. Registra el gasto fijo. 4. Con doble clic lo edita; también puede desactivarlo. |
| Flujos alternativos | 2a. Datos inválidos: mensaje y no se guarda. |
| Postcondición | El compromiso mensual queda registrado. |
| Criterio de aceptación | Un gasto fijo editado muestra los nuevos datos en la tabla sin duplicarse. |

### CU-10 · Gestionar deudas y registrar pagos
| Campo | Detalle |
|---|---|
| Actor principal | Estudiante |
| Precondición | Sesión iniciada; pestaña Deudas. |
| Flujo básico | 1. Registra una deuda (acreedor, monto total, vencimiento). 2. Selecciona una deuda e ingresa el monto de un pago. 3. El sistema, en una transacción, actualiza `montoPagado` y registra un gasto «Pago de deuda». 4. Muestra «Pago registrado. También aparece como gasto en Movimientos.» y la barra de avance. |
| Flujos alternativos | 2a. Ninguna deuda seleccionada: «Seleccione una deuda de la tabla.» 2b. Pago mayor que el saldo o ≤ 0: se rechaza. 3a. Falla cualquiera de los dos pasos: rollback y «No se pudo registrar el pago. No se guardó ningún cambio.» |
| Postcondición | La deuda queda Pendiente o Pagada, y el pago figura como gasto. |
| Criterio de aceptación | Si el INSERT del gasto falla, la deuda no cambia (CT-04, `TransaccionDeudaTest`). |

### CU-11 · Definir presupuestos
| Campo | Detalle |
|---|---|
| Actor principal | Estudiante |
| Precondición | Sesión iniciada; pestaña Presupuestos. |
| Flujo básico | 1. Elige categoría, mes y monto límite. 2. El sistema guarda el presupuesto (único por usuario, categoría y mes). 3. Muestra lo gastado frente al límite con barra de avance. |
| Flujos alternativos | 2a. Ya existe un presupuesto para esa categoría y mes: se actualiza su límite. 3a. Lo gastado supera el límite: el presupuesto aparece como excedido en Resumen. |
| Postcondición | El límite mensual queda registrado. |
| Criterio de aceptación | Al superar el límite de una categoría, esta aparece en «Presupuestos excedidos» del Resumen. |

### CU-12 · Vincular Telegram
| Campo | Detalle |
|---|---|
| Actor principal | Estudiante |
| Precondición | Sesión iniciada en la aplicación; el estudiante tiene Telegram. |
| Flujo básico | 1. En *Cuenta → Vincular Telegram* el sistema genera un código de un solo uso con vencimiento. 2. El estudiante lo copia y envía al bot `/vincular CODIGO`. 3. El bot valida el código y guarda el `chatId` del estudiante. 4. Responde que la cuenta quedó vinculada. |
| Flujos alternativos | 3a. Código inválido o vencido: el bot lo indica y pide generar otro. 3b. El chat ya pertenece a otra cuenta: se rechaza (índice UNIQUE). |
| Postcondición | `VinculoTelegram` une la cuenta con un único chat. |
| Criterio de aceptación | Un chat no vinculado que escribe al bot recibe las instrucciones de vinculación y no registra nada. |

### CU-13 · Registrar por mensaje al bot (texto, foto o voz)
| Campo | Detalle |
|---|---|
| Actor principal | Estudiante |
| Precondición | Chat vinculado (CU-12); el bot está en ejecución. |
| Flujo básico | 1. El estudiante envía un texto («gasto 12.50 almuerzo»), una foto (horario o cronograma) o una nota de voz. 2. El parser local intenta interpretarlo sin IA. 3. El sistema guarda la captura como Pendiente. 4. Incluye CU-14 (confirmar o corregir). |
| Flujos alternativos | 2a. El parser no lo entiende o es foto/voz → CU-15. 2b. El mismo archivo ya fue procesado: se reutiliza la interpretación (caché, 0 tokens). 1a. Nota de voz más larga que el límite: se pide una más corta. 2c. Cuota diaria de IA agotada: aviso amable. |
| Postcondición | Existe una `CapturaBot` Pendiente con su procesador (Local, IA o Caché) y sus tokens. |
| Criterio de aceptación | «gasto 10 almuerzo ayer» se interpreta con la fecha de ayer y sin llamar a la IA (CP-09). |

### CU-14 · Confirmar o corregir captura (incluido por CU-13)
| Campo | Detalle |
|---|---|
| Actor principal | Estudiante |
| Precondición | Hay una captura Pendiente. |
| Flujo básico | 1. El bot muestra lo que entendió y pregunta si confirma. 2. El estudiante responde «sí». 3. El sistema valida los ítems y los registra todos en una transacción (`RegistradorBot`). 4. La captura pasa a Confirmada y el bot informa cuántos registros guardó. |
| Flujos alternativos | 2a. Responde «no» o envía otro mensaje: captura Rechazada, no se guarda nada. 2b. Responde «corrige: hora 10:00»: se aplica la corrección (sin IA si es simple) y se vuelve al paso 1; al confirmar queda Corregida. 3a. Falla un ítem: rollback, no queda ninguno. |
| Postcondición | Lo confirmado aparece en la aplicación con origen Bot. |
| Criterio de aceptación | Si el tercer ítem de una captura falla, no se guarda ninguno (CT-03, `RegistradorBotTest`). |

### CU-15 · Interpretar con IA (extiende CU-13)
| Campo | Detalle |
|---|---|
| Actor principal | Servicio de IA (Google Gemini) |
| Precondición | El parser local no entendió el mensaje o es foto/voz, y queda cuota diaria. |
| Flujo básico | 1. El bot arma un prompt corto con solo la fecha y los nombres de las categorías del usuario. 2. Envía el texto o el archivo a Gemini pidiendo JSON con esquema fijo. 3. Gemini devuelve los ítems y el consumo de tokens. 4. El bot convierte el JSON en una `Interpretacion` y continúa en CU-13. |
| Flujos alternativos | 3a. La respuesta se corta por tamaño (`MAX_TOKENS`): se pide enviar el horario por partes. 3b. La foto o el audio no se pueden leer: mensaje claro al usuario. |
| Postcondición | La captura registra tokens de entrada y salida. |
| Criterio de aceptación | La IA nunca recibe montos ni historial del usuario; el consumo promedio por captura es menor de 1 500 tokens (RNF-04). |

### CU-16 · Consultar agenda y saldo desde el bot
| Campo | Detalle |
|---|---|
| Actor principal | Estudiante |
| Precondición | Chat vinculado. |
| Flujo básico | 1. El estudiante envía `/hoy`, `/manana`, `/semana`, `/tareas`, `/saldo` o `/menu`. 2. El bot consulta los DAO sin usar IA. 3. Responde al instante con la agenda, las tareas pendientes o el balance del mes. |
| Flujos alternativos | 2a. No hay datos para el periodo: el bot lo indica. |
| Postcondición | Ninguna (solo lectura). |
| Criterio de aceptación | Las consultas responden sin llamar a la IA (consola sin `[IA]`, CP-16). |

### CU-17 · Enviar recordatorios
| Campo | Detalle |
|---|---|
| Actor principal | Temporizador del bot |
| Precondición | Bot en ejecución; actividades con recordatorio y chat vinculado. |
| Flujo básico | 1. Cada minuto el servicio revisa las ocurrencias cuyo aviso vence (`ActividadDAO.conRecordatorioEntre`). 2. Descarta las ya avisadas y marca las nuevas como avisadas. 3. Envía al chat del usuario un mensaje con la actividad y su hora. |
| Flujos alternativos | 2a. El usuario no tiene Telegram vinculado: no se envía nada. 3a. Falla el envío o la consulta: el detalle va a la consola; el usuario no ve errores del servicio. |
| Postcondición | Cada ocurrencia se avisa una sola vez. |
| Criterio de aceptación | Una actividad con recordatorio de 30 min genera un solo mensaje 30 min antes (CP-11). |
